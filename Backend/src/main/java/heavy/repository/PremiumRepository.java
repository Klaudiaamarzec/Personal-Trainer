package heavy.repository;

import heavy.entity.Premium;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface PremiumRepository extends JpaRepository<Premium, Long> {

    @Query("""
        SELECT p
        FROM Premium p
        WHERE LOWER(p.item.title) LIKE LOWER(CONCAT('%', :search, '%'))
          AND p.item.price >= :minPrice
          AND p.item.price <= :maxPrice
          AND p.durationDays >= :minDays
          AND p.durationDays <= :maxDays
        ORDER BY p.item.price ASC
    """)
    Page<Premium> searchAdvanced(
            @Param("search") String search,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minDays") Integer minDays,
            @Param("maxDays") Integer maxDays,
            Pageable pageable
    );
}
