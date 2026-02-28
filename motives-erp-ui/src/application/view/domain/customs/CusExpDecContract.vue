<template>
  <div v-if="dec" class="space-y-2">
    <app-panel title="销售合同" allow-collapse collapsed>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!dec.id" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
          <el-button :disabled="!hasGenerated" type="primary" @click="handlePrint">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasGenerated" class="overflow-auto">
        <iframe v-if="dec.contractFileId && docContent && !buildingForSave" class="doc-preview-iframe" :srcdoc="docContentForDisplay" title="合同"/>
        <div v-else ref="contractPrintRef" class="contract-print-area sales-contract-doc">
          <div class="sc-header">
            <div class="sc-title-cn">销售合同</div>
            <div class="sc-title-en">SALES CONTRACT</div>
          </div>

          <table class="sc-meta">
            <tr>
              <td class="sc-meta-label">CONTRACT NO.:</td>
              <td class="sc-meta-value sc-red">{{ contractNo }}</td>
              <td class="sc-meta-label sc-right">Date:</td>
              <td class="sc-meta-value sc-right">{{ contractDate }}</td>
            </tr>
            <tr>
              <td class="sc-meta-label">SELLERS:</td>
              <td class="sc-meta-value" colspan="3">{{ sellerName }}</td>
            </tr>
            <tr>
              <td class="sc-meta-label">BUYER:</td>
              <td class="sc-meta-value" colspan="3">{{ buyerName }}</td>
            </tr>
          </table>

          <p class="sc-intro">This contract is made by and between the Buyers and the Sellers, whereby the Buyers agree to buy and the Sellers agree to sell the under-mentioned commodities according to the terms and conditions stipulated below:</p>
          <div class="sc-row"><span class="sc-label">Sales Confirmation Nuber:</span><span class="sc-value"></span></div>

          <table class="sc-goods">
            <thead>
              <tr>
                <th style="width:40px">NO.</th>
                <th>ITEM</th>
                <th class="num" style="width:90px">QUANTITY</th>
                <th style="width:70px">UNIT</th>
                <th class="num" style="width:120px">UNIT PRICE (USD)</th>
                <th class="num" style="width:100px">TOTAL (USD)</th>
              </tr>
              <tr>
                <th></th>
                <th></th>
                <th></th>
                <th></th>
                <th class="sc-sub">FOB GUANGZHOU</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in contractGoods" :key="idx">
                <td>{{ row.no }}</td>
                <td>{{ row.item }}</td>
                <td class="num">{{ formatNum(row.quantity) }}</td>
                <td>{{ row.unit }}</td>
                <td class="num">{{ formatNum(row.unitPrice) }}</td>
                <td class="num">{{ formatNum(row.total) }}</td>
              </tr>
              <tr v-if="!contractGoods.length">
                <td colspan="6" style="text-align:center;padding:16px;color:#9ca3af">暂无商品明细</td>
              </tr>
              <tr v-if="contractGoods.length" class="sc-total-row">
                <td></td>
                <td class="sc-total-label">TOTAL</td>
                <td class="num"></td>
                <td></td>
                <td class="num"></td>
                <td class="num">{{ formatNum(totalAmount) }}</td>
              </tr>
            </tbody>
          </table>

          <div class="sc-terms">
            <div class="sc-terms-row"><span class="sc-label">Terms:</span><span class="sc-value">FOB GUANGZHOU</span></div>
            <div class="sc-terms-row">(1) Delivery Date: <span class="sc-value">{{ deliveryDate }}</span></div>
            <div class="sc-terms-row">(2) Loading Port: <span class="sc-value">{{ loadingPort }}</span></div>
            <div class="sc-terms-row">(3) Destination: <span class="sc-value">{{ destination }}</span></div>
            <div class="sc-terms-row">(4) Payment Terms: <span class="sc-value">{{ paymentTerms }}</span></div>
          </div>

          <div class="sc-sign">
            <div class="sc-sign-left">
              <div class="sc-sign-label">SELLERS:</div>
              <div class="sc-sign-value">{{ sellerName }}</div>
            </div>
            <div class="sc-sign-right">
              <div class="sc-sign-label">BUYER:</div>
              <div class="sc-sign-value">{{ buyerName }}</div>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="text-sm leading-6 text-gray-400 py-6">
        <el-empty description="当前尚未生成合同">
          <div>请先保存报关受理并关联报关委托，点击「生成」根据当前数据生成销售合同。</div>
        </el-empty>
      </div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import {computed, nextTick, ref, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts";
import type { CusExpRequestDto } from "@/application/model/dto/CusExpRequestDto.ts";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts";
import cusExpDecApi from "@/application/api/cusExpDecApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import bizDictApi from "@/application/api/bizDictApi.ts";
import HtmlPrintUtil, {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  dec: CusExpDecDto;
}>();

const emits = defineEmits<{(e: "saved", dec: CusExpDecDto): void}>();

const SELLER_NAME = "DALIAN JINGTAILAN GARMENT CO.,LTD";

const generating = ref(false);
const generated = ref(false);
const buildingForSave = ref(false);
const docContent = ref("");
const requests = ref<CusExpRequestDto[]>([]);
const shipments = ref<BulkShipmentDto[]>([]);
const contractPrintRef = ref<HTMLElement | null>(null);
const materialUnitMap = ref<Map<string, string>>(new Map());

const sellerName = SELLER_NAME;
const buyerName = computed(() =>
  props.dec?.companyVo?.nameEn || props.dec?.companyVo?.name || "—"
);

const contractNo = computed(() =>
  props.dec?.invoiceNos?.length ? props.dec.invoiceNos.join("-") : props.dec?.no ?? "—"
);

const contractDate = computed(() => {
  if (!generated.value) return "—";
  return utils.formatter.date(new Date(), "DD-MMM-YY");
});

function unitLabel(code: string | undefined | null): string {
  if (code == null || code === "") return "PCS";
  const raw = String(code).trim();
  const map = materialUnitMap.value;
  return map.get(raw) ?? map.get(raw.toUpperCase()) ?? raw;
}

const contractGoods = computed(() => {
  const rows: Array<{ no: number; item: string; quantity: number | undefined; unit: string; unitPrice: number | undefined; total: number | undefined }> = [];
  let no = 1;
  for (const req of requests.value) {
    for (const g of req.goods || []) {
      const qty = g.customsQuantity;
      const unitPrice = g.exportUsdUnitPrice ?? g.exportUnitPrice;
      const total = g.exportUsdAmount ?? g.exportTotalAmount;
      rows.push({
        no: no++,
        item: g.englishProductName || g.customsProductName || "—",
        quantity: qty,
        unit: unitLabel(g.englishUnit ?? g.unit) || "PCS",
        unitPrice: unitPrice ?? undefined,
        total: total ?? undefined
      });
    }
  }
  return rows;
});

const totalAmount = computed(() =>
  props.dec?.totalValue ?? props.dec?.totalAmount ?? contractGoods.value.reduce((s, r) => s + (r.total ?? 0), 0)
);

const deliveryDate = computed(() => {
  const first = shipments.value[0];
  return first?.shipDate ? utils.formatter.date(first.shipDate, "DD-MMM-YY") : "—";
});
const loadingPort = computed(() => "GUANGZHOU,CHINA");
const destination = computed(() => {
  const first = shipments.value[0];
  return first?.incoterms || "CAMBODIA";
});
const paymentTerms = computed(() => "T/T");

const hasGenerated = computed(() => !!props.dec?.contractFileId || generated.value);

const CONTRACT_PRINT_CSS = `
.sales-contract-doc { font-family: "Times New Roman", Times, serif; font-size: 11pt; color: #1f2937; background: #fff; padding: 24px; max-width: 210mm; margin: 0 auto; }
.sales-contract-doc .sc-header { text-align: center; margin-bottom: 20px; }
.sales-contract-doc .sc-title-cn { font-size: 16pt; font-weight: bold; color: #111; }
.sales-contract-doc .sc-title-en { font-size: 14pt; font-weight: bold; color: #111; margin-top: 4px; }
.sales-contract-doc .sc-meta { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10.5pt; }
.sales-contract-doc .sc-meta td { padding: 2px 8px 2px 0; vertical-align: top; }
.sales-contract-doc .sc-meta-label { color: #374151; width: 140px; }
.sales-contract-doc .sc-meta-value { color: #111; }
.sales-contract-doc .sc-meta-label.sc-right, .sales-contract-doc .sc-meta-value.sc-right { text-align: right; }
.sales-contract-doc .sc-red { color: #b91c1c; font-weight: 600; }
.sales-contract-doc .sc-intro { margin: 12px 0; font-size: 10.5pt; line-height: 1.5; }
.sales-contract-doc .sc-row { margin: 4px 0; font-size: 10.5pt; }
.sales-contract-doc .sc-goods { width: 100%; border-collapse: collapse; margin: 12px 0; font-size: 10pt; border: 2px solid #111; }
.sales-contract-doc .sc-goods th, .sales-contract-doc .sc-goods td { border: 1px solid #374151; padding: 6px 8px; text-align: left; }
.sales-contract-doc .sc-goods th { background: #e5e7eb; font-weight: 600; }
.sales-contract-doc .sc-goods .num { text-align: right; }
.sales-contract-doc .sc-goods .sc-sub { font-size: 9pt; font-weight: 500; }
.sales-contract-doc .sc-goods .sc-total-row { font-weight: 600; }
.sales-contract-doc .sc-goods .sc-total-label { font-weight: 700; }
.sales-contract-doc .sc-terms { margin: 16px 0; font-size: 10.5pt; }
.sales-contract-doc .sc-terms-row { padding: 2px 0; }
.sales-contract-doc .sc-sign { display: flex; justify-content: space-between; margin-top: 32px; font-size: 10.5pt; }
.sales-contract-doc .sc-sign-label { font-weight: 600; margin-bottom: 4px; }
`;

function wrapDocWithStyles(bodyHtml: string, css: string): string {
  return `<!DOCTYPE html><html><head><meta charset="UTF-8"><style>${css}</style></head><body>${bodyHtml}</body></html>`;
}

const docContentForDisplay = computed(() => {
  const raw = docContent.value;
  if (!raw?.trim()) return "";
  if (raw.trimStart().startsWith("<!DOCTYPE") || raw.trimStart().startsWith("<html")) return raw;
  return wrapDocWithStyles(raw, CONTRACT_PRINT_CSS);
});

function formatNum(n: number | undefined | null): string {
  if (n == null) return "—";
  return utils.formatter.number(n, { digits: 4 });
}

async function loadMaterialUnitMap() {
  try {
    const list = await bizDictApi.listByDictionary("MaterialUnit");
    const map = new Map<string, string>();
    for (const d of list ?? []) {
      if (d.code != null) map.set(d.code, d.label ?? d.code);
    }
    materialUnitMap.value = map;
  } catch {
    materialUnitMap.value = new Map();
  }
}

async function loadDocContent() {
  const fileId = props.dec?.contractFileId;
  if (!fileId) {
    docContent.value = "";
    return;
  }
  try {
    docContent.value = await sysFileApi.getContent(fileId);
  } catch (e) {
    console.error("加载合同文件失败", e);
    Notifier.messageError("加载合同文件失败");
    docContent.value = "";
  }
}

async function loadData() {
  if (!props.dec?.id) {
    requests.value = [];
    shipments.value = [];
    return;
  }
  try {
    const [reqList, shipList] = await Promise.all([
      cusExpDecApi.listBoundCusExpRequests(props.dec.id),
      cusExpDecApi.listBulkShipments(props.dec.id)
    ]);
    requests.value = reqList || [];
    shipments.value = shipList || [];
  } catch (e) {
    console.error("加载合同数据失败", e);
    Notifier.messageError("加载合同数据失败");
    requests.value = [];
    shipments.value = [];
  }
}

async function handleGenerate() {
  if (!props.dec?.id) {
    Notifier.messageWarning("请先保存报关受理");
    return;
  }
  try {
    generating.value = true;
    await loadMaterialUnitMap();
    await loadData();
    buildingForSave.value = true;
    generated.value = true;
    await nextTick();
    const el = contractPrintRef.value;
    if (!el) {
      buildingForSave.value = false;
      Notifier.messageError("生成内容失败，请重试");
      return;
    }
    const html = wrapDocWithStyles(el.outerHTML, CONTRACT_PRINT_CSS);
    buildingForSave.value = false;
    const updated = await cusExpDecApi.saveDocument(props.dec.id!, "CONTRACT", html);
    emits("saved", updated);
    generated.value = false;
    if (updated.contractFileId) {
      try {
        docContent.value = await sysFileApi.getContent(updated.contractFileId);
      } catch (e) {
        console.error("加载合同文件失败", e);
        Notifier.messageError("加载合同文件失败");
      }
    }
    Notifier.messageSuccess("合同已生成并保存");
  } catch (e) {
    console.error("生成合同失败", e);
    Notifier.messageError("生成合同失败");
  } finally {
    generating.value = false;
    buildingForSave.value = false;
  }
}

async function handlePrint() {
  const fileId = props.dec?.contractFileId;
  if (fileId) {
    const res = await printHtml({
      src: sysFileApi.getPreviewUrl(fileId),
      title: `Sales Contract - ${props.dec?.no ?? ""}`,
      autoPrint: false,
      autoClose: true,
      margin: "12mm",
      orientation: "portrait"
    });
    if (!res.success && res.message) Notifier.messageError(res.message);
    return;
  }
  const el = contractPrintRef.value;
  if (!el) {
    Notifier.messageWarning("无可打印内容");
    return;
  }
  const res = await HtmlPrintUtil.printHtml(el.outerHTML, {
    title: `Sales Contract - ${props.dec?.no ?? ""}`,
    customStyles: `body { background: #fff; } .print-content { background: #fff; box-shadow: none; } ${CONTRACT_PRINT_CSS}`,
    autoPrint: false,
    autoClose: true,
    margin: "12mm",
    orientation: "portrait"
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
}

watch(() => props.dec?.contractFileId, () => loadDocContent(), { immediate: true });
watch(() => props.dec?.id, () => { if (!props.dec?.id) generated.value = false; });
</script>

<style scoped>
.contract-print-area.sales-contract-doc {
  font-family: "Times New Roman", Times, serif;
  font-size: 11pt;
  color: #1f2937;
  background: #fff;
  padding: 24px;
  max-width: 210mm;
  margin: 0 auto;
}
.contract-print-area.sales-contract-doc :deep(.sc-header) { text-align: center; margin-bottom: 20px; }
.contract-print-area.sales-contract-doc :deep(.sc-title-cn) { font-size: 16pt; font-weight: bold; color: #111; }
.contract-print-area.sales-contract-doc :deep(.sc-title-en) { font-size: 14pt; font-weight: bold; color: #111; margin-top: 4px; }
.contract-print-area.sales-contract-doc :deep(.sc-meta) { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10.5pt; }
.contract-print-area.sales-contract-doc :deep(.sc-meta td) { padding: 2px 8px 2px 0; vertical-align: top; }
.contract-print-area.sales-contract-doc :deep(.sc-meta-label) { color: #374151; width: 140px; }
.contract-print-area.sales-contract-doc :deep(.sc-red) { color: #b91c1c; font-weight: 600; }
.contract-print-area.sales-contract-doc :deep(.sc-intro) { margin: 12px 0; font-size: 10.5pt; line-height: 1.5; }
.contract-print-area.sales-contract-doc :deep(.sc-goods) { width: 100%; border-collapse: collapse; margin: 12px 0; font-size: 10pt; border: 2px solid #111; }
.contract-print-area.sales-contract-doc :deep(.sc-goods th), .contract-print-area.sales-contract-doc :deep(.sc-goods td) { border: 1px solid #374151; padding: 6px 8px; text-align: left; }
.contract-print-area.sales-contract-doc :deep(.sc-goods th) { background: #e5e7eb; font-weight: 600; }
.contract-print-area.sales-contract-doc :deep(.sc-goods .num) { text-align: right; }
.contract-print-area.sales-contract-doc :deep(.sc-goods .sc-total-row) { font-weight: 600; }
.contract-print-area.sales-contract-doc :deep(.sc-sign) { display: flex; justify-content: space-between; margin-top: 32px; font-size: 10.5pt; }
.contract-print-area.sales-contract-doc :deep(.sc-sign-label) { font-weight: 600; margin-bottom: 4px; }
.doc-preview-iframe {
  width: 100%;
  min-height: 800px;
  border: 0;
  background: #fff;
}
</style>
