import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { signal } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { authGuard, authMatchGuard } from './auth.guard';
import { noAuthGuard } from './no-auth.guard';
import { permissionGuard } from './permission.guard';

describe('route guards', () => {
  let auth: { isAuthenticated: ReturnType<typeof signal<boolean>>; hasAnyRole: ReturnType<typeof vi.fn>; hasAnyPermission: ReturnType<typeof vi.fn> };
  beforeEach(() => {
    auth = { isAuthenticated: signal(false), hasAnyRole: vi.fn(() => true), hasAnyPermission: vi.fn(() => true) };
    TestBed.configureTestingModule({ providers: [provideRouter([]), { provide: AuthService, useValue: auth }] });
  });

  it('protects private routes and redirects signed-in users away from login', () => {
    const router = TestBed.inject(Router);
    const unauthenticated = TestBed.runInInjectionContext(() => authGuard({} as any, {} as any));
    expect(unauthenticated.toString()).toBe('/login');
    expect(TestBed.runInInjectionContext(() => authMatchGuard({} as any, {} as any, {} as any)).toString()).toBe('/login');
    expect(TestBed.runInInjectionContext(() => noAuthGuard({} as any, {} as any))).toBe(true);
    auth.isAuthenticated.set(true);
    expect(TestBed.runInInjectionContext(() => authGuard({} as any, {} as any))).toBe(true);
    expect(TestBed.runInInjectionContext(() => noAuthGuard({} as any, {} as any)).toString()).toBe('/');
    expect(router).toBeTruthy();
  });

  it('allows authorized roles and redirects users without required permissions', () => {
    const route = { data: { roles: ['ROLE_ADMIN'], permissions: ['ADMIN_GERIR'] } } as any;
    auth.isAuthenticated.set(true);
    expect(TestBed.runInInjectionContext(() => permissionGuard(route, {} as any))).toBe(true);
    auth.hasAnyPermission.mockReturnValue(false);
    expect(TestBed.runInInjectionContext(() => permissionGuard(route, {} as any)).toString()).toBe('/acesso-negado');
    auth.isAuthenticated.set(false);
    expect(TestBed.runInInjectionContext(() => permissionGuard(route, {} as any)).toString()).toBe('/login');
  });
});
