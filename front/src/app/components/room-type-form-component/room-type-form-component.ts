import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { RoomTypeRequestDTO } from '../../models/room.type.model';
import { RoomTypeService } from '../../core/services/room-type-service';

@Component({
  selector: 'app-room-type-form-component',
  imports: [ReactiveFormsModule, RouterLink],
  styleUrl: './room-type-form-component.css',
  templateUrl: './room-type-form-component.html',
})
export class RoomTypeFormComponent {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly roomTypeService = inject(RoomTypeService);
  private readonly router = inject(Router);

  protected readonly submitting = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly form = this.fb.group({
    name: ['', [Validators.required, Validators.maxLength(50)]],
    capacity: [1, [Validators.required, Validators.min(1)]],
    description: ['', [Validators.required, Validators.maxLength(250)]],
    pricePerNight: [0, [Validators.required, Validators.min(0.01)]],
  });

  protected onSubmit(): void {
    if (this.form.invalid || this.submitting()) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.error.set(null);

    const payload: RoomTypeRequestDTO = this.form.getRawValue();

    this.roomTypeService.create(payload).subscribe({
      next: () => {
        this.submitting.set(false);
        this.router.navigate(['/staff-dashboard/rooms']);
      },
      error: () => {
        this.error.set('No se pudo crear el tipo de habitación.');
        this.submitting.set(false);
      },
    });
  }
}