<template>
  <div v-if="dec" class="space-y-2">
    <app-panel title="报关单" allow-collapse collapsed>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!dec.id" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
          <el-button :disabled="!hasGenerated" type="primary" @click="handlePrint">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasGenerated" class="overflow-auto">
        <iframe v-if="dec.customsFormFileId && docContent && !buildingForSave" class="doc-preview-iframe" :srcdoc="docContentForDisplay" title="报关单"/>
        <div v-else ref="formPrintRef" class="customs-form-print-area customs-declaration-doc">
          <div class="cf-header">
            <span class="cf-key-icon">🔑</span>
            <h1 class="cf-title">中华人民共和国海关出口货物报关单</h1>
            <span class="cf-office">(XX海关)</span>
          </div>

          <table class="cf-info">
            <tr>
              <td class="cf-label">预录入编号</td>
              <td class="cf-value"></td>
              <td class="cf-label">海关编号</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">境内发货人</td>
              <td class="cf-value" colspan="3">{{ domesticConsignor }}</td>
            </tr>
            <tr>
              <td class="cf-label">境外收货人</td>
              <td class="cf-value" colspan="3">{{ overseasConsignee }}</td>
            </tr>
            <tr>
              <td class="cf-label">生产销售单位</td>
              <td class="cf-value" colspan="3">{{ productionUnit }}</td>
            </tr>
            <tr>
              <td class="cf-label">合同协议号</td>
              <td class="cf-value">{{ contractNo }}</td>
              <td class="cf-label">出境关别</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">出口日期</td>
              <td class="cf-value"></td>
              <td class="cf-label">申报日期</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">备案号</td>
              <td class="cf-value"></td>
              <td class="cf-label">运输方式</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">运输工具名称及航次号</td>
              <td class="cf-value" colspan="3"></td>
            </tr>
            <tr>
              <td class="cf-label">提运单号</td>
              <td class="cf-value" colspan="3"></td>
            </tr>
            <tr>
              <td class="cf-label">监管方式</td>
              <td class="cf-value">{{ supervisionMode }}</td>
              <td class="cf-label">征免性质</td>
              <td class="cf-value">{{ exemptionNature }}</td>
            </tr>
            <tr>
              <td class="cf-label">许可证号</td>
              <td class="cf-value"></td>
              <td class="cf-label">贸易国(地区)</td>
              <td class="cf-value">{{ tradeCountry }}</td>
            </tr>
            <tr>
              <td class="cf-label">运抵国(地区)</td>
              <td class="cf-value">{{ destinationCountry }}</td>
              <td class="cf-label">指运港</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">离境口岸</td>
              <td class="cf-value"></td>
              <td class="cf-label">包装种类</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">件数</td>
              <td class="cf-value">{{ dec.totalBoxes ?? '' }}</td>
              <td class="cf-label">毛重(千克)</td>
              <td class="cf-value">{{ formatNum(dec.totalGrossWeight) }}</td>
            </tr>
            <tr>
              <td class="cf-label">净重(千克)</td>
              <td class="cf-value">{{ formatNum(dec.totalNetWeight) }}</td>
              <td class="cf-label">成交方式</td>
              <td class="cf-value">{{ transactionMethod }}</td>
            </tr>
            <tr>
              <td class="cf-label">运费</td>
              <td class="cf-value"></td>
              <td class="cf-label">保费</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">杂费</td>
              <td class="cf-value"></td>
              <td class="cf-label">随附单证及编号</td>
              <td class="cf-value"></td>
            </tr>
            <tr>
              <td class="cf-label">标记唛码及备注</td>
              <td class="cf-value" colspan="3"></td>
            </tr>
          </table>

          <table class="cf-goods">
            <thead>
              <tr>
                <th style="width:50px">项号</th>
                <th style="width:100px">商品编号</th>
                <th>商品名称及规格型号</th>
                <th style="width:120px">数量及单位</th>
                <th style="width:140px">单价/总价/币制</th>
                <th style="width:70px">原产国(地区)</th>
                <th style="width:80px">最终目的国(地区)</th>
                <th style="width:70px">境内货源地</th>
                <th style="width:70px">征免</th>
                <th style="width:100px">中文成分</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in declarationGoods" :key="idx">
                <td>{{ row.itemNo }}</td>
                <td>{{ row.hsCode }}</td>
                <td>{{ row.productName }}</td>
                <td>{{ row.quantityUnit }}</td>
                <td>{{ row.priceCurrency }}</td>
                <td>{{ row.originCountry }}</td>
                <td></td>
                <td>{{ row.domesticSource }}</td>
                <td>{{ row.exemption }}</td>
                <td>{{ row.chineseComposition }}</td>
              </tr>
              <tr v-if="!declarationGoods.length">
                <td colspan="10" style="text-align:center;padding:16px;color:#9ca3af">暂无商品明细</td>
              </tr>
            </tbody>
          </table>

          <div class="cf-footer">
            <div class="cf-footer-row">
              <span class="cf-label">特殊关系确认</span>
              <span class="cf-value">否</span>
              <span class="cf-label">价格影响确认</span>
              <span class="cf-value">否</span>
              <span class="cf-label">支付特许权使用费确认</span>
              <span class="cf-value">否</span>
            </div>
            <div class="cf-footer-row">
              <span class="cf-label">报关人员</span>
              <span class="cf-value"></span>
              <span class="cf-label">报关人员证号</span>
              <span class="cf-value"></span>
              <span class="cf-label">电话</span>
              <span class="cf-value"></span>
            </div>
            <div class="cf-declare">
              兹申明对以上内容承担如实申报、依法纳税责任
            </div>
            <div class="cf-stamp-row">
              <div class="cf-stamp-block">
                <span class="cf-label">海关批注及签章</span>
                <div class="cf-stamp-area"></div>
              </div>
              <div class="cf-stamp-block">
                <span class="cf-label">申报单位</span>
                <span class="cf-value"></span>
              </div>
              <div class="cf-stamp-block">
                <span class="cf-label">申报单位(签章)</span>
                <div class="cf-stamp-area"></div>
              </div>
            </div>
          </div>

          <div class="cf-note">
            报关单、备案清单版式由竖版改为横版,纸质单证全部采用普通打印方式,取消套打,不在印制空白格式单证。
          </div>
        </div>
      </div>
      <div v-else class="text-sm leading-6 text-gray-400 py-6">
        <el-empty description="当前尚未生成报关单">
          <div>请先保存报关受理并关联报关委托，点击「生成」根据当前数据生成报关单。</div>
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

