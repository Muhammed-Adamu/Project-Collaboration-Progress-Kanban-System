import http from "./http"

export async function listUsers() {
  const { data } = await http.get(`/users`)
  return data
}
