package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.Role;
import com.proyectoGraduacionV20.backend.model.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByRole(Role role);
}