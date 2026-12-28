package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long>, JpaSpecificationExecutor<UserEntity> {

    Optional<UserEntity> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByDni(String dni);
    boolean existsByPhoneNumber(String phoneNumber);

    Optional<UserEntity> findByEmail(String email);
    Optional<UserEntity> findByUsernameIgnoreCaseOrEmailIgnoreCase(String username, String email);
    Optional<UserEntity> findByUsernameAndEnabledTrue(String username);

    List<UserEntity> findByEnabledTrue();

    @Query("SELECT e.userEntity FROM EmployeeEntity e WHERE e.userEntity IS NOT NULL")
    List<UserEntity> findUsersLinkedToEmployee();

    @Query("SELECT e.userEntity FROM EmployeeEntity e WHERE e.userEntity IS NOT NULL AND e.userEntity.enabled = true")
    List<UserEntity> findActiveStaffUsers();

    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM EmployeeEntity e WHERE e.userEntity.id = :userId")
    boolean existsEmployeeByUserId(@Param("userId") Long userId);
}