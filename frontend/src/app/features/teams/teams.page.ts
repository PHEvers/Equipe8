import { HttpClient, HttpParams } from '@angular/common/http';
import { Component, DestroyRef, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { catchError, of, Subject, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Equipe, EquipeRequest, UnidadeNegocio } from '../../core/models/gmud.models';
import { normalizePageResponse, PageResponse } from '../../core/models/page.model';
import { UnitContextService } from '../../core/services/unit-context.service';
import { BootstrapModalComponent } from '../../shared/components/bootstrap-modal/bootstrap-modal.component';
import { ConfirmDeleteModalComponent } from '../../shared/components/confirm-delete-modal/confirm-delete-modal.component';
import { GridPaginationComponent } from '../../shared/components/grid-pagination/grid-pagination.component';
import { GridSearchFiltersComponent } from '../../shared/components/grid-search-filters/grid-search-filters.component';

interface TeamQuery {
  page: number;
  size: number;
  search: string;
  code: string;
  unitId: string;
  active: string;
}

@Component({
  selector: 'app-teams-page',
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
          <p class="text-primary text-uppercase small fw-bold letter-space mb-1">Organização</p>
          <h1 class="h3 fw-bold mb-1">Grid de Equipes</h1>
          <p class="text-body-secondary mb-0">Consulte equipes por unidade e mantenha seus dados cadastrais.</p>
        </div>
        <button type="button" class="btn btn-primary" [disabled]="units().length === 0" (click)="openCreate()">
          <i class="bi bi-plus-lg me-2"></i>Nova equipe
        </button>
      </header>

      @if (unitContext.loading()) {
        <div class="alert alert-info" role="status"><span class="spinner-border spinner-border-sm me-2"></span>Carregando unidades autorizadas…</div>
      } @else if (!unitContext.canViewAllUnits() && units().length === 0) {
        <div class="alert alert-warning" role="alert">{{ unitContext.error() || 'Nenhuma unidade de negócio vinculada ao usuário.' }}</div>
      } @else {
        <app-grid-search-filters
          searchInputId="teamNameSearch"
          searchLabel="Pesquisa por nome"
          searchPlaceholder="Pesquisar pelo nome da equipe"
          [searchValue]="search()"
          [activeFilterLabels]="activeFilterLabels()"
          (searchValueChange)="search.set($event)"
          (debouncedSearchChange)="applySearch($event)"
          (applyFilters)="applyFilters()"
          (clearFilters)="clearFilters()"
        >
          <div class="col-6 col-md-2">
            <label for="teamCodeFilter" class="form-label small fw-semibold mb-1">Código</label>
            <input id="teamCodeFilter" class="form-control form-control-sm" [value]="codeFilter()" (input)="codeFilter.set(readValue($event))">
          </div>
          <div class="col-12 col-md-4">
            <label for="teamUnitFilter" class="form-label small fw-semibold mb-1">Unidade de negócio</label>
            <select id="teamUnitFilter" class="form-select form-select-sm" [value]="unitFilter()" (change)="unitFilter.set(readValue($event))">
              @if (unitContext.canViewAllUnits()) { <option value="">Todas as unidades</option> }
              @for (unit of units(); track unit.id) { <option [value]="unit.id">{{ unit.codigo }} — {{ unit.nome }}</option> }
            </select>
          </div>
          <div class="col-6 col-md-2">
            <label for="teamActiveFilter" class="form-label small fw-semibold mb-1">Ativa</label>
            <select id="teamActiveFilter" class="form-select form-select-sm" [value]="activeFilter()" (change)="activeFilter.set(readValue($event))">
              <option value="">Todas</option><option value="true">Sim</option><option value="false">Não</option>
            </select>
          </div>
        </app-grid-search-filters>

        <section class="gmud-card overflow-hidden" aria-label="Equipes encontradas">
          @if (error()) {
            <div class="alert alert-danger m-3 mb-0" role="alert">
              <i class="bi bi-exclamation-circle me-2"></i>{{ error() }}
              <button type="button" class="btn btn-sm btn-outline-danger ms-3" (click)="load()">Tentar novamente</button>
            </div>
          }
          @if (loading()) {
            <div class="p-5 text-center text-body-secondary" role="status"><span class="spinner-border spinner-border-sm text-primary me-2"></span>Carregando equipes…</div>
          } @else if (!error() && teams().length === 0) {
            <div class="text-center py-5 px-3"><span class="empty-icon"><i class="bi bi-people"></i></span><h2 class="h6 fw-bold mt-3">Nenhuma equipe encontrada</h2><p class="small text-body-secondary mb-0">Ajuste os filtros ou cadastre uma equipe.</p></div>
          } @else if (!loading()) {
            <div class="table-responsive">
              <table class="table table-hover align-middle mb-0">
                <thead><tr><th scope="col">Equipe</th><th scope="col">Unidade</th><th scope="col">Descrição</th><th scope="col">Status</th><th scope="col" class="text-end">Ações</th></tr></thead>
                <tbody>
                  @for (team of teams(); track team.id) {
                    <tr>
                      <td><div class="fw-semibold">{{ team.nome }}</div><small class="text-body-secondary">{{ team.codigo }}</small></td>
                      <td>{{ unitName(team.unidadeNegocioId) }}</td><td>{{ team.descricao || '—' }}</td>
                      <td>@if (team.ativo) { <span class="badge text-bg-success-subtle text-success">Ativa</span> } @else { <span class="badge text-bg-secondary">Inativa</span> }</td>
                      <td class="text-end text-nowrap">
                        <button type="button" class="btn btn-sm btn-outline-secondary me-1" [attr.aria-label]="'Editar ' + team.nome" (click)="openEdit(team)"><i class="bi bi-pencil"></i></button>
                        <button type="button" class="btn btn-sm btn-outline-danger" [attr.aria-label]="'Excluir ' + team.nome" (click)="askDelete(team)"><i class="bi bi-trash"></i></button>
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }
          <app-grid-pagination [page]="page()" [pageSize]="pageSize()" [totalElements]="totalElements()" [totalPages]="totalPages()" [currentCount]="teams().length" [loading]="loading()" (pageChange)="changePage($event)" (pageSizeChange)="changePageSize($event)" />
        </section>
      }
    </section>

    <app-bootstrap-modal [open]="modalOpen()" [title]="editing() ? 'Editar equipe' : 'Nova equipe'" titleId="teamFormTitle" [dirty]="form.dirty" [submitting]="saving()" (closed)="closeModal()">
      <form [formGroup]="form" (ngSubmit)="save()" id="teamForm" class="row g-3">
        <div class="col-12"><label for="teamUnit" class="form-label">Unidade de negócio *</label><select id="teamUnit" class="form-select" formControlName="unidadeNegocioId" [class.is-invalid]="invalid('unidadeNegocioId')"><option value="">Selecione</option>@for (unit of units(); track unit.id) { <option [value]="unit.id">{{ unit.codigo }} — {{ unit.nome }}</option> }</select><div class="invalid-feedback">Selecione uma unidade permitida.</div></div>
        <div class="col-12 col-md-4"><label for="teamCode" class="form-label">Código *</label><input id="teamCode" class="form-control" formControlName="codigo" maxlength="50" [class.is-invalid]="invalid('codigo')"><div class="invalid-feedback">Informe o código.</div></div>
        <div class="col-12 col-md-8"><label for="teamName" class="form-label">Nome *</label><input id="teamName" class="form-control" formControlName="nome" maxlength="150" [class.is-invalid]="invalid('nome')"><div class="invalid-feedback">Informe o nome.</div></div>
        <div class="col-12"><label for="teamDescription" class="form-label">Descrição</label><textarea id="teamDescription" class="form-control" rows="3" formControlName="descricao"></textarea></div>
        <div class="col-12"><div class="form-check"><input id="teamActive" class="form-check-input" type="checkbox" formControlName="ativo"><label for="teamActive" class="form-check-label">Equipe ativa</label></div></div>
      </form>
      @if (saveError()) { <div class="alert alert-danger mt-3 mb-0" role="alert">{{ saveError() }}</div> }
      <div modal-footer class="d-flex gap-2"><button type="button" class="btn btn-outline-secondary" [disabled]="saving()" (click)="closeModal()">Cancelar</button><button type="submit" form="teamForm" class="btn btn-primary" [disabled]="saving()">@if (saving()) { <span class="spinner-border spinner-border-sm me-1"></span>Salvando… } @else { Salvar equipe }</button></div>
    </app-bootstrap-modal>

    <app-confirm-delete-modal [open]="deleteTarget() !== null" title="Excluir equipe" [recordLabel]="deleteTarget()?.codigo + ' — ' + deleteTarget()?.nome" message="Confirma a exclusão desta equipe? A API pode recusar a operação quando houver registros vinculados." [deleting]="deleting()" [errorMessage]="deleteError()" (cancelled)="deleteTarget.set(null)" (confirmed)="deleteTeam()" />
  `,
})
export class TeamsPage {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly query$ = new Subject<TeamQuery>();
  private readonly baseUrl = `${environment.apiBaseUrl}/equipes`;
  protected readonly unitContext = inject(UnitContextService);

  protected readonly teams = signal<Equipe[]>([]);
  protected readonly units = signal<UnidadeNegocio[]>([]);
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly deleting = signal(false);
  protected readonly error = signal('');
  protected readonly saveError = signal('');
  protected readonly deleteError = signal('');
  protected readonly modalOpen = signal(false);
  protected readonly editing = signal(false);
  protected readonly deleteTarget = signal<Equipe | null>(null);
  protected readonly page = signal(0);
  protected readonly pageSize = signal(20);
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly search = signal('');
  protected readonly codeFilter = signal('');
  protected readonly unitFilter = signal('');
  protected readonly activeFilter = signal('');
  protected readonly activeFilterLabels = signal<string[]>([]);
  private contextInitialized = false;
  private editingId: string | null = null;

  protected readonly form = this.fb.nonNullable.group({
    unidadeNegocioId: ['', Validators.required],
    codigo: ['', [Validators.required, Validators.maxLength(50)]],
    nome: ['', [Validators.required, Validators.maxLength(150)]],
    descricao: [''],
    ativo: [true],
  });

  constructor() {
    this.query$.pipe(
      switchMap((query) => {
        this.loading.set(true);
        this.error.set('');
        return this.http.get<PageResponse<Equipe>>(this.baseUrl, { params: this.toParams(query) }).pipe(
          catchError((error: unknown) => { this.error.set(errorMessage(error)); return of(null); }),
        );
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe((raw) => {
      if (raw) {
        const result = normalizePageResponse(raw, this.pageSize());
        this.teams.set(result.content);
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

    effect(() => {
      if (this.unitContext.loading()) return;
      const allowedUnits = this.unitContext.units();
      const selectedId = this.unitContext.selectedUnitId();
      const isAdmin = this.unitContext.canViewAllUnits();
      this.units.set(allowedUnits);
      if (!isAdmin && allowedUnits.length && !allowedUnits.some((unit) => unit.id === this.unitFilter())) {
        this.unitFilter.set(allowedUnits.some((unit) => unit.id === selectedId) ? selectedId : allowedUnits[0].id);
      }
      if (this.contextInitialized) return;
      this.contextInitialized = true;
      if (!isAdmin && allowedUnits.length === 0) {
        this.error.set(this.unitContext.error() || 'Nenhuma unidade de negócio vinculada ao usuário.');
        return;
      }
      this.load();
    });
  }

  protected load(): void {
    this.query$.next({ page: this.page(), size: this.pageSize(), search: this.search().trim(), code: this.codeFilter().trim(), unitId: this.unitFilter(), active: this.activeFilter() });
  }

  protected applySearch(value: string): void { this.search.set(value); this.page.set(0); this.load(); }
  protected applyFilters(): void {
    this.page.set(0);
    this.activeFilterLabels.set([
      this.codeFilter() ? `Código: ${this.codeFilter()}` : '',
      this.unitFilter() ? `Unidade: ${this.unitName(this.unitFilter())}` : '',
      this.activeFilter() ? `Ativa: ${this.activeFilter() === 'true' ? 'Sim' : 'Não'}` : '',
    ].filter(Boolean));
    this.load();
  }
  protected clearFilters(): void {
    this.search.set(''); this.codeFilter.set(''); this.activeFilter.set('');
    this.unitFilter.set(this.unitContext.canViewAllUnits() ? '' : this.unitContext.selectedUnitId() || this.units()[0]?.id || '');
    this.activeFilterLabels.set([]); this.page.set(0); this.load();
  }
  protected changePage(page: number): void { this.page.set(page); this.load(); }
  protected changePageSize(size: number): void { this.pageSize.set(size); this.page.set(0); this.load(); }
  protected readValue(event: Event): string { return (event.target as HTMLInputElement | HTMLSelectElement).value; }
  protected unitName(id: string): string { return this.units().find((unit) => unit.id === id)?.nome ?? 'Unidade'; }

  protected openCreate(): void {
    this.editing.set(false); this.editingId = null; this.saveError.set('');
    const selectedUnit = this.unitFilter() || (this.unitContext.canViewAllUnits() ? '' : this.unitContext.selectedUnitId());
    this.form.reset({ unidadeNegocioId: selectedUnit, codigo: '', nome: '', descricao: '', ativo: true });
    this.modalOpen.set(true);
  }
  protected openEdit(team: Equipe): void {
    this.editing.set(true); this.editingId = team.id; this.saveError.set('');
    this.form.reset({ unidadeNegocioId: team.unidadeNegocioId, codigo: team.codigo, nome: team.nome, descricao: team.descricao ?? '', ativo: team.ativo });
    this.modalOpen.set(true);
  }
  protected closeModal(): void { if (!this.saving()) this.modalOpen.set(false); }
  protected invalid(control: keyof typeof this.form.controls): boolean { const field = this.form.controls[control]; return field.invalid && (field.dirty || field.touched); }

  protected save(): void {
    if (this.form.invalid || this.saving()) { this.form.markAllAsTouched(); return; }
    const value = this.form.getRawValue();
    const request: EquipeRequest = {
      unidadeNegocioId: value.unidadeNegocioId, codigo: value.codigo.trim(), nome: value.nome.trim(),
      descricao: value.descricao.trim() || null, ativo: value.ativo,
    };
    const id = this.editingId;
    this.saving.set(true);
    const request$ = id ? this.http.put<Equipe>(`${this.baseUrl}/${id}`, request) : this.http.post<Equipe>(this.baseUrl, request);
    request$.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => { this.saving.set(false); this.modalOpen.set(false); if (!id) this.page.set(0); this.load(); },
      error: (error: unknown) => { this.saving.set(false); this.saveError.set(errorMessage(error)); },
    });
  }
  protected askDelete(team: Equipe): void { this.deleteError.set(''); this.deleteTarget.set(team); }
  protected deleteTeam(): void {
    const team = this.deleteTarget(); if (!team || this.deleting()) return;
    this.deleting.set(true);
    this.http.delete<void>(`${this.baseUrl}/${team.id}`).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => { this.deleting.set(false); this.deleteTarget.set(null); this.load(); },
      error: (error: unknown) => { this.deleting.set(false); this.deleteError.set(errorMessage(error)); },
    });
  }

  private toParams(query: TeamQuery): HttpParams {
    let params = new HttpParams().set('page', query.page).set('size', query.size).set('sort', 'nome,asc');
    if (query.search) params = params.set('nome', query.search);
    if (query.code) params = params.set('codigo', query.code);
    const unitId = this.unitContext.canViewAllUnits()
      ? query.unitId
      : this.units().some((unit) => unit.id === query.unitId) ? query.unitId : this.unitContext.selectedUnitId();
    if (unitId) params = params.set('unidadeNegocioId', unitId);
    if (query.active) params = params.set('ativa', query.active);
    return params;
  }
}

function errorMessage(error: unknown): string {
  if (typeof error === 'object' && error !== null && 'mensagem' in error && typeof error.mensagem === 'string') return error.mensagem;
  return 'Não foi possível concluir a operação no servidor GMUD.';
}
