function PublicSearchSection({
  searchFilters,
  setSearchFilters,
  onSearch,
  onClear,
  loading,
  publicProfiles,
  selectedPublicProfile,
  onSelectProfile,
  translateRole,
}) {
  const hasValue = (value) => value !== null && value !== undefined && (typeof value !== 'string' || value.trim() !== '')

  return (
    <section className="grid profile-grid">
      <article className="card">
        <h2>Szukaj użytkownika</h2>
        <form onSubmit={onSearch}>
          <label>
            Fraza wyszukiwania
            <input
              value={searchFilters.search}
              onChange={(e) => setSearchFilters((s) => ({ ...s, search: e.target.value }))}
            />
          </label>

          <div className="role-checkboxes">
            <label className="checkbox">
              <input
                type="checkbox"
                checked={searchFilters.roles.CUSTOMER}
                onChange={(e) =>
                  setSearchFilters((s) => ({ ...s, roles: { ...s.roles, CUSTOMER: e.target.checked } }))
                }
              />
              Użytkownik
            </label>
            <label className="checkbox">
              <input
                type="checkbox"
                checked={searchFilters.roles.TRAINER}
                onChange={(e) =>
                  setSearchFilters((s) => ({ ...s, roles: { ...s.roles, TRAINER: e.target.checked } }))
                }
              />
              Trener personalny
            </label>
            <label className="checkbox">
              <input
                type="checkbox"
                checked={searchFilters.roles.SPORTS_FACILITY}
                onChange={(e) =>
                  setSearchFilters((s) => ({ ...s, roles: { ...s.roles, SPORTS_FACILITY: e.target.checked } }))
                }
              />
              Obiekt sportowy
            </label>
          </div>

          <div className="form-row">
            <label>
              Kraj
              <input
                value={searchFilters.country}
                onChange={(e) => setSearchFilters((s) => ({ ...s, country: e.target.value }))}
              />
            </label>
            <label>
              Miasto
              <input
                value={searchFilters.city}
                onChange={(e) => setSearchFilters((s) => ({ ...s, city: e.target.value }))}
              />
            </label>
          </div>

          <div className="form-row">
            <label>
              Min. doświadczenie
              <input
                type="number"
                min={0}
                value={searchFilters.minExperience}
                onChange={(e) => setSearchFilters((s) => ({ ...s, minExperience: e.target.value }))}
              />
            </label>
            <label>
              Max. doświadczenie
              <input
                type="number"
                min={0}
                value={searchFilters.maxExperience}
                onChange={(e) => setSearchFilters((s) => ({ ...s, maxExperience: e.target.value }))}
              />
            </label>
          </div>

          <label>
            Minimalna ocena: {Number(searchFilters.minRating).toFixed(1)}
            <input
              type="range"
              min={0}
              max={5}
              step={0.1}
              value={searchFilters.minRating}
              onChange={(e) => setSearchFilters((s) => ({ ...s, minRating: e.target.value }))}
            />
          </label>

          <label>
            Promień wyszukiwania (km): {searchFilters.radiusKm}
            <input
              type="range"
              min={1}
              max={100}
              step={1}
              value={searchFilters.radiusKm}
              onChange={(e) => setSearchFilters((s) => ({ ...s, radiusKm: Number(e.target.value) }))}
            />
          </label>

          <label className="checkbox">
            <input
              type="checkbox"
              checked={searchFilters.hasCertificate}
              onChange={(e) => setSearchFilters((s) => ({ ...s, hasCertificate: e.target.checked }))}
            />
            Tylko trenerzy z certyfikatem
          </label>

          <label>
            Nazwa obiektu
            <input
              value={searchFilters.facilityName}
              onChange={(e) => setSearchFilters((s) => ({ ...s, facilityName: e.target.value }))}
            />
          </label>

          <div className="button-row">
            <button type="submit" disabled={loading}>Szukaj</button>
            <button type="button" className="secondary-button" onClick={onClear}>Wyczyść</button>
          </div>
        </form>
        {publicProfiles.length > 0 && (
          <div className="search-results">
            {publicProfiles.map((profile) => (
              <button
                key={profile.userId}
                type="button"
                className={`result-item ${selectedPublicProfile?.userId === profile.userId ? 'active' : ''}`}
                onClick={() => onSelectProfile(profile)}
              >
                <span>{profile.userName}</span>
                <span>{translateRole(profile.role)}</span>
              </button>
            ))}
          </div>
        )}
      </article>

      <article className="card">
        <h2>Dane użytkownika</h2>
        {!selectedPublicProfile && <p className="hint">Wyszukaj profil, aby zobaczyć szczegóły.</p>}
        {selectedPublicProfile && (
          <div className="profile-preview">
            {hasValue(selectedPublicProfile.role) && <p><strong>Rola:</strong> {translateRole(selectedPublicProfile.role)}</p>}
            {hasValue(selectedPublicProfile.userName) && <p><strong>Login:</strong> {selectedPublicProfile.userName}</p>}
            {hasValue(selectedPublicProfile.email) && <p><strong>Email:</strong> {selectedPublicProfile.email}</p>}
            {hasValue(selectedPublicProfile.phoneNumber) && <p><strong>Telefon:</strong> {selectedPublicProfile.phoneNumber}</p>}

            {(selectedPublicProfile.role === 'CUSTOMER' || selectedPublicProfile.role === 'TRAINER') && hasValue(selectedPublicProfile.firstName) && (
              <p><strong>Imię:</strong> {selectedPublicProfile.firstName}</p>
            )}
            {(selectedPublicProfile.role === 'CUSTOMER' || selectedPublicProfile.role === 'TRAINER') && hasValue(selectedPublicProfile.lastName) && (
              <p><strong>Nazwisko:</strong> {selectedPublicProfile.lastName}</p>
            )}

            {selectedPublicProfile.role === 'TRAINER' && hasValue(selectedPublicProfile.city) && <p><strong>Miasto:</strong> {selectedPublicProfile.city}</p>}
            {selectedPublicProfile.role === 'TRAINER' && hasValue(selectedPublicProfile.country) && <p><strong>Kraj:</strong> {selectedPublicProfile.country}</p>}
            {selectedPublicProfile.role === 'TRAINER' && hasValue(selectedPublicProfile.bio) && <p><strong>Bio:</strong> {selectedPublicProfile.bio}</p>}
            {selectedPublicProfile.role === 'TRAINER' && hasValue(selectedPublicProfile.experience) && (
              <p><strong>Doświadczenie:</strong> {selectedPublicProfile.experience}</p>
            )}
            {selectedPublicProfile.role === 'TRAINER' && hasValue(selectedPublicProfile.hasCertificate) && (
              <p><strong>Certyfikat:</strong> {selectedPublicProfile.hasCertificate ? 'Tak' : 'Nie'}</p>
            )}

            {selectedPublicProfile.role === 'SPORTS_FACILITY' && hasValue(selectedPublicProfile.facilityName) && (
              <p><strong>Nazwa obiektu:</strong> {selectedPublicProfile.facilityName}</p>
            )}
            {selectedPublicProfile.role === 'SPORTS_FACILITY' && hasValue(selectedPublicProfile.facilityDescription) && (
              <p><strong>Opis obiektu:</strong> {selectedPublicProfile.facilityDescription}</p>
            )}
            {selectedPublicProfile.role === 'SPORTS_FACILITY' && hasValue(selectedPublicProfile.facilityWebsite) && (
              <p><strong>Website obiektu:</strong> {selectedPublicProfile.facilityWebsite}</p>
            )}
          </div>
        )}
      </article>
    </section>
  )
}

export default PublicSearchSection
