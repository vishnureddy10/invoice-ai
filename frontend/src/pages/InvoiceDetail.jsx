import { useCallback, useEffect, useRef, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ArrowLeft, AlertCircle, ExternalLink, FileText, RefreshCw, Clock3, ChevronRight, ShieldAlert } from 'lucide-react'
import { getInvoice, getInvoiceFile, updateValidationIssue, DEMO_MODE } from '../api/invoiceApi'
import { apiError } from '../api/axiosClient'
import { date, timestamp } from '../utils/formatters'
import StatusBadge from '../components/StatusBadge'
import InvoiceDecisionActions from
    "../components/InvoiceDecisionActions";

const tabs = [
  { key: 'fields', label: 'Header fields' },
  { key: 'items', label: 'Line items' },
  { key: 'issues', label: 'Validation issues' },
  { key: 'audit', label: 'Audit log' },
]
const fields = [
  ['vendorName', 'Vendor name'], ['invoiceNumber', 'Invoice number'],
  ['invoiceDate', 'Invoice date'], ['dueDate', 'Due date'],
  ['currency', 'Currency'], ['subtotal', 'Subtotal'],
  ['taxAmount', 'Tax amount'], ['discountAmount', 'Discount amount'],
  ['shippingAmount', 'Shipping amount'], ['totalAmount', 'Total amount'],
]
const amounts = new Set(['subtotal', 'taxAmount', 'discountAmount', 'shippingAmount', 'totalAmount'])
const dateFields = new Set(['invoiceDate', 'dueDate'])
const showValue = value => value == null || value === '' ? 'Not extracted' : String(value)

function HeaderFields({ invoice }) {
  return (
    <>
      <div className="tab-intro"><h2>Extracted header fields</h2><p>Compare every value against the source document. Missing values are not assumed to be zero.</p></div>
      <dl className="fields-grid">
        {fields.map(([key, label]) => {
          const raw = invoice[key]
          const missing = raw == null || raw === ''
          const display = dateFields.has(key) ? (missing ? 'Not extracted' : date(raw))
            : amounts.has(key) && !missing ? [invoice.currency, String(raw)].filter(Boolean).join(' ')
            : showValue(raw)
          return <div key={key} className={'field' + (key === 'totalAmount' ? ' total-field' : '')}>
            <dt>{label}</dt><dd className={missing ? 'missing-value' : ''}>{display}</dd>
          </div>
        })}
      </dl>
      <div className="note">These are extracted values, not independently confirmed facts.</div>
    </>
  )
}

function LineItems({ items, onPage, isPdf }) {
  return (
    <>
      <div className="tab-intro"><h2>Extracted line items</h2><p>Compare quantities, unit prices and source evidence with the invoice.</p></div>
      {!Array.isArray(items) ? <div className="note">Line items were not included in the response.</div>
        : !items.length ? <div className="empty-state"><FileText size={27} /><h3>No extracted line items</h3></div>
        : <>
          <div className="table-scroll">
            <table className="items-table">
              <thead><tr><th>Line #</th><th>Description</th><th className="numeric">Qty</th><th className="numeric">Unit price</th><th className="numeric">Amount</th><th>Page</th></tr></thead>
              <tbody>{items.map((item, index) => <tr key={item.id ?? index}>
                <td>{item.lineNumber ?? '—'}</td><td>{showValue(item.description)}</td>
                <td className="numeric">{item.quantity ?? '—'}</td><td className="numeric">{item.unitPrice ?? '—'}</td>
                <td className="numeric">{item.amount ?? '—'}</td><td>{item.sourcePage != null && isPdf
                  ? <button type="button" className="page-link" onClick={() => onPage(item.sourcePage)}>Page {item.sourcePage}</button>
                  : item.sourcePage ?? '—'}</td>
              </tr>)}</tbody>
            </table>
          </div>
          <h3 className="evidence-title">Source evidence</h3>
          <div className="evidence-list">{items.map((item, index) => <div className="evidence" key={item.id ?? index}>
            <strong>Line {item.lineNumber ?? index + 1} {item.sourcePage != null ? '· Page ' + item.sourcePage : ''}</strong>
            <p>{item.sourceEvidence || 'No supporting text supplied.'}</p>
          </div>)}</div>
        </>}
    </>
  )
}

function ValidationIssues({ issues, onToggle, pending, error, locked }) {
  return (
    <>
      <div className="tab-intro"><h2>Validation issues</h2><p>Investigate warnings against the source before resolving them.</p></div>
      {error && <div className="alert error" role="alert">{error}</div>}
      {!Array.isArray(issues) ? <div className="note">The backend did not return validation issues; verification cannot be inferred.</div>
        : issues.length === 0 ? <div className="empty-state"><ShieldAlert size={28} /><h3>No recorded validation issues</h3><p>Human review is still required. Check the invoice status.</p></div>
        : <div className="issue-list">
          {issues.map((issue, index) => <article className="issue-card" key={issue.id ?? index}>
            <div className="issue-top">
              <span className={'severity ' + String(issue.severity || '').toLowerCase()}>{issue.severity || 'Unknown severity'}</span>
              <span className="muted small">{issue.resolved === true ? 'Resolved' : 'Unresolved'}</span>
            </div>
            <h3>{String(issue.issueType || 'Validation issue').replaceAll('_', ' ')}</h3>
            <p>{issue.message || 'No message supplied.'}</p>
            {issue.fieldName && <span className="field-tag">{issue.fieldName}</span>}
            <label className="resolved-control">
              <span>Resolved</span>
              <input type="checkbox" role="switch" checked={issue.resolved === true}
                disabled={locked || pending || issue.id == null} onChange={event => onToggle(issue.id, event.target.checked)} />
            </label>
          </article>)}
        </div>}
      <div className="note">{DEMO_MODE ? 'Resolution changes are simulated locally; status never changes automatically.' : 'Resolution is submitted to the server. It is not an approval or payment action.'}</div>
    </>
  )
}

