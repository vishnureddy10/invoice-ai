import { statusLabel } from '../utils/formatters'

const styles = {
  UPLOADED: 'neutral', DOCUMENT_PROCESSING: 'blue', DOCUMENT_PROCESSED: 'blue',
  PROCESSING: 'blue', EXTRACTED: 'teal', READY_FOR_APPROVAL: 'teal', NEEDS_REVIEW: 'amber',
  POTENTIAL_DUPLICATE: 'amber', FAILED: 'red', APPROVED: 'teal', REJECTED: 'red',
}

export default function StatusBadge({ status }) {
  return <span className={'status-badge ' + (styles[status] || 'neutral')} title={status || 'UNKNOWN'}>
    <span className="status-dot" aria-hidden="true" />{statusLabel(status)}
  </span>
}
