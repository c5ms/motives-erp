<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '发票登记单'">
      <template #meta>
        <div class="space-x-1">
          <template v-if="isNewRecord && canEdit">
            <supplier-select-v2
              v-model="detail.data.supplierId"
              class="w-[180px]"
              size="small"
              @select="onSupplierSelect"
            />
          </template>
          <template v-else>
            <span>{{ detail.data?.supplier?.shortName ?? '-' }}</span>
          </template>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.InvoiceMatchRequestStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="发票总额">{{ moneyCn(detail.data?.invoiceTotalAmount) }}</hero-stat>
        <hero-stat label="已开票">{{ moneyCn(detail.data?.matchedInvoiceTotalAmount) }}</hero-stat>
        <hero-stat label="结算总额">{{ moneyCn(detail.data?.settlementTotalAmount) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="canSubmit" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
      </el-button-group>
    </template>

    <div v-if="detail.data" class="flex gap-1 p-1">
      <app-panel class="w-[340px] shrink-0" title="发票池">
        <template #buttons>
          <el-button :disabled="!canEdit || !detail.data.supplierId" size="small" type="primary" @click="openInvoiceDialog">添加发票</el-button>
        </template>
        <div v-if="!detail.data.supplierId" class="text-center py-8 text-gray-400 text-sm">请先选择供应商</div>
        <div v-else-if="selectedInvoices.length === 0" class="text-center py-8 text-gray-400 text-sm">暂无发票，点击上方按钮添加</div>
        <div v-else class="space-y-2 max-h-[calc(100vh-360px)] overflow-y-auto pr-1">
          <div
            v-for="inv in selectedInvoices"
            :key="inv.id"
            class="border border-gray-200 rounded-lg p-3 hover:shadow-md transition-shadow bg-gray-50"
          >
            <div class="flex justify-between items-start mb-2">
              <el-button class="font-semibold text-sm" link type="primary" @click="openInvoiceDetail(inv)">
                {{ inv.invoiceNo || `#${inv.id}` }}
              </el-button>
              <span class="text-xs text-gray-400">{{ inv.invoiceDate || "-" }}</span>
            </div>
            <div class="text-xs text-gray-500 mb-2 truncate">{{ inv.sellName || "-" }}</div>
            <div class="flex justify-between items-center mb-2">
              <span class="text-xs text-gray-500">价税合计</span>
              <span class="font-semibold">{{ moneyCn(inv.totalAmount) }}</span>
            </div>
            <div class="mb-2">
              <div class="flex justify-between items-center text-xs mb-1">
                <span class="text-gray-500">已开票</span>
                <span :class="invoiceUsagePercent(inv) >= 100 ? 'text-green-600' : 'text-orange-500'">
                  {{ invoiceUsagePercent(inv).toFixed(0) }}%
                </span>
              </div>
              <el-progress
                :percentage="Math.min(invoiceUsagePercent(inv), 100)"
                :stroke-width="4"
                :color="invoiceUsagePercent(inv) >= 100 ? '#67c23a' : '#409eff'"
                :show-text="false"
              />
            </div>
            <div class="flex justify-between items-center text-xs mb-2">
              <span class="text-gray-500">可用余量</span>
              <span :class="(inv.surplusAmount ?? 0) > 0 ? 'text-green-600' : 'text-gray-400'">
                {{ moneyCn(inv.surplusAmount) }}
              </span>
            </div>
            <div class="flex justify-between items-center pt-2 border-t border-gray-200">
              <span class="text-xs text-gray-500">已分配 {{ invoiceUsageCount(inv) }} 笔</span>
              <div class="flex gap-1">
                <el-button v-if="invoiceUsageCount(inv) > 0" link size="small" type="primary" @click="openInvoiceSurplusUsageViewer(inv)">查看</el-button>
                <el-button v-if="canEdit" link size="small" type="danger" @click="removeInvoice(inv)">移除</el-button>
              </div>
            </div>
          </div>
        </div>
        <template #footer>
          <div class="grid grid-cols-3 gap-2 text-xs">
            <div>
              <div class="text-gray-500">发票总额</div>
              <div class="font-semibold">{{ moneyCn(detail.data.invoiceTotalAmount) }}</div>
            </div>
            <div>
              <div class="text-gray-500">结算总额</div>
              <div class="font-semibold">{{ moneyCn(detail.data.settlementTotalAmount) }}</div>
            </div>
            <div>
              <div class="text-gray-500">已开票</div>
              <div class="font-semibold text-blue-600">{{ moneyCn(detail.data.matchedInvoiceTotalAmount) }}</div>
            </div>
          </div>
        </template>
      </app-panel>

      <app-panel class="flex-1 min-w-0" title="结算明细">
        <template #buttons>
          <div class="flex items-center gap-2">
            <el-button
              v-if="canEdit && selectedInvoices.length > 0 && selectedReceiptItems.length > 0"
              size="small"
              type="success"
              @click="openBatchAllocateDialog"
            >
              批量开票 ({{ selectedReceiptItems.length }})
            </el-button>
            <el-button :disabled="!canEdit || !detail.data.supplierId" size="small" type="primary" @click="openSettlementDialog">添加结算</el-button>
          </div>
        </template>
        <el-table
          ref="receiptTableRef"
          :data="pickReceiptItemRows"
          border
          max-height="calc(100vh - 300px)"
          row-key="receiptItemId"
          size="small"
          show-overflow-tooltip
          @selection-change="(rows: MaterialPurchaseSettlementPickReceiptItemDto[]) => selectedReceiptItems = rows"
        >
          <el-table-column type="expand" width="40">
            <template #default="{ row }">
           <div class="p-4">
             <invoice-receipt-detail-expand
               :can-edit="canEdit"
               :detail-items="getRowInvoiceDetails(row)"
               :invoices="selectedInvoices"
               :row="row"
               @openInvoice="openInvoiceById"
               @save="(details) => handleSaveRowDetails(row, details)"
             />
           </div>
            </template>
          </el-table-column>
          <el-table-column v-if="canEdit && selectedInvoices.length > 0" type="selection" width="40" />
          <el-table-column label="结算单号" prop="settlementNo" width="130" />
          <el-table-column label="收料单号" prop="receiptNo" width="130" />
          <el-table-column label="合同号" prop="contractNo" width="130" />
          <el-table-column label="收料日期" width="100">
            <template #default="{ row }">{{ row.item?.receiptBatchDate || '-' }}</template>
          </el-table-column>
          <el-table-column label="物料" min-width="240">
            <template #default="{ row }">
              <div class="text-xs leading-relaxed">
                <div class="font-semibold flex items-center gap-1">
                  <span v-if="row.item?.material?.id" class="text-gray-500">#{{ row.item.material.id }}</span>
                  <span>{{ row.item?.material?.supplierArticle || "-" }}</span>
                </div>
                <div class="flex flex-wrap gap-x-3 text-gray-500">
                  <span v-if="row.item?.material?.invoiceName">品名: {{ row.item.material.invoiceName }}</span>
                  <span v-if="row.item?.material?.color">颜色: {{ row.item.material.color }}</span>
                  <span v-if="row.item?.material?.specification">规格: {{ row.item.material.specification }}</span>
                  <span v-if="row.item?.material?.composition">成分: {{ row.item.material.composition }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="right" label="结算数量" width="80">
            <template #default="{ row }">{{ utils.formatter.number(row.item?.settledQty, { digits: 2 }) }}</template>
          </el-table-column>
          <el-table-column align="right" label="结算单价" width="90">
            <template #default="{ row }">{{ moneyCn(row.item?.settledUnitPrice) }}</template>
          </el-table-column>
          <el-table-column align="right" label="结算金额" width="100">
            <template #default="{ row }">{{ moneyCn(row.item?.settledAmount) }}</template>
          </el-table-column>
          <el-table-column label="开票情况" min-width="140">
            <template #default="{ row }">
              <div class="text-xs space-y-1">
                <progress-line
                  :value="invoicedAmountForRow(row)"
                  :total="row.item?.settledAmount ?? 0"
                  percentage-mode
                />
                <div v-if="rowUninvoicedAmount(row) > 0" class="text-orange-600 font-semibold">
                  未开票: {{ moneyCn(rowUninvoicedAmount(row)) }}
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column align="center" fixed="right" label="操作" width="160">
            <template #default="{ row }">
              <el-button v-if="canEdit" :disabled="!selectedInvoices.length" link size="small" type="primary" @click="openInvoiceUsageDialog(row)">开票</el-button>
              <el-button v-if="canEdit && getRowInvoiceDetails(row).length > 0" link size="small" type="warning" @click="handleClearRowAllocation(row)">清空</el-button>
              <el-button v-if="canEdit" link size="small" type="danger" @click="removePickReceiptItem(row)">移除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <invoice-pick-dialog
      v-model="invoiceDialogVisible"
      :exclude-invoice-ids="detail.data?.invoiceIds ?? []"
      :preset-invoices="selectedInvoices"
      @confirm="onInvoicePickConfirm"
    />
    <purchase-settlement-pick-dialog
      v-if="settlementDialogVisible"
      v-model="settlementDialogVisible"
      :preset-item-ids="(detail.data?.items ?? []).map((x) => x.materialPurchaseReceiptItemId).filter(Boolean) as number[]"
      @confirm="onSettlementPickConfirm"
    />
    <invoice-usage-pick-dialog
      v-model="invoiceUsageDialogVisible"
      :invoices="selectedInvoices"
      :preset-allocations="invoiceUsageDialogPreset.allocations ?? []"
      @confirm="onInvoiceUsageConfirm"
    />
    <invoice-batch-allocate-dialog
      v-model="batchAllocateDialogVisible"
      :invoices="selectedInvoices"
      :receipt-items="batchAllocateSelectedRows"
      @confirm="onBatchAllocateConfirm"
    />
    <el-dialog v-model="invoiceDetailsViewerVisible" destroy-on-close title="开票明细" width="600px">
      <el-table :data="invoiceDetailsViewerRows" border size="small">
        <el-table-column label="发票号" min-width="140">
          <template #default="{ row }">{{ row.invoiceNo || `#${row.invoiceId}` }}</template>
        </el-table-column>
        <el-table-column align="center" label="开票日期" prop="invoiceDate" width="110" />
        <el-table-column align="right" label="开票金额" width="120">
          <template #default="{ row }">
            <span class="text-red-600 font-semibold">{{ moneyCn(row.usedAmountWithTax) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="invoiceDetailsViewerVisible = false">关闭</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="invoiceSurplusUsageViewerVisible" destroy-on-close title="发票分配明细" width="900px">
      <el-table :data="invoiceSurplusUsageViewerRows" border size="small">
        <el-table-column label="结算单号" prop="settlementNo" width="130" />
        <el-table-column label="收料单号" prop="receiptNo" width="130" />
        <el-table-column label="物料" min-width="200">
          <template #default="{ row }">
            <div class="text-xs">
              <div class="font-semibold">{{ row.materialName || "-" }}</div>
              <div v-if="row.supplierArticle" class="text-gray-400">品号: {{ row.supplierArticle }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column align="right" label="开票金额" width="120">
          <template #default="{ row }">
            <span class="text-red-600 font-semibold">{{ moneyCn(row.usedAmountWithTax) }}</span>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="invoiceSurplusUsageViewerVisible = false">关闭</el-button>
      </template>
    </el-dialog>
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
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import invoiceMatchRequestApi from "@/application/api/invoiceMatchRequestApi.ts";
import invoiceApi from "@/application/api/invoiceApi.ts";
import materialPurchaseReceiptApi from "@/application/api/materialPurchaseReceiptApi.ts";
import InvoicePickDialog from "@/application/view/domain/financial/InvoicePickDialog.vue";
import InvoiceUsagePickDialog from "@/application/view/domain/financial/InvoiceUsagePickDialog.vue";
import InvoiceBatchAllocateDialog from "@/application/view/domain/financial/InvoiceBatchAllocateDialog.vue";
import InvoiceEdit from "@/application/view/domain/financial/InvoiceEdit.vue";
import InvoiceReceiptDetailExpand from "@/application/view/domain/financial/InvoiceReceiptDetailExpand.vue";
import PurchaseSettlementPickDialog from "@/application/view/domain/financial/PurchaseSettlementPickDialog.vue";
import type { InvoiceMatchProgressDto } from "@/application/model/dto/InvoiceMatchProgressDto.ts";
import type { InvoiceMatchRequestBatchAllocateCommand } from "@/application/model/command/InvoiceMatchRequestBatchAllocateCommand.ts";
import type { InvoiceMatchRequestDto } from "@/application/model/dto/InvoiceMatchRequestDto.ts";
import type { InvoiceMatchRequestItemInvoiceUsageDetailDto } from "@/application/model/dto/InvoiceMatchRequestItemDto.ts";
import type { InvoiceDto } from "@/application/model/dto/InvoiceDto.ts";
import type { MaterialPurchaseSettlementPickReceiptItemDto } from "@/application/model/dto/MaterialPurchaseSettlementPickReceiptItemDto.ts";
import type { ElTable } from "element-plus";
import type { SupplierDto } from "@/application/model/dto/SupplierDto.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import InvoiceMatchRequestService from "@/application/service/InvoiceMatchRequestService.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";

const props = defineProps<{ id: string }>();
const route = useRoute();
const router = useRouter();

const detail = useDataDetail<InvoiceMatchRequestDto>();
const selectedInvoices = ref<InvoiceDto[]>([]);
const pickReceiptItemRows = ref<MaterialPurchaseSettlementPickReceiptItemDto[]>([]);
const prevSupplierId = ref<number | undefined>(undefined);

const invoiceDialogVisible = ref(false);
const settlementDialogVisible = ref(false);
const invoiceDetailEditor = ref(useDataEditor<InvoiceDto>());
const invoiceUsageDialogVisible = ref(false);
const invoiceUsageDialogPreset = ref<{ rid?: number; allocations: any[] }>({ allocations: [] });
const invoiceDetailsViewerVisible = ref(false);
const invoiceDetailsViewerRows = ref<Array<{ invoiceId?: number; invoiceNo?: string; invoiceDate?: string; usedAmountWithTax?: number }>>([]);
const invoiceSurplusUsageViewerVisible = ref(false);
const invoiceSurplusUsageViewerRows = ref<Array<{
  materialPurchaseReceiptItemId?: number;
  usedAmountWithTax?: number;
  settlementNo?: string;
  receiptNo?: string;
  materialName?: string;
  supplierArticle?: string;
}>>([]);
const batchAllocateDialogVisible = ref(false);
const batchAllocateSelectedRows = ref<MaterialPurchaseSettlementPickReceiptItemDto[]>([]);
const matchProgress = ref<InvoiceMatchProgressDto | null>(null);
const selectedReceiptItems = ref<MaterialPurchaseSettlementPickReceiptItemDto[]>([]);
const receiptTableRef = ref<InstanceType<typeof ElTable>>();

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const canEdit = computed(() => InvoiceMatchRequestService.isDraft(detail.data ?? undefined));
const canSubmit = computed(() => canEdit.value && !!detail.data?.supplierId);
const isNewRecord = computed(() => !detail.data?.id);

const progressColor = computed(() => {
  if (!matchProgress.value) return "#409eff";
  const status = matchProgress.value.status;
  if (status === "BALANCED") return "#67c23a";
  if (status === "SURPLUS") return "#f56c6c";
  return "#e6a23c";
});

const progressTagType = computed(() => {
  if (!matchProgress.value) return "info";
  const status = matchProgress.value.status;
  if (status === "BALANCED") return "success";
  if (status === "SURPLUS") return "danger";
  return "warning";
});

const progressLabel = computed(() => {
  if (!matchProgress.value) return "-";
  const status = matchProgress.value.status;
  if (status === "BALANCED") return "已匹配";
  if (status === "SURPLUS") return "超额";
  return "待开票";
});

const recomputeInvoiceSurplusFromDetails = () => {
  if (!detail.data?.items?.length || !selectedInvoices.value.length) return;
  const usedByInvoice = new Map<number, number>();
  for (const it of detail.data.items ?? []) {
    if (!it?.invoiceDetails?.length) continue;
    for (const d of it.invoiceDetails as any[]) {
      const id = d?.invoiceId as number | undefined;
      const amt = d?.usedAmountWithTax as number | undefined;
      if (!id || !amt || amt <= 0) continue;
      usedByInvoice.set(id, (usedByInvoice.get(id) ?? 0) + amt);
    }
  }
  selectedInvoices.value = selectedInvoices.value.map((inv) => {
    if (!inv?.id) return inv;
    const total = inv.totalAmount ?? 0;
    if (total <= 0) return { ...inv, surplusAmount: inv.surplusAmount ?? 0 };
    const used = usedByInvoice.get(inv.id) ?? 0;
    const surplus = Math.max(total - used, 0);
    return { ...inv, surplusAmount: surplus };
  });
};

const invoiceUsagePercent = (inv: InvoiceDto) => {
  const total = inv.totalAmount ?? 0;
  if (total <= 0) return 0;
  const surplus = inv.surplusAmount ?? 0;
  return ((total - surplus) / total) * 100;
};

const invoiceUsageCount = (inv: InvoiceDto) => {
  if (!inv?.id || !detail.data?.items?.length) return 0;
  let count = 0;
  for (const it of detail.data.items) {
    if (!it?.invoiceDetails?.length) continue;
    if (it.invoiceDetails.some((d: any) => d?.invoiceId === inv.id && (d?.usedAmountWithTax ?? 0) > 0)) {
      count++;
    }
  }
  return count;
};

const rowInvoiceStatusValue = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const invoiced = invoicedAmountForRow(row);
  const settled = row.item?.settledAmount ?? 0;
  if (settled <= 0 || invoiced <= 0) return "NONE";
  if (invoiced >= settled) return "FULL";
  return "PARTIAL";
};

const rowUninvoicedAmount = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const settled = row.item?.settledAmount ?? 0;
  const invoiced = invoicedAmountForRow(row);
  return Math.max(settled - invoiced, 0);
};

const normalizeInvoiceDto = (d: InvoiceDto) => {
  if (!d.items) d.items = [];
  return d;
};

const openInvoiceDetail = async (row: InvoiceDto) => {
  if (!row?.id) return;
  invoiceDetailEditor.value.open();
  try {
    const detailData = await invoiceApi.getById(row.id);
    invoiceDetailEditor.value.edit(normalizeInvoiceDto({ ...detailData }));
  } catch (e) {
    invoiceDetailEditor.value.addError(e as Error);
    invoiceDetailEditor.value.close();
  }
};

const syncIdsFromRows = () => {
  if (!detail.data) return;
  detail.data.invoiceIds = selectedInvoices.value.map((r) => r.id!).filter(Boolean);
  const prev = detail.data.items ?? [];
  const prevByReceiptItemId = new Map<number, (typeof prev)[number]>();
  for (const x of prev) {
    const rid = x.materialPurchaseReceiptItemId;
    if (rid) prevByReceiptItemId.set(rid, x);
  }
  detail.data.items = pickReceiptItemRows.value
    .map((r) => {
      const rid = r.receiptItemId ?? r.item?.id;
      if (!rid) return undefined;
      const old = prevByReceiptItemId.get(rid);
      return {
        ...old,
        materialPurchaseReceiptItemId: rid,
        materialPurchaseReceiptId: r.receiptId,
        materialPurchaseSettlementId: r.settlementId,
        invoiceDetails: old?.invoiceDetails?.length ? [...old.invoiceDetails] : [],
      };
    })
    .filter((x): x is NonNullable<typeof x> => x != null);
};

const invoicedAmountForRow = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data?.items) return 0;
  const it = detail.data.items.find((x) => x.materialPurchaseReceiptItemId === rid);
  const details = it?.invoiceDetails ?? [];
  return details.reduce((sum, d) => sum + (d?.usedAmountWithTax ?? 0), 0);
};

const getRowInvoiceDetails = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data?.items) return [];
  const it = detail.data.items.find((x) => x.materialPurchaseReceiptItemId === rid);
  return it?.invoiceDetails ?? [];
};

