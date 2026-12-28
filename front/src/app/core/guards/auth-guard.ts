import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from '../services/auth-service';

const hasNonGuestRole = (roles: readonly unknown[] | undefined): boolean =>
  Boolean(
    roles?.some((role) => {
      const raw =
        typeof role === 'string'
          ? role
          : (role as { name?: string; role?: string } | null)?.name ??
            (role as { name?: string; role?: string } | null)?.role ??
            '';
      const normalized = raw.toUpperCase().replace(/^ROLE_/, '');
      return normalized.length > 0 && normalized !== 'GUEST';
    })
  );

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  if (authService.currentUser() !== null) {
    return true;
  }

  return authService.cargarUsuarioActual().pipe(
    map(() => true),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};

export const staffGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const current = authService.currentUser();
  if (current !== null) {
    return hasNonGuestRole(current.roles) ? true : router.createUrlTree(['/user-data']);
  }

  return authService.cargarUsuarioActual().pipe(
    map((user) => (hasNonGuestRole(user.roles) ? true : router.createUrlTree(['/user-data']))),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};