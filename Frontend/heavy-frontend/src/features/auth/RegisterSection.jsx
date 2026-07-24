function RegisterSection({
  registerForm,
  setRegisterForm,
  canShowTrainerFields,
  canShowFacilityFields,
  onRegister,
  loading,
}) {
  return (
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
  )
}

export default RegisterSection
