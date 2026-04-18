import { http, unwrap } from './http'
import type {
  CheckinRecordItem,
  CheckinRecordQrResult,
  CheckinTokenResult,
  DashboardStats,
  Equipment,
  EquipmentSet,
  Lab,
  LabAvailability,
  LoginResponse,
  MaintenanceRecord,
  NotificationItem,
  RepairOrder,
  Reservation,
  UserProfile
} from '../types'

export const api = {
  register(data: { accountNo: string; username: string; password: string; role: string; subject?: string }) {
    return unwrap(http.post('/api/auth/register', data))
  },
  login(data: { accountNo: string; password: string }) {
    return unwrap<LoginResponse>(http.post('/api/auth/login', data))
  },
  logout(refreshToken: string) {
    return unwrap(http.post('/api/auth/logout', { refreshToken }))
  },
  me() {
    return unwrap<UserProfile>(http.get('/api/users/me'))
  },
  updateMe(data: Partial<UserProfile>) {
    return unwrap(http.put('/api/users/me', data))
  },
  changePassword(data: { oldPassword: string; newPassword: string }) {
    return unwrap(http.put('/api/users/me/password', data))
  },
  labs() {
    return unwrap<Lab[]>(http.get('/api/labs'))
  },
  labAvailability(params: { date: string; startSlot: number; endSlot: number }) {
    return unwrap<LabAvailability[]>(http.get('/api/labs/availability', { params }))
  },
  equipments(params?: { labId?: number; keyword?: string }) {
    return unwrap<Equipment[]>(http.get('/api/equipments', { params }))
  },
  equipmentSets(labId?: number) {
    return unwrap<EquipmentSet[]>(http.get('/api/equipment-sets', { params: { labId } }))
  },
  createReservation(data: any) {
    return unwrap<Reservation>(http.post('/api/reservations', data))
  },
  checkReservationConflict(data: any) {
    return unwrap<{ conflict: boolean; message: string }>(http.post('/api/reservations/conflict-check', data))
  },
  myReservations() {
    return unwrap<Reservation[]>(http.get('/api/reservations/mine'))
  },
  reservationKanban() {
    return unwrap<Record<string, Reservation[]>>(http.get('/api/reservations/kanban'))
  },
  pendingL1() {
    return unwrap<Reservation[]>(http.get('/api/reservations/pending/l1'))
  },
  pendingL2() {
    return unwrap<Reservation[]>(http.get('/api/reservations/pending/l2'))
  },
  approveL1(id: number, data: { approved: boolean; comment?: string }) {
    return unwrap(http.put(`/api/reservations/${id}/approve-l1`, data))
  },
  approveL2(id: number, data: { approved: boolean; comment?: string }) {
    return unwrap(http.put(`/api/reservations/${id}/approve-l2`, data))
  },
  cancelReservation(id: number) {
    return unwrap(http.post(`/api/reservations/${id}/cancel`))
  },
  createCheckinToken(reservationId: number) {
    return unwrap<CheckinTokenResult>(http.post('/api/checkin/token', { reservationId }))
  },
  confirmCheckin(token: string) {
    return unwrap(http.post('/api/checkin/confirm', { token }))
  },
  checkinRecords(params?: { reservationId?: number; startTime?: string; endTime?: string }) {
    return unwrap<CheckinRecordItem[]>(http.get('/api/checkin/records', { params }))
  },
  checkinRecordQr(id: number) {
    return unwrap<CheckinRecordQrResult>(http.get(`/api/checkin/record/${id}/qr`))
  },
  createRepair(data: { equipmentId: number; description: string; imageUrl?: string }) {
    return unwrap<RepairOrder>(http.post('/api/repairs', data))
  },
  listRepairs(status?: string) {
    return unwrap<RepairOrder[]>(http.get('/api/repairs', { params: { status } }))
  },
  processRepair(id: number, data: { status: string; processNote?: string }) {
    return unwrap(http.put(`/api/repairs/${id}/process`, data))
  },
  upload(file: File) {
    const formData = new FormData()
    formData.append('file', file)
    return unwrap<{ url: string }>(http.post('/api/files/upload', formData))
  },
  notifications() {
    return unwrap<NotificationItem[]>(http.get('/api/notifications'))
  },
  readNotification(id: number) {
    return unwrap(http.put(`/api/notifications/${id}/read`))
  },
  dashboard() {
    return unwrap<DashboardStats>(http.get('/api/dashboard/stats'))
  },
  adminUsers(role?: string) {
    return unwrap<any[]>(http.get('/api/admin/users', { params: { role } }))
  },
  updateUserStatus(id: number, enabled: boolean) {
    return unwrap(http.put(`/api/admin/users/${id}/status`, { enabled }))
  },
  saveLab(data: Partial<Lab>) {
    return unwrap<Lab>(http.post('/api/admin/labs', data))
  },
  saveEquipment(data: Partial<Equipment>) {
    return unwrap<Equipment>(http.post('/api/admin/equipments', data))
  },
  updateEquipmentStatus(id: number, status: string) {
    return unwrap(http.post(`/api/admin/equipments/${id}/status`, { status }))
  },
  saveEquipmentSet(data: Partial<EquipmentSet>) {
    return unwrap<EquipmentSet>(http.post('/api/admin/equipment-sets', data))
  },
  maintenanceList(params?: { equipmentId?: number; status?: string }) {
    return unwrap<MaintenanceRecord[]>(http.get('/api/maintenances', { params }))
  },
  createMaintenance(data: {
    equipmentId: number
    maintenanceDate: string
    nextMaintenanceDate?: string
    content: string
    status?: string
  }) {
    return unwrap<MaintenanceRecord>(http.post('/api/maintenances', data))
  },
  updateMaintenanceStatus(id: number, status: string) {
    return unwrap(http.put(`/api/maintenances/${id}/status`, { status }))
  }
}
