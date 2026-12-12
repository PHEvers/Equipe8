import { routes } from './app.routes';

describe('application routes', () => {
  it('registers public login and guarded app routes', () => {
    expect(routes.find((route) => route.path === 'login')?.canActivate).toBeDefined();
    const shell = routes.find((route) => route.path === '');
    expect(shell?.canActivate).toBeDefined();
    const children = shell?.children ?? [];
    expect(children.some((route) => route.path === '')).toBe(true);
    expect(children.find((route) => route.path === 'cadastros/:resource')?.loadComponent).toBeDefined();
    expect(children.find((route) => route.path === 'projetos')?.data?.['permissions']).toContain('PROJETO_LER');
  });
});
