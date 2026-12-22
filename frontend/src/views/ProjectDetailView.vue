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
          <el-button v-if="isLeader" size="small" @click="openEdit">Edit</el-button>
          <el-button v-if="isLeader" size="small" type="danger" text @click="trashProject">Delete</el-button>
        </div>
      </div>
    </el-card>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="Board" name="board">
        <kanban-board :project-id="projectId" :leader-id="project.leaderId" />
      </el-tab-pane>

      <el-tab-pane label="Members" name="members">
        <div class="tab-head">
          <span class="muted">Manage who can access this project.</span>
          <el-button v-if="isLeader" type="primary" size="small" @click="openAdd">Add member</el-button>
        </div>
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
      </el-tab-pane>

      <el-tab-pane label="Documents" name="documents">
        <documents-panel :project-id="projectId" :leader-id="project.leaderId" />
      </el-tab-pane>

      <el-tab-pane label="Feedback" name="feedback">
        <feedback-panel :project-id="projectId" :leader-id="project.leaderId" />
      </el-tab-pane>

      <el-tab-pane label="Reports" name="reports">
        <charts-panel v-if="activeTab === 'reports'" :project-id="projectId" />
      </el-tab-pane>
    </el-tabs>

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

    <el-dialog v-model="editVisible" title="Edit project" width="480px">
      <el-form :model="editForm" label-position="top">
        <el-form-item label="Name">
          <el-input v-model="editForm.name" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="editForm.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" @click="submitEdit">Save</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { useRoute, useRouter } from "vue-router"
import { ElMessage, ElMessageBox } from "element-plus"
import { getProject, listMembers, addMember, updateMemberRole, removeMember, updateProject, deleteProject } from "@/services/projects"
import { listUsers } from "@/services/users"
import { useAuthStore } from "@/stores/auth"
import KanbanBoard from "@/components/KanbanBoard.vue"
import DocumentsPanel from "@/components/DocumentsPanel.vue"
import FeedbackPanel from "@/components/FeedbackPanel.vue"
import ChartsPanel from "@/components/ChartsPanel.vue"

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const projectId = route.params.id
const project = ref(null)
const members = ref([])
const users = ref([])
const loading = ref(false)
const saving = ref(false)
const activeTab = ref("board")
const addVisible = ref(false)
const newMember = reactive({ userId: null, role: "MEMBER" })
const editVisible = ref(false)
const editForm = reactive({ name: "", description: "" })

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

function openEdit() {
  editForm.name = project.value.name
  editForm.description = project.value.description || ""
  editVisible.value = true
}

async function submitEdit() {
  saving.value = true
  try {
    await updateProject(projectId, { ...editForm })
    editVisible.value = false
    ElMessage.success("Project updated")
    project.value = await getProject(projectId)
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not update project")
  } finally {
    saving.value = false
  }
}

async function trashProject() {
  try {
    await ElMessageBox.confirm("Move this project to the trash?", "Delete project", { type: "warning" })
  } catch {
    return
  }
  try {
    await deleteProject(projectId)
    ElMessage.success("Project moved to trash")
    router.push("/projects")
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not delete project")
  }
}

onMounted(load)
</script>

<style scoped>
.section-card { margin-bottom: 20px; }
.project-head { display: flex; justify-content: space-between; align-items: flex-start; }
.meta { display: flex; align-items: center; gap: 8px; }
.tab-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.muted { color: #909399; }
</style>
