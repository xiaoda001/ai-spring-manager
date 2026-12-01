<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { saveSession } from '../auth/session'

const router = useRouter()
const submitting = ref(false)
const form = reactive({ account: '', password: '' })

async function submitLogin() {
  if (!form.account.trim() || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  submitting.value = true
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(form),
    })
    if (!response.ok) throw new Error('账号或密码错误')
    saveSession(await response.json())
    await router.replace('/dashboard')
  } catch (error) {
    ElMessage.error(error.message || '登录失败')
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-card">
      <div class="login-brand">
        <span class="brand-mark">AS</span>
        <span>Spring Admin</span>
      </div>
      <div class="login-heading">
        <h1>欢迎回来</h1>
        <p>登录管理后台</p>
      </div>
      <el-form class="login-form" @submit.prevent="submitLogin">
        <el-form-item>
          <el-input v-model="form.account" size="large" autocomplete="username" placeholder="账号" aria-label="账号" @keyup.enter="submitLogin" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" size="large" type="password" show-password autocomplete="current-password" placeholder="密码" aria-label="密码" @keyup.enter="submitLogin" />
        </el-form-item>
        <el-button class="login-submit" type="primary" size="large" :loading="submitting" @click="submitLogin">登录</el-button>
      </el-form>
    </section>
  </main>
</template>
