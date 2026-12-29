import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { RoomTypeRequestDTO, RoomTypeResponseDTO } from '../../models/room.type.model';
import { environment } from '../../enviroments/enviroments';

@Injectable({
  providedIn: 'root',
})
export class RoomTypeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/room-types`;

  findAll(): Observable<RoomTypeResponseDTO[]> {
    return this.http.get<RoomTypeResponseDTO[]>(this.baseUrl);
  }

  findById(id: number): Observable<RoomTypeResponseDTO> {
    return this.http.get<RoomTypeResponseDTO>(`${this.baseUrl}/${id}`);
  }

  create(payload: RoomTypeRequestDTO): Observable<RoomTypeResponseDTO> {
    return this.http.post<RoomTypeResponseDTO>(this.baseUrl, payload);
  }

  update(id: number, payload: RoomTypeRequestDTO): Observable<RoomTypeResponseDTO> {
    return this.http.put<RoomTypeResponseDTO>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}