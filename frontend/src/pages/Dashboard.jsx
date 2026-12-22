import { Link } from 'react-router-dom'
import { Files, CheckCircle2, Copy, CircleX, Plus, RefreshCw, ChevronRight } from 'lucide-react'
import KpiCard from '../components/KpiCard'
import InvoiceTable from '../components/InvoiceTable'
import useInvoices from '../utils/useInvoices'
import { invoiceStats } from '../utils/formatters'

export default function Dashboard() {
  const { invoices, loading, error, refresh } = useInvoices()
  const stats = !loading && !error ? invoiceStats(invoices) : {}
  return (
    <>
      <div className="page-heading">
        <div><h1>Dashboard</h1><p>Monitor invoice extraction, validation and duplicate checks.</p></div>
        <Link className="button primary" to="/upload"><Plus size={18} /> Upload invoice</Link>
      </div>
      <section className="kpi-grid" aria-label="Invoice overview">
        <KpiCard title="Total invoices" value={stats.total} icon={Files} tone="blue" note="All submitted records" />
        <KpiCard title="Extracted" value={stats.extracted} icon={CheckCircle2} tone="teal" note="Extracted or reviewed" />
        <KpiCard title="Potential duplicates" value={stats.duplicates} icon={Copy} tone="amber" note="Require investigation" />
        <KpiCard title="Failed" value={stats.failed} icon={CircleX} tone="red" note="Require attention" />
      </section>
      <section className="card section-card">
        <div className="section-heading">
          <div><h2>Recent invoices</h2><p>Latest submitted invoices and their current status.</p></div>
          <div className="heading-actions">
            <button className="button secondary compact" onClick={refresh} disabled={loading}><RefreshCw size={15} /> Refresh</button>
            <Link className="text-link" to="/invoices">View all <ChevronRight size={16} /></Link>
          </div>
        </div>
        {loading ? <div className="loading-state" role="status"><span className="spinner" /> Loading invoices…</div>
          : error ? <div className="alert error" role="alert">{error}</div>
          : <InvoiceTable invoices={invoices.slice(0, 6)} />}
      </section>
    </>
  )
}
