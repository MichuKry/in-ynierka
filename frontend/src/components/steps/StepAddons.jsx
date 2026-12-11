import { Card, Counter } from '../ui'

const UNIT = { mbW: 'zł/mb', mbS: 'zł/mb', m2: 'zł/m²', szt: 'zł/szt.', kpl: 'zł/kpl' }

function priceLabel(d, profile) {
  if (d.priceType === '%') return `${d.price}% (min. 100 zł)`
  const price = profile === 'PA43' && d.pricePa43 ? d.pricePa43 : d.price
  return `${price} ${UNIT[d.priceType]}`
}

export default function StepAddons({ form, pricelist, onToggle, onQty }) {
  const groups = [...new Set(pricelist.doplaty.map((d) => d.group))]

  return (
    <div className="addon-grid">
      {groups.map((g) => (
        <Card key={g} title={g} className="card-compact">
          <ul className="check-list">
            {pricelist.doplaty.filter((d) => d.group === g).map((d) => {
              const selected = form.addons.find((a) => a.id === d.id)
              return (
                <li key={d.id}>
                  <label className="check-row">
                    <input type="checkbox" checked={!!selected} onChange={() => onToggle(d)} />
                    <span>{d.priceType === 'm2' && d.pricePa43 ? `${d.name} ${form.profile}` : d.name}</span>
                    <small>{priceLabel(d, form.profile)}</small>
                  </label>
                  {selected && d.qty && (
                    <div className="check-qty">
                      <Counter value={selected.qty} onChange={(v) => onQty(d.id, v)} label={`Ilość: ${d.name}`} />
                      <span className="hint">na roletę</span>
                    </div>
                  )}
                </li>
              )
            })}
          </ul>
        </Card>
      ))}
    </div>
  )
}
