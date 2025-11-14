<template>

  <div class="login-page-modal">
    <div class="login-background">
      <div class="login-card">
        <div class="login-header">
          <img :src="assets.logo" class="login-logo" alt="Logo">
          <h1 class="login-title">欢迎登录</h1>
          <p class="login-subtitle">蒙蒂夫企业资源管理系统</p>
        </div>
        <el-form ref="loginFormRef"
                 :model="loginForm"
                 :rules="loginRules"
                 class="login-form"
                 @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username"
                      placeholder="请输入用户名"
                      size="large"
                      :prefix-icon="User"/>
          </el-form-item>

          <el-form-item prop="password">
            <el-input v-model="loginForm.password"
                      type="password"
                      placeholder="请输入密码"
                      size="large"
                      :prefix-icon="Lock"
                      show-password/>
          </el-form-item>

          <el-form-item>
            <el-button type="primary"
                       size="large"
                       class="login-button"
                       :loading="auth.isLoading"
                       @click="handleLogin">登录
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>

</template>

<script lang="ts" setup>
import {reactive, ref} from 'vue'
import type {FormInstance, FormRules} from 'element-plus'
import {Lock, User} from '@icon-park/vue-next'
import assets from '@/application/assets'
import Notifier from "@/framework/util/Notifier.ts";
import {useAuthentication} from "@/application/store/AuthStore.ts";
import type {LoginCommand} from "@/application/api/authApi.ts";

const auth = useAuthentication()
const loginFormRef = ref<FormInstance>()

const loginForm = reactive<LoginCommand>({
  username: 'test1',
  password: '111111'
})

const loginRules: FormRules = {
  username: [
    {required: true, message: '请输入用户名', trigger: 'blur'}
  ],
  password: [
    {required: true, message: '请输入密码', trigger: 'blur'},
    {min: 6, message: '密码长度不能少于6位', trigger: 'blur'}
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  await loginFormRef.value.validate()

  const result = await auth.login(loginForm)
  if (result.ok) {
    await auth.load()
    Notifier.messageSuccess("登录成功")
  } else {
    Notifier.messageWarning("用户名/密码错误，请重试")
  }
}


</script>

<style scoped>
@import "tailwindcss";

.login-page-modal {
  @apply absolute top-0 min-h-screen w-full flex items-center justify-center bg-gray-900/80 bg-cover;
}

.login-background {
  @apply relative w-full max-w-md mx-4 rounded;
}

.login-card {
  @apply bg-white  rounded shadow-2xl p-8 ;
  backdrop-filter: blur(10px);
}

.login-header {
  @apply text-center mb-8;
}

.login-logo {
  @apply w-24 h-auto mx-auto mb-4;
}

.login-title {
  @apply text-2xl font-bold text-gray-800 mb-2;
}

.login-subtitle {
  @apply text-gray-600 text-sm;
}

.login-form {
  @apply space-y-6;
}

.login-button {
  @apply w-full h-12 text-lg font-medium;
  border: none;
}


</style> 
