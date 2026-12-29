import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../enviroments/enviroments';
import {
  RoomCreateRequestDTO,
  RoomResponseDTO,
  RoomUpdateRequestDTO,
} from '../../models/room.model';

@Injectable({
  providedIn: 'root',
})
export class RoomService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/rooms`;

  findAll(): Observable<RoomResponseDTO[]> {
    return this.http.get<RoomResponseDTO[]>(this.baseUrl);
  }

  findById(id: number): Observable<RoomResponseDTO> {
    return this.http.get<RoomResponseDTO>(`${this.baseUrl}/${id}`);
  }

  create(payload: RoomCreateRequestDTO): Observable<RoomResponseDTO> {
    return this.http.post<RoomResponseDTO>(this.baseUrl, payload);
  }

  update(id: number, payload: RoomUpdateRequestDTO): Observable<RoomResponseDTO> {
    return this.http.put<RoomResponseDTO>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}