function AuditLog({ logs }) {
  if (!Array.isArray(logs)) return <div className="note">Audit history was not supplied by the backend.</div>
  const sorted = [...logs].sort((a, b) => (Date.parse(b.createdAt) || 0) - (Date.parse(a.createdAt) || 0))
  return (
    <>
      <div className="tab-intro"><h2>Audit log</h2><p>System and clerk activity, newest first.</p></div>
      {!sorted.length ? <div className="empty-state"><Clock3 size={27} /><h3>No audit events recorded</h3></div>
        : <ol className="timeline">{sorted.map((entry, index) => <li key={entry.id ?? index}>
          <span className="timeline-marker"><Clock3 size={16} /></span>
          <div><h3>{String(entry.action || 'Unknown action').replaceAll('_', ' ')}</h3>
            <span className="muted small">{entry.performedBy || 'Unknown actor'} · {timestamp(entry.createdAt)}</span>
            <p>{entry.details || '—'}</p>
          </div>
        </li>)}</ol>}
    </>
  )
}

function DocumentPreview({ invoice, id, page, onReady }) {
  const [file, setFile] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)
  const [revision, setRevision] = useState(0)
  useEffect(() => {
    let active = true
    let url
    setLoading(true); setError(''); setFile(null); onReady(false)
    getInvoiceFile(id).then(blob => {
      if (!active) return
      const mime = String(blob.type || invoice.contentType || '').split(';')[0].toLowerCase()
      if (!['application/pdf', 'image/png', 'image/jpeg'].includes(mime)) throw new Error('Server did not return a supported PDF, PNG or JPEG document.')
      // Fix a missing MIME header without interpreting arbitrary HTML.
      const safeBlob = blob.type ? blob : new Blob([blob], { type: mime })
      url = URL.createObjectURL(safeBlob)
      setFile({ url, mime })
      onReady(mime === 'application/pdf')
    }).catch(err => {
      if (active) setError(apiError(err))
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false; if (url) URL.revokeObjectURL(url) }
  }, [id, invoice.contentType, revision, onReady])

  return (
    <section className="card preview-card" aria-label="Original invoice">
      <div className="preview-heading">
        <div className="preview-title"><FileText size={19} /><div><h2>Original invoice</h2><span title={invoice.originalFileName}>{invoice.originalFileName || 'Document'}</span></div></div>
        {file && <a className="icon-button" href={file.url} target="_blank" rel="noreferrer" aria-label="Open original document in new tab"><ExternalLink size={17} /></a>}
      </div>
      <div className="preview-body">
        {loading ? <div className="loading-state" role="status"><span className="spinner" /> Loading document…</div>
          : error ? <div className="preview-error"><AlertCircle size={23} /><p>{error}</p><button className="button secondary compact" onClick={() => setRevision(v => v + 1)}><RefreshCw size={15} /> Retry preview</button></div>
          : file?.mime === 'application/pdf'
            ? <iframe title="Original PDF invoice" src={file.url + '#page=' + page + '&view=FitH'} className="pdf-frame" />
            : file && <img className="invoice-image" src={file.url} alt="Original uploaded invoice" />}
      </div>
      <div className="preview-footer">{file ? 'Use the native viewer controls or open the document in a new tab.' : 'Preview uses the original uploaded file.'}</div>
    </section>
  )
}

function ReviewNotice({ invoice }) {
  const status = invoice.status
  let message
  if (status === 'READY_FOR_APPROVAL') message = 'Automated checks passed. Compare every extracted value with the original; human approval is still required.'
  else if (status === 'POTENTIAL_DUPLICATE') message = 'Potential duplicate detected. Investigate the matching invoice before approval.'
  else if (status === 'NEEDS_REVIEW') message = 'Validation found issues. Review the marked discrepancies and original document.'
  else if (status === 'FAILED') message = invoice.processingError || 'Processing failed. Do not approve from incomplete extracted data.'
  else if (status === 'APPROVED') message = 'The backend records this invoice as approved. Approval is not evidence of payment.'
  else if (status === 'REJECTED') message = 'The backend records this invoice as rejected.'
  else message = 'Verification is not complete. Extracted data alone is not safe to approve.'
  return <div className="alert review-notice"><ShieldAlert size={20} /><span>{message}</span></div>
}

