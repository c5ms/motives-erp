<template>
  <div class="approval-detail-layout">
    <div class="approval-header mb-2 p-2 bg-gray-50 rounded border">
      <div class="flex items-center justify-between">
        <div class="flex items-center gap-4">
          <span class="font-semibold">{{ detail.title || '审批详情' }}</span>
          <el-tag :type="getStatusTagType(detail.status)" size="small">
            {{ DingApprovalStatus[detail.status as keyof typeof DingApprovalStatus]?.label || detail.status }}
          </el-tag>
        </div>
        <div class="flex items-center gap-4 text-sm text-gray-600">
          <span>发起人: {{ detail.originatorUserName || '-' }}</span>
          <span>部门: {{ detail.originatorDeptName || '-' }}</span>
          <span>钉钉审批号: {{ detail.businessId || '-' }}</span>
          <span v-if="detail.businessOrderNo">业务单据号: {{ detail.businessOrderNo }}</span>
        </div>
      </div>
    </div>
    <div class="approval-detail-body">
      <div class="approval-detail-left">
        <div class="approval-detail-scroll">
          <div v-if="loading" class="text-center py-8 text-gray-500">加载业务单据中...</div>
          <div v-else-if="!detail.businessOrderId || !detail.businessOrderType" class="text-gray-500 p-4">暂无关联业务单据</div>
          <div v-else-if="!businessOrderData" class="text-gray-500 p-4">业务单据不存在</div>
          <div v-else>
            <purchase-order-read-only-view v-if="detail.businessOrderType === 'PURCHASE_ORDER'" :order="businessOrderData as PurchaseOrderDto" />
            <production-contract-read-only-view v-else-if="detail.businessOrderType === 'PRODUCTION_CONTRACT'" :contract="businessOrderData as ProductionContractDto" />
            <quotation-read-only-view v-else-if="detail.businessOrderType === 'QUOTATION'" :quotation="businessOrderData as BulkQuotationDto" />
            <div v-else class="text-gray-500 p-4">未知单据类型</div>
          </div>
        </div>
      </div>
      <div class="approval-detail-right">
        <div class="approval-detail-scroll">
          <div class="mb-4">
            <div class="font-semibold mb-2 text-gray-700">审批流程</div>
            <div v-if="detail.tasks && detail.tasks.length > 0">
              <el-table :data="detail.tasks" border size="small">
                <el-table-column label="处理人" width="150">
                  <template #default="{ row }">
                    <div class="flex items-center gap-2">
                      <el-avatar v-if="row.avatar" :size="24" :src="row.avatar" />
                      <el-avatar v-else :size="24">
                        <span>{{ row.userName?.charAt(0) || '' }}</span>
                      </el-avatar>
                      <span>{{ row.userName || '-' }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getTaskStatusTagType(row.taskStatus)" size="small">
                      {{ DingApprovalTaskStatus[row.taskStatus as keyof typeof DingApprovalTaskStatus]?.label || row.taskStatus }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="结果" width="80">
                  <template #default="{ row }">
                    {{ DingApprovalTaskResult[row.taskResult as keyof typeof DingApprovalTaskResult]?.label || '-' }}
                  </template>
                </el-table-column>
                <el-table-column label="时间" min-width="140">
                  <template #default="{ row }">
                    <div class="text-xs">
                      <div v-if="row.createTime">创建: {{ formatTimestamp(row.createTime) }}</div>
                      <div v-if="row.finishTime">完成: {{ formatTimestamp(row.finishTime) }}</div>
                    </div>
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div v-else class="text-gray-500 text-sm">暂无审批流程</div>
          </div>

          <div class="mb-4">
            <div class="font-semibold mb-2 text-gray-700">操作记录</div>
            <div v-if="detail.operationRecords && detail.operationRecords.length > 0">
              <el-table :data="detail.operationRecords" border size="small">
                <el-table-column label="操作人" width="150">
                  <template #default="{ row }">
                    <div class="flex items-center gap-2">
                      <el-avatar v-if="row.avatar" :size="24" :src="row.avatar" />
                      <el-avatar v-else :size="24">
                        <span>{{ row.userName?.charAt(0) || '' }}</span>
                      </el-avatar>
                      <span>{{ row.userName || '-' }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100">
                  <template #default="{ row }">
                    {{ DingApprovalOperationType[row.operationType as keyof typeof DingApprovalOperationType]?.label || row.operationType }}
                  </template>
                </el-table-column>
                <el-table-column label="时间" min-width="140">
                  <template #default="{ row }">
                    {{ formatTimestamp(row.date) }}
                  </template>
                </el-table-column>
                <el-table-column label="备注" min-width="150" show-overflow-tooltip>
                  <template #default="{ row }">
                    {{ row.remark || '-' }}
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div v-else class="text-gray-500 text-sm">暂无操作记录</div>
          </div>
          <div>
            <div class="font-semibold mb-2 text-gray-700">抄送人</div>
            <div v-if="detail.ccUsers && detail.ccUsers.length > 0" class="flex flex-wrap gap-2">
              <div v-for="ccUser in detail.ccUsers" :key="ccUser.userId" class="flex items-center gap-1 text-sm">
                <el-avatar v-if="ccUser.avatar" :src="ccUser.avatar" :size="20" />
                <el-avatar v-else :size="20">
                  <span>{{ ccUser.userName?.charAt(0) || '' }}</span>
                </el-avatar>
                <span>{{ ccUser.userName || '-' }}</span>
              </div>
            </div>
            <div v-else class="text-gray-500 text-sm">暂无抄送人</div>
          </div>
          <div class="mb-2  p-2">
            <el-button type="primary" size="small" @click="emit('comment')">审批评论</el-button>
            <el-button v-if="canOperate" type="primary" size="small" @click="emit('forward')">审批转交</el-button>
            <el-button v-if="canOperate" type="success" size="small" @click="emit('execute', 'agree')">审批同意</el-button>
            <el-button v-if="canOperate" type="danger" size="small" @click="emit('execute', 'refuse')">审批拒绝</el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { onMounted, ref, watch } from 'vue';
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import DingApprovalTaskStatus from '@/application/model/enums/DingApprovalTaskStatus.ts';
import DingApprovalTaskResult from '@/application/model/enums/DingApprovalTaskResult.ts';
import DingApprovalOperationType from '@/application/model/enums/DingApprovalOperationType.ts';
import DingApprovalStatus from '@/application/model/enums/DingApprovalStatus.ts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import productionContractApi from '@/application/api/productionContractApi.ts';
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts';
import PurchaseOrderReadOnlyView from '@/application/view/domain/approval/PurchaseOrderReadOnlyView.vue';
import ProductionContractReadOnlyView from '@/application/view/domain/approval/ProductionContractReadOnlyView.vue';
import QuotationReadOnlyView from '@/application/view/domain/approval/QuotationReadOnlyView.vue';

const props = defineProps<{
  detail: DingApprovalDetailDto;
  canOperate?: boolean;
}>();

const emit = defineEmits<{
  comment: [];
  forward: [];
  execute: [result: 'agree' | 'refuse'];
}>();

const businessOrderData = ref<PurchaseOrderDto | ProductionContractDto | BulkQuotationDto | null>(null);
const loading = ref(false);

const formatTimestamp = (timestamp?: number): string => {
  if (!timestamp) return '-';
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
};

const getTaskStatusTagType = (status: string): string => {
  if (status === DingApprovalTaskStatus.RUNNING.name) return 'warning';
  if (status === DingApprovalTaskStatus.COMPLETED.name) return 'success';
  if (status === DingApprovalTaskStatus.CANCELED.name) return 'info';
  return '';
};

const getStatusTagType = (status?: string): string => {
  if (status === DingApprovalStatus.RUNNING.name) return 'warning';
  if (status === DingApprovalStatus.COMPLETED.name) return 'success';
  if (status === DingApprovalStatus.TERMINATED.name) return 'info';
  return '';
};

const loadBusinessOrder = async () => {
  if (!props.detail.businessOrderId || !props.detail.businessOrderType) {
    businessOrderData.value = null;
    return;
  }
  try {
    loading.value = true;
    if (props.detail.businessOrderType === 'PURCHASE_ORDER') {
      businessOrderData.value = await purchaseOrderApi.getById(props.detail.businessOrderId);
    } else if (props.detail.businessOrderType === 'PRODUCTION_CONTRACT') {
      businessOrderData.value = await productionContractApi.getById(props.detail.businessOrderId);
    } else if (props.detail.businessOrderType === 'QUOTATION') {
      businessOrderData.value = await bulkQuotationApi.getById(props.detail.businessOrderId);
    }
  } catch (e) {
    console.error('加载业务单据失败:', e);
    businessOrderData.value = null;
  } finally {
    loading.value = false;
  }
};

watch(
  () => [props.detail.businessOrderId, props.detail.businessOrderType],
  () => {
    loadBusinessOrder();
  },
  { immediate: true }
);
</script>

<style scoped>
@reference "tailwindcss";

.approval-detail-layout {
  @apply flex flex-col h-full;
}

.approval-detail-body {
  @apply flex gap-4 flex-1 min-h-0;
}

.approval-detail-left {
  @apply flex-1 min-w-0;
}

.approval-detail-right {
  @apply w-[480px] shrink-0;
}

.approval-detail-scroll {
  @apply overflow-y-auto max-h-[60vh];
}
</style>
