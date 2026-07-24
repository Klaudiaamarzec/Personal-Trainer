const roleFields = {
  CUSTOMER: [
    { key: 'firstName', label: 'Imię' },
    { key: 'lastName', label: 'Nazwisko' },
  ],
  TRAINER: [
    { key: 'firstName', label: 'Imię' },
    { key: 'lastName', label: 'Nazwisko' },
    { key: 'city', label: 'Miasto' },
    { key: 'country', label: 'Kraj' },
    { key: 'bio', label: 'Bio', type: 'textarea' },
    { key: 'experience', label: 'Doświadczenie', type: 'number' },
    { key: 'hasCertificate', label: 'Certyfikat', type: 'checkbox' },
  ],
  SPORTS_FACILITY: [
    { key: 'facilityName', label: 'Nazwa obiektu' },
    { key: 'facilityDescription', label: 'Opis obiektu', type: 'textarea' },
    { key: 'facilityWebsite', label: 'Website obiektu' },
  ],
}

function ProfileAccountSection({
  profile,
  updateForm,
  loading,
  onRefresh,
  onUpdateProfile,
  setUpdateForm,
  roleLabel,
}) {
  const fields = roleFields[profile?.role] || []

  const renderField = (field) => {
    if (field.type === 'checkbox') {
      return (
        <label key={field.key} className="checkbox">
          <input
            type="checkbox"
            checked={Boolean(updateForm[field.key])}
            onChange={(e) => setUpdateForm((s) => ({ ...s, [field.key]: e.target.checked }))}
          />
          {field.label}
        </label>
      )
    }

    if (field.type === 'textarea') {
      return (
        <label key={field.key}>
          {field.label}
          <textarea
            rows={3}
            value={updateForm[field.key] ?? ''}
            onChange={(e) => setUpdateForm((s) => ({ ...s, [field.key]: e.target.value }))}
          />
        </label>
      )
    }

    return (
      <label key={field.key}>
        {field.label}
        <input
          type={field.type === 'number' ? 'number' : 'text'}
          min={field.type === 'number' ? 0 : undefined}
          value={updateForm[field.key] ?? ''}
          onChange={(e) => setUpdateForm((s) => ({ ...s, [field.key]: e.target.value }))}
        />
      </label>
    )
  }

  const rowFields = fields.filter((field) => !['textarea', 'checkbox'].includes(field.type || ''))
  const longFields = fields.filter((field) => ['textarea', 'checkbox'].includes(field.type || ''))
  const rowChunks = []
  for (let i = 0; i < rowFields.length; i += 2) {
    rowChunks.push(rowFields.slice(i, i + 2))
  }

  return (
    <>
      <article className="card">
        <h2>Mój profil ({roleLabel})</h2>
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

          {rowChunks.map((chunk, index) => (
            <div key={`row-${index}`} className="form-row">
              {chunk.map(renderField)}
            </div>
          ))}

          {longFields.map(renderField)}

          <button type="submit" disabled={loading}>Zapisz profil</button>
        </form>
      </article>
    </>
  )
}

export default ProfileAccountSection
