import request from './index'

export function getCourseList(params) {
  const query = {
    name: params.name,
    status: params.status,
    page: params.page || 1,
    size: params.pageSize || params.size || 10
  }
  return request.get('/api/course/list', { params: query })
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

export function updateCourseStatus(id, status) {
  return request.put(`/api/course/${id}/status`, null, { params: { status } })
}
