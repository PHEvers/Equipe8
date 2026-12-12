import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, of, Subject, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UnidadeNegocio, UnidadeNegocioRequest } from '../../core/models/gmud.models';
import { normalizePageResponse, PageResponse } from '../../core/models/page.model';
import { BootstrapModalComponent } from '../../shared/components/bootstrap-modal/bootstrap-modal.component';
import { ConfirmDeleteModalComponent } from '../../shared/components/confirm-delete-modal/confirm-delete-modal.component';
import { GridPaginationComponent } from '../../shared/components/grid-pagination/grid-pagination.component';
import { GridSearchFiltersComponent } from '../../shared/components/grid-search-filters/grid-search-filters.component';

interface UnitQuery {
  page: number;
  size: number;
  search: string;
  code: string;
  city: string;
  active: string;
}

@Component({
  selector: 'app-units-page',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    GridSearchFiltersComponent,
    GridPaginationComponent,
    BootstrapModalComponent,
    ConfirmDeleteModalComponent,
  ],
  template: `
    <section>
      <header class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-3">
        <div>
          <p class="text-primary text-uppercase small fw-bold letter-space mb-1">Administração</p>
          <h1 class="h3 fw-bold mb-1">Grid de Unidades de Negócio</h1>
          <p class="text-body-secondary mb-0">Consulte e mantenha as unidades registradas na API GMUD.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="openCreate()">
          <i class="bi bi-plus-lg me-2"></i>Nova unidade
        </button>
      </header>

      <app-grid-search-filters
        searchInputId="unitNameSearch"
        searchLabel="Pesquisa por nome"
        searchPlaceholder="Pesquisar pelo nome da unidade"
        [searchValue]="search()"
        [activeFilterLabels]="activeFilterLabels()"
        (searchValueChange)="search.set($event)"
        (debouncedSearchChange)="applySearch($event)"
        (applyFilters)="applyFilters()"
        (clearFilters)="clearFilters()"
      >
        <div class="col-6 col-md-2">
          <label for="unitCodeFilter" class="form-label small fw-semibold mb-1">Código</label>
          <input id="unitCodeFilter" class="form-control form-control-sm" [value]="codeFilter()" (input)="codeFilter.set(readValue($event))">
        </div>
        <div class="col-6 col-md-3">
          <label for="unitCityFilter" class="form-label small fw-semibold mb-1">Cidade / UF</label>
          <input id="unitCityFilter" class="form-control form-control-sm" [value]="cityFilter()" (input)="cityFilter.set(readValue($event))">
        </div>
        <div class="col-6 col-md-2">
          <label for="unitActiveFilter" class="form-label small fw-semibold mb-1">Ativo</label>
          <select id="unitActiveFilter" class="form-select form-select-sm" [value]="activeFilter()" (change)="activeFilter.set(readValue($event))">
            <option value="">Todos</option><option value="true">Sim</option><option value="false">Não</option>
          </select>
        </div>
      </app-grid-search-filters>

      <section class="gmud-card overflow-hidden" aria-label="Unidades de negócio encontradas">
        @if (error()) {
          <div class="alert alert-danger m-3 mb-0" role="alert">
            <i class="bi bi-exclamation-circle me-2"></i>{{ error() }}
            <button type="button" class="btn btn-sm btn-outline-danger ms-3" (click)="load()">Tentar novamente</button>
          </div>
        }
        @if (loading()) {
          <div class="p-5 text-center text-body-secondary" role="status">
            <span class="spinner-border spinner-border-sm text-primary me-2" aria-hidden="true"></span>Carregando unidades…
          </div>
        } @else if (!error() && units().length === 0) {
          <div class="text-center py-5 px-3">
            <span class="empty-icon"><i class="bi bi-buildings"></i></span>
            <h2 class="h6 fw-bold mt-3">Nenhuma unidade encontrada</h2>
            <p class="small text-body-secondary mb-0">Ajuste os filtros ou cadastre uma unidade.</p>
          </div>
        } @else if (!loading()) {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead><tr>
                <th scope="col">Unidade</th><th scope="col">Cidade / UF</th>
                <th scope="col">Centro de custo</th><th scope="col">Status</th>
                <th scope="col" class="text-end">Ações</th>
              </tr></thead>
              <tbody>
                @for (unit of units(); track unit.id) {
                  <tr>
                    <td><div class="fw-semibold">{{ unit.nome }}</div><small class="text-body-secondary">{{ unit.codigo }}</small></td>
                    <td>{{ unit.cidadeUf || '—' }}</td>
                    <td>{{ unit.centroCustoPadrao || '—' }}</td>
                    <td>@if (unit.ativo) { <span class="badge text-bg-success-subtle text-success">Ativo</span> } @else { <span class="badge text-bg-secondary">Inativo</span> }</td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-secondary me-1" [attr.aria-label]="'Editar ' + unit.nome" (click)="openEdit(unit)"><i class="bi bi-pencil"></i></button>
                      <button type="button" class="btn btn-sm btn-outline-danger" [attr.aria-label]="'Excluir ' + unit.nome" (click)="askDelete(unit)"><i class="bi bi-trash"></i></button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
        <app-grid-pagination
          [page]="page()" [pageSize]="pageSize()" [totalElements]="totalElements()"
          [totalPages]="totalPages()" [currentCount]="units().length" [loading]="loading()"
          (pageChange)="changePage($event)" (pageSizeChange)="changePageSize($event)"
        />
      </section>
    </section>

    <app-bootstrap-modal
      [open]="modalOpen()" [title]="editing() ? 'Editar unidade' : 'Nova unidade'"
      titleId="unitFormTitle" [dirty]="form.dirty" [submitting]="saving()" (closed)="closeModal()"
    >
      <form [formGroup]="form" (ngSubmit)="save()" id="unitForm" class="row g-3">
        <div class="col-12 col-md-4">
          <label for="unitCode" class="form-label">Código *</label>
          <input id="unitCode" class="form-control" formControlName="codigo" maxlength="50" [class.is-invalid]="invalid('codigo')">
          <div class="invalid-feedback">Informe o código da unidade.</div>
        </div>
        <div class="col-12 col-md-8">
          <label for="unitName" class="form-label">Nome *</label>
          <input id="unitName" class="form-control" formControlName="nome" maxlength="150" [class.is-invalid]="invalid('nome')">
          <div class="invalid-feedback">Informe o nome da unidade.</div>
        </div>
        <div class="col-12 col-md-6"><label for="unitCity" class="form-label">Cidade / UF</label><input id="unitCity" class="form-control" formControlName="cidadeUf" maxlength="100"></div>
        <div class="col-12 col-md-6"><label for="unitCostCenter" class="form-label">Centro de custo padrão</label><input id="unitCostCenter" class="form-control" formControlName="centroCustoPadrao" maxlength="50"></div>
        <div class="col-12"><label for="unitDescription" class="form-label">Descrição</label><textarea id="unitDescription" class="form-control" rows="3" formControlName="descricao"></textarea></div>
        <div class="col-12"><div class="form-check"><input id="unitEnabled" class="form-check-input" type="checkbox" formControlName="ativo"><label for="unitEnabled" class="form-check-label">Unidade ativa</label></div></div>
      </form>
      @if (saveError()) { <div class="alert alert-danger mt-3 mb-0" role="alert">{{ saveError() }}</div> }
      <div modal-footer class="d-flex gap-2">
        <button type="button" class="btn btn-outline-secondary" [disabled]="saving()" (click)="closeModal()">Cancelar</button>
        <button type="submit" form="unitForm" class="btn btn-primary" [disabled]="saving()">
          @if (saving()) { <span class="spinner-border spinner-border-sm me-1"></span>Salvando… } @else { Salvar unidade }
        </button>
      </div>
    </app-bootstrap-modal>

    <app-confirm-delete-modal
      [open]="deleteTarget() !== null" title="Excluir unidade"
      [recordLabel]="deleteTarget()?.codigo + ' — ' + deleteTarget()?.nome"
      message="Confirma a exclusão desta unidade? A API pode recusar a operação quando houver registros vinculados."
      [deleting]="deleting()" [errorMessage]="deleteError()"
      (cancelled)="deleteTarget.set(null)" (confirmed)="deleteUnit()"
    />
  `,
})
export class UnitsPage {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly query$ = new Subject<UnitQuery>();
  private readonly baseUrl = `${environment.apiBaseUrl}/unidades-negocio`;

