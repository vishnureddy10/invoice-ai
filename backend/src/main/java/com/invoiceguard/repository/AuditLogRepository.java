package com.invoiceguard.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.invoiceguard.entity.AuditLog;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    List<AuditLog>
        findByInvoice_IdOrderByCreatedAtAscIdAsc(
            Long invoiceId
        );
}