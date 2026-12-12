import { expect, test } from '@playwright/test';
import { installApiMocks } from './support';

const cases = [
  { path: '/unidades-negocio', key: 'unidades-negocio', heading: 'Grid de Unidades de Negócio' },
  { path: '/equipes', key: 'equipes', heading: 'Grid de Equipes' },
  { path: '/projetos', key: 'projetos', heading: 'Grid de Projetos' },
] as const;

for (const screen of cases) {
  test(`${screen.path}: criar, editar e excluir`, async ({ page }) => {
    const api = await installApiMocks(page, screen.key);
    await page.goto(screen.path);
    await expect(page.getByRole('heading', { name: screen.heading })).toBeVisible();

    if (screen.key === 'unidades-negocio') {
      await page.getByRole('button', { name: /Nova unidade/ }).click();
      await page.locator('#unitCode').fill('E2E-UNIT');
      await page.locator('#unitName').fill('Unidade E2E');
      await page.getByRole('button', { name: 'Salvar unidade' }).click();
      await expect.poll(() => api.createdBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Editar/ }).first().click();
      await page.locator('#unitName').fill('Unidade E2E Editada');
      await page.getByRole('button', { name: 'Salvar unidade' }).click();
      await expect.poll(() => api.updatedBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Excluir/ }).first().click();
    } else if (screen.key === 'equipes') {
      await page.getByRole('button', { name: /Nova equipe/ }).click();
      await page.locator('#teamUnit').selectOption({ index: 1 });
      await page.locator('#teamCode').fill('E2E-TEAM');
      await page.locator('#teamName').fill('Equipe E2E');
      await page.getByRole('button', { name: 'Salvar equipe' }).click();
      await expect.poll(() => api.createdBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Editar/ }).first().click();
      await page.locator('#teamName').fill('Equipe E2E Editada');
      await page.getByRole('button', { name: 'Salvar equipe' }).click();
      await expect.poll(() => api.updatedBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Excluir/ }).first().click();
    } else {
      await page.getByRole('button', { name: 'Novo projeto' }).click();
      await page.locator('#projectUnit').selectOption({ index: 1 });
      await page.locator('#projectCode').fill('E2E-PROJECT');
      await page.locator('#projectName').fill('Projeto E2E');
      await page.getByRole('button', { name: 'Salvar projeto' }).click();
      await expect.poll(() => api.createdBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Editar/ }).first().click();
      await expect(page.locator('#projectUnit option').nth(1)).toContainText('E2E nome');
      await page.locator('#projectName').fill('Projeto E2E Editado');
      await page.getByRole('button', { name: 'Salvar projeto' }).click();
      await expect.poll(() => api.updatedBodies.length).toBe(1);
      await page.getByRole('button', { name: /^Excluir/ }).first().click();
    }

    await page.getByRole('button', { name: /Confirmar exclusão/ }).click();
    await expect.poll(() => api.deletedKeys.length).toBe(1);
  });
}

test('renova o token expirado e repete o salvamento', async ({ page }) => {
  const api = await installApiMocks(page, 'decisoes-executivas');
  let decisionPutCount = 0;
  await page.route('**/api/v1/decisoes-executivas/**', async (route) => {
    if (route.request().method() !== 'PUT') return route.fallback();
    decisionPutCount += 1;
    if (decisionPutCount === 1) return route.fulfill({ status: 401, contentType: 'application/json', body: JSON.stringify({ status: 401, mensagem: 'Token expirado' }) });
    expect(route.request().headers().authorization).toBe('Bearer refreshed-playwright-token');
    return route.fallback();
  });
  await page.route('**/api/v1/auth/refresh', (route) => route.fulfill({ status: 200, contentType: 'application/json', body: JSON.stringify({ accessToken: 'refreshed-playwright-token', refreshToken: 'new-refresh-token', tokenType: 'Bearer', expiresIn: 900, username: 'e2e-admin', role: 'ROLE_ADMIN' }) }));
  await page.goto('/cadastros/decisoes-executivas');
  await page.getByRole('button', { name: 'Editar registro' }).first().click();
  await page.locator('#field-projetoId').selectOption({ index: 1 });
  await page.getByRole('button', { name: 'Salvar registro' }).click();
  await expect.poll(() => decisionPutCount).toBe(2);
  await expect.poll(() => api.updatedBodies.length).toBe(1);
});
