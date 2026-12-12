import { HttpErrorResponse, provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { UnitContextService } from '../services/unit-context.service';
import { errorInterceptor, extractApiError } from './error.interceptor';

describe('error interceptor helpers', () => {
  it('normalizes API and HTTP errors', () => {
    const apiError = extractApiError(new HttpErrorResponse({ status: 409, error: { status: 409, mensagem: 'Duplicado' } }));
    expect(apiError).toMatchObject({ status: 409, erro: 'Conflito de dados', mensagem: 'Duplicado' });
    expect(extractApiError(new HttpErrorResponse({ status: 0 })).mensagem).toContain('Sem comunicação');
  });

  it('redirects forbidden responses to the access-denied page', () => {
    const auth = { refreshAccessToken: vi.fn().mockResolvedValue(false), logout: vi.fn() };
    const units = { clear: vi.fn() };
    TestBed.configureTestingModule({ providers: [provideRouter([]), provideHttpClient(withInterceptors([errorInterceptor])), provideHttpClientTesting(), { provide: AuthService, useValue: auth }, { provide: UnitContextService, useValue: units }] });
    const http = TestBed.inject(HttpClient); const controller = TestBed.inject(HttpTestingController); const router = TestBed.inject(Router);
    const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    http.get('/api/private').subscribe({ error: () => undefined });
    controller.expectOne('/api/private').flush({}, { status: 403, statusText: 'Forbidden' });
    expect(navigate).toHaveBeenCalledWith(['/acesso-negado']);
    controller.verify();
  });
});
