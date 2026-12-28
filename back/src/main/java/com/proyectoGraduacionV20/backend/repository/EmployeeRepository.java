package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.EmployeeEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long>, JpaSpecificationExecutor<EmployeeEntity> {

    // Existentes (conservados)
    Optional<EmployeeEntity> findByUserEntity(UserEntity userEntity);
    Optional<EmployeeEntity> findByUserEntityId(Long userId);
    boolean existsByUserEntity(UserEntity userEntity);
    boolean existsByUserEntityId(Long userId);
    boolean existsByEmployeeNumber(String employeeNumber);

    // Búsquedas útiles para servicios y auditoría (ej. deliveredByUsername / asignaciones)
    Optional<EmployeeEntity> findByEmployeeNumber(String employeeNumber);
    Optional<EmployeeEntity> findByUserEntityUsername(String username);
    boolean existsByUserEntityUsername(String username);

    // Estado activo / inactivo (ajustá el nombre del campo si en EmployeeEntity es active / enabled)
    List<EmployeeEntity> findByActiveTrue();
    Optional<EmployeeEntity> findByIdAndActiveTrue(Long id);
    List<EmployeeEntity> findAllByOrderByEmployeeNumberAsc();
}