package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.PaymentMethod;
import com.proyectoGraduacionV20.backend.enums.PaymentStatus;
import com.proyectoGraduacionV20.backend.model.PaymentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long>, JpaSpecificationExecutor<PaymentEntity> {

    // Idempotencia y conciliación externa / manual
    Optional<PaymentEntity> findByExternalPaymentId(String externalPaymentId);

    boolean existsByExternalPaymentId(String externalPaymentId);

    Optional<PaymentEntity> findByTransactionReference(String transactionReference);

    boolean existsByTransactionReference(String transactionReference);

    // Listados por cuenta
    List<PaymentEntity> findByAccountEntityIdOrderByPaymentDateDesc(Long accountId);

    List<PaymentEntity> findByAccountEntityIdAndStatusOrderByPaymentDateDesc(Long accountId, PaymentStatus status);

    List<PaymentEntity> findByAccountEntityIdAndStatusInOrderByPaymentDateDesc(
            Long accountId,
            Collection<PaymentStatus> statuses
    );

    // Filtros operativos y auditoría
    List<PaymentEntity> findByStatusOrderByPaymentDateAsc(PaymentStatus status);

    List<PaymentEntity> findByPaymentMethodAndStatusOrderByPaymentDateDesc(PaymentMethod paymentMethod, PaymentStatus status);

    List<PaymentEntity> findByUserEntityIdOrderByPaymentDateDesc(Long userId);

    List<PaymentEntity> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDateTime from, LocalDateTime to);

    // Suma de pagos para recalcular paidAmount en AccountEntity
    @Query("""
            SELECT COALESCE(SUM(p.amount), 0)
            FROM PaymentEntity p
            WHERE p.accountEntity.id = :accountId
              AND p.status = :status
            """)
    Double sumAmountByAccountEntityIdAndStatus(
            @Param("accountId") Long accountId,
            @Param("status") PaymentStatus status
    );

    @Query("""
            SELECT COALESCE(SUM(p.amount), 0)
            FROM PaymentEntity p
            WHERE p.accountEntity.id = :accountId
              AND p.status IN :statuses
            """)
    BigDecimal sumBigDecimalAmountByAccountEntityIdAndStatusIn(
            @Param("accountId") Long accountId,
            @Param("statuses") Collection<PaymentStatus> statuses
    );

    // Lock pesimista para aprobar, rechazar o conciliar un pago sin carreras
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PaymentEntity p WHERE p.id = :id")
    Optional<PaymentEntity> findByIdForUpdate(@Param("id") Long id);
}