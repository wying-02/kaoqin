import request from './request'

export function exportAttendanceReport(params) {
  return request({
    url: '/reports/attendance/export',
    method: 'get',
    params,
    responseType: 'arraybuffer'
  })
}
