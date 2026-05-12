package com.nomad;

import com.nomad.controller.InvoiceController;
import com.nomad.dto.InvoiceResponseDTO;
import com.nomad.exception.ResourceNotFoundException;
import com.nomad.model.Payment;
import com.nomad.repository.PaymentRepository;
import com.nomad.services.interfaces.InvoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InvoiceControllerTest {

    @Mock
    private InvoiceService invoiceService;

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks 
    private InvoiceController invoiceController;

    private Payment mockPayment;
    private InvoiceResponseDTO mockInvoiceResponse;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        mockPayment = new Payment();
        mockPayment.setPaymentId(1L);
        mockPayment.setBookingId(101L);
        mockPayment.setUserId(999);
        mockPayment.setAmount(1500.00);

        mockInvoiceResponse = new InvoiceResponseDTO();
        mockInvoiceResponse.setInvoiceId(10L);
        mockInvoiceResponse.setInvoiceNumber("INV-101");
        mockInvoiceResponse.setBookingId(101L);
        mockInvoiceResponse.setUserId(999);
        mockInvoiceResponse.setTotalAmount(BigDecimal.valueOf(1500.00));
    }

    @Test
    void testGenerateInvoice_Success() {
        when(paymentRepository.findByPaymentId(1L)).thenReturn(Optional.of(mockPayment));
        when(invoiceService.generateInvoice(999, 101L, 1L)).thenReturn(mockInvoiceResponse);

        ResponseEntity<InvoiceResponseDTO> response = invoiceController.generateInvoice(1L);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(mockInvoiceResponse, response.getBody());
    }

    @Test
    void testGenerateInvoice_PaymentNotFound() {
        when(paymentRepository.findByPaymentId(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> invoiceController.generateInvoice(2L));
    }

    @Test
    void testGetInvoiceDetails() {
        when(invoiceService.getInvoiceDetails(10L)).thenReturn(mockInvoiceResponse);

        ResponseEntity<InvoiceResponseDTO> response = invoiceController.getInvoiceDetails(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("INV-101", response.getBody().getInvoiceNumber());
    }

    @Test
    void testGetInvoiceByBookingId() {
        when(invoiceService.getInvoiceByBookingId(101L)).thenReturn(mockInvoiceResponse);

        ResponseEntity<InvoiceResponseDTO> response = invoiceController.getInvoiceByBookingId(101L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(999, response.getBody().getUserId());
    }

    @Test
    void testDownloadInvoiceAsPdf() {
        byte[] pdfBytes = "PDF_CONTENT".getBytes();
        when(invoiceService.downloadInvoiceAsPdf("INV-101")).thenReturn(pdfBytes);

        ResponseEntity<byte[]> response = invoiceController.downloadInvoiceAsPdf("INV-101");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertArrayEquals(pdfBytes, response.getBody());
        assertTrue(response.getHeaders().getContentType().toString().contains("pdf"));
    }
}

