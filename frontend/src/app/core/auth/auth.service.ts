import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiError } from '../models/api-error.model';
import { AuthStatus, AuthUser, LoginRequest, LoginResponse } from '../models/auth.model';

interface StoredSession { accessToken: string; refreshToken: string; user: AuthUser; }

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly statusSignal = signal<AuthStatus>('unauthenticated');
  private readonly userSignal = signal<AuthUser | null>(null);
  private readonly errorSignal = signal<ApiError | null>(null);
  private accessToken: string | null = null;
  private refreshToken: string | null = null;

  readonly status = this.statusSignal.asReadonly();
  readonly user = this.userSignal.asReadonly();
  readonly error = this.errorSignal.asReadonly();
  readonly pendingChallengeToken = signal<string | null>(null).asReadonly();
  readonly isAuthenticated = computed(() => this.statusSignal() === 'authenticated' && this.userSignal() !== null);
  readonly isAdmin = computed(() => this.hasRole('ROLE_ADMIN'));
  readonly isGestor = computed(() => this.hasRole('ROLE_GESTOR'));
  readonly roles = computed(() => this.userSignal()?.roles ?? []);
  readonly permissions = computed(() => this.userSignal()?.permissoes ?? []);
  readonly userInitials = computed(() => {
    const name = this.userSignal()?.fullName || this.userSignal()?.username || 'GM';
    const parts = name.trim().split(/\s+/);
    return parts.length >= 2 ? `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase() : name.slice(0, 2).toUpperCase();
  });

  constructor() {
    const raw = localStorage.getItem('gmud.session');
    if (raw) {
      try {
        const session = JSON.parse(raw) as StoredSession;
        this.accessToken = session.accessToken;
        this.refreshToken = session.refreshToken;
        this.userSignal.set(session.user);
        this.statusSignal.set('authenticated');
      } catch { localStorage.removeItem('gmud.session'); }
    }
  }

  getAccessToken(): string | null { return this.accessToken; }
  hasRole(role: string): boolean { return this.userSignal()?.roles.includes(role) ?? false; }
  hasAnyRole(requiredRoles?: readonly string[]): boolean { return !requiredRoles?.length || requiredRoles.some((role) => this.hasRole(role)); }
  hasPermission(permission: string): boolean {
    if (this.isAdmin()) return true;
    const permissions = this.userSignal()?.permissoes ?? [];
    return permissions.includes(permission);
  }
  hasAnyPermission(requiredPermissions?: readonly string[]): boolean { return !requiredPermissions?.length || requiredPermissions.some((permission) => this.hasPermission(permission)); }

  async login(credentials: LoginRequest): Promise<LoginResponse> {
    this.statusSignal.set('authenticating');
    this.errorSignal.set(null);
    try {
      const response = await firstValueFrom(this.http.post<LoginResponse>(`${environment.apiBaseUrl}/auth/login`, credentials));
      if (!response.accessToken || !response.refreshToken) throw new Error('A API não retornou os tokens de acesso.');
      this.storeSession(response);
      return response;
    } catch (err: any) {
      this.statusSignal.set('unauthenticated');
      const message = err?.error?.mensagem || err?.error?.message || 'Não foi possível entrar. Confira usuário e senha.';
      this.errorSignal.set({ status: err?.status ?? 0, erro: 'Falha no acesso', mensagem: message, dataHora: new Date().toISOString() });
      throw err;
    }
  }

  async completeMfa(): Promise<LoginResponse> { throw new Error('A API ainda não oferece verificação MFA durante o login.'); }

  async refreshAccessToken(): Promise<boolean> {
    if (!this.refreshToken) return false;
    try {
      const response = await firstValueFrom(this.http.post<LoginResponse>(`${environment.apiBaseUrl}/auth/refresh`, { refreshToken: this.refreshToken }));
      this.storeSession(response);
      return true;
    } catch { this.logout(false); return false; }
  }

  cancelMfaChallenge(): void { this.logout(false); }
  logout(navigate = true): void {
    this.accessToken = null;
    this.refreshToken = null;
    this.userSignal.set(null);
    this.statusSignal.set('unauthenticated');
    this.errorSignal.set(null);
    localStorage.removeItem('gmud.session');
    if (navigate) void this.router.navigate(['/login']);
  }

  private storeSession(response: LoginResponse): void {
    const claims = this.decodeToken(response.accessToken!);
    const role = response.role || claims.role || 'ROLE_USER';
    // O JWT atual carrega a role. Permissões são refletidas no cliente para navegação,
    // enquanto o backend continua sendo a fonte final de autorização.
    const permissionMap: Record<string, string[]> = {
      ROLE_ADMIN: ['ADMIN_GERIR', 'PROJETO_LER', 'PROJETO_ESCREVER', 'KANBAN_MOVER', 'TIMESHEET_LANCAR', 'TIMESHEET_APROVAR', 'GOVERNANCA_EXECUTIVA'],
      ROLE_GESTOR: ['PROJETO_LER', 'PROJETO_ESCREVER', 'KANBAN_MOVER', 'TIMESHEET_LANCAR', 'TIMESHEET_APROVAR', 'GOVERNANCA_EXECUTIVA'],
      ROLE_USER: ['PROJETO_LER', 'TIMESHEET_LANCAR'],
    };
    const user: AuthUser = { id: response.username!, username: response.username!, fullName: response.username!, email: '', roles: [role], permissoes: permissionMap[role] ?? [], enabled: true, mfaEnabled: false };
    this.accessToken = response.accessToken!;
    this.refreshToken = response.refreshToken!;
    this.userSignal.set(user);
    this.statusSignal.set('authenticated');
    localStorage.setItem('gmud.session', JSON.stringify({ accessToken: this.accessToken, refreshToken: this.refreshToken, user } satisfies StoredSession));
  }

  private decodeToken(token: string): { role?: string } {
    try { return JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/'))) as { role?: string }; }
    catch { return {}; }
  }
}
