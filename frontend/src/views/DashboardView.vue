<template>
  <div>
    <section class="welcome">
      <h1>Welcome back{{ auth.user ? ', ' + auth.user.realName : '' }}</h1>
      <p>
        This is the Milestone 1 dashboard shell. Projects, tasks and charts are
        placeholders and will be wired to real data in later milestones.
      </p>
      <el-button type="primary" :loading="checking" @click="refresh">
        Check backend connection
      </el-button>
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
      <template #header>
        <span>Recent projects</span>
      </template>
      <el-empty description="No projects yet. Project creation arrives in Milestone 3." />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'

const appStore = useAppStore()
const auth = useAuthStore()
const checking = ref(false)

const statCards = computed(() => [
  { label: 'Active projects', value: '0' },
  { label: 'Open tasks', value: '0' },
  { label: 'Completed', value: '0' },
  { label: 'Overdue', value: '0' }
])

async function refresh() {
  checking.value = true
  try {
    await appStore.checkHealth()
  } finally {
    checking.value = false
  }
}

onMounted(() => {
  appStore.checkHealth()
})
</script>

<style scoped>
.welcome {
  margin-bottom: 20px;
}

.welcome h1 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #303133;
}

.welcome p {
  margin: 0 0 16px;
  color: #606266;
  max-width: 640px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-label {
  color: #909399;
  font-size: 13px;
  margin-bottom: 6px;
}

.stat-value {
  color: #303133;
  font-size: 26px;
  font-weight: 700;
}
</style>
