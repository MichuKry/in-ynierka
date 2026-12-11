import { Card, Chips, Counter, Notice, RadioCard, Segmented } from '../ui'

function colourHint(kolory, profile) {
  return kolory
    .filter((k) => (profile === 'PA43' ? k.pricePa43 : k.pricePa39) > 0)
    .map((k) => {
      const p = profile === 'PA43' ? k.pricePa43 : k.pricePa39
      return `${k.name}: +${p}${k.priceType === '%' ? '% (min. 100 zł)' : ' zł/m²'}`
    })
    .join('. ')
}

export default function StepDimensions({ form, errors, touched, pricelist, onChange, onModelChange, onProfileChange, onBlur }) {
  const model = pricelist.modele.find((m) => m.id === form.modelId)
  const w = Number(form.widthMm)
  const h = Number(form.heightMm)
  const area = w && h ? (w / 1000) * (h / 1000) : 0
  const err = (f) => touched[f] && errors[f] && <span className="field-error">{errors[f]}</span>

  return (
    <>
      <Card title="Wymiary z pomiaru">
        <div className="dims">
          <label className="field">
            <span className="field-label">Szerokość [mm]</span>
            <input className="input-lg" type="number" inputMode="numeric" value={form.widthMm}
              onChange={(e) => onChange('widthMm', e.target.value)} onBlur={() => onBlur('widthMm')} placeholder="np. 1200" />
            {err('widthMm')}
          </label>
          <label className="field">
            <span className="field-label">Wysokość [mm]</span>
            <input className="input-lg" type="number" inputMode="numeric" value={form.heightMm}
              onChange={(e) => onChange('heightMm', e.target.value)} onBlur={() => onBlur('heightMm')} placeholder="np. 1500" />
            {err('heightMm')}
          </label>
          <div className="field">
            <span className="field-label">Ilość sztuk</span>
            <Counter value={form.count} onChange={(v) => onChange('count', v)} label="Ilość sztuk" />
          </div>
        </div>
        {area > 0 && (
          <Notice>
            Powierzchnia {area.toFixed(2).replace('.', ',')} m². Minimalna powierzchnia obliczeniowa wynosi 1,50 m²,
            mniejsze rolety liczymy jak 1,50 m².
          </Notice>
        )}
      </Card>

      <Card title="Model rolety">
        <div className="grid-2">
          {pricelist.modele.map((m) => (
            <RadioCard key={m.id} checked={form.modelId === m.id} onSelect={() => onModelChange(m.id)}
              title={m.name} subtitle={m.note} price={`${form.profile === 'PA43' ? m.pricePa43 : m.pricePa39} zł/m²`} />
          ))}
        </div>
        {err('modelId')}
        {model && (
          <div className="sub-block">
            <span className="field-label">Skrzynka [mm]</span>
            <Chips label="Skrzynka" value={Number(form.boxMm)}
              options={model.boxes.map((b) => ({ value: b, label: String(b) }))}
              onChange={(v) => onChange('boxMm', v)} />
            {err('boxMm')}
          </div>
        )}
      </Card>

      <Card>
        <div className="grid-2 grid-gap-lg">
          <div>
            <h3 className="card-title">Profil</h3>
            <Segmented label="Profil" value={form.profile} onChange={onProfileChange}
              options={[{ value: 'PA39', label: 'PA39' }, { value: 'PA43', label: 'PA43' }]} />
            {errors.profile && <span className="field-error">{errors.profile}</span>}
          </div>
          <div>
            <h3 className="card-title">Kolor</h3>
            <Segmented label="Kolor" value={form.colourId} onChange={(v) => onChange('colourId', v)}
              options={pricelist.kolory.map((k) => ({ value: k.id, label: k.name }))} />
            <p className="hint">{colourHint(pricelist.kolory, form.profile)}</p>
          </div>
        </div>
      </Card>
    </>
  )
}
