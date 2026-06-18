import request from './index'

export function getHomeworkList(params) {
  return request.get('/api/homework/list', { params })
}

export function getHomeworkById(id) {
  return request.get(`/api/homework/${id}`)
}

export function addHomework(data) {
  return request.post('/api/homework', data)
}

export function updateHomework(id, data) {
  return request.put(`/api/homework/${id}`, data)
}

export function deleteHomework(id) {
  return request.delete(`/api/homework/${id}`)
}
