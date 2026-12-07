import { createRouter, createWebHistory } from 'vue-router'
import LeaveList from '../views/leave/leave101001sc00/leave101001sc00.vue'
import LeaveNew from '../views/leave/leave101002sc00/leave101002sc00.vue'
import NotFoundView from '../views/NotFoundView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/leave/leave-list'
    },
    {
      path: '/leave/leave-list',
      name: 'leave-list',
      component: LeaveList
    },
    {
      path: '/leave/new',
      name: 'leave-new',
      component: LeaveNew
    },
    {
      path: '/leave/detail/:id',
      name: 'request-detail',
      component: LeaveList
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: NotFoundView
    }
  ]
})

export default router
