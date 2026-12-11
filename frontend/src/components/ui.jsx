export function Card({ title, children, className = '' }) {
  return (
    <section className={`card ${className}`}>
      {title && <h3 className="card-title">{title}</h3>}
      {children}
    </section>
  )
}

export function Segmented({ options, value, onChange, label }) {
  return (
    <div className="segmented" role="radiogroup" aria-label={label}>
      {options.map((o) => (
        <button
          key={o.value}
          type="button"
          role="radio"
          aria-checked={value === o.value}
          className={value === o.value ? 'is-active' : ''}
          onClick={() => onChange(o.value)}
        >
          {o.label}
        </button>
      ))}
    </div>
  )
}

export function Chips({ options, value, onChange, label }) {
  return (
    <div className="chips" role="radiogroup" aria-label={label}>
      {options.map((o) => (
        <button
          key={o.value}
          type="button"
          role="radio"
          aria-checked={value === o.value}
          className={`chip ${value === o.value ? 'is-active' : ''}`}
          onClick={() => onChange(o.value)}
        >
          {o.label}
        </button>
      ))}
    </div>
  )
}

export function Counter({ value, onChange, min = 1, max = 99, label }) {
  const n = Number(value) || min
  return (
    <div className="counter" aria-label={label}>
      <button type="button" onClick={() => onChange(Math.max(min, n - 1))} aria-label="Mniej" disabled={n <= min}>−</button>
      <span>{n}</span>
      <button type="button" onClick={() => onChange(Math.min(max, n + 1))} aria-label="Więcej">+</button>
    </div>
  )
}

export function RadioCard({ checked, onSelect, title, subtitle, price, disabled }) {
  return (
    <label className={`radio-card ${checked ? 'is-checked' : ''} ${disabled ? 'is-dim' : ''}`}>
      <input type="radio" checked={checked} onChange={onSelect} />
      <span className="radio-card-text">
        <strong>{title}</strong>
        {subtitle && <small>{subtitle}</small>}
      </span>
      {price && <span className="radio-card-price">{price}</span>}
    </label>
  )
}

export function Notice({ tone = 'info', children }) {
  return <div className={`notice notice-${tone}`}>{children}</div>
}

