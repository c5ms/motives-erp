<template>
  <div v-if="dec" class="space-y-2">
    <app-panel title="商业发票" allow-collapse collapsed>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!dec.id" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
          <el-button :disabled="!hasGenerated" type="primary" @click="handlePrint">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasGenerated" class="overflow-auto">
        <iframe v-if="dec.invoiceFileId && docContent && !buildingForSave" class="doc-preview-iframe" :srcdoc="docContentForDisplay" title="发票"/>
        <div v-else ref="invoicePrintRef" class="invoice-print-area commercial-invoice">
          <!-- Header: Seller + Title -->
          <div class="inv-header">
            <div class="inv-seller-name">{{ sellerName }}</div>
            <div class="inv-seller-addr">{{ sellerAddress }}</div>
            <div class="inv-title">COMMERCIAL INVOICE</div>
          </div>

          <!-- Importer / Buyer / Invoice fields (table layout like spreadsheet) -->
          <table class="inv-fields">
            <tr>
              <td class="inv-label">Importer Name :</td>
              <td class="inv-value inv-highlight-yellow">{{ importerName }}</td>
              <td class="inv-label">Date :</td>
              <td class="inv-value">{{ invoiceDate }}</td>
            </tr>
            <tr>
              <td class="inv-label">Importer's TIN :</td>
              <td class="inv-value">{{ dec.companyVo?.unifiedCode ?? 'N/A' }}</td>
              <td class="inv-label">Terms of Sale (INCOTERN) :</td>
              <td class="inv-value">FOB GUANGZHOU</td>
            </tr>
            <tr>
              <td class="inv-label">Importer's Full address:</td>
              <td class="inv-value" colspan="3">{{ importerAddress }}</td>
            </tr>
            <tr>
              <td class="inv-label">Bank Permit Date and No :</td>
              <td class="inv-value inv-underline">N/A</td>
              <td class="inv-label">Trader (Buyer and Seller) Relationship:</td>
              <td class="inv-value"></td>
            </tr>
            <tr>
              <td class="inv-label">Terms of payment :</td>
              <td class="inv-value"></td>
              <td class="inv-label"></td>
              <td class="inv-value"></td>
            </tr>
            <tr>
              <td class="inv-label">Invoice No and Date :</td>
              <td class="inv-value inv-highlight-red">{{ invoiceNoAndDate }}</td>
              <td class="inv-label">Invoice Currency :</td>
              <td class="inv-value inv-underline">{{ currencyLabel }}</td>
            </tr>
            <tr>
              <td class="inv-label">Proforma Invoice No and Date :</td>
              <td class="inv-value inv-underline">N/A</td>
              <td class="inv-label">Buyer :</td>
              <td class="inv-value">{{ buyerName }}</td>
            </tr>
          </table>

          <!-- Shipment (red-bordered box) -->
          <div class="inv-ship-box">
            <div class="inv-ship-row">
              <div class="inv-ship-item">
                <span class="inv-label">Place of Consignment :</span>
                <span class="inv-value">{{ placeOfConsignment }}</span>
              </div>
              <div class="inv-ship-item">
                <span class="inv-label">Final Destination:</span>
                <span class="inv-value">{{ finalDestination }}</span>
              </div>
              <div class="inv-ship-item">
                <span class="inv-label">Mode of Shipment:</span>
                <span class="inv-value">{{ modeOfShipment }}</span>
              </div>
            </div>
          </div>

          <!-- Goods table -->
          <table class="inv-goods">
            <thead>
              <tr>
                <th style="width:28px">No</th>
                <th>Description of Goods</th>
                <th>WIDTH</th>
                <th>CONTENT</th>
                <th>HS CODE</th>
                <th>Country Origin</th>
                <th class="num" style="width:60px">QTY</th>
                <th>Unit of Mesurment</th>
                <th class="num" style="width:80px">Unit Price</th>
                <th class="num" style="width:100px">Total Price Amount</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in invoiceGoods" :key="idx">
                <td>{{ row.no }}</td>
                <td>{{ row.description }}</td>
                <td>{{ row.width }}</td>
                <td>{{ row.content }}</td>
                <td>{{ row.hsCode }}</td>
                <td>{{ row.countryOrigin }}</td>
                <td class="num">{{ formatNum(row.qty) }}</td>
                <td>{{ row.unit }}</td>
                <td class="num">{{ row.unitPrice }}</td>
                <td class="num">{{ row.totalAmount }}</td>
              </tr>
              <tr v-if="!invoiceGoods.length">
                <td colspan="10" style="text-align:center;padding:16px;color:#9ca3af">暂无商品明细</td>
              </tr>
            </tbody>
          </table>

          <!-- Summary of charges -->
          <div class="inv-summary">
            <div class="inv-summary-row"><span class="inv-label">Freight</span><span class="inv-value"></span></div>
            <div class="inv-summary-row"><span class="inv-label">Insurance</span><span class="inv-value"></span></div>
            <div class="inv-summary-row"><span class="inv-label">Handling, Loading, Unloading Costs</span><span class="inv-value"></span></div>
            <div class="inv-summary-row"><span class="inv-label">Other Payments Or Charges Specify</span><span class="inv-value"></span></div>
            <div class="inv-summary-row"><span class="inv-label">Discounts Amount, if any</span><span class="inv-value"></span></div>
            <div class="inv-summary-row inv-total"><span class="inv-label">Total Invoice Value Amount</span><span class="inv-value">{{ totalInvoiceValue }}</span></div>
          </div>

          <!-- Banker and Declaration -->
          <div class="inv-banker">
            <span class="inv-label">Export's Banker Name and address Details:</span>
            <span class="inv-value">{{ bankerDetails }}</span>
          </div>
          <p class="inv-cert">I, we, hereby certify that the information and price given in the above is true and correct in every respect.</p>
          <div class="inv-sign">
            <div class="inv-sign-block">
              <div class="inv-sign-label">Stamp and signature of the exporter</div>
              <div class="inv-sign-line"></div>
            </div>
            <div class="inv-sign-block">
              <div class="inv-sign-label">(Type name and title and signature)</div>
              <div class="inv-sign-line"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="text-sm leading-6 text-gray-400 py-6">
        <el-empty description="当前尚未生成发票">
          <div>请先保存报关受理并关联报关委托，点击「生成」根据当前数据生成商业发票。</div>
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
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import HtmlPrintUtil, {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  dec: CusExpDecDto;
}>();

