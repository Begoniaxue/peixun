import request from './index'

export function getAttendanceList(params) {
  return request.get('/api/attendance/list', { params })
}

export function submitAttendance(data) {
  return request.post('/api/attendance', data)
}

export function updateAttendance(id, data) {
  return request.put(`/api/attendance/${id}`, data)
}
