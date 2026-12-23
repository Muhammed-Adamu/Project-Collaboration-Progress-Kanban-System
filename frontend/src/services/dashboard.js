import http from "./http"

export async function getSummary() {
  const { data } = await http.get(`/dashboard/summary`)
  return data
}
