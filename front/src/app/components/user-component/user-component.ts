import { Component, DestroyRef, computed, effect, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { UserService } from '../../core/services/user-service';
import { UserResponseDTO } from '../../models/user.model';

export interface UserRow {
  user: UserResponseDTO;
  avatarUrl: string | null;
}

interface UserNavigationState {
  createdUserId?: number;
}

@Component({
  selector: 'app-user-component',
  imports: [RouterLink],
  templateUrl: './user-component.html',
  styleUrl: './user-component.css',
})
export class UserComponent {
  private readonly userService = inject(UserService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly pageSize = 5;
  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly searchTerm = signal('');
  readonly currentPage = signal(1);

  readonly users = signal<UserResponseDTO[]>([]);
  readonly avatarsByUserId = signal<Record<number, string>>({});

  private hasLoadedInitialData = false;
  private readonly pendingCreatedUserId = this.consumeCreatedUserIdFromState();

  readonly guestOnlyRows = computed<UserRow[]>(() => {
    const avatarsMap = this.avatarsByUserId();

    return this.users()
      .filter((user) => this.isGuestOnly(user))
      .map((user) => ({
        user,
        avatarUrl: avatarsMap[user.id] ?? null,
      }));
  });

  readonly filteredRows = computed<UserRow[]>(() => {
    const query = this.searchTerm().trim().toLowerCase();
    if (!query) {
      return this.guestOnlyRows();
    }

    return this.guestOnlyRows().filter(({ user }) => {
      const dni = user.dni?.toLowerCase() ?? '';
      const name = user.name?.toLowerCase() ?? '';
      const surname = user.surname?.toLowerCase() ?? '';
      const username = user.username?.toLowerCase() ?? '';

      return (
        dni.includes(query) ||
        name.includes(query) ||
        surname.includes(query) ||
        username.includes(query)
      );
    });
  });

  readonly totalPages = computed(() => {
    const total = this.filteredRows().length;
    return total === 0 ? 1 : Math.ceil(total / this.pageSize);
  });

  readonly pageNumbers = computed(() =>
    Array.from({ length: this.totalPages() }, (_, index) => index + 1)
  );

  readonly pagedRows = computed<UserRow[]>(() => {
    const page = Math.min(this.currentPage(), this.totalPages());
    const start = (page - 1) * this.pageSize;
    return this.filteredRows().slice(start, start + this.pageSize);
  });

  constructor() {
    effect(() => {
      if (this.hasLoadedInitialData) {
        return;
      }
      this.hasLoadedInitialData = true;
      this.loadUsers();
    });

    this.destroyRef.onDestroy(() => {
      this.clearAvatarUrls();
    });
  }

  onSearchChange(value: string): void {
    this.searchTerm.set(value);
    this.currentPage.set(1);
  }

  goToPage(page: number): void {
    if (page < 1 || page > this.totalPages()) {
      return;
    }
    this.currentPage.set(page);
  }

  private consumeCreatedUserIdFromState(): number | null {
    const navigationState = (this.router.getCurrentNavigation()?.extras.state ??
      history.state) as UserNavigationState | undefined;

    const createdUserId = navigationState?.createdUserId;
    if (typeof createdUserId !== 'number') {
      return null;
    }

    if (history.state && 'createdUserId' in history.state) {
      const cleanedState = { ...(history.state as Record<string, unknown>) };
      delete cleanedState['createdUserId'];
      history.replaceState(cleanedState, '');
    }

    return createdUserId;
  }

  private applyCreatedUserPage(users: UserResponseDTO[]): void {
    if (this.pendingCreatedUserId === null) {
      return;
    }

    const guestRows = users.filter((user) => this.isGuestOnly(user));
    const totalPages = guestRows.length === 0 ? 1 : Math.ceil(guestRows.length / this.pageSize);
    const createdIndex = guestRows.findIndex((user) => user.id === this.pendingCreatedUserId);

    if (createdIndex >= 0) {
      this.currentPage.set(Math.floor(createdIndex / this.pageSize) + 1);
      return;
    }

    this.currentPage.set(totalPages);
  }

  private isGuestOnly(user: UserResponseDTO): boolean {
    const roles = user.roles ?? [];
    return roles.length === 1 && roles[0] === 'GUEST';
  }

  private loadUsers(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    this.userService.findAll().subscribe({
      next: (users) => {
        this.users.set(users);
        this.applyCreatedUserPage(users);
        this.loadAvatars(users);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('No se pudo cargar la lista de usuarios.');
        this.loading.set(false);
      },
    });
  }

  private loadAvatars(users: UserResponseDTO[]): void {
    this.clearAvatarUrls();

    const guestIds = Array.from(
      new Set(
        users
          .filter((user) => this.isGuestOnly(user))
          .map((user) => user.id)
      )
    );

    if (guestIds.length === 0) {
      this.avatarsByUserId.set({});
      return;
    }

    const requests = Object.fromEntries(
      guestIds.map((id) => [
        id,
        this.userService.getProfilePicture(id).pipe(catchError(() => of(null))),
      ])
    );

    forkJoin(requests).subscribe((blobsById) => {
      const nextAvatars: Record<number, string> = {};
      for (const id of guestIds) {
        const blob = blobsById[id] as Blob | null;
        if (blob && blob.size > 0 && (!blob.type || blob.type.startsWith('image/'))) {
          nextAvatars[id] = URL.createObjectURL(blob);
        }
      }
      this.avatarsByUserId.set(nextAvatars);
    });
  }

  private clearAvatarUrls(): void {
    const current = this.avatarsByUserId();
    for (const url of Object.values(current)) {
      URL.revokeObjectURL(url);
    }
    this.avatarsByUserId.set({});
  }
}