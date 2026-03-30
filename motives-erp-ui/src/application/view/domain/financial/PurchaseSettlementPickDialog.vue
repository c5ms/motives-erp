<template>
  <el-dialog v-model="visible" append-to-body align-center destroy-on-close title="选择结算单" width="1320px" @closed="onClosed">
    <div class="mb-2 flex flex-wrap gap-2 items-center">
      <div class="settlement-pick-supplier">
        <supplier-select-v2 v-model="filterSupplierId" clearable placeholder="供应商" class="w-full" />
      </div>
      <el-input v-model="filterContractNo" clearable placeholder="合同编号" style="width: 160px" @keyup.enter="loadPage(true)" />
      <el-input v-model="filterReceiptNo" clearable placeholder="收料单编号" style="width: 160px" @keyup.enter="loadPage(true)" />
      <el-input v-model="filterSettlementNo" clearable placeholder="结算单号" style="width: 160px" @keyup.enter="loadPage(true)" />
      <el-input v-model="filterMaterialKeyword" clearable placeholder="物料" style="width: 160px" @keyup.enter="loadPage(true)" />
      <el-button :icon="Search" type="primary" @click="loadPage(true)">查询</el-button>
    </div>

    <el-table
      ref="tableRef"
      v-loading="grid.isLoading"
      class="settlement-pick-table"
      :data="grid.rows"
      border
      empty-text="暂无结算条目数据"
      max-height="480"
      row-key="receiptItemId"
      @row-click="toggleRowSelection"
      @selection-change="onSelectionChange"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column label="结算单号" min-width="130" prop="settlementNo" show-overflow-tooltip />
      <el-table-column label="收料单号" min-width="130" prop="receiptNo" show-overflow-tooltip />
      <el-table-column label="合同单号" min-width="130" prop="contractNo" show-overflow-tooltip />
      <el-table-column label="供应商" min-width="140">
        <template #default="{ row }">
          {{ row.item?.supplier?.shortName || row.item?.supplier?.name || "-" }}
        </template>
      </el-table-column>
      <el-table-column label="物料" min-width="220" show-overflow-tooltip>
        <template #default="{ row }">
          <div class="text-xs leading-relaxed">
            <div class="font-semibold">{{ row.item?.material?.invoiceName || row.item?.material?.invoiceNameEn || "-" }}</div>
            <div class="text-gray-500">
              <span v-if="row.item?.material?.supplierArticle">供应商品号: {{ row.item.material.supplierArticle }}</span>
              <span v-if="row.item?.material?.color || row.item?.material?.colorEn" class="ml-2"
                >颜色: {{ row.item.material.color || row.item.material.colorEn }}</span
              >
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="right" label="预计" width="80">
        <template #default="{ row }">
          {{ row.item?.expectedQty != null ? utils.formatter.number(row.item.expectedQty, { digits: 2 }) : "-" }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="入库" width="80">
        <template #default="{ row }">
          {{ row.item?.receiveQty != null ? utils.formatter.number(row.item.receiveQty, { digits: 2 }) : "-" }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算数量" width="90">
        <template #default="{ row }">
          {{ row.item?.settledQty != null ? utils.formatter.number(row.item.settledQty, { digits: 2 }) : "-" }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算单价" width="100">
        <template #default="{ row }">
          {{ utils.formatter.money(row.item?.settledUnitPrice ?? 0, { currency: "CNY" }) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算金额" width="110">
        <template #default="{ row }">
          {{ utils.formatter.money(row.item?.settledAmount ?? 0, { currency: "CNY" }) }}
        </template>
      </el-table-column>
      <el-table-column label="差异原因" min-width="120" prop="item.settlementRemark" show-overflow-tooltip />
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
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import materialPurchaseSettlementApi from "@/application/api/materialPurchaseSettlementApi.ts";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import utils from "@/framework/util/Utils.ts";

const visible = defineModel<boolean>({ default: false });

const props = defineProps<{
  presetItemIds: number[];
}>();

const emit = defineEmits<{
  confirm: [rows: MaterialPurchaseSettlementPickReceiptItemDto[]];
}>();

const filterContractNo = ref("");
const filterReceiptNo = ref("");
const filterSettlementNo = ref("");
const filterMaterialKeyword = ref("");
const filterSupplierId = ref<number | undefined>(undefined);
const pickBuffer = ref<MaterialPurchaseSettlementPickReceiptItemDto[]>([]);
const grid = useDataGrid<MaterialPurchaseSettlementPickReceiptItemDto>();
const tableRef = ref<InstanceType<typeof ElTable>>();

const loadPage = async (reset = false) => {
  try {
    if (reset) grid.page.curr = 1;
    grid.startLoading();
    const result = await materialPurchaseSettlementApi.queryPickReceiptItems(
      {
        supplierId: filterSupplierId.value,
        contractNo: filterContractNo.value.trim() || undefined,
        receiptNo: filterReceiptNo.value.trim() || undefined,
        settlementNo: filterSettlementNo.value.trim() || undefined,
        materialKeyword: filterMaterialKeyword.value.trim() || undefined,
        excludeItemIds: props.presetItemIds.length > 0 ? props.presetItemIds : undefined,
      } as any,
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
    filterContractNo.value = "";
    filterReceiptNo.value = "";
    filterSettlementNo.value = "";
    filterMaterialKeyword.value = "";
    filterSupplierId.value = undefined;
    loadPage(true);
  },
  { immediate: true },
);

const toggleRowSelection = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  if (!tableRef.value || !row?.receiptItemId) return;
  tableRef.value.toggleRowSelection(row);
};

const onClosed = () => {
  pickBuffer.value = [];
  nextTick(() => tableRef.value?.clearSelection());
};

const onSelectionChange = (rows: MaterialPurchaseSettlementPickReceiptItemDto[]) => {
  pickBuffer.value = rows;
};

const handleConfirm = () => {
  const map = new Map<number, MaterialPurchaseSettlementPickReceiptItemDto>();
  for (const x of pickBuffer.value) {
    if (x.receiptItemId) map.set(x.receiptItemId, x);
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
