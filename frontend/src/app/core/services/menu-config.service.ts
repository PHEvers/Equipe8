import { Injectable, computed, inject } from '@angular/core';
import { AuthService } from '../auth/auth.service';
import { RESOURCE_DEFINITIONS } from '../../features/resource/resource-catalog';

export interface MenuItem {
  id: string;
  label: string;
  icon: string;
  route: string;
  requiredRoles?: readonly string[];
  requiredPermissions?: readonly string[];
}

export interface MenuGroup {
  section: string;
  items: readonly MenuItem[];
}

const GMUD_MENU_GROUPS: readonly MenuGroup[] = [
  {
    section: 'Principal',
    items: [
      {
        id: 'dashboard',
        label: 'Dashboard',
        icon: 'bi-speedometer2',
        route: '/',
      },
      {
        id: 'projetos',
        label: 'Grid de Projetos',
        icon: 'bi-kanban',
        route: '/projetos',
        requiredPermissions: ['PROJETO_LER'],
      },
      {
        id: 'unidades-negocio',
        label: 'Grid de Unidades',
        icon: 'bi-buildings',
        route: '/unidades-negocio',
        requiredPermissions: ['ADMIN_GERIR'],
      },
      {
        id: 'equipes',
        label: 'Grid de Equipes',
        icon: 'bi-people',
        route: '/equipes',
        requiredPermissions: ['PROJETO_ESCREVER'],
      },
    ],
  },
  ...(['Portfólio', 'Execução', 'Equipes e horas', 'Administração'] as const).map((section) => ({
    section,
    items: RESOURCE_DEFINITIONS.filter((resource) => resource.section === section && !['projetos', 'unidades-negocio', 'equipes'].includes(resource.key)).map((resource) => ({
      id: resource.key,
      label: resource.label,
      icon: resource.icon,
      route: `/cadastros/${resource.key}`,
      ...(section === 'Administração' ? { requiredRoles: ['ROLE_ADMIN'] as const } : {}),
    })),
  })),
];

@Injectable({ providedIn: 'root' })
export class MenuConfigService {
  private readonly authService = inject(AuthService);

  readonly visibleGroups = computed<MenuGroup[]>(() => {
    if (!this.authService.isAuthenticated()) {
      return [];
    }

    return GMUD_MENU_GROUPS.map((group) => ({
      section: group.section,
      items: group.items.filter((item) => this.isItemVisible(item)),
    })).filter((group) => group.items.length > 0);
  });

  isItemVisible(item: MenuItem): boolean {
    const roleOk = this.authService.hasAnyRole(item.requiredRoles);
    const permissionOk = this.authService.hasAnyPermission(item.requiredPermissions);
    return roleOk && permissionOk;
  }
}
