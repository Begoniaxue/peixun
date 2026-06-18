import request from './index'

export function getHourConsumptionList(params) {
  return request.get('/api/hour-consumption/list', { params })
}

export function addHourConsumption(data) {
  return request.post('/api/hour-consumption', data)
}

export function updateHourConsumption(id, data) {
  return request.put(`/api/hour-consumption/${id}`, data)
}
