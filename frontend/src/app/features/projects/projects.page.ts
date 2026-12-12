import { HttpClient } from '@angular/common/http';
import { Component, DestroyRef, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpParams } from '@angular/common/http';
import { catchError, debounceTime, distinctUntilChanged, forkJoin, map, of, Subject, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  AppUser,
  Cliente,
  Contrato,
  Equipe,
  PRIORIDADE_PROJETO_VALUES,
  Projeto,
  ProjetoRequest,
  STATUS_PROJETO_VALUES,
  UnidadeNegocio,
} from '../../core/models/gmud.models';
import { normalizePageResponse, PageResponse } from '../../core/models/page.model';
import { BootstrapModalComponent } from '../../shared/components/bootstrap-modal/bootstrap-modal.component';
import { ConfirmDeleteModalComponent } from '../../shared/components/confirm-delete-modal/confirm-delete-modal.component';
import { GridPaginationComponent } from '../../shared/components/grid-pagination/grid-pagination.component';
import { GridSearchFiltersComponent } from '../../shared/components/grid-search-filters/grid-search-filters.component';
import { UnitContextService } from '../../core/services/unit-context.service';

interface ProjectQuery {
  page: number;
  size: number;
  filters: { search: string; unitId: string; status: string; risk: string; active: string };
}

