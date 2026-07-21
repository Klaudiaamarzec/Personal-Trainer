import { useMemo, useState } from 'react'
import CustomerAccountView from './Customer/CustomerAccountView'
import TrainerAccountView from './Trainer/TrainerAccountView'
import SportsFacilityAccountView from './SportsFacility/SportsFacilityAccountView'
import './App.css'

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080'

const emptyRegister = {
  userName: '',
  email: '',
  password: '',
  phoneNumber: '',
  role: 'CUSTOMER',
  firstName: '',
  lastName: '',
  city: '',
  country: '',
  bio: '',
  experience: '',
  hasCertificate: false,
  facilityName: '',
  facilityDescription: '',
  facilityWebsite: '',
}

const emptyLogin = { login: '', password: '' }
const emptyPasswordChange = { currentPassword: '', newPassword: '' }
const emptyProfileUpdate = {
  email: '',
  phoneNumber: '',
  firstName: '',
  lastName: '',
  city: '',
  country: '',
  bio: '',
  experience: '',
  hasCertificate: false,
  facilityName: '',
  facilityDescription: '',
  facilityWebsite: '',
}

function App() {
  const [page, setPage] = useState('home')
  const [accountTab, setAccountTab] = useState('mine')
  const [showPasswordForm, setShowPasswordForm] = useState(false)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [auth, setAuth] = useState(null)
  const [myProfile, setMyProfile] = useState(null)
  const [publicProfile, setPublicProfile] = useState(null)
  const [lookupLogin, setLookupLogin] = useState('')
  const [registerForm, setRegisterForm] = useState(emptyRegister)
  const [loginForm, setLoginForm] = useState(emptyLogin)
  const [updateForm, setUpdateForm] = useState(emptyProfileUpdate)
  const [passwordForm, setPasswordForm] = useState(emptyPasswordChange)

  const isLogged = Boolean(auth?.sessionToken && myProfile?.userId)
  const canShowTrainerFields = useMemo(() => registerForm.role === 'TRAINER', [registerForm.role])
  const canShowFacilityFields = useMemo(() => registerForm.role === 'SPORTS_FACILITY', [registerForm.role])
  const hasValue = (value) => value !== null && value !== undefined && (typeof value !== 'string' || value.trim() !== '')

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
        throw new Error(
          'Nie można połączyć się z backendem. Sprawdź czy backend działa na porcie 8080 oraz czy CORS jest włączony.'
        )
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
      setPage('account')
      setAccountTab('mine')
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
      setPage('account')
      setAccountTab('mine')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const logout = () => {
    setAuth(null)
    setMyProfile(null)
    setPublicProfile(null)
    setLookupLogin('')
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

  const fetchPublicByLogin = async (e) => {
    e.preventDefault()
    if (!lookupLogin.trim()) return
    clearMessages()
    setLoading(true)
    try {
      const data = await request(`/api/profile/by-login?login=${encodeURIComponent(lookupLogin.trim())}`)
      setPublicProfile(data)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  const renderMyAccount = () => {
    if (!myProfile?.role) {
      return (
        <article className="card">
          <h2>Mój profil</h2>
          <p className="hint">Brak danych konta. Zaloguj się ponownie.</p>
        </article>
      )
    }

    if (myProfile.role === 'CUSTOMER') {
      return (
        <CustomerAccountView
          profile={myProfile}
          updateForm={updateForm}
          loading={loading}
          onRefresh={refreshMyProfile}
          onUpdateProfile={onUpdateProfile}
          setUpdateForm={setUpdateForm}
        />
      )
    }

    if (myProfile.role === 'TRAINER') {
      return (
        <TrainerAccountView
          profile={myProfile}
          updateForm={updateForm}
          loading={loading}
          onRefresh={refreshMyProfile}
          onUpdateProfile={onUpdateProfile}
          setUpdateForm={setUpdateForm}
        />
      )
    }

    return (
      <SportsFacilityAccountView
        profile={myProfile}
        updateForm={updateForm}
        loading={loading}
        onRefresh={refreshMyProfile}
        onUpdateProfile={onUpdateProfile}
        setUpdateForm={setUpdateForm}
      />
    )
  }

  return (
    <div className="page">
      <header className="topbar">
        <div>
          <h1>WeTrain</h1>
          <p>Twoja sportowa przygoda zaczyna się tutaj.</p>
        </div>
        <nav className="topmenu">
          <button type="button" className={page === 'home' ? 'active' : ''} onClick={() => setPage('home')}>Strona główna</button>
          {!isLogged && (
            <>
              <button type="button" className={page === 'login' ? 'active' : ''} onClick={() => setPage('login')}>Logowanie</button>
              <button type="button" className={page === 'register' ? 'active' : ''} onClick={() => setPage('register')}>Rejestracja</button>
            </>
          )}
          {isLogged && (
            <>
              <button type="button" className={page === 'account' ? 'active' : ''} onClick={() => setPage('account')}>Moje konto</button>
              <button type="button" className="secondary-button" onClick={logout}>Wyloguj</button>
            </>
          )}
        </nav>
      </header>

      {error && <div className="alert error">{error}</div>}
      {success && <div className="alert success">{success}</div>}

      {page === 'home' && (
        <section className="hero card">
          <h2>Zacznijmy przygodę</h2>
          <p>Wkrótce na stronie głównej będą wyświetlani trenerzy i ich oferty. Teraz możesz założyć konto i uzupełnić profil.</p>
          {!isLogged && (
            <div className="hero-actions">
              <button type="button" onClick={() => setPage('login')}>Zaloguj się</button>
              <button type="button" className="secondary-button" onClick={() => setPage('register')}>Zarejestruj się</button>
            </div>
          )}
          {isLogged && (
            <div className="hero-actions">
              <button type="button" onClick={() => setPage('account')}>Przejdź do Mojego konta</button>
            </div>
          )}
        </section>
      )}

      {page === 'login' && !isLogged && (
        <section className="grid">
          <article className="card">
            <h2>Logowanie</h2>
            <form onSubmit={onLogin}>
              <label>Login lub email<input required value={loginForm.login} onChange={(e) => setLoginForm((s) => ({ ...s, login: e.target.value }))} /></label>
              <label>Hasło<input required type="password" minLength={8} value={loginForm.password} onChange={(e) => setLoginForm((s) => ({ ...s, password: e.target.value }))} /></label>
              <button type="submit" disabled={loading}>Zaloguj</button>
            </form>
          </article>
        </section>
      )}

      {page === 'register' && !isLogged && (
        <section className="grid">
          <article className="card">
            <h2>Rejestracja</h2>
            <form onSubmit={onRegister}>
              <div className="form-row">
                <label>Username<input required value={registerForm.userName} onChange={(e) => setRegisterForm((s) => ({ ...s, userName: e.target.value }))} /></label>
                <label>Email<input required type="email" value={registerForm.email} onChange={(e) => setRegisterForm((s) => ({ ...s, email: e.target.value }))} /></label>
              </div>
              <div className="form-row">
                <label>Hasło<input required minLength={8} type="password" value={registerForm.password} onChange={(e) => setRegisterForm((s) => ({ ...s, password: e.target.value }))} /></label>
                <label>Telefon<input value={registerForm.phoneNumber} onChange={(e) => setRegisterForm((s) => ({ ...s, phoneNumber: e.target.value }))} /></label>
              </div>
              <label>
                Typ konta
                <select value={registerForm.role} onChange={(e) => setRegisterForm((s) => ({ ...s, role: e.target.value }))}>
                  <option value="CUSTOMER">CUSTOMER</option>
                  <option value="TRAINER">TRAINER</option>
                  <option value="SPORTS_FACILITY">SPORTS_FACILITY</option>
                </select>
              </label>
              <div className="form-row">
                <label>Imię<input value={registerForm.firstName} onChange={(e) => setRegisterForm((s) => ({ ...s, firstName: e.target.value }))} /></label>
                <label>Nazwisko<input value={registerForm.lastName} onChange={(e) => setRegisterForm((s) => ({ ...s, lastName: e.target.value }))} /></label>
              </div>

              {canShowTrainerFields && (
                <>
                  <div className="form-row">
                    <label>Miasto<input value={registerForm.city} onChange={(e) => setRegisterForm((s) => ({ ...s, city: e.target.value }))} /></label>
                    <label>Kraj<input value={registerForm.country} onChange={(e) => setRegisterForm((s) => ({ ...s, country: e.target.value }))} /></label>
                  </div>
                  <div className="form-row">
                    <label>Doświadczenie<input type="number" min={0} value={registerForm.experience} onChange={(e) => setRegisterForm((s) => ({ ...s, experience: e.target.value }))} /></label>
                    <label className="checkbox"><input type="checkbox" checked={registerForm.hasCertificate} onChange={(e) => setRegisterForm((s) => ({ ...s, hasCertificate: e.target.checked }))} />Certyfikat</label>
                  </div>
                  <label>Bio<textarea rows={3} value={registerForm.bio} onChange={(e) => setRegisterForm((s) => ({ ...s, bio: e.target.value }))} /></label>
                </>
              )}

              {canShowFacilityFields && (
                <>
                  <label>Nazwa obiektu<input required value={registerForm.facilityName} onChange={(e) => setRegisterForm((s) => ({ ...s, facilityName: e.target.value }))} /></label>
                  <label>Opis obiektu<textarea rows={3} value={registerForm.facilityDescription} onChange={(e) => setRegisterForm((s) => ({ ...s, facilityDescription: e.target.value }))} /></label>
                  <label>Website obiektu<input value={registerForm.facilityWebsite} onChange={(e) => setRegisterForm((s) => ({ ...s, facilityWebsite: e.target.value }))} /></label>
                </>
              )}
              <button type="submit" disabled={loading}>Utwórz konto</button>
            </form>
          </article>
        </section>
      )}

      {page === 'account' && isLogged && (
        <>
          <nav className="subtabs">
            <button type="button" className={accountTab === 'mine' ? 'active' : ''} onClick={() => setAccountTab('mine')}>
              Mój profil
            </button>
            <button type="button" className={accountTab === 'public' ? 'active' : ''} onClick={() => setAccountTab('public')}>
              Czyjś profil
            </button>
          </nav>

          {accountTab === 'mine' && (
            <section className="grid profile-grid">
              {renderMyAccount()}
              <article className="card">
                <h2>Bezpieczeństwo</h2>
                <button type="button" className="secondary-button" onClick={() => setShowPasswordForm((current) => !current)}>
                  {showPasswordForm ? 'Ukryj zmianę hasła' : 'Zmień hasło'}
                </button>
                {showPasswordForm && (
                  <form onSubmit={onChangePassword} className="inline-form">
                    <label>Aktualne hasło<input type="password" value={passwordForm.currentPassword} onChange={(e) => setPasswordForm((s) => ({ ...s, currentPassword: e.target.value }))} /></label>
                    <label>Nowe hasło<input type="password" minLength={8} value={passwordForm.newPassword} onChange={(e) => setPasswordForm((s) => ({ ...s, newPassword: e.target.value }))} /></label>
                    <button type="submit" disabled={loading}>Zapisz nowe hasło</button>
                  </form>
                )}
              </article>
            </section>
          )}

          {accountTab === 'public' && (
            <section className="grid profile-grid">
              <article className="card">
                <h2>Szukaj użytkownika</h2>
                <form onSubmit={fetchPublicByLogin}>
                  <label>Login lub email<input value={lookupLogin} onChange={(e) => setLookupLogin(e.target.value)} /></label>
                  <button type="submit" disabled={loading}>Szukaj po loginie/emailu</button>
                </form>
              </article>
              <article className="card">
                <h2>Dane użytkownika</h2>
                {!publicProfile && <p className="hint">Wyszukaj profil, aby zobaczyć szczegóły.</p>}
                {publicProfile && (
                  <div className="profile-preview">
                    {hasValue(publicProfile.role) && <p><strong>Rola:</strong> {publicProfile.role}</p>}
                    {hasValue(publicProfile.userName) && <p><strong>Login:</strong> {publicProfile.userName}</p>}
                    {hasValue(publicProfile.email) && <p><strong>Email:</strong> {publicProfile.email}</p>}
                    {hasValue(publicProfile.phoneNumber) && <p><strong>Telefon:</strong> {publicProfile.phoneNumber}</p>}

                    {(publicProfile.role === 'CUSTOMER' || publicProfile.role === 'TRAINER') && hasValue(publicProfile.firstName) && (
                      <p><strong>Imię:</strong> {publicProfile.firstName}</p>
                    )}
                    {(publicProfile.role === 'CUSTOMER' || publicProfile.role === 'TRAINER') && hasValue(publicProfile.lastName) && (
                      <p><strong>Nazwisko:</strong> {publicProfile.lastName}</p>
                    )}

                    {publicProfile.role === 'TRAINER' && hasValue(publicProfile.city) && <p><strong>Miasto:</strong> {publicProfile.city}</p>}
                    {publicProfile.role === 'TRAINER' && hasValue(publicProfile.country) && <p><strong>Kraj:</strong> {publicProfile.country}</p>}
                    {publicProfile.role === 'TRAINER' && hasValue(publicProfile.bio) && <p><strong>Bio:</strong> {publicProfile.bio}</p>}
                    {publicProfile.role === 'TRAINER' && hasValue(publicProfile.experience) && (
                      <p><strong>Doświadczenie:</strong> {publicProfile.experience}</p>
                    )}
                    {publicProfile.role === 'TRAINER' && hasValue(publicProfile.hasCertificate) && (
                      <p><strong>Certyfikat:</strong> {publicProfile.hasCertificate ? 'Tak' : 'Nie'}</p>
                    )}

                    {publicProfile.role === 'SPORTS_FACILITY' && hasValue(publicProfile.facilityName) && (
                      <p><strong>Nazwa obiektu:</strong> {publicProfile.facilityName}</p>
                    )}
                    {publicProfile.role === 'SPORTS_FACILITY' && hasValue(publicProfile.facilityDescription) && (
                      <p><strong>Opis obiektu:</strong> {publicProfile.facilityDescription}</p>
                    )}
                    {publicProfile.role === 'SPORTS_FACILITY' && hasValue(publicProfile.facilityWebsite) && (
                      <p><strong>Website obiektu:</strong> {publicProfile.facilityWebsite}</p>
                    )}
                  </div>
                )}
              </article>
            </section>
          )}
        </>
      )}
    </div>
  )
}

export default App
