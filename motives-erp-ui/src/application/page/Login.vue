<template>

  <div class="login-page-modal">
    <div class="login-background">
      <div class="login-card" v-loading="isLoading" element-loading-text="安全认证中">
        <div class="login-header">
          <img :src="assets.logo" class="login-logo" alt="Logo">
          <h1 class="login-title">欢迎登录</h1>
          <p class="login-subtitle">蒙蒂夫企业资源管理系统</p>
        </div>
        <div class="text-center justify-center items-center">
          <el-button type="primary" class="w-24 h-24 " @click="loginByDingDing()">钉钉登入</el-button>
        </div>
      </div>

    </div>
  </div>

</template>

<script lang="ts" setup>
import {onMounted, ref} from 'vue'
import assets from '@/application/assets'
import DingDingService from "@/application/service/DingDingService.ts";
import {useAuthentication} from "@/application/store/AuthStore.ts";

const isLoading = ref(false);
const auth = useAuthentication()

const loginByDingDing = () => {
  DingDingService.redirectToLogin()
}

onMounted(async () => {
  if (DingDingService.isDingLoginProcessing()) {
    try {
      isLoading.value = true
      const code = DingDingService.getDingLoginCode();
      await auth.loginByDingDing(code)
      await auth.load()
    } finally {
      DingDingService.afterLogin()
    }
    return
  }
})

</script>

<style>
@reference "tailwindcss";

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


</style>
