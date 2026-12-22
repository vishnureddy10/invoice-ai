import { NavLink } from 'react-router-dom'
import { LayoutDashboard, FileUp, Files, ScanLine, ShieldCheck } from 'lucide-react'
import { DEMO_MODE } from '../api/invoiceApi'

const links = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/upload', label: 'Upload invoice', icon: FileUp },
  { to: '/invoices', label: 'Invoices list', icon: Files },
]

export default function Sidebar() {
  return (
    <aside className="sidebar">
      <NavLink to="/" className="brand" aria-label="InvoiceAia dashboard" end>
        <span className="brand-icon"><ScanLine size={23} strokeWidth={2.1} /></span>
        <span>Invoice<span className="brand-accent">Aia</span><small>Accounts workspace</small></span>
      </NavLink>
      <nav aria-label="Main navigation" className="nav">
        {links.map(({ to, label, icon: Icon }) => (
          <NavLink key={to} to={to} end={to === '/'} aria-label={label} title={label}
            className={({ isActive }) => 'nav-link' + (isActive ? ' active' : '')}>
            <Icon size={19} /><span>{label}</span>
          </NavLink>
        ))}
      </nav>
      <div className="sidebar-bottom">
        <ShieldCheck size={19} />
        <span>{DEMO_MODE ? 'Demo workspace' : 'Local workspace'}<small>Human review required</small></span>
      </div>
    </aside>
  )
}
