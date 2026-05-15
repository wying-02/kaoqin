import request from './request'

export function getUserPage(params) {
  return request({
    url: '/users/page',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export function getUsersByRole(role) {
  return request({
    url: `/users/role/${role}`,
    method: 'get'
  })
}

export function saveUser(data) {
  return request({
    url: '/users',
    method: 'post',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/users/${id}`,
    method: 'delete'
  })
}

export function resetPassword(id) {
  return request({
    url: `/users/reset-password/${id}`,
    method: 'put'
  })
}

export function updatePassword(data) {
  return request({
    url: '/users/password',
    method: 'put',
    params: data
  })
}

export function getUserByRfid(rfidCard) {
  return request({
    url: `/users/rfid/${rfidCard}`,
    method: 'get'
  })
}

export function getUserByStudentNo(studentNo) {
  return request({
    url: `/users/student/${studentNo}`,
    method: 'get'
  })
}

// 新增：登录接口
export function login(data) {
  return request({
    url: '/users/login',
    method: 'post',
    data
  })
  }
