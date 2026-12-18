<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h1 class="auth-title">Sign in</h1>
      <el-form :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="Username">
          <el-input v-model="form.username" placeholder="leader" />
        </el-form-item>
        <el-form-item label="Password">
          <el-input v-model="form.password" type="password" show-password placeholder="Leader123" />
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" :closable="false" class="auth-error" />
        <el-button type="primary" native-type="submit" :loading="loading" class="auth-submit">
          Sign in
        </el-button>
      </el-form>
      <div class="auth-alt">
        No account? <router-link to="/register">Register</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()

const form = reactive({ username: '', password: '' })
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.login({ ...form })
    router.push(route.query.redirect || '/')
  } catch (err) {
    error.value = err.response?.data?.message || 'Sign in failed'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #f5f7fa;
}

.auth-card {
  width: 380px;
  padding: 8px;
}

.auth-title {
  font-size: 22px;
  color: #303133;
  margin: 0 0 16px;
}

.auth-error {
  margin-bottom: 12px;
}

.auth-submit {
  width: 100%;
  margin-top: 4px;
}

.auth-alt {
  margin-top: 14px;
  text-align: center;
  color: #606266;
}
</style>
