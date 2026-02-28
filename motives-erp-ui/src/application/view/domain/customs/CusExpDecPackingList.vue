<template>
  <div v-if="dec" class="space-y-2">
    <app-panel title="箱单" allow-collapse collapsed>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!dec.id" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
          <el-button :disabled="!hasGenerated" type="primary" @click="handlePrint">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasGenerated" class="overflow-auto">
        <iframe v-if="dec.packingListFileId && docContent && !buildingForSave" class="doc-preview-iframe" :srcdoc="docContentForDisplay" title="箱单"/>
        <div v-else ref="packingPrintRef" class="packing-print-area packing-list-doc">
          <div class="pl-header">
            <div class="pl-seller-name">{{ sellerName }}</div>
            <div class="pl-seller-addr">{{ sellerAddress }}</div>
            <div class="pl-title">PACKING LIST</div>
          </div>

          <table class="pl-fields">
            <tr>
              <td class="pl-label">Importer Name :</td>
              <td class="pl-value pl-highlight-yellow">{{ importerName }}</td>
              <td class="pl-label">Terms of Sale (INCOTERN) :</td>
              <td class="pl-value">FOB GUANGZHOU</td>
            </tr>
            <tr>
              <td class="pl-label">Importer's TIN :</td>
              <td class="pl-value">{{ dec.companyVo?.unifiedCode ?? '' }}</td>
              <td class="pl-label">Bank Permit Date and No :</td>
              <td class="pl-value pl-underline">N/A</td>
            </tr>
            <tr>
              <td class="pl-label">Importer's Full address:</td>
              <td class="pl-value" colspan="3">{{ importerAddress }}</td>
            </tr>
            <tr>
              <td class="pl-label">Trader (Buyer and Seller) Relationship :</td>
              <td class="pl-value"></td>
              <td class="pl-label">Terms of payment :</td>
              <td class="pl-value"></td>
            </tr>
            <tr>
              <td class="pl-label">Invoice No and Date :</td>
              <td class="pl-value pl-highlight-red">{{ invoiceNoAndDate }}</td>
              <td class="pl-label">Invoice Currency :</td>
              <td class="pl-value">{{ currencyLabel }}</td>
            </tr>
            <tr>
              <td class="pl-label">Proforma Invoice No and Date :</td>
              <td class="pl-value pl-underline pl-highlight-red">N/A</td>
              <td class="pl-label">Buyer :</td>
              <td class="pl-value">{{ buyerName }}</td>
            </tr>
          </table>

          <div class="pl-ship-box">
            <div class="pl-ship-row">
              <span class="pl-label">Place of Consignment :</span>
              <span class="pl-value pl-value-red">{{ placeOfConsignment }}</span>
              <span class="pl-label">Final Desitination:</span>
              <span class="pl-value pl-value-red">{{ finalDestination }}</span>
              <span class="pl-label">Mode of Shipment:</span>
              <span class="pl-value pl-value-red">{{ modeOfShipment }}</span>
            </div>
          </div>

          <table class="pl-goods">
            <thead>
              <tr>
                <th style="width:32px">No</th>
                <th>Description of Goods</th>
                <th>WIDTH</th>
                <th>CONTENT</th>
                <th class="num" style="width:70px">QUANTITY</th>
                <th style="width:90px">Unit of Mesurment</th>
                <th class="num" style="width:75px">N.W. (KGS)</th>
                <th class="num" style="width:75px">G.W.(KGS)</th>
                <th class="num" style="width:85px">MEASUREMENT (CBM)</th>
                <th class="num" style="width:70px">TTL:PKGS</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in packingGoods" :key="idx">
                <td>{{ row.no }}</td>
                <td>{{ row.description }}</td>
                <td>{{ row.width }}</td>
                <td>{{ row.content }}</td>
                <td class="num">{{ formatNum(row.quantity) }}</td>
                <td>{{ row.unit }}</td>
                <td class="num">{{ formatNum(row.nw) }}</td>
                <td class="num">{{ formatNum(row.gw) }}</td>
                <td class="num">{{ formatNum(row.measurement) }}</td>
                <td class="num">{{ formatNum(row.pkgs) }}</td>
              </tr>
              <tr v-if="!packingGoods.length">
                <td colspan="10" style="text-align:center;padding:16px;color:#9ca3af">暂无商品明细</td>
              </tr>
              <tr v-if="packingGoods.length" class="pl-total-row">
                <td></td>
                <td class="pl-total-label">TOTAL</td>
                <td></td>
                <td></td>
                <td class="num"></td>
                <td></td>
                <td class="num">{{ formatNum(totalNw) }}</td>
                <td class="num">{{ formatNum(totalGw) }}</td>
                <td class="num">{{ formatNum(totalMeasurement) }}</td>
                <td class="num">{{ formatNum(totalPkgs) }}</td>
              </tr>
            </tbody>
          </table>

          <div class="pl-bottom">
            <div class="pl-bottom-row"><span class="pl-label">Project Name:</span><span class="pl-value"></span></div>
            <div class="pl-bottom-row"><span class="pl-label">Consignee:</span><span class="pl-value pl-value-red">{{ consigneeName }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Shipping Address:</span><span class="pl-value pl-value-red">{{ shippingAddress }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Net Weight (KGS):</span><span class="pl-value pl-value-red">{{ formatNum(totalNw) }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Gross Weight (KGS):</span><span class="pl-value pl-value-red">{{ formatNum(totalGw) }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Total Package (PKGS):</span><span class="pl-value pl-value-red">{{ formatNum(totalPkgs) }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Total Measurement :</span><span class="pl-value pl-value-red">{{ formatNum(totalMeasurement) }}</span></div>
            <div class="pl-bottom-row"><span class="pl-label">Dimension (L*W*H mm):</span><span class="pl-value"></span></div>
          </div>

          <div class="pl-sign">
            <div class="pl-sign-block">
              <div class="pl-sign-label">Stamp and signature of the exporter</div>
              <div class="pl-sign-line"></div>
            </div>
            <div class="pl-sign-block">
              <div class="pl-sign-label">(Type name and title and signature)</div>
              <div class="pl-sign-line"></div>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="text-sm leading-6 text-gray-400 py-6">
        <el-empty description="当前尚未生成箱单">
          <div>请先保存报关受理并关联报关委托，点击「生成」根据当前数据生成箱单。</div>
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
const SELLER_ADDRESS = "RM2108,Yifang Financial Plaza,No.12 Gangdong Street, Zhongshan District Dalian China";

const generating = ref(false);
const generated = ref(false);
const buildingForSave = ref(false);
const docContent = ref("");
const requests = ref<CusExpRequestDto[]>([]);
const shipments = ref<BulkShipmentDto[]>([]);
const packingPrintRef = ref<HTMLElement | null>(null);
const materialUnitMap = ref<Map<string, string>>(new Map());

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
const consigneeName = computed(() => importerName.value);
const shippingAddress = computed(() => finalDestination.value);

const invoiceNoAndDate = computed(() => {
  const no = props.dec?.invoiceNos?.length
    ? props.dec.invoiceNos.join("-")
    : props.dec?.no ?? "—";
  return no;
});

const currencyLabel = computed(() =>
  props.dec?.currency
    ? (BizDictionary.Currency.findLabel(props.dec.currency) || props.dec.currency)
    : "USD"
);

const placeOfConsignment = computed(() => "GUANGZHOU,CHINA");
const finalDestination = computed(() => {
  const first = shipments.value[0];
  return first?.incoterms || "—";
});
const modeOfShipment = computed(() => {
  const first = shipments.value[0];
  return first?.transportType || "BY EXPRESS";
});

function unitLabel(code: string | undefined | null): string {
  if (code == null || code === "") return "PCS";
  const raw = String(code).trim();
  const map = materialUnitMap.value;
  const byCode = map.get(raw) ?? map.get(raw.toUpperCase());
  if (byCode) return byCode;
  if (Array.from(map.values()).includes(raw)) return raw;
  return raw;
}

const packingGoods = computed(() => {
  const rows: Array<{
    no: number;
    description: string;
    width: string;
    content: string;
    quantity: number | undefined;
    unit: string;
    nw: number | undefined;
    gw: number | undefined;
    measurement: number | undefined;
    pkgs: number | undefined;
  }> = [];
  let no = 1;
  for (const req of requests.value) {
    for (const g of req.goods || []) {
      rows.push({
        no: no++,
        description: g.englishProductName || g.customsProductName || "—",
        width: g.packingMethod || "—",
        content: "100% POLYESTER",
        quantity: g.customsQuantity,
        unit: unitLabel(g.englishUnit ?? g.unit) || "PCS",
        nw: g.netWeight,
        gw: g.grossWeight,
        measurement: g.totalVolume,
        pkgs: g.boxCount
      });
    }
  }
  return rows;
});

const totalNw = computed(() =>
  props.dec?.totalNetWeight ?? packingGoods.value.reduce((s, r) => s + (r.nw ?? 0), 0)
);
const totalGw = computed(() =>
  props.dec?.totalGrossWeight ?? packingGoods.value.reduce((s, r) => s + (r.gw ?? 0), 0)
);
const totalMeasurement = computed(() =>
  packingGoods.value.reduce((s, r) => s + (r.measurement ?? 0), 0) || undefined
);
const totalPkgs = computed(() =>
  props.dec?.totalBoxes ?? packingGoods.value.reduce((s, r) => s + (r.pkgs ?? 0), 0)
);

const hasGenerated = computed(() => !!props.dec?.packingListFileId || generated.value);

const PACKING_LIST_PRINT_CSS = `
.packing-list-doc { font-family: "Times New Roman", Times, serif; font-size: 11pt; color: #1f2937; background: #fff; padding: 24px; max-width: 210mm; margin: 0 auto; }
.packing-list-doc .pl-header { text-align: center; margin-bottom: 20px; }
.packing-list-doc .pl-seller-name { font-size: 16pt; font-weight: bold; color: #111; }
.packing-list-doc .pl-seller-addr { font-size: 11pt; margin-top: 4px; color: #374151; }
.packing-list-doc .pl-title { font-size: 14pt; font-weight: bold; color: #111; margin-top: 12px; }
.packing-list-doc .pl-fields { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10.5pt; }
.packing-list-doc .pl-fields td { vertical-align: top; padding: 2px 8px 2px 0; }
.packing-list-doc .pl-fields .pl-label { color: #6b7280; width: 200px; }
.packing-list-doc .pl-fields .pl-value { color: #111; }
.packing-list-doc .pl-highlight-yellow { background-color: #fef08a; padding: 0 4px; }
.packing-list-doc .pl-highlight-red { color: #b91c1c; font-weight: 600; }
.packing-list-doc .pl-underline { text-decoration: underline; }
.packing-list-doc .pl-ship-box { border: 2px solid #b91c1c; padding: 10px 12px; margin-bottom: 12px; }
.packing-list-doc .pl-ship-row { display: flex; flex-wrap: wrap; gap: 12px; align-items: center; }
.packing-list-doc .pl-value-red { color: #b91c1c; font-weight: 600; }
.packing-list-doc .pl-goods { width: 100%; border-collapse: collapse; margin-bottom: 12px; font-size: 10pt; }
.packing-list-doc .pl-goods th, .packing-list-doc .pl-goods td { border: 1px solid #374151; padding: 4px 6px; text-align: left; }
.packing-list-doc .pl-goods th { background: #e5e7eb; font-weight: 600; }
.packing-list-doc .pl-goods .num { text-align: right; }
.packing-list-doc .pl-goods .pl-total-row { font-weight: 600; }
.packing-list-doc .pl-goods .pl-total-label { font-weight: 700; }
.packing-list-doc .pl-bottom { margin: 16px 0; font-size: 10.5pt; }
.packing-list-doc .pl-bottom .pl-bottom-row { padding: 2px 0; }
.packing-list-doc .pl-bottom .pl-label { color: #6b7280; width: 180px; display: inline-block; }
.packing-list-doc .pl-sign { display: flex; gap: 24px; margin-top: 24px; }
.packing-list-doc .pl-sign .pl-sign-block { flex: 1; }
.packing-list-doc .pl-sign .pl-sign-label { font-size: 9pt; color: #6b7280; }
.packing-list-doc .pl-sign .pl-sign-line { border-bottom: 1px solid #374151; height: 40px; margin-top: 4px; }
`;

function wrapDocWithStyles(bodyHtml: string, css: string): string {
  return `<!DOCTYPE html><html><head><meta charset="UTF-8"><style>${css}</style></head><body>${bodyHtml}</body></html>`;
}

const docContentForDisplay = computed(() => {
  const raw = docContent.value;
  if (!raw?.trim()) return "";
  if (raw.trimStart().startsWith("<!DOCTYPE") || raw.trimStart().startsWith("<html")) return raw;
  return wrapDocWithStyles(raw, PACKING_LIST_PRINT_CSS);
});

function formatNum(n: number | undefined | null): string {
  if (n == null) return "—";
  return utils.formatter.number(n, { digits: 2 });
}

async function loadMaterialUnitMap() {
  try {
    const list = await bizDictApi.listByDictionary("MaterialUnit");
    const map = new Map<string, string>();
    for (const d of list ?? []) {
      if (d.code != null) map.set(d.code, d.label ?? d.code);
    }
    materialUnitMap.value = map;
  } catch (e) {
    console.warn("加载物料单位失败", e);
    materialUnitMap.value = new Map();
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
    console.error("加载箱单数据失败", e);
    Notifier.messageError("加载箱单数据失败");
    requests.value = [];
    shipments.value = [];
  }
}

async function loadDocContent() {
  const fileId = props.dec?.packingListFileId;
  if (!fileId) {
    docContent.value = "";
    return;
  }
  try {
    docContent.value = await sysFileApi.getContent(fileId);
  } catch (e) {
    console.error("加载箱单文件失败", e);
    Notifier.messageError("加载箱单文件失败");
    docContent.value = "";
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
    const el = packingPrintRef.value;
    if (!el) {
      buildingForSave.value = false;
      Notifier.messageError("生成内容失败，请重试");
      return;
    }
    const html = wrapDocWithStyles(el.outerHTML, PACKING_LIST_PRINT_CSS);
    buildingForSave.value = false;
    const updated = await cusExpDecApi.saveDocument(props.dec.id!, "PACKING_LIST", html);
    emits("saved", updated);
    generated.value = false;
    if (updated.packingListFileId) {
      try {
        docContent.value = await sysFileApi.getContent(updated.packingListFileId);
      } catch (e) {
        console.error("加载箱单文件失败", e);
        Notifier.messageError("加载箱单文件失败");
      }
    }
    Notifier.messageSuccess("箱单已生成并保存");
  } catch (e) {
    console.error("生成箱单失败", e);
    Notifier.messageError("生成箱单失败");
  } finally {
    generating.value = false;
    buildingForSave.value = false;
  }
}

async function handlePrint() {
  const fileId = props.dec?.packingListFileId;
  if (fileId) {
    const res = await printHtml({
      src: sysFileApi.getPreviewUrl(fileId),
      title: `Packing List - ${props.dec?.no ?? ""}`,
      autoPrint: false,
      autoClose: true,
      margin: "12mm",
      orientation: "portrait"
    });
    if (!res.success && res.message) Notifier.messageError(res.message);
    return;
  }
  const el = packingPrintRef.value;
  if (!el) {
    Notifier.messageWarning("无可打印内容");
    return;
  }
  const res = await HtmlPrintUtil.printHtml(el.outerHTML, {
    title: `Packing List - ${props.dec?.no ?? ""}`,
    customStyles: `body { background: #fff; } .print-content { background: #fff; box-shadow: none; } ${PACKING_LIST_PRINT_CSS}`,
    autoPrint: false,
    autoClose: true,
    margin: "12mm",
    orientation: "portrait"
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
}

watch(() => props.dec?.packingListFileId, () => loadDocContent(), { immediate: true });
watch(() => props.dec?.id, () => { if (!props.dec?.id) generated.value = false; });
</script>

<style scoped>
.packing-print-area.packing-list-doc {
  font-family: "Times New Roman", Times, serif;
  font-size: 11pt;
  color: #1f2937;
  background: #fff;
  padding: 24px;
  max-width: 210mm;
  margin: 0 auto;
}
.packing-print-area.packing-list-doc :deep(.pl-header) {
  text-align: center;
  margin-bottom: 20px;
}
.packing-print-area.packing-list-doc :deep(.pl-seller-name) {
  font-size: 16pt;
  font-weight: bold;
  color: #111;
}
.packing-print-area.packing-list-doc :deep(.pl-seller-addr) {
  font-size: 11pt;
  margin-top: 4px;
  color: #374151;
}
.packing-print-area.packing-list-doc :deep(.pl-title) {
  font-size: 14pt;
  font-weight: bold;
  color: #111;
  margin-top: 12px;
}
.packing-print-area.packing-list-doc :deep(.pl-fields) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 12px;
  font-size: 10.5pt;
}
.packing-print-area.packing-list-doc :deep(.pl-fields td) {
  vertical-align: top;
  padding: 2px 8px 2px 0;
}
.packing-print-area.packing-list-doc :deep(.pl-fields .pl-label) {
  color: #6b7280;
  width: 200px;
}
.packing-print-area.packing-list-doc :deep(.pl-fields .pl-value) {
  color: #111;
}
.packing-print-area.packing-list-doc :deep(.pl-highlight-yellow) {
  background-color: #fef08a;
  padding: 0 4px;
}
.packing-print-area.packing-list-doc :deep(.pl-highlight-red) {
  color: #b91c1c;
  font-weight: 600;
}
.packing-print-area.packing-list-doc :deep(.pl-underline) {
  text-decoration: underline;
}
.packing-print-area.packing-list-doc :deep(.pl-ship-box) {
  border: 2px solid #b91c1c;
  padding: 10px 12px;
  margin-bottom: 12px;
}
.packing-print-area.packing-list-doc :deep(.pl-ship-row) {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}
.packing-print-area.packing-list-doc :deep(.pl-value-red) {
  color: #b91c1c;
  font-weight: 600;
}
.packing-print-area.packing-list-doc :deep(.pl-goods) {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 12px;
  font-size: 10pt;
}
.packing-print-area.packing-list-doc :deep(.pl-goods th),
.packing-print-area.packing-list-doc :deep(.pl-goods td) {
  border: 1px solid #374151;
  padding: 4px 6px;
  text-align: left;
}
.packing-print-area.packing-list-doc :deep(.pl-goods th) {
  background: #e5e7eb;
  font-weight: 600;
}
.packing-print-area.packing-list-doc :deep(.pl-goods .num) {
  text-align: right;
}
.packing-print-area.packing-list-doc :deep(.pl-total-row) {
  font-weight: 600;
}
.packing-print-area.packing-list-doc :deep(.pl-total-label) {
  font-weight: 700;
}
.packing-print-area.packing-list-doc :deep(.pl-bottom) {
  margin: 16px 0;
  font-size: 10.5pt;
}
.packing-print-area.packing-list-doc :deep(.pl-bottom .pl-bottom-row) {
  padding: 2px 0;
}
.packing-print-area.packing-list-doc :deep(.pl-bottom .pl-label) {
  color: #6b7280;
  width: 180px;
  display: inline-block;
}
.packing-print-area.packing-list-doc :deep(.pl-sign) {
  display: flex;
  gap: 24px;
  margin-top: 24px;
}
.packing-print-area.packing-list-doc :deep(.pl-sign .pl-sign-block) {
  flex: 1;
}
.packing-print-area.packing-list-doc :deep(.pl-sign .pl-sign-label) {
  font-size: 9pt;
  color: #6b7280;
}
.packing-print-area.packing-list-doc :deep(.pl-sign .pl-sign-line) {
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
