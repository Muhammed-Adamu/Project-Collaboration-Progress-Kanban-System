<template>
  <div v-if="project">
    <el-card shadow="never" class="section-card">
      <div class="project-head">
        <div>
          <h2>{{ project.name }}</h2>
          <p class="muted">{{ project.description || "No description" }}</p>
        </div>
        <div class="meta">
          <el-tag>Leader: {{ project.leaderName }}</el-tag>
          <el-tag type="info">{{ project.memberCount }} members</el-tag>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header><span>Board</span></template>
      <kanban-board :project-id="projectId" :leader-id="project.leaderId" />
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header>
        <div class="card-head">
          <span>Members</span>
          <el-button v-if="isLeader" type="primary" size="small" @click="openAdd">Add member</el-button>
        </div>
      </template>

      <el-table :data="members" v-loading="loading">
        <el-table-column prop="realName" label="Name" />
        <el-table-column prop="username" label="Username" />
        <el-table-column label="Role" width="190">
          <template #default="{ row }">
            <el-select v-if="isLeader" :model-value="row.role" size="small" @change="(val) => changeRole(row, val)">
              <el-option label="Leader" value="LEADER" />
              <el-option label="Member" value="MEMBER" />
              <el-option label="Advisor" value="ADVISOR" />
            </el-select>
            <el-tag v-else>{{ row.role }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column width="110">
          <template #default="{ row }">
            <el-button v-if="isLeader && row.userId !== project.leaderId" size="small" type="danger" text @click="remove(row)">Remove</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="addVisible" title="Add member" width="420px">
      <el-form label-position="top">
        <el-form-item label="User">
          <el-select v-model="newMember.userId" filterable placeholder="Select a user">
            <el-option v-for="u in users" :key="u.id" :label="`${u.realName} (${u.username})`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="Role">
          <el-select v-model="newMember.role">
            <el-option label="Member" value="MEMBER" />
            <el-option label="Advisor" value="ADVISOR" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" @click="submitAdd">Add</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { useRoute } from "vue-router"
import { ElMessage } from "element-plus"
import { getProject, listMembers, addMember, updateMemberRole, removeMember } from "@/services/projects"
import { listUsers } from "@/services/users"
import { useAuthStore } from "@/stores/auth"
import KanbanBoard from "@/components/KanbanBoard.vue"

const route = useRoute()
const auth = useAuthStore()

const projectId = route.params.id
const project = ref(null)
const members = ref([])
const users = ref([])
const loading = ref(false)
const saving = ref(false)
const addVisible = ref(false)
const newMember = reactive({ userId: null, role: "MEMBER" })

const isLeader = computed(() => auth.user && project.value && project.value.leaderId === auth.user.id)

async function load() {
  loading.value = true
  try {
    project.value = await getProject(projectId)
    members.value = await listMembers(projectId)
  } finally {
    loading.value = false
  }
}

async function openAdd() {
  newMember.userId = null
  newMember.role = "MEMBER"
  users.value = await listUsers()
  addVisible.value = true
}

async function submitAdd() {
  saving.value = true
  try {
    await addMember(projectId, { ...newMember })
    addVisible.value = false
    ElMessage.success("Member added")
    members.value = await listMembers(projectId)
    project.value = await getProject(projectId)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not add member")
  } finally {
    saving.value = false
  }
}

async function changeRole(row, role) {
  try {
    await updateMemberRole(projectId, row.userId, role)
    ElMessage.success("Role updated")
    members.value = await listMembers(projectId)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not update role")
  }
}

async function remove(row) {
  try {
    await removeMember(projectId, row.userId)
    ElMessage.success("Member removed")
    members.value = await listMembers(projectId)
    project.value = await getProject(projectId)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not remove member")
  }
}

onMounted(load)
</script>

<style scoped>
.section-card { margin-bottom: 20px; }
.project-head { display: flex; justify-content: space-between; align-items: flex-start; }
.muted { color: #909399; }
.card-head { display: flex; justify-content: space-between; align-items: center; }
</style>
