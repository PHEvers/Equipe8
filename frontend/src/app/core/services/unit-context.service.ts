import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { UnidadeNegocio, UserUnidadeNegocio } from '../models/gmud.models';
import { buildQueryParams, normalizePageResponse, PageResponse } from '../models/page.model';
import { AuthService } from '../auth/auth.service';

export const ALL_UNITS_SCOPE = 'ALL';

@Injectable({ providedIn: 'root' })
export class UnitContextService {
  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);
  private readonly baseUrl = environment.apiBaseUrl;

  private readonly unitsSignal = signal<UnidadeNegocio[]>([]);
  private readonly selectedUnitIdSignal = signal<string>('');
  private readonly loadingSignal = signal(false);
  private readonly errorSignal = signal('');

  readonly units = this.unitsSignal.asReadonly();
  readonly selectedUnitId = this.selectedUnitIdSignal.asReadonly();
  readonly loading = this.loadingSignal.asReadonly();
  readonly error = this.errorSignal.asReadonly();

  readonly isAdmin = computed(() => this.authService.isAdmin());
  readonly isGestorOnly = computed(
    () => this.authService.isGestor() && !this.authService.isAdmin(),
  );
  readonly canViewAllUnits = computed(() => this.authService.isAdmin());
  readonly isSingleUnitLocked = computed(
    () => !this.authService.isAdmin() && this.unitsSignal().length <= 1,
  );
  readonly allowedUnitIds = computed(() => this.unitsSignal().map((u) => u.id));

  readonly activeScopeLabel = computed(() => {
    const selected = this.selectedUnitIdSignal();
    if (this.canViewAllUnits() && selected === ALL_UNITS_SCOPE) {
      return 'Todas as Unidades (Visão Geral)';
    }
    const found = this.unitsSignal().find((u) => u.id === selected);
    return found ? `${found.codigo} — ${found.nome}` : 'Sem unidade selecionada';
  });

  readonly sidebarScopeLabel = computed(() => {
    const selected = this.selectedUnitIdSignal();
    if (this.canViewAllUnits() && selected === ALL_UNITS_SCOPE) {
      return 'Consolidado';
    }
    const found = this.unitsSignal().find((u) => u.id === selected);
    return found ? found.nome : '—';
  });

  loadContext(): void {
    const user = this.authService.user();
    if (!user) {
      this.clear();
      return;
    }

    this.loadingSignal.set(true);
    this.errorSignal.set('');

    const unitsParams = buildQueryParams({ page: 0, size: 200, sort: 'nome,asc' });

    if (this.authService.isAdmin()) {
      this.http
        .get<PageResponse<UnidadeNegocio>>(`${this.baseUrl}/unidades-negocio`, {
          params: unitsParams,
        })
        .pipe(
          map((raw) => normalizePageResponse<UnidadeNegocio>(raw, 200).content),
          catchError(() => {
            this.errorSignal.set('Não foi possível carregar as unidades de negócio.');
            return of([] as UnidadeNegocio[]);
          }),
        )
        .subscribe((units) => {
          this.unitsSignal.set(units);
          const current = this.selectedUnitIdSignal();
          const validCurrent =
            current === ALL_UNITS_SCOPE || units.some((u) => u.id === current);
          this.selectedUnitIdSignal.set(validCurrent ? current : ALL_UNITS_SCOPE);
          this.loadingSignal.set(false);
        });
      return;
    }

    if (!user.id) {
      this.unitsSignal.set([]);
      this.selectedUnitIdSignal.set('');
      this.errorSignal.set(
        'Identificador do usuário não localizado para carregar unidades vinculadas.',
      );
      this.loadingSignal.set(false);
      return;
    }

    const userLookupParams = buildQueryParams({ username: user.username, page: 0, size: 5 });
    this.http
      .get<PageResponse<{ id: string; username: string }>>(`${this.baseUrl}/usuarios`, { params: userLookupParams })
      .pipe(
        map((raw) => normalizePageResponse(raw, 5).content.find((item) => item.username === user.username)?.id ?? ''),
        switchMap((userId) => {
          if (!userId) throw new Error('Usuário não localizado.');
          const linksParams = buildQueryParams({ userId, page: 0, size: 200 });
          return forkJoin({
            links: this.http
              .get<PageResponse<UserUnidadeNegocio>>(`${this.baseUrl}/user-unidades-negocio`, { params: linksParams })
              .pipe(map((raw) => normalizePageResponse<UserUnidadeNegocio>(raw, 200).content)),
            allUnits: this.http
              .get<PageResponse<UnidadeNegocio>>(`${this.baseUrl}/unidades-negocio`, { params: unitsParams })
              .pipe(map((raw) => normalizePageResponse<UnidadeNegocio>(raw, 200).content)),
          });
        }),
      )
      .pipe(
        catchError(() => {
          this.errorSignal.set('Não foi possível carregar as unidades vinculadas ao usuário.');
          return of({ links: [] as UserUnidadeNegocio[], allUnits: [] as UnidadeNegocio[] });
        }),
      )
      .subscribe(({ links, allUnits }) => {
        const linkedIds = new Set(links.map((item) => item.unidadeNegocioId));
        const allowedUnits = allUnits.filter((unit) => linkedIds.has(unit.id));
        this.unitsSignal.set(allowedUnits);

        if (allowedUnits.length === 0) {
          this.selectedUnitIdSignal.set('');
          if (!this.errorSignal()) {
            this.errorSignal.set('Sua conta não possui unidades de negócio vinculadas.');
          }
        } else {
          const current = this.selectedUnitIdSignal();
          const keepsValid = allowedUnits.some((u) => u.id === current);
          this.selectedUnitIdSignal.set(keepsValid ? current : allowedUnits[0].id);
        }
        this.loadingSignal.set(false);
      });
  }

  selectUnit(unitId: string): void {
    if (unitId === ALL_UNITS_SCOPE) {
      if (this.canViewAllUnits()) {
        this.selectedUnitIdSignal.set(ALL_UNITS_SCOPE);
      }
      return;
    }

    if (this.unitsSignal().some((u) => u.id === unitId)) {
      this.selectedUnitIdSignal.set(unitId);
    }
  }

  resetToDefault(): void {
    if (this.canViewAllUnits()) {
      this.selectedUnitIdSignal.set(ALL_UNITS_SCOPE);
      return;
    }
    this.selectedUnitIdSignal.set(this.unitsSignal()[0]?.id ?? '');
  }

  resolveEffectiveUnitFilter(): string | null {
    const selected = this.selectedUnitIdSignal();
    if (this.canViewAllUnits()) {
      return selected && selected !== ALL_UNITS_SCOPE ? selected : null;
    }
    return selected || this.unitsSignal()[0]?.id || null;
  }

  clear(): void {
    this.unitsSignal.set([]);
    this.selectedUnitIdSignal.set('');
    this.errorSignal.set('');
    this.loadingSignal.set(false);
  }
}
