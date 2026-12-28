import { Role } from './role.model';

export interface LoginRequest {
  username: string;
  password: string;
}

export interface TokenResponse {
  message?: string;
}

export interface AuthUserResponse {
  id: number;
  username: string;
  name: string;
  surname: string;
  email: string;
  roles: (Role | string)[];
}