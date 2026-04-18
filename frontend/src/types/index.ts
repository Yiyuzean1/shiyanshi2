export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export type Role = 'STUDENT' | 'TEACHER' | 'ADMIN'

export interface LoginResponse {
  accessToken: string
  refreshToken: string
  userId: number
  accountNo: string
  username: string
  role: Role
}

export interface UserProfile {
  userId: number
  accountNo: string
  username: string
  role: Role
  subject?: string
  phone?: string
  address?: string
  gender?: string
  birthday?: string
  avatarUrl?: string
}

export interface Lab {
  id: number
  name: string
  ownerTeacherId?: number
  subject?: string
  location: string
  capacity: number
  status: string
  description?: string
}

export interface Equipment {
  id: number
  name: string
  code: string
  ownerTeacherId?: number
  subject?: string
  labId: number
  type: string
  status: string
  isSet: boolean
  setName?: string
  description?: string
  imageUrl?: string
}

export interface Reservation {
  id: number
  studentId: number
  studentName: string
  reservationType: string
  labId?: number
  labName?: string
  equipmentSetId?: number
  reservationDate: string
  startSlot: number
  endSlot: number
  status: string
  reason?: string
  equipmentIds: number[]
  createdAt: string
}

export interface EquipmentSet {
  id: number
  name: string
  ownerTeacherId?: number
  subject?: string
  labId: number
  status: string
  description?: string
  equipmentIds: number[]
}

export interface LabAvailability {
  labId: number
  labName: string
  location: string
  subject?: string
  occupied: boolean
  reservationId?: number
  reserverName?: string
}

export interface MaintenanceRecord {
  id: number
  equipmentId: number
  equipmentName: string
  maintainerId: number
  maintainerName: string
  maintenanceDate: string
  nextMaintenanceDate?: string
  content: string
  status: string
  createdAt: string
}

export interface CheckinTokenResult {
  token: string
  expireAt: string
  qrBase64: string
  qrLink: string
}

export interface CheckinRecordItem {
  id: number
  reservationId: number
  reservationName?: string
  studentId: number
  studentName?: string
  checkinTime: string
  checkinMethod: string
  remark?: string
}

export interface CheckinRecordQrResult {
  link: string
  qrBase64: string
}

export interface RepairOrder {
  id: number
  reporterId: number
  equipmentId: number
  description: string
  imageUrl?: string
  status: string
  processorId?: number
  processNote?: string
  createdAt: string
}

export interface NotificationItem {
  id: number
  type: string
  title: string
  content: string
  readFlag: boolean
  createdAt: string
}

export interface DashboardStats {
  dates: string[]
  reservationCounts: number[]
  equipmentUsageRates: number[]
  exceptionCounts: number[]
  approvalAvgHours: number[]
}
