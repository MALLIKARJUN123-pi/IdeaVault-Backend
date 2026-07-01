package com.ideavault.backend.repository;

import com.ideavault.backend.entity.Idea;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface IdeaRepository extends JpaRepository<Idea, Long>, JpaSpecificationExecutor<Idea> {

    Page<Idea> findAllByUserId(Long userId, Pageable pageable);

    List<Idea> findAllByUserId(Long userId);

    Optional<Idea> findByIdAndUserId(Long id, Long userId);

    List<Idea> findAllByUserIdAndFavoriteTrue(Long userId);

    List<Idea> findTop5ByUserIdOrderByCreatedAtDesc(Long userId);

    long countByUserId(Long userId);

    long countByUserIdAndFavoriteTrue(Long userId);

    @Query("SELECT COUNT(i) FROM Idea i WHERE i.user.id = :userId AND i.createdAt >= :startDate")
    long countByUserIdAndCreatedAtGreaterThanEqual(@Param("userId") Long userId, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT i.category, COUNT(i) FROM Idea i WHERE i.user.id = :userId GROUP BY i.category")
    List<Object[]> countIdeasGroupedByCategory(@Param("userId") Long userId);

    @Query("SELECT i.status, COUNT(i) FROM Idea i WHERE i.user.id = :userId GROUP BY i.status")
    List<Object[]> countIdeasGroupedByStatus(@Param("userId") Long userId);

    // Get active tags
    @Query("SELECT i.tags FROM Idea i WHERE i.user.id = :userId AND i.tags IS NOT NULL AND i.tags != ''")
    List<String> findTagsByUserId(@Param("userId") Long userId);
}
