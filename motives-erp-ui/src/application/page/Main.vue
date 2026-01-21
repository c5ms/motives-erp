<template>
  <div class="app-frame animate__animated animate__fadeIn">
    <div class="app-body">
      <el-config-provider :locale="zhCn" :size="size">
        <top-menu-bar-layout :menus="application.menus">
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
        </top-menu-bar-layout>
        <!--        <app-admin-layout :menus="application.menus" :collapseMenu="state.collapseMenu">-->
        <!--          <template #bodyHeader>-->
        <!--            <div class="app-header">-->
        <!--              <div class="app-header-left">-->

        <!--              </div>-->
        <!--              <div class="app-header-right">-->
        <!--                <div class="app-search">-->
        <!--                  &lt;!&ndash;todo 这里放搜索框&ndash;&gt;-->
        <!--                </div>-->

        <!--                <div class="app-tool-notify">-->
        <!--                  &lt;!&ndash;todo 这里放通知框&ndash;&gt;-->
        <!--                </div>-->

        <!--                <div class="app-tool-notify">-->
        <!--                  &lt;!&ndash;todo 这里放通知框&ndash;&gt;-->
        <!--                </div>-->

        <!--                <div class="app-user">-->
        <!--                  <div class=" font-medium flex justify-center items-center space-x-4 text-sm" v-if="!auth.isAnonymous">-->
        <!--                    <div>-->
        <!--                      <el-avatar :src="auth.displayAvatar" shape="square"/>-->
        <!--                    </div>-->
        <!--                    <div class="text-center">-->
        <!--                      <p>{{ auth.displayName }}</p>-->
        <!--                      <p>{{ auth.displayDeptName }}</p>-->
        <!--                    </div>-->

        <!--                  </div>-->
        <!--                  <div v-if="!auth.isAnonymous">-->
        <!--                    <el-button link type="primary" @click="handleLogout">登出</el-button>-->
        <!--                  </div>-->
        <!--                  <div v-else>-->
        <!--                    <el-button link type="primary" @click="handleOpenLogin">登录</el-button>-->
        <!--                  </div>-->
        <!--                </div>-->
        <!--              </div>-->
        <!--            </div>-->
        <!--          </template>-->

        <!--          <template #menuHeader>-->
        <!--            <div class="app-logo">-->
        <!--              <router-link :to="{path:'/'}" class="flex items-end p-2 pt-1">-->
        <!--                <img :src="assets.logo" class="duration-150 h-8 pl-3 pr-2" alt="">-->
        <!--                <div :class="{'w-0':state.collapseMenu,'w-28':!state.collapseMenu}" class="text-xl  duration-150  overflow-hidden text-nowrap  text-white">{{ title.original }}</div>-->
        <!--              </router-link>-->
        <!--            </div>-->
        <!--          </template>-->

        <!--          <template #menuFooter>-->
        <!--            <div class="text-white p-2 text-center w-full">-->
        <!--              <el-button link plain size="large" @click="state.collapseMenu=!state.collapseMenu">-->
        <!--                <IndentLeft size="22px"/>-->
        <!--              </el-button>-->
        <!--            </div>-->
        <!--          </template>-->
        <!--        </app-admin-layout>-->
      </el-config-provider>
    </div>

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
import TopMenuBarLayout from "@/framework/layout/TopMenuBarLayout.vue";

const auth = useAuthentication()
const title = useHtmlTitle()
const size = ref<'small' | 'default'>('small');

const state = reactive({
  search: '',
  showLogin: false,
  collapseMenu: false
})

const handleSearch = () => {
  const keyword = state.search;
  state.search = '';
}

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

  .app-header {
    @apply justify-between items-center flex text-white bg-gray-900 h-10 px-2;
  }

  .app-body {
    @apply block size-full overflow-auto;
  }

  .app-menu-header-extra {
    @apply flex items-center space-x-4;
  }

  .app-logo {
    @apply flex items-center;
  }

  .app-header-right {
    @apply flex items-center space-x-3 pr-2 cursor-pointer;
  }

  .app-search {
    @apply max-md:hidden;
  }

  .app-user {
    @apply flex space-x-2 justify-center items-center;
    @apply hover:text-stone-200;
  }

  .app-tool-menu {
    @apply cursor-pointer shadow;
    @apply hover:text-stone-200;
  }

  .app-tool-notify {
    @apply w-8 relative;
  }

}


</style>
