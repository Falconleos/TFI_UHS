import { HttpErrorResponse, HttpHandlerFn, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthService } from '../services/auth-service';

export const authInterceptor: HttpInterceptorFn = (req: HttpRequest<unknown>, next: HttpHandlerFn) => {
  const authService = inject(AuthService);

  // 1. Mandar siempre las cookies HttpOnly al backend
  const reqConCredenciales = req.clone({
    withCredentials: true,
  });

  return next(reqConCredenciales).pipe(
    catchError((error: HttpErrorResponse) => {
      const esRutaAuth =
        req.url.includes('/api/auth/login') ||
        req.url.includes('/api/auth/refresh') ||
        req.url.includes('/api/auth/logout');

      // 2. Si venció el accessToken (180000 ms), renovar usando la cookie del refreshToken
      if (error.status === 401 && !esRutaAuth) {
        return authService.refreshToken().pipe(
          switchMap(() => next(reqConCredenciales)),
          catchError((refreshError) => {
            authService.limpiarSesion();
            return throwError(() => refreshError);
          })
        );
      }

      return throwError(() => error);
    })
  );
};