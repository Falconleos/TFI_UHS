import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../enviroments/enviroments';
import {
  UserCreateRequestDTO,
  UserPasswordChangeRequestDTO,
  UserResponseDTO,
  UserUpdateRequestDTO,
} from '../../models/user.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/users`;

  // Datos del usuario actualmente autenticado
  getMe(): Observable<UserResponseDTO> {
    return this.http.get<UserResponseDTO>(`${this.baseUrl}/me`);
  }

  // Lista completa (para roles con permiso)
  findAll(): Observable<UserResponseDTO[]> {
    return this.http.get<UserResponseDTO[]>(this.baseUrl);
  }

  // Buscar un usuario por id
  findById(id: number): Observable<UserResponseDTO> {
    return this.http.get<UserResponseDTO>(`${this.baseUrl}/${id}`);
  }

  // Registro / creación de usuario
  create(request: UserCreateRequestDTO): Observable<UserResponseDTO> {
    return this.http.post<UserResponseDTO>(this.baseUrl, request);
  }

  // Editar datos del perfil
  updateProfile(id: number, request: UserUpdateRequestDTO): Observable<UserResponseDTO> {
    return this.http.put<UserResponseDTO>(`${this.baseUrl}/${id}`, request);
  }

  // Cambiar contraseña
  changePassword(id: number, request: UserPasswordChangeRequestDTO): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${id}/password`, request);
  }

  // Deshabilitar cuenta (propia o por staff)
  disable(id: number): Observable<void> {
    return this.http.patch<void>(`${this.baseUrl}/${id}/disable`, null);
  }

  // Subir o reemplazar foto de perfil
  uploadProfilePicture(id: number, file: File): Observable<void> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.put<void>(`${this.baseUrl}/${id}/profile-picture`, formData);
  }

  // Descargar foto de perfil como Blob
  getProfilePicture(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/${id}/profile-picture`, {
      responseType: 'blob',
    });
  }
}