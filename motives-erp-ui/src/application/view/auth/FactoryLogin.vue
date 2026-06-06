<template>
  <div class="login-page-modal">
    <div class="login-background">
      <div class="login-card" v-loading="isLoading" element-loading-text="登录中">
        <div class="login-header">
          <img :src="assets.logo" class="login-logo" alt="Logo" />
          <h1 class="login-title">工厂登录</h1>
          <p class="login-subtitle">蒙蒂夫企业资源管理系统</p>
        </div>
        <el-form ref="formRef" :model="loginForm" :rules="rules" class="login-form" @submit.prevent="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" show-password @keyup.enter="handleLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="w-full" size="large" :loading="isLoading" @click="handleLogin">登录</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import type { FormInstance, FormRules } from 'element-plus';
import assets from '@/application/assets';
import authApi from '@/application/api/authApi';
import Notifier from '@/framework/util/Notifier';

const router = useRouter();
const formRef = ref<FormInstance>();
const isLoading = ref(false);
const loginForm = reactive({
  username: '',
  password: ''
});

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
};

const handleLogin = async () => {
  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  isLoading.value = true;
  try {
    await authApi.loginCollaborator(loginForm.username, loginForm.password);
    Notifier.messageSuccess('登录成功');
    router.push('/');
  } catch {
    Notifier.messageError('登录失败：用户名或密码错误');
  } finally {
    isLoading.value = false;
  }
};
</script>

<style>
@reference "tailwindcss";

.login-page-modal {
  @apply absolute top-0 min-h-screen w-full flex items-center justify-center bg-gray-900/80 bg-cover z-50;
}

.login-background {
  @apply relative w-full max-w-md mx-4 rounded;
}

.login-card {
  @apply bg-white rounded shadow-2xl p-8;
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

.w-full {
  width: 100%;
}
</style>
