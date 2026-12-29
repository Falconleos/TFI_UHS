import { CurrencyPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { RoomTypeResponseDTO } from '../../models/room.type.model';
import { RoomResponseDTO } from '../../models/room.model';
import { RoomTypeService } from '../../core/services/room-type-service';
import { RoomService } from '../../core/services/room-service';

@Component({
  imports: [CurrencyPipe, RouterLink],
  selector: 'app-room-management-component',
  styleUrl: './room-management-component.css',
  templateUrl: './room-management-component.html',
})
export class RoomManagementComponent implements OnInit {
  private readonly roomTypeService = inject(RoomTypeService);
  private readonly roomService = inject(RoomService);
  private readonly router = inject(Router);

  protected readonly roomTypes = signal<RoomTypeResponseDTO[]>([]);
  protected readonly rooms = signal<RoomResponseDTO[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal<string | null>(null);
  protected readonly selectedRoomTypeForCreate = signal<RoomTypeResponseDTO | null>(null);

  ngOnInit(): void {
    this.loadData();
  }

  protected loadData(): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      types: this.roomTypeService.findAll(),
      rooms: this.roomService.findAll(),
    }).subscribe({
      next: ({ types, rooms }) => {
        this.roomTypes.set(types);
        this.rooms.set(rooms);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('No se pudieron cargar los tipos de habitación y las habitaciones.');
        this.loading.set(false);
      },
    });
  }

  protected goToCreateRoomType(): void {
    this.router.navigate(['/staff-dashboard/room-types/new']);
  }

  protected openCreateRoom(type: RoomTypeResponseDTO): void {
    this.router.navigate(['/staff-dashboard/rooms/new'], {
      queryParams: { roomTypeId: type.id },
      state: { roomType: type },
    });
  }
}