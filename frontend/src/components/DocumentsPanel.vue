<template>
  <div>
    <div v-if="canUpload" class="upload-row">
      <input ref="fileInput" type="file" @change="onFileChange" />
      <el-input v-model="category" placeholder="Category (e.g. Design, Report)" style="width: 240px" />
      <el-button type="primary" :loading="uploading" @click="submitUpload">Upload</el-button>
    </div>

    <el-table :data="documents" v-loading="loading">
      <el-table-column prop="fileName" label="File" />
      <el-table-column prop="category" label="Category" width="140" />
      <el-table-column prop="uploaderName" label="Uploaded by" width="160" />
      <el-table-column label="Size" width="110">
        <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column width="190">
        <template #default="{ row }">
          <a :href="downloadUrl(projectId, row.id)" target="_blank">
            <el-button size="small">Download</el-button>
          </a>
          <el-button v-if="canDelete(row)" size="small" type="danger" text @click="remove(row)">Delete</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from "vue"
import { ElMessage } from "element-plus"
import { listDocuments, uploadDocument, deleteDocument, downloadUrl } from "@/services/documents"
import { listMembers } from "@/services/projects"
import { useAuthStore } from "@/stores/auth"

const props = defineProps({
  projectId: { type: [String, Number], required: true },
  leaderId: { type: Number, required: true }
})

const auth = useAuthStore()
const documents = ref([])
const loading = ref(false)
const uploading = ref(false)
const category = ref("")
const selectedFile = ref(null)
const fileInput = ref(null)
const myRole = ref("")

const canUpload = computed(() => myRole.value === "LEADER" || myRole.value === "MEMBER")

function canDelete(row) {
  return Number(props.leaderId) === auth.user.id || row.uploaderId === auth.user.id
}

function formatSize(bytes) {
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

function onFileChange(event) {
  selectedFile.value = event.target.files[0] || null
}

async function load() {
  loading.value = true
  try {
    documents.value = await listDocuments(props.projectId)
    const members = await listMembers(props.projectId)
    const me = members.find((m) => m.userId === auth.user.id)
    myRole.value = me ? me.role : ""
  } finally {
    loading.value = false
  }
}

async function submitUpload() {
  if (!selectedFile.value) {
    ElMessage.warning("Choose a file first")
    return
  }
  uploading.value = true
  try {
    const formData = new FormData()
    formData.append("file", selectedFile.value)
    if (category.value) formData.append("category", category.value)
    await uploadDocument(props.projectId, formData)
    ElMessage.success("Document uploaded")
    category.value = ""
    selectedFile.value = null
    if (fileInput.value) fileInput.value.value = ""
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not upload document")
  } finally {
    uploading.value = false
  }
}

async function remove(row) {
  try {
    await deleteDocument(props.projectId, row.id)
    ElMessage.success("Document deleted")
    await load()
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not delete document")
  }
}

onMounted(load)
</script>

<style scoped>
.upload-row { display: flex; gap: 10px; align-items: center; margin-bottom: 14px; }
</style>
