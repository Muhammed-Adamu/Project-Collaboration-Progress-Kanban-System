<template>
  <div>
    <div class="board-head">
      <div class="progress-wrap">
        <span class="progress-label">Completed</span>
        <el-progress :percentage="completion" :stroke-width="12" class="progress-bar" />
      </div>
      <div class="head-actions">
        <el-select v-model="priorityFilter" placeholder="All priorities" clearable class="filter">
          <el-option label="High" value="HIGH" />
          <el-option label="Medium" value="MEDIUM" />
          <el-option label="Low" value="LOW" />
        </el-select>
        <el-button type="primary" size="small" @click="openCreate">New task</el-button>
      </div>
    </div>

    <div class="board">
      <div v-for="col in columns" :key="col.status" class="board-col">
        <div class="col-title">{{ col.label }}</div>
        <div v-for="task in col.tasks" :key="task.id" class="task-card" @click="openDetails(task)">
          <div class="task-head">
            <span class="task-title">{{ task.title }}</span>
            <el-tag :type="priorityType(task.priority)" size="small">{{ task.priority }}</el-tag>
          </div>
          <div class="task-meta">{{ task.assigneeName }} - due {{ task.dueDate }}</div>
          <el-tag v-if="task.overdue" type="danger" size="small">Overdue</el-tag>
          <div class="task-actions">
            <el-button v-if="canMove(task, 'IN_PROGRESS')" size="small" @click.stop="move(task, 'IN_PROGRESS')">Start</el-button>
            <el-button v-if="canMove(task, 'COMPLETED')" size="small" type="success" @click.stop="move(task, 'COMPLETED')">Complete</el-button>
            <el-button v-if="canMove(task, 'TODO')" size="small" @click.stop="move(task, 'TODO')">Reopen</el-button>
            <el-button v-if="isLeader" size="small" type="danger" text @click.stop="removeTask(task)">Delete</el-button>
          </div>
        </div>
        <el-empty v-if="col.tasks.length === 0" :image-size="40" description="No tasks" />
      </div>
    </div>

    <el-dialog v-model="createVisible" title="New task" width="480px">
      <el-form :model="form" label-position="top">
        <el-form-item label="Title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="Description">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="Assignee">
          <el-select v-model="form.assigneeId" filterable placeholder="Select member">
            <el-option v-for="m in members" :key="m.userId" :label="m.realName" :value="m.userId" />
          </el-select>
        </el-form-item>
        <el-form-item label="Priority">
          <el-select v-model="form.priority">
            <el-option label="High" value="HIGH" />
            <el-option label="Medium" value="MEDIUM" />
            <el-option label="Low" value="LOW" />
          </el-select>
        </el-form-item>
        <el-form-item label="Start date">
          <el-date-picker v-model="form.startDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
        <el-form-item label="Due date">
          <el-date-picker v-model="form.dueDate" value-format="YYYY-MM-DD" type="date" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">Cancel</el-button>
        <el-button type="primary" :loading="saving" @click="submit">Create</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailVisible" :title="selectedTask ? selectedTask.title : 'Task'" width="560px">
      <template v-if="selectedTask">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="Assignee">{{ selectedTask.assigneeName }}</el-descriptions-item>
          <el-descriptions-item label="Priority">
            <el-tag :type="priorityType(selectedTask.priority)" size="small">{{ selectedTask.priority }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="Start">{{ selectedTask.startDate }}</el-descriptions-item>
          <el-descriptions-item label="Due">{{ selectedTask.dueDate }}</el-descriptions-item>
          <el-descriptions-item label="Status">{{ selectedTask.status }}</el-descriptions-item>
          <el-descriptions-item label="Description">{{ selectedTask.description || "No description" }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="isLeader" class="reassign-row">
          <el-select v-model="reassignUserId" placeholder="Reassign to" filterable class="reassign-select">
            <el-option v-for="m in members" :key="m.userId" :label="m.realName" :value="m.userId" />
          </el-select>
          <el-button type="primary" :loading="saving" @click="submitReassign">Reassign</el-button>
        </div>

        <el-divider>Activity timeline</el-divider>
        <el-timeline v-if="activities.length">
          <el-timeline-item v-for="a in activities" :key="a.id" :timestamp="formatTime(a.createdAt)">
            <span v-if="a.action === 'STATUS_CHANGED'">{{ a.actorName }} changed status from {{ a.fromValue }} to {{ a.toValue }}</span>
            <span v-else-if="a.action === 'ASSIGNEE_CHANGED'">{{ a.actorName }} reassigned from {{ a.fromValue }} to {{ a.toValue }}</span>
            <span v-else>{{ a.actorName }} created this task</span>
          </el-timeline-item>
        </el-timeline>
        <div v-else class="muted">No activity yet</div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { listTasks, createTask, updateTaskStatus, deleteTask, reassignTask, getTaskActivities } from "@/services/tasks"
import { listMembers } from "@/services/projects"
import { useAuthStore } from "@/stores/auth"

const props = defineProps({
  projectId: { type: [String, Number], required: true },
  leaderId: { type: Number, required: true }
})

const auth = useAuthStore()
const tasks = ref([])
const members = ref([])
const createVisible = ref(false)
const detailVisible = ref(false)
const saving = ref(false)
const priorityFilter = ref("")
const selectedTask = ref(null)
const activities = ref([])
const reassignUserId = ref(null)
const form = reactive({ title: "", description: "", assigneeId: null, priority: "MEDIUM", startDate: "", dueDate: "" })

const isLeader = computed(() => auth.user && Number(props.leaderId) === auth.user.id)

const completion = computed(() => {
  const total = tasks.value.length
  if (total === 0) return 0
  return Math.round((tasks.value.filter((t) => t.status === "COMPLETED").length / total) * 100)
})

const columns = computed(() => {
  const filtered = tasks.value.filter((t) => !priorityFilter.value || t.priority === priorityFilter.value)
  return [
    { status: "TODO", label: "To Do", tasks: filtered.filter((t) => t.status === "TODO") },
    { status: "IN_PROGRESS", label: "In Progress", tasks: filtered.filter((t) => t.status === "IN_PROGRESS") },
    { status: "COMPLETED", label: "Completed", tasks: filtered.filter((t) => t.status === "COMPLETED") }
  ]
})

function priorityType(priority) {
  if (priority === "HIGH") return "danger"
  if (priority === "MEDIUM") return "warning"
  return "info"
}

function formatTime(value) {
  if (!value) return ""
  return new Date(value).toLocaleString()
}

function canMove(task, status) {
  if (!auth.user) return false
  const canEdit = isLeader.value || task.assigneeId === auth.user.id
  if (!canEdit) return false
  if (status === "IN_PROGRESS") return task.status === "TODO"
  if (status === "COMPLETED") return task.status === "IN_PROGRESS"
  if (status === "TODO") return task.status === "COMPLETED"
  return false
}

async function load() {
  tasks.value = await listTasks(props.projectId)
}

async function openCreate() {
  form.title = ""
  form.description = ""
  form.assigneeId = null
  form.priority = "MEDIUM"
  form.startDate = ""
  form.dueDate = ""
  members.value = await listMembers(props.projectId)
  createVisible.value = true
}

async function submit() {
  saving.value = true
  try {
    await createTask(props.projectId, { ...form, assigneeId: Number(form.assigneeId) })
    createVisible.value = false
    ElMessage.success("Task created")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not create task")
  } finally {
    saving.value = false
  }
}

async function move(task, status) {
  try {
    await updateTaskStatus(props.projectId, task.id, status)
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not update task")
  }
}

async function removeTask(task) {
  try {
    await deleteTask(props.projectId, task.id)
    ElMessage.success("Task deleted")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not delete task")
  }
}

async function openDetails(task) {
  selectedTask.value = task
  reassignUserId.value = task.assigneeId
  detailVisible.value = true
  if (members.value.length === 0) {
    members.value = await listMembers(props.projectId)
  }
  try {
    activities.value = await getTaskActivities(props.projectId, task.id)
  } catch {
    activities.value = []
  }
}

async function submitReassign() {
  if (!selectedTask.value) return
  saving.value = true
  try {
    const updated = await reassignTask(props.projectId, selectedTask.value.id, Number(reassignUserId.value))
    ElMessage.success("Task reassigned")
    selectedTask.value = updated
    activities.value = await getTaskActivities(props.projectId, selectedTask.value.id)
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not reassign task")
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.board-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-bottom: 12px; flex-wrap: wrap; }
.progress-wrap { display: flex; align-items: center; gap: 10px; flex: 1; max-width: 420px; }
.progress-label { font-size: 13px; color: #606266; white-space: nowrap; }
.progress-bar { flex: 1; }
.head-actions { display: flex; align-items: center; gap: 10px; }
.filter { width: 150px; }
.board { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.board-col { background: #f0f2f5; border-radius: 8px; padding: 12px; min-height: 200px; }
.col-title { font-weight: 600; margin-bottom: 10px; color: #303133; }
.task-card { background: #fff; border-radius: 6px; padding: 10px; margin-bottom: 10px; box-shadow: 0 1px 2px rgba(0,0,0,0.06); cursor: pointer; }
.task-head { display: flex; align-items: center; justify-content: space-between; gap: 6px; }
.task-title { font-weight: 600; margin-bottom: 4px; }
.task-meta { font-size: 12px; color: #909399; margin: 6px 0; }
.task-actions { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
.reassign-row { display: flex; gap: 10px; margin: 14px 0; }
.reassign-select { flex: 1; }
.muted { color: #909399; padding: 8px 0; }
</style>
