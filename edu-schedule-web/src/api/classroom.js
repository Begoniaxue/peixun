import request from './index'

export function getClassroomList(params) {
  return request.get('/api/classroom/list', { params })
}

export function getClassroomById(id) {
  return request.get(`/api/classroom/${id}`)
}

export function addClassroom(data) {
  return request.post('/api/classroom', data)
}

export function updateClassroom(id, data) {
  return request.put(`/api/classroom/${id}`, data)
}

export function deleteClassroom(id) {
  return request.delete(`/api/classroom/${id}`)
}

export function getClassroomOccupancy(id, params) {
  return request.get(`/api/classroom/${id}/occupancy`, { params })
}