const DOMESTIC_CONSIGNOR = "大连景泰蓝服装有限公司";
const CUSTOMS_REG_NO = "海关注册号2102968167";
const UNIFIED_CODE = "91210202696038997B";

const generating = ref(false);
const generated = ref(false);
const buildingForSave = ref(false);
const docContent = ref("");
const requests = ref<CusExpRequestDto[]>([]);
const formPrintRef = ref<HTMLElement | null>(null);
const materialUnitMap = ref<Map<string, string>>(new Map());

const domesticConsignor = computed(() =>
  `${DOMESTIC_CONSIGNOR} ${CUSTOMS_REG_NO} ${UNIFIED_CODE}`
);

const overseasConsignee = computed(() =>
  props.dec?.companyVo?.nameEn || props.dec?.companyVo?.name || "—"
);

const productionUnit = computed(() =>
  `${DOMESTIC_CONSIGNOR} ${UNIFIED_CODE}`
);

const contractNo = computed(() =>
  props.dec?.invoiceNos?.length ? props.dec.invoiceNos.join("-") : props.dec?.no ?? "—"
);

const supervisionMode = "一般贸易";
const exemptionNature = "一般征税";
const tradeCountry = "中国香港";
const destinationCountry = computed(() => "中国");
const transactionMethod = "FOB";

function unitLabel(code: string | undefined | null): string {
  if (code == null || code === "") return "个";
  const raw = String(code).trim();
  const map = materialUnitMap.value;
  return map.get(raw) ?? map.get(raw.toUpperCase()) ?? raw;
}

