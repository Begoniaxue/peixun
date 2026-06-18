import request from './index'

export function login(data) {
  return request.post('/api/auth/login', data)
}

export function getUserInfo() {
  return request.get('/api/auth/userinfo')
}
