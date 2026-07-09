const fallbackMeta = (status) => ({ label: status || '-', type: 'info' })

const appointmentStatuses = {
  PENDING_PAYMENT: { label: '寰呯即璐?', type: 'warning' },
  PAID: { label: '寰呮帴璇?', type: 'primary' },
  COMPLETED: { label: '宸插畬鎴?', type: 'success' },
  CANCELLED: { label: '宸插彇娑?', type: 'info' }
}

const orderStatuses = {
  UNPAID: { label: '寰呮敮浠?', type: 'warning' },
  PAID: { label: '宸叉敮浠?', type: 'success' },
  CANCELLED: { label: '宸插彇娑?', type: 'info' }
}

const orderTypes = {
  REGISTRATION: { label: '鎸傚彿璐?', type: 'primary' },
  PRESCRIPTION: { label: '澶勬柟璐?', type: 'success' }
}

const prescriptionStatuses = {
  PENDING_PAYMENT: { label: '寰呮敮浠?', type: 'warning' },
  PAID: { label: '寰呭鏍?', type: 'warning' },
  APPROVED: { label: '寰呭彂鑽?', type: 'primary' },
  DISPENSED: { label: '宸插彂鑽?', type: 'success' },
  REJECTED: { label: '宸查┏鍥?', type: 'danger' }
}

export function appointmentStatusMeta(status) {
  return appointmentStatuses[status] || fallbackMeta(status)
}

export function orderStatusMeta(status) {
  return orderStatuses[status] || fallbackMeta(status)
}

export function orderTypeMeta(type) {
  return orderTypes[type] || fallbackMeta(type)
}

export function prescriptionStatusMeta(status) {
  return prescriptionStatuses[status] || fallbackMeta(status)
}

export function canPayOrder(order) {
  return order?.status === 'UNPAID'
}

export function canCancelAppointment(appointment) {
  return appointment?.status === 'PENDING_PAYMENT'
}

export function canApprovePrescription(prescription) {
  return prescription?.status === 'PAID'
}

export function canDispensePrescription(prescription) {
  return prescription?.status === 'APPROVED'
}
