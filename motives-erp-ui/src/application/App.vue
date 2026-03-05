<template>
  <router-view v-if="visibles.main"/>

  <div class="loading" v-if="visibles.loading">
    <div class="loading__icon">
      <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 32 32" fill="white">
        <path opacity=".25" d="M16 0 A16 16 0 0 0 16 32 A16 16 0 0 0 16 0 M16 4 A12 12 0 0 1 16 28 A12 12 0 0 1 16 4"/>
        <path d="M16 0 A16 16 0 0 1 32 16 L28 16 A12 12 0 0 0 16 4z"/>
      </svg>
    </div>
    <div>
      <div class="loading__title">系统启动中</div>
      <div class="loading__subtitle">正在验证用户身份...</div>
    </div>
  </div>

  <login v-if="visibles.login"/>

  <el-result icon="error" v-if="visibles.error" title="服务器错误" sub-title="服务器错误,请联系技术人员">
    <template #extra>
      {{ state.err }}
    </template>
  </el-result>

</template>

<script setup lang="ts">
import {computed, onMounted, reactive} from "vue";
import application from "@/application/AppDescriptor.ts";
import Login from "@/application/page/Login.vue";
import bizDictionaryManager from "@/application/dictionary/BizDictionaryLoader.ts";
import {useAuthentication} from "@/application/store/AuthStore.ts";
import DingDingService from "@/application/service/DingDingService.ts";

const auth = useAuthentication()
const state = reactive({
  isLoading: true,
  err: null as any
})

const initialize = async () => {
  state.isLoading = true
  try {

    // 加载业务字典
    await bizDictionaryManager.load()

    // 检查是否是在钉钉登录中
    if (DingDingService.isDingLoginProcessing()) {
      try {
        state.isLoading = true
        const code = DingDingService.getDingLoginCode();
        await auth.loginByDingDing(code)
        await auth.load()
      } finally {
        DingDingService.afterLogin()
      }
      return
    }

    // 读取用户身份
    await auth.load()

    // 检查菜单权限
    application.checkPermission(auth.subject.permissions)
  } catch (e) {
    state.err = e
  } finally {
    state.isLoading = false;
  }
}

const visibles = computed(() => {
  return {
    loading: state.isLoading,
    main: !state.err && !state.isLoading,
    login: !state.err && auth.isAnonymous && application.useAuth && !state.isLoading,
    error: state.err
  }
})

onMounted(initialize)

</script>

<style>

.loading {
  background-color: #303133;
  position: absolute;
  width: 100%;
  height: 100%;
  display: flex;
  text-align: center;
  flex-direction: column;
  justify-content: center;
  align-items: center;
}

.loading__icon {
  height: 32px;
  width: 32px;
  margin-bottom: 20px;
  animation: fade 1s infinite;
}

.loading__title {
  color: #FFF;
  font-size: 14px;
  margin-bottom: 10px;
}

.loading__subtitle {
  color: #ABABAB;
  font-size: 12px;
}

@keyframes fade {
  100% {
    transform: rotate(360deg);
  }
}

</style>
