function SportsFacilityAccountView({
  profile,
  updateForm,
  loading,
  onRefresh,
  onUpdateProfile,
  setUpdateForm,
}) {
  return (
    <>
      <article className="card">
        <h2>Mój profil (Sports Facility)</h2>
        <p><strong>Login:</strong> {profile?.userName || '—'}</p>
        <p><strong>Email:</strong> {profile?.email || '—'}</p>
        <div className="button-row">
          <button type="button" onClick={onRefresh} disabled={loading}>Odśwież profil</button>
        </div>
      </article>

      <article className="card">
        <h2>Edycja danych</h2>
        <form onSubmit={onUpdateProfile}>
          <div className="form-row">
            <label>Email<input type="email" value={updateForm.email} onChange={(e) => setUpdateForm((s) => ({ ...s, email: e.target.value }))} /></label>
            <label>Telefon<input value={updateForm.phoneNumber} onChange={(e) => setUpdateForm((s) => ({ ...s, phoneNumber: e.target.value }))} /></label>
          </div>
          <label>Nazwa obiektu<input value={updateForm.facilityName} onChange={(e) => setUpdateForm((s) => ({ ...s, facilityName: e.target.value }))} /></label>
          <label>Opis obiektu<textarea rows={3} value={updateForm.facilityDescription} onChange={(e) => setUpdateForm((s) => ({ ...s, facilityDescription: e.target.value }))} /></label>
          <label>Website obiektu<input value={updateForm.facilityWebsite} onChange={(e) => setUpdateForm((s) => ({ ...s, facilityWebsite: e.target.value }))} /></label>
          <button type="submit" disabled={loading}>Zapisz profil</button>
        </form>
      </article>
    </>
  )
}

export default SportsFacilityAccountView
