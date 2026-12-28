package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.ItemEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<ItemEntity, Long>, JpaSpecificationExecutor<ItemEntity> {

    // Unicidad y detección de duplicados (activos o inactivos)
    Optional<ItemEntity> findByDescriptionIgnoreCase(String description);

    Optional<ItemEntity> findByDescriptionIgnoreCaseAndActiveFalse(String description);

    boolean existsByDescriptionIgnoreCase(String description);

    boolean existsByDescriptionIgnoreCaseAndIdNot(String description, Long id);

    // Listados por borrado lógico y tipo (producto físico vs. servicio)
    List<ItemEntity> findByActiveTrueOrderByDescriptionAsc();

    List<ItemEntity> findByActiveFalseOrderByDescriptionAsc();

    List<ItemEntity> findByActiveTrueAndIsServiceFalseOrderByDescriptionAsc();

    List<ItemEntity> findByActiveTrueAndIsServiceTrueOrderByDescriptionAsc();

    Optional<ItemEntity> findByIdAndActiveTrue(Long id);

    // Alertas de stock para productos físicos activos
    List<ItemEntity> findByActiveTrueAndIsServiceFalseAndQuantityLessThanEqual(Integer threshold);

    List<ItemEntity> findByActiveTrueAndIsServiceFalseAndQuantityGreaterThan(Integer minStock);

    // Lock pesimista para descuento / reintegro concurrente de stock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM ItemEntity i WHERE i.id = :id")
    Optional<ItemEntity> findByIdForUpdate(@Param("id") Long id);
}