package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.BookingState;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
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

public interface BookingRepository extends JpaRepository<BookingEntity, Long>, JpaSpecificationExecutor<BookingEntity> {

    // Trazabilidad, QR y validación de unicidad
    Optional<BookingEntity> findByQrBooking(String qrBooking);

    boolean existsByQrBooking(String qrBooking);

    Optional<BookingEntity> findByIdAndActiveTrue(Long id);

    // Listados por huésped y por operador
    List<BookingEntity> findByUserEntityIdAndActiveTrueOrderByCheckInDesc(Long userId);

    List<BookingEntity> findByUserBookingEntityIdOrderByCreatedAtDesc(Long userBookingId);

    List<BookingEntity> findByUserEntityIsNullAndActiveTrueAndStateInOrderByCheckInAsc(Collection<BookingState> states);

    // Consultas por habitación y estado
    List<BookingEntity> findByRoomEntityIdAndActiveTrueOrderByCheckInDesc(Long roomId);

    List<BookingEntity> findByRoomEntityIdAndActiveTrueAndStateIn(Long roomId, Collection<BookingState> states);

    boolean existsByRoomEntityIdAndActiveTrueAndStateIn(Long roomId, Collection<BookingState> states);

    // Reservas activas/pendientes que bloquean o exigen transferencia al dar de baja un tipo de habitación
    @Query("""
            SELECT b FROM BookingEntity b
            JOIN FETCH b.roomEntity r
            JOIN FETCH r.type t
            WHERE b.active = true
              AND t.id = :roomTypeId
              AND b.state IN :blockingStates
            ORDER BY b.checkIn ASC
            """)
    List<BookingEntity> findBlockingBookingsByRoomTypeId(
            @Param("roomTypeId") Long roomTypeId,
            @Param("blockingStates") Collection<BookingState> blockingStates
    );

    // Solapamiento de fechas en una habitación (para alta, edición o transferencia)
    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM BookingEntity b
            WHERE b.active = true
              AND b.roomEntity.id = :roomId
              AND b.state IN :blockingStates
              AND b.checkIn < :checkOut
              AND b.checkOut > :checkIn
            """)
    boolean existsOverlappingBooking(
            @Param("roomId") Long roomId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("blockingStates") Collection<BookingState> blockingStates
    );

    // Igual que el anterior, excluyendo la propia reserva al reprogramar o transferir
    @Query("""
            SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END
            FROM BookingEntity b
            WHERE b.active = true
              AND b.roomEntity.id = :roomId
              AND b.id <> :excludedBookingId
              AND b.state IN :blockingStates
              AND b.checkIn < :checkOut
              AND b.checkOut > :checkIn
            """)
    boolean existsOverlappingBookingExcludingId(
            @Param("roomId") Long roomId,
            @Param("excludedBookingId") Long excludedBookingId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("blockingStates") Collection<BookingState> blockingStates
    );

    // Lock pesimista para check-in, transferencia o cancelación concurrente
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BookingEntity b WHERE b.id = :id")
    Optional<BookingEntity> findByIdForUpdate(@Param("id") Long id);
}