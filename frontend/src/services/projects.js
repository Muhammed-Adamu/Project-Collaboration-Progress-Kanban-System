import http from "./http"

export async function listProjects() {
  const { data } = await http.get(`/projects`)
  return data
}

export async function getProject(id) {
  const { data } = await http.get(`/projects/${id}`)
  return data
}

export async function createProject(payload) {
  const { data } = await http.post(`/projects`, payload)
  return data
}

export async function updateProject(id, payload) {
  const { data } = await http.put(`/projects/${id}`, payload)
  return data
}

export async function deleteProject(id) {
  await http.delete(`/projects/${id}`)
}

export async function listTrash() {
  const { data } = await http.get(`/projects/trash`)
  return data
}

export async function restoreProject(id) {
  await http.post(`/projects/${id}/restore`)
}

export async function permanentDeleteProject(id) {
  await http.delete(`/projects/${id}/permanent`)
}

export async function listMembers(id) {
  const { data } = await http.get(`/projects/${id}/members`)
  return data
}

export async function addMember(id, payload) {
  const { data } = await http.post(`/projects/${id}/members`, payload)
  return data
}

export async function updateMemberRole(id, userId, role) {
  const { data } = await http.put(`/projects/${id}/members/${userId}`, { role })
  return data
}

export async function removeMember(id, userId) {
  await http.delete(`/projects/${id}/members/${userId}`)
}
