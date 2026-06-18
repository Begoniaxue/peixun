import request from './index'

export function getTeacherList(params) {
  return request.get('/api/teacher/list', { params })
}

export function getTeacherById(id) {
  return request.get(`/api/teacher/${id}`)
}

export function addTeacher(data) {
  return request.post('/api/teacher', data)
}

export function updateTeacher(id, data) {
  return request.put(`/api/teacher/${id}`, data)
}

export function deleteTeacher(id) {
  return request.delete(`/api/teacher/${id}`)
}
