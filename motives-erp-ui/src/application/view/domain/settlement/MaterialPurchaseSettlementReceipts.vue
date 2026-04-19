<template>
  <app-panel :icon="Tickets" title="">
    <template #title>
      <span>收料单</span>
      （<span>{{ receipts.length }} 条</span>）
    </template>

    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" size="small" type="primary" @click="showSelector = true">添加收料单</el-button>
      <el-button :icon="Refresh" size="small" @click="emits('changed')">刷新</el-button>
    </template>

    <el-table v-if="receipts.length" :data="receipts" border empty-text="暂无收料单" row-key="id" show-overflow-tooltip size="small">
      <el-table-column label="收料单号" width="160">
        <template #default="{ row }">
          <router-link :to="{ name: SystemPages.material_receipt_mgr, query: { id: row.id } }" class="text-blue-600 hover:underline">
            {{ row.no }}
          </router-link>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="批次日期" prop="batchDate" width="110"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseReceiptStatus)" align="center" label="状态" prop="status" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" label="物料类别" prop="materialCategory" width="110"/>
      <el-table-column v-if="canEdit" align="center" fixed="right" label="操作" width="80">
        <template #default="{ row }">
          <el-button :disabled="row.isSettled" :icon="Delete" link type="danger" @click="handleRemove(row.id)"/>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-8">暂无收料单，请点击&quot;添加收料单&quot;按钮</div>

    <el-dialog v-model="showSelector" title="选择收料单" width="900px">
      <div class="mb-4">
        <el-button :icon="Refresh" :loading="loadingAvailable" @click="loadAvailable()">刷新</el-button>
      </div>
      <el-table
        ref="availableTableRef"
        :data="availableReceipts"
        border
        empty-text="暂无可添加的收料单"
        row-key="id"
        show-overflow-tooltip
        @row-click="handleAvailableRowClick"
        @selection-change="handleSelectionChange"
      >
        <el-table-column align="center" type="selection" width="50"/>
        <el-table-column label="收料单号" prop="no" width="140"/>
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="批次日期" prop="batchDate" width="100"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseReceiptStatus)" align="center" label="状态" prop="status" width="80"/>
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" label="物料类别" prop="materialCategory" width="80"/>
        <el-table-column align="center" label="条目数" width="80">
          <template #default="{ row }">
            {{ row.items?.length ?? 0 }}
          </template>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_datetime)" label="创建时间" prop="createAt" width="160"/>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ selectedReceiptIds.length }} 个</span>
          <div class="flex gap-2">
            <el-button @click="showSelector = false">取消</el-button>
            <el-button :disabled="selectedReceiptIds.length === 0" :loading="addingReceipts" type="primary" @click="handleConfirmAdd">确定</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, toRefs, watch } from "vue";
import { Delete, Plus, Refresh, Tickets } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import { SystemPages } from "@/application/common/SystemPages";
import materialPurchaseSettlementApi from "@/application/api/materialPurchaseSettlementApi";
import Notifier from "@/framework/util/Notifier";
import type { MaterialPurchaseReceiptDto } from "@/application/model/dto/MaterialPurchaseReceiptDto";
import type { MaterialPurchaseReceiptVo } from "@/application/model/dto/MaterialPurchaseReceiptVo";

const props = withDefaults(defineProps<{
  settlementId: number;
  contractId: number;
  receipts?: MaterialPurchaseReceiptVo[];
  canEdit: boolean;
  version?: number;
}>(), {
  receipts: () => [],
});

const emits = defineEmits<{ (e: "changed"): void }>();

const { receipts } = toRefs(props);

const showSelector = ref(false);
const availableReceipts = ref<MaterialPurchaseReceiptDto[]>([]);
const availableTableRef = ref<any>(null);
const selectedReceiptIds = ref<number[]>([]);
const loadingAvailable = ref(false);
const addingReceipts = ref(false);

const loadAvailable = async () => {
  if (!props.contractId) return;
  try {
    loadingAvailable.value = true;
    availableReceipts.value = await materialPurchaseSettlementApi.listAvailableReceipts(props.contractId);
  } finally {
    loadingAvailable.value = false;
  }
};

const handleSelectionChange = (selection: MaterialPurchaseReceiptDto[]) => {
  selectedReceiptIds.value = selection.map(r => r.id!);
};

const handleAvailableRowClick = (row: MaterialPurchaseReceiptDto) => {
  availableTableRef.value?.toggleRowSelection?.(row);
};

const handleConfirmAdd = async () => {
  if (selectedReceiptIds.value.length === 0 || !props.settlementId) return;
  try {
    addingReceipts.value = true;
    await materialPurchaseSettlementApi.addReceipts(props.settlementId, selectedReceiptIds.value);
    Notifier.messageSuccess("已添加收料单");
    showSelector.value = false;
    selectedReceiptIds.value = [];
    emits("changed");
  } finally {
    addingReceipts.value = false;
  }
};

const handleRemove = async (receiptId: number) => {
  await Notifier.messageConfirm("确认移除该收料单吗？移除后该收料单的条目将从结算单中解绑。");
  await materialPurchaseSettlementApi.removeReceipt(props.settlementId, receiptId);
  Notifier.messageSuccess("已移除收料单");
  emits("changed");
};

watch(showSelector, (val) => {
  if (val) loadAvailable();
});
</script>

