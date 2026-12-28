import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { of, switchMap } from 'rxjs';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';
import { UserService } from '../../core/services/user-service';
import { ErrorResponseDTO } from '../../models/error.model';
import { UserCreateRequestDTO } from '../../models/user.model';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-register',
  styleUrl: './register.css',
  templateUrl: './register.html',
})
export class Register implements OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);
  private readonly themeService = inject(ThemeService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly selectedAvatar = signal<File | null>(null);
  readonly avatarPreviewUrl = signal<string | null>(null);
  readonly isDarkTheme = this.themeService.isDark;

  readonly form = this.fb.nonNullable.group({
    username: ['', [Validators.required, Validators.minLength(3)]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    name: ['', [Validators.required]],
    surname: ['', [Validators.required]],
    dni: ['', [Validators.required]],
    gender: [''],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: [''],
    address: [''],
    birthDay: ['', [Validators.required]],
  });

  ngOnDestroy(): void {
    this.revokePreview();
  }

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  onAvatarSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    this.errorMessage.set(null);

    if (!file) {
      this.clearAvatar();
      return;
    }

    const allowedTypes = ['image/jpeg', 'image/png', 'image/webp'];
    if (!allowedTypes.includes(file.type)) {
      input.value = '';
      this.clearAvatar();
      this.errorMessage.set('Formato de foto no permitido. Usá JPG, PNG o WEBP.');
      return;
    }

    const maxBytes = 2 * 1024 * 1024;
    if (file.size > maxBytes) {
      input.value = '';
      this.clearAvatar();
      this.errorMessage.set('La foto supera el tamaño máximo permitido (2 MB).');
      return;
    }

    this.revokePreview();
    this.selectedAvatar.set(file);
    this.avatarPreviewUrl.set(URL.createObjectURL(file));
  }

  clearAvatar(): void {
    this.selectedAvatar.set(null);
    this.revokePreview();
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorMessage.set(null);

    const raw = this.form.getRawValue();
    const payload: UserCreateRequestDTO = {
      username: raw.username.trim(),
      password: raw.password,
      name: raw.name.trim(),
      surname: raw.surname.trim(),
      dni: raw.dni.trim(),
      gender: raw.gender.trim() || null,
      email: raw.email.trim(),
      phoneNumber: raw.phoneNumber.trim() || null,
      address: raw.address.trim() || null,
      birthDay: raw.birthDay,
    };

    const avatar = this.selectedAvatar();

    this.authService
      .registerAndLogin(payload)
      .pipe(
        switchMap(() => {
          if (!avatar) {
            return of(null);
          }
          return this.userService.getMe().pipe(
            switchMap((me) => this.userService.uploadProfilePicture(me.id, avatar))
          );
        })
      )
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.clearAvatar();
          this.router.navigate(['/user-data']);
        },
        error: (err: HttpErrorResponse) => {
          this.loading.set(false);
          this.errorMessage.set(this.extraerMensajeError(err));
        },
      });
  }

  private revokePreview(): void {
    const current = this.avatarPreviewUrl();
    if (current) {
      URL.revokeObjectURL(current);
      this.avatarPreviewUrl.set(null);
    }
  }

  private extraerMensajeError(err: HttpErrorResponse): string {
    const body = err.error as Partial<ErrorResponseDTO> | null;
    if (body?.message) {
      return body.message;
    }
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }
    return 'No se pudo completar el registro. Revisá los datos.';
  }
}