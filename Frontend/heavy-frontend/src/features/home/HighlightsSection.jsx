function HighlightsSection({ t }) {
  return (
    <section id="sections" className="app-section highlights-section" data-header-theme="light">
      <div className="content-wrap">
        <h2>{t.sectionTitle}</h2>
        <div className="highlights-grid">
          <article className="highlight-card">
            <h3>{t.sectionCard1Title}</h3>
            <p>{t.sectionCard1Text}</p>
          </article>
          <article className="highlight-card">
            <h3>{t.sectionCard2Title}</h3>
            <p>{t.sectionCard2Text}</p>
          </article>
          <article className="highlight-card">
            <h3>{t.sectionCard3Title}</h3>
            <p>{t.sectionCard3Text}</p>
          </article>
        </div>
      </div>
    </section>
  )
}

export default HighlightsSection
