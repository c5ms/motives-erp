<template>
  <div class="app-admin">
    <div class="app-admin-menu" :class="{'is-collapsed':collapseMenu}">
      <div class="app-admin-menu-header">
        <slot name="menuHeader"/>
      </div>
      <div class="app-admin-menu-body">
        <el-menu class="app-admin-menu" router unique-opened :default-active="route.name" :collapse="collapseMenu" :hide-timeout="300">
          <el-sub-menu v-for="(group) in menus" :index="group.label">
            <template #title>
              <app-icon :icon="group.icon||MenuGroupIcon" class="text-md mr-1"/>
              <span>{{ group.label }}</span>
            </template>
            <template v-for="menu in group.children!">
              <el-menu-item :index="menu.name || menu.path" :route="{name:menu.name}" :disabled="!router.hasRoute(menu.name??'')">
                <app-icon :icon="menu.icon||MenuGroupIcon" class="text-md mr-1"/>
                <span :class="{'text-gray-500':menu.isDeveloping}">{{ menu.label }}</span>
              </el-menu-item>
            </template>
          </el-sub-menu>
        </el-menu>
      </div>
      <div class="app-admin-menu-footer">
        <slot name="menuFooter"/>
      </div>
    </div>
    <div class="app-admin-body">
      <div>
        <slot name="bodyHeader"/>
      </div>
      <div class="app-admin-main">
        <app-admin-body/>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import AppIcon from "@/framework/component/AppIcon.vue";
import {AllApplication as MenuGroupIcon} from "@icon-park/vue-next";
import {useRoute, useRouter} from "vue-router";
import type Menu from "@/framework/util/Menu.ts";
import AppAdminBody from "@/framework/component/AppAdminBody.vue";

const router = useRouter();
const route = useRoute()

const props = withDefaults(defineProps<{
  menus: Array<Menu>,
  collapseMenu?: boolean
}>(), {})

</script>

<style>

@import "tailwindcss";

.app-admin {
  @apply h-full w-full flex ;
}

.app-admin-menu {
  --el-menu-bg-color: var(--color-gray-900);
  --el-menu-text-color: var(--color-gray-300);
  --el-menu-active-color: var(--el-color-primary);
  --el-menu-hover-bg-color: var(--color-gray-600);
  --el-menu-item-height: 50px;
  background: var(--el-menu-bg-color);
  @apply w-52 h-full relative flex flex-col duration-300 select-none;

  .app-admin-menu {
    @apply border-r-0;
  }

  &.is-collapsed {
    @apply w-18;
  }

}

.app-admin-menu-body {
  @apply overflow-auto relative grow ;

  &::-webkit-scrollbar {
    width: 0;
  }
}

.app-admin-body {
  @apply h-full box-border grow flex flex-col;
}

.app-admin-main {
  @apply grow;
}


</style>
