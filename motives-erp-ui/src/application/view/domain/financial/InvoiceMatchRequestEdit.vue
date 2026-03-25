<template>
  <app-page :is-loading="pageLoading" use-scrollbar>
    <div v-if="form" class="space-y-3">
      <app-panel :icon="Document" title="基础信息">
        <template #buttons>
          <el-button
            v-if="isDraft"
            :disabled="!canSubmitAction"
            :icon="CircleCheck"
            :loading="saveLoading"
            type="success"
            @click="handleSubmit"
          >
            提交
          </el-button>
        </template>
        <el-form class="max-w-5xl" label-width="8em">
          <div class="grid grid-cols-2 gap-x-4">
            <el-form-item label="单据编号">
              <span>{{ form.no || "-" }}</span>
            </el-form-item>
            <el-form-item label="状态">
              <app-dict-render :dictionary="SysDictionary.InvoiceMatchRequestStatus" :value="form.status" />
            </el-form-item>
            <el-form-item label="供应商" required>
              <supplier-select-v2
                v-model="form.supplierId"
                :disabled="!isDraft"
                class="w-full"
                @select="onSupplierSelect"
              />
            </el-form-item>
            <el-form-item label="发票合计">
              <span>{{ moneyCn(form.invoiceTotalAmount) }}</span>
            </el-form-item>
            <el-form-item label="采购结算合计">
              <span>{{ moneyCn(form.receiptTotalAmount) }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel :icon="Tickets" title="发票">
        <template #buttons>
          <span v-if="isDraft && !form.supplierId" class="text-gray-400 text-sm mr-2">请先选择供应商</span>
          <el-button :disabled="!form.supplierId || !isDraft" type="primary" @click="openInvoiceDialog">选择发票</el-button>
        </template>
        <el-table :data="selectedInvoices" border max-height="320" row-key="id" size="small">
          <el-table-column label="发票号码" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              <el-button v-if="row.id" link type="primary" @click="openInvoiceDetail(row)">
                {{ row.invoiceNo || "-" }}
              </el-button>
              <span v-else>{{ row.invoiceNo || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="开票日期" prop="invoiceDate" width="110" />
          <el-table-column label="购买方" min-width="120" prop="buyName" show-overflow-tooltip />
          <el-table-column label="销售方" min-width="120" prop="sellName" show-overflow-tooltip />
          <el-table-column align="right" label="金额(不含税)" width="120">
            <template #default="{ row }">
              {{ moneyCn(row.amount) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="税额" width="100">
            <template #default="{ row }">
              {{ moneyCn(row.tax) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="价税合计" width="110">
            <template #default="{ row }">
              {{ moneyCn(row.totalPrice) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="发票余量" width="110">
            <template #default="{ row }">
              <span class="text-red-600 font-semibold">{{ moneyCn(row.surplusAmount) }}</span>
            </template>
          </el-table-column>
          <el-table-column align="center" fixed="right" label="操作" width="100">
            <template #default="{ row }">
              <el-button :disabled="!isDraft" :icon="Delete" type="danger" @click="removeInvoice(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>

      <app-panel :icon="Box" title="采购结算单">
        <template #buttons>
          <span v-if="isDraft && !form.supplierId" class="text-gray-400 text-sm mr-2">请先选择供应商</span>
          <el-button :disabled="!form.supplierId || !isDraft" type="primary" @click.stop="openSettlementDialog">选择结算单</el-button>
        </template>
        <div v-if="selectedSettlements.length" class="mb-2 text-xs text-gray-600">
          已选择结算单：{{ selectedSettlements.map((x) => x.purchaseContractNo || x.id).join("，") }}
        </div>
        <el-table :data="settlementEntryRows" border max-height="400" row-key="rowKey" size="small">
          <el-table-column label="订单编号" min-width="130" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.bulkOrderNo }}
            </template>
          </el-table-column>
          <el-table-column label="客户订单号" min-width="160" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.customerPo }}
            </template>
          </el-table-column>
          <el-table-column label="物料" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.materialLabel }}
            </template>
          </el-table-column>
          <el-table-column label="颜色" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.colorLabel }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="已结数量" width="100">
            <template #default="{ row }">
              {{ row.settledQuantity != null ? utils.formatter.number(row.settledQuantity, { digits: 4 }) : "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="订单数量" width="100">
            <template #default="{ row }">
              {{ row.quantity != null ? utils.formatter.number(row.quantity, { digits: 4 }) : "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="已收货数量" width="110">
            <template #default="{ row }">
              {{ row.receivedQty != null ? utils.formatter.number(row.receivedQty, { digits: 4 }) : "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="已退货数量" width="110">
            <template #default="{ row }">
              {{ row.returnedQty != null ? utils.formatter.number(row.returnedQty, { digits: 4 }) : "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="订单单价" width="110">
            <template #default="{ row }">
              {{ moneyForSettlement(row.settlementId, row.price) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="订单总金额" width="120">
            <template #default="{ row }">
              {{ moneyForSettlement(row.settlementId, row.orderLineAmount) }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="发票单价" width="110">
            <template #default="{ row }">
              {{ row.matchPrice != null ? moneyCn(row.matchPrice) : "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="发票金额" width="110">
            <template #default="{ row }">
              {{ row.matchAmount != null ? moneyCn(row.matchAmount) : "-" }}
            </template>
          </el-table-column>
          <el-table-column label="扣款类型" min-width="100" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.deductionType || "-" }}
            </template>
          </el-table-column>
          <el-table-column label="扣款说明" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.deductionRemark || "-" }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="扣款金额" width="110">
            <template #default="{ row }">
              {{ row.deductionAmount != null ? moneyCn(row.deductionAmount) : "-" }}
            </template>
          </el-table-column>
          <el-table-column label="发票号" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              {{ row.invoiceNo || "-" }}
            </template>
          </el-table-column>
          <el-table-column align="center" fixed="right" label="操作" width="100">
            <template #default="{ row }">
              <el-button :disabled="!isDraft" :icon="Delete" type="danger" @click="removeSettlementItem(row.item)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <invoice-pick-dialog
      v-model="invoiceDialogVisible"
      :exclude-invoice-ids="form?.invoiceIds ?? []"
      :preset-invoices="selectedInvoices"
      @confirm="onInvoicePickConfirm"
    />
    <purchase-settlement-pick-dialog
      v-if="settlementDialogVisible"
      v-model="settlementDialogVisible"
      :preset-settlements="selectedSettlements"
      :supplier-id="form?.supplierId"
      @confirm="onSettlementPickConfirm"
    />

    <app-editor-window :editor="invoiceDetailEditor" height="85%" title="发票明细" width="1200px">
      <app-editor-view :editor="invoiceDetailEditor" :show-logs="false">
        <invoice-edit :editor="invoiceDetailEditor" />
      </app-editor-view>
    </app-editor-window>

  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { Box, CircleCheck, Delete, Document, Tickets } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import invoiceMatchRequestApi from "@/application/api/invoiceMatchRequestApi.ts";
import invoiceApi from "@/application/api/invoiceApi.ts";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import InvoicePickDialog from "@/application/view/domain/financial/InvoicePickDialog.vue";
import InvoiceEdit from "@/application/view/domain/financial/InvoiceEdit.vue";
import PurchaseSettlementPickDialog from "@/application/view/domain/financial/PurchaseSettlementPickDialog.vue";
import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { PurchaseSettlementDto } from "@/application/model/dto/PurchaseSettlementDto.ts";
import type { PurchaseSettlementItemDto } from "@/application/model/dto/PurchaseSettlementItemDto.ts";
import type { MaterialDto } from "@/application/model/dto/MaterialDto.ts";
import type { SupplierDto } from "@/application/model/dto/SupplierDto.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { InvoiceCnyMoney } from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import InvoiceMatchRequestService from "@/application/service/InvoiceMatchRequestService.ts";

const props = defineProps<{ id: string }>();

const route = useRoute();
const router = useRouter();

const form = ref<InvoiceMatchRequestDto | null>(null);
const pageLoading = ref(false);
const saveLoading = ref(false);
const selectedInvoices = ref<InvoiceDto[]>([]);
const selectedSettlementItems = ref<PurchaseSettlementItemDto[]>([]);
const prevSupplierId = ref<number | undefined>(undefined);

const invoiceDialogVisible = ref(false);
const settlementDialogVisible = ref(false);
const selectedSettlements = ref<PurchaseSettlementDto[]>([]);
const invoiceDetailEditor = useDataEditor<InvoiceDto>();

const normalizeInvoiceDto = (d: InvoiceDto) => {
  if (!d.items) d.items = [];
  return d;
};

const openInvoiceDetail = async (row: InvoiceDto) => {
  if (!row?.id) return;
  invoiceDetailEditor.open();
  try {
    const detail = await invoiceApi.getById(row.id);
    invoiceDetailEditor.edit(normalizeInvoiceDto({ ...detail }));
  } catch (e) {
    invoiceDetailEditor.addError(e as Error);
    invoiceDetailEditor.close();
  }
};

type SettlementEntryRow = {
  rowKey: string;
  settlementId?: number;
  item: PurchaseSettlementItemDto;
  bulkOrderNo: string;
  customerPo: string;
  materialLabel: string;
  colorLabel: string;
  settledQuantity?: number;
  quantity?: number;
  receivedQty?: number;
  returnedQty?: number;
  price?: number;
  orderLineAmount: number;
  matchPrice?: number;
  matchAmount?: number;
  deductionType?: string;
  deductionRemark?: string;
  deductionAmount?: number;
  invoiceNo?: string;
};

const materialDisplayLabel = (m?: Partial<MaterialDto> | null) => {
  const base = m?.invoiceName?.trim() || m?.invoiceNameEn?.trim() || "-";
  const art = m?.supplierArticle?.trim();
  if (art) return `${base}（${art}）`;
  return base;
};

const materialColorLabel = (m?: Partial<MaterialDto> | null) => {
  return m?.color?.trim() || m?.colorEn?.trim() || "-";
};

const settlementCurrency = (settlementId?: number) => {
  if (settlementId == null) return "CNY";
  return selectedSettlements.value.find((s) => s.id === settlementId)?.currency || "CNY";
};

const moneyForSettlement = (settlementId: number | undefined, n?: number) =>
  utils.formatter.money(n ?? 0, { currency: settlementCurrency(settlementId) });

const settlementEntryRows = computed<SettlementEntryRow[]>(() => {
  const matchItems = form.value?.items ?? [];
  const rows: SettlementEntryRow[] = [];
  for (const it of selectedSettlementItems.value) {
    const itemId = it.id;
    const match = matchItems.find((i) => i.settlementItemId === itemId);
    const invoiceNo =
      match?.invoiceId != null ? selectedInvoices.value.find((x) => x.id === match.invoiceId)?.invoiceNo : undefined;
    const bulk = it.bulkOrder;
    const bulkOrderNo = bulk?.no != null ? String(bulk.no) : "-";
    const po = bulk?.po?.trim() || "";
    const poItem = bulk?.poItem ? `-${bulk.poItem}` : "";
    const customerPo = po ? `${po}${poItem}` : "-";
    const m = it.material;
    const pq = it.quantity ?? 0;
    const price = it.price ?? 0;
    rows.push({
      rowKey: `${itemId ?? "s"}-${it.settlementId ?? "x"}`,
      settlementId: it.settlementId,
      item: it,
      bulkOrderNo,
      customerPo,
      materialLabel: materialDisplayLabel(m),
      colorLabel: materialColorLabel(m),
      settledQuantity: it.settledQuantity,
      quantity: it.quantity,
      receivedQty: it.receivedQty,
      returnedQty: it.returnedQty,
      price: it.price,
      orderLineAmount: pq * price,
      matchPrice: match?.matchPrice,
      matchAmount: match?.matchAmount,
      deductionType: match?.deductionType,
      deductionRemark: match?.deductionRemark,
      deductionAmount: match?.deductionAmount,
      invoiceNo: invoiceNo ?? "-",
    });
  }
  return rows;
});

const isDraft = computed(() => InvoiceMatchRequestService.isDraft(form.value ?? undefined));
const canSubmitAction = computed(() => isDraft.value && !!form.value?.supplierId);

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, InvoiceCnyMoney);

const syncIdsFromRows = () => {
  if (!form.value) return;
  form.value.invoiceIds = selectedInvoices.value.map((r) => r.id!).filter(Boolean);
  form.value.settlementItemIds = selectedSettlementItems.value.map((r) => r.id!).filter(Boolean);
};

const onSupplierSelect = (s: SupplierDto | null) => {
  const nid = s?.id ?? undefined;
  const old = prevSupplierId.value;
  prevSupplierId.value = nid;
  if (!form.value) return;
  if (nid === undefined) {
    form.value.invoiceIds = [];
    form.value.settlementItemIds = [];
    selectedInvoices.value = [];
    selectedSettlementItems.value = [];
    selectedSettlements.value = [];
    return;
  }
  if (old !== undefined && old !== nid) {
    form.value.invoiceIds = [];
    form.value.settlementItemIds = [];
    selectedInvoices.value = [];
    selectedSettlementItems.value = [];
    selectedSettlements.value = [];
  }
};

const removeInvoice = async (row: InvoiceDto) => {
  selectedInvoices.value = selectedInvoices.value.filter((x) => x.id !== row.id);
  syncIdsFromRows();
  if (isDraft.value) await persistForm(false);
};

const removeSettlementItem = async (row: PurchaseSettlementItemDto) => {
  if (!row.id) return;
  selectedSettlementItems.value = selectedSettlementItems.value.filter((x) => x.id !== row.id);
  const remainingSids = new Set(selectedSettlementItems.value.map((i) => i.settlementId).filter(Boolean) as number[]);
  selectedSettlements.value = selectedSettlements.value.filter((s) => s.id && remainingSids.has(s.id));
  syncIdsFromRows();
  if (isDraft.value) await persistForm(false);
};

const loadDisplayRows = async (dto: InvoiceMatchRequestDto) => {
  const invIds = dto.invoiceIds || [];
  const itemIds = dto.settlementItemIds || [];
  if (invIds.length) {
    selectedInvoices.value = await Promise.all(invIds.map((id) => invoiceApi.getById(id)));
  } else {
    selectedInvoices.value = [];
  }
  if (itemIds.length) {
    selectedSettlementItems.value = await purchaseSettlementApi.itemsByIds(itemIds);
    const settlementIds = [...new Set(selectedSettlementItems.value.map((i) => i.settlementId).filter(Boolean) as number[])];
    selectedSettlements.value = await Promise.all(settlementIds.map((id) => purchaseSettlementApi.getById(id)));
  } else {
    selectedSettlementItems.value = [];
    selectedSettlements.value = [];
  }
};

const load = async () => {
  pageLoading.value = true;
  try {
    const id = parseInt(props.id, 10);
    if (Number.isNaN(id) || id <= 0) {
      await router.replace({ path: route.path, query: {} });
      return;
    }
    const dto = await invoiceMatchRequestApi.getById(id);
    form.value = {
      ...dto,
      invoiceIds: [...(dto.invoiceIds || [])],
      settlementItemIds: [...(dto.settlementItemIds || [])],
    };
    prevSupplierId.value = form.value.supplierId;
    await loadDisplayRows(form.value);
  } finally {
    pageLoading.value = false;
  }
};

watch(
  () => props.id,
  () => {
    load();
  },
  { immediate: true },
);

const persistForm = async (quiet = false) => {
  if (!form.value?.supplierId) {
    Notifier.messageWarning("请选择供应商");
    return;
  }
  syncIdsFromRows();
  saveLoading.value = true;
  try {
    const saved = await invoiceMatchRequestApi.save(form.value);
    if (!quiet) Notifier.messageSuccess("保存成功");
    form.value = {
      ...saved,
      invoiceIds: [...(saved.invoiceIds || [])],
      settlementItemIds: [...(saved.settlementItemIds || [])],
    };
    await loadDisplayRows(form.value);
    if (String(saved.id) !== props.id) {
      await router.replace({ path: route.path, query: { id: String(saved.id) } });
    }
  } finally {
    saveLoading.value = false;
  }
};

const handleSubmit = async () => {
  if (!form.value?.supplierId) {
    Notifier.messageWarning("请选择供应商");
    return;
  }
  await Notifier.messageConfirm("确认提交该发票登记？");
  await persistForm(true);
  if (!form.value?.id) return;
  saveLoading.value = true;
  try {
    await invoiceMatchRequestApi.submit(form.value.id);
    Notifier.messageSuccess("提交成功");
    await load();
  } finally {
    saveLoading.value = false;
  }
};

const openInvoiceDialog = () => {
  invoiceDialogVisible.value = true;
};

const onInvoicePickConfirm = async (list: InvoiceDto[]) => {
  selectedInvoices.value = list;
  syncIdsFromRows();
  if (isDraft.value) await persistForm(false);
};

const openSettlementDialog = () => {
  if (settlementDialogVisible.value) return;
  settlementDialogVisible.value = true;
};

const onSettlementPickConfirm = async (list: PurchaseSettlementDto[]) => {
  selectedSettlements.value = list;
  const idSet = new Set<number>();
  for (const s of list) {
    if (!s.id) continue;
    const rows = await purchaseSettlementApi.items(s.id);
    for (const it of rows) {
      if (it.id) idSet.add(it.id);
    }
  }
  if (!form.value) return;
  form.value.settlementItemIds = [...idSet];
  selectedSettlementItems.value = idSet.size ? await purchaseSettlementApi.itemsByIds([...idSet]) : [];
  if (isDraft.value) await persistForm(false);
};
</script>
