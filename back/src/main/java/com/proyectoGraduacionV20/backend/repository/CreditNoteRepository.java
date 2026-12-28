package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.CreditNoteEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface CreditNoteRepository extends JpaRepository<CreditNoteEntity, Long>, JpaSpecificationExecutor<CreditNoteEntity> {

    // Relación 1 a 1 con cuenta (garantiza unicidad)
    Optional<CreditNoteEntity> findByAccountId(Long accountId);

    boolean existsByAccountId(Long accountId);

    @Query("SELECT cn FROM CreditNoteEntity cn WHERE cn.account.bookingEntity.id = :bookingId")
    Optional<CreditNoteEntity> findByAccountBookingId(@Param("bookingId") Long bookingId);

    // Estado de reintegro / devolución
    List<CreditNoteEntity> findByPaidFalseOrderByIssuedAtAsc();

    List<CreditNoteEntity> findByPaidTrueOrderByIssuedAtDesc();

    List<CreditNoteEntity> findByPaidOrderByIssuedAtDesc(Boolean paid);

    // Auditoría por usuario emisor y ventana temporal
    List<CreditNoteEntity> findByIssuedByUserIdOrderByIssuedAtDesc(Long userId);

    List<CreditNoteEntity> findByIssuedAtBetweenOrderByIssuedAtDesc(LocalDateTime from, LocalDateTime to);

    // Lock pesimista para emisión o liquidación concurrente
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT cn FROM CreditNoteEntity cn WHERE cn.id = :id")
    Optional<CreditNoteEntity> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT cn FROM CreditNoteEntity cn WHERE cn.account.id = :accountId")
    Optional<CreditNoteEntity> findByAccountIdForUpdate(@Param("accountId") Long accountId);
}