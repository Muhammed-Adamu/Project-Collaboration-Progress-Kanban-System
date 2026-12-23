<template>
  <div>
    <section class="welcome">
      <h1>Welcome back{{ auth.user ? ", " + auth.user.realName : "" }}</h1>
      <p>Here is your project activity at a glance.</p>
      <el-button type="primary" :loading="checking" @click="refresh">Refresh</el-button>
    </section>

    <el-row :gutter="16" class="stat-row">
      <el-col v-for="card in statCards" :key="card.label" :xs="12" :sm="12" :md="6">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="section-card">
      <template #header><span>Quick links</span></template>
      <div class="links">
        <router-link to="/projects"><el-button>My Projects</el-button></router-link>
        <router-link to="/tasks"><el-button>My Tasks</el-button></router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue"
import { useAppStore } from "@/stores/app"
import { useAuthStore } from "@/stores/auth"
import { getSummary } from "@/services/dashboard"

const appStore = useAppStore()
const auth = useAuthStore()
const checking = ref(false)
const summary = ref({ activeProjects: 0, openTasks: 0, completedTasks: 0, overdueTasks: 0 })

const statCards = computed(() => [
  { label: "Active projects", value: summary.value.activeProjects },
  { label: "Open tasks", value: summary.value.openTasks },
  { label: "Completed", value: summary.value.completedTasks },
  { label: "Overdue", value: summary.value.overdueTasks }
])

async function loadSummary() {
  summary.value = await getSummary()
}

async function refresh() {
  checking.value = true
  try {
    await Promise.all([appStore.checkHealth(), loadSummary()])
  } finally {
    checking.value = false
  }
}

onMounted(() => {
  appStore.checkHealth()
  loadSummary()
})
</script>

<style scoped>
.welcome { margin-bottom: 20px; }
.welcome h1 { margin: 0 0 8px; font-size: 24px; color: #303133; }
.welcome p { margin: 0 0 16px; color: #606266; }
.stat-row { margin-bottom: 20px; }
.stat-card { margin-bottom: 16px; }
.stat-label { color: #909399; font-size: 13px; margin-bottom: 6px; }
.stat-value { color: #303133; font-size: 26px; font-weight: 700; }
.links { display: flex; gap: 12px; }
</style>
