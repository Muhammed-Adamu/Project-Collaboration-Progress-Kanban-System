import http from "./http"

export async function getProjectStats(projectId) {
  const { data } = await http.get(`/projects/${projectId}/stats`)
  return data
}
