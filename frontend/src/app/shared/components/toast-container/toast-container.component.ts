import { Component, inject } from '@angular/core';
import { ToastService, ToastVariant } from '../../services/toast.service';

@Component({
  selector: 'app-toast-container',
  standalone: true,
  template: `
    <div
      class="toast-container position-fixed bottom-0 end-0 p-3"
      style="z-index: 1090;"
      aria-live="polite"
      aria-atomic="true"
    >
      @for (toast of toastService.toasts(); track toast.id) {
        <div class="toast show align-items-center border-0 mb-2 shadow" [class]="variantClass(toast.variant)" role="status">
          <div class="d-flex">
            <div class="toast-body d-flex align-items-start gap-2">
              <i class="bi" [class]="iconClass(toast.variant)"></i>
              <div>
                <div class="fw-semibold">{{ toast.title }}</div>
                <div class="small">{{ toast.message }}</div>
              </div>
            </div>
            <button
              type="button"
              class="btn-close btn-close-white me-2 m-auto"
              aria-label="Fechar notificação"
              (click)="toastService.dismiss(toast.id)"
            ></button>
          </div>
        </div>
      }
    </div>
  `,
})
export class ToastContainerComponent {
  readonly toastService = inject(ToastService);

  variantClass(variant: ToastVariant): string {
    return `text-bg-${variant}`;
  }

  iconClass(variant: ToastVariant): string {
    switch (variant) {
      case 'success':
        return 'bi-check-circle-fill';
      case 'danger':
        return 'bi-exclamation-octagon-fill';
      case 'warning':
        return 'bi-exclamation-triangle-fill';
      default:
        return 'bi-info-circle-fill';
    }
  }
}
