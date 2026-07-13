package heavy.repository;

import heavy.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByTrainer_UserId(Long trainerId);

    List<Product> findByProductType_Id(Integer productTypeId);

    @Query("""
        SELECT p
        FROM Product p
        WHERE p.trainer.userId = :trainerId
          AND p.isActive = true
        ORDER BY p.item.createdAt DESC
    """)
    List<Product> findActiveProductsByTrainer(@Param("trainerId") Long trainerId);

    @Query("""
        SELECT p
        FROM Product p
        WHERE p.trainer.userId = :trainerId
          AND (LOWER(p.item.title) LIKE LOWER(CONCAT('%', :search, '%')))
        ORDER BY p.item.price ASC
    """)
    Page<Product> searchProductsByTrainer(@Param("trainerId") Long trainerId, @Param("search") String search, Pageable pageable);

    @Query("""
        SELECT p
        FROM Product p
        WHERE (LOWER(p.item.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(p.item.description) LIKE LOWER(CONCAT('%', :search, '%')))
          AND (:trainerId IS NULL OR p.trainer.userId = :trainerId)
          AND (:productTypeId IS NULL OR p.productType.id = :productTypeId)
          AND (:minPrice IS NULL OR p.item.price >= :minPrice)
          AND (:maxPrice IS NULL OR p.item.price <= :maxPrice)
          AND (:minDuration IS NULL OR p.durationDays >= :minDuration)
          AND (:maxDuration IS NULL OR p.durationDays <= :maxDuration)
          AND (:isActive IS NULL OR p.isActive = :isActive)
          AND (:gender IS NULL OR p.gender = :gender) 
        ORDER BY p.item.price ASC
    """)
    Page<Product> searchAdvanced(
            @Param("search") String search,
            @Param("trainerId") Long trainerId,
            @Param("productTypeId") Integer productTypeId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("minDuration") Integer minDuration,
            @Param("maxDuration") Integer maxDuration,
            @Param("isActive") Boolean isActive,
            @Param("gender") String gender,
            Pageable pageable
    );
}
