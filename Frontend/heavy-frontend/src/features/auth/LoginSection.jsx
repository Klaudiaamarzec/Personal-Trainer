function LoginSection({ loginForm, setLoginForm, onLogin, loading }) {
  return (
    <section className="grid">
      <article className="card">
        <h2>Logowanie</h2>
        <form onSubmit={onLogin}>
          <label>
            Login lub email
            <input
              required
              value={loginForm.login}
              onChange={(e) => setLoginForm((s) => ({ ...s, login: e.target.value }))}
            />
          </label>
          <label>
            Hasło
            <input
              required
              type="password"
              minLength={8}
              value={loginForm.password}
              onChange={(e) => setLoginForm((s) => ({ ...s, password: e.target.value }))}
            />
          </label>
          <button type="submit" disabled={loading}>Zaloguj</button>
        </form>
      </article>
    </section>
  )
}

export default LoginSection
