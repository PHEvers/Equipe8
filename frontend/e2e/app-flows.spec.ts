import { expect, test } from '@playwright/test';
import { authenticatedSession, installApiMocks } from './support';

test('dashboard carrega indicadores e opções de unidade', async ({ page }) => {
  await installApiMocks(page);
  await page.goto('/');
  await expect(page.getByRole('heading', { name: 'Dashboard' })).toBeVisible();
  await expect(page.getByText('Projetos no escopo')).toBeVisible();
  await expect(page.locator('#dashboardUnit')).toContainText('E2E nome');
});

test('login autentica e abre o dashboard', async ({ page }) => {
  await installApiMocks(page, undefined, { session: null });
  await page.route('**/api/v1/auth/login', (route) => route.fulfill({
    status: 200,
    contentType: 'application/json',
    body: JSON.stringify({ accessToken: 'playwright-login-token', refreshToken: 'playwright-refresh-token', tokenType: 'Bearer', expiresIn: 900, username: 'e2e-admin', role: 'ROLE_ADMIN' }),
  }));
  await page.goto('/login');
  await page.getByLabel('Usuário').fill('e2e-admin');
  await page.getByLabel('Senha').fill('E2e-Senha-123!');
  await page.getByRole('button', { name: 'Entrar' }).click();
  await expect(page).toHaveURL('/');
  await expect(page.getByRole('heading', { name: 'Dashboard' })).toBeVisible();
});

test('bloqueia página administrativa para usuário sem permissão', async ({ page }) => {
  const userSession = {
    ...authenticatedSession,
    user: { ...authenticatedSession.user, roles: ['ROLE_USER'], permissoes: ['PROJETO_LER'] },
  };
  await page.addInitScript((session) => localStorage.setItem('gmud.session', JSON.stringify(session)), userSession);
  await page.route('**/v3/api-docs', (route) => route.fulfill({ status: 200, contentType: 'application/json', body: '{}' }));
  await page.goto('/unidades-negocio');
  await expect(page).toHaveURL('/acesso-negado');
  await expect(page.getByRole('heading', { name: 'Acesso negado' })).toBeVisible();
});