const handleSaveRowDetails = async (row: MaterialPurchaseSettlementPickReceiptItemDto, details: InvoiceMatchRequestItemInvoiceUsageDetailDto[]) => {
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.saveInvoiceReceiptAllocation(detail.data.id, {
      materialPurchaseReceiptItemId: rid,
      invoiceDetails: details,
    });
    await mergeSaved(saved, true);
  } finally {
    detail.finishWriting();
  }
};

const handleClearRowAllocation = async (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data?.id) return;
  await Notifier.messageConfirm("确认清空该行所有开票记录？");
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.clearInvoiceReceiptAllocation(detail.data.id, rid);
    await mergeSaved(saved, true);
  } finally {
    detail.finishWriting();
  }
};

const openInvoiceById = async (invoiceId: number) => {
  const inv = selectedInvoices.value.find((x) => x.id === invoiceId);
  if (inv) {
    openInvoiceDetail(inv);
  }
};

const openInvoiceUsageDialog = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  recomputeInvoiceSurplusFromDetails();
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data) return;
  const it = detail.data.items?.find((x) => x.materialPurchaseReceiptItemId === rid);
  invoiceUsageDialogPreset.value = { rid, allocations: it?.invoiceDetails ?? [] };
  invoiceUsageDialogVisible.value = true;
};

