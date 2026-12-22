<template>
  <div>
    <div class="page-head"><h2>My Tasks</h2></div>
    <el-table :data="tasks" v-loading="loading">
      <el-table-column prop="title" label="Task" />
      <el-table-column prop="projectName" label="Project" width="220" />
      <el-table-column label="Status" width="160">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)">{{ row.status }}</el-tag>
          <el-tag v-if="row.overdue" type="danger" size="small">Overdue</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="dueDate" label="Due" width="140" />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue"
import { listMyTasks } from "@/services/tasks"

const tasks = ref([])
const loading = ref(false)

function statusType(status) {
  if (status === "COMPLETED") return "success"
  if (status === "IN_PROGRESS") return "warning"
  return "info"
}

async function load() {
  loading.value = true
  try {
    tasks.value = await listMyTasks()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-head { margin-bottom: 16px; }
</style>
