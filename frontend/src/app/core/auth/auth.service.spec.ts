import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from './auth.service';

const tokenFor = (role: string) => `header.${btoa(JSON.stringify({ role }))}.signature`;
const tokenResponse = (role = 'ROLE_ADMIN') => ({ accessToken: tokenFor(role), refreshToken: 'refresh-token', tokenType: 'Bearer', expiresIn: 3600, username: 'ana', role });

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;
  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])] });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => { http.verify(); localStorage.clear(); });

  it('logs in, derives the user role, and persists the session', async () => {
    const result = service.login({ username: 'ana', password: 'secret' });
    const request = http.expectOne('/api/v1/auth/login');
    expect(request.request.method).toBe('POST');
    request.flush(tokenResponse());
    await expect(result).resolves.toMatchObject({ username: 'ana' });
    expect(service.isAuthenticated()).toBe(true);
    expect(service.hasPermission('ADMIN_GERIR')).toBe(true);
    expect(service.userInitials()).toBe('AN');
    expect(JSON.parse(localStorage.getItem('gmud.session')!).refreshToken).toBe('refresh-token');
  });

  it('reports login errors and leaves the user signed out', async () => {
    const result = service.login({ username: 'ana', password: 'wrong' });
    http.expectOne('/api/v1/auth/login').flush({ mensagem: 'Credenciais inválidas' }, { status: 401, statusText: 'Unauthorized' });
    await expect(result).rejects.toBeTruthy();
    expect(service.isAuthenticated()).toBe(false);
    expect(service.error()?.mensagem).toBe('Credenciais inválidas');
  });

  it('restores a persisted session and refreshes its access token', async () => {
    const login = service.login({ username: 'ana', password: 'secret' });
    http.expectOne('/api/v1/auth/login').flush(tokenResponse('ROLE_GESTOR'));
    await login;
    const refresh = service.refreshAccessToken();
    const request = http.expectOne('/api/v1/auth/refresh');
    expect(request.request.body).toEqual({ refreshToken: 'refresh-token' });
    request.flush({ ...tokenResponse('ROLE_GESTOR'), accessToken: 'refreshed-access' });
    await expect(refresh).resolves.toBe(true);
    expect(service.getAccessToken()).toBe('refreshed-access');
    expect(service.hasPermission('PROJETO_ESCREVER')).toBe(true);
  });

  it('logs out and removes stored credentials', async () => {
    const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const result = service.login({ username: 'ana', password: 'secret' });
    http.expectOne('/api/v1/auth/login').flush(tokenResponse());
    await result;
    service.logout();
    expect(service.isAuthenticated()).toBe(false);
    expect(service.getAccessToken()).toBeNull();
    expect(localStorage.getItem('gmud.session')).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/login']);
  });
});
