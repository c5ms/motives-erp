<template>
  <div class="bg-green-50 rounded p-2  border border-gray-300">
    <div class="items-center grid grid-cols-3 gap-1">
      <div class="flex items-center">
<!--        <span class="text-gray-500  flex-shrink-0">订单编号：</span>-->
        <sales-order-detail-link v-if="salesOrder?.no" :no="salesOrder.no"/>
        <span v-else class="text-gray-400">-</span>
      </div>
      <div class="flex items-center" >
        <span v-if="customer" class="text-gray-500  flex-shrink-0">客户：</span>
        <span v-if="customer">{{ customer?.shortName }}</span>
      </div>
      <div class="flex items-center overflow-hidden">
        <span class="text-gray-500  flex-shrink-0">客户单号：</span>
        <span class="font-bold">{{ salesOrder?.customerOrderNo || '-' }}{{ salesOrder?.customerOrderItemNo ? '-' + salesOrder.customerOrderItemNo : '' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500  flex-shrink-0">款号：</span>
        <span class="font-bold">{{ salesOrder?.styleNo || '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500  flex-shrink-0">交期：</span>
        <span>{{ salesOrder?.deliveryDate || '-' }}</span>
      </div>
      <div class="flex items-center">
        <span class="text-gray-500  flex-shrink-0">件数：</span>
        <span class="font-bold">{{ salesOrder?.totalQuantity || 0 }}</span>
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

