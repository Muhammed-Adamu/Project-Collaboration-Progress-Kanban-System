import http from "./http"

export async function listDocuments(projectId) {
  const { data } = await http.get(`/projects/${projectId}/documents`)
  return data
}

export async function uploadDocument(projectId, formData) {
  const { data } = await http.post(`/projects/${projectId}/documents`, formData)
  return data
}

export async function deleteDocument(projectId, id) {
  await http.delete(`/projects/${projectId}/documents/${id}`)
}

export function downloadUrl(projectId, id) {
  return `/api/projects/${projectId}/documents/${id}/download`
}
