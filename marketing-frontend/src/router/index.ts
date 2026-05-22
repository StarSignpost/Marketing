import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    // C 端路由（独立布局）
    {
      path: '/c',
      component: () => import('@/layouts/ClientLayout.vue'),
      children: [
        {
          path: 'lottery/:activityId',
          name: 'CLottery',
          component: () => import('@/views/c/LotteryPage.vue'),
          meta: { title: '抽奖活动' },
        },
      ],
    },
    // 管理后台路由
    {
      path: '/',
      component: () => import('@/layouts/AdminLayout.vue'),
      redirect: '/dashboard',
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/dashboard/DashboardView.vue'),
          meta: { title: '数据看板', icon: 'DataBoard' },
        },
        {
          path: 'activity',
          name: 'ActivityList',
          component: () => import('@/views/activity/ActivityList.vue'),
          meta: { title: '活动管理', icon: 'Calendar' },
        },
        {
          path: 'activity/create',
          name: 'ActivityCreate',
          component: () => import('@/views/activity/ActivityCreate.vue'),
          meta: { title: '创建活动', hidden: true },
        },
        {
          path: 'activity/:id',
          name: 'ActivityDetail',
          component: () => import('@/views/activity/ActivityDetail.vue'),
          meta: { title: '活动详情', hidden: true },
        },
        {
          path: 'lottery',
          name: 'LotteryManage',
          component: () => import('@/views/lottery/LotteryManage.vue'),
          meta: { title: '抽奖管理', icon: 'Present' },
        },
        {
          path: 'ai-assistant',
          name: 'AiAssistant',
          component: () => import('@/views/ai/AiAssistant.vue'),
          meta: { title: 'AI 助手', icon: 'MagicStick' },
        },
      ],
    },
  ],
})

export default router
