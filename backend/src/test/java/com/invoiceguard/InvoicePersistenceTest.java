package com.invoiceguard;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.InvoiceLineItem;
import com.invoiceguard.enums.InvoiceStatus;
import com.invoiceguard.repository.InvoiceRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class InvoicePersistenceTest {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveInvoiceWithLineItems() {

        Invoice invoice = new Invoice();

        invoice.setVendorName("ABC Office Supplies");
        invoice.setInvoiceNumber("TEST-001");
        invoice.setCurrency("GBP");

        invoice.setOriginalFileName("sample.pdf");
        invoice.setFilePath("test/sample.pdf");
        invoice.setFileHash("a".repeat(64));

        invoice.setTotalAmount(
            new BigDecimal("1500.00")
        );

        InvoiceLineItem item = new InvoiceLineItem();

        item.setDescription("Office Chairs");
        item.setQuantity(new BigDecimal("5"));
        item.setUnitPrice(new BigDecimal("300.00"));
        item.setAmount(new BigDecimal("1500.00")); 
        

        invoice.addLineItem(item);

        Invoice saved =
            invoiceRepository.saveAndFlush(invoice);

        Long invoiceId = saved.getId();

        entityManager.clear();

        Invoice retrieved = invoiceRepository
            .findById(invoiceId)
            .orElseThrow();

        assertNotNull(retrieved.getId());

        assertEquals(
            InvoiceStatus.UPLOADED,
            retrieved.getStatus()
        );

        assertEquals(1, retrieved.getLineItems().size());

        assertEquals(
            "Office Chairs",
            retrieved.getLineItems()
                     .get(0)
                     .getDescription()
        );

        assertEquals(
            0,
            new BigDecimal("1500.00")
                .compareTo(retrieved.getTotalAmount())
        );
    }
}