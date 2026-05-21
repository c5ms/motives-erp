<template>
  <el-dialog v-model="visible" title="选择产线需求" width="850px" :close-on-click-modal="false" @close="handleClose">
    <div v-if="entry" class="mb-3 p-3 bg-blue-50 rounded border border-blue-200">
      <div class="flex items-center gap-2 mb-2">
        <span class="text-blue-600 font-semibold">📦 当前采购条目</span>
      </div>
      <div class="flex items-center gap-4 text-sm flex-wrap">
        <span>供应商品号: <b>{{ entry.material?.supplierArticle || '-' }}</b></span>
        <span>客户品号: <b>{{ entry.material?.customerArticle || '-' }}</b></span>
        <span>品名: <b>{{ entry.material?.invoiceName || '-' }}</b></span>
      </div>
      <div class="flex items-center gap-4 text-sm mt-2">
        <span>合同数量: <b class="text-blue-700">{{ fmtNum(getBaseUnitQty(entry.purchaseQty, entry.material?.conversionRate)) }}</b> {{ getBaseUnit(entry.material) }}</span>
        <span>已收数量: <b class="text-green-600">{{ fmtNum(entry.settledQty ?? 0) }}</b> {{ getBaseUnit(entry.material) }}</span>
        <span>待收数量: <b class="text-orange-600">{{ fmtNum(getBaseUnitQty(entry.purchaseQty, entry.material?.conversionRate) - (entry.settledQty ?? 0)) }}</b> {{ getBaseUnit(entry.material) }}</span>
      </div>
    </div>

    <div class="mb-3 p-3 bg-gray-50 rounded border">
      <div class="flex items-center gap-2 text-sm flex-wrap">
        <span class="text-gray-600">预计收料:</span>
        <el-input v-model.number="totalDispatchQty" type="number" :precision="2" size="small" style="width: 100px" placeholder="可选"/>
        <el-button size="small" type="primary" @click="handleAutoAllocate">自动分配</el-button>
        <el-button size="small" @click="handleClearDispatch">清空</el-button>
        <span class="mx-2 text-gray-300">|</span>
        <span>待发合计: <b>{{ fmtNum(totalPendingQty) }}</b></span>
        <span>已分配: <b>{{ fmtNum(totalAllocatedQty) }}</b></span>
        <span v-if="summary.normal > 0" class="text-green-600">满足: <b>{{ fmtNum(summary.normal) }}</b></span>
        <span v-if="summary.over > 0" class="text-red-600 font-semibold">⚠ 超发: <b>{{ fmtNum(summary.over) }}</b></span>
        <span v-if="summary.shortage > 0" class="text-orange-600">剩余待发: <b>{{ fmtNum(summary.shortage) }}</b></span>
      </div>
      <el-alert v-if="allocationPreview" :type="allocationPreview.type" :closable="false" class="mt-2" show-icon>
        {{ allocationPreview.message }}
      </el-alert>
    </div>

    <el-table :data="requestGrid.rows" row-key="id" border show-overflow-tooltip @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="50"/>
      <el-table-column label="工厂" prop="factory.shortName" width="70"/>
      <el-table-column label="大货订单" prop="bulkOrder.no" width="110"/>
      <el-table-column label="客户PO" prop="bulkOrder.po" width="100"/>
      <el-table-column label="款式" prop="style.styleNo" width="90"/>
      <el-table-column label="需求对比" width="120" align="right">
        <template #default="{row}">
          <div class="leading-tight">
            <span>采购 <b>{{ fmtNum(row.purchaseDemandQty ?? 0) }}</b></span>
            <span class="text-gray-400 text-xs block">
              生产 {{ fmtNum(getDisplayProductionQty(row)) }} <span :class="getDemandDiffClass(row)">{{ getDemandDiffText(row) }}</span>
            </span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="进度" width="100" align="right">
        <template #default="{row}">
          <span class="text-gray-500">已{{ fmtNum(row.receivedQty ?? 0) }}</span>
          <span :class="getRequestPendingQty(row) > 0 ? 'text-orange-600 font-semibold' : 'text-green-600'"> 待{{ fmtNum(getRequestPendingQty(row)) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="本次发料" width="100" align="right">
        <template #default="{row}">
          <el-input v-model.number="row.dispatchQty" type="number" :precision="2" size="small" placeholder="数量"/>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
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
import materialReceiptApi from "@/application/api/materialReceiptApi";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import BizDictionary from "@/application/dictionary/BizDictionary";
import type {PurchaseOrderEntryDto} from "@/application/model/dto/PurchaseOrderEntryDto";
import type {ProductionMaterialRequestDto} from "@/application/model/dto/ProductionMaterialRequestDto";

interface DispatchRequest {
  productionMaterialRequestId: number;
  expectedQty: number;
}

interface AllocationResult {
  status: 'none' | 'normal' | 'over' | 'shortage';
  text: string;
  class: string;
}

const props = defineProps<{
  receiptId?: number;
  entry?: PurchaseOrderEntryDto;
}>();

const emits = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const requestGrid = useDataGrid<ProductionMaterialRequestDto & {dispatchQty?: number}>();
const totalDispatchQty = ref<number>();

const fmtNum = (v: number) => utils.formatter.number(v, {digits: 2});

const getBaseUnit = (material?: any) => {
  return BizDictionary.MaterialUnit.findLabel(material?.baseUnit) || material?.baseUnit || '-';
};

const getBaseUnitQty = (purchaseQty: number | undefined, conversionRate: number | undefined) => {
  const qty = purchaseQty ?? 0;
  const rate = conversionRate ?? 1;
  return qty * rate;
};

const isBulkBomRequest = (row: ProductionMaterialRequestDto) => {
  return row.bulkBom != null;
};

const isVasBomRequest = (row: ProductionMaterialRequestDto) => {
  return row.vasBom != null || row.vasBomItem != null;
};

const getRequestPendingQty = (row: ProductionMaterialRequestDto) => {
  if (isBulkBomRequest(row)) {
    const demand = row.purchaseDemandQty ?? 0;
    const received = row.receivedQty ?? 0;
    return demand - received;
  }
  if (isVasBomRequest(row)) {
    const demand = row.productionDemandQty ?? 0;
    const received = row.receivedQty ?? 0;
    return demand - received;
  }
  const demand = row.purchaseDemandQty ?? 0;
  const received = row.receivedQty ?? 0;
  return demand - received;
};

const getDisplayProductionQty = (row: ProductionMaterialRequestDto) => {
  if (isBulkBomRequest(row)) {
    return row.purchaseDemandQty ?? 0;
  }
  return row.productionDemandQty ?? 0;
};

const getDemandDiff = (row: ProductionMaterialRequestDto) => {
  if (isBulkBomRequest(row)) {
    return 0;
  }
  const purchase = row.purchaseDemandQty ?? 0;
  const production = row.productionDemandQty ?? 0;
  return purchase - production;
};

const getDemandDiffText = (row: ProductionMaterialRequestDto) => {
  if (isBulkBomRequest(row)) {
    return '';
  }
  const diff = getDemandDiff(row);
  if (diff === 0) return '';
  const arrow = diff > 0 ? '↑' : '↓';
  return `(${diff > 0 ? '+' : ''}${diff}${arrow})`;
};

const getDemandDiffClass = (row: ProductionMaterialRequestDto) => {
  if (isBulkBomRequest(row)) {
    return '';
  }
  const diff = getDemandDiff(row);
  if (diff > 0) return 'text-red-500';
  if (diff < 0) return 'text-orange-500';
  return '';
};

const totalPendingQty = computed(() => 
  requestGrid.rows.reduce((sum, r) => sum + getRequestPendingQty(r), 0)
);

const totalAllocatedQty = computed(() => 
  requestGrid.rows.reduce((sum, r) => sum + (r.dispatchQty || 0), 0)
);

const allocationPreview = computed(() => {
  if (totalDispatchQty.value === undefined || totalDispatchQty.value === null) return null;
  
  const total = totalDispatchQty.value || 0;
  const pending = totalPendingQty.value;
  
  if (total <= pending) {
    if (total === 0) return null;
    return {
      type: 'info',
      message: `预计收料 ${fmtNum(total)} 可全部分配，还有 ${fmtNum(pending - total)} 待发未分配`
    };
  } else {
    const remaining = total - pending;
    return {
      type: 'success',
      message: `预计收料可满足全部产线需求，剩余 ${fmtNum(remaining)} 可额外分配`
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

const open = async (entry?: PurchaseOrderEntryDto) => {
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
    const requests = await materialReceiptApi.listAvailableProductionMaterialRequests(targetEntry.id!);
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
      expectedQty: r.dispatchQty ?? 0
    }));
    await materialReceiptApi.addBatch({ receiptId: props.receiptId, purchaseOrderEntryId: props.entry.id, items: requests });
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
