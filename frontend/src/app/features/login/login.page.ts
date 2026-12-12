import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/auth/auth.service';

@Component({
  selector: 'app-login-page', standalone: true, imports: [ReactiveFormsModule],
  template: `
    <main class="login-screen">
      <section class="login-card gmud-card" aria-labelledby="login-title">
        <div class="d-flex align-items-center gap-3 mb-5"><span class="gmud-brand-badge">G</span><div><div class="fw-bold fs-5">GMUD</div><div class="small text-body-secondary">Gestão e Governança</div></div></div>
        <p class="text-primary text-uppercase small fw-bold mb-1">Bem-vindo</p>
        <h1 id="login-title" class="h3 fw-bold mb-2">Acesse sua conta</h1>
        <p class="text-body-secondary mb-4">Entre para acompanhar projetos, equipes e horas.</p>
        @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }
        <form [formGroup]="form" (ngSubmit)="submit()">
          <div class="mb-3"><label for="username" class="form-label">Usuário</label><input id="username" class="form-control form-control-lg" autocomplete="username" formControlName="username" placeholder="Seu usuário"></div>
          <div class="mb-4"><label for="password" class="form-label">Senha</label><input id="password" type="password" class="form-control form-control-lg" autocomplete="current-password" formControlName="password" placeholder="Sua senha"></div>
          <button class="btn btn-primary btn-lg w-100" type="submit" [disabled]="form.invalid || loading()">@if (loading()) { <span class="spinner-border spinner-border-sm me-2"></span>Entrando… } @else { Entrar <i class="bi bi-arrow-right ms-2"></i> }</button>
        </form>
        <div class="login-security small text-body-secondary mt-4"><i class="bi bi-shield-lock me-2"></i>Acesso protegido pela autenticação segura do GMUD.</div>
      </section>
    </main>
  `,
  styles: [`.login-screen{min-height:100vh;display:grid;place-items:center;padding:1.5rem;background:radial-gradient(ellipse at 20% 10%,rgba(29,78,216,.10),transparent 38%),var(--gmud-bg-app)}.login-card{width:min(100%,460px);padding:2.5rem}.login-security{border-top:1px solid var(--gmud-border);padding-top:1rem}@media(max-width:480px){.login-card{padding:1.5rem}}`],
})
export class LoginPage {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);
  protected readonly loading = signal(false);
  protected readonly error = signal('');
  protected readonly form = this.fb.nonNullable.group({ username: ['', Validators.required], password: ['', Validators.required] });

  protected async submit(): Promise<void> {
    if (this.form.invalid || this.loading()) return;
    this.loading.set(true); this.error.set('');
    try { await this.auth.login(this.form.getRawValue()); await this.router.navigate(['/']); }
    catch { this.error.set(this.auth.error()?.mensagem ?? 'Não foi possível acessar o sistema.'); }
    finally { this.loading.set(false); }
  }
}
