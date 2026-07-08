import { api } from './client'

const resource = (name) => ({
  list: () => api.get(`/admin/${name}`),
  create: (payload) => api.post(`/admin/${name}`, payload),
  update: (id, payload) => api.put(`/admin/${name}/${id}`, payload),
  remove: (id) => api.delete(`/admin/${name}/${id}`)
})

export const adminApi = {
  dashboard: () => api.get('/admin/dashboard'),
  statistics: () => api.get('/admin/orders/statistics'),
  users: {
    ...resource('users'),
    approve: (id) => api.post(`/admin/users/${id}/approve`)
  },
  departments: resource('departments'),
  doctors: resource('doctors'),
  pharmacists: resource('pharmacists'),
  patients: resource('patients'),
  schedules: resource('schedules'),
  medicines: resource('medicines'),
  news: resource('news')
}
