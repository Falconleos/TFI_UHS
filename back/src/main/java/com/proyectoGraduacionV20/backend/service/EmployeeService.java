package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.EmployeeCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.EmployeeRolesUpdateDTO;
import com.proyectoGraduacionV20.backend.dto.response.EmployeeResponseDTO;

import java.util.List;

public interface EmployeeService {

    List<EmployeeResponseDTO> findAll();

    EmployeeResponseDTO findById(Long id);

    EmployeeResponseDTO create(EmployeeCreateRequestDTO request);

    EmployeeResponseDTO updateRoles(Long id, EmployeeRolesUpdateDTO request);

    void deactivate(Long id);
}