import { api } from './client'

export const login = (payload) => api.post('/auth/login', payload)
export const registerPatient = (payload) => api.post('/auth/register/patient', payload)
export const registerDoctor = (payload) => api.post('/auth/register/doctor', payload)
export const registerPharmacist = (payload) => api.post('/auth/register/pharmacist', payload)
export const currentUser = () => api.get('/auth/me')
export const logout = () => api.post('/auth/logout')
