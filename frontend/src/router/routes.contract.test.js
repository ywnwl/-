import { describe, expect, it } from 'vitest'
import { routes } from './index'

function flattenRoutes(routeList, parentPath = '') {
  return routeList.flatMap((route) => {
    const fullPath = route.path.startsWith('/')
      ? route.path
      : `${parentPath.replace(/\/$/, '')}/${route.path}`.replace(/\/+/g, '/')
    return [
      { ...route, fullPath },
      ...flattenRoutes(route.children || [], fullPath)
    ]
  })
}

describe('documented routes', () => {
  const flattened = flattenRoutes(routes)

  it('contains every public and role workspace path from the design spec', () => {
    const documentedPaths = [
      '/',
      '/login',
      '/register',
      '/register/patient',
      '/register/doctor',
      '/register/pharmacist',
      '/departments',
      '/doctors',
      '/news',
      '/patient/dashboard',
      '/patient/appointments/new',
      '/patient/appointments',
      '/patient/orders',
      '/patient/records',
      '/patient/prescriptions',
      '/patient/profile',
      '/doctor/dashboard',
      '/doctor/appointments',
      '/doctor/diagnosis/:appointmentId',
      '/doctor/records',
      '/doctor/medicines',
      '/pharmacist/dashboard',
      '/pharmacist/prescriptions',
      '/pharmacist/dispensing',
      '/pharmacist/medicines',
      '/admin/dashboard',
      '/admin/users',
      '/admin/departments',
      '/admin/doctors',
      '/admin/pharmacists',
      '/admin/patients',
      '/admin/schedules',
      '/admin/medicines',
      '/admin/news',
      '/admin/statistics'
    ]

    const actualPaths = flattened.map((route) => route.fullPath)

    expect(actualPaths).toEqual(expect.arrayContaining(documentedPaths))
  })

  it('uses real feature views for documented paths instead of placeholder pages', () => {
    const placeholderRoutes = flattened.filter((route) => {
      const componentName = route.component?.name || route.component?.__name || route.component?.toString?.() || ''
      return componentName.includes('PlaceholderView')
    })

    expect(placeholderRoutes).toEqual([])
  })
})
