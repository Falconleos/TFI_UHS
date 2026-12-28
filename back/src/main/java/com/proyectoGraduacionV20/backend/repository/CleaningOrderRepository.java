package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.CleaningOrderStatus;
import com.proyectoGraduacionV20.backend.model.CleaningOrderEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CleaningOrderRepository extends JpaRepository<CleaningOrderEntity, Long>, JpaSpecificationExecutor<CleaningOrderEntity> {

    // Consulta base con borrado lógico
    Optional<CleaningOrderEntity> findByIdAndActiveTrue(Long id);

    List<CleaningOrderEntity> findByActiveTrueOrderByScheduledDateAscCreatedAtAsc();

    // Colas por estado y cierre
    List<CleaningOrderEntity> findByActiveTrueAndStatusOrderByScheduledDateAsc(CleaningOrderStatus status);

    List<CleaningOrderEntity> findByActiveTrueAndStatusInOrderByScheduledDateAsc(Collection<CleaningOrderStatus> statuses);

    List<CleaningOrderEntity> findByActiveTrueAndCompletedFalseOrderByScheduledDateAsc();

    List<CleaningOrderEntity> findByActiveTrueAndRequiresMaintenanceTrueAndCompletedTrueOrderByCompletedAtDesc();

    // Filtros por habitación (evitar duplicar órdenes abiertas o revisar historial)
    List<CleaningOrderEntity> findByRoomIdAndActiveTrueOrderByScheduledDateDesc(Long roomId);

    boolean existsByRoomIdAndActiveTrueAndStatusIn(Long roomId, Collection<CleaningOrderStatus> statuses);

    Optional<CleaningOrderEntity> findFirstByRoomIdAndActiveTrueAndStatusInOrderByScheduledDateAsc(
            Long roomId,
            Collection<CleaningOrderStatus> statuses
    );

    // Programación diaria / rango de fechas
    List<CleaningOrderEntity> findByActiveTrueAndScheduledDateBetweenOrderByScheduledDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    // Asignación y auditoría por usuario
    List<CleaningOrderEntity> findByAssignedCleanerIdAndActiveTrueAndStatusInOrderByScheduledDateAsc(
            Long cleanerId,
            Collection<CleaningOrderStatus> statuses
    );

    List<CleaningOrderEntity> findByCreatedByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);

    // Lock pesimista para iniciar, completar o cancelar en concurrencia
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM CleaningOrderEntity c WHERE c.id = :id")
    Optional<CleaningOrderEntity> findByIdForUpdate(@Param("id") Long id);
}