function InvoiceDetailView({ id }) {
  const [invoice, setInvoice] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [tab, setTab] = useState('fields')
  const [page, setPage] = useState(1)
  const [isPdf, setIsPdf] = useState(false)
  const [pending, setPending] = useState(false)
  const [issueError, setIssueError] = useState('')
  const [revision, setRevision] = useState(0)
  const [reviewBusy, setReviewBusy] = useState(false);
  const pendingRef = useRef(false)
  const activeRef = useRef(true)
  const tabRefs = useRef([])
  const onPdfReady = useCallback(value => setIsPdf(value), [])

  useEffect(() => {
    activeRef.current = true
    return () => { activeRef.current = false }
  }, [])

  useEffect(() => {
    let active = true
    setLoading(true); setError('')
    getInvoice(id).then(data => {
      if (active) setInvoice(data)
    }).catch(err => {
      if (active) { setInvoice(null); setError(apiError(err)) }
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [id, revision])

  async function toggleIssue(issueId, resolved) {
    if (pendingRef.current) return
    pendingRef.current = true
    setPending(true); setIssueError('')
    let updated = false
    try {
      await updateValidationIssue(id, issueId, resolved)
      updated = true
      const refreshed = await getInvoice(id)
      if (activeRef.current) setInvoice(refreshed)
    } catch (err) {
      if (activeRef.current) setIssueError(updated ? 'Resolution request succeeded, but the refreshed invoice could not be loaded. Use Refresh to verify the stored state.' : apiError(err))
    } finally {
      pendingRef.current = false
      if (activeRef.current) setPending(false)
    }
  }

  function onTabKey(event, index) {
    const target = event.key === 'ArrowRight' ? (index + 1) % tabs.length
      : event.key === 'ArrowLeft' ? (index - 1 + tabs.length) % tabs.length
      : event.key === 'Home' ? 0 : event.key === 'End' ? tabs.length - 1 : null
    if (target === null) return
    event.preventDefault()
    setTab(tabs[target].key)
    tabRefs.current[target]?.focus()
  }

  const refresh = () => { setIssueError(''); setRevision(v => v + 1) }
  return (
    <>
      <Link to="/invoices" className="back-link"><ArrowLeft size={17} /> Back to invoices</Link>
      {loading ? <div className="card loading-state" role="status"><span className="spinner" /> Loading invoice…</div>
        : error ? <div className="card standalone-error"><div className="alert error" role="alert">{error}</div><button className="button secondary" onClick={refresh}><RefreshCw size={16} /> Retry</button></div>
        : invoice && <>
          <div className="page-heading review-heading">
            <div><div className="review-title"><h1>{invoice.invoiceNumber || `Invoice #${id}`}</h1><StatusBadge status={invoice.status} /></div>
              <p>{invoice.vendorName || 'Vendor not extracted'} <ChevronRight size={14} /> Uploaded {timestamp(invoice.createdAt)}</p></div>
            <button className="button secondary compact" onClick={refresh} disabled={pending  || reviewBusy}><RefreshCw size={16} /> Refresh</button>
          </div>
          <ReviewNotice invoice={invoice} />
          <div className="review-grid">
            <DocumentPreview invoice={invoice} id={id} page={page} onReady={onPdfReady} />
            <section className="card review-card">
              <InvoiceDecisionActions invoice={invoice} onUpdated={setInvoice} disabled={pending || reviewBusy}onBusyChange={setReviewBusy}/>
              <div className="tabs" role="tablist" aria-label="Invoice review categories">
                {tabs.map((t, index) => <button key={t.key} type="button" role="tab" id={'tab-' + t.key}
                  ref={el => { tabRefs.current[index] = el }} aria-selected={tab === t.key}
                  aria-controls="review-panel" tabIndex={tab === t.key ? 0 : -1} onKeyDown={e => onTabKey(e, index)}
                  className={tab === t.key ? 'active' : ''} onClick={() => setTab(t.key)}>
                  {t.label}{t.key === 'issues' && Array.isArray(invoice.validationIssues) && invoice.validationIssues.filter(i => i.resolved !== true).length > 0 &&
                    <span className="tab-count">{invoice.validationIssues.filter(i => i.resolved !== true).length}</span>}
                </button>)}
              </div>
              <div className="tab-panel" role="tabpanel" id="review-panel" aria-labelledby={'tab-' + tab} tabIndex={0}>
                {tab === 'fields' && <HeaderFields invoice={invoice} />}
                {tab === 'items' && <LineItems items={invoice.lineItems} isPdf={isPdf} onPage={value => { const n = Number(value); if (Number.isInteger(n) && n > 0) setPage(n) }} />}
                {tab === 'issues' && <ValidationIssues issues={invoice.validationIssues} onToggle={toggleIssue} pending={pending|| reviewBusy} error={issueError} locked={['APPROVED', 'REJECTED'].includes(invoice.status)} />}
                {tab === 'audit' && <AuditLog logs={invoice.auditLogs} />}
              </div>
            </section>
    
          </div>
        </>}
    </>
  )
}

export default function InvoiceDetail() {
  const { id } = useParams()
  return <InvoiceDetailView key={id} id={id} />
}
