const DEFAULT_BOXES = [137, 165, 180, 205]

const COLOUR_LABELS = {
  STANDARD: { name: 'Standard', preview: 'STANDARD' },
  OKLEINA: { name: 'Drewnopodobny', preview: 'DREWNOPODOBNY' },
  'NIESTANDARD RAL': { name: 'Inny', preview: 'NIESTANDARDOWY' },
}

const PRODUCERS = ['Came', 'Simu', 'Selve', 'Somfy']

const num = (v) => Number(v ?? 0)

function modelCode(name) {
  const m = /^([A-Z]{2})\b/.exec(name)
  return m ? m[1] : name.slice(0, 5)
}

function boxesFor(item) {
  if (!item.boxHeightMm) return DEFAULT_BOXES
  return [...new Set([...DEFAULT_BOXES, item.boxHeightMm])].sort((a, b) => a - b)
}

export function fromBackendPricelist(items) {
  const by = (cat) => items.filter((i) => i.category === cat)

  const modele = by('modele').map((i) => ({
    id: i.id,
    code: modelCode(i.name),
    name: i.name,
    note: i.description,
    pricePa39: num(i.pa39Price),
    pricePa43: num(i.pa43Price),
    priceType: i.priceType,
    boxes: boxesFor(i),
    defaultBox: i.boxHeightMm,
    raw: i,
  }))

  const kolory = by('kolory_ceny').map((i) => ({
    id: i.id,
    name: COLOUR_LABELS[i.colorGroup]?.name ?? i.name,
    group: COLOUR_LABELS[i.colorGroup]?.preview ?? 'STANDARD',
    pricePa39: num(i.pa39Price),
    pricePa43: num(i.pa43Price),
    priceType: i.priceType,
    note: i.description,
    raw: i,
  }))

  const silniki = by('silniki')
    .filter((i) => num(i.torqueNm) > 0)
    .map((i) => ({
      id: i.id,
      producer: PRODUCERS.find((p) => i.name.toLowerCase().includes(p.toLowerCase())) ?? 'Standard',
      name: i.name,
      nm: num(i.torqueNm),
      price: num(i.pa39Price),
      raw: i,
    }))

  const piloty = by('automatyka').map((i) => ({
    id: i.id,
    producer: null,
    name: i.name,
    price: num(i.pa39Price),
    raw: i,
  }))

  const doplaty = by('doplaty').map((i) => ({
    id: i.id,
    group: 'Dodatki',
    name: i.name,
    price: num(i.pa39Price),
    pricePa43: num(i.pa43Price),
    priceType: i.priceType,
    qty: i.priceType === 'szt' && /wieszak/i.test(i.name),
    raw: i,
  }))

  return { modele, kolory, silniki, piloty, doplaty, source: 'backend' }
}

export function isUsablePricelist(list) {
  return list.modele.length > 0 && list.kolory.length > 0 && list.modele.every((m) => m.pricePa39 > 0)
}

function addonPayload(entry, qty, profile, kind) {
  const r = entry.raw
  return {
    addonKind: kind,
    name: r.name,
    unitPrice: profile === 'PA43' && num(r.pa43Price) > 0 ? num(r.pa43Price) : num(r.pa39Price),
    priceType: r.priceType,
    quantity: Math.max(1, qty || 1),
  }
}

export function toOfferItem(pricelist, req) {
  const find = (list, id) => pricelist[list].find((x) => x.id === id)
  const motor = find('silniki', req.motorId)
  const remote = find('piloty', req.remoteId)

  return {
    positionIndex: 1,
    model: find('modele', req.modelId)?.raw,
    boxHeightMm: req.boxMm,
    widthMm: req.widthMm,
    heightWithBoxMm: req.heightMm,
    count: req.count,
    colourType: find('kolory', req.colourId)?.raw,
    profile: req.profile,
    profileLocked: !!req.profileLocked,
    motor: motor?.raw ?? null,
    addons: (req.addons ?? [])
      .map((a) => ({ entry: find('doplaty', a.id), qty: a.qty }))
      .filter((a) => a.entry)
      .map((a) => addonPayload(a.entry, a.qty, req.profile, 'doplata')),
    extras: remote ? [addonPayload(remote, 1, req.profile, 'automatyka')] : [],
  }
}

export function fromOfferItem(item, req) {
  const realArea = (req.widthMm / 1000) * (req.heightMm / 1000)
  return {
    unitPrice: num(item.unitPriceNet),
    totalPrice: num(item.itemTotalNet),
    area: Math.max(realArea, 1.5),
    weightKg: Math.round(num(item.weightKg) * 100) / 100,
    suggestedMotorNm: item.suggestedMotorNm,
    minAreaApplied: !!item.minAreaApplied,
    profile: item.profile,
    lines: [],
  }
}
