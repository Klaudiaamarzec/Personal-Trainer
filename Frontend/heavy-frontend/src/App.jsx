import { useEffect, useMemo, useState } from 'react'
import LoginSection from './features/auth/LoginSection'
import RegisterSection from './features/auth/RegisterSection'
import SecuritySection from './features/account/SecuritySection'
import ProfileAccountSection from './features/account/ProfileAccountSection'
import PublicSearchSection from './features/search/PublicSearchSection'
import MainHeader from './features/layout/MainHeader'
import HomeSlides from './features/home/HomeSlides.jsx'
import HighlightsSection from './features/home/HighlightsSection'
import {
  emptyLogin,
  emptyPasswordChange,
  emptyProfileUpdate,
  emptyRegister,
  emptySearchFilters,
  roleLabels,
} from './shared/profileDefaults'
import { i18n } from './shared/i18n'
import './App.css'

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

function App() {
  const [page, setPage] = useState('home')
  const [language, setLanguage] = useState('pl')
  const [headerTheme, setHeaderTheme] = useState('dark')
  const [showPasswordForm, setShowPasswordForm] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [auth, setAuth] = useState(null)
  const [myProfile, setMyProfile] = useState(null)
  const [publicProfiles, setPublicProfiles] = useState([])
  const [selectedPublicProfile, setSelectedPublicProfile] = useState(null)
  const [searchFilters, setSearchFilters] = useState(emptySearchFilters)
  const [registerForm, setResgisterForm] = useState(emptyRegister)
  const [loginForm, setLoginForm] = useState(emptyLogin)
  const [updateForm, setUpdateForm] = useState(emptyProfileUpdate)
  const [passwordForm, setPasswordForm] = useState(emptyPasswordChange)

  const t = i18n[language]
  const isLogged = Boolean(auth?.sessionToken && myProfile?.userId)
  const canShowTrainerFields = useMemo(() => registerForm.role === 'TRAINER', [registerForm.role])
  const canShowFacilityFields = useMemo(() => registerForm.role === 'SPORTS_FACILITY', [registerForm.role])
  const hasValue = (value) => value !== null && value !== undefined && (typeof value !== 'string' || value.trim() !== '')
  const translateRole = (role) => roleLabels[role] || role

  const clearMessages = () => {
    setError('')
    setSuccess('')
  }

  const parseError = async (response) => {
    try {
      const data = await response.json()
      if (data?.validationErrors) {
        return Object.entries(data.validationErrors)
          .map(([field, message]) => `${field}: ${message}`)
          .join(' | ')
      }
      return data?.message || 'Request failed.'
    } catch {
      return 'Request failed.'
    }
  }

  const request = async (path, options = {}) => {
    try {
      const response = await fetch(`${API_URL}${path}`, {
        headers: { 'Content-Type': 'application/json' },
        ...options,
      })
      if (!response.ok) {
        throw new Error(await parseError(response))
      }
      if (response.status === 204) return null
      return response.json()
    } catch (err) {
      if (err instanceof TypeError) {
        throw new Error('Nie można połączyć się z backendem. Sprawdź czy backend działa na porcie 8080 oraz czy CORS jest włączony.')
      }
      throw err
    }
  }

  const preloadUpdateForm = (profileData) => {
    setUpdateForm({
      ...emptyProfileUpdate,
      email: profileData?.email ?? '',
      phoneNumber: profileData?.phoneNumber ?? '',
      firstName: profileData?.firstName ?? '',
      lastName: profileData?.lastName ?? '',
      city: profileData?.city ?? '',
      country: profileData?.country ?? '',
      bio: profileData?.bio ?? '',
      experience: profileData?.experience ?? '',
      hasCertificate: Boolean(profileData?.hasCertificate),
      facilityName: profileData?.facilityName ?? '',
      facilityDescription: profileData?.facilityDescription ?? '',
      facilityWebsite: profileData?.facilityWebsite ?? '',
    })
  }

  const onRegister = async (e) => {
    e.preventDefault()
    clearMessages()
    setLoading(true)
    try {
      const payload = {
        ...registerForm,
        experience: registerForm.experience === '' ? null : Number(registerForm.experience),
      }
      const data = await request('/api/profile/register', {
        method: 'POST',
        body: JSON.stringify(payload),
      })
      setAuth(data)
      setMyProfile(data.profile)
      preloadUpdateForm(data.profile)
      setPage('home')
      setSuccess('Konto utworzone i zalogowane.')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const onLogin = async (e) => {
    e.preventDefault()
    clearMessages()
    setLoading(true)
    try {
      const data = await request('/api/profile/login', {
        method: 'POST',
        body: JSON.stringify(loginForm),
      })
      setAuth(data)
      setMyProfile(data.profile)
      preloadUpdateForm(data.profile)
      setPage('home')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    setAuth(null)
    setMyProfile(null)
    setPublicProfiles([])
    setSelectedPublicProfile(null)
    setSearchFilters(emptySearchFilters)
    setPasswordForm(emptyPasswordChange)
    setShowPasswordForm(false)
    setPage('home')
    clearMessages()
  }

  const refreshMyProfile = async () => {
    if (!myProfile?.userId) return
    clearMessages()
    setLoading(true)
    try {
      const data = await request(`/api/profile/${myProfile.userId}`)
      setMyProfile(data)
      preloadUpdateForm(data)
      setSuccess('Mój profil został odświeżony.')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const onUpdateProfile = async (e) => {
    e.preventDefault()
    if (!myProfile?.userId) return
    clearMessages()
    setLoading(true)
    try {
      const payload = {
        ...updateForm,
        experience: updateForm.experience === '' ? null : Number(updateForm.experience),
      }
      const data = await request(`/api/profile/${myProfile.userId}`, {
        method: 'PATCH',
        body: JSON.stringify(payload),
      })
      setMyProfile(data)
      preloadUpdateForm(data)
      setSuccess('Profil zaktualizowany.')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const onChangePassword = async (e) => {
    e.preventDefault()
    if (!myProfile?.userId) return
    clearMessages()
    setLoading(true)
    try {
      await request(`/api/profile/${myProfile.userId}/password`, {
        method: 'PATCH',
        body: JSON.stringify(passwordForm),
      })
      setPasswordForm(emptyPasswordChange)
      setShowPasswordForm(false)
      setSuccess('Hasło zostało zmienione.')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const fetchAdvancedProfiles = async (e) => {
    e.preventDefault()
    clearMessages()
    setLoading(true)
    try {
      const roles = Object.entries(searchFilters.roles)
        .filter(([, checked]) => checked)
        .map(([role]) => role)

      const baseParams = new URLSearchParams()
      if (hasValue(searchFilters.search)) baseParams.set('search', searchFilters.search.trim())
      if (hasValue(searchFilters.country)) baseParams.set('country', searchFilters.country.trim())
      if (hasValue(searchFilters.city)) baseParams.set('city', searchFilters.city.trim())
      if (searchFilters.hasCertificate) baseParams.set('hasCertificate', 'true')
      if (hasValue(searchFilters.minExperience)) baseParams.set('minExperience', String(Number(searchFilters.minExperience)))
      if (hasValue(searchFilters.maxExperience)) baseParams.set('maxExperience', String(Number(searchFilters.maxExperience)))
      if (Number(searchFilters.minRating) > 0) baseParams.set('minRating', String(Number(searchFilters.minRating)))
      if (hasValue(searchFilters.facilityName)) baseParams.set('facilityName', searchFilters.facilityName.trim())
      baseParams.set('size', '50')

      const roleQueries = roles.length === 0 || roles.length === 3 ? [null] : roles
      const pages = await Promise.all(
        roleQueries.map(async (role) => {
          const params = new URLSearchParams(baseParams)
          if (role) params.set('role', role)
          return request(`/api/profile/search?${params.toString()}`)
        })
      )

      const merged = new Map()
      pages.forEach((pageResult) => {
        ;(pageResult?.content || []).forEach((profile) => {
          if (!merged.has(profile.userId)) {
            merged.set(profile.userId, profile)
          }
        })
      })

      const results = Array.from(merged.values())
      setPublicProfiles(results)
      setSelectedPublicProfile(results[0] ?? null)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const clearPublicSearch = () => {
    setSearchFilters(emptySearchFilters)
    setPublicProfiles([])
    setSelectedPublicProfile(null)
  }

  const navigateToSection = (id) => {
    if (page !== 'home') {
      setPage('home')
      requestAnimationFrame(() => {
        setTimeout(() => {
          const section = document.getElementById(id)
          if (section) section.scrollIntoView({ behavior: 'smooth', block: 'start' })
        }, 100)
      })
      return
    }
    const section = document.getElementById(id)
    if (section) section.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }

  useEffect(() => {
    if (page !== 'home') {
      setHeaderTheme('dark')
      return
    }

    const sections = document.querySelectorAll('.app-section')
    if (!sections.length) return

    const observer = new IntersectionObserver(
      (entries) => {
        const visible = entries
          .filter((entry) => entry.isIntersecting)
          .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0]
        if (!visible) return
        const nextTheme = visible.target.getAttribute('data-header-theme')
        if (nextTheme) setHeaderTheme(nextTheme)
      },
      { threshold: [0.35, 0.55, 0.75] }
    )

    sections.forEach((section) => observer.observe(section))
    return () => observer.disconnect()
  }, [page, isLogged])

  const renderMyAccount = () => {
    if (!myProfile?.role) {
      return (
        <article className="card">
          <h2>Mój profil</h2>
          <p className="hint">Brak danych konta. Zaloguj się ponownie.</p>
        </article>
      )
    }

    return (
      <ProfileAccountSection
        profile={myProfile}
        updateForm={updateForm}
        loading={loading}
        onRefresh={refreshMyProfile}
        onUpdateProfile={onUpdateProfile}
        setUpdateForm={setUpdateForm}
        roleLabel={translateRole(myProfile.role)}
      />
    )
  }

  return (
    <div className="page">
      <MainHeader
        theme={headerTheme}
        isLogged={isLogged}
        language={language}
        onLanguageChange={setLanguage}
        onNavigateSection={navigateToSection}
        onGoHome={() => setPage('home')}
        onGoAccount={() => setPage('account')}
        onGoLogin={() => setPage('login')}
        onGoRegister={() => setPage('register')}
        onLogout={logout}
        t={t}
      />

      <main className="main-content">
        {error && <div className="alert error">{error}</div>}
        {success && <div className="alert success">{success}</div>}

        {page === 'home' && (
          <>
            <HomeSlides
              t={t}
              isLogged={isLogged}
              onPrimary={() => navigateToSection('search')}
              onSecondary={() => setPage('register')}
            />
            <HighlightsSection t={t} />
            <section id="search" className="app-section search-section" data-header-theme="dark">
              <div className="content-wrap">
                <h2>{t.searchSectionTitle}</h2>
                {!isLogged && <p className="hint large">{t.searchLoginHint}</p>}
                {isLogged && (
                  <PublicSearchSection
                    searchFilters={searchFilters}
                    setSearchFilters={setSearchFilters}
                    onSearch={fetchAdvancedProfiles}
                    onClear={clearPublicSearch}
                    loading={loading}
                    publicProfiles={publicProfiles}
                    selectedPublicProfile={selectedPublicProfile}
                    onSelectProfile={setSelectedPublicProfile}
                    translateRole={translateRole}
                  />
                )}
              </div>
            </section>
          </>
        )}

        {page === 'login' && !isLogged && (
          <LoginSection
            loginForm={loginForm}
            setLoginForm={setLoginForm}
            onLogin={onLogin}
            loading={loading}
          />
        )}

        {page === 'register' && !isLogged && (
          <RegisterSection
            registerForm={registerForm}
            setRegisterForm={setRegisterForm}
            canShowTrainerFields={canShowTrainerFields}
            canShowFacilityFields={canShowFacilityFields}
            onRegister={onRegister}
            loading={loading}
          />
        )}

        {page === 'account' && isLogged && (
          <section className="grid profile-grid">
            {renderMyAccount()}
            <SecuritySection
              showPasswordForm={showPasswordForm}
              setShowPasswordForm={setShowPasswordForm}
              passwordForm={passwordForm}
              setPasswordForm={setPasswordForm}
              onChangePassword={onChangePassword}
              loading={loading}
            />
          </section>
        )}
      </main>
    </div>
  )
}

export default App
