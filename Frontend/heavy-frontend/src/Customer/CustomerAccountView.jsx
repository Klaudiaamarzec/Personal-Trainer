function CustomerAccountView({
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
        <h2>Mój profil (Customer)</h2>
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
          <div className="form-row">
            <label>Imię<input value={updateForm.firstName} onChange={(e) => setUpdateForm((s) => ({ ...s, firstName: e.target.value }))} /></label>
            <label>Nazwisko<input value={updateForm.lastName} onChange={(e) => setUpdateForm((s) => ({ ...s, lastName: e.target.value }))} /></label>
          </div>
          <button type="submit" disabled={loading}>Zapisz profil</button>
        </form>
      </article>
    </>
  )
}

export default CustomerAccountView
