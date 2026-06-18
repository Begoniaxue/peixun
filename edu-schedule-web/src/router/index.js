import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  {
    path: '/',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/admin',
    component: () => import('../layout/MainLayout.vue'),
    meta: { role: 'admin' },
    children: [
      { path: '', redirect: '/admin/course' },
      { path: 'course', name: 'AdminCourse', component: () => import('../views/admin/Course.vue') },
      { path: 'classroom', name: 'AdminClassroom', component: () => import('../views/admin/Classroom.vue') },
      { path: 'class-group', name: 'AdminClassGroup', component: () => import('../views/admin/ClassGroup.vue') },
      { path: 'student', name: 'AdminStudent', component: () => import('../views/admin/Student.vue') },
      { path: 'teacher', name: 'AdminTeacher', component: () => import('../views/admin/Teacher.vue') },
      { path: 'schedule', name: 'AdminSchedule', component: () => import('../views/admin/Schedule.vue') },
      { path: 'leave-approval', name: 'AdminLeaveApproval', component: () => import('../views/admin/LeaveApproval.vue') }
    ]
  },
  {
    path: '/teacher',
    component: () => import('../layout/MainLayout.vue'),
    meta: { role: 'teacher' },
    children: [
      { path: '', redirect: '/teacher/my-schedule' },
      { path: 'my-schedule', name: 'TeacherMySchedule', component: () => import('../views/teacher/MySchedule.vue') },
      { path: 'attendance', name: 'TeacherAttendance', component: () => import('../views/teacher/Attendance.vue') },
      { path: 'homework', name: 'TeacherHomework', component: () => import('../views/teacher/Homework.vue') },
      { path: 'leave-request', name: 'TeacherLeaveRequest', component: () => import('../views/teacher/LeaveRequest.vue') },
      { path: 'hour-consumption', name: 'TeacherHourConsumption', component: () => import('../views/teacher/HourConsumption.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.path === '/') {
    next()
    return
  }

  if (!userStore.token) {
    next('/')
    return
  }

  const requiredRole = to.matched.find(r => r.meta?.role)?.meta?.role
  if (requiredRole && userStore.role !== requiredRole) {
    next(userStore.role === 'admin' ? '/admin' : '/teacher')
    return
  }

  next()
})

export default router
