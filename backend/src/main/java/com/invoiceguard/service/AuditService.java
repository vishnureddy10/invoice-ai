package com.invoiceguard.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.invoiceguard.entity.AuditLog;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.enums.AuditAction;
import com.invoiceguard.repository.AuditLogRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditService {

	private final AuditLogRepository auditLogRepository;

	@Transactional(propagation = Propagation.MANDATORY)
	public void log(Invoice invoice, AuditAction action, String performedBy, String details) {

		AuditLog auditLog = new AuditLog();

		auditLog.setInvoice(invoice);
		auditLog.setAction(action);
		auditLog.setPerformedBy(performedBy);
		auditLog.setDetails(details);

		auditLogRepository.save(auditLog);
	}

	@Transactional(propagation = Propagation.MANDATORY)
	public void logFieldChange(Invoice invoice, String field, String oldValue, String newValue, String reason) {

		if (java.util.Objects.equals(oldValue, newValue)) {

			return;
		}

		AuditLog auditLog = new AuditLog();

		auditLog.setInvoice(invoice);

		auditLog.setAction(AuditAction.FIELD_CORRECTED);

		auditLog.setPerformedBy("DEMO_CLERK");

		auditLog.setFieldName(field);

		auditLog.setOldValue(oldValue);

		auditLog.setNewValue(newValue);

		auditLog.setDetails(field + ": " + oldValue + " → " + newValue + ". Reason: " + reason);

		auditLogRepository.save(auditLog);
	}
}