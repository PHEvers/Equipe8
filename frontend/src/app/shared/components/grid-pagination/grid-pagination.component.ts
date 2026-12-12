import { Component, computed, input, output } from '@angular/core';

export const GMUD_PAGE_SIZE_OPTIONS = [20, 50, 100, 200] as const;

@Component({
  selector: 'app-grid-pagination',
  standalone: true,
  template: `
    <div class="p-3 border-top gmud-border d-flex flex-column flex-md-row justify-content-between align-items-center gap-2 small">
      <div class="d-flex align-items-center gap-2">
        <span class="text-body-secondary">{{ summaryText() }}</span>
        <select
          class="form-select form-select-sm"
          style="width: auto;"
          aria-label="Registros por página"
          [value]="pageSize()"
          (change)="onSizeSelect($event)"
        >
          @for (option of pageSizeOptions; track option) {
            <option [value]="option" [selected]="option === pageSize()">{{ option }} / pág.</option>
          }
        </select>
      </div>

      @if (totalPages() > 0) {
        <nav aria-label="Paginação da Grid">
          <ul class="pagination pagination-sm mb-0">
            <li class="page-item" [class.disabled]="page() <= 0 || loading()">
              <button
                type="button"
                class="page-link"
                aria-label="Primeira página"
                [disabled]="page() <= 0 || loading()"
                (click)="goToPage(0)"
              >
                &laquo;
              </button>
            </li>
            <li class="page-item" [class.disabled]="page() <= 0 || loading()">
              <button
                type="button"
                class="page-link"
                aria-label="Página anterior"
                [disabled]="page() <= 0 || loading()"
                (click)="goToPage(page() - 1)"
              >
                &lsaquo;
              </button>
            </li>

            @for (pageNumber of visiblePages(); track pageNumber) {
              <li class="page-item" [class.active]="pageNumber === page()">
                <button
                  type="button"
                  class="page-link"
                  [disabled]="loading()"
                  (click)="goToPage(pageNumber)"
                >
                  {{ pageNumber + 1 }}
                </button>
              </li>
            }

            <li class="page-item" [class.disabled]="page() >= totalPages() - 1 || loading()">
              <button
                type="button"
                class="page-link"
                aria-label="Próxima página"
                [disabled]="page() >= totalPages() - 1 || loading()"
                (click)="goToPage(page() + 1)"
              >
                &rsaquo;
              </button>
            </li>
            <li class="page-item" [class.disabled]="page() >= totalPages() - 1 || loading()">
              <button
                type="button"
                class="page-link"
                aria-label="Última página"
                [disabled]="page() >= totalPages() - 1 || loading()"
                (click)="goToPage(totalPages() - 1)"
              >
                &raquo;
              </button>
            </li>
          </ul>
        </nav>
      }
    </div>
  `,
})
export class GridPaginationComponent {
  readonly pageSizeOptions = GMUD_PAGE_SIZE_OPTIONS;

  readonly page = input(0);
  readonly pageSize = input(20);
  readonly totalElements = input(0);
  readonly totalPages = input(0);
  readonly currentCount = input(0);
  readonly loading = input(false);

  readonly pageChange = output<number>();
  readonly pageSizeChange = output<number>();

  readonly summaryText = computed(() => {
    const total = this.totalElements();
    const count = this.currentCount();
    if (total === 0 || count === 0) {
      return 'Exibindo 0–0 de 0 registros';
    }
    const start = this.page() * this.pageSize() + 1;
    const end = Math.min(start + count - 1, total);
    return `Exibindo ${start}–${end} de ${total} registros`;
  });

  readonly visiblePages = computed<number[]>(() => {
    const total = this.totalPages();
    if (total <= 0) {
      return [];
    }
    const current = this.page();
    const maxButtons = 5;
    let start = Math.max(0, current - 2);
    const end = Math.min(total - 1, start + maxButtons - 1);
    start = Math.max(0, end - maxButtons + 1);

    const pages: number[] = [];
    for (let i = start; i <= end; i++) {
      pages.push(i);
    }
    return pages;
  });

  goToPage(nextPage: number): void {
    if (nextPage < 0 || nextPage >= this.totalPages() || nextPage === this.page()) {
      return;
    }
    this.pageChange.emit(nextPage);
  }

  onSizeSelect(event: Event): void {
    const select = event.target as HTMLSelectElement | null;
    const parsed = Number(select?.value);
    if (!Number.isNaN(parsed) && parsed > 0) {
      this.pageSizeChange.emit(parsed);
    }
  }
}
