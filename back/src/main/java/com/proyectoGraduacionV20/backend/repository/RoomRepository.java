package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.enums.RoomState;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<RoomEntity, Long>, JpaSpecificationExecutor<RoomEntity> {

    // Unicidad y prevención de duplicados inactivos
    Optional<RoomEntity> findByNumber(Integer number);

    Optional<RoomEntity> findByNumberAndActiveFalse(Integer number);

    boolean existsByNumber(Integer number);

    boolean existsByNumberAndIdNot(Integer number, Long id);

    // Listados básicos por estado lógico y tipo
    List<RoomEntity> findByActiveTrueOrderByNumberAsc();

    List<RoomEntity> findByActiveFalseOrderByNumberAsc();

    List<RoomEntity> findByTypeId(Long typeId);

    List<RoomEntity> findByTypeIdAndActiveTrue(Long typeId);

    long countByTypeIdAndActiveTrue(Long typeId);

    // Filtros operativos (ej. excluir MAINTENANCE para nuevas reservas; CLEANING sigue elegible)
    List<RoomEntity> findByActiveTrueAndStateInOrderByNumberAsc(Collection<RoomState> states);

    List<RoomEntity> findByTypeIdAndActiveTrueAndStateIn(Long typeId, Collection<RoomState> states);

    Optional<RoomEntity> findByIdAndActiveTrue(Long id);

    // Candidatas para transferencia por capacidad (pax) al desactivar habitación o tipo
    @Query("""
            SELECT r FROM RoomEntity r
            JOIN FETCH r.type t
            WHERE r.active = true
              AND t.active = true
              AND t.capacity = :capacity
              AND r.id <> :excludedRoomId
              AND r.state IN :allowedStates
            ORDER BY r.number ASC
            """)
    List<RoomEntity> findTransferCandidatesByCapacity(
            @Param("capacity") Integer capacity,
            @Param("excludedRoomId") Long excludedRoomId,
            @Param("allowedStates") Collection<RoomState> allowedStates
    );

    // Lock pesimista para baja o reasignación concurrente
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM RoomEntity r WHERE r.id = :id")
    Optional<RoomEntity> findByIdForUpdate(@Param("id") Long id);
}