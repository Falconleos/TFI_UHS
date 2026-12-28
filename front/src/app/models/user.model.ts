import { Role } from './role.model';

export interface UserCreateRequestDTO {
  username: string;
  password: string;
  name: string;
  surname: string;
  dni: string;
  gender?: string | null;
  email: string;
  phoneNumber?: string | null;
  address?: string | null;
  birthDay: string; // ISO LocalDate: 'YYYY-MM-DD'
}

export interface UserUpdateRequestDTO {
  name: string;
  surname: string;
  gender?: string | null;
  email: string;
  phoneNumber?: string | null;
  address?: string | null;
  birthDay: string; // ISO LocalDate: 'YYYY-MM-DD'
}

export interface UserPasswordChangeRequestDTO {
  currentPassword: string;
  newPassword: string;
}

export interface UserResponseDTO {
  id: number;
  username: string;
  name: string;
  surname: string;
  dni: string;
  gender: string | null;
  email: string;
  phoneNumber: string | null;
  address: string | null;
  birthDay: string; // ISO LocalDate: 'YYYY-MM-DD'
  createAt: string; // ISO LocalDate: 'YYYY-MM-DD'
  enabled: boolean;
  roles: Role[];
}