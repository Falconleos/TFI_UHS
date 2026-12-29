import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, finalize, of, shareReplay, switchMap, tap, throwError } from 'rxjs';
import { environment } from '../../enviroments/enviroments';
import { LoginRequest, TokenResponse } from '../../models/auth.model';
import { UserCreateRequestDTO, UserResponseDTO } from '../../models/user.model';
import { UserService } from './user-service';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly userService = inject(UserService);
  private readonly authUrl = `${environment.apiUrl}/api/auth`;


  // Usuario logueado actual (null si no hay sesión)
  private readonly _currentUser = signal<UserResponseDTO | null>(null);

  // Guarda el refresh activo para no repetirlo si vencen varias peticiones a la vez
  private refreshEnCurso$: Observable<void> | null = null;

  readonly currentUser = this._currentUser.asReadonly();
  readonly isAuthenticated = computed(() => this._currentUser() !== null);
  readonly isStaff = computed(() => {
    const roles = this._currentUser()?.roles ?? [];
    return roles.some((role) => role !== 'GUEST');
  });

  // Inicia sesión (el backend guarda las cookies HttpOnly) y trae el perfil
  login(request: LoginRequest): Observable<UserResponseDTO> {
    return this.http
      .post<TokenResponse>(`${this.authUrl}/login`, request, { withCredentials: true })
      .pipe(switchMap(() => this.cargarUsuarioActual()));
  }

  // Registra por endpoint público /api/auth/register y luego inicia sesión
  registerAndLogin(request: UserCreateRequestDTO): Observable<UserResponseDTO> {
    return this.http
      .post<unknown>(`${this.authUrl}/register`, request, { withCredentials: true })
      .pipe(
        switchMap(() =>
          this.login({ username: request.username, password: request.password })
        )
      );
  }

  // Pide /api/users/me y actualiza el signal
  cargarUsuarioActual(): Observable<UserResponseDTO> {
    return this.userService.getMe().pipe(
      tap((user) => this._currentUser.set(user))
    );
  }

  // Renueva la cookie de accessToken usando la cookie de refreshToken
  refreshToken(): Observable<void> {
    if (this.refreshEnCurso$) {
      return this.refreshEnCurso$;
    }

    this.refreshEnCurso$ = this.http
      .post<void>(`${this.authUrl}/refresh`, {}, { withCredentials: true })
      .pipe(
        shareReplay(1),
        finalize(() => {
          this.refreshEnCurso$ = null;
        }),
        catchError((error) => {
          this.limpiarSesion();
          return throwError(() => error);
        })
      );

    return this.refreshEnCurso$;
  }

  // Cierra sesión en el backend y limpia el estado local
  logout(): Observable<void> {
    return this.http.post<void>(`${this.authUrl}/logout`, {}, { withCredentials: true }).pipe(
      catchError(() => of(void 0)),
      tap(() => this.limpiarSesion())
    );
  }

  // Borra el usuario en memoria
  limpiarSesion(): void {
    this._currentUser.set(null);
    this.refreshEnCurso$ = null;
  }
}