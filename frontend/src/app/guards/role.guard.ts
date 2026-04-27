import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../core/services/auth.service';
import { Role } from '../core/models/api.models';

export function roleGuard(...allowed: Role[]): CanActivateFn {
  return () => {
    const auth = inject(AuthService);
    const router = inject(Router);
    const role = auth.getRole();
    if (role && allowed.includes(role)) {
      return true;
    }
    return router.parseUrl('/dashboard');
  };
}
