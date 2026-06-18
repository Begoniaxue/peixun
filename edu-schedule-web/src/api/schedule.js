import request from './index'

export function getScheduleList(params) {
  return request.get('/api/schedule/list', { params })
}

export function getScheduleById(id) {
  return request.get(`/api/schedule/${id}`)
}

export function addSchedule(data) {
  return request.post('/api/schedule', data)
}

export function updateSchedule(id, data) {
  return request.put(`/api/schedule/${id}`, data)
}

export function deleteSchedule(id) {
  return request.delete(`/api/schedule/${id}`)
}

export function getScheduleCalendar(params) {
  return request.get('/api/schedule/calendar', { params })
}

export function getMySchedule(params) {
  return request.get('/api/schedule/mine', { params })
}
