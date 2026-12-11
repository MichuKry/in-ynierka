const MIN_AREA = 1.5
const KG_PER_M2 = 3
const MOTOR_SIZES = [6, 10, 15, 20, 30]

const round2 = (x) => Math.round(x * 100) / 100

export function suggestMotorNm(weightKg) {
  const needed = weightKg * 0.5
  return MOTOR_SIZES.find((nm) => nm >= needed) ?? MOTOR_SIZES[MOTOR_SIZES.length - 1]
}

function addonPrice(addon, ctx) {
  const price = ctx.pa43 && addon.pricePa43 ? addon.pricePa43 : addon.price
  switch (addon.priceType) {
    case 'm2': return price * ctx.area
    case 'mbS': return price * ctx.widthM
    case 'mbW': return price * 2 * ctx.guideM
    case '%': return Math.max((ctx.base * price) / 100, 100)
    default: return price
  }
}

export function mockCalculate(pricelist, req) {
  const model = pricelist.modele.find((m) => m.id === req.modelId)
  const colour = pricelist.kolory.find((k) => k.id === req.colourId)
  const motor = pricelist.silniki.find((s) => s.id === req.motorId)
  const remote = pricelist.piloty.find((p) => p.id === req.remoteId)
  const pa43 = req.profile === 'PA43'
  const count = req.count

  const widthM = req.widthMm / 1000
  const heightM = req.heightMm / 1000
  const realArea = widthM * heightM
  const area = Math.max(realArea, MIN_AREA)
  const guideM = Math.max(req.heightMm - (req.boxMm || 0), 0) / 1000

  const base = area * ((pa43 ? model.pricePa43 : model.pricePa39) + (pa43 ? colour.pricePa43 : colour.pricePa39))
  const ctx = { area, widthM, guideM, base, pa43 }

  const lines = [{ label: `Pancerz (${count} × ${base.toFixed(2).replace(".", ",")} zł)`, amount: base * count }]

  let addonsTotal = 0
  for (const { id, qty } of req.addons ?? []) {
    const addon = pricelist.doplaty.find((d) => d.id === id)
    if (addon) addonsTotal += addonPrice(addon, ctx) * (qty || 1) * count
  }
  if (addonsTotal > 0) lines.push({ label: 'Dodatki', amount: addonsTotal })
  if (motor) lines.push({ label: `Silniki (${count} × ${motor.price} zł)`, amount: motor.price * count })
  if (remote) lines.push({ label: remote.name, amount: remote.price })

  const total = lines.reduce((s, l) => s + l.amount, 0)
  const weightKg = round2(realArea * KG_PER_M2)

  return {
    unitPrice: round2(total / count),
    totalPrice: round2(total),
    area: round2(area),
    weightKg,
    suggestedMotorNm: suggestMotorNm(weightKg),
    minAreaApplied: realArea < MIN_AREA,
    lines: lines.map((l) => ({ ...l, amount: round2(l.amount) })),
  }
}
