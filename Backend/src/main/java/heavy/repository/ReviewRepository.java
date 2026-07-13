package heavy.repository;

import heavy.entity.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT r FROM Review r WHERE r.author.id = :authorId ORDER BY r.createdAt DESC")
    Page<Review> findByAuthor(@Param("authorId") Long authorId, Pageable pageable);

    @Query("SELECT r FROM Review r WHERE r.target.id = :targetId ORDER BY r.createdAt DESC")
    Page<Review> findByTarget(@Param("targetId") Long targetId, Pageable pageable);

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.target.id = :targetId
    """)
    Double getAverageRating(@Param("targetId") Long targetId);

    Optional<Review> findByAuthor_IdAndTarget_Id(Long authorId, Long targetId);
}
