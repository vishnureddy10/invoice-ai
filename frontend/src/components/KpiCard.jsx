export default function KpiCard({ title, value, icon: Icon, tone, note }) {
  return (
    <article className="kpi card">
      <span className={'kpi-icon ' + tone}><Icon size={21} /></span>
      <span className="kpi-label">{title}</span>
      <strong className="kpi-value">{value ?? '—'}</strong>
      <span className="muted small">{note}</span>
    </article>
  )
}
