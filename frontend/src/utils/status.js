const fallbackMeta = (status) => ({ label: status || '-', type: 'info' })

const appointmentStatuses = {
  PENDING_PAYMENT: { label: '待缴费', type: 'warning' },
  PAID: { label: '待接诊', type: 'primary' },
  COMPLETED: { label: '已完成', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

const orderStatuses = {
  UNPAID: { label: '待支付', type: 'warning' },
  PAID: { label: '已支付', type: 'success' },
  CANCELLED: { label: '已取消', type: 'info' }
}

const orderTypes = {
  REGISTRATION: { label: '挂号费', type: 'primary' },
  PRESCRIPTION: { label: '处方费', type: 'success' }
}

const prescriptionStatuses = {
  PENDING_PAYMENT: { label: '待支付', type: 'warning' },
  PAID: { label: '待审核', type: 'warning' },
  APPROVED: { label: '待发药', type: 'primary' },
  DISPENSED: { label: '已发药', type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' }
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
