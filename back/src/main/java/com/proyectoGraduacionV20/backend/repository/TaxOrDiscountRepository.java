package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.TaxOrDiscountEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TaxOrDiscountRepository extends JpaRepository<TaxOrDiscountEntity, Long>, JpaSpecificationExecutor<TaxOrDiscountEntity> {

    // Unicidad y detección de duplicados por código
    Optional<TaxOrDiscountEntity> findByCodeIgnoreCase(String code);

    Optional<TaxOrDiscountEntity> findByCodeIgnoreCaseAndActiveFalse(String code);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    // Listados por borrado lógico
    List<TaxOrDiscountEntity> findByActiveTrueOrderByCodeAsc();

    List<TaxOrDiscountEntity> findByActiveFalseOrderByUpdatedAtDesc();

    Optional<TaxOrDiscountEntity> findByIdAndActiveTrue(Long id);

    // Filtros por naturaleza: recargos/impuestos (> 0) vs. descuentos (< 0)
    List<TaxOrDiscountEntity> findByActiveTrueAndPercentageGreaterThanOrderByCodeAsc(BigDecimal threshold);

    List<TaxOrDiscountEntity> findByActiveTrueAndPercentageLessThanOrderByCodeAsc(BigDecimal threshold);

    // Lock pesimista para evitar carreras al activar, desactivar o editar
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM TaxOrDiscountEntity t WHERE t.id = :id")
    Optional<TaxOrDiscountEntity> findByIdForUpdate(@Param("id") Long id);
}