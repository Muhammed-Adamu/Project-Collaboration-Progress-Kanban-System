import http from "./http"

export async function listTasks(projectId) {
  const { data } = await http.get(`/projects/${projectId}/tasks`)
  return data
}

export async function createTask(projectId, payload) {
  const { data } = await http.post(`/projects/${projectId}/tasks`, payload)
  return data
}

export async function updateTaskStatus(projectId, taskId, status) {
  const { data } = await http.put(`/projects/${projectId}/tasks/${taskId}/status`, { status })
  return data
}

export async function deleteTask(projectId, taskId) {
  await http.delete(`/projects/${projectId}/tasks/${taskId}`)
}

export async function listMyTasks() {
  const { data } = await http.get(`/tasks/me`)
  return data
}

export async function reassignTask(projectId, taskId, assigneeId) {
  const { data } = await http.put(`/projects/${projectId}/tasks/${taskId}/assignee`, { assigneeId })
  return data
}

export async function getTaskActivities(projectId, taskId) {
  const { data } = await http.get(`/projects/${projectId}/tasks/${taskId}/activities`)
  return data
}
