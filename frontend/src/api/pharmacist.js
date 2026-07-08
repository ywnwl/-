import { api } from './client'

export const pharmacistApi = {
  dashboard: () => api.get('/pharmacist/dashboard'),
  prescriptions: (status) => api.get('/pharmacist/prescriptions', { params: { status } }),
  prescription: (id) => api.get(`/pharmacist/prescriptions/${id}`),
  approve: (id) => api.post(`/pharmacist/prescriptions/${id}/approve`),
  reject: (id) => api.post(`/pharmacist/prescriptions/${id}/reject`),
  dispense: (id) => api.post(`/pharmacist/prescriptions/${id}/dispense`),
  medicines: () => api.get('/pharmacist/medicines')
}
