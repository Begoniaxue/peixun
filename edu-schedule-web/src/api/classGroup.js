import request from './index'

export function getClassGroupList(params) {
  return request.get('/api/class-group/list', { params })
}

export function getClassGroupById(id) {
  return request.get(`/api/class-group/${id}`)
}

export function addClassGroup(data) {
  return request.post('/api/class-group', data)
}

export function updateClassGroup(id, data) {
  return request.put(`/api/class-group/${id}`, data)
}

export function deleteClassGroup(id) {
  return request.delete(`/api/class-group/${id}`)
}

export function assignStudents(id, data) {
  return request.post(`/api/class-group/${id}/assign`, data)
}
