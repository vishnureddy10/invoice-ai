export const STATUS_LABELS = {
  UPLOADED: 'Uploaded',
  DOCUMENT_PROCESSING: 'Document processing',
  DOCUMENT_PROCESSED: 'Document processed',
  PROCESSING: 'Processing',
  EXTRACTED: 'Extracted',
  READY_FOR_APPROVAL: 'Ready for approval',
  NEEDS_REVIEW: 'Needs review',
  POTENTIAL_DUPLICATE: 'Potential duplicate',
  FAILED: 'Failed',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
}

export function statusLabel(status) {
  return STATUS_LABELS[status] ?? String(status || 'Unknown').replaceAll('_', ' ')
}

export function money(value, currency) {
  if (value == null || value === '' || !Number.isFinite(Number(value))) return '—'
  const amount = Number(value)
  if (typeof currency === 'string' && /^[A-Z]{3}$/.test(currency)) {
    try {
      return new Intl.NumberFormat('en-GB', { style: 'currency', currency }).format(amount)
    } catch { /* Unknown currency: do not invent a symbol. */ }
  }
  return new Intl.NumberFormat('en-GB', { minimumFractionDigits: 2, maximumFractionDigits: 4 }).format(amount)
}

export function date(value) {
  if (!value) return '—'
  const dateOnly = /^\d{4}-\d{2}-\d{2}$/.test(value)
  const parsed = new Date(dateOnly ? value + 'T00:00:00Z' : value)
  if (Number.isNaN(parsed.getTime())) return String(value)
  return new Intl.DateTimeFormat('en-GB', {
    day: '2-digit', month: 'short', year: 'numeric',
    ...(dateOnly ? { timeZone: 'UTC' } : {}),
  }).format(parsed)
}

export function timestamp(value) {
  if (!value) return '—'
  const parsed = new Date(value)
  return Number.isNaN(parsed.getTime()) ? String(value) : new Intl.DateTimeFormat('en-GB', {
    dateStyle: 'medium', timeStyle: 'short',
  }).format(parsed)
}

export function getInvoiceId(invoice) {
  return invoice?.id ?? invoice?.invoiceId
}

export function sortNewest(items) {
  return [...items].sort((a, b) =>
    (Date.parse(b.createdAt) || 0) - (Date.parse(a.createdAt) || 0))
}

// Extracted = successful extraction or a later review lifecycle state.
// A duplicate might have been identified before extraction, so it is excluded.
const EXTRACTED = new Set(['EXTRACTED', 'READY_FOR_APPROVAL', 'NEEDS_REVIEW', 'APPROVED', 'REJECTED'])
export function invoiceStats(items) {
  return {
    total: items.length,
    extracted: items.filter(i => EXTRACTED.has(i.status)).length,
    duplicates: items.filter(i => i.status === 'POTENTIAL_DUPLICATE').length,
    failed: items.filter(i => i.status === 'FAILED').length,
  }
}
