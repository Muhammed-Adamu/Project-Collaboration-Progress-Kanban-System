<template>
  <div>
    <div class="page-head">
      <h2>My Projects</h2>
      <el-button type="primary" @click="openCreate">Create project</el-button>
    </div>

    <el-table :data="projects" v-loading="loading" @row-click="openProject" row-class-name="clickable-row">
      <el-table-column prop="name" label="Name" />
      <el-table-column prop="leaderName" label="Leader" />
      <el-table-column prop="memberCount" label="Members" width="110" />
      <el-table-column prop="createdAt" label="Created" width="220" />
    </el-table>

    <el-dialog v-model="createVisible" title="Create project" width="480px">
      <el-form :model="form" label-position="top">
        <el-form-item label="Name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" @click="submit">Create</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue"
import { useRouter } from "vue-router"
import { ElMessage } from "element-plus"
import { listProjects, createProject } from "@/services/projects"

const router = useRouter()
const projects = ref([])
const loading = ref(false)
const createVisible = ref(false)
const saving = ref(false)
const form = reactive({ name: "", description: "" })

async function load() {
  loading.value = true
  try {
    projects.value = await listProjects()
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.name = ""
  form.description = ""
  createVisible.value = true
}

function openProject(row) {
  router.push(`/projects/${row.id}`)
}

async function submit() {
  saving.value = true
  try {
    const project = await createProject({ ...form })
    createVisible.value = false
    ElMessage.success("Project created")
    router.push(`/projects/${project.id}`)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not create project")
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
</style>
