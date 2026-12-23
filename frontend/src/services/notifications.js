import http from "./http"

export async function listNotifications() {
  const { data } = await http.get(`/notifications`)
  return data
}

export async function unreadCount() {
  const { data } = await http.get(`/notifications/unread-count`)
  return data
}

export async function markNotificationRead(id) {
  await http.post(`/notifications/${id}/read`)
}

export async function markAllNotificationsRead() {
  await http.post(`/notifications/read-all`)
}
