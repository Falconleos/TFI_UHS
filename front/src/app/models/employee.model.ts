import { Role } from './role.model';
import { Shift } from './shift.model';

export interface EmployeeCreateRequestDTO {
  userId: number;
  emergencyPhoneNumber?: string | null;
  employeeNumber?: string | null;
  hireDate: string; // ISO LocalDate: 'YYYY-MM-DD'
  shift: Shift;
  salary: number;
  roles: Role[];
}

export interface EmployeeRolesUpdateDTO {
  roles: Role[];
}

export interface EmployeeResponseDTO {
  id: number;
  userId: number | null;
  username: string | null;
  emergencyPhoneNumber: string | null;
  employeeNumber: string | null;
  hireDate: string; // ISO LocalDate: 'YYYY-MM-DD'
  shift: Shift;
  salary: number;
  active: boolean;
  roles: Role[];
}