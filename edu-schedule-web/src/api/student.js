import request from './index'

export function getStudentList(params) {
  return request.get('/api/student/list', { params })
}

export function getStudentById(id) {
  return request.get(`/api/student/${id}`)
}

export function addStudent(data) {
  return request.post('/api/student', data)
}

export function updateStudent(id, data) {
  return request.put(`/api/student/${id}`, data)
}

export function deleteStudent(id) {
  return request.delete(`/api/student/${id}`)
}

export function getStudentHours(id) {
  return request.get(`/api/student/${id}/hours`)
}
