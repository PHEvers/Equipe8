import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-confirm-delete-modal',
  standalone: true,
  template: `
    @if (open()) {
      <div
        class="modal fade show d-block gmud-modal-backdrop"
        tabindex="-1"
        role="dialog"
        aria-modal="true"
        aria-labelledby="confirmDeleteModalTitle"
      >
        <div class="modal-dialog modal-dialog-centered">
          <div class="modal-content shadow-lg">
            <div class="modal-header">
              <h2 class="modal-title h6 fw-bold mb-0 text-danger" id="confirmDeleteModalTitle">
                <i class="bi bi-exclamation-octagon me-2"></i>{{ title() }}
              </h2>
              <button
                type="button"
                class="btn-close"
                aria-label="Fechar"
                [disabled]="deleting()"
                (click)="cancelled.emit()"
              ></button>
            </div>
            <div class="modal-body">
              @if (errorMessage()) {
                <div class="alert alert-danger py-2 small mb-3" role="alert">
                  {{ errorMessage() }}
                </div>
              }
              <p class="mb-2">{{ message() }}</p>
              @if (recordLabel()) {
                <div class="p-2 rounded border gmud-border bg-body-tertiary fw-semibold small">
                  {{ recordLabel() }}
                </div>
              }
            </div>
            <div class="modal-footer">
              <button
                type="button"
                class="btn btn-outline-secondary btn-sm"
                [disabled]="deleting()"
                (click)="cancelled.emit()"
              >
                Cancelar
              </button>
              <button
                type="button"
                class="btn btn-danger btn-sm"
                [disabled]="deleting()"
                (click)="confirmed.emit()"
              >
                @if (deleting()) {
                  <span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>
                  Excluindo...
                } @else {
                  <i class="bi bi-trash me-1"></i>Confirmar exclusão
                }
              </button>
            </div>
          </div>
        </div>
      </div>
    }
  `,
})
export class ConfirmDeleteModalComponent {
  readonly open = input(false);
  readonly title = input('Confirmar exclusão');
  readonly message = input('Tem certeza de que deseja excluir este registro? Esta ação não poderá ser desfeita.');
  readonly recordLabel = input('');
  readonly deleting = input(false);
  readonly errorMessage = input('');

  readonly confirmed = output<void>();
  readonly cancelled = output<void>();
}
