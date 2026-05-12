package com.nomad;

import com.nomad.model.Invoice;
import com.nomad.repository.InvoiceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class InvoiceRepositoryTest {

    @Autowired
    private InvoiceRepository invoiceRepository;

    private Invoice invoice;

    @BeforeEach
    void setUp() {
        invoice = new Invoice();
        invoice.setBookingId(101L);
        invoice.setUserId(999);
        invoice.setPaymentId(5001L);
        invoice.setInvoiceNumber("INV-001");
        invoice.setInvoiceDate(Instant.now());
        invoice.setTotalAmount(BigDecimal.valueOf(2000));
        invoice.setTaxAmount(BigDecimal.valueOf(200));
        invoice.setNetAmount(BigDecimal.valueOf(1800));
        invoice.setInvoicePdfUrl("http://example.com/invoice/INV-001.pdf");
    }

    @Test
    void testSaveInvoice() {
        Invoice saved = invoiceRepository.save(invoice);
        assertThat(saved.getInvoiceId()).isNotNull();
        assertThat(saved.getInvoiceNumber()).isEqualTo("INV-001");
    }

    @Test
    void testFindByBookingId() {
        Invoice saved = invoiceRepository.save(invoice);
        Optional<Invoice> found = invoiceRepository.findByBookingId(saved.getBookingId());
        assertThat(found).isPresent();
        assertThat(found.get().getInvoiceNumber()).isEqualTo("INV-001");
    }

    @Test
    void testFindByInvoiceNumber() {
        invoiceRepository.save(invoice);
        Invoice found = invoiceRepository.findByInvoiceNumber("INV-001");
        assertThat(found).isNotNull();
        assertThat(found.getBookingId()).isEqualTo(101L);
    }
}