const emits = defineEmits<{(e: "saved", dec: CusExpDecDto): void}>();

const SELLER_NAME = "DALIAN JINGTAILAN GARMENT CO.,LTD";
const SELLER_ADDRESS = "RM2108, Yifang Financial Plaza, No.12 Gangdong Street, Zhongshan District Dalian China";

const generating = ref(false);
const generated = ref(false);
const buildingForSave = ref(false);
const docContent = ref("");
const requests = ref<CusExpRequestDto[]>([]);
const shipments = ref<BulkShipmentDto[]>([]);
const invoicePrintRef = ref<HTMLElement | null>(null);

const sellerName = SELLER_NAME;
const sellerAddress = SELLER_ADDRESS;

const importerName = computed(() =>
  props.dec?.companyVo?.nameEn || props.dec?.companyVo?.name || "—"
);
const importerAddress = computed(() =>
  props.dec?.companyVo?.addressEn || props.dec?.companyVo?.address || "—"
);
const buyerName = computed(() =>
  props.dec?.companyVo?.nameEn || props.dec?.companyVo?.name || "—"
);

const invoiceDate = computed(() => {
  if (!generated.value) return "—";
  return utils.formatter.date(new Date(), "DD-MMM-YY");
});

const invoiceNoAndDate = computed(() => {
  const no = props.dec?.invoiceNos?.length
    ? props.dec.invoiceNos.join("-")
    : props.dec?.no ?? "—";
  return `${no}`;
});

const currencyLabel = computed(() =>
  props.dec?.currency
    ? (bizDictionary.Currency.findLabel(props.dec.currency) || props.dec.currency)
    : "USD"
);

const placeOfConsignment = computed(() => "GUANGZHOU, CHINA");
const finalDestination = computed(() => {
  const first = shipments.value[0];
  return first?.incoterms || "—";
});
const modeOfShipment = computed(() => {
  const first = shipments.value[0];
  return first?.transportType || "BY EXPRESS";
});

