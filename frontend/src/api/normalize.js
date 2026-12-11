import { mockPricelist } from './mockPricelist'

const pick = (obj, ...keys) => keys.map((k) => obj?.[k]).find((v) => v !== undefined && v !== null)

function normalizeModel(m) {
  const fallback = mockPricelist.modele.find((x) => x.id === m.id || x.code === m.code)
  return {
    ...fallback,
    ...m,
    code: pick(m, 'code') ?? fallback?.code ?? String(m.name ?? '').slice(0, 2),
    pricePa39: Number(pick(m, 'pricePa39', 'price_pa39', 'price') ?? fallback?.pricePa39 ?? 0),
    pricePa43: Number(pick(m, 'pricePa43', 'price_pa43', 'price') ?? fallback?.pricePa43 ?? 0),
    boxes: pick(m, 'boxes') ?? fallback?.boxes ?? [137, 165, 180, 205],
  }
}

function hasPrices(raw) {
  const models = raw?.modele ?? []
  return models.length > 0 && models.every((m) => Number(pick(m, 'pricePa39', 'price_pa39', 'price')) > 0)
}

export function normalizePricelist(raw) {
  const list = {
    modele: (raw?.modele ?? []).map(normalizeModel),
    kolory: raw?.kolory ?? [],
    silniki: raw?.silniki ?? [],
    piloty: raw?.piloty ?? [],
    doplaty: raw?.doplaty ?? [],
  }
  if (!hasPrices(raw)) {
    console.warn('Cennik z backendu jest niepełny (brak cen modeli) – używam cennika lokalnego')
    return mockPricelist
  }
  for (const key of ['kolory', 'silniki', 'piloty', 'doplaty']) {
    if (list[key].length === 0) list[key] = mockPricelist[key]
  }
  return list
}
