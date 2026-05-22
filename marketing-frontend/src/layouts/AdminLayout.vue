<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DataBoard,
  Calendar,
  Present,
  MagicStick,
  Fold,
  Expand,
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const isCollapse = ref(false)

const menuItems = [
  { path: '/dashboard', title: '数据看板', icon: DataBoard },
  { path: '/activity', title: '活动管理', icon: Calendar },
  { path: '/lottery', title: '抽奖管理', icon: Present },
  { path: '/ai-assistant', title: 'AI 助手', icon: MagicStick },
]

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/activity')) return '/activity'
  return path
})

function handleMenuSelect(path: string) {
  router.push(path)
}
</script>

<template>
  <el-container class="admin-layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="admin-aside">
      <div class="logo-area">
        <span v-if="!isCollapse" class="logo-text">营销平台</span>
        <span v-else class="logo-text-mini">M</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        @select="handleMenuSelect"
      >
        <el-menu-item
          v-for="item in menuItems"
          :key="item.path"
          :index="item.path"
        >
          <el-icon><component :is="item.icon" /></el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <el-icon
          class="collapse-btn"
          @click="isCollapse = !isCollapse"
        >
          <Fold v-if="!isCollapse" />
          <Expand v-else />
        </el-icon>
        <span class="page-title">{{ route.meta.title }}</span>
        <div class="header-right">
          <span class="user-info">管理员</span>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-aside {
  background-color: #304156;
  transition: width 0.3s;
  overflow: hidden;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #263445;
  color: #fff;
}

.logo-text {
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 2px;
}

.logo-text-mini {
  font-size: 22px;
  font-weight: 700;
}

.admin-header {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #ebeef5;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.collapse-btn:hover {
  color: #409eff;
}

.page-title {
  margin-left: 16px;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.header-right {
  margin-left: auto;
  display: flex;
  align-items: center;
}

.user-info {
  color: #606266;
  font-size: 14px;
}

.admin-main {
  background: #f5f7fa;
  padding: 20px;
}

:deep(.el-menu) {
  border-right: none;
}
</style>
