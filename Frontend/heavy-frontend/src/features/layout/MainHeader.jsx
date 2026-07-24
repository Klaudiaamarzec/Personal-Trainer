import { useEffect, useRef } from 'react'
import polandFlag from '../../assets/poland.png'
import greatBritainFlag from '../../assets/greatBritian.jpg'
import germanyFlag from '../../assets/germany.jpg'

const languages = [
  { code: 'pl', label: 'PL', flagSrc: polandFlag, flagAlt: 'Polska' },
  { code: 'en', label: 'EN', flagSrc: greatBritainFlag, flagAlt: 'Wielka Brytania' },
  { code: 'de', label: 'DE', flagSrc: germanyFlag, flagAlt: 'Niemcy' },
]

function SearchIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="11" cy="11" r="7" fill="none" stroke="currentColor" strokeWidth="2" />
      <line x1="16.65" y1="16.65" x2="21" y2="21" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
    </svg>
  )
}

function ProfileIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <circle cx="12" cy="8" r="3.6" fill="none" stroke="currentColor" strokeWidth="2" />
      <path d="M4.5 20a7.5 7.5 0 0 1 15 0" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
    </svg>
  )
}

function BagIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <rect x="3.5" y="7.5" width="17" height="13" rx="1.8" fill="none" stroke="currentColor" strokeWidth="2" />
      <path d="M8.5 9V7a3.5 3.5 0 0 1 7 0v2" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
    </svg>
  )
}

function MainHeader({
  theme,
  isLogged,
  language,
  onLanguageChange,
  onNavigateSection,
  onSelectProductCategory,
  onGoHome,
  onGoAccount,
  onGoLogin,
  onGoRegister,
  onLogout,
  t,
}) {
  const productsMenuRef = useRef(null)
  const langMenuRef = useRef(null)
  const accountMenuRef = useRef(null)
  const currentLanguage = languages.find((item) => item.code === language) || languages[0]
  const productCategories = [
    t.all,
    t.personalCoaching,
    t.trainingPlan,
    t.ebook,
    t.mealPlan,
    t.customMeal,
  ]

  useEffect(() => {
    const closeAllMenus = () => {
      if (productsMenuRef.current?.open) productsMenuRef.current.removeAttribute('open')
      if (langMenuRef.current?.open) langMenuRef.current.removeAttribute('open')
      if (accountMenuRef.current?.open) accountMenuRef.current.removeAttribute('open')
    }

    const onPointerDown = (event) => {
      const target = event.target
      if (
        productsMenuRef.current?.open &&
        target instanceof Node &&
        !productsMenuRef.current.contains(target)
      ) {
        productsMenuRef.current.removeAttribute('open')
      }
      if (
        langMenuRef.current?.open &&
        target instanceof Node &&
        !langMenuRef.current.contains(target)
      ) {
        langMenuRef.current.removeAttribute('open')
      }
      if (
        accountMenuRef.current?.open &&
        target instanceof Node &&
        !accountMenuRef.current.contains(target)
      ) {
        accountMenuRef.current.removeAttribute('open')
      }
    }

    const onEscape = (event) => {
      if (event.key === 'Escape') closeAllMenus()
    }

    document.addEventListener('mousedown', onPointerDown)
    document.addEventListener('touchstart', onPointerDown)
    document.addEventListener('keydown', onEscape)
    return () => {
      document.removeEventListener('mousedown', onPointerDown)
      document.removeEventListener('touchstart', onPointerDown)
      document.removeEventListener('keydown', onEscape)
    }
  }, [])

  const closeAllMenus = () => {
    if (productsMenuRef.current?.open) productsMenuRef.current.removeAttribute('open')
    if (langMenuRef.current?.open) langMenuRef.current.removeAttribute('open')
    if (accountMenuRef.current?.open) accountMenuRef.current.removeAttribute('open')
  }

  return (
    <header className={`main-header theme-${theme}`}>
      <div className="header-inner">
        <button type="button" className="logo-button" onClick={onGoHome}>
          <span className="logo-mark">HT</span>
          <span>HeavyTrain</span>
        </button>

        <nav className="section-nav">
          <button type="button" onClick={() => onNavigateSection('search')}>{t.navSearch}</button>
          <details className="nav-submenu" ref={productsMenuRef}>
            <summary>
              <span>{t.navProducts}</span>
              <span className="submenu-arrow">▾</span>
            </summary>
            <div className="nav-submenu-content">
              {productCategories.map((category) => (
                <button
                  key={category}
                  type="button"
                  onClick={() => {
                    if (typeof onSelectProductCategory === 'function') onSelectProductCategory(category)
                    onNavigateSection('products')
                    closeAllMenus()
                  }}
                >
                  {category}
                </button>
              ))}
            </div>
          </details>
          <button type="button" onClick={() => onNavigateSection('events')}>{t.navEvents}</button>
          <button type="button" onClick={() => onNavigateSection('chat')}>{t.navChat}</button>
          <button type="button" onClick={() => onNavigateSection('map')}>{t.navMap}</button>
        </nav>

        <div className="header-actions functional-menu">
          <details className="lang-menu" ref={langMenuRef}>
            <summary aria-label={t.language}>
              <img className="lang-flag" src={currentLanguage.flagSrc} alt={currentLanguage.flagAlt} />
              <span className="lang-code">{currentLanguage.label}</span>
              <span className="menu-arrow">▾</span>
            </summary>
            <div className="lang-menu-content">
              {languages.map((item) => (
                <button
                  key={item.code}
                  type="button"
                  className={item.code === language ? 'active' : ''}
                  onClick={() => {
                    onLanguageChange(item.code)
                    closeAllMenus()
                  }}
                >
                  <img className="lang-flag" src={item.flagSrc} alt={item.flagAlt} />
                  <span>{item.label}</span>
                </button>
              ))}
            </div>
          </details>

          <button type="button" className="icon-button" onClick={() => onNavigateSection('search')} aria-label={t.navSearch}>
            <SearchIcon />
          </button>

          <details className="account-menu" ref={accountMenuRef}>
            <summary aria-label={t.account}>
              <ProfileIcon />
            </summary>
            <div className="account-menu-content">
              {!isLogged && (
                <>
                  <button type="button" onClick={() => { onGoLogin(); closeAllMenus() }}>{t.login}</button>
                  <button type="button" onClick={() => { onGoRegister(); closeAllMenus() }}>{t.register}</button>
                </>
              )}
              {isLogged && (
                <>
                  <button type="button" onClick={() => { onGoAccount(); closeAllMenus() }}>{t.account}</button>
                  <button type="button" onClick={() => { onGoAccount(); closeAllMenus() }}>{t.orders}</button>
                  <button type="button" onClick={() => { onLogout(); closeAllMenus() }}>{t.logout}</button>
                </>
              )}
            </div>
          </details>

          <button type="button" className="icon-button bag-button" onClick={isLogged ? onGoAccount : onGoLogin} aria-label="Cart">
            <BagIcon />
            <span className="bag-badge">0</span>
          </button>
        </div>
      </div>
    </header>
  )
}

export default MainHeader
