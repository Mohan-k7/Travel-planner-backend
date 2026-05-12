package com.nomad;

import com.nomad.model.Payment;
import com.nomad.model.enums.PaymentMethod;
import com.nomad.model.enums.PaymentStatus;
import com.nomad.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PaymentRepositoryTest {

    @Autowired
    private PaymentRepository paymentRepository;

    private Payment payment;

    @BeforeEach
    void setUp() {
        payment = new Payment();
        payment.setBookingId(101L);
        payment.setUserId(999);
        payment.setAmount(1500.0);
        payment.setCurrency("INR");
        payment.setPaymentMethod(PaymentMethod.CARD); 
        payment.setPaymentStatus(PaymentStatus.SUCCESS); 
        payment.setPaymentTimestamp(Instant.now());
        payment.setTransactionId("TXN-123456");
        payment.setCardLastFourDigits("1234");
        payment.setCardType("VISA");
        payment.setBankName("HDFC");
    }

    @Test
    void testSavePayment() {
        Payment saved = paymentRepository.save(payment);
        assertThat(saved.getPaymentId()).isNotNull();
        assertThat(saved.getPaymentStatus()).isEqualTo(PaymentStatus.SUCCESS);
    }

    @Test
    void testFindByBookingId() {
        Payment saved = paymentRepository.save(payment);
        Optional<Payment> found = paymentRepository.findByBookingId(saved.getBookingId());
        assertThat(found).isPresent();
        assertThat(found.get().getUserId()).isEqualTo(999);
    }

    @Test
    void testFindByPaymentId() {
        Payment saved = paymentRepository.save(payment);
        Optional<Payment> found = paymentRepository.findByPaymentId(saved.getPaymentId());
        assertThat(found).isPresent();
        assertThat(found.get().getAmount()).isEqualTo(1500.0);
    }

    @Test
    void testFindByUserId() {
        paymentRepository.save(payment);
        List<Payment> foundList = paymentRepository.findByUserId(999);
        assertThat(foundList).isNotEmpty();
        assertThat(foundList.get(0).getBookingId()).isEqualTo(101L);
    }
}

