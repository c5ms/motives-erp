<template>
  <el-dialog
    v-model="visible"
    destroy-on-close
    title="选择发票"
    width="1240px"
    @open="onOpen"
  >
    <div class="mb-2 flex flex-wrap gap-2 items-center">
      <el-input
        v-model="invoiceFilterNo"
        clearable
        placeholder="发票号码"
        style="width: 220px"
        @keyup.enter="loadInvoicePage(true)"
      />
      <el-input
        v-model="invoiceFilterSellName"
        clearable
        placeholder="销售方"
        style="width: 220px"
        @keyup.enter="loadInvoicePage(true)"
      />
      <el-button :icon="Search" type="primary" @click="loadInvoicePage(true)">查询</el-button>
    </div>
    <el-table
      ref="tableRef"
      v-loading="invoiceGrid.isLoading"
      class="invoice-pick-table"
      :data="invoiceGrid.rows"
      border
      max-height="400"
      row-key="id"
      @row-click="onRowClick"
      @selection-change="onSelectionChange"
    >
      <el-table-column type="selection" width="48" />
      <el-table-column label="发票号码" min-width="120" prop="invoiceNo" show-overflow-tooltip />
      <el-table-column label="开票日期" prop="invoiceDate" width="110" />
      <el-table-column label="购买方" min-width="120" prop="buyName" show-overflow-tooltip />
      <el-table-column label="销售方" min-width="120" prop="sellName" show-overflow-tooltip />
      <el-table-column align="right" label="金额(不含税)" width="120">
        <template #default="{ row }">
          {{ moneyCn(row.amount) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="90">
        <template #default="{ row }">
          {{ row.taxRate != null ? utils.formatter.number(Number(row.taxRate), { digits: 2 }) + "%" : "-" }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="税额" width="100">
        <template #default="{ row }">
          {{ moneyCn(row.tax) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="价税合计" width="110">
        <template #default="{ row }">
          {{ moneyCn(row.totalAmount) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="发票余量" width="110">
        <template #default="{ row }">
          <span class="text-red-600 font-semibold">{{ moneyCn(row.surplusAmount) }}</span>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      v-model:current-page="invoiceGrid.page.curr"
      v-model:page-size="invoiceGrid.page.size"
      :page-sizes="[10, 20, 50]"
      :total="invoiceGrid.total"
      class="mt-2"
      layout="total, sizes, prev, pager, next"
      @current-change="loadInvoicePage()"
      @size-change="loadInvoicePage(true)"
    />
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import { Search } from "@element-plus/icons-vue";
import type { ElTable } from "element-plus";
import invoiceApi from "@/application/api/invoiceApi.ts";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";

const visible = defineModel<boolean>({ default: false });

const props = defineProps<{
  presetInvoices: InvoiceDto[];
  /** 本登记已选发票 ID，列表中不再展示（待选仅含未加入本单的） */
  excludeInvoiceIds?: number[];
}>();

const emit = defineEmits<{
  confirm: [invoices: InvoiceDto[]];
}>();

const invoiceFilterNo = ref("");
const invoiceFilterSellName = ref("");
const pickBuffer = ref<InvoiceDto[]>([]);
const invoiceGrid = useDataGrid<InvoiceDto>();
const tableRef = ref<InstanceType<typeof ElTable>>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const loadInvoicePage = async (reset = false) => {
  try {
    if (reset) invoiceGrid.page.curr = 1;
    invoiceGrid.startLoading();
    const no = invoiceFilterNo.value?.trim();
    const sell = invoiceFilterSellName.value?.trim();
    const ex = props.excludeInvoiceIds?.filter((id) => id != null) ?? [];
    const result = await invoiceApi.queryForInvoiceMatchRequest(
      {
        invoiceNo: no || undefined,
        sellName: sell || undefined,
        ...(ex.length ? { excludeIds: ex } : {}),
      },
      invoiceGrid.pagination,
    );
    invoiceGrid.updatePage(result);
  } finally {
    invoiceGrid.finishLoading();
  }
};

const onOpen = () => {
  invoiceFilterNo.value = "";
  invoiceFilterSellName.value = "";
  loadInvoicePage(true);
};

const onRowClick = (row: InvoiceDto, _column: unknown, event: MouseEvent) => {
  const el = event.target as HTMLElement | null;
  if (el?.closest(".el-table-column--selection")) return;
  tableRef.value?.toggleRowSelection(row);
};

const onSelectionChange = (rows: InvoiceDto[]) => {
  pickBuffer.value = rows;
};

const handleConfirm = () => {
  const map = new Map<number, InvoiceDto>();
  for (const x of props.presetInvoices) {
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
.invoice-pick-table :deep(.el-table__body tr) {
  cursor: pointer;
}
</style>
