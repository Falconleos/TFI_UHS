package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.RoomTypeEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoomTypeRepository extends JpaRepository<RoomTypeEntity, Long>, JpaSpecificationExecutor<RoomTypeEntity> {

    // Unicidad y detección de duplicados (activos o inactivos)
    Optional<RoomTypeEntity> findByName(String name);

    Optional<RoomTypeEntity> findByNameIgnoreCase(String name);

    Optional<RoomTypeEntity> findByNameIgnoreCaseAndActiveFalse(String name);

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    // Listados por estado de borrado lógico
    List<RoomTypeEntity> findByActiveTrueOrderByNameAsc();

    List<RoomTypeEntity> findByActiveFalseOrderByNameAsc();

    Optional<RoomTypeEntity> findByIdAndActiveTrue(Long id);

    // Candidatos de reemplazo para transferencia al desactivar un tipo (misma pax, otro tipo, activo)
    List<RoomTypeEntity> findByActiveTrueAndCapacityAndIdNot(Integer capacity, Long excludedId);

    List<RoomTypeEntity> findByActiveTrueAndCapacityGreaterThanEqual(Integer minCapacity);

    // Lock pesimista para baja/transferencia transaccional
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT rt FROM RoomTypeEntity rt WHERE rt.id = :id")
    Optional<RoomTypeEntity> findByIdForUpdate(@Param("id") Long id);
}