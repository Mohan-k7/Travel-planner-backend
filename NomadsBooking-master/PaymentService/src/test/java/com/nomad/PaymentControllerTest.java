package com.nomad;

import com.nomad.controller.PaymentController;
import com.nomad.dto.*;
import com.nomad.model.Payment;
import com.nomad.model.enums.PaymentMethod;
import com.nomad.model.enums.PaymentStatus;
import com.nomad.services.interfaces.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {

    @Mock
    private PaymentService paymentService;

    @InjectMocks
    private PaymentController paymentController;

    private PaymentResponseDTO mockResponse;
    private Payment mockPayment;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

       
        mockPayment = new Payment();
        mockPayment.setPaymentId(1L);
        mockPayment.setBookingId(101L);
        mockPayment.setUserId(999);
        mockPayment.setAmount(1500.00);
        mockPayment.setPaymentMethod(PaymentMethod.CARD);
        mockPayment.setPaymentStatus(PaymentStatus.SUCCESS);
        mockPayment.setPaymentTimestamp(Instant.now());


        mockResponse = new PaymentResponseDTO();
        mockResponse.setPaymentId(1L);
        mockResponse.setBookingId(101L);
        mockResponse.setUserId(999);
        mockResponse.setAmount(1500.00);
    }

    @Test
    void testInitiatePayment() {
        PaymentInitiationRequestDTO request = new PaymentInitiationRequestDTO();
        request.setBookingId(101L);
        request.setUserId(999);
        request.setAmount(1500.00);

        when(paymentService.initiatePayment(request)).thenReturn(mockResponse);

        ResponseEntity<PaymentResponseDTO> response = paymentController.initiatePayment(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(1L, response.getBody().getPaymentId());
        assertEquals(101L, response.getBody().getBookingId());
        assertEquals(999, response.getBody().getUserId());
        assertEquals(1500.00, response.getBody().getAmount());
    }

    @Test
    void testFinalizeCardPayment() {
        CardFinalizationRequestDTO request = new CardFinalizationRequestDTO();
        request.setCardNumber("1234567812345678");
        request.setCardHolderName("Rohan Tester");
        request.setExpiryMonth("12");
        request.setExpiryYear("29");
        request.setCvv("123");

        when(paymentService.finalizeCardPayment(request, 1L)).thenReturn(mockResponse);

        ResponseEntity<PaymentResponseDTO> response = paymentController.finalizeCardPayment(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(999, response.getBody().getUserId());
    }

    @Test
    void testFinalizeUpiPayment() {
        UpiFinalizationRequestDTO request = new UpiFinalizationRequestDTO();
        request.setUpiId("user@upi");

        when(paymentService.finalizeUpiPayment(request, 1L)).thenReturn(mockResponse);

        ResponseEntity<PaymentResponseDTO> response = paymentController.finalizeUpiPayment(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(101L, response.getBody().getBookingId());
    }

    @Test
    void testFinalizeNetBankingPayment() {
        NetBankingFinalizationRequestDTO request = new NetBankingFinalizationRequestDTO();
        request.setBankName("HDFC");
        request.setAccountNumber("123456789012");
        request.setIfscCode("HDFC0001234");

        when(paymentService.finalizeNetBankingPayment(request, 1L)).thenReturn(mockResponse);

        ResponseEntity<PaymentResponseDTO> response = paymentController.finalizeNetBankingPayment(1L, request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1L, response.getBody().getPaymentId());
    }

    @Test
    void testGetPaymentDetails() {
        when(paymentService.getPaymentDetails(1L)).thenReturn(mockResponse);

        ResponseEntity<PaymentResponseDTO> response = paymentController.getPaymentDetails(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1500.00, response.getBody().getAmount());
    }

    @Test
    void testGetMyPayments_Found() {
        when(paymentService.getMyPayments(999)).thenReturn(List.of(mockPayment));

        ResponseEntity<List<Payment>> response = paymentController.getMyPayments(999);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertFalse(response.getBody().isEmpty());
        assertEquals(1L, response.getBody().get(0).getPaymentId());
    }

    @Test
    void testGetMyPayments_NotFound() {
        when(paymentService.getMyPayments(123)).thenReturn(Collections.emptyList());

        ResponseEntity<List<Payment>> response = paymentController.getMyPayments(123);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }
}

