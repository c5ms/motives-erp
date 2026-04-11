<template>
  <div :class="{'rich-cell-box':border}">
    <div class="font-semibold flex space-x-2 items-center">
      <app-tag v-if="showBizType" plain>大货订单</app-tag>
      <bulk-order-link v-if="props.bulkOrder?.no" :no="props.bulkOrder.no" />
      <span v-else>{{ props.bulkOrder?.no }}</span>
    </div>
    <div class="flex flex-wrap space-x-3">
      <div class="text-xs">
        <span class="text-gray-400">单号：</span>
        <span class=" text-black">{{ props.bulkOrder?.po }}{{ props.bulkOrder?.poItem ? '-' + props.bulkOrder.poItem : '' }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">交期：</span>
        <span class=" text-black">{{ props.bulkOrder?.deliveryDate ? utils.formatter.date(props.bulkOrder.deliveryDate, SystemConsts.format_date) : '' }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">颜色：</span>
        <span class=" text-black">{{ props.bulkOrder?.color }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">数量：</span>
        <span class=" text-black">{{ props.bulkOrder?.totalOrderQuantity ? utils.formatter.number(props.bulkOrder.totalOrderQuantity, { digits: 0 }) : '' }}</span>
      </div>
    </div>

  </div>
</template>

<script lang="ts" setup>
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/const.ts';
import AppTag from '@/framework/component/AppTag.vue';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

const props = defineProps<{
  bulkOrder: Partial<BulkOrderDto>;
  showBizType?: boolean;
  border?: boolean;
}>();
</script>

