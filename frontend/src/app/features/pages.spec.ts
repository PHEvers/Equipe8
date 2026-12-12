import { signal } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { DashboardPage } from './dashboard/dashboard.page';
import '../core/locale-data';
import { ProjectsPage } from './projects/projects.page';
import { TeamsPage } from './teams/teams.page';
import { UnitsPage } from './units/units.page';
import { UnitContextService } from '../core/services/unit-context.service';

const emptyPage = { content: [], totalElements: 0, totalPages: 0, size: 20, number: 0, first: true, last: true, empty: true };
function flushProjectReferences(http: HttpTestingController) {
  for (const resource of ['equipes', 'clientes', 'contratos', 'usuarios']) {
    http.expectOne((request) => request.url === `/api/v1/${resource}`).flush(emptyPage);
  }
}
function fakeUnitContext() {
  return {
    loading: signal(false), units: signal<any[]>([]), selectedUnitId: signal('ALL'), error: signal(''),
    canViewAllUnits: signal(true), isGestorOnly: signal(false), isSingleUnitLocked: signal(false), activeScopeLabel: signal('Todas as Unidades'), sidebarScopeLabel: signal('Consolidado'),
    resolveEffectiveUnitFilter: vi.fn(() => null), loadContext: vi.fn(), selectUnit: vi.fn(), clear: vi.fn(),
  };
}

