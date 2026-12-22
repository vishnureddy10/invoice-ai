// Synthetic fixtures. No supplier or payment information is real.
const base = {
  currency: 'GBP',
  invoiceDate: '2026-12-01',
  dueDate: '2026-12-31',
  subtotal: 1000,
  taxAmount: 180,
  discountAmount: 0,
  shippingAmount: 0,
  totalAmount: 1180,
  contentType: 'application/pdf',
  pageCount: 1,
}

function fixture(id, vendorName, invoiceNumber, status, day, extra = {}) {
  return {
    ...base, id, vendorName, invoiceNumber, status,
    originalFileName: `${invoiceNumber || id}.pdf`,
    createdAt: `2026-12-${day}T10:00:00Z`,
    fileUrl: `/demo/${id}.pdf`,
    lineItems: [{ id: 1, lineNumber: 1, description: 'Office chairs', quantity: 5, unitPrice: 200,
      amount: 1000, sourcePage: 1, sourceEvidence: 'Office chairs | 5 | 200.00 | 1,000.00' }],
    validationIssues: [],
    auditLogs: [
      { id: 1, action: 'INVOICE_UPLOADED', performedBy: 'DEMO_CLERK', details: 'Synthetic invoice uploaded.', createdAt: `2026-12-${day}T10:00:00Z` },
      { id: 2, action: 'EXTRACTION_COMPLETED', performedBy: 'SYSTEM', details: 'Illustrative extraction result.', createdAt: `2026-12-${day}T10:00:10Z` },
      { id: 3, action: 'VALIDATION_COMPLETED', performedBy: 'SYSTEM', details: `Illustrative verification: ${status}`, createdAt: `2026-12-${day}T10:00:12Z` },
    ],
    ...extra,
  }
}

const duplicateIssue = {
  id: 1, issueType: 'DUPLICATE_INVOICE', severity: 'ERROR', fieldName: 'invoiceNumber',
  message: 'A matching vendor and invoice number already exist: Northwind Ltd / INV-101.',
  resolved: false,
}
const earlyAudit = [{ id: 1, action: 'INVOICE_UPLOADED', performedBy: 'DEMO_CLERK', details: 'Synthetic invoice uploaded.', createdAt: '2026-12-16T10:00:00Z' }]
const unextracted = { subtotal: null, taxAmount: null, discountAmount: null, shippingAmount: null,
  totalAmount: null, invoiceDate: null, dueDate: null, currency: null, invoiceNumber: null, vendorName: null, lineItems: [], auditLogs: earlyAudit }

const fixtures = [
  fixture('demo-101', 'Northwind Ltd', 'INV-101', 'READY_FOR_APPROVAL', '21'),
  fixture('demo-102', 'City Office Supplies', 'INV-102', 'NEEDS_REVIEW', '20', {
    totalAmount: 1300,
    validationIssues: [{ id: 1, issueType: 'TOTAL_MISMATCH', severity: 'ERROR',
      fieldName: 'totalAmount', message: 'Expected total: 1180.00; printed total: 1300.00.', resolved: false }],
  }),
  fixture('demo-103', 'NORTHWIND LTD', 'inv-101', 'POTENTIAL_DUPLICATE', '19', {
    validationIssues: [duplicateIssue],
  }),
  fixture('demo-104', 'Westbridge Services', 'INV-104', 'EXTRACTED', '18', { auditLogs: earlyAudit }),
  fixture('demo-105', null, null, 'PROCESSING', '17', { ...unextracted, originalFileName: 'processing-example.pdf' }),
  fixture('demo-106', null, null, 'FAILED', '16', {
    ...unextracted, originalFileName: 'failed-example.pdf', processingError: 'AI extraction failed. Human review required.',
    auditLogs: [...earlyAudit, { id: 2, action: 'EXTRACTION_FAILED', performedBy: 'SYSTEM', details: 'Illustrative provider failure.', createdAt: '2026-12-16T10:00:10Z' }],
  }),
  fixture('demo-107', null, null, 'UPLOADED', '15', { ...unextracted, originalFileName: 'uploaded-example.pdf' }),
]

let records = structuredClone(fixtures)
const localFiles = new Map()
const clone = value => structuredClone(value)
const find = id => {
  const item = records.find(i => String(i.id) === String(id))
  if (!item) throw new Error('Demo invoice not found. Newly uploaded demo files reset when the page is reloaded.')
  return item
}

export const demoApi = {
  async list() { return clone(records) },
  async get(id) { return clone(find(id)) },
  async upload(file, onProgress) {
    // Demo mode demonstrates selecting and retaining a file, not AI extraction.
    onProgress?.(100)
    const id = 'local-' + crypto.randomUUID()
    const contentType = /\.png$/i.test(file.name) ? 'image/png'
      : /\.jpe?g$/i.test(file.name) ? 'image/jpeg' : 'application/pdf'
    localFiles.set(id, new Blob([file], { type: contentType }))
    const createdAt = new Date().toISOString()
    records.unshift({
      id, ...unextracted,
      originalFileName: file.name, contentType,
      status: 'UPLOADED', createdAt, validationIssues: [],
      auditLogs: [{ id: 1, action: 'INVOICE_UPLOADED', performedBy: 'DEMO_CLERK',
        details: 'Local demo only; no AI or backend call.', createdAt }],
    })
    return { invoiceId: id, originalFileName: file.name, status: 'UPLOADED', duplicate: false,
      matchingInvoiceIds: [], message: 'Demo file selected; no AI extraction was performed.' }
  },
  async file(id) {
    const item = find(id)
    if (localFiles.has(id)) return localFiles.get(id)
    const response = await fetch(item.fileUrl)
    if (!response.ok) throw new Error('Demo PDF could not be loaded.')
    return response.blob()
  },
  async updateIssue(invoiceId, issueId, resolved) {
    const item = find(invoiceId)
    const issue = item.validationIssues.find(i => String(i.id) === String(issueId))
    if (!issue) throw new Error('Demo issue not found.')
    issue.resolved = resolved
    item.auditLogs.push({ id: crypto.randomUUID(), action: resolved ? 'ISSUE_RESOLVED' : 'ISSUE_REOPENED',
      performedBy: 'DEMO_CLERK', details: 'Demo resolution only; invoice status has not changed.', createdAt: new Date().toISOString() })
    return clone(issue)
  },
}