  protected readonly units = signal<UnidadeNegocio[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly deleting = signal(false);
  protected readonly error = signal('');
  protected readonly saveError = signal('');
  protected readonly deleteError = signal('');
  protected readonly modalOpen = signal(false);
  protected readonly editing = signal(false);
  protected readonly deleteTarget = signal<UnidadeNegocio | null>(null);
  protected readonly page = signal(0);
  protected readonly pageSize = signal(20);
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly search = signal('');
  protected readonly codeFilter = signal('');
  protected readonly cityFilter = signal('');
  protected readonly activeFilter = signal('');
  protected readonly activeFilterLabels = signal<string[]>([]);
  private editingId: string | null = null;

  protected readonly form = this.fb.nonNullable.group({
    codigo: ['', [Validators.required, Validators.maxLength(50)]],
    nome: ['', [Validators.required, Validators.maxLength(150)]],
    cidadeUf: ['', Validators.maxLength(100)],
    centroCustoPadrao: ['', Validators.maxLength(50)],
    descricao: [''],
    ativo: [true],
  });

  constructor() {
    this.query$.pipe(
      switchMap((query) => {
        this.loading.set(true);
        this.error.set('');
        return this.http.get<PageResponse<UnidadeNegocio>>(this.baseUrl, {
          params: this.toParams(query),
        }).pipe(catchError((error: unknown) => {
          this.error.set(errorMessage(error));
          return of(null);
        }));
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe((raw) => {
      if (raw) {
        const result = normalizePageResponse(raw, this.pageSize());
        this.units.set(result.content);
        this.totalElements.set(result.totalElements);
        this.totalPages.set(result.totalPages);
        this.page.set(result.number);
        if (result.empty && result.number > 0 && result.number >= result.totalPages) {
          this.page.set(Math.max(0, result.totalPages - 1));
          this.load();
          return;
        }
      }
      this.loading.set(false);
    });
    this.load();
  }

  protected load(): void {
    this.query$.next({
      page: this.page(), size: this.pageSize(), search: this.search().trim(),
      code: this.codeFilter().trim(), city: this.cityFilter().trim(), active: this.activeFilter(),
    });
  }

  protected applySearch(value: string): void {
    this.search.set(value);
    this.page.set(0);
    this.load();
  }

  protected applyFilters(): void {
    this.page.set(0);
    this.activeFilterLabels.set([
      this.codeFilter() ? `Código: ${this.codeFilter()}` : '',
      this.cityFilter() ? `Cidade / UF: ${this.cityFilter()}` : '',
      this.activeFilter() ? `Ativo: ${this.activeFilter() === 'true' ? 'Sim' : 'Não'}` : '',
    ].filter(Boolean));
    this.load();
  }

  protected clearFilters(): void {
    this.search.set('');
    this.codeFilter.set('');
    this.cityFilter.set('');
    this.activeFilter.set('');
    this.activeFilterLabels.set([]);
    this.page.set(0);
    this.load();
  }

  protected changePage(page: number): void { this.page.set(page); this.load(); }
  protected changePageSize(size: number): void { this.pageSize.set(size); this.page.set(0); this.load(); }
  protected readValue(event: Event): string { return (event.target as HTMLInputElement | HTMLSelectElement).value; }

  protected openCreate(): void {
    this.editing.set(false);
    this.editingId = null;
    this.saveError.set('');
    this.form.reset({ codigo: '', nome: '', cidadeUf: '', centroCustoPadrao: '', descricao: '', ativo: true });
    this.modalOpen.set(true);
  }

  protected openEdit(unit: UnidadeNegocio): void {
    this.editing.set(true);
    this.editingId = unit.id;
    this.saveError.set('');
    this.form.reset({
      codigo: unit.codigo, nome: unit.nome, cidadeUf: unit.cidadeUf ?? '',
      centroCustoPadrao: unit.centroCustoPadrao ?? '', descricao: unit.descricao ?? '', ativo: unit.ativo,
    });
    this.modalOpen.set(true);
  }

  protected closeModal(): void { if (!this.saving()) this.modalOpen.set(false); }

  protected invalid(control: keyof typeof this.form.controls): boolean {
    const field = this.form.controls[control];
    return field.invalid && (field.dirty || field.touched);
  }

  protected save(): void {
    if (this.form.invalid || this.saving()) { this.form.markAllAsTouched(); return; }
    const value = this.form.getRawValue();
    const request: UnidadeNegocioRequest = {
      codigo: value.codigo.trim(), nome: value.nome.trim(),
      cidadeUf: value.cidadeUf.trim() || null, centroCustoPadrao: value.centroCustoPadrao.trim() || null,
      descricao: value.descricao.trim() || null, ativo: value.ativo,
    };
    const id = this.editingId;
    this.saving.set(true);
    const operation = id
      ? this.http.put<UnidadeNegocio>(`${this.baseUrl}/${id}`, request)
      : this.http.post<UnidadeNegocio>(this.baseUrl, request);
    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => { this.saving.set(false); this.modalOpen.set(false); if (!id) this.page.set(0); this.load(); },
      error: (error: unknown) => { this.saving.set(false); this.saveError.set(errorMessage(error)); },
    });
  }

  protected askDelete(unit: UnidadeNegocio): void { this.deleteError.set(''); this.deleteTarget.set(unit); }

  protected deleteUnit(): void {
    const unit = this.deleteTarget();
    if (!unit || this.deleting()) return;
    this.deleting.set(true);
    this.http.delete<void>(`${this.baseUrl}/${unit.id}`).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => { this.deleting.set(false); this.deleteTarget.set(null); this.load(); },
      error: (error: unknown) => { this.deleting.set(false); this.deleteError.set(errorMessage(error)); },
    });
  }

  private toParams(query: UnitQuery): HttpParams {
    let params = new HttpParams().set('page', query.page).set('size', query.size).set('sort', 'nome,asc');
    if (query.search) params = params.set('nome', query.search);
    if (query.code) params = params.set('codigo', query.code);
    if (query.city) params = params.set('sigla', query.city);
    if (query.active) params = params.set('ativo', query.active);
    return params;
  }
}

function errorMessage(error: unknown): string {
  if (typeof error === 'object' && error !== null && 'mensagem' in error && typeof error.mensagem === 'string') {
    return error.mensagem;
  }
  return 'Não foi possível concluir a operação no servidor GMUD.';
}
