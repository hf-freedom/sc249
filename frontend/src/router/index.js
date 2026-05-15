import Vue from 'vue'
import Router from 'vue-router'
import CourseList from '@/components/CourseList'
import StudentSelection from '@/components/StudentSelection'
import TeacherManage from '@/components/TeacherManage'
import Statistics from '@/components/Statistics'

Vue.use(Router)

export default new Router({
  mode: 'hash',
  routes: [
    {
      path: '/',
      redirect: '/courses'
    },
    {
      path: '/courses',
      name: 'CourseList',
      component: CourseList
    },
    {
      path: '/selection',
      name: 'StudentSelection',
      component: StudentSelection
    },
    {
      path: '/manage',
      name: 'TeacherManage',
      component: TeacherManage
    },
    {
      path: '/statistics',
      name: 'Statistics',
      component: Statistics
    }
  ]
})
