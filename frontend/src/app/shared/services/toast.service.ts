import { Injectable, signal } from '@angular/core';

export type ToastVariant = 'success' | 'danger' | 'warning' | 'info';

export interface ToastMessage {
  id: number;
  variant: ToastVariant;
  title: string;
  message: string;
}

@Injectable({ providedIn: 'root' })
export class ToastService {
  private nextId = 1;
  private readonly toastsSignal = signal<ToastMessage[]>([]);

  readonly toasts = this.toastsSignal.asReadonly();

  show(variant: ToastVariant, title: string, message: string, durationMs = 4500): void {
    const id = this.nextId++;
    this.toastsSignal.update((list) => [...list, { id, variant, title, message }]);
    if (durationMs > 0) {
      setTimeout(() => this.dismiss(id), durationMs);
    }
  }

  success(message: string, title = 'Sucesso'): void {
    this.show('success', title, message);
  }

  error(message: string, title = 'Erro'): void {
    this.show('danger', title, message, 6000);
  }

  warning(message: string, title = 'Atenção'): void {
    this.show('warning', title, message, 5000);
  }

  info(message: string, title = 'Informação'): void {
    this.show('info', title, message);
  }

  dismiss(id: number): void {
    this.toastsSignal.update((list) => list.filter((item) => item.id !== id));
  }
}
