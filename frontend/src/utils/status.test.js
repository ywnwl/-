import { describe, expect, it } from 'vitest'
import {
  appointmentStatusMeta,
  canApprovePrescription,
  canCancelAppointment,
  canDispensePrescription,
  canPayOrder,
  orderStatusMeta,
  orderTypeMeta,
  prescriptionStatusMeta
} from './status'

describe('workflow status helpers', () => {
  it('maps appointment statuses to readable labels and tag types', () => {
    expect(appointmentStatusMeta('PENDING_PAYMENT')).toEqual({ label: '寰呯即璐?', type: 'warning' })
    expect(appointmentStatusMeta('PAID')).toEqual({ label: '寰呮帴璇?', type: 'primary' })
    expect(appointmentStatusMeta('COMPLETED')).toEqual({ label: '宸插畬鎴?', type: 'success' })
    expect(appointmentStatusMeta('CANCELLED')).toEqual({ label: '宸插彇娑?', type: 'info' })
    expect(appointmentStatusMeta('UNKNOWN')).toEqual({ label: 'UNKNOWN', type: 'info' })
  })

  it('maps order and prescription statuses consistently', () => {
    expect(orderStatusMeta('UNPAID')).toEqual({ label: '寰呮敮浠?', type: 'warning' })
    expect(orderStatusMeta('PAID')).toEqual({ label: '宸叉敮浠?', type: 'success' })
    expect(orderTypeMeta('REGISTRATION')).toEqual({ label: '鎸傚彿璐?', type: 'primary' })
    expect(orderTypeMeta('PRESCRIPTION')).toEqual({ label: '澶勬柟璐?', type: 'success' })
    expect(prescriptionStatusMeta('PAID')).toEqual({ label: '寰呭鏍?', type: 'warning' })
    expect(prescriptionStatusMeta('APPROVED')).toEqual({ label: '寰呭彂鑽?', type: 'primary' })
    expect(prescriptionStatusMeta('DISPENSED')).toEqual({ label: '宸插彂鑽?', type: 'success' })
  })

  it('exposes allowed actions from states', () => {
    expect(canPayOrder({ status: 'UNPAID' })).toBe(true)
    expect(canPayOrder({ status: 'PAID' })).toBe(false)
    expect(canCancelAppointment({ status: 'PENDING_PAYMENT' })).toBe(true)
    expect(canCancelAppointment({ status: 'COMPLETED' })).toBe(false)
    expect(canApprovePrescription({ status: 'PAID' })).toBe(true)
    expect(canApprovePrescription({ status: 'PENDING_PAYMENT' })).toBe(false)
    expect(canDispensePrescription({ status: 'APPROVED' })).toBe(true)
    expect(canDispensePrescription({ status: 'DISPENSED' })).toBe(false)
  })
})
