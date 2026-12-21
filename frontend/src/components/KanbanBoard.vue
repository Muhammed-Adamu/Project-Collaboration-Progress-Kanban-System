<template>
  <div>
    <div class="board-head">
      <div class="progress-wrap">
        <span class="progress-label">Completed</span>
        <el-progress :percentage="completion" :stroke-width="12" class="progress-bar" />
      </div>
      <el-button type="primary" size="small" @click="openCreate">New task</el-button>
    </div>

    <div class="board">
      <div v-for="col in columns" :key="col.status" class="board-col">
        <div class="col-title">{{ col.label }}</div>
        <div v-for="task in col.tasks" :key="task.id" class="task-card">
          <div class="task-title">{{ task.title }}</div>
          <div class="task-meta">{{ task.assigneeName }} - due {{ task.dueDate }}</div>
          <el-tag v-if="task.overdue" type="danger" size="small">Overdue</el-tag>
          <div class="task-actions">
            <el-button v-if="canMove(task, 'IN_PROGRESS')" size="small" @click="move(task, 'IN_PROGRESS')">Start</el-button>
            <el-button v-if="canMove(task, 'COMPLETED')" size="small" type="success" @click="move(task, 'COMPLETED')">Complete</el-button>
            <el-button v-if="canMove(task, 'TODO')" size="small" @click="move(task, 'TODO')">Reopen</el-button>
            <el-button v-if="isLeader" size="small" type="danger" text @click="removeTask(task)">Delete</el-button>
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
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { listTasks, createTask, updateTaskStatus, deleteTask } from "@/services/tasks"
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
const saving = ref(false)
const form = reactive({ title: "", description: "", assigneeId: null, startDate: "", dueDate: "" })

const isLeader = computed(() => auth.user && Number(props.leaderId) === auth.user.id)

const columns = computed(() => [
  { status: "TODO", label: "To Do", tasks: tasks.value.filter((t) => t.status === "TODO") },
  { status: "IN_PROGRESS", label: "In Progress", tasks: tasks.value.filter((t) => t.status === "IN_PROGRESS") },
  { status: "COMPLETED", label: "Completed", tasks: tasks.value.filter((t) => t.status === "COMPLETED") }
])

const completion = computed(() => {
  const total = tasks.value.length
  if (total === 0) return 0
  return Math.round((tasks.value.filter((t) => t.status === "COMPLETED").length / total) * 100)
})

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

onMounted(load)
</script>

<style scoped>
.board-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.progress-wrap { display: flex; align-items: center; gap: 10px; flex: 1; max-width: 420px; }
.progress-label { font-size: 13px; color: #606266; white-space: nowrap; }
.progress-bar { flex: 1; }
.board { display: grid; grid-template-columns: repeat(3, 1fr); gap: 16px; }
.board-col { background: #f0f2f5; border-radius: 8px; padding: 12px; min-height: 200px; }
.col-title { font-weight: 600; margin-bottom: 10px; color: #303133; }
.task-card { background: #fff; border-radius: 6px; padding: 10px; margin-bottom: 10px; box-shadow: 0 1px 2px rgba(0,0,0,0.06); }
.task-title { font-weight: 600; margin-bottom: 4px; }
.task-meta { font-size: 12px; color: #909399; margin-bottom: 6px; }
.task-actions { display: flex; flex-wrap: wrap; gap: 6px; margin-top: 8px; }
</style>
