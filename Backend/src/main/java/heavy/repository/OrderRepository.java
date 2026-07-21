package heavy.repository;

import heavy.entity.Order;
import heavy.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.customer.userId = :customerId ORDER BY o.createdAt DESC")
    List<Order> findByCustomerId(@Param("customerId") Long customerId);

    @Query(value = """
    SELECT *
    FROM orders o
    WHERE o.status = CAST(:#{#status.name()} AS payment_status)
    ORDER BY o.created_at DESC
""", nativeQuery = true)
    List<Order> findByStatus(@Param("status") PaymentStatus status);

    @Query(value = """
    SELECT *
    FROM orders o
    WHERE o.status = CAST(:#{#status.name()} AS payment_status)
      AND o.customer_id = :customerId
    ORDER BY o.created_at DESC
""", nativeQuery = true)
    List<Order> findByCustomerAndStatus(@Param("customerId") Long customerId, @Param("status") PaymentStatus status);

    Optional<Order> findTopByCustomer_UserIdOrderByCreatedAtDesc(Long customerId);
}
