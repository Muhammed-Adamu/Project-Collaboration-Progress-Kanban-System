<template>
  <div class="auth-page">
    <el-card class="auth-card">
      <h1 class="auth-title">Create account</h1>
      <el-form :model="form" label-position="top" @submit.prevent="submit">
        <el-form-item label="Username">
          <el-input v-model="form.username" placeholder="yourname" />
        </el-form-item>
        <el-form-item label="Full name">
          <el-input v-model="form.realName" placeholder="Ada Lovelace" />
        </el-form-item>
        <el-form-item label="Email">
          <el-input v-model="form.email" placeholder="you@example.com" />
        </el-form-item>
        <el-form-item label="Password">
          <el-input v-model="form.password" type="password" show-password placeholder="At least 6 characters" />
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" :closable="false" class="auth-error" />
        <el-button type="primary" native-type="submit" :loading="loading" class="auth-submit">
          Register
        </el-button>
      </el-form>
      <div class="auth-alt">
        Already registered? <router-link to="/login">Sign in</router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const form = reactive({ username: '', realName: '', email: '', password: '' })
const loading = ref(false)
const error = ref('')

async function submit() {
  error.value = ''
  loading.value = true
  try {
    await auth.register({ ...form })
    router.push({ name: 'login' })
  } catch (err) {
    error.value = err.response?.data?.message || 'Registration failed'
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
