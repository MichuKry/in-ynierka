import { useEffect, useMemo, useState } from 'react'
import { calculateQuote } from '../api/client'
import { useDebounce } from '../hooks/useDebounce'
import BlindPreview from './BlindPreview'
import PriceSummary from './PriceSummary'
import StepAddons from './steps/StepAddons'
import StepAutomation from './steps/StepAutomation'
import StepDimensions from './steps/StepDimensions'
import { needsPa43, validateAutomation, validateBlind, validateDimensions } from './validateBlind'
import { pln } from '../utils/format'
import './BlindForm.css'

const STEPS = ['Wymiary i model', 'Elementy i dodatki', 'Automatyka']

const emptyForm = {
  modelId: null,
  widthMm: '',
  heightMm: '',
  boxMm: null,
  profile: 'PA39',
  colourId: 1,
  addons: [],
  control: 'manual',
  motorId: null,
  remoteId: null,
  count: 1,
}

export default function BlindForm({ pricelist, onAdd, onCancel }) {
  const [form, setForm] = useState(emptyForm)
  const [step, setStep] = useState(0)
  const [touched, setTouched] = useState({})
  const [profileLocked, setProfileLocked] = useState(false)
  const [quote, setQuote] = useState(null)
  const [quoteError, setQuoteError] = useState('')
  const [loading, setLoading] = useState(false)

  const errors = validateBlind(form)
  const dimErrors = validateDimensions(form)
  const model = pricelist.modele.find((m) => m.id === form.modelId)
  const colour = pricelist.kolory.find((k) => k.id === form.colourId)

  const request = useMemo(() => ({
    modelId: form.modelId,
    widthMm: Number(form.widthMm),
    heightMm: Number(form.heightMm),
    boxMm: Number(form.boxMm),
    profile: form.profile,
    colourId: form.colourId,
    motorId: form.control === 'motor' ? form.motorId : null,
    remoteId: form.control === 'motor' ? form.remoteId : null,
    addons: form.addons,
    addonIds: form.addons.map((a) => a.id),
    count: Number(form.count),
    profileLocked,
  }), [form, profileLocked])
  const debouncedRequest = useDebounce(request, 350)
  const canQuote = Object.keys(validateDimensions(debouncedRequest)).length === 0

  useEffect(() => {
    if (!canQuote) return
    const controller = new AbortController()
    setLoading(true)
    setQuoteError('')
    calculateQuote(debouncedRequest, controller.signal)
      .then(setQuote)
      .catch((e) => {
        if (e.name !== 'AbortError') setQuoteError(`Nie udało się policzyć ceny: ${e.message}`)
      })
      .finally(() => setLoading(false))
    return () => controller.abort()
  }, [debouncedRequest, canQuote])

  const shownQuote = Object.keys(dimErrors).length === 0 ? quote : null

  function update(field, value) {
    setForm((f) => {
      const next = { ...f, [field]: value }
      const w = Number(next.widthMm)
      const h = Number(next.heightMm)
      if (!profileLocked && w && h && (field === 'widthMm' || field === 'heightMm')) {
        next.profile = needsPa43(w, h) ? 'PA43' : 'PA39'
      }
      return next
    })
  }

  function changeModel(id) {
    const m = pricelist.modele.find((x) => x.id === id)
    setForm((f) => ({ ...f, modelId: id, boxMm: m.boxes.includes(f.boxMm) ? f.boxMm : m.defaultBox ?? null }))
  }

  function changeProfile(p) {
    setProfileLocked(true)
    update('profile', p)
  }

  function toggleAddon(addon) {
    setForm((f) => ({
      ...f,
      addons: f.addons.some((a) => a.id === addon.id)
        ? f.addons.filter((a) => a.id !== addon.id)
        : [...f.addons, { id: addon.id, qty: addon.qty ? 2 : 1 }],
    }))
  }

  function setAddonQty(id, qty) {
    setForm((f) => ({ ...f, addons: f.addons.map((a) => (a.id === id ? { ...a, qty } : a)) }))
  }

  function blur(field) {
    setTouched((t) => ({ ...t, [field]: true }))
  }

  function next() {
    if (step === 0 && Object.keys(dimErrors).length > 0) {
      setTouched({ widthMm: true, heightMm: true, modelId: true, boxMm: true, count: true })
      return
    }
    if (step < STEPS.length - 1) {
      setStep(step + 1)
      window.scrollTo({ top: 0, behavior: 'smooth' })
      return
    }
    if (Object.keys(validateAutomation(form)).length > 0 || !shownQuote) return
    onAdd?.({
      ...request,
      modelName: model?.name,
      colourName: colour?.name,
      motorName: pricelist.silniki.find((s) => s.id === request.motorId)?.name,
      ...shownQuote,
    })
    setForm(emptyForm)
    setStep(0)
    setTouched({})
    setProfileLocked(false)
    setQuote(null)
  }

  function back() {
    if (step === 0) onCancel?.()
    else setStep(step - 1)
  }

  const summary = model && form.widthMm && form.heightMm
    ? `${model.code} · ${form.profile} · ${form.widthMm} × ${form.heightMm} mm`
    : null
  const nextLabel = step === 0 ? 'Dalej: elementy i dodatki' : step === 1 ? 'Dalej: automatyka' : 'Dodaj do wyceny'
  const blocked = step === 2 && (Object.keys(errors).length > 0 || !shownQuote)

  return (
    <div className="blind-form">
      <nav className="crumbs" aria-label="Ścieżka">Wyceny / Nowa wycena / Nowa roleta</nav>
      <div className="title-row">
        <h1>Nowa roleta</h1>
        {summary && step > 0 && <span className="pill">{summary}</span>}
      </div>

      <ol className="stepper">
        {STEPS.map((s, i) => (
          <li key={s} className={i < step ? 'is-done' : i === step ? 'is-current' : ''}>
            <button type="button" onClick={() => i < step && setStep(i)} disabled={i > step}>
              <span className="stepper-dot">{i < step ? '✓' : i + 1}</span>
              {s}
            </button>
          </li>
        ))}
      </ol>
      <div className="stepper-mobile">
        <div><span>Krok {step + 1} z 3</span><strong>{STEPS[step]}</strong></div>
        <div className="stepper-bars">{STEPS.map((s, i) => <i key={s} className={i <= step ? 'on' : ''} />)}</div>
      </div>

      <div className="layout">
        <div className="main">
          {step === 0 && (
            <StepDimensions form={form} errors={errors} touched={touched} pricelist={pricelist}
              onChange={update} onModelChange={changeModel} onProfileChange={changeProfile} onBlur={blur} />
          )}
          {step === 1 && <StepAddons form={form} pricelist={pricelist} onToggle={toggleAddon} onQty={setAddonQty} />}
          {step === 2 && <StepAutomation form={form} errors={errors} quote={shownQuote} pricelist={pricelist} onChange={update} />}
        </div>

        <aside className="side">
          <section className="card preview-card">
            <h3 className="card-title">Podgląd</h3>
            <div className="preview-box">
              <BlindPreview widthMm={form.widthMm} heightMm={form.heightMm} boxMm={form.boxMm}
                colourGroup={colour?.group} profile={form.profile} />
            </div>
          </section>
          <PriceSummary quote={shownQuote} loading={loading} error={quoteError} />
          <div className="side-actions">
            <button type="button" className="btn btn-primary" onClick={next} disabled={blocked}>{nextLabel}</button>
            <button type="button" className="btn btn-ghost" onClick={back}>{step === 0 ? 'Anuluj' : 'Wstecz'}</button>
          </div>
        </aside>
      </div>

      <div className="bottom-bar">
        <button type="button" className="btn-icon" onClick={back} aria-label={step === 0 ? 'Anuluj' : 'Wstecz'}>‹</button>
        <div>
          <span>Pozycja netto</span>
          <strong>{shownQuote ? pln(shownQuote.totalPrice) : '—'}</strong>
        </div>
        <button type="button" className="btn btn-primary" onClick={next} disabled={blocked}>
          {step === 2 ? 'Dodaj' : 'Dalej'}
        </button>
      </div>
    </div>
  )
}
