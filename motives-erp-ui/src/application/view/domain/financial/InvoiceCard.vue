<template>
  <div class="invoice-card border rounded-lg p-3 bg-white shadow-sm hover:shadow-md transition-shadow">
    <div class="flex justify-between items-start mb-2">
      <div class="font-semibold text-sm text-blue-600 cursor-pointer hover:underline" @click="emit('view')">
        {{ invoice.invoiceNo || '-' }}
      </div>
      <el-tag v-if="invoice.invoiceDate" size="small" type="info">{{ invoice.invoiceDate }}</el-tag>
    </div>

    <div class="text-xs text-gray-500 mb-2">
      {{ invoice.sellName || '-' }}
    </div>

    <div class="flex justify-between items-center mb-2">
      <span class="text-xs text-gray-500">价税合计</span>
      <span class="font-semibold text-sm">{{ moneyCn(invoice.totalAmount) }}</span>
    </div>

    <div class="mb-2">
      <div class="flex justify-between items-center text-xs mb-1">
        <span class="text-gray-500">已分配</span>
        <span :class="progressPercent >= 100 ? 'text-green-600' : 'text-orange-500'">
          {{ progressPercent.toFixed(1) }}%
        </span>
      </div>
      <el-progress
        :percentage="Math.min(progressPercent, 100)"
        :stroke-width="6"
        :color="progressColor"
        :show-text="false"
      />
    </div>

    <div class="flex justify-between items-center text-xs mb-3">
      <span class="text-gray-500">余量</span>
      <span :class="surplusClass">{{ moneyCn(invoice.surplusAmount) }}</span>
    </div>

    <div class="flex justify-between items-center text-xs">
      <span class="text-gray-500">分配到 {{ usageCount ?? 0 }} 条收料明细</span>
      <div class="flex gap-1">
        <el-button v-if="(usageCount ?? 0) > 0" link size="small" type="primary" @click="emit('viewDetails')">
          查看详情
        </el-button>
        <el-button v-if="removable" link size="small" type="danger" @click="emit('remove')">移除</el-button>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from "vue";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  invoice: InvoiceDto;
  usageCount?: number;
  removable?: boolean;
}>();

const emit = defineEmits<{
  view: [];
  viewDetails: [];
  remove: [];
}>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const progressPercent = computed(() => {
  const total = props.invoice.totalAmount ?? 0;
  if (total <= 0) return 0;
  const surplus = props.invoice.surplusAmount ?? 0;
  const used = total - surplus;
  return (used / total) * 100;
});

const progressColor = computed(() => {
  const p = progressPercent.value;
  if (p >= 100) return "#67c23a";
  if (p >= 80) return "#e6a23c";
  return "#409eff";
});

const surplusClass = computed(() => {
  const surplus = props.invoice.surplusAmount ?? 0;
  if (surplus <= 0) return "text-red-600 font-semibold";
  if (surplus < 1000) return "text-orange-500";
  return "text-green-600";
});
</script>

<style scoped>
.invoice-card {
  min-width: 200px;
  max-width: 280px;
}
</style>