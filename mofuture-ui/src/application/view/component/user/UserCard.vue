<script setup lang="ts">
import AppCard from "@/framework/component/AppCard.vue";

import type {User} from "@/application/api/userApi.ts";

const props = defineProps<{
  user: User
}>()
</script>

<template>
  <app-card>
    <template #title>
      {{ user.realName }}
    </template>

    <div class="flex text-sm">
      <div class="grow">
        <div class="space-x-2">
          <span class="text-gray-500">用户名</span>
          <span class="font-medium text-gray-700">{{ user.username }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">邮箱</span>
          <span class="font-medium text-gray-700">{{ user.email }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">手机号</span>
          <span class="font-medium text-gray-700">{{ user.mobile }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">部门ID</span>
          <span class="font-medium text-gray-700">{{ user.departmentId }}</span>
        </div>
      </div>
    </div>

    <template #footer>
      <div class="space-x-1">
        <el-tag v-if="user.departmentId" size="small" type="info">部门: {{ user.departmentId }}</el-tag>
        <el-tag v-if="user.enabled" size="small" type="success">启用</el-tag>
        <el-tag v-else size="small" type="danger">禁用</el-tag>
      </div>
    </template>
  </app-card>
</template> 
