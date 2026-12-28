import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';
import { ErrorResponseDTO } from '../../models/error.model';
import { UserResponseDTO } from '../../models/user.model';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-login',
  styleUrl: './login.css',
  templateUrl: './login.html',
})
export class Login {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly themeService = inject(ThemeService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly isDarkTheme = this.themeService.isDark;

  readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required]],
    password: ['', [Validators.required]],
  });

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);

    const credentials = {
      username: this.form.controls.username.value.trim(),
      password: this.form.controls.password.value,
    };

    this.authService.login(credentials).subscribe({
      next: (user: UserResponseDTO | void) => {
        this.loading.set(false);
        const resolvedUser = user ?? this.authService.currentUser();
        const isStaff = this.hasNonGuestRole(resolvedUser?.roles);

        this.router.navigate([isStaff ? '/staff-dashboard' : '/user-data']);
      },
      error: (err: HttpErrorResponse) => {
        this.loading.set(false);
        const dto = this.parseErrorDto(err);
        console.error('ErrorResponseDTO:', dto ?? err.error);
        this.errorMessage.set(this.extraerMensajeError(err, dto));
      },
    });
  }

  private hasNonGuestRole(roles: readonly unknown[] | undefined): boolean {
    if (!roles?.length) {
      return false;
    }

    return roles.some((role) => {
      const raw =
        typeof role === 'string'
          ? role
          : (role as { name?: string; role?: string } | null)?.name ??
            (role as { name?: string; role?: string } | null)?.role ??
            '';
      const normalized = raw.toUpperCase().replace(/^ROLE_/, '');
      return normalized.length > 0 && normalized !== 'GUEST';
    });
  }

  private parseErrorDto(err: HttpErrorResponse): Partial<ErrorResponseDTO> | null {
    if (!err.error) {
      return null;
    }
    if (typeof err.error === 'string') {
      try {
        return JSON.parse(err.error) as Partial<ErrorResponseDTO>;
      } catch {
        return { message: err.error };
      }
    }
    if (typeof err.error === 'object') {
      return err.error as Partial<ErrorResponseDTO>;
    }
    return null;
  }

  private extraerMensajeError(
    err: HttpErrorResponse,
    body: Partial<ErrorResponseDTO> | null
  ): string {
    if (body?.message) {
      return body.message;
    }
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }
    if (err.status === 401) {
      return 'Usuario o contraseña incorrectos.';
    }
    return 'No se pudo iniciar sesión. Revisá tus credenciales.';
  }
}