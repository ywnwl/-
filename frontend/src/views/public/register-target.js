const registerPaths = {
  PATIENT: '/register/patient',
  DOCTOR: '/register/doctor',
  PHARMACIST: '/register/pharmacist'
}

export function registerPathForRole(role) {
  return registerPaths[role] || ''
}
