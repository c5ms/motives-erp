<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold flex space-x-2 items-center">
      <app-tag v-if="showBizType" plain>大货订单</app-tag>
      <bulk-order-link v-if="props.bulkOrder?.no" :no="props.bulkOrder.no"/>
      <span v-else>{{ props.bulkOrder?.no }}</span>
    </div>
    <div class="grid grid-cols-2">
      <div class="text-xs text-gray-500">
        <span>单号：</span>
        <span>{{ props.bulkOrder?.customerOrderNo }}{{ props.bulkOrder?.customerOrderItemNo ? '-' + props.bulkOrder.customerOrderItemNo : '' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>交期：</span>
        <span>{{ props.bulkOrder?.deliveryDate ? utils.formatter.date(props.bulkOrder.deliveryDate, SystemFormats.date) : '' }}</span>
      </div>
      <div class="text-xs text-gray-500">
        <span>款号：</span>
        <span>{{ props.bulkOrder?.styleNo }}</span>
        <span>/</span>
        <span>{{ props.bulkOrder?.color }}</span>
      </div>

      <div class="text-xs text-gray-500">
        <span>数量：</span>
        <span>{{ props.bulkOrder?.totalQuantity ? utils.formatter.number(props.bulkOrder.totalQuantity, {digits: 0}) : '' }}{{ props.bulkOrder?.unit }}</span>
      </div>
    </div>

  </div>
</template>

<script lang="ts" setup>
import type BulkOrderVo from "@/application/model/vo/BulkOrderVo.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import type CustomerVo from "@/application/model/vo/CustomerVo.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  bulkOrder: BulkOrderVo;
  customer?: CustomerVo;
  showBizType?: boolean;
  border?: boolean;
}>();
</script>

