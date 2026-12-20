import { defineStore } from "pinia"
import * as authApi from "@/services/auth"

export const useAuthStore = defineStore("auth", {
  state: () => ({
    user: null,
    initialized: false
  }),
  getters: {
    isAuthenticated: (state) => !!state.user
  },
  actions: {
    async fetchMe() {
      try {
        this.user = await authApi.fetchMe()
      } catch (error) {
        this.user = null
      } finally {
        this.initialized = true
      }
    },
    async login(credentials) {
      const user = await authApi.login(credentials)
      this.user = user
      return user
    },
    async register(payload) {
      return await authApi.register(payload)
    },
    async logout() {
      try {
        await authApi.logout()
      } finally {
        this.user = null
      }
    },
    async updateProfile(payload) {
      const user = await authApi.updateProfile(payload)
      this.user = user
      return user
    },
    async changePassword(payload) {
      await authApi.changePassword(payload)
    }
  }
})
