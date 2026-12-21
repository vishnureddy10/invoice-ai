package com.invoiceguard.entity;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;

import com.invoiceguard.enums.IssueType;
import com.invoiceguard.enums.Severity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "validation_issues")
@Getter
@Setter
@NoArgsConstructor
public class ValidationIssue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IssueType issueType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    private String fieldName;

    @Column(nullable = false, length = 2000)
    private String message;

    private String expectedValue;

    private String actualValue;

    @Column(nullable = false)
    private boolean resolved = false;

    private String resolvedBy;

    private Instant resolvedAt;

    @Column(length = 1000)
    private String resolutionNote;

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invoice_id", nullable = false)
    private Invoice invoice;

	public void setInvoice(Invoice invoice2) {
		this.invoice=invoice2;
		
	}
}