const invoiceGoods = computed(() => {
  const rows: Array<{
    no: number;
    description: string;
    width: string;
    content: string;
    hsCode: string;
    countryOrigin: string;
    qty: number | undefined;
    unit: string;
    unitPrice: string;
    totalAmount: string;
  }> = [];
  let no = 1;
  for (const req of requests.value) {
    for (const g of req.goods || []) {
      const unitPrice = g.exportUsdUnitPrice ?? g.exportUnitPrice;
      const amount = g.exportUsdAmount ?? g.exportTotalAmount;
      rows.push({
        no: no++,
        description: g.englishProductName || g.customsProductName || "—",
        width: g.packingMethod || "—",
        content: "100% POLYESTER",
        hsCode: g.hsCode || "—",
        countryOrigin: g.domesticSource || "CHINA",
        qty: g.customsQuantity,
        unit: g.englishUnit || g.unit || "PCS",
        unitPrice: unitPrice != null ? `$${formatNum(unitPrice)}` : "—",
        totalAmount: amount != null ? `$${formatNum(amount)}` : "—"
      });
    }
  }
  return rows;
});

const totalInvoiceValue = computed(() => {
  const v = props.dec?.totalValue ?? props.dec?.totalAmount;
  if (v == null) return "—";
  return `$${formatNum(v)}`;
});

const bankerDetails = computed(() => {
  const c = props.dec?.companyVo;
  if (!c?.bankName) return "—";
  const parts = [c.bankName];
  if (c.bankAddress) parts.push(c.bankAddress);
  return parts.join(" ");
});

const hasGenerated = computed(() => !!props.dec?.invoiceFileId || generated.value);

const INVOICE_PRINT_CSS = `
.commercial-invoice { font-family: "Times New Roman", Times, serif; font-size: 11pt; color: #1f2937; background: #fff; padding: 24px; max-width: 210mm; margin: 0 auto; }
.commercial-invoice .inv-header { text-align: center; margin-bottom: 20px; }
.commercial-invoice .inv-seller-name { font-size: 16pt; font-weight: bold; color: #111; }
.commercial-invoice .inv-seller-addr { font-size: 11pt; margin-top: 4px; color: #374151; }
.commercial-invoice .inv-title { font-size: 14pt; font-weight: bold; color: #111; margin-top: 12px; }
.commercial-invoice .inv-fields { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10.5pt; }
.commercial-invoice .inv-fields td { vertical-align: top; padding: 2px 8px 2px 0; }
.commercial-invoice .inv-fields .inv-label { color: #6b7280; width: 200px; }
.commercial-invoice .inv-fields .inv-value { color: #111; }
.commercial-invoice .inv-highlight-yellow { background-color: #fef08a; padding: 0 4px; }
.commercial-invoice .inv-highlight-red { color: #b91c1c; font-weight: 600; }
.commercial-invoice .inv-underline { text-decoration: underline; }
.commercial-invoice .inv-ship-box { border: 2px solid #b91c1c; padding: 10px 12px; margin-bottom: 12px; }
.commercial-invoice .inv-ship-box .inv-ship-row { display: flex; gap: 16px; flex-wrap: wrap; }
.commercial-invoice .inv-ship-box .inv-ship-item { flex: 1; min-width: 180px; }
.commercial-invoice .inv-ship-box .inv-label { width: auto; }
.commercial-invoice .inv-goods { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10pt; }
.commercial-invoice .inv-goods th, .commercial-invoice .inv-goods td { border: 1px solid #374151; padding: 4px 6px; text-align: left; }
.commercial-invoice .inv-goods th { background: #e5e7eb; font-weight: 600; }
.commercial-invoice .inv-goods .num { text-align: right; }
.commercial-invoice .inv-summary { margin-bottom: 12px; font-size: 10.5pt; }
.commercial-invoice .inv-summary .inv-summary-row { display: flex; padding: 1px 0; }
.commercial-invoice .inv-summary .inv-label { width: 280px; }
.commercial-invoice .inv-summary .inv-total { font-weight: bold; margin-top: 4px; }
.commercial-invoice .inv-banker { margin: 16px 0 8px; font-size: 10.5pt; }
.commercial-invoice .inv-cert { font-size: 10.5pt; color: #374151; margin: 12px 0; }
.commercial-invoice .inv-sign { display: flex; gap: 24px; margin-top: 24px; }
.commercial-invoice .inv-sign .inv-sign-block { flex: 1; }
.commercial-invoice .inv-sign .inv-sign-label { font-size: 9pt; color: #6b7280; }
.commercial-invoice .inv-sign .inv-sign-line { border-bottom: 1px solid #374151; height: 40px; margin-top: 4px; }
`;

