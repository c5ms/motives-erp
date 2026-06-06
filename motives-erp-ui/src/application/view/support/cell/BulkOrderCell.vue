<template>
  <div :class="{ 'rich-cell-box': border }">
    <div class="font-semibold flex space-x-2 items-center">
      <app-tag v-if="showBizType" plain>大货订单</app-tag>
      <bulk-order-link v-if="props.bulkOrder?.no" :no="props.bulkOrder.no" />
      <span v-else>{{ props.bulkOrder?.no }}</span>
    </div>
    <div class="flex flex-wrap space-x-3">
      <div class="text-xs">
        <span class="text-gray-400">单号：</span>
        <span class="text-black font-semibold">{{ props.bulkOrder?.po }}{{ props.bulkOrder?.poItem ? '-' + props.bulkOrder.poItem : '' }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">交期：</span>
        <span class="text-black">{{ props.bulkOrder?.requiredFactoryDate ? utils.formatter.date(props.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '' }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">颜色：</span>
        <span class="text-black">{{ props.bulkOrder?.color }}</span>
      </div>
      <div class="text-xs">
        <span class="text-gray-400">数量：</span>
        <span class="text-black">{{ props.bulkOrder?.totalOrderQuantity ? utils.formatter.number(props.bulkOrder.totalOrderQuantity, { digits: 0 }) : '' }}</span>
      </div>
    </div>
    <div v-if="showSummary && props.bulkOrder?.scheduleSummary" class="pt-1 border-t border-gray-200 mt-1">
      <div class="text-xs text-gray-500">排产分布：</div>
      <div class="text-xs space-y-0.5">
        <div v-for="factory in props.bulkOrder.scheduleSummary.factories" :key="factory.factoryId" class="flex justify-between">
          <span>{{ factory.factoryName }}</span>
          <span class="font-semibold">{{ factory.scheduleQty }}</span>
          <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="factory.status" />
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import AppTag from '@/framework/component/AppTag.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

const props = defineProps<{
  bulkOrder: Partial<BulkOrderDto>;
  showBizType?: boolean;
  border?: boolean;
  showSummary?: boolean;
}>();
</script>
