<template>
  <div class="h-[5em]">
    <div class="font-semibold">{{ props.bulkOrder?.styleNo || props.styleNo }}</div>
    <div class="text-xs text-gray-500">数量：{{ props.bulkOrder?.totalQuantity ? utils.formatter.number(props.bulkOrder.totalQuantity, {digits: 0}) : '' }}{{ props.bulkOrder?.unit }}</div>
    <div class="text-xs text-gray-500">款描：{{ props.bulkOrder?.styleDescription }}</div>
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
}>();
</script>

