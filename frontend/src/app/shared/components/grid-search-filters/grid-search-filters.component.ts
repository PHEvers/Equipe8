import { Component, DestroyRef, inject, input, output } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Subject, debounceTime, distinctUntilChanged } from 'rxjs';

@Component({
  selector: 'app-grid-search-filters',
  standalone: true,
  imports: [FormsModule],
  template: `
    <section class="gmud-card p-3 mb-3">
      <div class="row g-3 align-items-end">
        <div class="col-12 col-lg-4">
          <label [for]="searchInputId()" class="form-label small fw-semibold mb-1">
            {{ searchLabel() }}
          </label>
          <div class="input-group input-group-sm">
            <span class="input-group-text"><i class="bi bi-search"></i></span>
            <input
              [id]="searchInputId()"
              type="text"
              class="form-control"
              [placeholder]="searchPlaceholder()"
              [ngModel]="searchValue()"
              (ngModelChange)="onSearchInput($event)"
              (keydown.enter)="applyFilters.emit()"
            />
            @if (searchValue()) {
              <button
                type="button"
                class="btn btn-outline-secondary"
                title="Limpar pesquisa"
                aria-label="Limpar pesquisa"
                (click)="clearSearch()"
              >
                <i class="bi bi-x-lg"></i>
              </button>
            }
          </div>
        </div>

        <ng-content />
      </div>

      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mt-3 pt-3 border-top gmud-border">
        <div class="d-flex flex-wrap align-items-center gap-1 small text-body-secondary">
          @if (activeFilterLabels().length === 0) {
            <span>Nenhum filtro ativo.</span>
          } @else {
            <span class="me-1">Filtros ativos:</span>
            @for (badge of activeFilterLabels(); track badge) {
              <span class="badge text-bg-primary-subtle text-primary border border-primary-subtle">
                {{ badge }}
              </span>
            }
          }
        </div>

        <div class="d-flex gap-2">
          <button type="button" class="btn btn-primary btn-sm" (click)="applyFilters.emit()">
            <i class="bi bi-funnel me-1"></i>Filtrar
          </button>
          <button type="button" class="btn btn-outline-secondary btn-sm" (click)="clearFilters.emit()">
            <i class="bi bi-eraser me-1"></i>Limpar filtros
          </button>
        </div>
      </div>
    </section>
  `,
})
export class GridSearchFiltersComponent {
  private readonly destroyRef = inject(DestroyRef);
  private readonly searchInput$ = new Subject<string>();

  readonly searchInputId = input('gridSearchInput');
  readonly searchLabel = input('Pesquisa geral');
  readonly searchPlaceholder = input('Digite para pesquisar...');
  readonly searchValue = input('');
  readonly activeFilterLabels = input<readonly string[]>([]);

  readonly searchValueChange = output<string>();
  readonly debouncedSearchChange = output<string>();
  readonly applyFilters = output<void>();
  readonly clearFilters = output<void>();

  constructor() {
    this.searchInput$
      .pipe(debounceTime(350), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((term) => {
        this.debouncedSearchChange.emit(term);
      });
  }

  onSearchInput(value: string): void {
    this.searchValueChange.emit(value);
    this.searchInput$.next(value.trim());
  }

  clearSearch(): void {
    this.searchValueChange.emit('');
    this.searchInput$.next('');
  }
}
