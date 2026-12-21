<template>
  <div>
    <div v-if="isAdvisor" class="feedback-form">
      <el-input v-model="content" type="textarea" :rows="3" placeholder="Leave feedback for the team..." />
      <el-button type="primary" :loading="saving" @click="submit">Post feedback</el-button>
    </div>

    <el-empty v-if="feedback.length === 0" description="No feedback yet" />
    <div v-for="item in feedback" :key="item.id" class="feedback-item">
      <div class="feedback-head">
        <strong>{{ item.advisorName }}</strong>
        <span class="muted">{{ item.createdAt }}</span>
        <el-button v-if="canDelete(item)" size="small" type="danger" text @click="remove(item)">Delete</el-button>
      </div>
      <div class="feedback-content">{{ item.content }}</div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from "vue"
import { ElMessage } from "element-plus"
import { listFeedback, addFeedback, deleteFeedback } from "@/services/feedback"
import { listMembers } from "@/services/projects"
import { useAuthStore } from "@/stores/auth"

const props = defineProps({
  projectId: { type: [String, Number], required: true },
  leaderId: { type: Number, required: true }
})

const auth = useAuthStore()
const feedback = ref([])
const content = ref("")
const saving = ref(false)
const isAdvisor = ref(false)

function canDelete(item) {
  return Number(props.leaderId) === auth.user.id || item.advisorId === auth.user.id
}

async function load() {
  feedback.value = await listFeedback(props.projectId)
  const members = await listMembers(props.projectId)
  const me = members.find((m) => m.userId === auth.user.id)
  isAdvisor.value = me ? me.role === "ADVISOR" : false
}

async function submit() {
  if (!content.value.trim()) return
  saving.value = true
  try {
    await addFeedback(props.projectId, { content: content.value })
    ElMessage.success("Feedback posted")
    content.value = ""
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not post feedback")
  } finally {
    saving.value = false
  }
}

async function remove(item) {
  try {
    await deleteFeedback(props.projectId, item.id)
    ElMessage.success("Feedback deleted")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not delete feedback")
  }
}

onMounted(load)
</script>

<style scoped>
.feedback-form { display: flex; flex-direction: column; gap: 10px; margin-bottom: 16px; }
.feedback-item { border-bottom: 1px solid #ebeef5; padding: 10px 0; }
.feedback-head { display: flex; align-items: center; gap: 10px; }
.feedback-content { margin-top: 4px; color: #303133; }
.muted { color: #909399; font-size: 12px; }
</style>
