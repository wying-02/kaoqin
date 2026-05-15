import request from './request'

export function getLeavePage(params) {
  return request({
    url: '/leave/page',
    method: 'get',
    params
  })
}

export function getLeaveById(id) {
  return request({
    url: `/leave/${id}`,
    method: 'get'
  })
}

export function getLeavesByStudent(studentId) {
  return request({
    url: `/leave/student/${studentId}`,
    method: 'get'
  })
}

export function getPendingLeavesByTeacher(teacherId) {
  return request({
    url: `/leave/pending/teacher/${teacherId}`,
    method: 'get'
  })
}

export function saveLeave(data) {
  return request({
    url: '/leave',
    method: 'post',
    data
  })
}

export function approveLeave(id, teacherId, comment) {
  return request({
    url: `/leave/${id}/approve`,
    method: 'put',
    params: { teacherId, comment }
  })
}

export function rejectLeave(id, teacherId, comment) {
  return request({
    url: `/leave/${id}/reject`,
    method: 'put',
    params: { teacherId, comment }
  })
}

export function deleteLeave(id) {
  return request({
    url: `/leave/${id}`,
    method: 'delete'
  })
}
