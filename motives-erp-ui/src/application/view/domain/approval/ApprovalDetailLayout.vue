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
            <bulk-budget-read-only-view v-else-if="detail.businessOrderType === 'BULK_BUDGET'" :budget="businessOrderData as BulkBudgetDto" />
            <material-receipt-read-only-view v-else-if="detail.businessOrderType === 'MATERIAL_RECEIPT'" :receipt="businessOrderData as MaterialReceiptDto" />
            <payment-request-read-only-view v-else-if="detail.businessOrderType === 'PAYMENT_REQUEST'" :payment="businessOrderData as PaymentRequestDto" />
            <bulk-cost-read-only-view v-else-if="detail.businessOrderType === 'BULK_COST'" :cost="businessOrderData as BulkCostDto" />
            <div v-else class="text-gray-500 p-4">未知单据类型</div>
          </div>
        </div>
      </div>
      <div class="approval-detail-right">
        <div class="approval-detail-scroll">
          <div class="mb-4">
            <div class="font-semibold mb-2 text-gray-700">审批流程</div>
            <div v-if="timeline.length > 0">
              <el-table :data="timeline" border size="small">
                <el-table-column label="处理人" width="80" header-align="center">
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
                <el-table-column label="操作详情" min-width="140" header-align="center">
                  <template #default="{ row }">
                    <span v-if="row.type === 'task'">
                      <el-tag type="primary" size="small">审批</el-tag>
                      <el-tag :type="getTaskStatusTagType(row.status)" size="small" class="ml-1">
                        {{ DingApprovalTaskStatus[row.status as keyof typeof DingApprovalTaskStatus]?.label || row.status }}
                      </el-tag>
                      <span v-if="row.result" class="ml-1">
                        → {{ DingApprovalTaskResult[row.result as keyof typeof DingApprovalTaskResult]?.label || row.result }}
                      </span>
                    </span>
                    <span v-else>
                      <el-tag type="success" size="small">操作</el-tag>
                      <span class="ml-1">{{ DingApprovalOperationType[row.operationType as keyof typeof DingApprovalOperationType]?.label || row.operationType }}</span>
                    </span>
                  </template>
                </el-table-column>
                <el-table-column label="时间" width="140" header-align="center">
                  <template #default="{ row }">
                    {{ formatTimestamp(row.time) }}
                  </template>
                </el-table-column>
                <el-table-column label="备注" min-width="100" show-overflow-tooltip>
                  <template #default="{ row }">
                    {{ row.remark || '-' }}
                  </template>
                </el-table-column>
              </el-table>
            </div>
            <div v-else class="text-gray-500 text-sm">暂无审批流程和操作记录</div>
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
import { computed, onMounted, ref, watch } from 'vue';
import type { DingApprovalDetailDto } from '@/application/model/dto/DingApprovalDetailDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import type { BulkBudgetDto } from '@/application/model/dto/BulkBudgetDto';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { PaymentRequestDto } from '@/application/model/dto/PaymentRequestDto';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto';
import DingApprovalTaskStatus from '@/application/model/enums/DingApprovalTaskStatus.ts';
import DingApprovalTaskResult from '@/application/model/enums/DingApprovalTaskResult.ts';
import DingApprovalOperationType from '@/application/model/enums/DingApprovalOperationType.ts';
import DingApprovalStatus from '@/application/model/enums/DingApprovalStatus.ts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import productionContractApi from '@/application/api/productionContractApi.ts';
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts';
import bulkBudgetApi from '@/application/api/bulkBudgetApi.ts';
import materialReceiptApi from '@/application/api/materialReceiptApi.ts';
import paymentRequestApi from '@/application/api/paymentRequestApi.ts';
import bulkCostApi from '@/application/api/bulkCostApi.ts';
import PurchaseOrderReadOnlyView from '@/application/view/domain/approval/PurchaseOrderReadOnlyView.vue';
import ProductionContractReadOnlyView from '@/application/view/domain/approval/ProductionContractReadOnlyView.vue';
import QuotationReadOnlyView from '@/application/view/domain/approval/QuotationReadOnlyView.vue';
import BulkBudgetReadOnlyView from '@/application/view/domain/approval/BulkBudgetReadOnlyView.vue';
import MaterialReceiptReadOnlyView from '@/application/view/domain/approval/MaterialReceiptReadOnlyView.vue';
import PaymentRequestReadOnlyView from '@/application/view/domain/approval/PaymentRequestReadOnlyView.vue';
import BulkCostReadOnlyView from '@/application/view/domain/approval/BulkCostReadOnlyView.vue';

const props = defineProps<{
  detail: DingApprovalDetailDto;
  canOperate?: boolean;
}>();

const emit = defineEmits<{
  comment: [];
  forward: [];
  execute: [result: 'agree' | 'refuse'];
}>();

const businessOrderData = ref<PurchaseOrderDto | ProductionContractDto | BulkQuotationDto | BulkBudgetDto | MaterialReceiptDto | PaymentRequestDto | BulkCostDto | null>(null);
const loading = ref(false);

interface TimelineItem {
  time: number;
  userName?: string;
  avatar?: string;
  type: 'task' | 'operation';
  status?: string;
  result?: string;
  operationType?: string;
  remark?: string;
}

const timeline = computed<TimelineItem[]>(() => {
  const items: TimelineItem[] = [];
  
  if (props.detail.tasks) {
    for (const task of props.detail.tasks) {
      const time = task.finishTime || task.createTime;
      if (time) {
        items.push({
          time,
          userName: task.userName,
          avatar: task.avatar,
          type: 'task',
          status: task.taskStatus,
          result: task.taskResult,
        });
      }
    }
  }
  
  if (props.detail.operationRecords) {
    for (const record of props.detail.operationRecords) {
      if (record.date) {
        items.push({
          time: record.date,
          userName: record.userName,
          avatar: record.avatar,
          type: 'operation',
          operationType: record.operationType,
          remark: record.remark,
        });
      }
    }
  }
  
  return items.sort((a, b) => a.time - b.time);
});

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
    } else if (props.detail.businessOrderType === 'BULK_BUDGET') {
      businessOrderData.value = await bulkBudgetApi.getById(props.detail.businessOrderId);
    } else if (props.detail.businessOrderType === 'MATERIAL_RECEIPT') {
      businessOrderData.value = await materialReceiptApi.getById(props.detail.businessOrderId);
    } else if (props.detail.businessOrderType === 'PAYMENT_REQUEST') {
      businessOrderData.value = await paymentRequestApi.getById(props.detail.businessOrderId);
    } else if (props.detail.businessOrderType === 'BULK_COST') {
      businessOrderData.value = await bulkCostApi.getById(props.detail.businessOrderId);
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
