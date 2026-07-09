import { api } from './client'

const unwrap = async (request, fallback = []) => {
  try {
    const response = await request()
    return response.success ? response.data : fallback
  } catch {
    return fallback
  }
}

export const getBanners = () => unwrap(() => api.get('/home/banners'), [])
export const getNews = () => unwrap(() => api.get('/home/news'), [])
export const getNotices = () => unwrap(() => api.get('/home/notices'), [])
export const getServices = () => unwrap(() => api.get('/home/services'), [])
export const getNewsDetail = (id) => api.get(`/home/news/${id}`)
export const getDepartments = (fallback) => unwrap(() => api.get('/home/departments'), fallback)
export const getDoctors = (fallback) => unwrap(() => api.get('/home/doctors'), fallback)
