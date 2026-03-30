<template>
  <el-dialog v-model="visible" title="选择产线需求" width="950px" :close-on-click-modal="false" @close="handleClose">
    <div class="mb-3 flex items-center gap-4">
      <span class="text-gray-600">预计收料:</span>
      <el-input v-model.number="totalDispatchQty" type="number" :precision="2" size="small" style="width: 120px" placeholder="可选"/>
      <el-button size="small" type="primary" @click="handleAutoAllocate">自动分配</el-button>
      <el-button size="small" @click="handleClearDispatch">清空</el-button>
    </div>

    <div v-if="showAllocationCompare" class="mb-3 p-3 bg-gray-50 rounded border">
      <div class="flex items-center gap-3 text-sm mb-2">
        <span class="font-semibold">📊 分配预览</span>
      </div>
      <div class="flex items-center gap-3 text-sm flex-wrap">
        <span>预计收料: <b>{{ fmtNum(totalDispatchQty || 0) }}</b></span>
        <span>|</span>
        <span>待发合计: <b>{{ fmtNum(totalPendingQty) }}</b></span>
        <span>|</span>
        <span>可分配: <b class="text-green-600">{{ fmtNum(canAllocateQty) }}</b></span>
      </div>
      <el-alert v-if="allocationPreview" :type="allocationPreview.type" :closable="false" class="mt-2" show-icon>
        {{ allocationPreview.message }}
      </el-alert>
    </div>

    <div class="mb-2 p-2 bg-gray-50 rounded">
      <div class="flex items-center gap-3 text-sm">
        <span class="font-semibold">📊 分配汇总</span>
      </div>
      <div class="flex items-center gap-3 text-sm mt-1 flex-wrap">
        <span>已分配: <b>{{ fmtNum(totalAllocatedQty) }}</b></span>
        <span>|</span>
        <span>正常分配: <b class="text-green-600">{{ fmtNum(summary.normal) }}</b></span>
        <span v-if="summary.over > 0">|</span>
        <span v-if="summary.over > 0" class="text-red-600">超发: <b>{{ fmtNum(summary.over) }}</b></span>
        <span v-if="summary.shortage > 0">|</span>
        <span v-if="summary.shortage > 0" class="text-orange-600">缺料: <b>{{ fmtNum(summary.shortage) }}</b></span>
      </div>
      <el-alert v-if="overallStatus" :type="overallStatus.type" :closable="false" class="mt-2" show-icon>
        {{ overallStatus.message }}
      </el-alert>
    </div>

    <el-table :data="requestGrid.rows" row-key="id" border show-overflow-tooltip @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50"/>
      <el-table-column label="工厂" prop="factory.shortName" width="80"/>
      <el-table-column label="大货订单" prop="bulkOrder.no" width="120"/>
      <el-table-column label="客户PO" prop="bulkOrder.po" width="120"/>
      <el-table-column label="款式" prop="style.styleNo" width="100"/>
      <el-table-column label="待发" width="80" align="right">
        <template #default="{row}">
          <span :class="{'text-orange-600': getRequestPendingQty(row) > 0, 'text-green-600': getRequestPendingQty(row) === 0}">
            {{ fmtNum(getRequestPendingQty(row)) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="本次发料" width="110" align="right">
        <template #default="{row}">
          <el-input v-model.number="row.dispatchQty" type="number" :precision="2" size="small" placeholder="数量"/>
        </template>
      </el-table-column>
      <el-table-column label="分配结果" width="120" align="center">
        <template #default="{row}">
          <span :class="getAllocationResult(row).class">{{ getAllocationResult(row).text }}</span>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleConfirm">确认收料</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import useDataGrid from "@/framework/util/useDataGrid";
import materialPurchaseReceiptApi from "@/application/api/materialPurchaseReceiptApi";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import type {MaterialPurchaseContractEntryDto} from "@/application/model/dto/MaterialPurchaseContractEntryDto";
import type {ProductionMaterialRequestDto} from "@/application/model/dto/ProductionMaterialRequestDto";

interface DispatchRequest {
  productionMaterialRequestId: number;
  dispatchQty: number;
}

interface AllocationResult {
  status: 'none' | 'normal' | 'over' | 'shortage';
  text: string;
  class: string;
}

const props = defineProps<{
  receiptId?: number;
  entry?: MaterialPurchaseContractEntryDto;
}>();

const emits = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const requestGrid = useDataGrid<ProductionMaterialRequestDto & {dispatchQty?: number}>();
const totalDispatchQty = ref<number>();

const fmtNum = (v: number) => utils.formatter.number(v, {digits: 2});

const getRequestPendingQty = (row: ProductionMaterialRequestDto) => {
  const demand = row.purchaseDemandQty ?? 0;
  const received = row.receivedQty ?? 0;
  return demand - received;
};

const totalPendingQty = computed(() => 
  requestGrid.rows.reduce((sum, r) => sum + getRequestPendingQty(r), 0)
);

const totalAllocatedQty = computed(() => 
  requestGrid.rows.reduce((sum, r) => sum + (r.dispatchQty || 0), 0)
);

const showAllocationCompare = computed(() => {
  return totalDispatchQty.value !== undefined && totalDispatchQty.value !== null;
});

const canAllocateQty = computed(() => {
  const total = totalDispatchQty.value || 0;
  const pending = totalPendingQty.value;
  return Math.min(total, pending);
});

const allocationPreview = computed(() => {
  if (!showAllocationCompare.value) return null;
  
  const total = totalDispatchQty.value || 0;
  const pending = totalPendingQty.value;
  
  if (total <= pending) {
    if (total === 0) return null;
    return {
      type: 'info',
      message: `预计收料 ${fmtNum(total)} 可全部分配，还有 ${fmtNum(pending - total)} 待发未分配`
    };
  } else {
    return {
      type: 'warning',
      message: `预计收料超过待发合计 ${fmtNum(total - pending)}，分配时部分产线将超发`
    };
  }
});

const getAllocationResult = (row: ProductionMaterialRequestDto & {dispatchQty?: number}): AllocationResult => {
  const pending = getRequestPendingQty(row);
  const allocated = row.dispatchQty || 0;
  
  if (allocated === 0) {
    return { status: 'none', text: '—', class: 'text-gray-400' };
  }
  
  if (pending === 0 && allocated > 0) {
    return { status: 'over', text: `⚠ 超发 ${fmtNum(allocated)}`, class: 'text-red-600 font-semibold' };
  }
  
  if (allocated > pending) {
    const over = allocated - pending;
    return { status: 'over', text: `⚠ 超发 ${fmtNum(over)}`, class: 'text-red-600 font-semibold' };
  }
  
  if (allocated < pending) {
    const shortage = pending - allocated;
    return { status: 'shortage', text: `△ 缺料 ${fmtNum(shortage)}`, class: 'text-orange-600' };
  }
  
  return { status: 'normal', text: '✓ 满足需求', class: 'text-green-600' };
};

const summary = computed(() => {
  let normal = 0;
  let over = 0;
  let shortage = 0;
  
  for (const row of requestGrid.rows) {
    const pending = getRequestPendingQty(row);
    const dispatch = row.dispatchQty || 0;
    
    if (dispatch === 0) continue;
    
    if (dispatch > pending) {
      over += (dispatch - pending);
      normal += pending;
    } else if (dispatch < pending) {
      shortage += (pending - dispatch);
      normal += dispatch;
    } else {
      normal += dispatch;
    }
  }
  
  return { normal, over, shortage };
});

const overallStatus = computed(() => {
  if (totalAllocatedQty.value === 0) return null;
  
  const { over, shortage } = summary.value;
  
  if (over > 0) {
    return {
      type: 'warning',
      message: `总体超发 ${fmtNum(over)}，部分产线将获得超过需求的物料`
    };
  }
  
  if (shortage > 0) {
    return {
      type: 'info',
      message: `总体缺料 ${fmtNum(shortage)}，部分产线需求未完全满足`
    };
  }
  
  return {
    type: 'success',
    message: '所有产线需求已完全满足'
  };
});

const handleAutoAllocate = () => {
  if (!totalDispatchQty.value || totalDispatchQty.value <= 0) {
    Notifier.messageWarning('请输入有效的预计收料数量');
    return;
  }
  let remaining = totalDispatchQty.value;
  for (const row of requestGrid.rows) {
    if (remaining <= 0) {
      row.dispatchQty = 0;
      continue;
    }
    const pending = getRequestPendingQty(row);
    const allocated = Math.min(remaining, pending);
    row.dispatchQty = allocated > 0 ? allocated : 0;
    remaining -= row.dispatchQty;
  }
};

const handleClearDispatch = () => {
  for (const row of requestGrid.rows) {
    row.dispatchQty = undefined;
  }
  totalDispatchQty.value = undefined;
};

const handleSelectionChange = () => {};

const open = async (entry?: MaterialPurchaseContractEntryDto) => {
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单');
    return;
  }
  const targetEntry = entry || props.entry;
  if (!targetEntry) {
    Notifier.messageWarning('合同条目不存在');
    return;
  }
  if (targetEntry.isCompleted) {
    Notifier.messageWarning('该合同条目已标记收料完成，不可继续收料');
    return;
  }
  
  try {
    requestGrid.startLoading();
    const requests = await materialPurchaseReceiptApi.listAvailableProductionMaterialRequests(targetEntry.id);
    requestGrid.updateRows((requests || []).map(r => ({...r, dispatchQty: undefined})));
    totalDispatchQty.value = undefined;
    visible.value = true;
  } finally {
    requestGrid.finishLoading();
  }
};

const handleConfirm = async () => {
  if (!props.receiptId || !props.entry?.id) return;
  
  const selectedRows = requestGrid.rows.filter(r => r.dispatchQty && r.dispatchQty > 0);
  if (selectedRows.length === 0) {
    Notifier.messageWarning('请选择要收料的产线需求并填写发料数量');
    return;
  }
  
  if (summary.value.over > 0) {
    await Notifier.messageConfirm(
      `已分配数量 (${fmtNum(totalAllocatedQty.value)}) 包含超发 ${fmtNum(summary.value.over)}，是否继续？`
    );
  }
  
  try {
    loading.value = true;
    const requests: DispatchRequest[] = selectedRows.map(r => ({
      productionMaterialRequestId: r.id!,
      dispatchQty: r.dispatchQty
    }));
    await materialPurchaseReceiptApi.addItems(props.receiptId, props.entry.id, requests);
    visible.value = false;
    Notifier.messageSuccess('添加成功');
    emits('success');
  } finally {
    loading.value = false;
  }
};

const handleClose = () => {
  requestGrid.updateRows([]);
  totalDispatchQty.value = undefined;
};

watch(() => props.entry, () => {}, {immediate: true});

defineExpose({open});
</script>