function wrapDocWithStyles(bodyHtml: string, css: string): string {
  return `<!DOCTYPE html><html><head><meta charset="UTF-8"><style>${css}</style></head><body>${bodyHtml}</body></html>`;
}

const docContentForDisplay = computed(() => {
  const raw = docContent.value;
  if (!raw?.trim()) return "";
  if (raw.trimStart().startsWith("<!DOCTYPE") || raw.trimStart().startsWith("<html")) return raw;
  return wrapDocWithStyles(raw, INVOICE_PRINT_CSS);
});

function formatNum(n: number | undefined | null): string {
  if (n == null) return "—";
  return utils.formatter.number(n, { digits: 2 });
}

async function loadDocContent() {
  const fileId = props.dec?.invoiceFileId;
  if (!fileId) {
    docContent.value = "";
    return;
  }
  try {
    docContent.value = await sysFileApi.getContent(fileId);
  } catch (e) {
    console.error("加载发票文件失败", e);
    Notifier.messageError("加载发票文件失败");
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
    console.error("加载发票数据失败", e);
    Notifier.messageError("加载发票数据失败");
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
    await loadData();
    buildingForSave.value = true;
    generated.value = true;
    await nextTick();
    const el = invoicePrintRef.value;
    if (!el) {
      buildingForSave.value = false;
      Notifier.messageError("生成内容失败，请重试");
      return;
    }
    const html = wrapDocWithStyles(el.outerHTML, INVOICE_PRINT_CSS);
    buildingForSave.value = false;
    const updated = await cusExpDecApi.saveDocument(props.dec.id!, "INVOICE", html);
    emits("saved", updated);
    generated.value = false;
    if (updated.invoiceFileId) {
      try {
        docContent.value = await sysFileApi.getContent(updated.invoiceFileId);
      } catch (e) {
        console.error("加载发票文件失败", e);
        Notifier.messageError("加载发票文件失败");
      }
    }
    Notifier.messageSuccess("发票已生成并保存");
  } catch (e) {
    console.error("生成发票失败", e);
    Notifier.messageError("生成发票失败");
  } finally {
    generating.value = false;
    buildingForSave.value = false;
  }
}

