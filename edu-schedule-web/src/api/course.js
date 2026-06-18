import request from './index'

export function getCourseList(params) {
  return request.get('/api/course/list', { params })
}

export function getCourseById(id) {
  return request.get(`/api/course/${id}`)
}

export function addCourse(data) {
  return request.post('/api/course', data)
}

export function updateCourse(id, data) {
  return request.put(`/api/course/${id}`, data)
}

export function deleteCourse(id) {
  return request.delete(`/api/course/${id}`)
}
