import { Component, DestroyRef, computed, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { EmployeeService } from '../../core/services/employee-service';
import { UserService } from '../../core/services/user-service';
import { EmployeeResponseDTO } from '../../models/employee.model';
import { UserResponseDTO } from '../../models/user.model';

export interface EmployeeRow {
  employee: EmployeeResponseDTO;
  user: UserResponseDTO | null;
  avatarUrl: string | null;
}

@Component({
  imports: [RouterLink],
  selector: 'app-employee-component',
  templateUrl: './employee-component.html',
  styleUrl: './employee-component.css',
})
export class EmployeeComponent {
  private readonly employeeService = inject(EmployeeService);
  private readonly userService = inject(UserService);
  private readonly destroyRef = inject(DestroyRef);

  readonly pageSize = 5;
  readonly loading = signal(false);
  readonly errorMessage = signal<string | null>(null);
  readonly searchTerm = signal('');
  readonly currentPage = signal(1);

  readonly employees = signal<EmployeeResponseDTO[]>([]);
  readonly usersById = signal<Record<number, UserResponseDTO>>({});
  readonly avatarsByUserId = signal<Record<number, string>>({});

  private hasLoadedInitialData = false;

  readonly rows = computed<EmployeeRow[]>(() => {
    const usersMap = this.usersById();
    const avatarsMap = this.avatarsByUserId();

    return this.employees().map((employee) => {
      const userId = employee.userId;
      const user = userId !== null ? usersMap[userId] ?? null : null;
      const avatarUrl = userId !== null ? avatarsMap[userId] ?? null : null;
      return { employee, user, avatarUrl };
    });
  });

  readonly filteredRows = computed<EmployeeRow[]>(() => {
    const query = this.searchTerm().trim().toLowerCase();
    if (!query) {
      return this.rows();
    }

    return this.rows().filter(({ employee, user }) => {
      const dni = user?.dni?.toLowerCase() ?? '';
      const name = user?.name?.toLowerCase() ?? '';
      const surname = user?.surname?.toLowerCase() ?? '';
      const username = (employee.username ?? user?.username ?? '').toLowerCase();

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

  readonly pagedRows = computed<EmployeeRow[]>(() => {
    const page = Math.min(this.currentPage(), this.totalPages());
    const start = (page - 1) * this.pageSize;
    return this.filteredRows().slice(start, start + this.pageSize);
  });

  // Signal para el modal informativo
  readonly conflictModalUser = signal<{ user: UserResponseDTO; employee: EmployeeResponseDTO } | null>(null);

  constructor() {
    effect(() => {
      if (this.hasLoadedInitialData) {
        return;
      }
      this.hasLoadedInitialData = true;
      this.loadEmployeesAndUsers();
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

  reload(): void {
    this.loadEmployeesAndUsers();
  }

  private loadEmployeesAndUsers(): void {
    this.loading.set(true);
    this.errorMessage.set(null);

    forkJoin({
      employees: this.employeeService.findAll(),
      users: this.userService.findAll().pipe(catchError(() => of([] as UserResponseDTO[]))),
    }).subscribe({
      next: ({ employees, users }) => {
        this.employees.set(employees);

        const userMap: Record<number, UserResponseDTO> = {};
        for (const user of users) {
          userMap[user.id] = user;
        }
        this.usersById.set(userMap);

        this.loadAvatars(employees);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('No se pudo cargar la lista de empleados.');
        this.loading.set(false);
      },
    });
  }

  private loadAvatars(employees: EmployeeResponseDTO[]): void {
    this.clearAvatarUrls();

    const userIds = Array.from(
      new Set(
        employees
          .map((e) => e.userId)
          .filter((id): id is number => id !== null && id !== undefined)
      )
    );

    if (userIds.length === 0) {
      return;
    }

    const requests = Object.fromEntries(
      userIds.map((id) => [
        id,
        this.userService.getProfilePicture(id).pipe(catchError(() => of(null))),
      ])
    );

    forkJoin(requests).subscribe((blobsById) => {
      const nextAvatars: Record<number, string> = {};
      for (const id of userIds) {
        const blob = blobsById[id] as Blob | null;
        if (blob && blob.size > 0) {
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