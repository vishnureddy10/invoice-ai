import { Link } from 'react-router-dom'
import { ArrowUpRight, FileText } from 'lucide-react'
import StatusBadge from './StatusBadge'
import { date, getInvoiceId, money } from '../utils/formatters'

export default function InvoiceTable({ invoices, emptyText = 'No invoices to display.' }) {
  if (!invoices.length) return <div className="empty-state"><FileText size={30} /><h3>{emptyText}</h3></div>
  return (
    <div className="table-scroll">
      <table className="invoice-table">
        <thead><tr>
          <th>Invoice</th><th>Vendor</th><th>Invoice date</th><th className="numeric">Total</th><th>Status</th><th><span className="sr-only">Action</span></th>
        </tr></thead>
        <tbody>
          {invoices.map((invoice, index) => {
            const id = getInvoiceId(invoice)
            const detail = id != null ? '/invoices/' + encodeURIComponent(id) : null
            return <tr key={id ?? index}>
              <td>
                <div className="invoice-cell">
                  <span className="file-icon"><FileText size={20} /></span>
                  <div className="invoice-cell-name">
                    {detail ? <Link className="invoice-link" to={detail}>{invoice.invoiceNumber || `Invoice #${id}`}</Link>
                      : <strong>{invoice.invoiceNumber || 'Unknown invoice'}</strong>}
                    <span className="filename" title={invoice.originalFileName}>{invoice.originalFileName || '—'}</span>
                  </div>
                </div>
              </td>
              <td>{invoice.vendorName || 'Not extracted'}</td>
              <td className="nowrap">{date(invoice.invoiceDate)}</td>
              <td className="numeric nowrap">{money(invoice.totalAmount, invoice.currency)}</td>
              <td><StatusBadge status={invoice.status} /></td>
              <td>{detail && <Link className="icon-button" to={detail} aria-label={`Review invoice ${id}`} title="Review invoice"><ArrowUpRight size={17} /></Link>}</td>
            </tr>
          })}
        </tbody>
      </table>
    </div>
  )
}
