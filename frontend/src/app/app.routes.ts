import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { noAuthGuard } from './core/guards/no-auth.guard';
import { permissionGuard } from './core/guards/permission.guard';
import { MainLayoutComponent } from './layout/main-layout.component';
import { LoginPage } from './features/login/login.page';

export const routes: Routes = [
  {
    path: 'login',
    canActivate: [noAuthGuard],
    component: LoginPage,
    data: { title: 'Acesso' },
  },
  {
    path: '',
    canActivate: [authGuard],
    component: MainLayoutComponent,
    children: [
      {
        path: '',
        loadComponent: () => import('./features/dashboard/dashboard.page').then((m) => m.DashboardPage),
        data: { title: 'Dashboard' },
      },
      {
        path: 'projetos',
        canActivate: [permissionGuard],
        loadComponent: () => import('./features/projects/projects.page').then((m) => m.ProjectsPage),
        data: { title: 'Grid de Projetos', permissions: ['PROJETO_LER'] },
      },
      {
        path: 'unidades-negocio',
        canActivate: [permissionGuard],
        loadComponent: () => import('./features/units/units.page').then((m) => m.UnitsPage),
        data: { title: 'Grid de Unidades de Negócio', permissions: ['ADMIN_GERIR'] },
      },
      {
        path: 'equipes',
        canActivate: [permissionGuard],
        loadComponent: () => import('./features/teams/teams.page').then((m) => m.TeamsPage),
        data: { title: 'Grid de Equipes', permissions: ['PROJETO_ESCREVER'] },
      },
      {
        path: 'cadastros/:resource',
        loadComponent: () => import('./features/resource/resource.page').then((m) => m.ResourcePage),
        data: { title: 'Cadastros' },
      },
      { path: 'acesso-negado', loadComponent: () => import('./features/access-denied/access-denied.page').then((m) => m.AccessDeniedPage), data: { title: 'Acesso negado' } },
    ],
  },
  { path: '**', redirectTo: '' },
];
