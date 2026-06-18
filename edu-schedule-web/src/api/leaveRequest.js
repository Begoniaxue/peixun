import request from './index'

export function getLeaveRequestList(params) {
  return request.get('/api/leave-request/list', { params })
}

export function addLeaveRequest(data) {
  return request.post('/api/leave-request', data)
}

export function approveLeaveRequest(id, data) {
  return request.put(`/api/leave-request/${id}/approve`, data)
}

export function rejectLeaveRequest(id, data) {
  return request.put(`/api/leave-request/${id}/reject`, data)
}