@Component({
  selector: 'app-projects-page',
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
          <p class="text-primary text-uppercase small fw-bold letter-space mb-1">Portfólio</p>
          <h1 class="h3 fw-bold mb-1">Grid de Projetos</h1>
          <p class="text-body-secondary mb-0">Consulte e mantenha projetos conforme seu acesso na API GMUD.</p>
        </div>
        <button type="button" class="btn btn-primary" (click)="openCreate()">
          <i class="bi bi-plus-lg me-2"></i>Novo projeto
        </button>
      </header>

      <app-grid-search-filters
        searchInputId="projectSearch"
        searchLabel="Pesquisa geral"
        searchPlaceholder="Pesquisar por nome do projeto"
        [searchValue]="search()"
        [activeFilterLabels]="activeFilterLabels()"
        (searchValueChange)="search.set($event)"
        (debouncedSearchChange)="applySearch($event)"
        (applyFilters)="applyFilters()"
        (clearFilters)="clearFilters()"
      >
        <div class="col-12 col-md-3">
          <label for="projectUnitFilter" class="form-label small fw-semibold mb-1">Unidade de negócio</label>
          <select id="projectUnitFilter" class="form-select form-select-sm" [value]="unitFilter()" (change)="unitFilter.set(readValue($event))">
            @if (unitContext.canViewAllUnits()) { <option value="">Todas as unidades</option> }
            @for (unit of units(); track unit.id) {
              <option [value]="unit.id">{{ unit.codigo }} — {{ unit.nome }}</option>
            }
          </select>
        </div>
        <div class="col-6 col-md-2">
          <label for="projectStatusFilter" class="form-label small fw-semibold mb-1">Status</label>
          <select id="projectStatusFilter" class="form-select form-select-sm" [value]="statusFilter()" (change)="statusFilter.set(readValue($event))">
            <option value="">Todos</option>
            @for (status of statuses; track status) { <option [value]="status">{{ statusLabel(status) }}</option> }
          </select>
        </div>
        <div class="col-6 col-md-2">
          <label for="projectRiskFilter" class="form-label small fw-semibold mb-1">Em risco</label>
          <select id="projectRiskFilter" class="form-select form-select-sm" [value]="riskFilter()" (change)="riskFilter.set(readValue($event))">
            <option value="">Todos</option><option value="true">Sim</option><option value="false">Não</option>
          </select>
        </div>
        <div class="col-6 col-md-1">
          <label for="projectActiveFilter" class="form-label small fw-semibold mb-1">Ativo</label>
          <select id="projectActiveFilter" class="form-select form-select-sm" [value]="activeFilter()" (change)="activeFilter.set(readValue($event))">
            <option value="">Todos</option><option value="true">Sim</option><option value="false">Não</option>
          </select>
        </div>
      </app-grid-search-filters>

      <section class="gmud-card overflow-hidden" aria-label="Projetos encontrados">
        @if (error()) {
          <div class="alert alert-danger m-3 mb-0" role="alert">
            <i class="bi bi-exclamation-circle me-2"></i>{{ error() }}
            <button type="button" class="btn btn-sm btn-outline-danger ms-3" (click)="load()">Tentar novamente</button>
          </div>
        }
        @if (loading()) {
          <div class="p-5 text-center text-body-secondary" role="status">
            <span class="spinner-border spinner-border-sm text-primary me-2" aria-hidden="true"></span>Carregando projetos…
          </div>
        } @else if (!error() && projects().length === 0) {
          <div class="text-center py-5 px-3">
            <span class="empty-icon"><i class="bi bi-kanban"></i></span>
            <h2 class="h6 fw-bold mt-3">Nenhum projeto encontrado</h2>
            <p class="small text-body-secondary mb-0">Ajuste os filtros ou cadastre um projeto para esta consulta.</p>
          </div>
        } @else if (!loading()) {
          <div class="table-responsive">
            <table class="table table-hover align-middle mb-0">
              <thead><tr>
                <th scope="col">Projeto</th><th scope="col">Unidade</th><th scope="col">Status</th>
                <th scope="col">Prioridade</th><th scope="col">Conclusão</th><th scope="col">Risco</th>
                <th scope="col" class="text-end">Ações</th>
              </tr></thead>
              <tbody>
                @for (project of projects(); track project.id) {
                  <tr>
                    <td><div class="fw-semibold">{{ project.nome }}</div><small class="text-body-secondary">{{ project.codigo }}</small></td>
                    <td><span class="text-body-secondary">{{ unitName(project.unidadeNegocioId) }}</span></td>
                    <td><span class="badge" [class]="statusClass(project.status)">{{ statusLabel(project.status) }}</span></td>
                    <td>{{ statusLabel(project.prioridade) }}</td>
                    <td><div class="d-flex align-items-center gap-2"><div class="progress flex-grow-1 gmud-progress"><div class="progress-bar" role="progressbar" [style.width.%]="project.percentualConclusao ?? 0" [attr.aria-valuenow]="project.percentualConclusao ?? 0" aria-valuemin="0" aria-valuemax="100"></div></div><small>{{ project.percentualConclusao ?? 0 }}%</small></div></td>
                    <td>@if (project.emRisco) { <span class="badge text-bg-danger-subtle text-danger">Em risco</span> } @else { <span class="text-body-secondary">—</span> }</td>
                    <td class="text-end text-nowrap">
                      <button type="button" class="btn btn-sm btn-outline-secondary me-1" [attr.aria-label]="'Editar ' + project.nome" (click)="openEdit(project)"><i class="bi bi-pencil"></i></button>
                      <button type="button" class="btn btn-sm btn-outline-danger" [attr.aria-label]="'Excluir ' + project.nome" (click)="askDelete(project)"><i class="bi bi-trash"></i></button>
                    </td>
                  </tr>
                }
              </tbody>
            </table>
          </div>
        }
        <app-grid-pagination
          [page]="page()" [pageSize]="pageSize()" [totalElements]="totalElements()"
          [totalPages]="totalPages()" [currentCount]="projects().length" [loading]="loading()"
          (pageChange)="changePage($event)" (pageSizeChange)="changePageSize($event)"
        />
      </section>
    </section>

    <app-bootstrap-modal
      [open]="modalOpen()" [title]="editing() ? 'Editar projeto' : 'Novo projeto'"
      titleId="projectFormTitle" [dirty]="form.dirty" [submitting]="saving()" (closed)="closeModal()"
    >
      <form [formGroup]="form" (ngSubmit)="save()" id="projectForm" class="row g-3">
        <div class="col-12 col-md-8"><label for="projectName" class="form-label">Nome *</label><input id="projectName" class="form-control" formControlName="nome" maxlength="200" [class.is-invalid]="invalid('nome')"><div class="invalid-feedback">Informe o nome do projeto.</div></div>
        <div class="col-12 col-md-4"><label for="projectCode" class="form-label">Código *</label><input id="projectCode" class="form-control" formControlName="codigo" maxlength="50" [class.is-invalid]="invalid('codigo')"><div class="invalid-feedback">Informe o código.</div></div>
        <div class="col-12 col-md-6"><label for="projectUnit" class="form-label">Unidade de negócio *</label><select id="projectUnit" class="form-select" formControlName="unidadeNegocioId" [class.is-invalid]="invalid('unidadeNegocioId')" (change)="form.controls.equipeId.setValue('')"><option value="">Selecione</option>@for (unit of units(); track unit.id) { <option [value]="unit.id">{{ unit.codigo }} — {{ unit.nome }}</option> }</select><div class="invalid-feedback">Selecione a unidade.</div></div>
        @if (referencesLoading()) { <div class="col-12"><div class="small text-body-secondary">Carregando op??es relacionadas...</div></div> }
        @if (referencesError()) { <div class="col-12"><div class="alert alert-warning py-2 mb-0" role="alert">{{ referencesError() }} <button type="button" class="btn btn-link btn-sm p-0 ms-1" (click)="loadProjectReferences()">Tentar novamente</button></div></div> }
        <div class="col-12 col-md-6"><label for="projectTeam" class="form-label">Equipe</label><select id="projectTeam" class="form-select" formControlName="equipeId"><option value="">Selecione</option>@for (team of teamsForUnit(); track team.id) { <option [value]="team.id">{{ team.codigo }} - {{ team.nome }}</option> }</select></div>
        <div class="col-12 col-md-6"><label for="projectClient" class="form-label">Cliente</label><select id="projectClient" class="form-select" formControlName="clienteId" (change)="form.controls.contratoId.setValue('')"><option value="">Selecione</option>@for (client of clients(); track client.id) { <option [value]="client.id">{{ client.codigo }} - {{ client.nome }}</option> }</select></div>
        <div class="col-12 col-md-6"><label for="projectContract" class="form-label">Contrato</label><select id="projectContract" class="form-select" formControlName="contratoId"><option value="">Selecione</option>@for (contract of contractsForClient(); track contract.id) { <option [value]="contract.id">{{ contract.codigo }} - {{ contract.nome }}</option> }</select></div>
        <div class="col-12 col-md-6"><label for="projectManager" class="form-label">Gestor</label><select id="projectManager" class="form-select" formControlName="gestorId"><option value="">Selecione</option>@for (manager of managers(); track manager.id) { <option [value]="manager.id">{{ manager.fullName }} ({{ manager.username }})</option> }</select></div>
        <div class="col-6 col-md-3"><label for="projectStatus" class="form-label">Status *</label><select id="projectStatus" class="form-select" formControlName="status">@for (status of statuses; track status) { <option [value]="status">{{ statusLabel(status) }}</option> }</select></div>
        <div class="col-6 col-md-3"><label for="projectPriority" class="form-label">Prioridade *</label><select id="projectPriority" class="form-select" formControlName="prioridade">@for (priority of priorities; track priority) { <option [value]="priority">{{ statusLabel(priority) }}</option> }</select></div>
        <div class="col-12"><label for="projectDescription" class="form-label">Descrição</label><textarea id="projectDescription" class="form-control" rows="3" formControlName="descricao"></textarea></div>
        <div class="col-12 col-md-6"><label for="projectStart" class="form-label">Data de início</label><input id="projectStart" type="date" class="form-control" formControlName="dataInicio"></div>
        <div class="col-12 col-md-6"><label for="projectForecast" class="form-label">Previsão de conclusão</label><input id="projectForecast" type="date" class="form-control" formControlName="dataPrevisao"></div>
        <div class="col-12 col-md-6"><label for="projectCompletion" class="form-label">Conclusão (%)</label><input id="projectCompletion" type="number" min="0" max="100" class="form-control" formControlName="percentualConclusao"></div>
        <div class="col-6 col-md-3 d-flex align-items-end"><div class="form-check mb-2"><input id="projectRisk" class="form-check-input" type="checkbox" formControlName="emRisco"><label for="projectRisk" class="form-check-label">Em risco</label></div></div>
        <div class="col-6 col-md-3 d-flex align-items-end"><div class="form-check mb-2"><input id="projectActive" class="form-check-input" type="checkbox" formControlName="ativo"><label for="projectActive" class="form-check-label">Ativo</label></div></div>
      </form>
      <div modal-footer class="d-flex gap-2">
        <button type="button" class="btn btn-outline-secondary" [disabled]="saving()" (click)="closeModal()">Cancelar</button>
        <button type="submit" form="projectForm" class="btn btn-primary" [disabled]="saving()">@if (saving()) { <span class="spinner-border spinner-border-sm me-1"></span>Salvando… } @else { Salvar projeto }</button>
      </div>
    </app-bootstrap-modal>

    <app-confirm-delete-modal
      [open]="deleteTarget() !== null" title="Excluir projeto"
      [recordLabel]="deleteTarget()?.codigo + ' — ' + deleteTarget()?.nome"
      message="Confirma a exclusão deste projeto? A API poderá recusar a operação se houver vínculos." 
      [deleting]="deleting()" [errorMessage]="deleteError()"
      (cancelled)="deleteTarget.set(null)" (confirmed)="deleteProject()"
    />
  `,
})
export class ProjectsPage {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly unitContext = inject(UnitContextService);
  private readonly query$ = new Subject<ProjectQuery>();
  private readonly baseUrl = `${environment.apiBaseUrl}/projetos`;

  protected readonly statuses = STATUS_PROJETO_VALUES;
  protected readonly priorities = PRIORIDADE_PROJETO_VALUES;
  protected readonly projects = signal<Projeto[]>([]);
  protected readonly units = signal<UnidadeNegocio[]>([]);
  protected readonly teams = signal<Equipe[]>([]);
  protected readonly clients = signal<Cliente[]>([]);
  protected readonly contracts = signal<Contrato[]>([]);
  protected readonly managers = signal<AppUser[]>([]);
  protected readonly referencesLoading = signal(false);
  protected readonly referencesError = signal('');
  protected readonly loading = signal(false);
  protected readonly saving = signal(false);
  protected readonly deleting = signal(false);
  protected readonly error = signal('');
  protected readonly deleteError = signal('');
  protected readonly modalOpen = signal(false);
  protected readonly editing = signal(false);
  protected readonly deleteTarget = signal<Projeto | null>(null);
  protected readonly page = signal(0);
  protected readonly pageSize = signal(20);
  protected readonly totalElements = signal(0);
  protected readonly totalPages = signal(0);
  protected readonly search = signal('');
  protected readonly unitFilter = signal('');
  protected readonly statusFilter = signal('');
  protected readonly riskFilter = signal('');
  protected readonly activeFilter = signal('');
  protected readonly activeFilterLabels = signal<string[]>([]);
  private readonly editingId = signal<string | null>(null);
  private contextInitialized = false;

  protected readonly form = this.fb.nonNullable.group({
    unidadeNegocioId: ['', Validators.required],
    equipeId: [''],
    clienteId: [''],
    contratoId: [''],
    gestorId: [''],
    codigo: ['', [Validators.required, Validators.maxLength(50)]],
    centroCusto: [''],
    nome: ['', [Validators.required, Validators.maxLength(200)]],
    objetivoEstrategico: [''],
    descricao: [''],
    status: ['PLANEJADO', Validators.required],
    prioridade: ['MEDIA', Validators.required],
    alinhamentoEstrategicoPct: [''],
    percentualConclusao: ['0'],
    orcamentoPrevisto: [''],
    margemPrevistaPct: [''],
    emRisco: [false],
    dataInicio: [''],
    dataPrevisao: [''],
    dataConclusao: [''],
    ativo: [true],
  });

  constructor() {
    this.query$
      .pipe(
        switchMap((query) => {
          this.loading.set(true);
          this.error.set('');
          return this.http.get<PageResponse<Projeto>>(this.baseUrl, {
            params: this.toParams(query),
          }).pipe(
            catchError((error: unknown) => {
              this.error.set(errorMessage(error));
              return of(null);
            }),
          );
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((raw) => {
        if (raw) {
          const page = normalizePageResponse(raw, this.pageSize());
          this.projects.set(page.content);
          this.totalElements.set(page.totalElements);
          this.totalPages.set(page.totalPages);
          this.page.set(page.number);
          if (page.empty && page.number > 0 && page.number >= page.totalPages) {
            this.page.set(page.totalPages - 1);
            this.load();
            return;
          }
        }
        this.loading.set(false);
      });

    effect(() => {
      if (this.unitContext.loading()) return;

      const allowedUnits = this.unitContext.units();
      const isAdmin = this.unitContext.canViewAllUnits();
      const selectedUnitId = this.unitContext.selectedUnitId();
      this.units.set(allowedUnits);

      if (!isAdmin && allowedUnits.length > 0
          && !allowedUnits.some((unit) => unit.id === this.unitFilter())) {
        const defaultUnitId = allowedUnits.some((unit) => unit.id === selectedUnitId)
          ? selectedUnitId
          : allowedUnits[0].id;
        this.unitFilter.set(defaultUnitId);
      }

      if (this.contextInitialized) return;
      this.contextInitialized = true;
      if (!isAdmin && allowedUnits.length === 0) {
        this.error.set(this.unitContext.error() || 'Nenhuma unidade de negócio vinculada ao usuário.');
        this.loading.set(false);
        return;
      }
      this.load();
    });
  }

  protected load(): void {
    this.query$.next({
      page: this.page(),
      size: this.pageSize(),
      filters: {
        search: this.search().trim(),
        unitId: this.unitFilter(),
        status: this.statusFilter(),
        risk: this.riskFilter(),
        active: this.activeFilter(),
      },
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
      this.unitFilter() ? `Unidade: ${this.unitName(this.unitFilter())}` : '',
      this.statusFilter() ? `Status: ${this.statusLabel(this.statusFilter())}` : '',
      this.riskFilter() ? `Em risco: ${this.riskFilter() === 'true' ? 'Sim' : 'Não'}` : '',
      this.activeFilter() ? `Ativo: ${this.activeFilter() === 'true' ? 'Sim' : 'Não'}` : '',
    ].filter(Boolean));
    this.load();
  }

  protected clearFilters(): void {
    this.search.set('');
    this.unitFilter.set(this.unitContext.canViewAllUnits()
      ? ''
      : this.unitContext.selectedUnitId() || this.units()[0]?.id || '');
    this.statusFilter.set('');
    this.riskFilter.set('');
    this.activeFilter.set('');
    this.activeFilterLabels.set([]);
    this.page.set(0);
    this.load();
  }

  protected changePage(page: number): void {
    this.page.set(page);
    this.load();
  }

  protected changePageSize(size: number): void {
    this.pageSize.set(size);
    this.page.set(0);
    this.load();
  }

  protected openCreate(): void {
    this.editing.set(false);
    this.editingId.set(null);
    this.form.reset({
      unidadeNegocioId: this.unitFilter(), equipeId: '', clienteId: '', contratoId: '', gestorId: '',
      codigo: '', centroCusto: '', nome: '', objetivoEstrategico: '', descricao: '', status: 'PLANEJADO',
      prioridade: 'MEDIA', alinhamentoEstrategicoPct: '', percentualConclusao: '0', orcamentoPrevisto: '',
      margemPrevistaPct: '', emRisco: false, dataInicio: '', dataPrevisao: '', dataConclusao: '', ativo: true,
    });
    this.modalOpen.set(true);
    this.loadProjectReferences();
  }

  protected openEdit(project: Projeto): void {
    this.editing.set(true);
    this.editingId.set(project.id);
    this.form.reset({
      unidadeNegocioId: project.unidadeNegocioId, equipeId: project.equipeId ?? '',
      clienteId: project.clienteId ?? '', contratoId: project.contratoId ?? '', gestorId: project.gestorId ?? '',
      codigo: project.codigo, centroCusto: project.centroCusto ?? '', nome: project.nome,
      objetivoEstrategico: project.objetivoEstrategico ?? '', descricao: project.descricao ?? '',
      status: String(project.status), prioridade: String(project.prioridade),
      alinhamentoEstrategicoPct: textValue(project.alinhamentoEstrategicoPct),
      percentualConclusao: textValue(project.percentualConclusao),
      orcamentoPrevisto: textValue(project.orcamentoPrevisto), margemPrevistaPct: textValue(project.margemPrevistaPct),
      emRisco: project.emRisco, dataInicio: project.dataInicio ?? '', dataPrevisao: project.dataPrevisao ?? '',
      dataConclusao: project.dataConclusao ?? '', ativo: project.ativo,
    });
    this.modalOpen.set(true);
    this.loadProjectReferences();
  }

  protected teamsForUnit(): Equipe[] {
    const unitId = this.form.controls.unidadeNegocioId.value;
    return this.teams().filter((team) => !unitId || team.unidadeNegocioId === unitId);
  }

  protected contractsForClient(): Contrato[] {
    const clientId = this.form.controls.clienteId.value;
    return this.contracts().filter((contract) => !clientId || contract.clienteId === clientId);
  }

  protected loadProjectReferences(): void {
    this.referencesError.set('');
    this.referencesLoading.set(true);
    forkJoin({
      teams: this.loadReference<Equipe>('equipes'),
      clients: this.loadReference<Cliente>('clientes'),
      contracts: this.loadReference<Contrato>('contratos'),
      managers: this.loadReference<AppUser>('usuarios'),
    }).pipe(takeUntilDestroyed(this.destroyRef)).subscribe((result) => {
      this.teams.set(result.teams ?? []);
      this.clients.set(result.clients ?? []);
      this.contracts.set(result.contracts ?? []);
      this.managers.set(result.managers ?? []);
      this.referencesLoading.set(false);
      if (!result.teams || !result.clients || !result.contracts || !result.managers) {
        this.referencesError.set('Algumas opções relacionadas não foram carregadas. Confira sua conexão e tente novamente.');
      }
    });
  }

  private loadReference<T>(resource: string) {
    const params = new HttpParams().set('page', 0).set('size', 200).set('sort', 'id,asc');
    return this.http.get<PageResponse<T>>(`${environment.apiBaseUrl}/${resource}`, { params }).pipe(
      map((raw) => normalizePageResponse<T>(raw, 200).content as T[] | null),
      catchError(() => of(null as T[] | null)),
    );
  }

  protected closeModal(): void {
    if (!this.saving()) this.modalOpen.set(false);
  }

  protected invalid(control: keyof typeof this.form.controls): boolean {
    const field = this.form.controls[control];
    return field.invalid && (field.dirty || field.touched);
  }

  protected save(): void {
    if (this.form.invalid || this.saving()) {
      this.form.markAllAsTouched();
      return;
    }
    const request = this.toRequest();
    const id = this.editingId();
    this.saving.set(true);
    const operation = id
      ? this.http.put<Projeto>(`${this.baseUrl}/${id}`, request)
      : this.http.post<Projeto>(this.baseUrl, request);
    operation.pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.saving.set(false);
        this.modalOpen.set(false);
        if (!id) this.page.set(0);
        this.load();
      },
      error: (error: unknown) => {
        this.saving.set(false);
        this.error.set(errorMessage(error));
      },
    });
  }

  protected askDelete(project: Projeto): void {
    this.deleteError.set('');
    this.deleteTarget.set(project);
  }

  protected deleteProject(): void {
    const project = this.deleteTarget();
    if (!project || this.deleting()) return;
    this.deleting.set(true);
    this.http.delete<void>(`${this.baseUrl}/${project.id}`).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: () => {
        this.deleting.set(false);
        this.deleteTarget.set(null);
        this.load();
      },
      error: (error: unknown) => {
        this.deleting.set(false);
        this.deleteError.set(errorMessage(error));
      },
    });
  }

  protected readValue(event: Event): string {
    return (event.target as HTMLSelectElement).value;
  }

  protected unitName(unitId: string): string {
    const unit = this.units().find((candidate) => candidate.id === unitId);
    return unit ? `${unit.codigo} — ${unit.nome}` : 'Unidade não disponível';
  }

  protected statusLabel(value: string): string {
    const labels: Record<string, string> = {
      PLANEJADO: 'Planejado', EM_ANDAMENTO: 'Em andamento', PAUSADO: 'Pausado',
      CONCLUIDO: 'Concluído', CANCELADO: 'Cancelado', BAIXA: 'Baixa', MEDIA: 'Média',
      ALTA: 'Alta', CRITICA: 'Crítica',
    };
    return labels[value] ?? value;
  }

  protected statusClass(value: string): string {
    const classes: Record<string, string> = {
      PLANEJADO: 'text-bg-secondary', EM_ANDAMENTO: 'text-bg-primary', PAUSADO: 'text-bg-warning',
      CONCLUIDO: 'text-bg-success', CANCELADO: 'text-bg-danger',
    };
    return `badge ${classes[value] ?? 'text-bg-secondary'}`;
  }

  private toParams(query: ProjectQuery): HttpParams {
    let params = new HttpParams()
      .set('page', query.page)
      .set('size', query.size)
      .set('sort', 'nome,asc');
    if (query.filters.search) params = params.set('nome', query.filters.search);
    const effectiveUnitId = this.unitContext.canViewAllUnits()
      ? query.filters.unitId
      : this.units().some((unit) => unit.id === query.filters.unitId)
        ? query.filters.unitId
        : this.unitContext.selectedUnitId();
    if (effectiveUnitId) params = params.set('unidadeNegocioId', effectiveUnitId);
    if (query.filters.status) params = params.set('status', query.filters.status);
    if (query.filters.risk) params = params.set('emRisco', query.filters.risk);
    if (query.filters.active) params = params.set('ativo', query.filters.active);
    return params;
  }

  private toRequest(): ProjetoRequest {
    const value = this.form.getRawValue();
    return {
      unidadeNegocioId: value.unidadeNegocioId,
      equipeId: value.equipeId || null,
      clienteId: value.clienteId || null,
      contratoId: value.contratoId || null,
      gestorId: value.gestorId || null,
      codigo: value.codigo.trim(),
      centroCusto: value.centroCusto || null,
      nome: value.nome.trim(),
      objetivoEstrategico: value.objetivoEstrategico || null,
      descricao: value.descricao || null,
      status: value.status,
      prioridade: value.prioridade,
      alinhamentoEstrategicoPct: numberOrNull(value.alinhamentoEstrategicoPct),
      percentualConclusao: numberOrNull(value.percentualConclusao),
      orcamentoPrevisto: numberOrNull(value.orcamentoPrevisto),
      margemPrevistaPct: numberOrNull(value.margemPrevistaPct),
      emRisco: value.emRisco,
      dataInicio: value.dataInicio || null,
      dataPrevisao: value.dataPrevisao || null,
      dataConclusao: value.dataConclusao || null,
      ativo: value.ativo,
    };
  }
}

function numberOrNull(value: string): number | null {
  if (!value.trim()) return null;
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function textValue(value: number | null): string {
  return value === null ? '' : String(value);
}

function errorMessage(error: unknown): string {
  if (typeof error === 'object' && error !== null && 'mensagem' in error && typeof error.mensagem === 'string') {
    return error.mensagem;
  }
  return 'Não foi possível concluir a operação no servidor GMUD.';
}
