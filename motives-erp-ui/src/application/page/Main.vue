<template>
  <div class="app-frame">
      <el-config-provider :locale="zhCn" :size="size">
        <app-layout :menus="application.menus">
          <template #menuHeader>
            <div class="app-menu-header-extra">
              <div class="app-logo">
                <router-link :to="{path:'/'}" class="flex items-center px-2">
                  <img :src="assets.logo" class="h-6 mr-2" alt="">
                  <span class="text-sm font-medium text-white">{{ title.original }}</span>
                </router-link>
              </div>
            </div>
          </template>
          <template #menuUser>
            <div class="app-user">
              <div class="font-medium flex justify-center items-center space-x-2 text-sm" v-if="!auth.isAnonymous">
                <el-avatar :src="auth.displayAvatar" shape="square" :size="24"/>
                <div class="text-center">
                  <p class="text-xs">{{ auth.displayName }}</p>
                  <p class="text-xs text-gray-400">{{ auth.displayDeptName }}</p>
                </div>
              </div>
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
</template>

<script lang="ts" setup>
import zhCn from 'element-plus/es/locale/lang/zh-cn.mjs'
import {reactive, ref} from "vue";
import assets from "@/application/assets";
import application from '@/application/AppDescriptor.ts'
import notifier from "@/framework/util/Notifier.ts";
import useHtmlTitle from "@/framework/util/UseHtmlTitle.ts";
import {useAuthentication} from "@/application/store/AuthStore.ts";
import Login from "@/application/page/Login.vue";
import AppLayout from "@/framework/layout/AppLayout.vue";

const auth = useAuthentication()
const title = useHtmlTitle()
const size = ref<'small' | 'default'>('small');

const state = reactive({
  search: '',
  showLogin: false,
  collapseMenu: false
})

const handleLogout = async () => {
  await notifier.messageConfirm('您确定要退出系统吗？')
  await auth.logout();
  window.location.reload()
}

const handleOpenLogin = () => {
  state.showLogin = true;
}

</script>

<style>
@import "@/framework/theme/theme.css";

.app-frame {

  @apply flex flex-col h-full w-full  cursor-default;


  .app-menu-header-extra {
    @apply flex items-center space-x-4;
  }

  .app-logo {
    @apply flex items-center;
  }

  .app-user {
    @apply flex space-x-2 justify-center items-center;
    @apply hover:text-stone-200;
  }

}


</style>
