import { useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { UploadCloud, FileText, X, ArrowRight, AlertCircle, CheckCircle2 } from 'lucide-react'
import { DEMO_MODE, uploadInvoice } from '../api/invoiceApi'
import { apiError } from '../api/axiosClient'
import StatusBadge from '../components/StatusBadge'
import { getInvoiceId, statusLabel } from '../utils/formatters'

const LIMIT = 10 * 1024 * 1024
const WARNING_STATES = new Set(['FAILED', 'POTENTIAL_DUPLICATE', 'NEEDS_REVIEW'])

export default function UploadInvoice() {
  const [file, setFile] = useState(null)
  const [dragging, setDragging] = useState(false)
  const [busy, setBusy] = useState(false)
  const [progress, setProgress] = useState(0)
  const [error, setError] = useState('')
  const [result, setResult] = useState(null)
  const inputRef = useRef(null)
  const pendingRef = useRef(false)

  function selectFile(candidate) {
    if (pendingRef.current || !candidate) return
    setFile(null); setResult(null); setError(''); setProgress(0)
    if (!/\.(pdf|png|jpe?g)$/i.test(candidate.name)) return setError('Choose a PDF, PNG or JPEG file.')
    if (!candidate.size) return setError('The selected file is empty.')
    if (candidate.size > LIMIT) return setError('The file exceeds the 10 MB upload limit.')
    setFile(candidate)
  }

  async function handleUpload(event) {
    event.preventDefault()
    if (!file || pendingRef.current) return
    pendingRef.current = true
    setBusy(true); setProgress(0); setError(''); setResult(null)
    try {
      const response = await uploadInvoice(file, setProgress)
      if (!response || !response.status || getInvoiceId(response) == null) {
        throw new Error('Upload returned an unexpected response. Check the invoice list before retrying.')
      }
      setResult(response)
      setFile(null)
      if (inputRef.current) inputRef.current.value = ''
    } catch (err) {
      setError(apiError(err))
    } finally {
      pendingRef.current = false
      setBusy(false)
    }
  }

  const warning = result && (WARNING_STATES.has(result.status) || result.duplicate)
  return (
    <>
      <div className="page-heading">
        <div><h1>Upload invoice</h1><p>Submit the original invoice for extraction and verification.</p></div>
      </div>
      <div className="upload-layout">
        <form className="card upload-card" onSubmit={handleUpload}>
          <div className="section-heading"><div><h2>Invoice document</h2><p>One file per upload, up to 10 MB.</p></div></div>
          <div className={'dropzone' + (dragging ? ' dragging' : '') + (busy ? ' disabled' : '')}
            onDragOver={e => { e.preventDefault(); if (!busy) setDragging(true) }}
            onDragLeave={e => { e.preventDefault(); setDragging(false) }}
            onDrop={e => { e.preventDefault(); setDragging(false); if (!busy) {
              if (e.dataTransfer.files.length !== 1) { setFile(null); setResult(null); setProgress(0); setError('Drop exactly one invoice file.'); return }
              selectFile(e.dataTransfer.files[0])
            } }}>
            <span className="upload-icon"><UploadCloud size={32} /></span>
            <h3>Drag and drop your invoice here</h3>
            <p>PDF, PNG or JPG</p>
            <button type="button" disabled={busy} className="button secondary" onClick={() => inputRef.current?.click()}>Browse files</button>
            <input ref={inputRef} type="file" accept=".pdf,.jpg,.jpeg,.png" className="sr-only" aria-label="Choose invoice file"
              disabled={busy} onChange={e => { selectFile(e.target.files?.[0]); e.target.value = '' }} />
          </div>
          {file && <div className="selected-file">
            <span className="file-icon"><FileText size={21} /></span>
            <div><strong>{file.name}</strong><span className="muted small">{(file.size / 1024).toFixed(1)} KB</span></div>
            <button type="button" disabled={busy} className="icon-button" aria-label="Remove selected file" onClick={() => { setFile(null); setError(''); setProgress(0) }}><X size={19} /></button>
          </div>}
          {busy && <div className="progress-area" role="status">
            <div className="progress-label"><span>{progress === 100 ? (DEMO_MODE ? 'Preparing demo preview…' : 'File sent — extracting and verifying…') : 'Uploading invoice…'}</span><strong>{progress}%</strong></div>
            <progress max="100" value={progress} aria-label="File upload progress" />
            {progress === 100 && !DEMO_MODE && <p className="small muted">AI processing may take a moment. Upload progress measures file transfer, not extraction progress.</p>}
          </div>}
          {error && <div className="alert error" role="alert"><AlertCircle size={19} /><span>{error}</span></div>}
          {result && <div className={'alert ' + (warning ? 'warning' : 'success')} role="status">
            {warning ? <AlertCircle size={20} /> : <CheckCircle2 size={20} />}
            <div className="feedback-content">
              <div className="feedback-title"><strong>{statusLabel(result.status)}</strong><StatusBadge status={result.status} /></div>
              <p>{result.message || 'Invoice record created.'}</p>
              {Array.isArray(result.matchingInvoiceIds) && result.matchingInvoiceIds.length > 0 && <p>Matching invoices: {result.matchingInvoiceIds.join(', ')}</p>}
              {Array.isArray(result.validationIssues) && result.validationIssues.length > 0 &&
                <ul>{result.validationIssues.map((issue, i) => <li key={issue.id ?? i}>{issue.message || issue.issueType}</li>)}</ul>}
              {warning && <p><strong>Do not approve until reviewed.</strong></p>}
              <Link className="text-link" to={'/invoices/' + encodeURIComponent(getInvoiceId(result))}>Open invoice review <ArrowRight size={16} /></Link>
            </div>
          </div>}
          <div className="form-actions">
            <button type="submit" className="button primary" disabled={!file || busy}>
              {busy ? <span className="spinner small-spinner" /> : <UploadCloud size={18} />}
              {busy ? 'Processing…' : DEMO_MODE ? 'Add demo invoice' : 'Upload & extract'}
            </button>
          </div>
        </form>
        <aside className="card next-card">
          <h2>What happens next?</h2>
          <ol className="steps">
            <li><span>1</span><div><strong>Read document</strong><p>AI extracts invoice fields from text and scans.</p></div></li>
            <li><span>2</span><div><strong>Verify amounts</strong><p>Backend checks calculations and potential duplicates.</p></div></li>
            <li><span>3</span><div><strong>Review results</strong><p>Compare the extracted values with the original invoice.</p></div></li>
          </ol>
          <div className="note">{DEMO_MODE ? 'Demo uploads do not run these AI steps.' : 'Automated checks do not constitute payment approval.'}</div>
        </aside>
      </div>
    </>
  )
}