const declarationGoods = computed(() => {
  const rows: Array<{
    itemNo: number;
    hsCode: string;
    productName: string;
    quantityUnit: string;
    priceCurrency: string;
    originCountry: string;
    domesticSource: string;
    exemption: string;
    chineseComposition: string;
  }> = [];
  let no = 1;
  for (const req of requests.value) {
    for (const g of req.goods || []) {
      const qty = g.customsQuantity;
      const unit = unitLabel(g.englishUnit ?? g.unit) || "个";
      const unitPrice = g.exportUsdUnitPrice ?? g.exportUnitPrice;
      const total = g.exportUsdAmount ?? g.exportTotalAmount;
      rows.push({
        itemNo: no++,
        hsCode: g.hsCode ? `${g.hsCode}` : "",
        productName: g.customsProductName || g.englishProductName || "—",
        quantityUnit: qty != null ? `${utils.formatter.number(qty, { digits: 1 })} ${unit}` : "",
        priceCurrency: [unitPrice, total].filter(Boolean).map(n => utils.formatter.number(n!, { digits: 2 })).join(" ") + " 美元",
        originCountry: "中国",
        domesticSource: g.domesticSource || "青岛",
        exemption: "照章征税",
        chineseComposition: "100% POLYESTER"
      });
    }
  }
  return rows;
});

const hasGenerated = computed(() => !!props.dec?.customsFormFileId || generated.value);

const CUSTOMS_FORM_PRINT_CSS = `
.customs-declaration-doc { font-family: "SimSun", "宋体", serif; font-size: 10pt; color: #1f2937; background: #fff; padding: 16px; max-width: 297mm; margin: 0 auto; }
.customs-declaration-doc .cf-header { position: relative; text-align: center; margin-bottom: 12px; }
.customs-declaration-doc .cf-key-icon { position: absolute; left: 0; top: 0; font-size: 14pt; }
.customs-declaration-doc .cf-title { font-size: 14pt; font-weight: bold; margin: 0; }
.customs-declaration-doc .cf-office { position: absolute; right: 0; top: 0; font-size: 10pt; }
.customs-declaration-doc .cf-info { width: 100%; border-collapse: collapse; margin-bottom: 8px; font-size: 9pt; }
.customs-declaration-doc .cf-info td { border: 1px solid #374151; padding: 4px 6px; }
.customs-declaration-doc .cf-label { width: 140px; background: #f3f4f6; font-weight: 500; }
.customs-declaration-doc .cf-value { min-width: 80px; }
.customs-declaration-doc .cf-goods { width: 100%; border-collapse: collapse; margin: 8px 0; font-size: 9pt; }
.customs-declaration-doc .cf-goods th, .customs-declaration-doc .cf-goods td { border: 1px solid #374151; padding: 4px 6px; text-align: left; }
.customs-declaration-doc .cf-goods th { background: #e5e7eb; font-weight: 600; }
.customs-declaration-doc .cf-footer { margin-top: 12px; font-size: 9pt; }
.customs-declaration-doc .cf-footer-row { padding: 4px 0; }
.customs-declaration-doc .cf-declare { margin: 8px 0; font-weight: 500; }
.customs-declaration-doc .cf-stamp-row { display: flex; gap: 24px; margin-top: 12px; }
.customs-declaration-doc .cf-stamp-block .cf-stamp-area { min-height: 40px; border: 1px solid #9ca3af; margin-top: 4px; }
.customs-declaration-doc .cf-note { margin-top: 12px; font-size: 8pt; color: #6b7280; }
`;

function wrapDocWithStyles(bodyHtml: string, css: string): string {
  return `<!DOCTYPE html><html><head><meta charset="UTF-8"><style>${css}</style></head><body>${bodyHtml}</body></html>`;
}

const docContentForDisplay = computed(() => {
  const raw = docContent.value;
  if (!raw?.trim()) return "";
  if (raw.trimStart().startsWith("<!DOCTYPE") || raw.trimStart().startsWith("<html")) return raw;
  return wrapDocWithStyles(raw, CUSTOMS_FORM_PRINT_CSS);
});

