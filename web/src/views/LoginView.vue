<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = reactive({ account: '', password: '', tenantId: '' })

async function submit() {
  loading.value = true
  try {
    await auth.login(form.account, form.password, form.tenantId)
    await router.push(String(route.query.redirect ?? '/'))
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '登录失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login">
    <el-card class="card">
      <h2>Therp ERP</h2>
      <el-form label-width="72px" @submit.prevent="submit">
        <el-form-item label="租户">
          <el-input v-model="form.tenantId" placeholder="可为空" />
        </el-form-item>
        <el-form-item label="账号">
          <el-input v-model="form.account" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" autocomplete="current-password" show-password @keyup.enter="submit" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="submit" @click="submit">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login { height: 100%; display: grid; place-items: center; background: linear-gradient(135deg, #eef2ff, #dbeafe); }
.card { width: 380px; }
h2 { text-align: center; margin: 0 0 24px; }
.submit { width: 100%; }
</style>
