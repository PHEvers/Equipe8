import { signal } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import { ALL_UNITS_SCOPE, UnitContextService } from './unit-context.service';

const page = <T>(content: T[]) => ({ content, totalElements: content.length, totalPages: content.length ? 1 : 0, size: 200, number: 0, first: true, last: true, empty: !content.length });

describe('UnitContextService', () => {
  let auth: any; let service: UnitContextService; let http: HttpTestingController;
  beforeEach(() => {
    auth = { user: signal({ id: 'ana', username: 'ana' }), isAdmin: signal(false), isGestor: signal(true) };
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting(), { provide: AuthService, useValue: auth }] });
    service = TestBed.inject(UnitContextService); http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => { http.verify(); TestBed.resetTestingModule(); });

  it('loads a non-admin user UUID before querying linked business units', () => {
    service.loadContext();
    const lookup = http.expectOne((request) => request.url === '/api/v1/usuarios');
    expect(lookup.request.params.get('username')).toBe('ana');
    lookup.flush(page([{ id: 'user-uuid', username: 'ana' }]));
    http.expectOne((request) => request.url === '/api/v1/user-unidades-negocio' && request.params.get('userId') === 'user-uuid')
      .flush(page([{ userId: 'user-uuid', unidadeNegocioId: 'unit-1', gestorUnidade: true }]));
    http.expectOne((request) => request.url === '/api/v1/unidades-negocio')
      .flush(page([{ id: 'unit-1', codigo: '01', nome: 'São Paulo' }, { id: 'unit-2', codigo: '02', nome: 'Curitiba' }]));
    expect(service.units().map((unit) => unit.id)).toEqual(['unit-1']);
    expect(service.selectedUnitId()).toBe('unit-1');
    expect(service.resolveEffectiveUnitFilter()).toBe('unit-1');
  });

  it('loads all units for admins and supports the consolidated scope', () => {
    auth.isAdmin.set(true);
    service.loadContext();
    http.expectOne('/api/v1/unidades-negocio?page=0&size=200&sort=nome,asc').flush(page([{ id: 'unit-1', codigo: '01', nome: 'São Paulo' }]));
    expect(service.canViewAllUnits()).toBe(true);
    expect(service.selectedUnitId()).toBe(ALL_UNITS_SCOPE);
    expect(service.resolveEffectiveUnitFilter()).toBeNull();
    service.selectUnit('unit-1');
    expect(service.resolveEffectiveUnitFilter()).toBe('unit-1');
  });

  it('clears state and rejects inaccessible unit selections', () => {
    service.selectUnit('unknown');
    expect(service.selectedUnitId()).toBe('');
    service.clear();
    expect(service.units()).toEqual([]); expect(service.error()).toBe(''); expect(service.loading()).toBe(false);
  });
});
