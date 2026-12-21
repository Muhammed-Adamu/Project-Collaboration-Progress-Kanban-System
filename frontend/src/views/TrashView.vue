<template>
  <div>
    <div class="page-head">
      <h2>Trash</h2>
      <router-link to="/projects">
        <el-button>Back to projects</el-button>
      </router-link>
    </div>

    <el-table :data="projects" v-loading="loading">
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="leaderName" label="Leader" />
      <el-table-column prop="createdAt" label="Created" width="220" />
      <el-table-column width="260">
        <template #default="{ row }">
          <el-button size="small" type="primary" @click="restore(row)">Restore</el-button>
          <el-button size="small" type="danger" text @click="destroy(row)">Delete forever</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue"
import { ElMessage, ElMessageBox } from "element-plus"
import { listTrash, restoreProject, permanentDeleteProject } from "@/services/projects"

const projects = ref([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    projects.value = await listTrash()
  } finally {
    loading.value = false
  }
}

async function restore(row) {
  try {
    await restoreProject(row.id)
    ElMessage.success("Project restored")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not restore project")
  }
}

async function destroy(row) {
  try {
    await ElMessageBox.confirm(`Permanently delete ${row.name}? This cannot be undone.`, "Delete forever", { type: "warning" })
  } catch {
    return
  }
  try {
    await permanentDeleteProject(row.id)
    ElMessage.success("Project deleted permanently")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not delete project")
  }
}

onMounted(load)
</script>

<style scoped>
.page-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 16px; }
</style>
