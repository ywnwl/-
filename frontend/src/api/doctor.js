import { api } from './client'

export const doctorApi = {
  dashboard: () => api.get('/doctor/dashboard'),
  appointments: () => api.get('/doctor/appointments'),
  appointment: (id) => api.get(`/doctor/appointments/${id}`),
  diagnose: (id, payload) => api.post(`/doctor/appointments/${id}/diagnose`, payload),
  prescribe: (appointmentId, payload) => api.post(`/doctor/appointments/${appointmentId}/prescriptions`, payload),
  records: () => api.get('/doctor/medical-records'),
  medicines: () => api.get('/doctor/medicines')
}
