import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  ActivatedRoute,
  NavigationEnd,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from '../core/auth/auth.service';
import { MenuConfigService } from '../core/services/menu-config.service';
import { ThemeService } from '../core/services/theme.service';
import { UnitContextService } from '../core/services/unit-context.service';
import { ToastContainerComponent } from '../shared/components/toast-container/toast-container.component';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, ToastContainerComponent],
  template: `
    <div class="gmud-shell">
      <!-- Sidebar Desktop -->
      <aside class="gmud-sidebar-desktop">
        <div class="p-3 border-bottom gmud-border d-flex align-items-center gap-2">
          <span class="gmud-brand-badge">G</span>
          <div>
            <div class="fw-bold lh-1">GMUD</div>
            <small class="text-body-secondary">Gestão &amp; Governança</small>
          </div>
        </div>

        <nav class="p-2 flex-grow-1 overflow-auto" aria-label="Menu principal">
          @for (group of menuConfig.visibleGroups(); track group.section) {
            <div>
              <div class="gmud-nav-section-title">{{ group.section }}</div>
              @for (item of group.items; track item.id) {
                <a
                  class="gmud-nav-link"
                  [routerLink]="item.route"
                  routerLinkActive="active"
                  [routerLinkActiveOptions]="{ exact: item.route === '/' }"
                >
                  <i class="bi" [class]="item.icon"></i>
                  <span>{{ item.label }}</span>
                </a>
              }
            </div>
          }
        </nav>

        <div class="p-3 border-top gmud-border small text-body-secondary">
          <div>
            2FA / MFA:
            @if (authService.user()?.mfaEnabled) {
              <span class="badge text-bg-success">Ativo</span>
            } @else {
              <span class="badge text-bg-secondary">Não configurado</span>
            }
          </div>
          <div class="mt-1">
            Escopo: <strong>{{ unitContext.sidebarScopeLabel() }}</strong>
          </div>
        </div>
      </aside>

      <!-- Offcanvas Mobile -->
      <div
        class="offcanvas offcanvas-start d-lg-none"
        [class.show]="mobileMenuOpen()"
        [style.visibility]="mobileMenuOpen() ? 'visible' : 'hidden'"
        tabindex="-1"
        id="gmudMobileSidebar"
        aria-labelledby="gmudMobileSidebarLabel"
      >
        <div class="offcanvas-header border-bottom gmud-border">
          <div class="d-flex align-items-center gap-2" id="gmudMobileSidebarLabel">
            <span class="gmud-brand-badge">G</span>
            <span class="fw-bold">GMUD</span>
          </div>
          <button
            type="button"
            class="btn-close"
            aria-label="Fechar menu"
            (click)="mobileMenuOpen.set(false)"
          ></button>
        </div>
        <div class="offcanvas-body p-2">
          @for (group of menuConfig.visibleGroups(); track group.section) {
            <div>
              <div class="gmud-nav-section-title">{{ group.section }}</div>
              @for (item of group.items; track item.id) {
                <a
                  class="gmud-nav-link"
                  [routerLink]="item.route"
                  routerLinkActive="active"
                  [routerLinkActiveOptions]="{ exact: item.route === '/' }"
                  (click)="mobileMenuOpen.set(false)"
                >
                  <i class="bi" [class]="item.icon"></i>
                  <span>{{ item.label }}</span>
                </a>
              }
            </div>
          }
        </div>
      </div>
      @if (mobileMenuOpen()) {
        <div class="offcanvas-backdrop fade show d-lg-none" (click)="mobileMenuOpen.set(false)"></div>
      }

      <!-- Área Principal -->
      <div class="gmud-main-wrapper">
        <header class="gmud-topbar px-3 px-lg-4 py-2 d-flex align-items-center justify-content-between gap-2">
          <div class="d-flex align-items-center gap-2">
            <button
              class="btn btn-outline-secondary btn-sm d-lg-none"
              type="button"
              aria-label="Abrir menu"
              (click)="mobileMenuOpen.set(true)"
            >
              <i class="bi bi-list fs-5"></i>
            </button>
            <nav aria-label="breadcrumb">
              <ol class="breadcrumb mb-0 small">
                <li class="breadcrumb-item">
                  <a routerLink="/" class="text-decoration-none">GMUD</a>
                </li>
                @if (sectionLabel()) {
                  <li class="breadcrumb-item text-body-secondary">{{ sectionLabel() }}</li>
                }
                <li class="breadcrumb-item active" aria-current="page">{{ pageTitle() }}</li>
              </ol>
            </nav>
          </div>

          <div class="d-flex align-items-center flex-wrap gap-2">
            <button
              type="button"
              class="btn btn-outline-secondary btn-sm"
              title="Alternar tema Light / Dark"
              (click)="themeService.toggleTheme()"
            >
              <i class="bi" [class]="themeService.isDark() ? 'bi-sun' : 'bi-moon-stars'"></i>
              <span class="d-none d-sm-inline ms-1">
                {{ themeService.isDark() ? 'Light' : 'Dark' }}
              </span>
            </button>

            <div class="d-flex align-items-center gap-2 ps-2 border-start gmud-border">
              <div class="text-end d-none d-md-block lh-1">
                <div class="fw-semibold small">
                  {{ authService.user()?.fullName || authService.user()?.username }}
                </div>
                <small class="text-body-secondary">{{ primaryRoleLabel() }}</small>
              </div>
              <span class="badge text-bg-primary rounded-pill">{{ authService.userInitials() }}</span>
              <button
                type="button"
                class="btn btn-outline-secondary btn-sm"
                title="Sair do sistema"
                (click)="logout()"
              >
                <i class="bi bi-box-arrow-right"></i>
                <span class="d-none d-sm-inline ms-1">Sair</span>
              </button>
            </div>
          </div>
        </header>

        <main class="container-fluid p-3 p-lg-4 flex-grow-1">
          <router-outlet />
        </main>

        <footer class="gmud-footer px-3 px-lg-4 py-2 d-flex justify-content-between flex-wrap gap-2">
          <span>GMUD &bull; Gestão &amp; Governança</span>
          <span>Angular 22 &bull; Bootstrap 5.3.9</span>
        </footer>
      </div>
    </div>

    <app-toast-container />
  `,
})
export class MainLayoutComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly authService = inject(AuthService);
  readonly menuConfig = inject(MenuConfigService);
  readonly themeService = inject(ThemeService);
  readonly unitContext = inject(UnitContextService);

  readonly mobileMenuOpen = signal(false);
  readonly pageTitle = signal('Dashboard');
  readonly sectionLabel = signal('');

  ngOnInit(): void {
    this.unitContext.loadContext();
    this.updateRouteMetadata();

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd => event instanceof NavigationEnd),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe(() => {
        this.mobileMenuOpen.set(false);
        this.updateRouteMetadata();
      });
  }

  primaryRoleLabel(): string {
    const roles = this.authService.roles();
    if (roles.includes('ROLE_ADMIN')) {
      return 'ROLE_ADMIN';
    }
    if (roles.includes('ROLE_GESTOR')) {
      return 'ROLE_GESTOR';
    }
    return roles[0] ?? 'ROLE_USER';
  }

  logout(): void {
    this.unitContext.clear();
    this.authService.logout();
  }

  private updateRouteMetadata(): void {
    let deepest: ActivatedRoute | null = this.route;
    while (deepest?.firstChild) {
      deepest = deepest.firstChild;
    }
    const data = deepest?.snapshot.data;
    this.pageTitle.set((data?.['title'] as string | undefined) ?? 'Dashboard');
    this.sectionLabel.set((data?.['section'] as string | undefined) ?? '');
  }
}
