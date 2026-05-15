<template>
  <el-descriptions :column="2" border class="mb-4">
    <el-descriptions-item :span="2" label="审批标题">{{ detail.title || '-' }}</el-descriptions-item>
    <el-descriptions-item label="发起人">{{ detail.originatorUserName || '-' }}</el-descriptions-item>
    <el-descriptions-item label="当前审批状态">{{ statusLabel }}</el-descriptions-item>
    <el-descriptions-item label="钉钉审批号">{{ detail.businessId || '-' }}</el-descriptions-item>
    <el-descriptions-item label="业务单据号">
      <purchase-order-link v-if="detail.businessOrderType === BusinessOrderType.PURCHASE_ORDER.name" :contract-id="detail.businessOrderId" :contract-no="detail.businessOrderNo" />
      <production-contract-link v-else-if="detail.businessOrderType === BusinessOrderType.PRODUCTION_CONTRACT.name" :contract-id="detail.businessOrderId" :contract-no="detail.businessOrderNo" />
      <span v-else>{{ detail.businessOrderNo || '-' }}</span>
    </el-descriptions-item>
    <el-descriptions-item label="发起人部门">{{ detail.originatorDeptName || '-' }}</el-descriptions-item>
    <el-descriptions-item label="创建时间">{{ formatTimestamp(detail.createTime) }}</el-descriptions-item>
    <el-descriptions-item label="完成时间">{{ formatTimestamp(detail.finishTime) }}</el-descriptions-item>
  </el-descriptions>
</template>

<script lang="ts" setup>
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import DingApprovalStatus from '@/application/model/enums/DingApprovalStatus.ts';
import BusinessOrderType from '@/application/model/enums/BusinessOrderType.ts';
import { computed } from 'vue';
import PurchaseOrderLink from '@/application/view/support/link/PurchaseOrderLink.vue';
import ProductionContractLink from '@/application/view/support/link/ProductionContractLink.vue';

const props = defineProps<{
  detail: DingApprovalDetailDto;
}>();

const statusLabel = computed(() => {
  return DingApprovalStatus[props.detail.status as keyof typeof DingApprovalStatus]?.label || props.detail.status || '-';
});

const formatTimestamp = (timestamp?: number): string => {
  if (!timestamp) {
    return '-';
  }
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit' });
};
</script>
