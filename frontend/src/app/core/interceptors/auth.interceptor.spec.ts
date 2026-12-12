import { provideHttpClient, withInterceptors, HttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import { authInterceptor } from './auth.interceptor';

describe('authInterceptor', () => {
  let http: HttpClient; let controller: HttpTestingController;
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting(), { provide: AuthService, useValue: { getAccessToken: () => 'access-123' } }] });
    http = TestBed.inject(HttpClient); controller = TestBed.inject(HttpTestingController);
  });
  afterEach(() => controller.verify());

  it('adds a bearer token to protected calls', () => {
    http.get('/api/v1/projetos').subscribe();
    const request = controller.expectOne('/api/v1/projetos');
    expect(request.request.headers.get('Authorization')).toBe('Bearer access-123');
    request.flush({});
  });

  it('does not attach the access token to login or refresh', () => {
    http.post('/api/v1/auth/login', {}).subscribe();
    const request = controller.expectOne('/api/v1/auth/login');
    expect(request.request.headers.has('Authorization')).toBe(false);
    request.flush({});
  });
});
