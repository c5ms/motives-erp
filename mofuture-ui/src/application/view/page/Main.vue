<template>
  <div class="app-frame animate__animated animate__fadeIn">
    <div class="app-body">
      <el-config-provider :locale="zhCn" :size="size">
        <app-admin-layout :menus="application.menus" :collapseMenu="state.collapseMenu">

          <template #bodyHeader>
            <div class="app-header">
              <div class="app-header-left">

              </div>
              <div class="app-header-right">
                <div class="app-search">
                  <el-config-provider :size="size">
                    <div class="w-64">
                      <el-input :size="size" v-model="state.search" class="outline-0" placeholder="订单号，出运单号，采购单号 ..." @keydown.enter="handleSearch">
                        <template #suffix>
                          <app-icon :icon="Search"/>
                        </template>
                      </el-input>
                    </div>
                  </el-config-provider>
                </div>

                <div class="app-tool-notify">
                  <el-badge :value="12" type="warning">
                    <app-icon :icon="Remind" class="app-tool-menu"/>
                  </el-badge>
                </div>

                <app-icon :icon="Setting" class="app-tool-menu"/>

                <div class="app-user" v-if="application.useAuth">
                  <div class="text-sm font-medium">
                    <span>{{ authentication.displayName }}</span>
                    <span>&nbsp;|&nbsp;</span>
                    <span>{{ authentication.displayDeptName }}</span>
                  </div>
                  <app-icon :icon="Logout" class="app-tool-menu" @click="handleLogout"/>
                </div>

              </div>
            </div>
          </template>

          <template #menuHeader>
            <div class="app-logo">
              <router-link :to="{path:'/'}" class="flex items-end p-2 pt-1">
                <img :src="assets.logo" class="duration-150 h-8 pl-3 pr-2" alt="">
                <div :class="{'w-0':state.collapseMenu,'w-28':!state.collapseMenu}" class="text-xl  duration-150  overflow-hidden text-nowrap  text-white">{{ htmlTitle.original }}</div>
              </router-link>
            </div>
          </template>

          <template #menuFooter>
            <div class="text-white p-2 text-center w-full">
              <el-button type="text" plain size="large" @click="state.collapseMenu=!state.collapseMenu">
                <IndentLeft size="22px"/>
              </el-button>
            </div>
          </template>
        </app-admin-layout>
      </el-config-provider>
    </div>
  </div>
</template>

<script lang="ts" setup>
import AppIcon from "@/framework/component/AppIcon.vue";
import zhCn from 'element-plus/es/locale/lang/zh-cn.mjs'
import {reactive, ref} from "vue";
import {IndentLeft, Logout, Remind, Search, Setting} from '@icon-park/vue-next'
import assets from "@/application/assets";
import AppAdminLayout from "@/framework/component/AppAdminLayout.vue";
import application from '@/application/AppDescriptor.ts'
import {useAuthentication} from "@/application/store/AuthStore.ts";
import notifier from "@/framework/util/Notifier.ts";
import useHtmlTitle from "@/framework/util/UseHtmlTitle.ts";

const htmlTitle = useHtmlTitle()
const authentication = useAuthentication()
const size = ref<'small' | 'default'>('small');

const state = reactive({
  search: '',
  collapseMenu: false
})

const handleSearch = () => {
  const keyword = state.search;
  state.search = '';
}

const handleLogout = async () => {
  await notifier.messageConfirm('您确定要退出系统吗？')
  await authentication.logout();
}


</script>

<style>
@import "tailwindcss";
@import "@/framework/theme/theme.css";

.app-frame {

  @apply flex flex-col h-full w-full  cursor-default;

  .app-header {
    @apply justify-between items-center flex  text-white bg-gray-900 h-14;
  }

  .app-body {
    @apply block size-full overflow-auto;
  }

  .app-logo {
    @apply justify-center items-center cursor-pointer duration-150  w-full text-center pt-2 bg-gray-800 h-14 overflow-hidden;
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
    @apply text-xl cursor-pointer shadow;
    @apply hover:text-stone-200;
  }

  .app-tool-notify {
    @apply w-8 relative;
  }

}


</style>
