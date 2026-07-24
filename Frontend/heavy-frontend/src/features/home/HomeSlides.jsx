import { useEffect, useMemo, useState } from 'react'
import * as assert from "assert";
import trainer from "../../assets/trainer.png";
import event from "../../assets/event.png";
import trainingPlan from "../../assets/trainingPlan.png";

function HomeSlides({ t, isLogged, onPrimary, onSecondary }) {
  const slides = useMemo(
    () => [
      {
        id: 'intro',
        themeClass: 'hero-fire',
        kicker: 'Heavy Train',
        title: t.heroTitle,
        subtitle: t.heroSubtitle,
        buttonPrimary: t.heroPrimary,
        buttonSecondary: t.heroSecondary,
        image: trainer,
      },
      {
        id: 'products',
        themeClass: 'hero-products',
        kicker: t.heroSlideProductsKicker,
        title: t.heroSlideProductsTitle,
        subtitle: t.heroSlideProductsSubtitle,
        buttonPrimary: t.findProducts,
        buttonSecondary: t.heroSecondary,
        image: trainingPlan,
      },
      {
        id: 'events',
        themeClass: 'hero-events',
        kicker: t.heroSlideEventsKicker,
        title: t.heroSlideEventsTitle,
        subtitle: t.heroSlideEventsSubtitle,
        buttonPrimary: t.gotoEvents,
        buttonSecondary: t.heroSecondary,
        image: event,
      },
    ],
    [t]
  )
  const [activeSlide, setActiveSlide] = useState(0)

  useEffect(() => {
    const intervalId = window.setInterval(() => {
      setActiveSlide((prev) => (prev + 1) % slides.length)
    }, 5000)
    return () => window.clearInterval(intervalId)
  }, [slides.length])

  const currentSlide = slides[activeSlide]

  return (
    <section id="start" className={`app-section hero-section ${currentSlide.themeClass}`} data-header-theme="pink">
      <div className="hero-inner">
        <div className="hero-content">
          <p className="hero-kicker">{currentSlide.kicker}</p>
          <h1>{currentSlide.title}</h1>
          <p>{currentSlide.subtitle}</p>
          <div className="hero-actions">
            <button type="button" onClick={onPrimary}>{currentSlide.buttonPrimary}</button>
            {!isLogged && (
              <button type="button" className="secondary-button" onClick={onSecondary}>
                {currentSlide.buttonSecondary}
              </button>
            )}
          </div>
          <div className="hero-dots" aria-label="Hero slider">
            {slides.map((slide, index) => (
              <button
                key={slide.id}
                type="button"
                className={index === activeSlide ? 'active' : ''}
                onClick={() => setActiveSlide(index)}
                aria-label={`Slide ${index + 1}`}
              />
            ))}
          </div>
        </div>

        {currentSlide.image && (
            <div className="hero-image">
              <img src={currentSlide.image} alt="" />
            </div>
        )}

      </div>
    </section>
  )
}

export default HomeSlides
