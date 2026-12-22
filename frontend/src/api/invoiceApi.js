import axiosClient from './axiosClient.js'
import { demoApi } from '../data/mockInvoices.js'

export const DEMO_MODE = (import.meta.env.VITE_API_MODE || 'demo') !== 'live'
const invoicePath = id => '/invoices/' + encodeURIComponent(id)

export async function getInvoices() {
  if (DEMO_MODE) return demoApi.list()
  const { data } = await axiosClient.get('/invoices')
  if (Array.isArray(data)) return data
  if (Array.isArray(data?.content)) {
    if (Number(data.totalElements) > data.content.length) {
      throw new Error('The list endpoint is paginated. Return the full list for this MVP or add a summary API before displaying aggregate counts.')
    }
    return data.content
  }
  throw new Error('Unexpected invoice list response. Expected an array of invoice summaries.')
}

export async function getInvoice(id) {
  if (DEMO_MODE) return demoApi.get(id)
  const { data } = await axiosClient.get(invoicePath(id))
  if (!data || typeof data !== 'object' || Array.isArray(data) || (data.id == null && data.invoiceId == null) || typeof data.status !== 'string') {
    throw new Error('Unexpected invoice detail response.')
  }
  return data
}

export async function uploadInvoice(file, onProgress) {
  if (DEMO_MODE) return demoApi.upload(file, onProgress)
  const body = new FormData()
  body.append('file', file)
  const { data } = await axiosClient.post('/invoices/upload', body, {
    // Do not manually set Content-Type: browser adds the multipart boundary.
    onUploadProgress: event => {
      if (event.total) onProgress?.(Math.min(100, Math.round(event.loaded * 100 / event.total)))
    },
  })
  return data
}

export async function getInvoiceFile(id) {
  if (DEMO_MODE) return demoApi.file(id)
  const { data } = await axiosClient.get(invoicePath(id) + '/file', { responseType: 'blob' })
  return data
}

export async function updateValidationIssue(invoiceId, issueId, resolved) {
  if (DEMO_MODE) return demoApi.updateIssue(invoiceId, issueId, resolved)
  const { data } = await axiosClient.patch(invoicePath(invoiceId) + '/issues/' + encodeURIComponent(issueId), { resolved })
  return data
}
export async function correctInvoice(id, payload) {

    if (DEMO_MODE) {
        throw new Error("Corrections require live mode.");
    }

    const { data } = await axiosClient.put(

        invoicePath(id) + "/correction",
        payload
    );

    return data;
}

export async function approveInvoice(id, payload) {

    if (DEMO_MODE) {
        throw new Error("Approval requires live mode.");
    }

    const { data } = await axiosClient.post(

        invoicePath(id) + "/approve",
        payload
    );

    return data;
}

export async function rejectInvoice(id, payload) {

    if (DEMO_MODE) {
        throw new Error("Rejection requires live mode.");
    }

    const { data } = await axiosClient.post(

        invoicePath(id) + "/reject",
        payload
    );

    return data;
}
