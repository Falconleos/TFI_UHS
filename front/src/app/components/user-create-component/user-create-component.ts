import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { UserService } from '../../core/services/user-service';
import { UserCreateRequestDTO, UserResponseDTO } from '../../models/user.model';

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-user-create-component',
  styleUrl: './user-create-component.css',
  templateUrl: './user-create-component.html',
})
export class UserCreateComponent {
  private readonly fb = inject(FormBuilder);
  private readonly userService = inject(UserService);
  private readonly router = inject(Router);

  readonly submitting = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly createdUser = signal<UserResponseDTO | null>(null);
  readonly selectedAvatar = signal<File | null>(null);
  readonly avatarWarning = signal<string | null>(null);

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

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] ?? null;
    this.selectedAvatar.set(file);
    this.avatarWarning.set(null);
  }

  submit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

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

    this.submitting.set(true);
    this.errorMessage.set(null);
    this.avatarWarning.set(null);
    this.createdUser.set(null);

    this.userService
      .create(payload)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (created) => {
          this.createdUser.set(created);
          this.form.reset();

          const avatar = this.selectedAvatar();
          if (avatar) {
            this.userService.uploadProfilePicture(created.id, avatar).subscribe({
              next: () => {
                this.selectedAvatar.set(null);
                this.backToUsers(created.id);
              },
              error: () => {
                this.avatarWarning.set(
                  'El usuario se creó, pero no se pudo subir la foto de perfil.'
                );
                this.backToUsers(created.id);
              },
            });
            return;
          }

          this.backToUsers(created.id);
        },
        error: (err) => {
          this.errorMessage.set(
            err?.error?.message ?? 'No se pudo crear el usuario.'
          );
        },
      });
  }

  backToUsers(createdUserId?: number): void {
    void this.router.navigate(['/staff-dashboard/users'], {
      state: createdUserId !== undefined ? { createdUserId } : undefined,
    });
  }
}