const onInvoiceUsageConfirm = async (allocations: InvoiceMatchRequestItemInvoiceUsageDetailDto[]) => {
  const rid = invoiceUsageDialogPreset.value.rid;
  if (!rid || !detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.saveInvoiceReceiptAllocation(detail.data.id, {
      materialPurchaseReceiptItemId: rid,
      invoiceDetails: allocations ?? [],
    });
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};

const openInvoiceDetailsViewer = (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const rid = row.receiptItemId ?? row.item?.id;
  if (!rid || !detail.data?.items) return;
  const it = detail.data.items.find((x) => x.materialPurchaseReceiptItemId === rid);
  const details = it?.invoiceDetails ?? [];
  invoiceDetailsViewerRows.value = details.map((d) => {
    const inv = selectedInvoices.value.find((x) => x.id === d.invoiceId);
    return {
      invoiceId: d.invoiceId,
      invoiceNo: inv?.invoiceNo,
      invoiceDate: inv?.invoiceDate,
      usedAmountWithTax: d.usedAmountWithTax,
    };
  });
  invoiceDetailsViewerVisible.value = true;
};

const openInvoiceSurplusUsageViewer = (inv: InvoiceDto) => {
  if (!inv.id || !detail.data?.items?.length) return;
  const rowMap = new Map<number, MaterialPurchaseSettlementPickReceiptItemDto>();
  for (const r of pickReceiptItemRows.value) {
    const rid = r.receiptItemId ?? r.item?.id;
    if (rid != null) rowMap.set(rid, r);
  }
  const rows: Array<{
    materialPurchaseReceiptItemId?: number;
    usedAmountWithTax?: number;
    settlementNo?: string;
    receiptNo?: string;
    materialName?: string;
    supplierArticle?: string;
  }> = [];
  for (const it of detail.data.items ?? []) {
    if (!it?.materialPurchaseReceiptItemId || !it.invoiceDetails?.length) continue;
    const matched = it.invoiceDetails.find((d: any) => d?.invoiceId === inv.id && (d?.usedAmountWithTax ?? 0) > 0);
    if (!matched) continue;
    const detailRow = rowMap.get(it.materialPurchaseReceiptItemId);
    rows.push({
      materialPurchaseReceiptItemId: it.materialPurchaseReceiptItemId,
      usedAmountWithTax: matched.usedAmountWithTax,
      settlementNo: detailRow?.settlementNo,
      receiptNo: detailRow?.receiptNo,
      materialName: detailRow?.item?.material?.invoiceName,
      supplierArticle: detailRow?.item?.material?.supplierArticle,
    });
  }
  invoiceSurplusUsageViewerRows.value = rows;
  invoiceSurplusUsageViewerVisible.value = true;
};

const loadDisplayRows = async (dto: InvoiceMatchRequestDto) => {
  const invIds = dto.invoiceIds || [];
  const itemIds = (dto.items ?? []).map((x) => x.materialPurchaseReceiptItemId).filter((x): x is number => x != null);

  if (dto.invoices?.length) {
    selectedInvoices.value = dto.invoices;
  } else if (invIds.length) {
    selectedInvoices.value = await Promise.all(invIds.map((id) => invoiceApi.getById(id)));
  } else {
    selectedInvoices.value = [];
  }

  if (dto.pickReceiptItemRows?.length) {
    pickReceiptItemRows.value = dto.pickReceiptItemRows;
  } else if (itemIds.length) {
    const apiAny = materialPurchaseReceiptApi as any;
    if (typeof apiAny.itemsByIds === "function") {
      const items = await apiAny.itemsByIds(itemIds);
      pickReceiptItemRows.value = items
        .filter((x: any) => x.id != null)
        .map((x: any) => ({ receiptItemId: x.id, item: x, settlementNo: "-", receiptNo: "-" }));
    } else {
      pickReceiptItemRows.value = [];
    }
  } else {
    pickReceiptItemRows.value = [];
  }
};

const mergeSaved = async (saved: InvoiceMatchRequestDto, quiet: boolean) => {
  if (!quiet) Notifier.messageSuccess("保存成功");
  detail.load({
    ...saved,
    invoiceIds: [...(saved.invoiceIds || [])],
  });
  await loadDisplayRows(detail.data!);
  recomputeInvoiceSurplusFromDetails();
  await loadMatchProgress();
  if (String(saved.id) !== props.id) {
    await router.replace({ path: route.path, query: { id: String(saved.id) } });
  }
};

const persistDraftQuiet = async () => {
  if (!detail.data?.supplierId) {
    Notifier.messageWarning("请选择供应商");
    return;
  }
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.save({ id: detail.data.id, supplierId: detail.data.supplierId });
    await mergeSaved(saved, true);
  } finally {
    detail.finishWriting();
  }
};

