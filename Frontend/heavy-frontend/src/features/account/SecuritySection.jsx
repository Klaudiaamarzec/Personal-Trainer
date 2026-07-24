function SecuritySection({
  showPasswordForm,
  setShowPasswordForm,
  passwordForm,
  setPasswordForm,
  onChangePassword,
  loading,
}) {
  return (
    <article className="card">
      <h2>Bezpieczeństwo</h2>
      <button type="button" className="secondary-button" onClick={() => setShowPasswordForm((current) => !current)}>
        {showPasswordForm ? 'Ukryj zmianę hasła' : 'Zmień hasło'}
      </button>
      {showPasswordForm && (
        <form onSubmit={onChangePassword} className="inline-form">
          <label>
            Aktualne hasło
            <input
              type="password"
              value={passwordForm.currentPassword}
              onChange={(e) => setPasswordForm((s) => ({ ...s, currentPassword: e.target.value }))}
            />
          </label>
          <label>
            Nowe hasło
            <input
              type="password"
              minLength={8}
              value={passwordForm.newPassword}
              onChange={(e) => setPasswordForm((s) => ({ ...s, newPassword: e.target.value }))}
            />
          </label>
          <button type="submit" disabled={loading}>Zapisz nowe hasło</button>
        </form>
      )}
    </article>
  )
}

export default SecuritySection
