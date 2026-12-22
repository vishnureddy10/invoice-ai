import { useCallback, useEffect, useState } from 'react'
import { getInvoices } from '../api/invoiceApi'
import { apiError } from '../api/axiosClient'
import { sortNewest } from './formatters'

export default function useInvoices() {
  const [invoices, setInvoices] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [revision, setRevision] = useState(0)
  const refresh = useCallback(() => setRevision(v => v + 1), [])
  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    getInvoices().then(data => {
      if (active) setInvoices(sortNewest(data))
    }).catch(err => {
      if (active) { setError(apiError(err)); setInvoices([]) }
    }).finally(() => { if (active) setLoading(false) })
    return () => { active = false }
  }, [revision])
  return { invoices, loading, error, refresh }
}
