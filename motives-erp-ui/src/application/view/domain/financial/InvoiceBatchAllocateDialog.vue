<template>
  <el-dialog v-model="visible" destroy-on-close title="批量分配发票金额" width="800px" @open="onOpen">
    <div class="mb-4">
      <div class="text-sm text-gray-500 mb-2">
        已选 <span class="font-semibold text-blue-600">{{ receiptItems.length }}</span> 行收料明细，
        结算金额合计: <span class="font-semibold">{{ moneyCn(totalSettlementAmount) }}</span>
      </div>
    </div>

    <div class="mb-4 flex gap-4">
      <div class="flex-1">
        <div class="text-xs text-gray-500 mb-1">选择发票</div>
        <el-select v-model="selectedInvoiceId" class="w-full" placeholder="请选择发票" size="small">
          <el-option
            v-for="inv in invoices"
            :key="inv.id"
            :label="`${inv.invoiceNo || `#${inv.id}`} (余量 ${moneyCn(inv.surplusAmount)})`"
            :value="inv.id"
          />
        </el-select>
      </div>
      <div>
        <div class="text-xs text-gray-500 mb-1">分配方式</div>
        <el-radio-group v-model="allocateMode" size="small">
          <el-radio-button value="RATIO">按结算金额比例</el-radio-button>
          <el-radio-button value="EQUAL">平均分配</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div class="mb-2 text-xs text-gray-500">预览分配结果:</div>
    <el-table :data="previewRows" border max-height="320" size="small">
      <el-table-column type="index" label="#" width="40" align="center" />
      <el-table-column label="收料明细ID" prop="receiptItemId" width="100" align="center" />
      <el-table-column label="物料" min-width="160">
        <template #default="{ row }">
          <div class="text-xs">
            <div class="font-semibold">{{ row.materialName || '-' }}</div>
            <div v-if="row.supplierArticle" class="text-gray-500">供应商品号: {{ row.supplierArticle }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column align="right" label="结算金额" width="100">
        <template #default="{ row }">
          {{ moneyCn(row.settledAmount) }}
        </template>
      </el-table-column>
      <el-table-column align="right" label="分配金额" width="120">
        <template #default="{ row }">
          <el-input-number
            v-model="row.allocateAmount"
            :controls="false"
            :min="0"
            :precision="2"
            size="small"
            class="w-full"
          />
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-3 flex justify-between items-center text-sm">
      <div class="text-gray-500">
        分配合计: <span class="font-semibold text-red-600">{{ moneyCn(totalAllocateAmount) }}</span>
        <span v-if="selectedInvoice" class="ml-4">
          发票余量: <span class="font-semibold">{{ moneyCn(selectedInvoice.surplusAmount) }}</span>
        </span>
      </div>
      <div v-if="isOverBudget" class="text-red-500 text-xs">分配金额超过发票余量</div>
    </div>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!canConfirm" type="primary" @click="handleConfirm">确认分配</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from "vue";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import type { InvoiceMatchRequestBatchAllocateCommand } from "@/application/model/command/InvoiceMatchRequestBatchAllocateCommand.ts";

const visible = defineModel<boolean>({ default: false });

const props = defineProps<{
  invoices: InvoiceDto[];
  receiptItems: MaterialPurchaseSettlementPickReceiptItemDto[];
}>();

const emit = defineEmits<{
  confirm: [command: InvoiceMatchRequestBatchAllocateCommand];
}>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const selectedInvoiceId = ref<number | undefined>(undefined);
const allocateMode = ref<"RATIO" | "EQUAL">("RATIO");
const previewRows = ref<Array<{
  receiptItemId: number;
  materialName?: string;
  supplierArticle?: string;
  settledAmount: number;
  allocateAmount: number;
}>>([]);

const selectedInvoice = computed(() => props.invoices.find((x) => x.id === selectedInvoiceId.value));

const totalSettlementAmount = computed(() =>
  props.receiptItems.reduce((sum, item) => sum + (item.item?.settledAmount ?? 0), 0),
);

const totalAllocateAmount = computed(() =>
  previewRows.value.reduce((sum, row) => sum + (row.allocateAmount ?? 0), 0),
);

const isOverBudget = computed(() => {
  if (!selectedInvoice.value) return false;
  return totalAllocateAmount.value > (selectedInvoice.value.surplusAmount ?? 0);
});

const canConfirm = computed(() => {
  return selectedInvoiceId.value && !isOverBudget.value && totalAllocateAmount.value > 0;
});

const onOpen = () => {
  selectedInvoiceId.value = undefined;
  allocateMode.value = "RATIO";
  buildPreviewRows();
};

const buildPreviewRows = () => {
  const items = props.receiptItems;
  const total = totalSettlementAmount.value;

  previewRows.value = items.map((item) => {
    const settledAmount = item.item?.settledAmount ?? 0;
    let allocateAmount = 0;

    if (allocateMode.value === "RATIO" && total > 0) {
      allocateAmount = Number(((settledAmount / total) * (selectedInvoice.value?.surplusAmount ?? 0)).toFixed(2));
    } else if (allocateMode.value === "EQUAL" && items.length > 0) {
      allocateAmount = Number(((selectedInvoice.value?.surplusAmount ?? 0) / items.length).toFixed(2));
    }

    return {
      receiptItemId: item.receiptItemId ?? item.item?.id ?? 0,
      materialName: item.item?.material?.invoiceName,
      supplierArticle: item.item?.material?.supplierArticle,
      settledAmount,
      allocateAmount,
    };
  });
};

watch([selectedInvoiceId, allocateMode], () => {
  if (selectedInvoiceId.value) {
    buildPreviewRows();
  }
});

const handleConfirm = () => {
  if (!selectedInvoiceId.value) return;

  const command: InvoiceMatchRequestBatchAllocateCommand = {
    allocations: previewRows.value
      .filter((row) => row.allocateAmount > 0)
      .map((row) => ({
        materialPurchaseReceiptItemId: row.receiptItemId,
        invoiceId: selectedInvoiceId.value!,
        usedAmountWithTax: row.allocateAmount,
      })),
  };

  emit("confirm", command);
  visible.value = false;
};
</script>