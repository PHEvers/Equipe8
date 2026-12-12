import { signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { AuthService } from '../auth/auth.service';
import { MenuConfigService } from './menu-config.service';

describe('MenuConfigService', () => {
  it('hides menu groups when signed out and filters by role and permissions when signed in', () => {
    const auth = {
      isAuthenticated: signal(false),
      hasAnyRole: vi.fn((roles?: readonly string[]) => !roles?.includes('ROLE_ADMIN')),
      hasAnyPermission: vi.fn(() => true),
    };
    TestBed.configureTestingModule({ providers: [{ provide: AuthService, useValue: auth }] });
    const menu = TestBed.inject(MenuConfigService);
    expect(menu.visibleGroups()).toEqual([]);
    auth.isAuthenticated.set(true);
    const groups = menu.visibleGroups();
    expect(groups.some((group) => group.items.some((item) => item.id === 'projetos'))).toBe(true);
    expect(groups.some((group) => group.section === 'Administração')).toBe(false);
    expect(menu.isItemVisible({ id: 'x', label: 'x', icon: '', route: '/', requiredPermissions: ['NO'] })).toBe(true);
  });
});
