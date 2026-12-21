package com.invoiceguard.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.invoiceguard.entity.InvoiceLineItem;

public interface InvoiceLineItemRepository
        extends JpaRepository<InvoiceLineItem, Long> {

    List<InvoiceLineItem> findByInvoice_Id(Long invoiceId);
}