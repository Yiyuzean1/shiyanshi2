type LabelDict = Record<string, string>

const reservationTypeLabels: LabelDict = {
  LAB: '实验室预约',
  EQUIPMENT: '设备单台预约',
  EQUIPMENT_SET: '设备套组预约'
}

const reservationStatusLabels: LabelDict = {
  PENDING_L1: '待教师初审',
  PENDING_L2: '待管理员终审',
  APPROVED: '已通过',
  REJECTED: '已驳回',
  CANCELLED: '已取消',
  EXPIRED: '已过期'
}

const equipmentTypeLabels: LabelDict = {
  SINGLE: '单台设备',
  SET: '套组设备'
}

const equipmentStatusLabels: LabelDict = {
  AVAILABLE: '可用',
  IN_USE: '使用中',
  MAINTAINING: '维修中',
  BROKEN: '故障'
}

const repairStatusLabels: LabelDict = {
  REPORTED: '已上报',
  PROCESSING: '处理中',
  RESOLVED: '已修复',
  CLOSED: '已关闭'
}

const maintenanceStatusLabels: LabelDict = {
  PENDING: '待处理',
  DONE: '已完成'
}

const notificationTypeLabels: LabelDict = {
  RESERVATION_APPROVAL: '预约通过',
  RESERVATION_REJECT: '预约驳回',
  RESERVATION_STATUS_CHANGE: '预约状态变更',
  CHECKIN: '签到通知',
  REPAIR: '报修通知'
}

const roleLabels: LabelDict = {
  STUDENT: '学生',
  TEACHER: '教师',
  ADMIN: '管理员'
}

const checkinMethodLabels: LabelDict = {
  NORMAL: '正常签到',
  QR: '扫码签到'
}

function toLabel(dict: LabelDict, value?: string | null) {
  if (!value) return '-'
  return dict[value] || value
}

export const enumLabels = {
  reservationType: reservationTypeLabels,
  reservationStatus: reservationStatusLabels,
  equipmentType: equipmentTypeLabels,
  equipmentStatus: equipmentStatusLabels,
  repairStatus: repairStatusLabels,
  maintenanceStatus: maintenanceStatusLabels,
  notificationType: notificationTypeLabels,
  role: roleLabels,
  checkinMethod: checkinMethodLabels
}

export const reservationTypeText = (value?: string | null) => toLabel(reservationTypeLabels, value)
export const reservationStatusText = (value?: string | null) => toLabel(reservationStatusLabels, value)
export const equipmentTypeText = (value?: string | null) => toLabel(equipmentTypeLabels, value)
export const equipmentStatusText = (value?: string | null) => toLabel(equipmentStatusLabels, value)
export const repairStatusText = (value?: string | null) => toLabel(repairStatusLabels, value)
export const maintenanceStatusText = (value?: string | null) => toLabel(maintenanceStatusLabels, value)
export const notificationTypeText = (value?: string | null) => toLabel(notificationTypeLabels, value)
export const roleText = (value?: string | null) => toLabel(roleLabels, value)
export const checkinMethodText = (value?: string | null) => toLabel(checkinMethodLabels, value)
