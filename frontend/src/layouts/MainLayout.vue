<template>
  <el-container class="app-shell">
    <el-aside width="220px" class="sidebar">
      <div class="brand">
        <div class="brand-mark">K</div>
        <div class="brand-name">Kanban System</div>
      </div>
      <el-menu :default-active="$route.path" router background-color="transparent" text-color="#b7c1d1" active-text-color="#ffffff">
        <el-menu-item index="/">
          <el-icon><Grid /></el-icon>
          <span>Dashboard</span>
        </el-menu-item>
        <el-menu-item index="/projects">
          <el-icon><Folder /></el-icon>
          <span>My Projects</span>
        </el-menu-item>
        <el-menu-item index="/tasks">
          <el-icon><List /></el-icon>
          <span>My Tasks</span>
        </el-menu-item>
        <el-menu-item index="/profile">
          <el-icon><User /></el-icon>
          <span>Profile</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-title">Workspace</div>
        <div class="topbar-actions">
          <el-popover v-if="auth.user" placement="bottom-end" :width="340" trigger="click" @show="loadNotifications">
            <template #reference>
              <span class="bell">
                <el-badge :value="unread" :hidden="unread === 0">
                  <el-icon size="18"><Bell /></el-icon>
                </el-badge>
              </span>
            </template>
            <div class="bell-head">
              <strong>Notifications</strong>
              <el-button size="small" text type="primary" @click="markAllRead">Mark all read</el-button>
            </div>
            <div v-if="notifications.length === 0" class="bell-empty">No notifications</div>
            <div v-for="n in notifications" :key="n.id" class="bell-item" :class="{ unread: !n.read }">
              <div>{{ n.message }}</div>
              <div class="bell-time">{{ formatTime(n.createdAt) }}</div>
            </div>
          </el-popover>
          <span v-if="auth.user" class="user-name">{{ auth.user.realName }}</span>
          <el-button v-if="auth.user" size="small" @click="signOut">Sign out</el-button>
          <el-tag :type="statusTagType" effect="light" round>Backend: {{ backendStatus }}</el-tag>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue"
import { Grid, Folder, List, User, Bell } from "@element-plus/icons-vue"
import { useRouter } from "vue-router"
import { useAppStore } from "@/stores/app"
import { useAuthStore } from "@/stores/auth"
import { listNotifications, unreadCount, markAllNotificationsRead } from "@/services/notifications"

const appStore = useAppStore()
const auth = useAuthStore()
const router = useRouter()

const backendStatus = computed(() => appStore.backendStatus)
const statusTagType = computed(() => {
  if (appStore.backendStatus === "online") return "success"
  if (appStore.backendStatus === "offline") return "danger"
  return "info"
})

const unread = ref(0)
const notifications = ref([])
let pollTimer = null

async function loadUnread() {
  try {
    unread.value = await unreadCount()
  } catch {
    unread.value = 0
  }
}

async function loadNotifications() {
  try {
    notifications.value = await listNotifications()
  } catch {
    notifications.value = []
  }
}

async function markAllRead() {
  try {
    await markAllNotificationsRead()
    unread.value = 0
    await loadNotifications()
  } catch {
    /* ignore */
  }
}

function formatTime(value) {
  if (!value) return ""
  return new Date(value).toLocaleString()
}

async function signOut() {
  await auth.logout()
  router.push({ name: "login" })
}

onMounted(() => {
  loadUnread()
  pollTimer = setInterval(loadUnread, 30000)
})

onBeforeUnmount(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
.app-shell { min-height: 100vh; }
.sidebar { background-color: #1e2a3a; color: #ffffff; }
.brand { display: flex; align-items: center; gap: 10px; padding: 20px 18px; }
.brand-mark { width: 34px; height: 34px; border-radius: 8px; background-color: #409eff; color: #ffffff; font-weight: 700; display: flex; align-items: center; justify-content: center; }
.brand-name { font-weight: 600; font-size: 15px; }
.sidebar :deep(.el-menu) { border-right: none; }
.sidebar :deep(.el-menu-item.is-active) { background-color: rgba(64, 158, 255, 0.18); }
.topbar { display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #e4e7ed; background-color: #ffffff; }
.topbar-title { font-weight: 600; color: #303133; }
.topbar-actions { display: flex; align-items: center; gap: 12px; }
.bell { cursor: pointer; color: #606266; display: inline-flex; align-items: center; }
.bell-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 8px; }
.bell-empty { color: #909399; padding: 8px 0; text-align: center; }
.bell-item { padding: 8px 4px; border-bottom: 1px solid #f0f0f0; }
.bell-item.unread { font-weight: 600; }
.bell-time { color: #909399; font-size: 12px; margin-top: 2px; }
.user-name { color: #606266; font-size: 14px; }
.content { background-color: #f5f7fa; }
</style>