describe('GMUD feature pages', () => {
  let http: HttpTestingController;
  let units: ReturnType<typeof fakeUnitContext>;
  beforeEach(() => {
    units = fakeUnitContext();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), { provide: UnitContextService, useValue: units }] });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => { http.verify(); TestBed.resetTestingModule(); });

  it('loads an empty business-unit grid', () => {
    const fixture = TestBed.createComponent(UnitsPage); fixture.detectChanges();
    const request = http.expectOne((item) => item.url === '/api/v1/unidades-negocio');
    expect(request.request.params.get('page')).toBe('0'); request.flush(emptyPage); fixture.detectChanges();
    expect(fixture.componentInstance['units']()).toEqual([]);
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Nenhuma unidade encontrada');
  });

  it('submits a valid new business unit and reloads the grid', () => {
    const fixture = TestBed.createComponent(UnitsPage); fixture.detectChanges();
    http.expectOne((item) => item.url === '/api/v1/unidades-negocio').flush(emptyPage);
    const page = fixture.componentInstance as any;
    page.openCreate();
    page.form.patchValue({ codigo: '  BLU  ', nome: '  Blumenau  ', cidadeUf: '', centroCustoPadrao: '' });
    page.save();
    const create = http.expectOne({ method: 'POST', url: '/api/v1/unidades-negocio' });
    expect(create.request.body).toMatchObject({ codigo: 'BLU', nome: 'Blumenau', cidadeUf: null, ativo: true });
    create.flush({ id: 'unit-1' });
    http.expectOne((item) => item.url === '/api/v1/unidades-negocio').flush(emptyPage);
    expect(page.modalOpen()).toBe(false);
  });

  it('loads the project grid for an admin scope', () => {
    const fixture = TestBed.createComponent(ProjectsPage); fixture.detectChanges();
    const request = http.expectOne((item) => item.url === '/api/v1/projetos');
    expect(request.request.params.get('page')).toBe('0');
    request.flush(emptyPage); fixture.detectChanges();
    expect(fixture.componentInstance['projects']()).toEqual([]);
  });

  it('creates a project with normalized numbers and nullable references', () => {
    const fixture = TestBed.createComponent(ProjectsPage); fixture.detectChanges();
    http.expectOne((item) => item.url === '/api/v1/projetos').flush(emptyPage);
    const page = fixture.componentInstance as any;
    page.openCreate();
    flushProjectReferences(http);
    page.form.patchValue({ unidadeNegocioId: 'unit-1', codigo: ' PRJ-1 ', nome: ' Plataforma ', percentualConclusao: '25', orcamentoPrevisto: '', ativo: true });
    page.save();
    const create = http.expectOne({ method: 'POST', url: '/api/v1/projetos' });
    expect(create.request.body).toMatchObject({
      unidadeNegocioId: 'unit-1', codigo: 'PRJ-1', nome: 'Plataforma', percentualConclusao: 25,
      orcamentoPrevisto: null, clienteId: null, status: 'PLANEJADO', ativo: true,
    });
    create.flush({ id: 'project-1' });
    http.expectOne((item) => item.url === '/api/v1/projetos').flush(emptyPage);
    expect(page.modalOpen()).toBe(false);
  });

  it('shows project relationships as named selectors and keeps the IDs on edit', () => {
    const fixture = TestBed.createComponent(ProjectsPage); fixture.detectChanges();
    http.expectOne((item) => item.url === '/api/v1/projetos').flush(emptyPage);
    const page = fixture.componentInstance as any;
    page.openEdit({
      id: 'project-1', unidadeNegocioId: 'unit-1', equipeId: 'team-1', clienteId: 'client-1', contratoId: 'contract-1', gestorId: 'user-1',
      codigo: 'PRJ-1', nome: 'Plataforma', status: 'PLANEJADO', prioridade: 'MEDIA', emRisco: false, ativo: true,
    });
    http.expectOne((item) => item.url === '/api/v1/equipes').flush({ ...emptyPage, content: [{ id: 'team-1', unidadeNegocioId: 'unit-1', codigo: 'EQ-1', nome: 'Plataforma' }], totalElements: 1, totalPages: 1, empty: false });
    http.expectOne((item) => item.url === '/api/v1/clientes').flush({ ...emptyPage, content: [{ id: 'client-1', codigo: 'CLI-1', nome: 'Acme' }], totalElements: 1, totalPages: 1, empty: false });
    http.expectOne((item) => item.url === '/api/v1/contratos').flush({ ...emptyPage, content: [{ id: 'contract-1', clienteId: 'client-1', codigo: 'CTR-1', nome: 'Contrato' }], totalElements: 1, totalPages: 1, empty: false });
    http.expectOne((item) => item.url === '/api/v1/usuarios').flush({ ...emptyPage, content: [{ id: 'user-1', username: 'ana', fullName: 'Ana Souza' }], totalElements: 1, totalPages: 1, empty: false });
    fixture.detectChanges();
    expect(page.form.getRawValue()).toMatchObject({ equipeId: 'team-1', clienteId: 'client-1', contratoId: 'contract-1', gestorId: 'user-1' });
    expect((fixture.nativeElement as HTMLElement).querySelector('#projectTeam')?.textContent).toContain('EQ-1 - Plataforma');
    expect((fixture.nativeElement as HTMLElement).querySelector('#projectManager')?.textContent).toContain('Ana Souza');
  });

  it('loads the team grid and carries the selected unit context', () => {
    const fixture = TestBed.createComponent(TeamsPage); fixture.detectChanges();
    const request = http.expectOne((item) => item.url === '/api/v1/equipes');
    expect(request.request.params.get('page')).toBe('0');
    request.flush(emptyPage); fixture.detectChanges();
    expect(fixture.componentInstance['teams']()).toEqual([]);
  });

  it('requires an explicit unit when an admin creates a team from the all-units scope', () => {
    units.units.set([{ id: 'unit-1', codigo: '01', nome: 'São Paulo' }]);
    const fixture = TestBed.createComponent(TeamsPage); fixture.detectChanges();
    http.expectOne((item) => item.url === '/api/v1/equipes').flush(emptyPage);
    const page = fixture.componentInstance as any;
    page.openCreate();
    expect(page.form.controls.unidadeNegocioId.value).toBe('');
    page.form.patchValue({ unidadeNegocioId: 'unit-1', codigo: 'EQ-1', nome: 'Plataforma' });
    page.save();
    const create = http.expectOne({ method: 'POST', url: '/api/v1/equipes' });
    expect(create.request.body).toMatchObject({ unidadeNegocioId: 'unit-1', codigo: 'EQ-1', nome: 'Plataforma', ativo: true });
    create.flush({ id: 'team-1' });
    http.expectOne((item) => item.url === '/api/v1/equipes').flush(emptyPage);
  });

  it('loads dashboard counts from project and timesheet APIs', () => {
    const fixture = TestBed.createComponent(DashboardPage); fixture.detectChanges();
    const requests = http.match((item) => item.method === 'GET');
    expect(requests.length).toBeGreaterThanOrEqual(9);
    requests.forEach((request) => request.flush({ ...emptyPage, size: 1 }));
    fixture.detectChanges();
    expect(fixture.componentInstance['metrics']()?.totalProjects).toBe(0);
    expect(fixture.componentInstance['loading']()).toBe(false);
  });
});
