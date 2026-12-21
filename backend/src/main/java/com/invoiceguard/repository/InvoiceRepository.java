package com.invoiceguard.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.invoiceguard.entity.Invoice;
import com.invoiceguard.enums.InvoiceStatus;

public interface InvoiceRepository
        extends JpaRepository<Invoice, Long> {

    List<Invoice> findByFileHash(String fileHash);

    boolean existsByFileHash(String fileHash);

    List<Invoice> findByStatus(InvoiceStatus status);

    List<Invoice>
        findByNormalizedVendorNameAndNormalizedInvoiceNumber(
            String vendorName,
            String invoiceNumber
        );
}