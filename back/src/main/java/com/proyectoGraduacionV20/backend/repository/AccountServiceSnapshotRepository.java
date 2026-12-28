package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.AccountServiceSnapshotEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountServiceSnapshotRepository extends JpaRepository<AccountServiceSnapshotEntity, Long>, JpaSpecificationExecutor<AccountServiceSnapshotEntity> {

    // Relación 1 a 1 con RoomAttentionEntity (idempotencia en sincronización)
    Optional<AccountServiceSnapshotEntity> findByRoomAttentionId(Long roomAttentionId);

    boolean existsByRoomAttentionId(Long roomAttentionId);

    // Listados y auditoría por cuenta
    List<AccountServiceSnapshotEntity> findByAccountIdOrderByRecordedAtDesc(Long accountId);

    Optional<AccountServiceSnapshotEntity> findByIdAndAccountId(Long id, Long accountId);

    // Suma de snapshots para sincronizar servicesTotal en AccountEntity
    @Query("""
            SELECT COALESCE(SUM(s.totalSnapshot), 0)
            FROM AccountServiceSnapshotEntity s
            WHERE s.account.id = :accountId
            """)
    BigDecimal sumTotalSnapshotByAccountId(@Param("accountId") Long accountId);

    // Lock pesimista para sincronizar o anular el snapshot de una atención
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM AccountServiceSnapshotEntity s WHERE s.roomAttention.id = :roomAttentionId")
    Optional<AccountServiceSnapshotEntity> findByRoomAttentionIdForUpdate(@Param("roomAttentionId") Long roomAttentionId);
}