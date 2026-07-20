import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * Guards every dashboard route except `/login`. In this local demo, anyone
 * can self-issue a demo token from the login page, so this guard mainly
 * exists to demonstrate the intended production shape (redirect-to-login on
 * missing/expired token) rather than to enforce real access control.
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.isAuthenticated()) {
    return true;
  }

  return router.createUrlTree(['/login'], { queryParams: { redirectTo: state.url } });
};
