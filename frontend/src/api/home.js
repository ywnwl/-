import { api } from './client'

const unwrap = async (request, fallback = []) => {
  try {
    const response = await request()
    return response.success ? response.data : fallback
  } catch {
    return fallback
  }
}

export const getBanners = (fallback) => unwrap(() => api.get('/home/banners'), fallback)
export const getNews = (fallback) => unwrap(() => api.get('/home/news'), fallback)
export const getNotices = (fallback) => unwrap(() => api.get('/home/notices'), fallback)
export const getDepartments = (fallback) => unwrap(() => api.get('/home/departments'), fallback)
export const getDoctors = (fallback) => unwrap(() => api.get('/home/doctors'), fallback)