const onSupplierSelect = async (s: SupplierDto | null) => {
  const nid = s?.id ?? undefined;
  const old = prevSupplierId.value;
  prevSupplierId.value = nid;
  if (!detail.data) return;
  if (nid === undefined) {
    detail.data.invoiceIds = [];
    detail.data.items = [];
    selectedInvoices.value = [];
    pickReceiptItemRows.value = [];
    return;
  }
  if (old !== undefined && old !== nid && detail.data.id) {
    detail.data.invoiceIds = [];
    detail.data.items = [];
    selectedInvoices.value = [];
    pickReceiptItemRows.value = [];
    detail.startWriting();
    try {
      let saved = await invoiceMatchRequestApi.save({ id: detail.data.id, supplierId: detail.data.supplierId! });
      saved = await invoiceMatchRequestApi.saveInvoices(saved.id!, { invoiceIds: [] });
      saved = await invoiceMatchRequestApi.saveReceiptItems(saved.id!, { items: [] });
      await mergeSaved(saved, true);
    } finally {
      detail.finishWriting();
    }
  }
};

const removeInvoice = async (row: InvoiceDto) => {
  if (!row?.id || !detail.data?.id) return;
  await Notifier.messageConfirm("确认移除该发票？");
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.removeInvoice(detail.data.id, row.id);
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};

