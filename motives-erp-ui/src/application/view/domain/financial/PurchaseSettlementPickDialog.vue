<template>
  <el-dialog
    v-model="visible"
    append-to-body
    align-center
    destroy-on-close
    title="选择结算单"
    width="1240px"
    @closed="onClosed"
  >
    <div class="mb-2 flex flex-wrap gap-2 items-center">
      <div class="settlement-pick-supplier">
        <supplier-select-v2
          v-model="filterSupplierId"
          :disabled="!!supplierId"
          clearable
          placeholder="供应商"
          class="w-full"
        />
      </div>
      <el-input
        v-model="filterPurchaseContractNo"
        clearable
        placeholder="采购合同号"
        style="width: 180px"
        @keyup.enter="loadPage(true)"
      />
      <el-button :icon="Search" type="primary" @click="loadPage(true)">查询</el-button>
    </div>
    <el-table
      ref="tableRef"
      v-loading="grid.isLoading"
      class="settlement-pick-table"
      :data="grid.rows"
      border
      empty-text="暂无结算单数据"
      max-height="400"
      row-key="id"
      @row-click="toggleRowSelection"
      @selection-change="onSelectionChange"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column label="采购合同号" min-width="140" prop="purchaseContractNo" show-overflow-tooltip />
      <el-table-column label="供应商" min-width="140">
        <template #default="{ row }">
          {{ row.supplier?.shortName || row.supplier?.name || "-" }}
        </template>
      </el-table-column>
      <el-table-column label="类型" prop="type" width="120">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.PurchaseSettlementBizType" :value="row.type" />
        </template>
      </el-table-column>
      <el-table-column align="center" label="币种" prop="currency" width="90" />
      <el-table-column label="结汇方式" prop="paymentMethod" width="120">
        <template #default="{ row }">
          <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="row.paymentMethod" />
        </template>
      </el-table-column>
      <el-table-column align="right" label="应付金额" width="120">
        <template #default="{ row }">
          {{ utils.formatter.money(row.totalAmount ?? 0, { currency: row.currency }) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算总金额" width="120">
        <template #default="{ row }">
          {{ utils.formatter.money(row.settlementAmount ?? 0, { currency: row.currency }) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="补款金额" width="120">
        <template #default="{ row }">
          {{ utils.formatter.money(row.additionAmount ?? 0, { currency: row.currency }) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="扣款金额" width="120">
        <template #default="{ row }">
          {{ utils.formatter.money(row.deductionAmount ?? 0, { currency: row.currency }) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="已付金额" width="120">
        <template #default="{ row }">
          {{ utils.formatter.money(row.paidAmount ?? 0, { currency: row.currency }) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" prop="status" width="120">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.SettlementRequestStatus" :value="row.status" />
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="grid.page.curr"
      v-model:page-size="grid.page.size"
      :page-sizes="[10, 20, 50]"
      :total="grid.total"
      class="mt-2"
      layout="total, sizes, prev, pager, next"
      @current-change="loadPage()"
      @size-change="loadPage(true)"
    />
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { nextTick, ref, watch } from "vue";
import { Search } from "@element-plus/icons-vue";
import type { ElTable } from "element-plus";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import type { PurchaseSettlementDto } from "@/application/model/dto/PurchaseSettlementDto.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import PurchaseSettlementBizType from "@/application/model/enums/PurchaseSettlementBizType.ts";
import utils from "@/framework/util/Utils.ts";

const FABRIC_ACCESSORY_TYPES = [
  PurchaseSettlementBizType.FABRIC_SETTLEMENT.name,
  PurchaseSettlementBizType.ACCESSORY_SETTLEMENT.name,
];

const visible = defineModel<boolean>({ default: false });

const props = defineProps<{
  presetSettlements: PurchaseSettlementDto[];
  /** 已选供应商时锁定筛选，与列表查询一致 */
  supplierId?: number;
}>();

const emit = defineEmits<{
  confirm: [settlements: PurchaseSettlementDto[]];
}>();

const filterPurchaseContractNo = ref("");
const filterSupplierId = ref<number | undefined>(undefined);
const pickBuffer = ref<PurchaseSettlementDto[]>([]);
const grid = useDataGrid<PurchaseSettlementDto>();
const tableRef = ref<InstanceType<typeof ElTable>>();

const loadPage = async (reset = false) => {
  try {
    if (reset) grid.page.curr = 1;
    grid.startLoading();
    const result = await purchaseSettlementApi.query(
      {
        type: FABRIC_ACCESSORY_TYPES,
        supplierId: (props.supplierId ?? filterSupplierId.value) || undefined,
        purchaseContractNo: filterPurchaseContractNo.value.trim() || undefined,
      },
      grid.pagination,
    );
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

watch(
  visible,
  (v) => {
    if (!v) return;
    filterPurchaseContractNo.value = "";
    filterSupplierId.value = props.supplierId ?? undefined;
    loadPage(true);
  },
  { immediate: true },
);

const toggleRowSelection = (row: PurchaseSettlementDto) => {
  if (!tableRef.value || !row?.id) return;
  tableRef.value.toggleRowSelection(row);
};

const onClosed = () => {
  pickBuffer.value = [];
  nextTick(() => tableRef.value?.clearSelection());
};

const onSelectionChange = (rows: PurchaseSettlementDto[]) => {
  pickBuffer.value = rows;
};

const handleConfirm = () => {
  const map = new Map<number, PurchaseSettlementDto>();
  for (const x of props.presetSettlements) {
    if (x.id) map.set(x.id, x);
  }
  for (const x of pickBuffer.value) {
    if (x.id) map.set(x.id, x);
  }
  emit("confirm", [...map.values()]);
  visible.value = false;
};
</script>

<style scoped>
.settlement-pick-supplier {
  width: 180px;
  flex: 0 0 180px;
}
.settlement-pick-supplier :deep(.el-autocomplete) {
  width: 100%;
}
</style>
