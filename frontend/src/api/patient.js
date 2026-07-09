import { api } from './client'

export const patientApi = {
  dashboard: () => api.get('/patient/dashboard'),
  profile: () => api.get('/patient/profile'),
  updateProfile: (payload) => api.put('/patient/profile', payload),
  departments: () => api.get('/patient/departments'),
  doctors: (departmentId) => api.get('/patient/doctors', { params: { departmentId } }),
  schedules: (doctorId, date) => api.get('/patient/schedules', { params: { doctorId, date } }),
  createAppointment: (payload) => api.post('/patient/appointments', payload),
  appointments: () => api.get('/patient/appointments'),
  cancelAppointment: (id) => api.post(`/patient/appointments/${id}/cancel`),
  orders: () => api.get('/patient/orders'),
  payOrder: (id) => api.post(`/patient/orders/${id}/pay`),
  records: () => api.get('/patient/medical-records'),
  prescriptions: () => api.get('/patient/prescriptions')
}
