<template>
  <div class="bg-white border border-gray-200 rounded p-3 ">
    <div class="text-sm font-semibold text-gray-600 mb-2 pb-1 border-b border-gray-200">订单信息</div>
    <div class="grid grid-cols-2 gap-x-4 gap-y-2 text-sm ">
      <div class="flex items-center">
        <span class="text-gray-500 w-20 flex-shrink-0">订单编号：</span>
        <sales-order-detail-link v-if="salesOrder?.no" :no="salesOrder.no" class="font-semibold text-blue-600"/>
        <span v-else class="text-gray-400">-</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-20 flex-shrink-0">客户单号：</span>
        <span class="font-semibold">{{ salesOrder?.customerOrderNo || '-' }}{{ salesOrder?.customerOrderItemNo ? '-' + salesOrder.customerOrderItemNo : '' }}</span>
      </div>
      <div class="flex items-center" v-if="customer?.shortName">
        <span class="text-gray-500 w-20 flex-shrink-0">客户：</span>
        <span class="font-semibold">{{ customer?.shortName }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-20 flex-shrink-0">款号：</span>
        <span class="font-mono font-semibold text-blue-600">{{ salesOrder?.styleNo || '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-20 flex-shrink-0">交期：</span>
        <span class="font-semibold">{{ salesOrder?.deliveryDate || '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500 w-20 flex-shrink-0">件数：</span>
        <span class="font-semibold text-blue-600">{{ salesOrder?.totalQuantity || 0 }}</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";

defineProps<{
  salesOrder?: SalesOrderVo;
  customer?: CustomerVo;
}>();
</script>

