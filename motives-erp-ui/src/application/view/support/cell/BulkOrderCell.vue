<template>
  <div class="h-[5em]">
    <div class="font-semibold">
      <bulk-order-link v-if="props.bulkOrder?.no" :no="props.bulkOrder.no"/>
      <span v-else>{{ props.bulkOrder?.no }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>单号：</span>
      <span>{{ props.bulkOrder?.customerOrderNo }}{{ props.bulkOrder?.customerOrderItemNo ? '-' + props.bulkOrder.customerOrderItemNo : '' }}</span>
    </div>
    <div class="text-xs text-gray-500">
      <span>交期：</span>
      <span>{{ props.bulkOrder?.deliveryDate ? utils.formatter.date(props.bulkOrder.deliveryDate, SystemFormats.date) : '' }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";

const props = defineProps<{
  bulkOrder: BulkOrderVo;
  customer?: CustomerVo;
}>();
</script>