async function handlePrint() {
  const fileId = props.dec?.invoiceFileId;
  if (fileId) {
    const res = await printHtml({
      src: sysFileApi.getPreviewUrl(fileId),
      title: `Commercial Invoice - ${props.dec?.no ?? ""}`,
      autoPrint: false,
      autoClose: true,
      margin: "12mm",
      orientation: "portrait"
    });
    if (!res.success && res.message) Notifier.messageError(res.message);
    return;
  }
  const el = invoicePrintRef.value;
  if (!el) {
    Notifier.messageWarning("无可打印内容");
    return;
  }
  const res = await HtmlPrintUtil.printHtml(el.outerHTML, {
    title: `Commercial Invoice - ${props.dec?.no ?? ""}`,
    customStyles: `body { background: #fff; } .print-content { background: #fff; box-shadow: none; } ${INVOICE_PRINT_CSS}`,
    autoPrint: false,
    autoClose: true,
    margin: "12mm",
    orientation: "portrait"
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
}

watch(() => props.dec?.invoiceFileId, () => loadDocContent(), { immediate: true });
watch(() => props.dec?.id, () => { if (!props.dec?.id) generated.value = false; });
</script>

<style scoped>
.invoice-print-area.commercial-invoice {
  font-family: "Times New Roman", Times, serif;
  font-size: 11pt;
  color: #1f2937;
  background: #fff;
  padding: 24px;
  max-width: 210mm;
  margin: 0 auto;
}
.invoice-print-area.commercial-invoice :deep(.inv-header) {
  text-align: center;
  margin-bottom: 20px;
}
.invoice-print-area.commercial-invoice :deep(.inv-seller-name) {
  font-size: 16pt;
  font-weight: bold;
  color: #111;
}
.invoice-print-area.commercial-invoice :deep(.inv-seller-addr) {
  font-size: 11pt;
  margin-top: 4px;
  color: #374151;
}
.invoice-print-area.commercial-invoice :deep(.inv-title) {
  font-size: 14pt;
  font-weight: bold;
  color: #111;
  margin-top: 12px;
}
.invoice-print-area.commercial-invoice :deep(.inv-fields) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 12px;
  font-size: 10.5pt;
}
.invoice-print-area.commercial-invoice :deep(.inv-fields td) {
  vertical-align: top;
  padding: 2px 8px 2px 0;
}
.invoice-print-area.commercial-invoice :deep(.inv-fields .inv-label) {
  color: #6b7280;
  width: 200px;
}
.invoice-print-area.commercial-invoice :deep(.inv-fields .inv-value) {
  color: #111;
}
.invoice-print-area.commercial-invoice :deep(.inv-highlight-yellow) {
  background-color: #fef08a;
  padding: 0 4px;
}
.invoice-print-area.commercial-invoice :deep(.inv-highlight-red) {
  color: #b91c1c;
  font-weight: 600;
}
.invoice-print-area.commercial-invoice :deep(.inv-underline) {
  text-decoration: underline;
}
.invoice-print-area.commercial-invoice :deep(.inv-ship-box) {
  border: 2px solid #b91c1c;
  padding: 10px 12px;
  margin-bottom: 12px;
}
.invoice-print-area.commercial-invoice :deep(.inv-ship-box .inv-ship-row) {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}
.invoice-print-area.commercial-invoice :deep(.inv-ship-box .inv-ship-item) {
  flex: 1;
  min-width: 180px;
}
.invoice-print-area.commercial-invoice :deep(.inv-ship-box .inv-label) {
  width: auto;
}
.invoice-print-area.commercial-invoice :deep(.inv-goods) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 12px;
  font-size: 10pt;
}
.invoice-print-area.commercial-invoice :deep(.inv-goods th),
.invoice-print-area.commercial-invoice :deep(.inv-goods td) {
  border: 1px solid #374151;
  padding: 4px 6px;
  text-align: left;
}
.invoice-print-area.commercial-invoice :deep(.inv-goods th) {
  background: #e5e7eb;
  font-weight: 600;
}
.invoice-print-area.commercial-invoice :deep(.inv-goods .num) {
  text-align: right;
}
.invoice-print-area.commercial-invoice :deep(.inv-summary) {
  margin-bottom: 12px;
  font-size: 10.5pt;
}
.invoice-print-area.commercial-invoice :deep(.inv-summary .inv-summary-row) {
  display: flex;
  padding: 1px 0;
}
.invoice-print-area.commercial-invoice :deep(.inv-summary .inv-label) {
  width: 280px;
}
.invoice-print-area.commercial-invoice :deep(.inv-summary .inv-total) {
  font-weight: bold;
  margin-top: 4px;
}
.invoice-print-area.commercial-invoice :deep(.inv-banker) {
  margin: 16px 0 8px;
  font-size: 10.5pt;
}
.invoice-print-area.commercial-invoice :deep(.inv-cert) {
  font-size: 10.5pt;
  color: #374151;
  margin: 12px 0;
}
.invoice-print-area.commercial-invoice :deep(.inv-sign) {
  display: flex;
  gap: 24px;
  margin-top: 24px;
}
.invoice-print-area.commercial-invoice :deep(.inv-sign .inv-sign-block) {
  flex: 1;
}
.invoice-print-area.commercial-invoice :deep(.inv-sign .inv-sign-label) {
  font-size: 9pt;
  color: #6b7280;
}
.invoice-print-area.commercial-invoice :deep(.inv-sign .inv-sign-line) {
  border-bottom: 1px solid #374151;
  height: 40px;
  margin-top: 4px;
}
.doc-preview-iframe {
  width: 100%;
  min-height: 800px;
  border: 0;
  background: #fff;
}
</style>
