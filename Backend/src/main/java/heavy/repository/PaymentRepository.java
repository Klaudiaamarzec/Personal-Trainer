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

    List<Payment> findByStatus(PaymentStatus status);

    Optional<Payment> findByExternalTransactionId(String externalTransactionId);

    Optional<Payment> findByExternalSessionId(String externalSessionId);

    List<Payment> findByCreatedAtAfter(LocalDateTime date);

    @Query("""
    SELECT p
    FROM Payment p
    WHERE p.status = 'PAID'
      AND p.paidAt IS NOT NULL
""")
    List<Payment> findAllPaidPayments();

    // Check if order is paid
    boolean existsByOrder_IdAndStatus(Long orderId, PaymentStatus status);

    Optional<Payment> findTopByOrder_IdOrderByCreatedAtDesc(Long orderId);
}
