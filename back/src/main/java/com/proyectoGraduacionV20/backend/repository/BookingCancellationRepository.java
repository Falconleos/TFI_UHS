package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.BookingCancellationEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingCancellationRepository extends JpaRepository<BookingCancellationEntity, Long>, JpaSpecificationExecutor<BookingCancellationEntity> {

    // Relación 1 a 1 con reserva
    Optional<BookingCancellationEntity> findByBookingId(Long bookingId);

    boolean existsByBookingId(Long bookingId);

    // Auditoría por usuario ejecutor (puede ser null en procesos automáticos)
    List<BookingCancellationEntity> findByUserEntityIdOrderByCancellationDateDesc(Long userId);

    List<BookingCancellationEntity> findByUserEntityIsNullOrderByCancellationDateDesc();

    // Filtros por nota de crédito y ventana temporal
    List<BookingCancellationEntity> findByCreditNoteGeneratedTrueOrderByCancellationDateDesc();

    List<BookingCancellationEntity> findByCancellationDateBetweenOrderByCancellationDateDesc(
            LocalDateTime from,
            LocalDateTime to
    );

    // Lock pesimista para sincronizar nota de crédito y snapshot en orquestación
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bc FROM BookingCancellationEntity bc WHERE bc.id = :id")
    Optional<BookingCancellationEntity> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bc FROM BookingCancellationEntity bc WHERE bc.booking.id = :bookingId")
    Optional<BookingCancellationEntity> findByBookingIdForUpdate(@Param("bookingId") Long bookingId);
}