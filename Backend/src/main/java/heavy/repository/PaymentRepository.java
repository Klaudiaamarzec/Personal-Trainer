package heavy.repository;

import heavy.entity.Payment;
import heavy.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByOrder_Id(Long orderId);

    List<Payment> findByOrder_Customer_UserId(Long userId);

    @Query(value = """
    SELECT *
    FROM payment p
    WHERE p.status = CAST(:#{#status.name()} AS payment_status)
""", nativeQuery = true)
    List<Payment> findByStatus(@Param("status") PaymentStatus status);

    Optional<Payment> findByExternalTransactionId(String externalTransactionId);

    Optional<Payment> findByExternalSessionId(String externalSessionId);

    List<Payment> findByCreatedAtAfter(LocalDateTime date);

    @Query(value = """
    SELECT *
    FROM payment p
    WHERE p.status = CAST('PAID' AS payment_status)
      AND p.paid_at IS NOT NULL
""", nativeQuery = true)
    List<Payment> findAllPaidPayments();

    // Check if order is paid
    @Query(value = """
    SELECT EXISTS(
        SELECT 1
        FROM payment p
        WHERE p.order_id = :orderId
          AND p.status = CAST(:#{#status.name()} AS payment_status)
    )
""", nativeQuery = true)
    boolean existsByOrder_IdAndStatus(@Param("orderId") Long orderId, @Param("status") PaymentStatus status);

    Optional<Payment> findTopByOrder_IdOrderByCreatedAtDesc(Long orderId);
}
