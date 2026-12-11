import { mockPricelist } from './mockPricelist'
import { mockCalculate } from './mockQuote'
import { normalizePricelist } from './normalize'

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8081/api'
const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

let pricelistCache = null

export async function getPricelist() {
  if (USE_MOCK) return (pricelistCache = mockPricelist)
  try {
    const res = await fetch(`${API_URL}/pricelist`)
    if (!res.ok) throw new Error(`pricelist: ${res.status}`)
    pricelistCache = normalizePricelist(await res.json())
  } catch (e) {
    console.warn('Backend niedostępny, cennik lokalny:', e.message)
    pricelistCache = mockPricelist
  }
  return pricelistCache
}

export async function calculateQuote(req, signal) {
  const local = () => mockCalculate(pricelistCache ?? mockPricelist, req)
  if (USE_MOCK) return local()
  try {
    const res = await fetch(`${API_URL}/quote/calculate`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(req),
      signal,
    })
    if (res.status === 404 || res.status === 405) return local()
    if (!res.ok) throw new Error(`calculate: ${res.status}`)
    return await res.json()
  } catch (e) {
    if (e.name === 'AbortError') throw e
    return local()
  }
}
