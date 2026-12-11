import { useState } from 'react'
import { Card, Chips, Notice, RadioCard, Segmented } from '../ui'

export default function StepAutomation({ form, errors, quote, pricelist, onChange }) {
  const producers = [...new Set(pricelist.silniki.map((s) => s.producer))]
  const current = pricelist.silniki.find((s) => s.id === form.motorId)
  const [producer, setProducer] = useState(current?.producer ?? producers[0])
  const suggested = quote?.suggestedMotorNm
  const [power, setPower] = useState('all')

  const fromProducer = pricelist.silniki.filter((s) => s.producer === producer)
  const powers = [...new Set(fromProducer.map((s) => s.nm))].sort((a, b) => a - b)
  const motors = fromProducer.filter((s) => power === 'all' || s.nm === power)
  const remotes = pricelist.piloty.filter((p) => !p.producer || p.producer === producer || producer === 'Simu' || producer === 'Selve')

  function pickProducer(p) {
    setProducer(p)
    setPower('all')
  }

  return (
    <div className="auto-grid">
      <Card title="Sterowanie">
        <Segmented label="Sterowanie" value={form.control}
          onChange={(v) => onChange('control', v)}
          options={[{ value: 'manual', label: 'Ręczne' }, { value: 'motor', label: 'Silnik' }]} />
        {form.control === 'motor' && suggested && (
          <Notice tone="warn">Sugerowana minimalna moc silnika: <b>{suggested} Nm</b> (ciężar pancerza ≈ {String(quote.weightKg).replace(".", ",")} kg).</Notice>
        )}
      </Card>

      {form.control === 'motor' && (
        <>
          <Card title={producers.length > 1 ? 'Producent' : 'Moc'}>
            {producers.length > 1 && (
              <>
                <Chips label="Producent" value={producer} onChange={pickProducer}
                  options={producers.map((p) => ({ value: p, label: p }))} />
                <h3 className="card-title card-title-sub">Moc</h3>
              </>
            )}
            <Chips label="Moc" value={power} onChange={setPower}
              options={[{ value: 'all', label: 'Wszystkie' }, ...powers.map((n) => ({ value: n, label: `${n} Nm` }))]} />
          </Card>

          <Card title={`Silnik (${form.count} szt.)`}>
            <div className="stack">
              {motors.map((m) => (
                <RadioCard key={m.id} checked={form.motorId === m.id} onSelect={() => onChange('motorId', m.id)}
                  title={m.name} price={`${m.price} zł`}
                  disabled={suggested && m.nm < suggested}
                  subtitle={suggested && m.nm < suggested ? 'za słaby do tej rolety' : undefined} />
              ))}
            </div>
            {errors.motorId && <span className="field-error">{errors.motorId}</span>}
          </Card>

          <Card title="Pilot i sterowanie">
            <div className="stack">
              <RadioCard checked={!form.remoteId} onSelect={() => onChange('remoteId', null)} title="Bez pilota" />
              {remotes.map((p) => (
                <RadioCard key={p.id} checked={form.remoteId === p.id} onSelect={() => onChange('remoteId', p.id)}
                  title={p.name} price={`${p.price} zł`} />
              ))}
            </div>
          </Card>
        </>
      )}
    </div>
  )
}
