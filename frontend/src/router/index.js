import { createRouter, createWebHistory } from 'vue-router'
import LeaveList from '../views/leave/leave101001sc00/leave101001sc00.vue'
import LeaveNew from '../views/leave/leave101002sc00/leave101002sc00.vue'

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
      path: '/:pathMatch(.*)*',
      redirect: '/leave/leave-list'
    }
  ]
})

export default router
