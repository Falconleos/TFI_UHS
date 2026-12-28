import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth-service';
import { ThemeService } from '../../core/services/theme-service';
import { UserService } from '../../core/services/user-service';
import { ErrorResponseDTO } from '../../models/error.model';
import {
  UserPasswordChangeRequestDTO,
  UserResponseDTO,
  UserUpdateRequestDTO,
} from '../../models/user.model';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-user-data',
  styleUrl: './user-data.css',
  templateUrl: './user-data.html',
})
export class UserData implements OnInit, OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly userService = inject(UserService);
  private readonly themeService = inject(ThemeService);
  private readonly router = inject(Router);

  readonly profile = signal<UserResponseDTO | null>(this.authService.currentUser());
  readonly avatarUrl = signal<string | null>(null);
  readonly loadingProfile = signal(false);
  readonly savingProfile = signal(false);
  readonly savingPassword = signal(false);
  readonly uploadingAvatar = signal(false);
  readonly profileMessage = signal<string | null>(null);
  readonly profileError = signal<string | null>(null);
  readonly passwordMessage = signal<string | null>(null);
  readonly passwordError = signal<string | null>(null);
  readonly avatarMessage = signal<string | null>(null);
  readonly avatarError = signal<string | null>(null);
  readonly isDarkTheme = this.themeService.isDark;

  readonly profileForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
    surname: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(80)]],
    dni: [{ value: '', disabled: true }],
    gender: ['', [Validators.maxLength(20)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(120)]],
    phoneNumber: [
      '',
      [
        Validators.minLength(6),
        Validators.maxLength(25),
        Validators.pattern(/^[0-9+()\s-]*$/),
      ],
    ],
    address: ['', [Validators.maxLength(160)]],
    birthDay: ['', [Validators.required]],
  });

  readonly passwordForm = this.fb.nonNullable.group({
    currentPassword: ['', [Validators.required]],
    newPassword: ['', [Validators.required, Validators.minLength(6), Validators.maxLength(100)]],
    confirmPassword: ['', [Validators.required]],
  });

  ngOnInit(): void {
    this.cargarPerfil();
  }

  ngOnDestroy(): void {
    this.limpiarAvatarUrl();
  }

  toggleTheme(): void {
    this.themeService.toggleTheme();
  }

  cargarPerfil(): void {
    this.loadingProfile.set(true);
    this.profileError.set(null);

    this.authService.cargarUsuarioActual().subscribe({
      next: (user) => {
        this.loadingProfile.set(false);
        this.profile.set(user);
        this.profileForm.patchValue({
          name: user.name,
          surname: user.surname,
          dni: user.dni,
          gender: user.gender ?? '',
          email: user.email,
          phoneNumber: user.phoneNumber ?? '',
          address: user.address ?? '',
          birthDay: user.birthDay,
        });
        this.cargarAvatar(user.id);
      },
      error: (err: HttpErrorResponse) => {
        this.loadingProfile.set(false);
        this.profileError.set(this.extraerMensajeError(err, 'No se pudo cargar el perfil.'));
      },
    });
  }

  onAvatarSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    input.value = '';

    if (!file) {
      return;
    }

    this.avatarMessage.set(null);
    this.avatarError.set(null);

    const allowedTypes = ['image/jpeg', 'image/png', 'image/webp'];
    if (!allowedTypes.includes(file.type)) {
      this.avatarError.set('Formato no permitido. Usá JPG, PNG o WEBP.');
      return;
    }

    const maxBytes = 2 * 1024 * 1024;
    if (file.size > maxBytes) {
      this.avatarError.set('La imagen supera el tamaño máximo permitido (2 MB).');
      return;
    }

    const currentId = this.profile()?.id;
    if (currentId == null) {
      this.avatarError.set('No se pudo identificar el usuario actual.');
      return;
    }

    this.uploadingAvatar.set(true);
    this.userService.uploadProfilePicture(currentId, file).subscribe({
      next: () => {
        this.uploadingAvatar.set(false);
        this.avatarMessage.set('Foto de perfil actualizada.');
        this.cargarAvatar(currentId);
      },
      error: (err: HttpErrorResponse) => {
        this.uploadingAvatar.set(false);
        this.avatarError.set(
          this.extraerMensajeError(err, 'No se pudo actualizar la foto de perfil.')
        );
      },
    });
  }

  guardarPerfil(): void {
    if (this.profileForm.invalid) {
      this.profileForm.markAllAsTouched();
      return;
    }

    const currentId = this.profile()?.id;
    if (currentId == null) {
      this.profileError.set('No se pudo identificar el usuario actual.');
      return;
    }

    this.savingProfile.set(true);
    this.profileMessage.set(null);
    this.profileError.set(null);

    const raw = this.profileForm.getRawValue();
    const payload: UserUpdateRequestDTO = {
      name: raw.name.trim(),
      surname: raw.surname.trim(),
      gender: raw.gender.trim() || null,
      email: raw.email.trim(),
      phoneNumber: raw.phoneNumber.trim() || null,
      address: raw.address.trim() || null,
      birthDay: raw.birthDay,
    };

    this.userService.updateProfile(currentId, payload).subscribe({
      next: (updated: UserResponseDTO) => {
        this.savingProfile.set(false);
        this.profile.set(updated);
        this.authService.cargarUsuarioActual().subscribe();
        this.profileMessage.set('Datos actualizados correctamente.');
      },
      error: (err: HttpErrorResponse) => {
        this.savingProfile.set(false);
        this.profileError.set(this.extraerMensajeError(err, 'No se pudieron guardar los cambios.'));
      },
    });
  }

  cambiarPassword(): void {
    this.passwordMessage.set(null);
    this.passwordError.set(null);

    if (this.passwordForm.invalid) {
      this.passwordForm.markAllAsTouched();
      if (this.passwordForm.controls.newPassword.hasError('minlength')) {
        this.passwordError.set('La nueva contraseña debe tener al menos 6 caracteres.');
      }
      return;
    }

    const raw = this.passwordForm.getRawValue();
    if (raw.newPassword !== raw.confirmPassword) {
      this.passwordError.set('La nueva contraseña y su confirmación no coinciden.');
      return;
    }

    const currentId = this.profile()?.id;
    if (currentId == null) {
      this.passwordError.set('No se pudo identificar el usuario actual.');
      return;
    }

    this.savingPassword.set(true);
    const payload: UserPasswordChangeRequestDTO = {
      currentPassword: raw.currentPassword,
      newPassword: raw.newPassword,
    };

    this.userService.changePassword(currentId, payload).subscribe({
      next: () => {
        this.savingPassword.set(false);
        this.passwordForm.reset();
        this.passwordMessage.set('Contraseña actualizada.');
      },
      error: (err: HttpErrorResponse) => {
        this.savingPassword.set(false);
        this.passwordError.set(
          this.extraerMensajeError(err, 'No se pudo cambiar la contraseña.')
        );
      },
    });
  }

  logout(): void {
    this.authService.logout().subscribe({
      next: () => this.router.navigate(['/']),
      error: () => this.router.navigate(['/']),
    });
  }

  private cargarAvatar(userId: number): void {
    this.userService.getProfilePicture(userId).subscribe({
      next: (blob) => {
        this.limpiarAvatarUrl();
        this.avatarUrl.set(URL.createObjectURL(blob));
      },
      error: () => {
        this.limpiarAvatarUrl();
      },
    });
  }

  private limpiarAvatarUrl(): void {
    const currentUrl = this.avatarUrl();
    if (currentUrl) {
      URL.revokeObjectURL(currentUrl);
      this.avatarUrl.set(null);
    }
  }

  private extraerMensajeError(err: HttpErrorResponse, fallback: string): string {
    const body = err.error as Partial<ErrorResponseDTO> | null;
    if (body?.message) {
      return body.message;
    }
    if (err.status === 0) {
      return 'No se pudo conectar con el servidor.';
    }
    return fallback;
  }
}