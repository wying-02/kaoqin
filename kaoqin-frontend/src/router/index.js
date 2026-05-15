import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Layout from '../views/Layout.vue'
import Dashboard from '../views/Dashboard.vue'
import StudentManage from '../views/StudentManage.vue'
import TeacherManage from '../views/TeacherManage.vue'
import CourseManage from '../views/CourseManage.vue'
import AttendanceManage from '../views/AttendanceManage.vue'
import LeaveManage from '../views/LeaveManage.vue'
import ReportManage from '../views/ReportManage.vue'
import MyAttendance from '../views/MyAttendance.vue'
import MyLeave from '../views/MyLeave.vue'
import DeviceManage from '../views/DeviceManage.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/',
    component: Layout,
    redirect: (to) => {
      const user = localStorage.getItem('user')
      if (user) {
        const userInfo = JSON.parse(user)
        if (userInfo.role === 'student') {
          return '/my-attendance'
        }
      }
      return '/dashboard'
    },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: Dashboard,
        meta: { roles: ['admin', 'teacher'] }
      },
      {
        path: 'students',
        name: 'StudentManage',
        component: StudentManage,
        meta: { roles: ['admin'] }
      },
      {
        path: 'teachers',
        name: 'TeacherManage',
        component: TeacherManage,
        meta: { roles: ['admin'] }
      },
      {
        path: 'courses',
        name: 'CourseManage',
        component: CourseManage,
        meta: { roles: ['admin', 'teacher'] }
      },
      {
        path: 'attendance',
        name: 'AttendanceManage',
        component: AttendanceManage,
        meta: { roles: ['admin', 'teacher'] }
      },
      {
        path: 'leave',
        name: 'LeaveManage',
        component: LeaveManage,
        meta: { roles: ['admin', 'teacher'] }
      },
      {
        path: 'reports',
        name: 'ReportManage',
        component: ReportManage,
        meta: { roles: ['admin', 'teacher'] }
      },
      {
        path: 'my-attendance',
        name: 'MyAttendance',
        component: MyAttendance,
        meta: { roles: ['student'] }
      },
      {
        path: 'my-leave',
        name: 'MyLeave',
        component: MyLeave,
        meta: { roles: ['student'] }
      },
      {
        path: 'devices',
        name: 'DeviceManage',
        component: DeviceManage,
        meta: { roles: ['admin'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  // 未登录用户重定向到登录页
  if (to.path !== '/login' && !token) {
    next('/login')
    return
  }
  
  // 已登录用户访问登录页，重定向到对应首页
  if (to.path === '/login' && token) {
    const user = localStorage.getItem('user')
    if (user) {
      const userInfo = JSON.parse(user)
      if (userInfo.role === 'student') {
        next('/my-attendance')
        return
      }
    }
    next('/dashboard')
    return
  }
  
  // 检查角色权限
  const user = localStorage.getItem('user')
  if (user && to.meta && to.meta.roles) {
    const userInfo = JSON.parse(user)
    const allowedRoles = to.meta.roles
    
    // 如果当前用户角色不在允许列表中
    if (!allowedRoles.includes(userInfo.role)) {
      // 学生重定向到我的考勤
      if (userInfo.role === 'student') {
        next('/my-attendance')
        return
      }
      // 其他角色重定向到首页
      next('/dashboard')
      return
    }
  }
  
  next()
})

export default router
