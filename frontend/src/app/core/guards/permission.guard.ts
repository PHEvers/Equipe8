import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../auth/auth.service';

export const permissionGuard: CanActivateFn = (route: ActivatedRouteSnapshot) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (!authService.isAuthenticated()) {
    return router.createUrlTree(['/login']);
  }

  const requiredRoles = route.data['roles'] as readonly string[] | undefined;
  const requiredPermissions = route.data['permissions'] as readonly string[] | undefined;

  const roleAllowed = authService.hasAnyRole(requiredRoles);
  const permissionAllowed = authService.hasAnyPermission(requiredPermissions);

  if (roleAllowed && permissionAllowed) {
    return true;
  }

  return router.createUrlTree(['/acesso-negado']);
};
