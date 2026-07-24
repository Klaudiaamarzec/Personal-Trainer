export const roleLabels = {
  CUSTOMER: 'Użytkownik',
  TRAINER: 'Trener personalny',
  SPORTS_FACILITY: 'Obiekt sportowy',
}

export const emptyRegister = {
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

export const emptyLogin = {
  login: '',
  password: '',
}

export const emptyPasswordChange = {
  currentPassword: '',
  newPassword: '',
}

export const emptyProfileUpdate = {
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

export const emptySearchFilters = {
  search: '',
  roles: {
    CUSTOMER: true,
    TRAINER: true,
    SPORTS_FACILITY: true,
  },
  country: '',
  city: '',
  hasCertificate: false,
  minExperience: '',
  maxExperience: '',
  minRating: 0,
  facilityName: '',
  radiusKm: 25,
}