const removePickReceiptItem = async (row: MaterialPurchaseSettlementPickReceiptItemDto) => {
  const id = row.receiptItemId ?? row.item?.id;
  if (!id || !detail.data?.id) return;
  await Notifier.messageConfirm("确认移除该收料明细？");
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.removeReceiptItem(detail.data.id, id);
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};

const load = async () => {
  const id = parseInt(props.id, 10);
  if (Number.isNaN(id) || id <= 0) {
    await router.replace({ path: route.path, query: {} });
    return;
  }
  detail.startLoading();
  try {
    const dto = await invoiceMatchRequestApi.getById(id);
    detail.load({
      ...dto,
      invoiceIds: [...(dto.invoiceIds || [])],
    });
    prevSupplierId.value = detail.data?.supplierId;
    await loadDisplayRows(detail.data!);
    await loadMatchProgress();
  } finally {
    detail.finishLoading();
  }
};

watch(
  () => props.id,
  () => {
    load();
  },
  { immediate: true }
);

const handleSubmit = async () => {
  if (!detail.data?.supplierId) {
    Notifier.messageWarning("请选择供应商");
    return;
  }
  await Notifier.messageConfirm("确认提交？");
  await persistDraftQuiet();
  if (!detail.data?.id) return;
  detail.startWriting();
  try {
    await invoiceMatchRequestApi.submit(detail.data.id);
    Notifier.messageSuccess("提交成功");
    await load();
  } finally {
    detail.finishWriting();
  }
};

