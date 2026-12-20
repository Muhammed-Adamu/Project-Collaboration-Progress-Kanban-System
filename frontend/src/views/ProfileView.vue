<template>
  <div>
    <el-card shadow="never" class="section-card">
      <template #header><span>Profile</span></template>
      <el-form :model="profile" label-position="top" style="max-width: 420px">
        <el-form-item label="Username">
          <el-input v-model="profile.username" disabled />
        </el-form-item>
        <el-form-item label="Full name">
          <el-input v-model="profile.realName" />
        </el-form-item>
        <el-form-item label="Email">
          <el-input v-model="profile.email" />
        </el-form-item>
        <el-button type="primary" :loading="savingProfile" @click="saveProfile">Save profile</el-button>
      </el-form>
    </el-card>

    <el-card shadow="never" class="section-card">
      <template #header><span>Change password</span></template>
      <el-form :model="password" label-position="top" style="max-width: 420px">
        <el-form-item label="Current password">
          <el-input v-model="password.currentPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="New password">
          <el-input v-model="password.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="Confirm new password">
          <el-input v-model="password.confirmPassword" type="password" show-password />
        </el-form-item>
        <el-button type="primary" :loading="savingPassword" @click="savePassword">Change password</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from "vue"
import { ElMessage } from "element-plus"
import { useAuthStore } from "@/stores/auth"

const auth = useAuthStore()

const profile = reactive({
  username: auth.user?.username || "",
  realName: auth.user?.realName || "",
  email: auth.user?.email || ""
})

const password = reactive({
  currentPassword: "",
  newPassword: "",
  confirmPassword: ""
})

const savingProfile = ref(false)
const savingPassword = ref(false)

async function saveProfile() {
  savingProfile.value = true
  try {
    await auth.updateProfile({ realName: profile.realName, email: profile.email })
    ElMessage.success("Profile updated")
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not update profile")
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  if (password.newPassword !== password.confirmPassword) {
    ElMessage.error("New passwords do not match")
    return
  }
  savingPassword.value = true
  try {
    await auth.changePassword({
      currentPassword: password.currentPassword,
      newPassword: password.newPassword
    })
    ElMessage.success("Password changed")
    password.currentPassword = ""
    password.newPassword = ""
    password.confirmPassword = ""
  } catch (err) {
    ElMessage.error(err.response?.data?.message || "Could not change password")
  } finally {
    savingPassword.value = false
  }
}
</script>

<style scoped>
.section-card {
  margin-bottom: 20px;
}
</style>
