import { useEffect, useState } from 'react'
import BlindForm from './components/BlindForm'
import { getPricelist } from './api/client'
import { useTheme } from './hooks/useTheme'

function Logo() {
  return (
    <span className="brand-logo" aria-hidden="true">
      <svg width="18" height="18" viewBox="0 0 18 18">
        <circle cx="9" cy="4" r="3" fill="#fde68a" />
        <rect x="2" y="8.5" width="14" height="2" rx="1" fill="#fff" />
        <rect x="2" y="12" width="14" height="2" rx="1" fill="#fff" />
        <rect x="2" y="15.5" width="14" height="2" rx="1" fill="#fff" />
      </svg>
    </span>
  )
}

export default function App() {
  const [theme, setTheme] = useTheme()
  const [pricelist, setPricelist] = useState(null)
  const [error, setError] = useState('')
  const [items, setItems] = useState([])

  useEffect(() => {
    getPricelist().then(setPricelist).catch(() => setError('Nie udało się pobrać cennika'))
  }, [])

  return (
    <>
      <header className="topbar">
        <div className="brand"><Logo />Wycena rolet</div>
        <nav className="topnav">
          <a href="#" className="is-active">Wyceny</a>
          <a href="#">Klienci</a>
          <a href="#">Cennik</a>
        </nav>
        <div className="theme-switch" role="group" aria-label="Motyw">
          <button type="button" className={theme === 'light' ? 'is-active' : ''} onClick={() => setTheme('light')}>
            ☀<span> Jasny</span>
          </button>
          <button type="button" className={theme === 'dark' ? 'is-active' : ''} onClick={() => setTheme('dark')}>
            ☾<span> Ciemny</span>
          </button>
        </div>
      </header>

      <main className="page">
        {error && <p>{error}</p>}
        {!error && !pricelist && <p>Ładowanie cennika…</p>}
        {pricelist && (
          <BlindForm pricelist={pricelist} onAdd={(item) => setItems((prev) => [...prev, item])} />
        )}
        {items.length > 0 && (
          <details style={{ marginTop: 24 }}>
            <summary>Dodane pozycje ({items.length}) – podgląd danych dla tabeli wyceny</summary>
            <pre>{JSON.stringify(items, null, 2)}</pre>
          </details>
        )}
      </main>
    </>
  )
}
