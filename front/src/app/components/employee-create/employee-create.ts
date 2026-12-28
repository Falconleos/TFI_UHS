import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { EmployeeService } from '../../core/services/employee-service';
import { UserService } from '../../core/services/user-service';
import { EmployeeResponseDTO } from '../../models/employee.model';
import { ErrorResponseDTO } from '../../models/error.model';
import { Role, RoleEnum } from '../../models/role.model';
import { Shift, ShiftEnum } from '../../models/shift.model';
import { UserResponseDTO } from '../../models/user.model';

interface RoleOption {
  value: Exclude<Role, 'GUEST'>;
  label: string;
  description: string;
}

interface ShiftOption {
  value: Shift;
  label: string;
}

export interface EmployeeConflictModalState {
  user: UserResponseDTO;
  employee: EmployeeResponseDTO;
}

@Component({
  imports: [ReactiveFormsModule, RouterLink],
  selector: 'app-employee-create',
  styleUrl: './employee-create.css',
  templateUrl: './employee-create.html',
})
export class EmployeeCreate implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly userService = inject(UserService);
  private readonly employeeService = inject(EmployeeService);

  readonly roleOptions: readonly RoleOption[] = [
    { value: RoleEnum.ADMIN, label: 'Administrador', description: 'Gestión integral y configuración' },
    { value: RoleEnum.RECEPCIONIST, label: 'Recepción', description: 'Check-in, check-out y reservas' },
    { value: RoleEnum.HOUSE_KEEPING, label: 'Limpieza', description: 'Mantenimiento de habitaciones' },
    { value: RoleEnum.MAINTENANCE, label: 'Mantenimiento', description: 'Reparaciones e infraestructura' },
    { value: RoleEnum.RELIEF_STAFF, label: 'Refuerzo', description: 'Cobertura operativa temporal' },
  ];

  readonly shiftOptions: readonly ShiftOption[] = [
    { value: ShiftEnum.MORNING, label: 'Mañana' },
    { value: ShiftEnum.AFTERNOON, label: 'Tarde' },
    { value: ShiftEnum.NIGHT, label: 'Noche' },
    { value: ShiftEnum.ROTATIVE, label: 'Rotativo' },
  ];

  private readonly _users = signal<UserResponseDTO[]>([]);
  private readonly _employees = signal<EmployeeResponseDTO[]>([]);
  private readonly _selectedRoles = signal<Exclude<Role, 'GUEST'>[]>([]);

  readonly loadingCatalog = signal<boolean>(true);
  readonly submitting = signal<boolean>(false);
  readonly searchTerm = signal<string>('');
  readonly errorMessage = signal<string | null>(null);
  readonly successMessage = signal<string | null>(null);
  readonly conflictModalUser = signal<EmployeeConflictModalState | null>(null);

  readonly form = this.fb.nonNullable.group({
    userId: this.fb.control<number | null>(null, { validators: [Validators.required] }),
    employeeNumber: this.fb.nonNullable.control<string>(''),
    emergencyPhoneNumber: this.fb.nonNullable.control<string>(''),
    hireDate: this.fb.nonNullable.control<string>(this.todayIsoDate(), {
      validators: [Validators.required],
    }),
    shift: this.fb.nonNullable.control<Shift>(ShiftEnum.MORNING, {
      validators: [Validators.required],
    }),
    salary: this.fb.control<number | null>(null, {
      validators: [Validators.required, Validators.min(0.01)],
    }),
  });

  readonly usersWithEmployeeIds = computed(() => {
    const ids = new Set<number>();
    for (const emp of this._employees()) {
      if (emp.userId !== null) {
        ids.add(emp.userId);
      }
    }
    return ids;
  });

  readonly guestUsers = computed(() => {
    const term = this.searchTerm().trim().toLowerCase();
    return this._users()
      .filter((u) => u.roles.includes(RoleEnum.GUEST))
      .filter((u) => {
        if (!term) return true;
        return (
          u.username.toLowerCase().includes(term) ||
          u.name.toLowerCase().includes(term) ||
          u.surname.toLowerCase().includes(term) ||
          u.dni.toLowerCase().includes(term) ||
          u.email.toLowerCase().includes(term)
        );
      });
  });

  readonly selectedUser = computed(() => {
    const id = this.form.controls.userId.value;
    if (id === null) return null;
    return this._users().find((u) => u.id === id) ?? null;
  });

  readonly selectedRoles = this._selectedRoles.asReadonly();

  readonly availableRolesToAdd = computed(() => {
    const current = new Set(this._selectedRoles());
    return this.roleOptions.filter((opt) => !current.has(opt.value));
  });

  ngOnInit(): void {
    this.loadCatalog();
  }

  loadCatalog(): void {
    this.loadingCatalog.set(true);
    this.errorMessage.set(null);

    forkJoin({
      users: this.userService.findAll(),
      employees: this.employeeService.findAll(),
    }).subscribe({
      next: ({ users, employees }) => {
        this._users.set(users);
        this._employees.set(employees);
        this.loadingCatalog.set(false);
      },
      error: (err: unknown) => {
        this.loadingCatalog.set(false);
        this.errorMessage.set(this.mapHttpError(err, 'No se pudo cargar la lista de usuarios GUEST.'));
      },
    });
  }

  onSearchChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.searchTerm.set(input.value);
  }

  selectUser(user: UserResponseDTO): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);

    const existingEmployee = this._employees().find((emp) => emp.userId === user.id);
    if (existingEmployee) {
      this.conflictModalUser.set({ user, employee: existingEmployee });
      return;
    }

    this.form.controls.userId.setValue(user.id);
    this.form.controls.userId.markAsTouched();
  }

  closeConflictModal(): void {
    this.conflictModalUser.set(null);
  }

  isUserAlreadyEmployee(userId: number): boolean {
    return this.usersWithEmployeeIds().has(userId);
  }

  addRole(role: Exclude<Role, 'GUEST'>): void {
    if (this._selectedRoles().includes(role)) return;
    this._selectedRoles.update((prev) => [...prev, role]);
    this.errorMessage.set(null);
  }

  removeRole(role: Exclude<Role, 'GUEST'>): void {
    this._selectedRoles.update((prev) => prev.filter((r) => r !== role));
  }

  onRoleSelectChange(event: Event): void {
    const select = event.target as HTMLSelectElement;
    const value = select.value as Exclude<Role, 'GUEST'> | '';
    if (!value) return;
    this.addRole(value);
    select.value = '';
  }

  getRoleLabel(role: Exclude<Role, 'GUEST'>): string {
    return this.roleOptions.find((r) => r.value === role)?.label ?? role;
  }

  submit(): void {
    this.errorMessage.set(null);
    this.successMessage.set(null);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.errorMessage.set('Completá todos los campos obligatorios antes de guardar.');
      return;
    }

    const roles = Array.from(new Set(this._selectedRoles()));
    if (roles.length === 0) {
      this.errorMessage.set('Seleccioná al menos un rol operativo (distinto de GUEST).');
      return;
    }

    const raw = this.form.getRawValue();
    if (raw.userId === null || raw.salary === null) return;

    if (this.isUserAlreadyEmployee(raw.userId)) {
      const user = this._users().find((u) => u.id === raw.userId);
      const employee = this._employees().find((e) => e.userId === raw.userId);
      if (user && employee) {
        this.conflictModalUser.set({ user, employee });
      }
      return;
    }

    this.submitting.set(true);

    this.employeeService
      .create({
        userId: raw.userId,
        employeeNumber: raw.employeeNumber.trim() || null,
        emergencyPhoneNumber: raw.emergencyPhoneNumber.trim() || null,
        hireDate: raw.hireDate,
        shift: raw.shift,
        salary: raw.salary,
        roles,
      })
      .subscribe({
        next: (created) => {
          this.submitting.set(false);
          this._employees.update((prev) => [...prev, created]);
          this._selectedRoles.set([]);
          this.form.reset({
            userId: null,
            employeeNumber: '',
            emergencyPhoneNumber: '',
            hireDate: this.todayIsoDate(),
            shift: ShiftEnum.MORNING,
            salary: null,
          });
          void this.router.navigate(['/staff-dashboard/employees'], {
            state: {
              createdEmployeeMessage: `Empleado #${created.id} creado correctamente para ${created.username ?? 'el usuario'}.`,
            },
          });
        },
        error: (err: unknown) => {
          this.submitting.set(false);
          this.errorMessage.set(
            this.mapHttpError(err, 'No se pudo crear el empleado. Verificá los datos e intentá nuevamente.')
          );
        },
      });
  }

  private mapHttpError(err: unknown, fallback: string): string {
    if (!(err instanceof HttpErrorResponse)) return fallback;

    const errorBody = err.error as Partial<ErrorResponseDTO> | string | null;
    const backendMessage =
      typeof errorBody === 'string'
        ? errorBody
        : errorBody?.message ?? '';

    const normalized = backendMessage.toLowerCase();

    if (
      normalized.includes('already') ||
      normalized.includes('ya tiene') ||
      normalized.includes('asociado') ||
      normalized.includes('exists') ||
      err.status === 409
    ) {
      return 'El usuario seleccionado ya tiene un empleado asociado.';
    }

    if (
      normalized.includes('disabled') ||
      normalized.includes('desactivad') ||
      normalized.includes('inactive') ||
      normalized.includes('enabled')
    ) {
      return 'El usuario seleccionado está desactivado y no puede asignarse como empleado.';
    }

    return backendMessage.trim() || fallback;
  }

  private todayIsoDate(): string {
    return new Date().toISOString().slice(0, 10);
  }
}