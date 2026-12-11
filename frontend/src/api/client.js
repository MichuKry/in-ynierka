import { mockPricelist } from './mockPricelist'
import { mockCalculate } from './mockQuote'
import { fromBackendPricelist, fromOfferItem, isUsablePricelist, toOfferItem } from './normalize'

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api/v1'
const USE_MOCK = import.meta.env.VITE_USE_MOCK === 'true'

let pricelist = mockPricelist

export async function getPricelist() {
  if (USE_MOCK) return (pricelist = mockPricelist)
  try {
    const res = await fetch(`${API_URL}/pricelist`)
    if (!res.ok) throw new Error(`pricelist: ${res.status}`)
    const list = fromBackendPricelist(await res.json())
    if (!isUsablePricelist(list)) throw new Error('cennik bez cen')
    pricelist = list
  } catch (e) {
    console.warn('Backend niedostępny, używam cennika lokalnego:', e.message)
    pricelist = mockPricelist
  }
  return pricelist
}

export async function calculateQuote(req, signal) {
  if (USE_MOCK || pricelist.source !== 'backend') return mockCalculate(mockPricelist, req)

  const res = await fetch(`${API_URL}/quote/calculate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(toOfferItem(pricelist, req)),
    signal,
  })
  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? body?.error ?? `calculate: ${res.status}`)
  }
  return fromOfferItem(await res.json(), req)
}
