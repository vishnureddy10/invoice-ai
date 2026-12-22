import { Outlet, useLocation } from 'react-router-dom'
import { CircleHelp, Database, FlaskConical } from 'lucide-react'
import Sidebar from './Sidebar'
import { DEMO_MODE } from '../api/invoiceApi'

export default function Layout() {
  const { pathname } = useLocation()
  const label = pathname.startsWith('/upload') ? 'Upload invoice'
    : pathname.startsWith('/invoices/') ? 'Invoice review'
    : pathname === '/invoices' ? 'Invoices' : 'Overview'
  return (
    <div className="app-shell">
      <Sidebar />
      <main className="workspace">
        <header className="topbar">
          <div className="breadcrumbs">Workspace <span>/</span> <strong>{label}</strong></div>
          <div className={'mode-pill ' + (DEMO_MODE ? 'demo' : '')}>
            {DEMO_MODE ? <FlaskConical size={15} /> : <Database size={15} />}
            {DEMO_MODE ? 'Demo data' : 'Live API'}
          </div>
        </header>
        <div className="page-content">
          {DEMO_MODE && <div className="demo-note"><CircleHelp size={17} /> Synthetic demo records. Uploads and issue changes stay in this browser session; no AI or database calls.</div>}
          <Outlet />
        </div>
      </main>
    </div>
  )
}
