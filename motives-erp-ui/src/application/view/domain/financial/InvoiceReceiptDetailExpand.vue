<template>
  <app-panel class="mx-2" title="开票明细">
    <template #buttons>
      <template v-if="!isEditing && canEdit && localDetails.length > 0">
        <el-button size="small" type="primary" @click="startEdit">编辑</el-button>
      </template>
      <template v-if="isEditing">
        <el-button size="small" @click="cancelEdit">取消</el-button>
        <el-button size="small" type="primary" @click="saveEdit">保存</el-button>
      </template>
    </template>

    <div v-if="localDetails.length === 0" class="text-center text-gray-400 py-6 text-sm">
      暂无开票明细，请点击"开票"按钮添加
    </div>

    <el-table v-else :data="localDetails" border size="small" show-overflow-tooltip>
      <el-table-column label="发票号" min-width="120">
        <template #default="{ row }">
          <el-button class="underline" link size="small" type="primary" @click="openInvoiceDetail(row)">
            {{ row.invoiceNo || `#${row.invoiceId}` }}
          </el-button>
        </template>
      </el-table-column>
      <el-table-column align="center" label="开票日期" prop="invoiceDate" width="90" />
      <el-table-column align="right" label="价税合计" width="90">
        <template #default="{ row }">{{ moneyCn(row.invoiceTotalAmount) }}</template>
      </el-table-column>
      <el-table-column align="right" label="可用余量" width="90">
        <template #default="{ row }">
          <span :class="(row.surplusAmount ?? 0) > 0 ? 'text-green-600' : 'text-gray-400'">
            {{ moneyCn(row.surplusAmount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="开票金额" width="130">
        <template #default="{ row }">
          <template v-if="isEditing">
            <div class="flex items-center gap-1">
              <el-input-number
                v-model="row.usedAmountWithTax"
                :controls="false"
                :max="row.invoiceTotalAmount"
                :min="0"
                :precision="2"
                size="small"
                style="width: 80px"
              />
              <el-button link size="small" type="primary" @click="fullAllocate(row)">全开</el-button>
            </div>
          </template>
          <span v-else class="font-semibold text-red-600">{{ moneyCn(row.usedAmountWithTax) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="isEditing" align="center" label="操作" width="50">
        <template #default="{ row }">
          <el-button link size="small" type="danger" @click="removeRow(row)">删</el-button>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { InvoiceMatchRequestItemInvoiceUsageDetailDto } from "@/application/model/dto/InvoiceMatchRequestItemDto.ts";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  row: MaterialPurchaseSettlementPickReceiptItemDto;
  invoices: InvoiceDto[];
  canEdit: boolean;
  detailItems?: InvoiceMatchRequestItemInvoiceUsageDetailDto[];
}>();

const emit = defineEmits<{
  save: [details: InvoiceMatchRequestItemInvoiceUsageDetailDto[]];
  openInvoice: [invoiceId: number];
}>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

interface InvoiceDetailRow extends InvoiceMatchRequestItemInvoiceUsageDetailDto {
  invoiceNo?: string;
  invoiceDate?: string;
  invoiceTotalAmount?: number;
  surplusAmount?: number;
}

const isEditing = ref(false);
const localDetails = ref<InvoiceDetailRow[]>([]);

const buildDetails = () => {
  const details = props.detailItems ?? [];
  const invoiceMap = new Map<number, InvoiceDto>();
  for (const inv of props.invoices) {
    if (inv.id) invoiceMap.set(inv.id, inv);
  }
  localDetails.value = details.map((d) => {
    const inv = invoiceMap.get(d.invoiceId ?? 0);
    return {
      ...d,
      invoiceNo: inv?.invoiceNo,
      invoiceDate: inv?.invoiceDate,
      invoiceTotalAmount: inv?.totalAmount,
      surplusAmount: inv?.surplusAmount,
    };
  });
  isEditing.value = false;
};

watch(
  () => [props.detailItems, props.invoices],
  () => buildDetails(),
  { immediate: true, deep: true }
);

const startEdit = () => {
  isEditing.value = true;
};

const cancelEdit = () => {
  buildDetails();
};

const saveEdit = () => {
  const details: InvoiceMatchRequestItemInvoiceUsageDetailDto[] = localDetails.value
    .filter((d) => (d.usedAmountWithTax ?? 0) > 0)
    .map((d) => ({
      invoiceId: d.invoiceId,
      usedAmountWithTax: d.usedAmountWithTax,
    }));
  emit("save", details);
  isEditing.value = false;
};

const fullAllocate = (row: InvoiceDetailRow) => {
  const surplus = row.surplusAmount ?? 0;
  const current = row.usedAmountWithTax ?? 0;
  row.usedAmountWithTax = surplus + current;
};

const removeRow = (row: InvoiceDetailRow) => {
  const idx = localDetails.value.findIndex((d) => d.invoiceId === row.invoiceId);
  if (idx >= 0) {
    localDetails.value.splice(idx, 1);
  }
};

const openInvoiceDetail = (row: InvoiceDetailRow) => {
  if (row.invoiceId) {
    emit("openInvoice", row.invoiceId);
  }
};
</script>