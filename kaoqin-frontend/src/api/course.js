import request from './request'

export function getCoursePage(params) {
  return request({
    url: '/courses/page',
    method: 'get',
    params: {
      pageNum: params.pageNum || 1,
      pageSize: params.pageSize || 10,
      semester: params.semester,
      keyword: params.keyword
    }
  })
}

export function getCourseById(id) {
  return request({
    url: `/courses/${id}`,
    method: 'get'
  })
}

export function getCoursesByTeacher(teacherId) {
  return request({
    url: `/courses/teacher/${teacherId}`,
    method: 'get'
  })
}

export function getCoursesBySemester(semester) {
  return request({
    url: `/courses/semester/${semester}`,
    method: 'get'
  })
}

export function saveCourse(data) {
  return request({
    url: '/courses',
    method: 'post',
    data
  })
}

export function deleteCourse(id) {
  return request({
    url: `/courses/${id}`,
    method: 'delete'
  })
}

export function getCourseStudents(courseId) {
  return request({
    url: `/courses/${courseId}/students`,
    method: 'get'
  })
}

export function addStudentToCourse(courseId, studentId) {
  return request({
    url: `/courses/${courseId}/students/${studentId}`,
    method: 'post'
  })
}

export function removeStudentFromCourse(courseId, studentId) {
  return request({
    url: `/courses/${courseId}/students/${studentId}`,
    method: 'delete'
  })
}

export function batchAddStudents(courseId, studentIds) {
  return request({
    url: `/courses/${courseId}/students`,
    method: 'post',
    data: studentIds
  })
}
