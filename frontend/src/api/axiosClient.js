import axios from 'axios'

const axiosClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 180000, // The current Spring Boot upload workflow also invokes AI.
})

export function apiError(error) {
  const status = error?.response?.status
  const message = error?.response?.data?.message
  if (typeof message === 'string') return status ? `${status}: ${message}` : message
  if (status === 404) return '404: Resource or API endpoint not found. Check the Spring Boot controller.'
  if (status) return `Request failed (HTTP ${status}).`
  if (error?.code === 'ECONNABORTED') return 'Request timed out. Check the invoice list before uploading again.'
  return error?.message === 'Network Error'
    ? 'Cannot reach the backend. Check Spring Boot, the API URL and proxy.'
    : error?.message || 'Something went wrong.'
}

export default axiosClient
