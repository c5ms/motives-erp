<template>
  <div class="space-y-2">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ quotation.no ?? '报价单' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.BulkQuotationStatus.findLabel(quotation.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">客户：</span>
          <span>{{ quotation.customer?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">款式：</span>
          <span>{{ quotation.style?.styleName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">季节：</span>
          <span>{{ quotation.season ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">产品名称：</span>
          <span>{{ quotation.productName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">颜色：</span>
          <span>{{ quotation.color ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">数量：</span>
          <span>{{ quotation.qty != null ? utils.formatter.number(quotation.qty) : '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">币种：</span>
          <span>{{ bizDictionary.Currency.findLabel(quotation.currency ?? '') ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">GP：</span>
          <span class="font-semibold">{{ quotation.gp != null ? `${quotation.gp.toFixed(2)}%` : '-' }}</span>
        </div>
      </div>
    </div>

    <app-panel title="报价信息">
      <el-descriptions :column="4" border>
        <el-descriptions-item label="单位成本">{{ quotation.unitCost != null ? utils.formatter.money(quotation.unitCost, { currency: quotation.currency }) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="单价">{{ quotation.unitPrice != null ? utils.formatter.money(quotation.unitPrice, { currency: quotation.currency }) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="价格条款">{{ SysDictionary.Incoterms.findLabel(quotation.incoterms) ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="报价轮次">{{ quotation.quotationRound ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="4">{{ quotation.remark ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import BulkQuotationStatus from '@/application/model/enums/BulkQuotationStatus.ts';

const props = defineProps<{
  quotation: BulkQuotationDto;
}>();

const statusTagType = computed(() => {
  const status = props.quotation.status;
  if (status === BulkQuotationStatus.DRAFT.name) return 'info';
  if (status === BulkQuotationStatus.REVIEW.name) return 'warning';
  if (status === BulkQuotationStatus.EFFECTIVE.name) return 'success';
  if (status === BulkQuotationStatus.REVOKED.name || status === BulkQuotationStatus.REFUSE.name) return 'danger';
  return '';
});
</script>