import request from './request'

export function recordAttendanceByRfid(params) {
  return request({
    url: '/attendance/rfid',
    method: 'post',
    params
  })
}

export function recordAttendanceByStudentNo(params) {
  return request({
    url: '/attendance/student',
    method: 'post',
    params
  })
}

export function manualAttendance(params) {
  return request({
    url: '/attendance/manual',
    method: 'post',
    params
  })
}

export function getAttendancePage(params) {
  return request({
    url: '/attendance/page',
    method: 'get',
    params
  })
}

export function getAttendancesByCourseAndDate(courseId, date) {
  return request({
    url: `/attendance/course/${courseId}/date/${date}`,
    method: 'get'
  })
}

export function updateAttendanceStatus(id, status) {
  return request({
    url: `/attendance/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function getAttendanceReport(params) {
  return request({
    url: '/attendance/report',
    method: 'get',
    params
  })
}
