package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.MaintenanceOrderStatus;
import com.proyectoGraduacionV20.backend.enums.MaintenancePriority;
import com.proyectoGraduacionV20.backend.model.MaintenanceOrderEntity;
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

public interface MaintenanceOrderRepository extends JpaRepository<MaintenanceOrderEntity, Long>, JpaSpecificationExecutor<MaintenanceOrderEntity> {

    // Consulta base con borrado lógico
    Optional<MaintenanceOrderEntity> findByIdAndActiveTrue(Long id);

    List<MaintenanceOrderEntity> findByActiveTrueOrderByScheduledDateAscPriorityDesc();

    // Colas por estado y prioridad
    List<MaintenanceOrderEntity> findByActiveTrueAndStatusOrderByScheduledDateAsc(MaintenanceOrderStatus status);

    List<MaintenanceOrderEntity> findByActiveTrueAndStatusInOrderByScheduledDateAsc(Collection<MaintenanceOrderStatus> statuses);

    List<MaintenanceOrderEntity> findByActiveTrueAndPriorityAndStatusInOrderByScheduledDateAsc(
            MaintenancePriority priority,
            Collection<MaintenanceOrderStatus> statuses
    );

    List<MaintenanceOrderEntity> findByActiveTrueAndResolvedFalseOrderByScheduledDateAsc();

    // Filtros por habitación (evitar duplicar órdenes abiertas o bloquear baja/rehabilitación)
    List<MaintenanceOrderEntity> findByRoomIdAndActiveTrueOrderByScheduledDateDesc(Long roomId);

    boolean existsByRoomIdAndActiveTrueAndStatusIn(Long roomId, Collection<MaintenanceOrderStatus> statuses);

    Optional<MaintenanceOrderEntity> findFirstByRoomIdAndActiveTrueAndStatusInOrderByScheduledDateAsc(
            Long roomId,
            Collection<MaintenanceOrderStatus> statuses
    );

    // Programación diaria / ventana de fechas
    List<MaintenanceOrderEntity> findByActiveTrueAndScheduledDateBetweenOrderByScheduledDateAsc(
            LocalDate startDate,
            LocalDate endDate
    );

    // Trazabilidad desde limpieza y auditoría de usuarios
    Optional<MaintenanceOrderEntity> findByOriginCleaningOrderIdAndActiveTrue(Long cleaningOrderId);

    boolean existsByOriginCleaningOrderIdAndActiveTrue(Long cleaningOrderId);

    List<MaintenanceOrderEntity> findByAssignedTechnicianIdAndActiveTrueAndStatusInOrderByScheduledDateAsc(
            Long technicianId,
            Collection<MaintenanceOrderStatus> statuses
    );

    List<MaintenanceOrderEntity> findByCreatedByUserIdAndActiveTrueOrderByCreatedAtDesc(Long userId);

    // Lock pesimista para transiciones de estado concurrentes
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m FROM MaintenanceOrderEntity m WHERE m.id = :id")
    Optional<MaintenanceOrderEntity> findByIdForUpdate(@Param("id") Long id);
}