import { beforeEach, describe, expect, it, vi } from 'vitest'

const calls = []

vi.mock('./client', () => ({
  api: {
    get: vi.fn((url, config) => {
      calls.push(['GET', url, config])
      return Promise.resolve({ success: true, data: [] })
    }),
    post: vi.fn((url, payload) => {
      calls.push(['POST', url, payload])
      return Promise.resolve({ success: true, data: payload ?? null })
    }),
    put: vi.fn((url, payload) => {
      calls.push(['PUT', url, payload])
      return Promise.resolve({ success: true, data: payload ?? null })
    }),
    delete: vi.fn((url) => {
      calls.push(['DELETE', url])
      return Promise.resolve({ success: true, data: null })
    })
  }
}))

const { currentUser, login, logout, registerDoctor, registerPatient, registerPharmacist } = await import('./auth')
const { getBanners, getDepartments, getDoctors, getNews, getNewsDetail, getNotices, getServices } = await import('./home')
const { patientApi } = await import('./patient')
const { doctorApi } = await import('./doctor')
const { pharmacistApi } = await import('./pharmacist')
const { adminApi } = await import('./admin')

describe('frontend API contract', () => {
  beforeEach(() => calls.splice(0))

  it('maps auth and homepage functions to documented backend endpoints', async () => {
    await login({ username: 'patient', password: '123456', role: 'PATIENT' })
    await registerPatient({})
    await registerDoctor({})
    await registerPharmacist({})
    await currentUser()
    await logout()
    await getBanners()
    await getNews()
    await getNotices()
    await getServices()
    await getNewsDetail(9)
    await getDepartments()
    await getDoctors()

    expect(calls.map(([method, url]) => `${method} ${url}`)).toEqual([
      'POST /auth/login',
      'POST /auth/register/patient',
      'POST /auth/register/doctor',
      'POST /auth/register/pharmacist',
      'GET /auth/me',
      'POST /auth/logout',
      'GET /home/banners',
      'GET /home/news',
      'GET /home/notices',
      'GET /home/services',
      'GET /home/news/9',
      'GET /home/departments',
      'GET /home/doctors'
    ])
  })

  it('maps patient workflow functions to documented backend endpoints', async () => {
    await patientApi.profile()
    await patientApi.updateProfile({ age: 30 })
    await patientApi.departments()
    await patientApi.doctors(1)
    await patientApi.schedules(2, '2026-07-09')
    await patientApi.createAppointment({ scheduleId: 3 })
    await patientApi.appointments()
    await patientApi.cancelAppointment(4)
    await patientApi.orders()
    await patientApi.payOrder(5)
    await patientApi.records()
    await patientApi.prescriptions()

    expect(calls.map(([method, url]) => `${method} ${url}`)).toEqual([
      'GET /patient/profile',
      'PUT /patient/profile',
      'GET /patient/departments',
      'GET /patient/doctors',
      'GET /patient/schedules',
      'POST /patient/appointments',
      'GET /patient/appointments',
      'POST /patient/appointments/4/cancel',
      'GET /patient/orders',
      'POST /patient/orders/5/pay',
      'GET /patient/medical-records',
      'GET /patient/prescriptions'
    ])
    expect(calls[3][2]).toEqual({ params: { departmentId: 1 } })
    expect(calls[4][2]).toEqual({ params: { doctorId: 2, date: '2026-07-09' } })
  })

  it('maps doctor and pharmacist workflow functions to documented backend endpoints', async () => {
    await doctorApi.dashboard()
    await doctorApi.appointments()
    await doctorApi.appointment(1)
    await doctorApi.diagnose(1, { diagnosis: '上呼吸道感染' })
    await doctorApi.prescribe(1, { items: [{ medicineId: 2, quantity: 1 }] })
    await doctorApi.records()
    await doctorApi.medicines()
    await pharmacistApi.dashboard()
    await pharmacistApi.prescriptions('PAID')
    await pharmacistApi.prescription(3)
    await pharmacistApi.approve(3)
    await pharmacistApi.reject(4)
    await pharmacistApi.dispense(5)
    await pharmacistApi.medicines()

    expect(calls.map(([method, url]) => `${method} ${url}`)).toEqual([
      'GET /doctor/dashboard',
      'GET /doctor/appointments',
      'GET /doctor/appointments/1',
      'POST /doctor/appointments/1/diagnose',
      'POST /doctor/appointments/1/prescriptions',
      'GET /doctor/medical-records',
      'GET /doctor/medicines',
      'GET /pharmacist/dashboard',
      'GET /pharmacist/prescriptions',
      'GET /pharmacist/prescriptions/3',
      'POST /pharmacist/prescriptions/3/approve',
      'POST /pharmacist/prescriptions/4/reject',
      'POST /pharmacist/prescriptions/5/dispense',
      'GET /pharmacist/medicines'
    ])
    expect(calls[8][2]).toEqual({ params: { status: 'PAID' } })
  })

  it('maps admin maintenance functions to documented backend endpoints', async () => {
    await adminApi.dashboard()
    await adminApi.statistics()
    await adminApi.users.list()
    await adminApi.users.create({ username: 'new-admin' })
    await adminApi.users.update(1, { status: 'ACTIVE' })
    await adminApi.users.remove(1)
    await adminApi.users.approve(2)

    for (const resource of ['departments', 'doctors', 'pharmacists', 'patients', 'schedules', 'medicines', 'news']) {
      await adminApi[resource].list()
      await adminApi[resource].create({})
      await adminApi[resource].update(7, {})
      await adminApi[resource].remove(7)
    }

    expect(calls.map(([method, url]) => `${method} ${url}`)).toEqual([
      'GET /admin/dashboard',
      'GET /admin/orders/statistics',
      'GET /admin/users',
      'POST /admin/users',
      'PUT /admin/users/1',
      'DELETE /admin/users/1',
      'POST /admin/users/2/approve',
      ...['departments', 'doctors', 'pharmacists', 'patients', 'schedules', 'medicines', 'news'].flatMap((resource) => [
        `GET /admin/${resource}`,
        `POST /admin/${resource}`,
        `PUT /admin/${resource}/7`,
        `DELETE /admin/${resource}/7`
      ])
    ])
  })
})
