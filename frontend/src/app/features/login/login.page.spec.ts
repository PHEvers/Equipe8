import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';
import { LoginPage } from './login.page';

describe('LoginPage', () => {
  it('validates credentials, authenticates, and navigates to the dashboard', async () => {
    const auth = { login: vi.fn().mockResolvedValue({ accessToken: 'token' }), error: () => null };
    TestBed.configureTestingModule({ imports: [LoginPage], providers: [provideRouter([]), { provide: AuthService, useValue: auth }] });
    const router = TestBed.inject(Router); const navigate = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(LoginPage); fixture.detectChanges(); const page = fixture.componentInstance as any;
    expect(page.form.invalid).toBe(true);
    page.form.setValue({ username: 'ana', password: 'senha' });
    await page.submit();
    expect(auth.login).toHaveBeenCalledWith({ username: 'ana', password: 'senha' });
    expect(navigate).toHaveBeenCalledWith(['/']);
    expect(page.loading()).toBe(false);
  });

  it('shows the backend authentication error', async () => {
    const auth = { login: vi.fn().mockRejectedValue(new Error('401')), error: () => ({ mensagem: 'Credenciais inválidas' }) };
    TestBed.configureTestingModule({ imports: [LoginPage], providers: [provideRouter([]), { provide: AuthService, useValue: auth }] });
    const fixture = TestBed.createComponent(LoginPage); const page = fixture.componentInstance as any;
    page.form.setValue({ username: 'ana', password: 'wrong' }); await page.submit(); fixture.detectChanges();
    expect(page.error()).toBe('Credenciais inválidas');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Credenciais inválidas');
  });
});
