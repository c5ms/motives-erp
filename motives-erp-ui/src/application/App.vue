<template>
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

  <div class="flex flex-col h-full w-full cursor-default" v-if="visibles.main">
    <el-config-provider :locale="zhCn" :size="size">
      <app-layout :menus="application.menus as Array<Menu>">
        <template #menuHeader>
          <div class="flex items-center space-x-4">
            <div class="app-logo">
              <router-link :to="{ path: '/' }" class="flex items-center px-2">
                <img :src="assets.logo" class="h-6 mr-2" alt=""/>
                <span class="text-sm font-medium text-white">{{ title.original }}</span>
              </router-link>
            </div>
          </div>
        </template>
        <template #menuUser>
          <div class="flex space-x-2 justify-center items-center hover:text-stone-200">
            <template v-if="auth.user.collaborator">
              <div class="font-medium flex justify-center items-center space-x-2 text-sm">
                <p class="text-xs">{{ auth.displayName }}</p>
              </div>
            </template>
            <template v-else-if="!auth.isAnonymous">
              <div class="font-medium flex justify-center items-center space-x-2 text-sm">
                <el-avatar :src="auth.displayAvatar" shape="square" :size="24"/>
                <div class="text-center">
                  <p class="text-xs">{{ auth.displayName }}</p>
                  <el-dropdown v-if="auth.deptList.length > 1" trigger="click" @command="handleSwitchDept">
                    <span class="text-xs text-gray-400 cursor-pointer hover:text-white">
                      {{ auth.displayDeptName }} <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                    </span>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item
                          v-for="dept in auth.deptList"
                          :key="dept.deptCode"
                          :command="dept.deptCode"
                          :disabled="dept.deptCode === auth.deptCode"
                        >
                          {{ dept.name }}
                          <el-tag v-if="dept.deptCode === auth.deptCode" size="small" type="success" class="ml-1">当前</el-tag>
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                  <p class="text-xs text-gray-400" v-else>{{ auth.displayDeptName }}</p>
                </div>
              </div>
            </template>
            <div v-if="!auth.isAnonymous">
              <el-button link type="primary" size="small" @click="handleLogout">登出</el-button>
            </div>
            <div v-else>
              <el-button link type="primary" size="small" @click="handleOpenLogin">登录</el-button>
            </div>
          </div>
        </template>
      </app-layout>
    </el-config-provider>
    <login v-if="state.showLogin"/>
  </div>

  <login v-if="visibles.login"/>

  <el-result icon="error" v-if="visibles.error" title="服务器错误" sub-title="服务器错误,请联系技术人员">
    <template #extra>
      {{ state.err }}
    </template>
  </el-result>
</template>

<script setup lang="ts">
import {computed, onMounted, reactive, ref} from 'vue';
import application from '@/application/AppDescriptor.ts';
import Login from '@/application/page/Login.vue';
import bizDictionaryManager from '@/application/dictionary/BizDictionaryLoader.ts';
import {useAuthentication} from '@/application/store/AuthStore.ts';
import DingDingService from '@/application/service/DingDingService.ts';
import zhCn from 'element-plus/es/locale/lang/zh-cn';
import type Menu from '@/framework/util/Menu.ts';
import assets from '@/application/assets';
import AppLayout from '@/framework/layout/AppLayout.vue';
import useHtmlTitle from '@/framework/util/UseHtmlTitle.ts';
import notifier from '@/framework/util/Notifier.ts';
import {ArrowDown} from '@element-plus/icons-vue';

const auth = useAuthentication();
const title = useHtmlTitle();
const size = ref<'small' | 'default'>('small');

const state = reactive({
  showLogin: false,
  isLoading: true,
  err: null as any,
});

const handleLogout = async () => {
  await notifier.messageConfirm('您确定要退出系统吗？');
  await auth.logout();
  window.location.reload();
};

const handleSwitchDept = async (deptCode: string) => {
  await auth.switchDept(deptCode);
  notifier.messageSuccess('系统部门已切换');
};

const handleOpenLogin = () => {
  state.showLogin = true;
};

const initialize = async () => {
  state.isLoading = true;
  try {
    await bizDictionaryManager.load();

    if (DingDingService.isDingLoginProcessing()) {
      try {
        state.isLoading = true;
        const code = DingDingService.getDingLoginCode();
        await auth.loginByDingDing(code);
        await auth.load();
      } finally {
        DingDingService.afterLogin();
      }
      return;
    }

    await auth.load();

    application.checkPermission(auth.user.permissions || []);
  } catch (e) {
    state.err = e;
  } finally {
    state.isLoading = false;
  }
};

const visibles = computed(() => {
  return {
    loading: state.isLoading,
    main: !state.err && !state.isLoading,
    login: !state.err && auth.isAnonymous && application.useAuth && !state.isLoading,
    error: state.err,
  };
});

onMounted(initialize);
</script>

<style>
@import '@/framework/theme/theme.css';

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
  color: #fff;
  font-size: 14px;
  margin-bottom: 10px;
}

.loading__subtitle {
  color: #ababab;
  font-size: 12px;
}

@keyframes fade {
  100% {
    transform: rotate(360deg);
  }
}
</style>