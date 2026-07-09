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
    expect(appointmentStatusMeta('PENDING_PAYMENT')).toEqual({ label: '待缴费', type: 'warning' })
    expect(appointmentStatusMeta('PAID')).toEqual({ label: '待接诊', type: 'primary' })
    expect(appointmentStatusMeta('COMPLETED')).toEqual({ label: '已完成', type: 'success' })
    expect(appointmentStatusMeta('CANCELLED')).toEqual({ label: '已取消', type: 'info' })
    expect(appointmentStatusMeta('UNKNOWN')).toEqual({ label: 'UNKNOWN', type: 'info' })
  })

  it('maps order and prescription statuses consistently', () => {
    expect(orderStatusMeta('UNPAID')).toEqual({ label: '待支付', type: 'warning' })
    expect(orderStatusMeta('PAID')).toEqual({ label: '已支付', type: 'success' })
    expect(orderStatusMeta('CANCELLED')).toEqual({ label: '已取消', type: 'info' })
    expect(orderTypeMeta('REGISTRATION')).toEqual({ label: '挂号费', type: 'primary' })
    expect(orderTypeMeta('PRESCRIPTION')).toEqual({ label: '处方费', type: 'success' })
    expect(prescriptionStatusMeta('PENDING_PAYMENT')).toEqual({ label: '待支付', type: 'warning' })
    expect(prescriptionStatusMeta('PAID')).toEqual({ label: '待审核', type: 'warning' })
    expect(prescriptionStatusMeta('APPROVED')).toEqual({ label: '待发药', type: 'primary' })
    expect(prescriptionStatusMeta('DISPENSED')).toEqual({ label: '已发药', type: 'success' })
    expect(prescriptionStatusMeta('REJECTED')).toEqual({ label: '已驳回', type: 'danger' })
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
