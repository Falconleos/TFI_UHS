package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.AccountAdjustmentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountAdjustmentRepository extends JpaRepository<AccountAdjustmentEntity, Long>, JpaSpecificationExecutor<AccountAdjustmentEntity> {

    List<AccountAdjustmentEntity> findByAccountIdOrderByAppliedAtDesc(Long accountId);

    Optional<AccountAdjustmentEntity> findByIdAndAccountId(Long id, Long accountId);

    boolean existsByAccountIdAndCodeSnapshotIgnoreCase(Long accountId, String codeSnapshot);

    Optional<AccountAdjustmentEntity> findByAccountIdAndCodeSnapshotIgnoreCase(Long accountId, String codeSnapshot);

    @Query("""
            SELECT aa
            FROM AccountAdjustmentEntity aa
            WHERE aa.taxOrDiscount.id = :taxOrDiscountId
            ORDER BY aa.appliedAt DESC
            """)
    List<AccountAdjustmentEntity> findByTaxOrDiscountIdOrderByAppliedAtDesc(@Param("taxOrDiscountId") Long taxOrDiscountId);

    @Query("""
            SELECT CASE WHEN COUNT(aa) > 0 THEN true ELSE false END
            FROM AccountAdjustmentEntity aa
            WHERE aa.taxOrDiscount.id = :taxOrDiscountId
            """)
    boolean existsByTaxOrDiscountId(@Param("taxOrDiscountId") Long taxOrDiscountId);

    @Query("""
            SELECT COALESCE(SUM(aa.calculatedAmount), 0)
            FROM AccountAdjustmentEntity aa
            WHERE aa.account.id = :accountId
            """)
    BigDecimal sumCalculatedAmountByAccountId(@Param("accountId") Long accountId);

    long deleteByIdAndAccountId(Long id, Long accountId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT aa FROM AccountAdjustmentEntity aa WHERE aa.id = :id")
    Optional<AccountAdjustmentEntity> findByIdForUpdate(@Param("id") Long id);
}