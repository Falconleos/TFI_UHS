package com.proyectoGraduacionV20.backend.repository;

import com.proyectoGraduacionV20.backend.model.CommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<CommentEntity, Long>, JpaSpecificationExecutor<CommentEntity> {

    // Front público: solo activos y aprobados por moderación
    List<CommentEntity> findByActiveTrueAndShowableTrueOrderByCreatedAtDesc();

    List<CommentEntity> findByActiveTrueAndShowableTrueAndRatingGreaterThanEqualOrderByCreatedAtDesc(Integer minRating);

    // Moderación / Backoffice
    List<CommentEntity> findByActiveTrueAndShowableFalseOrderByCreatedAtAsc();

    List<CommentEntity> findByActiveTrueOrderByCreatedAtDesc();

    List<CommentEntity> findByActiveFalseOrderByUpdatedAtDesc();

    List<CommentEntity> findByActiveTrueAndRatingOrderByCreatedAtDesc(Integer rating);

    Optional<CommentEntity> findByIdAndActiveTrue(Long id);

    // Comentarios de un usuario específico
    List<CommentEntity> findByUserEntityIdAndActiveTrueOrderByCreatedAtDesc(Long userId);

    List<CommentEntity> findByUserEntityUsernameAndActiveTrueOrderByCreatedAtDesc(String username);

    Optional<CommentEntity> findByIdAndUserEntityIdAndActiveTrue(Long id, Long userId);

    // Métricas rápidas para el front público
    @Query("SELECT AVG(c.rating) FROM CommentEntity c WHERE c.active = true AND c.showable = true")
    Double findAveragePublicRating();

    long countByActiveTrueAndShowableTrue();
}