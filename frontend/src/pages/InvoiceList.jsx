import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Plus, RefreshCw, Search } from 'lucide-react'
import InvoiceTable from '../components/InvoiceTable'
import useInvoices from '../utils/useInvoices'
import { getInvoiceId, STATUS_LABELS } from '../utils/formatters'

export default function InvoiceList() {
  const { invoices, loading, error, refresh } = useInvoices()
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('ALL')
  const filtered = useMemo(() => invoices.filter(i => {
    const haystack = [getInvoiceId(i), i.originalFileName, i.invoiceNumber, i.vendorName].filter(v => v != null).join(' ').toLowerCase()
    return (status === 'ALL' || i.status === status) && haystack.includes(search.trim().toLowerCase())
  }), [invoices, search, status])
  return (
    <>
      <div className="page-heading">
        <div><h1>Invoices</h1><p>Find submitted invoices and open them for review.</p></div>
        <Link to="/upload" className="button primary"><Plus size={18} /> Upload invoice</Link>
      </div>
      <section className="card section-card">
        <div className="filter-bar">
          <label className="search-box"><Search size={18} /><span className="sr-only">Search invoices</span><input placeholder="Search invoice, vendor or filename…" value={search} onChange={e => setSearch(e.target.value)} /></label>
          <label className="select-box"><span className="sr-only">Filter by status</span>
            <select value={status} onChange={e => setStatus(e.target.value)}>
              <option value="ALL">All statuses</option>
              {Object.entries(STATUS_LABELS).map(([key, label]) => <option value={key} key={key}>{label}</option>)}
            </select>
          </label>
          <button className="button secondary compact" onClick={refresh} disabled={loading}><RefreshCw size={16} /> Refresh</button>
        </div>
        {!loading && !error && <p className="result-count">{filtered.length} of {invoices.length} invoices</p>}
        {loading ? <div className="loading-state" role="status"><span className="spinner" /> Loading invoices…</div>
          : error ? <div role="alert" className="alert error">{error}</div>
          : <InvoiceTable invoices={filtered} emptyText="No invoices match your search." />}
      </section>
    </>
  )
}
