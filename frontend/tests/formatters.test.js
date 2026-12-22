import test from 'node:test'
import assert from 'node:assert/strict'
import { date, money, invoiceStats, getInvoiceId, sortNewest } from '../src/utils/formatters.js'

test('counts extracted lifecycle statuses without counting early duplicates', () => {
  const statuses = ['UPLOADED','PROCESSING','EXTRACTED','READY_FOR_APPROVAL','NEEDS_REVIEW','POTENTIAL_DUPLICATE','FAILED','APPROVED']
  assert.deepEqual(invoiceStats(statuses.map(status => ({ status }))), { total: 8, extracted: 4, duplicates: 1, failed: 1 })
})
test('preserves missing and zero amounts', () => {
  assert.equal(money(null, 'GBP'), '—')
  assert.equal(money(0, 'GBP'), '£0.00')
  assert.equal(money(120, 'GBP'), '£120.00')
})
test('handles both current backend upload and detail IDs', () => {
  assert.equal(getInvoiceId({ invoiceId: 15 }), 15)
  assert.equal(getInvoiceId({ id: 17 }), 17)
})
test('dates without timezone stay on the original calendar day', () => {
  assert.equal(date('2026-12-01'), '01 Dec 2026')
  assert.equal(date(null), '—')
})
test('sorts newest invoices first without mutating input', () => {
  const original = [{ id: 1, createdAt: '2026-12-01T00:00:00Z' }, { id: 2, createdAt: '2026-12-03T00:00:00Z' }]
  assert.equal(sortNewest(original)[0].id, 2)
  assert.equal(original[0].id, 1)
})
