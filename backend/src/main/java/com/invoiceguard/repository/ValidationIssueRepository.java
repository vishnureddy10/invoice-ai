package com.invoiceguard.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.invoiceguard.entity.ValidationIssue;
import com.invoiceguard.enums.Severity;

public interface ValidationIssueRepository
        extends JpaRepository<ValidationIssue, Long> {

    List<ValidationIssue> findByInvoice_Id(Long invoiceId);

    List<ValidationIssue>
        findByInvoice_IdAndResolvedFalse(Long invoiceId);

    boolean existsByInvoice_IdAndSeverityAndResolvedFalse(
        Long invoiceId,
        Severity severity
    );
}