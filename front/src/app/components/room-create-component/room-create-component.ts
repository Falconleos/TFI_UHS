import { CurrencyPipe } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { RoomService } from '../../core/services/room-service';
import { RoomTypeService } from '../../core/services/room-type-service';
import { RoomCreateRequestDTO, RoomState } from '../../models/room.model';
import { RoomTypeResponseDTO } from '../../models/room.type.model';

interface ImagePreviewItem {
  id: string;
  src: string;
  label: string;
  isObjectUrl: boolean;
}

const DEFAULT_ROOM_STATE: RoomState = 'AVAILABLE';
const MAX_IMAGES = 8;

@Component({
  imports: [CurrencyPipe, ReactiveFormsModule, RouterLink],
  selector: 'app-room-create-component',
  styleUrl: './room-create-component.css',
  templateUrl: './room-create-component.html',
})
export class RoomCreateComponent implements OnInit, OnDestroy {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly roomService = inject(RoomService);
  private readonly roomTypeService = inject(RoomTypeService);

  protected readonly roomTypes = signal<RoomTypeResponseDTO[]>([]);
  protected readonly selectedType = signal<RoomTypeResponseDTO | null>(null);
  protected readonly images = signal<ImagePreviewItem[]>([]);
  protected readonly imageUrlInput = signal('');
  protected readonly imageError = signal<string | null>(null);
  protected readonly loadingTypes = signal(true);
  protected readonly submitting = signal(false);
  protected readonly submitError = signal<string | null>(null);

  protected readonly remainingSlots = computed(() => MAX_IMAGES - this.images().length);

  protected readonly form = this.fb.nonNullable.group({
    roomTypeId: [0, [Validators.required, Validators.min(1)]],
    number: [null as number | null, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    const navState = history.state as { roomType?: RoomTypeResponseDTO } | undefined;
    const queryTypeId = Number(this.route.snapshot.queryParamMap.get('roomTypeId'));

    if (navState?.roomType) {
      this.selectedType.set(navState.roomType);
      this.form.patchValue({ roomTypeId: navState.roomType.id });
    } else if (queryTypeId > 0) {
      this.form.patchValue({ roomTypeId: queryTypeId });
    }

    this.roomTypeService.findAll().subscribe({
      next: (types) => {
        this.roomTypes.set(types);
        const targetId = this.form.controls.roomTypeId.value || types[0]?.id || 0;
        const found = types.find((t) => t.id === targetId) ?? null;

        if (found) {
          this.selectedType.set(found);
          this.form.patchValue({ roomTypeId: found.id });
        }
        this.loadingTypes.set(false);
      },
      error: () => {
        this.submitError.set('No se pudieron cargar los tipos de habitación.');
        this.loadingTypes.set(false);
      },
    });

    this.form.controls.roomTypeId.valueChanges.subscribe((id) => {
      const found = this.roomTypes().find((t) => t.id === Number(id)) ?? null;
      this.selectedType.set(found);
    });
  }

  ngOnDestroy(): void {
    this.revokeAllObjectUrls();
  }

  protected onUrlInput(value: string): void {
    this.imageUrlInput.set(value);
    if (this.imageError()) {
      this.imageError.set(null);
    }
  }

  protected addImageUrl(): void {
    const raw = this.imageUrlInput().trim();
    this.imageError.set(null);

    if (!raw) {
      return;
    }
    if (this.remainingSlots() <= 0) {
      this.imageError.set(`Máximo de ${MAX_IMAGES} fotos por habitación.`);
      return;
    }
    if (!this.isValidImageUrl(raw)) {
      this.imageError.set('Ingresá una URL válida (http/https) o data:image.');
      return;
    }

    this.images.update((current) => [
      ...current,
      {
        id: crypto.randomUUID(),
        src: raw,
        label: this.extractFileLabel(raw),
        isObjectUrl: false,
      },
    ]);
    this.imageUrlInput.set('');
  }

  protected onFilesSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const files = input.files;
    this.imageError.set(null);

    if (!files || files.length === 0) {
      return;
    }

    const available = this.remainingSlots();
    if (available <= 0) {
      this.imageError.set(`Ya alcanzaste el límite de ${MAX_IMAGES} fotos.`);
      input.value = '';
      return;
    }

    const selected = Array.from(files).slice(0, available);
    const nextItems: ImagePreviewItem[] = [];

    for (const file of selected) {
      if (!file.type.startsWith('image/')) {
        this.imageError.set(`"${file.name}" no es una imagen válida.`);
        continue;
      }
      if (file.size > 5 * 1024 * 1024) {
        this.imageError.set(`"${file.name}" supera el límite de 5 MB.`);
        continue;
      }
      nextItems.push({
        id: crypto.randomUUID(),
        src: URL.createObjectURL(file),
        label: file.name,
        isObjectUrl: true,
      });
    }

    if (files.length > available) {
      this.imageError.set(`Solo se agregaron ${available} foto(s) por el límite de ${MAX_IMAGES}.`);
    }

    if (nextItems.length > 0) {
      this.images.update((current) => [...current, ...nextItems]);
    }

    input.value = '';
  }

  protected removeImage(id: string): void {
    this.images.update((current) => {
      const target = current.find((item) => item.id === id);
      if (target?.isObjectUrl) {
        URL.revokeObjectURL(target.src);
      }
      return current.filter((item) => item.id !== id);
    });
  }

  protected handlePreviewError(id: string): void {
    this.imageError.set('No se pudo cargar una vista previa; revisá la URL o eliminá la foto.');
    this.removeImage(id);
  }

  protected submit(): void {
    this.submitError.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const raw = this.form.getRawValue();
    const imageValues = this.images()
      .filter((img) => !img.isObjectUrl)
      .map((img) => img.src);

    const payload: RoomCreateRequestDTO = {
      number: Number(raw.number),
      roomTypeId: Number(raw.roomTypeId),
      state: DEFAULT_ROOM_STATE,
      images: imageValues.length > 0 ? imageValues : null,
    };

    this.submitting.set(true);

    this.roomService.create(payload).subscribe({
      next: () => {
        this.submitting.set(false);
        this.router.navigate(['/staff-dashboard/rooms']);
      },
      error: (err) => {
        this.submitting.set(false);
        this.submitError.set(
          err?.error?.message ??
            'No se pudo crear la habitación. Verificá que el número no esté duplicado.'
        );
      },
    });
  }

  private isValidImageUrl(value: string): boolean {
    if (value.startsWith('data:image/')) {
      return true;
    }
    try {
      const parsed = new URL(value);
      return parsed.protocol === 'https:' || parsed.protocol === 'http:';
    } catch {
      return false;
    }
  }

  private extractFileLabel(url: string): string {
    if (url.startsWith('data:image/')) {
      return 'Imagen adjunta';
    }
    try {
      const pathname = new URL(url).pathname;
      const last = pathname.split('/').filter(Boolean).pop();
      return last || 'Foto externa';
    } catch {
      return 'Foto externa';
    }
  }

  private revokeAllObjectUrls(): void {
    for (const item of this.images()) {
      if (item.isObjectUrl) {
        URL.revokeObjectURL(item.src);
      }
    }
  }
}