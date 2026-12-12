import { Component, HostListener, input, output, signal } from '@angular/core';

@Component({
  selector: 'app-bootstrap-modal',
  standalone: true,
  template: `
    @if (open()) {
      <div
        class="modal fade show d-block gmud-modal-backdrop"
        tabindex="-1"
        role="dialog"
        aria-modal="true"
        [attr.aria-labelledby]="titleId()"
      >
        <div class="modal-dialog modal-dialog-scrollable" [class]="dialogSizeClass()">
          <div class="modal-content shadow-lg">
            <div class="modal-header">
              <h2 class="modal-title h6 fw-bold mb-0" [id]="titleId()">{{ title() }}</h2>
              <button
                type="button"
                class="btn-close"
                aria-label="Fechar modal"
                [disabled]="submitting()"
                (click)="requestClose()"
              ></button>
            </div>

            @if (confirmingDiscard()) {
              <div class="alert alert-warning rounded-0 border-start-0 border-end-0 mb-0 py-2 px-3 d-flex flex-wrap align-items-center justify-content-between gap-2 small">
                <span>
                  <i class="bi bi-exclamation-triangle-fill me-1"></i>
                  Existem alterações não salvas. Deseja descartar e fechar?
                </span>
                <div class="d-flex gap-2">
                  <button
                    type="button"
                    class="btn btn-outline-secondary btn-sm"
                    (click)="confirmingDiscard.set(false)"
                  >
                    Continuar editando
                  </button>
                  <button
                    type="button"
                    class="btn btn-warning btn-sm"
                    (click)="confirmDiscardAndClose()"
                  >
                    Descartar alterações
                  </button>
                </div>
              </div>
            }

            <div class="modal-body">
              <ng-content />
            </div>

            <div class="modal-footer">
              <ng-content select="[modal-footer]" />
            </div>
          </div>
        </div>
      </div>
    }
  `,
})
export class BootstrapModalComponent {
  readonly open = input(false);
  readonly title = input('');
  readonly titleId = input('gmudModalTitle');
  readonly size = input<'sm' | 'md' | 'lg' | 'xl'>('lg');
  readonly dirty = input(false);
  readonly submitting = input(false);

  readonly closed = output<void>();

  readonly confirmingDiscard = signal(false);

  dialogSizeClass(): string {
    switch (this.size()) {
      case 'sm':
        return 'modal-sm';
      case 'xl':
        return 'modal-xl';
      case 'lg':
        return 'modal-lg';
      default:
        return '';
    }
  }

  @HostListener('document:keydown.escape')
  onEscapeKey(): void {
    if (this.open() && !this.submitting()) {
      this.requestClose();
    }
  }

  requestClose(): void {
    if (this.submitting()) {
      return;
    }
    if (this.dirty() && !this.confirmingDiscard()) {
      this.confirmingDiscard.set(true);
      return;
    }
    this.confirmingDiscard.set(false);
    this.closed.emit();
  }

  confirmDiscardAndClose(): void {
    this.confirmingDiscard.set(false);
    this.closed.emit();
  }
}
