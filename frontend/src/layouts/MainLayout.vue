<template>
  <el-container class="app-shell">
    <el-aside width="220px" class="sidebar">
      <div class="brand">
        <div class="brand-mark">K</div>
        <div class="brand-name">Kanban System</div>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="transparent"
        text-color="#b7c1d1"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/">
          <el-icon><Grid /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/projects" disabled>
          <el-icon><Folder /></el-icon>
          <span>My Projects</span>
        </el-menu-item>
        <el-menu-item index="/tasks" disabled>
          <el-icon><List /></el-icon>
          <span>My Tasks</span>
        </el-menu-item>
        <el-menu-item index="/documents" disabled>
          <el-icon><Document /></el-icon>
          <span>Documents</span>
        </el-menu-item>
        <el-menu-item index="/reports" disabled>
          <el-icon><DataAnalysis /></el-icon>
          <span>Reports</span>
        </el-menu-item>
        <el-menu-item index="/settings" disabled>
          <el-icon><Setting /></el-icon>
          <span>Settings</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-title">Workspace</div>
        <div class="topbar-actions">
          <span v-if="auth.user" class="user-name">{{ auth.user.realName }}</span>
          <el-button v-if="auth.user" size="small" @click="signOut">Sign out</el-button>
          <el-tag :type="statusTagType" effect="light" round>
            Backend: {{ backendStatus }}
          </el-tag>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { Grid, Folder, List, Document, DataAnalysis, Setting } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'

const appStore = useAppStore()
const auth = useAuthStore()
const router = useRouter()

const backendStatus = computed(() => appStore.backendStatus)
const statusTagType = computed(() => {
  if (appStore.backendStatus === 'online') return 'success'
  if (appStore.backendStatus === 'offline') return 'danger'
  return 'info'
})

async function signOut() {
  await auth.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.sidebar {
  background-color: #1e2a3a;
  color: #ffffff;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px 18px;
}

.brand-mark {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  background-color: #409eff;
  color: #ffffff;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-name {
  font-weight: 600;
  font-size: 15px;
}

.sidebar :deep(.el-menu) {
  border-right: none;
}

.sidebar :deep(.el-menu-item.is-active) {
  background-color: rgba(64, 158, 255, 0.18);
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e4e7ed;
  background-color: #ffffff;
}

.topbar-title {
  font-weight: 600;
  color: #303133;
}

.topbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  color: #606266;
  font-size: 14px;
}

.content {
  background-color: #f5f7fa;
}
</style>
