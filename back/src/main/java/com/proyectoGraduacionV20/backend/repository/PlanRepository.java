package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.PlanDiscountType;
import com.proyectoGraduacionV20.backend.model.PlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlanRepository extends JpaRepository<PlanEntity, Long>, JpaSpecificationExecutor<PlanEntity> {

    // Unicidad / control de duplicados en alta y edición
    Optional<PlanEntity> findByNameIgnoreCase(String name);

    Optional<PlanEntity> findByNameIgnoreCaseAndActiveFalse(String name);

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    // Listados básicos por borrado lógico
    List<PlanEntity> findByActiveTrueOrderByCreatedAtDesc();

    List<PlanEntity> findByActiveFalseOrderByUpdatedAtDesc();

    Optional<PlanEntity> findByIdAndActiveTrue(Long id);

    List<PlanEntity> findByActiveTrueAndDiscountTypeOrderByCreatedAtDesc(PlanDiscountType discountType);

    // Promociones vigentes hoy (para carrusel/cards del front)
    List<PlanEntity> findByActiveTrueAndValidFromLessThanEqualAndValidToGreaterThanEqualOrderByCreatedAtDesc(
            LocalDate todayStart,
            LocalDate todayEnd
    );

    // Planes aplicables a una reserva concreta (intersección de fechas + alcance específico o global)
    @Query("""
            SELECT p FROM PlanEntity p
            WHERE p.active = true
              AND p.validFrom <= :checkOut
              AND p.validTo >= :checkIn
              AND (
                    (p.room.id = :roomId)
                    OR (p.room IS NULL AND p.roomType.id = :roomTypeId)
                    OR (p.room IS NULL AND p.roomType IS NULL)
                  )
            ORDER BY p.createdAt DESC
            """)
    List<PlanEntity> findApplicablePlans(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("roomId") Long roomId,
            @Param("roomTypeId") Long roomTypeId
    );
}