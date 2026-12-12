import { expect, test } from '@playwright/test';
import { fillRequiredFields, installApiMocks, openApi, resources, selectRelationshipFields } from './support';

for (const resource of resources) {
  test(`${resource.key}: CRUD disponível na tela`, async ({ page }) => {
    const api = await installApiMocks(page, resource.key);
    await page.goto(`/cadastros/${resource.key}`);
    await expect(page.getByRole('heading', { name: resource.label })).toBeVisible();
    await expect(page.locator('tbody tr').first()).toBeVisible();

    const list = openApi.paths[resource.path] ?? {};
    const detailEntry = Object.entries(openApi.paths).find(([path]) => path.startsWith(`${resource.path}/`) && path.includes('{'));
    const detail = (detailEntry?.[1] ?? {}) as Record<string, unknown>;

    if (list.post) {
      await page.getByRole('button', { name: 'Novo registro' }).click();
      await fillRequiredFields(page, resource.key);
      await selectRelationshipFields(page, resource.key);
      if (resource.key === 'decisoes-executivas') await page.locator('#field-projetoId').selectOption({ index: 1 });
      await page.getByRole('button', { name: 'Salvar registro' }).click();
      await expect.poll(() => api.createdBodies.length).toBe(1);
      if (resource.key === 'decisoes-executivas') {
        expect(api.createdBodies[0].projetoId).toBe('record-projetos');
        expect(api.createdBodies[0].unidadeNegocioId).toBeNull();
        expect(api.createdBodies[0].sobreposicaoId).toBeNull();
        expect(api.createdBodies[0].riscoId).toBeNull();
      }
      await expect(page.getByRole('dialog')).toBeHidden();
    }

    if (detail.put) {
      await page.getByRole('button', { name: 'Editar registro' }).first().click();
      await fillRequiredFields(page, resource.key);
      await selectRelationshipFields(page, resource.key);
      if (resource.key === 'decisoes-executivas') await page.locator('#field-projetoId').selectOption({ index: 1 });
      await page.getByRole('button', { name: 'Salvar registro' }).click();
      await expect.poll(() => api.updatedBodies.length).toBe(1);
      if (resource.key === 'decisoes-executivas') {
        expect(api.updatedBodies[0].projetoId).toBe('record-projetos');
        expect(api.updatedBodies[0].unidadeNegocioId).toBeNull();
        expect(api.updatedBodies[0].sobreposicaoId).toBeNull();
        expect(api.updatedBodies[0].riscoId).toBeNull();
      }
      await expect(page.getByRole('dialog')).toBeHidden();
    }

    if (detail.delete) {
      page.once('dialog', (dialog) => dialog.accept());
      await page.getByRole('button', { name: 'Excluir registro' }).first().click();
      await expect.poll(() => api.deletedKeys.length).toBe(1);
    }
  });
}

test('não envia cadastro enquanto campos obrigatórios estiverem vazios', async ({ page }) => {
  const api = await installApiMocks(page, 'clientes');
  await page.goto('/cadastros/clientes');
  await page.getByRole('button', { name: 'Novo registro' }).click();
  await expect(page.getByRole('button', { name: 'Salvar registro' })).toBeDisabled();
  expect(api.createdBodies).toHaveLength(0);
});

test('exibe erro e permite tentar novamente quando a listagem falha', async ({ page }) => {
  await installApiMocks(page, 'clientes');
  await page.route('**/api/v1/clientes**', async (route) => {
    if (route.request().method() === 'GET') return route.fulfill({ status: 503, contentType: 'application/json', body: JSON.stringify({ mensagem: 'Indisponível' }) });
    return route.fallback();
  });
  await page.goto('/cadastros/clientes');
  await expect(page.getByRole('alert')).toContainText('Não foi possível carregar os dados');
  await expect(page.getByRole('button', { name: 'Tentar novamente' })).toBeVisible();
});

test('renderiza enums como seletores com valores aceitos pelo backend', async ({ page }) => {
  await installApiMocks(page, 'tarefas');
  await page.goto('/cadastros/tarefas');
  await page.getByRole('button', { name: 'Novo registro' }).click();
  for (const [field, expected] of [['status', 'EM_ANDAMENTO'], ['tipo', 'BUG'], ['prioridade', 'CRITICA']]) {
    const selector = page.locator(`#field-${field}`);
    await expect(selector).toHaveJSProperty('tagName', 'SELECT');
    await expect(selector.locator('option')).toContainText(expected);
  }
});

test('bloqueia valores que ultrapassam maxLength publicado no OpenAPI', async ({ page }) => {
  await installApiMocks(page, 'clientes');
  await page.goto('/cadastros/clientes');
  await page.getByRole('button', { name: 'Novo registro' }).click();
  await page.locator('#field-codigo').fill('X'.repeat(51));
  await page.locator('#field-nome').fill('Cliente E2E');
  await expect(page.getByRole('button', { name: 'Salvar registro' })).toBeDisabled();
});
