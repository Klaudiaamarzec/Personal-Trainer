package heavy.repository;

import heavy.entity.Order;
import heavy.enums.PaymentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CommerceTest {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private PaymentRepository paymentRepository;

    @Test
    void shouldResolveOrderAndOrderItemQueries() {
        assertThat(orderRepository.findByCustomerId(1L)).hasSize(2);
        assertThat(orderRepository.findByStatus(PaymentStatus.PAID)).hasSize(4);
        assertThat(orderRepository.findByCustomerAndStatus(2L, PaymentStatus.PAID)).hasSize(2);
        assertThat(orderRepository.findTopByCustomer_UserIdOrderByCreatedAtDesc(2L))
                .map(Order::getId)
                .contains(6L);

        assertThat(orderItemRepository.findByOrder_Id(1L)).hasSize(2);
        assertThat(orderItemRepository.findByItem_Id(1L)).hasSize(2);
    }

    @Test
    void shouldResolvePaymentQueries() {
        assertThat(paymentRepository.findByOrder_Id(1L)).hasSize(1);
        assertThat(paymentRepository.findByOrder_Customer_UserId(1L)).hasSize(2);
        assertThat(paymentRepository.findByStatus(PaymentStatus.PAID)).hasSize(4);
        assertThat(paymentRepository.findByExternalTransactionId("tx_002")).isPresent();
        assertThat(paymentRepository.findByExternalSessionId("sess_009")).isPresent();
        assertThat(paymentRepository.findByCreatedAtAfter(LocalDateTime.of(2026, 3, 8, 0, 0))).hasSize(3);
        assertThat(paymentRepository.findAllPaidPayments()).hasSize(4);
        assertThat(paymentRepository.existsByOrder_IdAndStatus(2L, PaymentStatus.PAID)).isTrue();
        assertThat(paymentRepository.findTopByOrder_IdOrderByCreatedAtDesc(1L)).isPresent();
    }
}
