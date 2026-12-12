import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthService } from '../core/auth/auth.service';
import { MenuConfigService } from '../core/services/menu-config.service';
import { ThemeService } from '../core/services/theme.service';
import { UnitContextService } from '../core/services/unit-context.service';
import { MainLayoutComponent } from './main-layout.component';

describe('MainLayoutComponent', () => {
  it('initializes the scope, renders the shell, and labels the current user', () => {
    const auth = { user: signal({ fullName: 'Ana Silva', username: 'ana', mfaEnabled: true }), userInitials: signal('AS'), roles: signal(['ROLE_ADMIN']), logout: vi.fn() };
    const menu = { visibleGroups: signal([]) };
    const theme = { isDark: signal(false), toggleTheme: vi.fn() };
    const scope = { loadContext: vi.fn(), clear: vi.fn(), sidebarScopeLabel: signal('Consolidado') };
    TestBed.configureTestingModule({ imports: [MainLayoutComponent], providers: [provideRouter([]), { provide: AuthService, useValue: auth }, { provide: MenuConfigService, useValue: menu }, { provide: ThemeService, useValue: theme }, { provide: UnitContextService, useValue: scope }] });
    const fixture = TestBed.createComponent(MainLayoutComponent); fixture.detectChanges();
    expect(scope.loadContext).toHaveBeenCalledOnce();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Ana Silva');
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Consolidado');
    fixture.componentInstance.logout();
    expect(scope.clear).toHaveBeenCalledOnce(); expect(auth.logout).toHaveBeenCalledOnce();
  });
});
