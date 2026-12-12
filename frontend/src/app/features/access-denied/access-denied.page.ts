import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-access-denied-page',
  standalone: true,
  imports: [RouterLink],
  template: `
    <section class="gmud-card mx-auto p-4 p-md-5 text-center" style="max-width: 640px">
      <i class="bi bi-shield-lock text-warning display-5" aria-hidden="true"></i>
      <h1 class="h3 mt-3">Acesso negado</h1>
      <p class="text-body-secondary">Seu usuário não possui acesso a este recurso do GMUD.</p>
      <a routerLink="/" class="btn btn-primary">Voltar ao Dashboard</a>
    </section>
  `,
})
export class AccessDeniedPage {}
