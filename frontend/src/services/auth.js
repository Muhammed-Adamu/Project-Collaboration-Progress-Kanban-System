import http from "./http"

export async function register(payload) {
  const { data } = await http.post("/auth/register", payload)
  return data
}

export async function login(payload) {
  const { data } = await http.post("/auth/login", payload)
  return data
}

export async function logout() {
  await http.post("/auth/logout")
}

export async function fetchMe() {
  const { data } = await http.get("/auth/me")
  return data
}

export async function updateProfile(payload) {
  const { data } = await http.put("/auth/me", payload)
  return data
}

export async function changePassword(payload) {
  await http.put("/auth/password", payload)
}
