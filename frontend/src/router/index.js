import { createRouter, createWebHistory } from "vue-router"
import MainLayout from "@/layouts/MainLayout.vue"
import { pinia } from "@/stores"
import { useAuthStore } from "@/stores/auth"

const routes = [
  {
    path: "/login",
    name: "login",
    component: () => import("@/views/LoginView.vue"),
    meta: { guestOnly: true, title: "Sign in" }
  },
  {
    path: "/register",
    name: "register",
    component: () => import("@/views/RegisterView.vue"),
    meta: { guestOnly: true, title: "Register" }
  },
  {
    path: "/",
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: "",
        name: "dashboard",
        component: () => import("@/views/DashboardView.vue"),
        meta: { title: "Dashboard" }
      },
      {
        path: "projects",
        name: "projects",
        component: () => import("@/views/ProjectsView.vue"),
        meta: { title: "My Projects" }
      },
      {
        path: "projects/trash",
        name: "project-trash",
        component: () => import("@/views/TrashView.vue"),
        meta: { title: "Trash" }
      },
      {
        path: "projects/:id",
        name: "project-detail",
        component: () => import("@/views/ProjectDetailView.vue"),
        meta: { title: "Project" }
      },
      {
        path: "tasks",
        name: "my-tasks",
        component: () => import("@/views/MyTasksView.vue"),
        meta: { title: "My Tasks" }
      },
      {
        path: "profile",
        name: "profile",
        component: () => import("@/views/ProfileView.vue"),
        meta: { title: "Profile" }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore(pinia)
  if (!auth.initialized) {
    await auth.fetchMe()
  }
  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: "login", query: { redirect: to.fullPath } }
  }
  if (to.meta.guestOnly && auth.isAuthenticated) {
    return { name: "dashboard" }
  }
})

export default router
