import http from "./http"

export async function listFeedback(projectId) {
  const { data } = await http.get(`/projects/${projectId}/feedback`)
  return data
}

export async function addFeedback(projectId, payload) {
  const { data } = await http.post(`/projects/${projectId}/feedback`, payload)
  return data
}

export async function deleteFeedback(projectId, id) {
  await http.delete(`/projects/${projectId}/feedback/${id}`)
}
