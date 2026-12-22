package com.invoiceguard.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.invoiceguard.enums.DocumentType;
import com.invoiceguard.enums.InvoiceStatus;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
@Data
@Entity
@Table(
    name = "invoices",
    indexes = {
        @Index(
            name = "idx_invoice_hash",
            columnList = "file_hash"
        ),
        @Index(
            name = "idx_vendor_invoice",
            columnList = "normalized_vendor_name, normalized_invoice_number"
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vendorName;

    @Column(name = "normalized_vendor_name")
    private String normalizedVendorName;

    private String invoiceNumber;

    @Column(name = "normalized_invoice_number")
    private String normalizedInvoiceNumber;

    private LocalDate invoiceDate;

    private LocalDate dueDate;

    @Column(length = 3)
    private String currency;

    @Column(name = "approved_business_key", length = 64, unique = true)
    private String approvedBusinessKey;

    @Column(name = "approved_file_hash", length = 64, unique = true)
    private String approvedFileHash;
    
    @Column(precision = 19, scale = 4)
    private BigDecimal subtotal;

    @Column(precision = 19, scale = 4)
    private BigDecimal taxAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal discountAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal shippingAmount;

    @Column(precision = 19, scale = 4)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private String originalFileName;

    @Column(nullable = false)
    private String filePath;

    @Column(name = "file_hash",
            nullable = false, length = 64)
    private String fileHash;

    private String contentType;

    @Column(columnDefinition = "LONGTEXT")
    private String extractedText;

    @Column(columnDefinition = "LONGTEXT")
    private String rawAiResponse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InvoiceStatus status = InvoiceStatus.UPLOADED;

    @OneToMany(
        mappedBy = "invoice",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<InvoiceLineItem> lineItems =
            new ArrayList<>();

    @OneToMany(
        mappedBy = "invoice",
        cascade = CascadeType.ALL
    )
    private List<ValidationIssue> validationIssues =
            new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Version
    private Long version;

    public void addLineItem(InvoiceLineItem item) {

        lineItems.add(item);
        item.setInvoice(this);
    }

    public void removeLineItem(InvoiceLineItem item) {

        lineItems.remove(item);
        item.setInvoice(null);
    }

    public void addValidationIssue(ValidationIssue issue) {

        validationIssues.add(issue);
        issue.setInvoice(this);
    }
    
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;

    private Integer pageCount;

    private Boolean visionRequired;

    @Column(length = 1000)
    private String processingError;

    private Instant documentProcessedAt;
	
}