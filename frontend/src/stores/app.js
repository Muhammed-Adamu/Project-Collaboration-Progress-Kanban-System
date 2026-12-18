import { defineStore } from 'pinia'
import { getHealth } from '@/services/health'

export const useAppStore = defineStore('app', {
  state: () => ({
    backendStatus: 'unknown',
    health: null
  }),
  actions: {
    async checkHealth() {
      this.backendStatus = 'checking'
      try {
        this.health = await getHealth()
        this.backendStatus = 'online'
      } catch (error) {
        this.backendStatus = 'offline'
        this.health = null
      }
    }
  }
})
