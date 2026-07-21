package heavy.entity;

import heavy.enums.PaymentStatus;
import heavy.enums.PaymentProvider;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.PostgreSQLEnumJdbcType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="payment")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotBlank
    @Column(nullable = false, length = 10)
    private String currency;

    @Column(name = "external_transaction_id")
    private String externalTransactionId;

    @Column(name = "external_session_id")
    private String externalSessionId;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(columnDefinition = "payment_status", nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(columnDefinition = "payment_provider")
    private PaymentProvider provider;

    @Column(name = "platform_fee", precision = 10, scale = 2)
    private BigDecimal platformFee;

    // JSONB -> String albo JsonNode
    @Column(columnDefinition = "jsonb")
    private String rawResponse;

    @Column(name = "trainer_payout_amount", precision = 10, scale = 2)
    private BigDecimal trainerPayoutAmount;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
