import { HttpClient, HttpParams } from '@angular/common/http';
import { DecimalPipe } from '@angular/common';
import { Component, DestroyRef, effect, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, forkJoin, map, of } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Projeto, TimesheetItem } from '../../core/models/gmud.models';
import { normalizePageResponse, PageResponse } from '../../core/models/page.model';
import { ALL_UNITS_SCOPE, UnitContextService } from '../../core/services/unit-context.service';

interface DashboardMetrics {
  totalProjects: number;
  activeProjects: number;
  atRiskProjects: number;
  pendingEntries: number;
  overtimeEntries: number;
  billableEntries: number;
  projectsByStatus: Array<{ status: string; label: string; count: number }>;
}

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [DecimalPipe],
  template: `
    <section>
      <header class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-end gap-3 mb-4">
        <div>
          <p class="text-primary text-uppercase small fw-bold letter-space mb-1">Visão executiva</p>
          <h1 class="h3 fw-bold mb-1">Dashboard</h1>
          <p class="text-body-secondary mb-0">Indicadores consultados diretamente na API GMUD.</p>
        </div>
        <div class="d-flex align-items-center gap-2">
          <label for="dashboardUnit" class="form-label small fw-semibold mb-0">Escopo</label>
          <select id="dashboardUnit" class="form-select form-select-sm" style="min-width: 220px"
            [value]="unitContext.selectedUnitId()" [disabled]="unitContext.loading() || unitContext.isSingleUnitLocked()"
            (change)="selectUnit($event)">
            @if (unitContext.canViewAllUnits()) { <option [value]="allUnits">Todas as Unidades</option> }
            @for (unit of unitContext.units(); track unit.id) { <option [value]="unit.id">{{ unit.codigo }} — {{ unit.nome }}</option> }
          </select>
          <button type="button" class="btn btn-outline-secondary btn-sm" [disabled]="loading()" (click)="reload()" aria-label="Atualizar indicadores"><i class="bi bi-arrow-clockwise"></i></button>
        </div>
      </header>

      <div class="d-flex flex-wrap gap-2 align-items-center mb-3">
        <span class="badge rounded-pill text-bg-primary-subtle text-primary"><i class="bi bi-diagram-3 me-1"></i>{{ unitContext.activeScopeLabel() }}</span>
        @if (unitContext.isGestorOnly()) { <span class="small text-body-secondary">O escopo fica limitado às unidades vinculadas ao seu usuário.</span> }
      </div>

      @if (unitContext.error()) {
        <div class="alert alert-warning" role="alert"><i class="bi bi-info-circle me-2"></i>{{ unitContext.error() }}</div>
      }
      @if (error()) { <div class="alert alert-danger" role="alert">{{ error() }}</div> }

      @if (loading()) {
        <div class="gmud-card p-5 text-center text-body-secondary"><span class="spinner-border spinner-border-sm text-primary me-2"></span>Carregando indicadores da API…</div>
      } @else if (metrics(); as data) {
        <div class="row g-3 mb-4">
          <div class="col-12 col-sm-6 col-xl-3"><article class="gmud-card p-3 h-100"><div class="d-flex justify-content-between"><span class="small text-body-secondary">Projetos no escopo</span><span class="kpi-icon text-primary"><i class="bi bi-kanban"></i></span></div><div class="gmud-kpi-value mt-2">{{ data.totalProjects | number:'1.0-0':'pt-BR' }}</div><div class="small text-body-secondary mt-1">{{ data.activeProjects }} em andamento</div></article></div>
          <div class="col-12 col-sm-6 col-xl-3"><article class="gmud-card p-3 h-100"><div class="d-flex justify-content-between"><span class="small text-body-secondary">Projetos em risco</span><span class="kpi-icon text-danger"><i class="bi bi-exclamation-triangle"></i></span></div><div class="gmud-kpi-value mt-2">{{ data.atRiskProjects | number:'1.0-0':'pt-BR' }}</div><div class="small text-body-secondary mt-1">Filtrados pela unidade selecionada</div></article></div>
          <div class="col-12 col-sm-6 col-xl-3"><article class="gmud-card p-3 h-100"><div class="d-flex justify-content-between"><span class="small text-body-secondary">Lançamentos pendentes</span><span class="kpi-icon text-warning"><i class="bi bi-clock-history"></i></span></div><div class="gmud-kpi-value mt-2">{{ data.pendingEntries | number:'1.0-0':'pt-BR' }}</div><div class="small text-body-secondary mt-1">Itens de timesheet no escopo</div></article></div>
          <div class="col-12 col-sm-6 col-xl-3"><article class="gmud-card p-3 h-100"><div class="d-flex justify-content-between"><span class="small text-body-secondary">Lançamentos faturáveis</span><span class="kpi-icon text-success"><i class="bi bi-currency-dollar"></i></span></div><div class="gmud-kpi-value mt-2">{{ data.billableEntries | number:'1.0-0':'pt-BR' }}</div><div class="small text-body-secondary mt-1">Itens marcados como faturáveis</div></article></div>
        </div>

        <div class="row g-3">
          <div class="col-12 col-xl-7">
            <section class="gmud-card h-100">
              <div class="p-3 border-bottom gmud-border"><h2 class="h6 fw-bold mb-0">Projetos por status</h2><p class="small text-body-secondary mb-0 mt-1">Contagem fornecida pela paginação da API.</p></div>
              <div class="p-3">
                @for (item of data.projectsByStatus; track item.status) {
                  <div class="mb-3">
                    <div class="d-flex justify-content-between small mb-1"><span>{{ item.label }}</span><strong>{{ item.count }}</strong></div>
                    <div class="progress gmud-dashboard-progress" role="img" [attr.aria-label]="item.label + ': ' + item.count">
                      <div class="progress-bar" [class]="barClass(item.status)" [style.width.%]="barWidth(item.count, data.totalProjects)"></div>
                    </div>
                  </div>
                } @empty {
                  <div class="text-center py-4 text-body-secondary"><i class="bi bi-inbox fs-3 d-block mb-2"></i>Nenhum projeto no escopo atual.</div>
                }
              </div>
            </section>
          </div>
          <div class="col-12 col-xl-5">
            <section class="gmud-card h-100">
              <div class="p-3 border-bottom gmud-border"><h2 class="h6 fw-bold mb-0">Horas e governança</h2></div>
              <div class="p-3">
                <div class="d-flex justify-content-between py-2 border-bottom gmud-border"><span><i class="bi bi-lightning-charge text-warning me-2"></i>Itens de hora extra</span><strong>{{ data.overtimeEntries }}</strong></div>
                <div class="d-flex justify-content-between py-2"><span><i class="bi bi-cash-coin text-success me-2"></i>Itens faturáveis</span><strong>{{ data.billableEntries }}</strong></div>
                <div class="alert alert-info small mt-3 mb-0"><i class="bi bi-info-circle me-1"></i>A API não possui agregação de duração, valores financeiros ou riscos de governança por unidade. Os números acima são contagens reais de registros, sem estimativas.</div>
              </div>
            </section>
          </div>
        </div>
      }
    </section>
  `,
})
export class DashboardPage {
  protected readonly unitContext = inject(UnitContextService);
  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);
  protected readonly allUnits = ALL_UNITS_SCOPE;
  protected readonly metrics = signal<DashboardMetrics | null>(null);
  protected readonly loading = signal(true);
  protected readonly error = signal('');

  constructor() {
    effect(() => {
      const settled = !this.unitContext.loading();
      const selected = this.unitContext.selectedUnitId();
      const hasScope = this.unitContext.canViewAllUnits() || selected !== '' || this.unitContext.error() !== '';
      if (settled && hasScope) this.loadMetrics();
    });
  }

  protected selectUnit(event: Event): void {
    this.unitContext.selectUnit((event.target as HTMLSelectElement).value);
  }

  protected reload(): void {
    this.unitContext.loadContext();
    this.loadMetrics();
  }

  protected barWidth(count: number, total: number): number {
    return total === 0 ? 0 : Math.max(4, Math.round((count / total) * 100));
  }

  protected barClass(status: string): string {
    const classes: Record<string, string> = {
      PLANEJADO: 'bg-secondary', EM_ANDAMENTO: 'bg-primary', PAUSADO: 'bg-warning',
      CONCLUIDO: 'bg-success', CANCELADO: 'bg-danger',
    };
    return classes[status] ?? 'bg-primary';
  }

  private loadMetrics(): void {
    const unitId = this.unitContext.resolveEffectiveUnitFilter();
    this.metrics.set(null);
    this.loading.set(true);
    this.error.set('');

    const statuses = [
      ['PLANEJADO', 'Planejados'], ['EM_ANDAMENTO', 'Em andamento'], ['PAUSADO', 'Pausados'],
      ['CONCLUIDO', 'Concluídos'], ['CANCELADO', 'Cancelados'],
    ] as const;
    const requests = {
      total: this.projectCount(unitId),
      active: this.projectCount(unitId, { status: 'EM_ANDAMENTO' }),
      risk: this.projectCount(unitId, { emRisco: true }),
      pending: this.timesheetCount(unitId, { status: 'PENDING' }),
      overtime: this.timesheetCount(unitId, { tipoJornada: 'HORA_EXTRA' }),
      billable: this.timesheetCount(unitId, { faturavel: true }),
      statuses: forkJoin(statuses.map(([status]) => this.projectCount(unitId, { status }))),
    };

    forkJoin(requests).pipe(
      catchError(() => {
        this.error.set('Não foi possível carregar os indicadores. Verifique a autenticação e a disponibilidade da API GMUD.');
        return of(null);
      }),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe((result) => {
      if (result) {
        this.metrics.set({
          totalProjects: result.total,
          activeProjects: result.active,
          atRiskProjects: result.risk,
          pendingEntries: result.pending,
          overtimeEntries: result.overtime,
          billableEntries: result.billable,
          projectsByStatus: statuses.map(([status, label], index) => ({
            status, label, count: result.statuses[index] ?? 0,
          })),
        });
      }
      this.loading.set(false);
    });
  }

  private projectCount(unitId: string | null, filters: { status?: string; emRisco?: boolean } = {}) {
    let params = pageParams();
    if (unitId) params = params.set('unidadeNegocioId', unitId);
    if (filters.status) params = params.set('status', filters.status);
    if (filters.emRisco !== undefined) params = params.set('emRisco', filters.emRisco);
    return this.http.get<PageResponse<Projeto>>(`${environment.apiBaseUrl}/projetos`, { params }).pipe(
      map((raw) => normalizePageResponse(raw, 1).totalElements),
    );
  }

  private timesheetCount(unitId: string | null, filters: { status?: string; tipoJornada?: string; faturavel?: boolean }) {
    let params = pageParams();
    if (unitId) params = params.set('unidadeNegocioId', unitId);
    if (filters.status) params = params.set('status', filters.status);
    if (filters.tipoJornada) params = params.set('tipoJornada', filters.tipoJornada);
    if (filters.faturavel !== undefined) params = params.set('faturavel', filters.faturavel);
    return this.http.get<PageResponse<TimesheetItem>>(`${environment.apiBaseUrl}/timesheet-itens`, { params }).pipe(
      map((raw) => normalizePageResponse(raw, 1).totalElements),
    );
  }
}

function pageParams(): HttpParams {
  return new HttpParams().set('page', 0).set('size', 1);
}

