<script setup lang="ts">
import AppCard from "@/framework/component/AppCard.vue";
import type {CustomerDto} from "@/application/model/dto/CustomerDto";

const props = defineProps<{
  customer: CustomerDto
}>()
</script>

<template>
  <app-card>
    <template #title>
      {{ customer.name }}
    </template>

    <div class="flex text-sm">
      <div class="grow">
        <div class="space-x-2">
          <span class="text-gray-500">客户编码</span>
          <span class="font-medium text-gray-700">{{ customer.code }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">客户简称</span>
          <span class="font-medium text-gray-700">{{ customer.shortName }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">联系电话</span>
          <span class="font-medium text-gray-700">{{ customer.phone }}</span>
        </div>
        <div class="space-x-2">
          <span class="text-gray-500">所属国家</span>
          <span class="font-medium text-gray-700">{{ customer.country }}</span>
        </div>
      </div>
    </div>
  </app-card>
</template>

