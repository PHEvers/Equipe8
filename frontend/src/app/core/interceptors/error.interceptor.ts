import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, from, switchMap, throwError } from 'rxjs';
import { AuthService } from '../auth/auth.service';
import { ApiError } from '../models/api-error.model';
import { UnitContextService } from '../services/unit-context.service';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  const authService = inject(AuthService);
  const unitContext = inject(UnitContextService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      const apiError = extractApiError(error);

      if (error.status === 0) {
        return throwError(() => apiError);
      }

      if (error.status === 401 && !req.url.includes('/auth/')) {
        return from(authService.refreshAccessToken()).pipe(
          switchMap((refreshed) => {
            if (refreshed) {
              return next(req.clone({ setHeaders: { Authorization: `Bearer ${authService.getAccessToken()}` } }));
            }
            unitContext.clear();
            authService.logout();
            return throwError(() => apiError);
          }),
          catchError((refreshError) => throwError(() => refreshError)),
        );
      } else if (error.status === 403) {
        void router.navigate(['/acesso-negado']);
      }

      return throwError(() => apiError);
    }),
  );
};

export function extractApiError(error: HttpErrorResponse): ApiError {
  const body = error.error as Partial<ApiError> | null | undefined;
  if (body && typeof body.status === 'number' && typeof body.mensagem === 'string') {
    return {
      status: body.status,
      erro: body.erro ?? statusText(body.status),
      mensagem: body.mensagem,
      dataHora: body.dataHora ?? new Date().toISOString(),
    };
  }

  return {
    status: error.status || 0,
    erro: statusText(error.status),
    mensagem:
      (body && typeof body.mensagem === 'string' ? body.mensagem : null) ||
      (error.status === 0
        ? 'Sem comunicação com o servidor GMUD.'
        : error.message || 'Erro ao processar a requisição.'),
    dataHora: new Date().toISOString(),
  };
}

function statusText(status: number): string {
  switch (status) {
    case 400:
      return 'Requisição inválida';
    case 401:
      return 'Não autorizado';
    case 403:
      return 'Acesso negado';
    case 404:
      return 'Registro não encontrado';
    case 409:
      return 'Conflito de dados';
    case 500:
      return 'Erro interno do servidor';
    default:
      return 'Erro na comunicação';
  }
}
