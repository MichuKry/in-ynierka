import { pln } from '../utils/format'

export default function PriceSummary({ quote, loading, error }) {
  return (
    <section className="card price-card" aria-live="polite">
      <h3 className="card-title">Cena na żywo</h3>
      {error && <p className="field-error">{error}</p>}
      {!quote && !error && <p className="muted">Uzupełnij wymiary, model i skrzynkę, żeby zobaczyć cenę.</p>}
      {quote && (
        <>
          <dl className="price-lines">
            <div><dt>Powierzchnia obliczeniowa</dt><dd>{quote.area.toFixed(2).replace('.', ',')} m²</dd></div>
            <div><dt>Ciężar pancerza</dt><dd>≈ {quote.weightKg.toFixed(1).replace('.', ',')} kg</dd></div>
            {quote.lines?.map((l) => (
              <div key={l.label} className="price-line-strong"><dt>{l.label}</dt><dd>{pln(l.amount)}</dd></div>
            ))}
          </dl>
          <div className={`price-total ${loading ? 'is-loading' : ''}`}>
            <span>Pozycja netto</span>
            <strong>{pln(quote.totalPrice)}</strong>
          </div>
        </>
      )}
    </section>
  )
}