function formatNum(n: number | undefined | null): string {
  if (n == null) return "";
  return utils.formatter.number(n, { digits: 3 });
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
  const fileId = props.dec?.customsFormFileId;
  if (!fileId) {
    docContent.value = "";
    return;
  }
  try {
    docContent.value = await sysFileApi.getContent(fileId);
  } catch (e) {
    console.error("加载报关单文件失败", e);
    Notifier.messageError("加载报关单文件失败");
    docContent.value = "";
  }
}

async function loadData() {
  if (!props.dec?.id) {
    requests.value = [];
    return;
  }
  try {
    const reqList = await cusExpDecApi.listBoundCusExpRequests(props.dec.id);
    requests.value = reqList || [];
  } catch (e) {
    console.error("加载报关单数据失败", e);
    Notifier.messageError("加载报关单数据失败");
    requests.value = [];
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
    const el = formPrintRef.value;
    if (!el) {
      buildingForSave.value = false;
      Notifier.messageError("生成内容失败，请重试");
      return;
    }
    const html = wrapDocWithStyles(el.outerHTML, CUSTOMS_FORM_PRINT_CSS);
    buildingForSave.value = false;
    const updated = await cusExpDecApi.saveDocument(props.dec.id!, "CUSTOMS_FORM", html);
    emits("saved", updated);
    generated.value = false;
    if (updated.customsFormFileId) {
      try {
        docContent.value = await sysFileApi.getContent(updated.customsFormFileId);
      } catch (e) {
        console.error("加载报关单文件失败", e);
        Notifier.messageError("加载报关单文件失败");
      }
    }
    Notifier.messageSuccess("报关单已生成并保存");
  } catch (e) {
    console.error("生成报关单失败", e);
    Notifier.messageError("生成报关单失败");
  } finally {
    generating.value = false;
    buildingForSave.value = false;
  }
}

async function handlePrint() {
  const fileId = props.dec?.customsFormFileId;
  if (fileId) {
    const res = await printHtml({
      src: sysFileApi.getPreviewUrl(fileId),
      title: `报关单 - ${props.dec?.no ?? ""}`,
      autoPrint: false,
      autoClose: true,
      margin: "10mm",
      orientation: "landscape"
    });
    if (!res.success && res.message) Notifier.messageError(res.message);
    return;
  }
  const el = formPrintRef.value;
  if (!el) {
    Notifier.messageWarning("无可打印内容");
    return;
  }
  const res = await HtmlPrintUtil.printHtml(el.outerHTML, {
    title: `报关单 - ${props.dec?.no ?? ""}`,
    customStyles: `body { background: #fff; } .print-content { background: #fff; box-shadow: none; } ${CUSTOMS_FORM_PRINT_CSS}`,
    autoPrint: false,
    autoClose: true,
    margin: "10mm",
    orientation: "landscape"
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
}

watch(() => props.dec?.customsFormFileId, () => loadDocContent(), { immediate: true });
watch(() => props.dec?.id, () => { if (!props.dec?.id) generated.value = false; });
</script>

<style scoped>
.customs-form-print-area.customs-declaration-doc {
  font-family: "SimSun", "宋体", serif;
  font-size: 10pt;
  color: #1f2937;
  background: #fff;
  padding: 16px;
  max-width: 297mm;
  margin: 0 auto;
}
.customs-form-print-area.customs-declaration-doc :deep(.cf-header) { position: relative; text-align: center; margin-bottom: 12px; }
.customs-form-print-area.customs-declaration-doc :deep(.cf-title) { font-size: 14pt; font-weight: bold; margin: 0; }
.customs-form-print-area.customs-declaration-doc :deep(.cf-info td), .customs-form-print-area.customs-declaration-doc :deep(.cf-goods th),
.customs-form-print-area.customs-declaration-doc :deep(.cf-goods td) { border: 1px solid #374151; padding: 4px 6px; }
.customs-form-print-area.customs-declaration-doc :deep(.cf-label) { background: #f3f4f6; font-weight: 500; }
.customs-form-print-area.customs-declaration-doc :deep(.cf-goods th) { background: #e5e7eb; font-weight: 600; }
.doc-preview-iframe {
  width: 100%;
  min-height: 800px;
  border: 0;
  background: #fff;
}
</style>
