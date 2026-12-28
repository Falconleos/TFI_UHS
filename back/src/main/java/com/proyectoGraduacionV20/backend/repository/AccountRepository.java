package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.AccountState;
import com.proyectoGraduacionV20.backend.model.AccountEntity;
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

public interface AccountRepository extends JpaRepository<AccountEntity, Long>, JpaSpecificationExecutor<AccountEntity> {

    // Relación 1 a 1 con reserva
    Optional<AccountEntity> findByBookingEntityId(Long bookingId);

    boolean existsByBookingEntityId(Long bookingId);

    Optional<AccountEntity> findByBookingEntityQrBooking(String qrBooking);

    // Filtros por estado y condición de pago
    List<AccountEntity> findByStateOrderByCreatedAtDesc(AccountState state);

    List<AccountEntity> findByStateInOrderByUpdatedAtDesc(Collection<AccountState> states);

    List<AccountEntity> findByIsPaidFalseAndStateOrderByCreatedAtAsc(AccountState state);

    List<AccountEntity> findByRemainingAmountGreaterThan(BigDecimal amount);

    // Cuentas vinculadas a un huésped o promoción aplicada
    List<AccountEntity> findByBookingEntityUserEntityIdOrderByCreatedAtDesc(Long userId);

    List<AccountEntity> findByAppliedPlanId(Long planId);

    boolean existsByAppliedPlanId(Long planId);

    // Carga detallada para recálculo o cierre (evita N+1 en reserva y nota de crédito)
    @Query("""
            SELECT a FROM AccountEntity a
            JOIN FETCH a.bookingEntity b
            LEFT JOIN FETCH b.userEntity
            LEFT JOIN FETCH a.creditNote
            WHERE a.id = :id
            """)
    Optional<AccountEntity> findDetailedById(@Param("id") Long id);

    // Lock pesimista para recálculo, reapertura en CHECKED_IN, pagos o emisión de nota de crédito
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.id = :id")
    Optional<AccountEntity> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM AccountEntity a WHERE a.bookingEntity.id = :bookingId")
    Optional<AccountEntity> findByBookingEntityIdForUpdate(@Param("bookingId") Long bookingId);
}