const openBatchAllocateDialog = async () => {
  if (selectedReceiptItems.value.length === 0) {
    Notifier.messageWarning("请先选择要开票的收料明细");
    return;
  }
  if (!detail.data?.id) {
    Notifier.messageWarning("请先保存登记单");
    return;
  }

  const selectedItemIds = selectedReceiptItems.value
    .map((r) => r.receiptItemId ?? r.item?.id)
    .filter((x): x is number => x != null);
  const savedItemIds = (detail.data.items ?? [])
    .map((x) => x.materialPurchaseReceiptItemId)
    .filter((x): x is number => x != null);

  const unsavedIds = selectedItemIds.filter((id) => !savedItemIds.includes(id));
  if (unsavedIds.length > 0) {
    detail.startWriting();
    try {
      syncIdsFromRows();
      const saved = await invoiceMatchRequestApi.saveReceiptItems(detail.data.id, { items: detail.data.items ?? [] });
      await mergeSaved(saved, true);
    } finally {
      detail.finishWriting();
    }
  }

  batchAllocateSelectedRows.value = [...selectedReceiptItems.value];
  batchAllocateDialogVisible.value = true;
};

const onBatchAllocateConfirm = async (cmd: InvoiceMatchRequestBatchAllocateCommand) => {
  if (!detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.batchAllocate(detail.data.id, cmd);
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};

const loadMatchProgress = async () => {
  if (!detail.data?.id) return;
  try {
    matchProgress.value = await invoiceMatchRequestApi.getMatchProgress(detail.data.id);
  } catch {
    matchProgress.value = null;
  }
};

const openInvoiceDialog = () => {
  invoiceDialogVisible.value = true;
};

const onInvoicePickConfirm = async (list: InvoiceDto[]) => {
  selectedInvoices.value = list;
  syncIdsFromRows();
  if (!canEdit.value || !detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.saveInvoices(detail.data.id, { invoiceIds: detail.data.invoiceIds ?? [] });
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};

const openSettlementDialog = () => {
  if (settlementDialogVisible.value) return;
  settlementDialogVisible.value = true;
};

const onSettlementPickConfirm = async (rows: MaterialPurchaseSettlementPickReceiptItemDto[]) => {
  pickReceiptItemRows.value = rows;
  syncIdsFromRows();
  if (!canEdit.value || !detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await invoiceMatchRequestApi.saveReceiptItems(detail.data.id, { items: detail.data.items ?? [] });
    await mergeSaved(saved, false);
  } finally {
    detail.finishWriting();
  }
};
</script>
