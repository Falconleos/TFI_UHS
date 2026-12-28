package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.RoomAttentionStatus;
import com.proyectoGraduacionV20.backend.model.RoomAttentionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoomAttentionRepository extends JpaRepository<RoomAttentionEntity, Long>, JpaSpecificationExecutor<RoomAttentionEntity> {

    // Listados por reserva y estado
    List<RoomAttentionEntity> findByBookingIdOrderByCreatedAtDesc(Long bookingId);

    List<RoomAttentionEntity> findByBookingIdAndStatusOrderByCreatedAtDesc(Long bookingId, RoomAttentionStatus status);

    List<RoomAttentionEntity> findByBookingIdAndStatusInOrderByCreatedAtDesc(
            Long bookingId,
            Collection<RoomAttentionStatus> statuses
    );

    // Colas operativas (cocina / recepción / room service)
    List<RoomAttentionEntity> findByStatusOrderByCreatedAtAsc(RoomAttentionStatus status);

    List<RoomAttentionEntity> findByStatusInOrderByCreatedAtAsc(Collection<RoomAttentionStatus> statuses);

    // Trazabilidad por ítem y por operador
    List<RoomAttentionEntity> findByItemIdOrderByCreatedAtDesc(Long itemId);

    List<RoomAttentionEntity> findByRequestedByUsernameOrderByCreatedAtDesc(String requestedByUsername);

    List<RoomAttentionEntity> findByDeliveredByUsernameOrderByDeliveredAtDesc(String deliveredByUsername);

    // Agregación de consumos snapshot para recalcular servicesTotal en la cuenta
    @Query("""
            SELECT COALESCE(SUM(ra.totalSnapshot), 0)
            FROM RoomAttentionEntity ra
            WHERE ra.booking.id = :bookingId
              AND ra.status IN :billableStatuses
            """)
    BigDecimal sumTotalSnapshotByBookingIdAndStatusIn(
            @Param("bookingId") Long bookingId,
            @Param("billableStatuses") Collection<RoomAttentionStatus> billableStatuses
    );

    // Lock pesimista para transiciones de estado, descuento/reintegro de stock y sincronización de snapshot
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ra FROM RoomAttentionEntity ra WHERE ra.id = :id")
    Optional<RoomAttentionEntity> findByIdForUpdate(@Param("id") Long id);
}