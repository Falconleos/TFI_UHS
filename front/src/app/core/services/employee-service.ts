import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../enviroments/enviroments';
import {
  EmployeeCreateRequestDTO,
  EmployeeResponseDTO,
  EmployeeRolesUpdateDTO,
} from '../../models/employee.model';

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/api/employees`;

  // Lista completa de empleados
  findAll(): Observable<EmployeeResponseDTO[]> {
    return this.http.get<EmployeeResponseDTO[]>(this.baseUrl);
  }

  // Buscar un empleado por id
  findById(id: number): Observable<EmployeeResponseDTO> {
    return this.http.get<EmployeeResponseDTO>(`${this.baseUrl}/${id}`);
  }

  // Crear empleado
  create(request: EmployeeCreateRequestDTO): Observable<EmployeeResponseDTO> {
    return this.http.post<EmployeeResponseDTO>(this.baseUrl, request);
  }

  // Actualizar roles del empleado
  updateRoles(id: number, request: EmployeeRolesUpdateDTO): Observable<EmployeeResponseDTO> {
    return this.http.patch<EmployeeResponseDTO>(`${this.baseUrl}/${id}/roles`, request);
  }

  // Desactivar empleado
  deactivate(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}