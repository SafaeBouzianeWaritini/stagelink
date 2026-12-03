import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';
import { Role } from '../../models/stagelink.models';

export const roleGuard = (allowedRoles: Role[]): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);
    const currentRole = authService.userRole();

    if (authService.isAuthenticated() && currentRole && allowedRoles.includes(currentRole)) {
      return true;
    }

    router.navigate(['/login']);
    return false;
  };
};