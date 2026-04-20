<template>
  <el-dialog v-model="visible" destroy-on-close title="选择发票开票" width="1000px" top="6vh" @open="onOpen">
    <div class="mb-2 text-sm text-gray-500">
      提示：直接填写开票金额，金额大于 0 的发票将在确定时生效
    </div>
    <el-table
      :data="rows"
      border
      max-height="500"
      row-key="id"
      size="small"
    >
      <el-table-column label="发票号码" min-width="160" prop="invoiceNo" show-overflow-tooltip />
      <el-table-column label="开票日期" prop="invoiceDate" width="100" />
      <el-table-column align="right" label="价税合计" width="100">
        <template #default="{ row }">{{ moneyCn(row.totalAmount) }}</template>
      </el-table-column>
      <el-table-column align="right" label="发票余量" width="100">
        <template #default="{ row }">
          <span :class="(row.surplusAmount ?? 0) > 0 ? 'text-green-600 font-semibold' : 'text-gray-400'">
            {{ moneyCn(row.surplusAmount) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="开票金额" width="180">
        <template #default="{ row }">
          <div class="flex items-center justify-end gap-1">
            <el-input-number
              v-model="usageMap[row.id!].usedAmount"
              :controls="false"
              :min="0"
              :max="getMaxUsedAmount(row)"
              :precision="2"
              size="small"
              style="width: 90px"
              placeholder="金额"
              @change="() => clampUsedAmount(row)"
            />
            <el-button
              :disabled="(row.surplusAmount ?? 0) <= 0"
              link
              size="small"
              type="primary"
              @click="fullAllocateRow(row)"
            >
              全开
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <template #footer>
      <div class="flex justify-between items-center">
        <span class="text-sm text-gray-500">
          已选择 {{ selectedCount }} 张发票，合计 {{ moneyCn(totalAmount) }}
        </span>
        <div>
          <el-button @click="visible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirm">确定</el-button>
        </div>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, reactive, ref } from "vue";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";

const visible = defineModel<boolean>({ default: false });

const props = defineProps<{
  invoices: InvoiceDto[];
  presetAllocations?: { invoiceId: number; usedAmountWithTax?: number }[];
}>();

const emit = defineEmits<{
  confirm: [allocations: { invoiceId: number; usedAmountWithTax?: number }[]];
}>();

const rows = ref<InvoiceDto[]>([]);
const usageMap = reactive<Record<number, { usedAmount?: number }>>({});
const presetAllocMap = ref<Map<number, number>>(new Map());

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const selectedCount = computed(() => {
  return rows.value.filter((x) => (usageMap[x.id!]?.usedAmount ?? 0) > 0).length;
});

const totalAmount = computed(() => {
  return rows.value.reduce((sum, x) => sum + (usageMap[x.id!]?.usedAmount ?? 0), 0);
});

const getMaxUsedAmount = (row: InvoiceDto) => {
  if (!row?.id) return undefined;
  const surplus = row.surplusAmount ?? 0;
  const preset = presetAllocMap.value.get(row.id) ?? 0;
  // 如果发票已全部用完（surplus<=0），仍然允许保留原有分配金额，不允许再增加
  if (surplus <= 0 && preset > 0) {
    return preset;
  }
  if (surplus > 0 && preset > 0) {
    return surplus + preset;
  }
  return surplus > 0 ? surplus : undefined;
};

const clampUsedAmount = (row: InvoiceDto) => {
  if (!row?.id) return;
  const max = getMaxUsedAmount(row);
  const used = usageMap[row.id].usedAmount;
  if (used == null) return;
  if (used < 0) usageMap[row.id].usedAmount = 0;
  if (max != null && used > max) usageMap[row.id].usedAmount = max;
};

const fullAllocateRow = (row: InvoiceDto) => {
  if (!row?.id) return;
  const max = getMaxUsedAmount(row) ?? 0;
  if (max > 0) {
    usageMap[row.id].usedAmount = max;
  }
};

const onOpen = () => {
  rows.value = (props.invoices ?? []).filter((x) => x?.id != null);
  for (const key of Object.keys(usageMap)) {
    delete usageMap[Number(key)];
  }
  presetAllocMap.value = new Map();
  for (const inv of rows.value) {
    usageMap[inv.id!] = { usedAmount: undefined };
  }
  for (const a of props.presetAllocations ?? []) {
    if (!a?.invoiceId) continue;
    presetAllocMap.value.set(a.invoiceId, a.usedAmountWithTax ?? 0);
  }
  for (const inv of rows.value) {
    const id = inv.id!;
    if (presetAllocMap.value.has(id)) {
      usageMap[id].usedAmount = presetAllocMap.value.get(id);
    }
  }
};

const handleConfirm = () => {
  const out = rows.value
    .filter((x) => x.id != null && (usageMap[x.id!]?.usedAmount ?? 0) > 0)
    .map((x) => ({
      invoiceId: x.id!,
      usedAmountWithTax: usageMap[x.id!]!.usedAmount!,
    }));
  emit("confirm", out);
  visible.value = false;
};
</script>