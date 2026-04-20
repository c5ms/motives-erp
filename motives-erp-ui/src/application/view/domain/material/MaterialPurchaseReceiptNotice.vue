<template>
  <app-panel v-if="receipt" :icon="Tickets" title="收料通知单" allow-collapse>
    <template #buttons>
      <el-button type="primary" @click="handlePrint">打印</el-button>
    </template>

    <el-tabs v-model="activeTab">
      <el-tab-pane label="发料通知单" name="supplier">
        <div ref="supplierPrintRef" class="notice-content">
          <table class="w-full border-collapse table-fixed text-xs text-black">
            <tbody>
              <tr>
                <td class="border border-black text-center text-lg font-bold py-2" colspan="10">发料通知单</td>
              </tr>
              <tr>
                <td class="border border-black px-2 py-1 bg-gray-50 w-16">供方：</td>
                <td class="border border-black px-2 py-1">{{ supplier?.shortName || supplier?.name || '-' }}</td>
                <td class="border border-black px-2 py-1 bg-gray-50 w-16">需方：</td>
                <td class="border border-black px-2 py-1" colspan="7">{{ company?.name || customer?.name || '-' }}</td>
              </tr>
              <tr>
                <td class="border border-black px-2 py-1 bg-gray-50">收货信息：</td>
                <td class="border border-black px-2 py-1" colspan="9">
                  <template v-if="supplierGroups.length > 0">
                    <div v-for="(group, idx) in supplierGroups" :key="idx">
                      {{ group.factoryName }}
                      <span v-if="group.factoryAddress"> | 地址：{{ group.factoryAddress }}</span>
                      <span v-if="group.factoryContact"> | 联系人：{{ group.factoryContact }}</span>
                      <span v-if="group.factoryPhone"> | 电话：{{ group.factoryPhone }}</span>
                    </div>
                  </template>
                  <span v-else>-</span>
                </td>
              </tr>
              <tr>
                <td class="border border-black px-2 py-1 bg-gray-50">收料单号：</td>
                <td class="border border-black px-2 py-1">{{ receipt.no }}</td>
                <td class="border border-black px-2 py-1 bg-gray-50">合同号：</td>
                <td class="border border-black px-2 py-1">{{ contract?.no || '-' }}</td>
                <td class="border border-black px-2 py-1 bg-gray-50 w-12">批次：</td>
                <td class="border border-black px-2 py-1" colspan="5">{{ receipt.batchDate ? utils.formatter.date(receipt.batchDate, 'YYYY/M/D') : '-' }}</td>
              </tr>
            </tbody>
          </table>

          <div v-for="(group, idx) in supplierGroups" :key="'s' + idx" class="mt-2">
            <table class="w-full border-collapse table-fixed text-xs text-black">
              <colgroup>
                <col style="width: 70px"/>
                <col style="width: 90px"/>
                <col style="width: 90px"/>
                <col style="width: 70px"/>
                <col style="width: 90px"/>
                <col style="width: 120px"/>
                <col style="width: 80px"/>
                <col style="width: 80px"/>
                <col style="width: 50px"/>
                <col style="width: 70px"/>
              </colgroup>
              <thead>
                <tr class="header-row">
                  <th class="border border-black px-1 py-1 font-semibold text-center">收货工厂</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">大货订单</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">客户PO</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">款式</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">供应商品号</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">开票品名</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">规格</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">成分</th>
                  <th class="border border-black px-1 py-1 font-semibold text-center">单位</th>
                  <th class="border border-black px-1 py-1 font-semibold text-right">发料数量</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(row, rowIdx) in group.items" :key="rowIdx">
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.factoryName || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.bulkOrderNo || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.po || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.styleNo || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.supplierArticle || '-' }}</td>
                  <td class="border border-black px-1 py-1 wrap-break-word">{{ row.invoiceName || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.specification || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.composition || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.unit || '-' }}</td>
                  <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtNum(row.dispatchQty) }}</td>
                </tr>
                <tr class="summary-row">
                  <td class="border border-black px-2 py-1 font-bold text-center" colspan="9">小计</td>
                  <td class="border border-black px-2 py-1 text-right font-bold">{{ fmtNum(group.totalQty) }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <div v-if="supplierGroups.length === 0" class="text-center text-gray-500 py-4">暂无收料明细</div>

          <div class="mt-3 flex justify-between items-start">
            <div class="text-sm font-bold">
              合计发料数量：{{ fmtNum(totalDispatchQty) }} {{ totalUnit }}
            </div>
            <div v-if="receipt.remark" class="text-xs max-w-xs">
              <span class="font-semibold">备注：</span>{{ receipt.remark }}
            </div>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="收料通知单" name="factory">
        <div ref="factoryPrintRef" class="notice-content">
          <div v-for="(group, idx) in factoryGroups" :key="'f' + idx" class="factory-notice-block">
            <table class="w-full border-collapse table-fixed text-xs text-black">
              <tbody>
                <tr>
                  <td class="border border-black text-center text-lg font-bold py-2" colspan="6">收料通知单</td>
                </tr>
                <tr>
                  <td class="border border-black px-2 py-1 bg-gray-50 w-20">收料工厂：</td>
                  <td class="border border-black px-2 py-1">{{ group.factoryName }}</td>
                  <td class="border border-black px-2 py-1 bg-gray-50 w-16">供应商：</td>
                  <td class="border border-black px-2 py-1">{{ supplier?.shortName || supplier?.name || '-' }}</td>
                  <td class="border border-black px-2 py-1 bg-gray-50 w-16">批次：</td>
                  <td class="border border-black px-2 py-1">{{ receipt.batchDate ? utils.formatter.date(receipt.batchDate, 'YYYY/M/D') : '-' }}</td>
                </tr>
                <tr>
                  <td class="border border-black px-2 py-1 bg-gray-50">收料单号：</td>
                  <td class="border border-black px-2 py-1">{{ receipt.no }}</td>
                  <td class="border border-black px-2 py-1 bg-gray-50">合同号：</td>
                  <td class="border border-black px-2 py-1" colspan="3">{{ contract?.no || '-' }}</td>
                </tr>
              </tbody>
            </table>

            <div class="mt-2">
              <table class="w-full border-collapse table-fixed text-xs text-black">
                <colgroup>
                  <col style="width: 90px"/>
                  <col style="width: 120px"/>
                  <col style="width: 80px"/>
                  <col style="width: 80px"/>
                  <col style="width: 50px"/>
                  <col style="width: 90px"/>
                  <col style="width: 70px"/>
                  <col style="width: 70px"/>
                </colgroup>
                <thead>
                  <tr class="header-row">
                    <th class="border border-black px-1 py-1 font-semibold text-center">供应商品号</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">开票品名</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">规格</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">成分</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">单位</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">大货订单</th>
                    <th class="border border-black px-1 py-1 font-semibold text-center">款式</th>
                    <th class="border border-black px-1 py-1 font-semibold text-right">发料数量</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(row, rowIdx) in group.items" :key="rowIdx">
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.supplierArticle || '-' }}</td>
                    <td class="border border-black px-1 py-1 wrap-break-word">{{ row.invoiceName || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.specification || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.composition || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.unit || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.bulkOrderNo || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.styleNo || '-' }}</td>
                    <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtNum(row.dispatchQty) }}</td>
                  </tr>
                  <tr class="summary-row">
                    <td class="border border-black px-2 py-1 font-bold text-center" colspan="7">合计</td>
                    <td class="border border-black px-2 py-1 text-right font-bold">{{ fmtNum(group.totalQty) }}</td>
                  </tr>
                </tbody>
              </table>
            </div>

            <div class="mt-3 text-sm font-bold">
              合计发料数量：{{ fmtNum(group.totalQty) }} {{ group.unit }}
            </div>

            <div v-if="idx < factoryGroups.length - 1" class="page-break"></div>
          </div>

          <div v-if="factoryGroups.length === 0" class="text-center text-gray-500 py-4">暂无收料明细</div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref} from "vue";
import {Tickets} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import utils from "@/framework/util/Utils";
import HtmlPrintUtil from "@/framework/util/UseHtmlPrint.ts";
import Notifier from "@/framework/util/Notifier";
import BizDictionary from "@/application/dictionary/BizDictionary";
import type {MaterialPurchaseReceiptDto} from "@/application/model/dto/MaterialPurchaseReceiptDto";

const props = defineProps<{
  receipt?: MaterialPurchaseReceiptDto;
}>();

const activeTab = ref('supplier');
const supplierPrintRef = ref<HTMLElement | null>(null);
const factoryPrintRef = ref<HTMLElement | null>(null);

const n = (v: unknown): number => (typeof v === "number" && !Number.isNaN(v) ? v : 0);
const s = (v: unknown): string => (v == null ? "" : String(v));

const fmtNum = (v: number) => utils.formatter.number(v, {digits: 2});

const contract = computed(() => props.receipt?.contract);
const supplier = computed(() => props.receipt?.supplier || props.receipt?.contract?.supplier);
const customer = computed(() => props.receipt?.customer || props.receipt?.contract?.customer);
const company = computed(() => props.receipt?.contract?.company);

interface SupplierNoticeRow {
  factoryName: string;
  bulkOrderNo: string;
  po: string;
  styleNo: string;
  supplierArticle: string;
  invoiceName: string;
  specification: string;
  composition: string;
  unit: string;
  dispatchQty: number;
}

interface SupplierNoticeGroup {
  factoryName: string;
  factoryAddress: string;
  factoryContact: string;
  factoryPhone: string;
  items: SupplierNoticeRow[];
  totalQty: number;
}

interface FactoryNoticeRow {
  supplierArticle: string;
  invoiceName: string;
  specification: string;
  composition: string;
  unit: string;
  bulkOrderNo: string;
  styleNo: string;
  dispatchQty: number;
}

interface FactoryNoticeGroup {
  factoryId: number;
  factoryName: string;
  items: FactoryNoticeRow[];
  totalQty: number;
  unit: string;
}

const supplierGroups = computed<SupplierNoticeGroup[]>(() => {
  if (!props.receipt?.items) return [];
  
  const deliveryInfoMap = new Map<number, {address: string; contact: string; phone: string}>();
  for (const info of props.receipt?.deliveryInfos || []) {
    deliveryInfoMap.set(info.factoryId, {
      address: info.deliveryAddress || '',
      contact: info.deliveryContact || '',
      phone: info.deliveryPhone || ''
    });
  }
  
  const factoryMap = new Map<number, SupplierNoticeGroup>();
  
  for (const item of props.receipt.items) {
    const factoryId = item.receiveFactory?.id || 0;
    const factoryName = item.receiveFactory?.shortName || item.receiveFactory?.name || '未知工厂';
    
    let factoryAddress: string;
    let factoryContact: string;
    let factoryPhone: string;
    
    const customDelivery = deliveryInfoMap.get(factoryId);
    if (customDelivery) {
      factoryAddress = customDelivery.address;
      factoryContact = customDelivery.contact;
      factoryPhone = customDelivery.phone;
    } else {
      factoryAddress = item.receiveFactory?.address || '';
      factoryContact = item.receiveFactory?.warehouseContact || '';
      factoryPhone = item.receiveFactory?.warehouseContactPhone || item.receiveFactory?.phone || '';
    }
    
    if (!factoryMap.has(factoryId)) {
      factoryMap.set(factoryId, {factoryName, factoryAddress, factoryContact, factoryPhone, items: [], totalQty: 0});
    }
    
    const group = factoryMap.get(factoryId)!;
    group.items.push({
      factoryName,
      bulkOrderNo: s(item.bulkOrder?.no),
      po: s(item.bulkOrder?.po),
      styleNo: s(item.style?.styleNo),
      supplierArticle: s(item.material?.supplierArticle),
      invoiceName: s(item.material?.invoiceName),
      specification: s(item.material?.specification),
      composition: s(item.material?.composition),
      unit: BizDictionary.MaterialUnit.findLabel(item.material?.purchaseUnit) || s(item.material?.purchaseUnit),
      dispatchQty: n(item.dispatchQty)
    });
    group.totalQty += n(item.dispatchQty);
  }
  
  return [...factoryMap.values()];
});

const factoryGroups = computed<FactoryNoticeGroup[]>(() => {
  if (!props.receipt?.items) return [];
  
  const factoryMap = new Map<number, FactoryNoticeGroup>();
  
  for (const item of props.receipt.items) {
    const factoryId = item.receiveFactory?.id || 0;
    const factoryName = item.receiveFactory?.shortName || item.receiveFactory?.name || '未知工厂';
    const unit = BizDictionary.MaterialUnit.findLabel(item.material?.purchaseUnit) || s(item.material?.purchaseUnit);
    
    if (!factoryMap.has(factoryId)) {
      factoryMap.set(factoryId, { factoryId, factoryName, items: [], totalQty: 0, unit });
    }
    
    const group = factoryMap.get(factoryId)!;
    group.items.push({
      supplierArticle: s(item.material?.supplierArticle),
      invoiceName: s(item.material?.invoiceName),
      specification: s(item.material?.specification),
      composition: s(item.material?.composition),
      unit,
      bulkOrderNo: s(item.bulkOrder?.no),
      styleNo: s(item.style?.styleNo),
      dispatchQty: n(item.dispatchQty)
    });
    group.totalQty += n(item.dispatchQty);
  }
  
  return [...factoryMap.values()];
});

const totalDispatchQty = computed(() => {
  return (props.receipt?.items || []).reduce((sum, item) => sum + n(item.dispatchQty), 0);
});

const totalUnit = computed(() => {
  if (!props.receipt?.items || props.receipt.items.length === 0) return '';
  const unit = props.receipt.items[0].material?.purchaseUnit;
  return BizDictionary.MaterialUnit.findLabel(unit) || s(unit);
});

const handlePrint = async () => {
  const el = activeTab.value === 'supplier' ? supplierPrintRef.value : factoryPrintRef.value;
  if (!el) return;
  
  const title = activeTab.value === 'supplier' ? '发料通知单' : '收料通知单';
  const html = el.outerHTML;
  
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `${title}-${props.receipt?.no || ''}`,
    customStyles: `${PRINT_BASE}${PRINT_RULES}`,
    autoPrint: false,
    autoClose: true,
    margin: "5mm",
    orientation: "landscape",
    useCurrentPageCss: false,
  });
  
  if (!res.success && res.message) Notifier.messageError(res.message);
};

const PRINT_BASE = `body{background:#fff}.print-content{background:#fff;box-shadow:none}`;

const PRINT_RULES = `
.notice-content{max-width:297mm}
.mx-auto{margin-left:auto;margin-right:auto}
.bg-white{background:#fff}
.p-4{padding:16px}
.rounded{border-radius:6px}
.shadow-sm{box-shadow:none}
.w-full{width:100%}
.border-collapse{border-collapse:collapse}
.table-fixed{table-layout:fixed}
.text-xs{font-size:11px}
.text-sm{font-size:13px}
.text-lg{font-size:16px}
.text-black{color:#000}
.font-bold{font-weight:700}
.font-semibold{font-weight:600}
.text-center{text-align:center}
.text-right{text-align:right}
.w-12{width:48px}
.w-16{width:64px}
.w-20{width:80px}
.max-w-xs{max-width:320px}
.flex{display:flex}
.justify-between{justify-content:space-between}
.items-start{align-items:flex-start}
.mt-2{margin-top:8px}
.mt-3{margin-top:12px}
.py-1{padding-top:4px;padding-bottom:4px}
.py-2{padding-top:8px;padding-bottom:8px}
.py-3{padding-top:12px;padding-bottom:12px}
.py-4{padding-top:16px;padding-bottom:16px}
.px-1{padding-left:4px;padding-right:4px}
.px-2{padding-left:8px;padding-right:8px}
.border{border:1px solid #000}
.border-black{border-color:#000}
.bg-gray-50{background-color:#f9fafb}
.text-gray-500{color:#6b7280}
.wrap-break-word{word-break:break-word;white-space:normal;overflow-wrap:break-word}
.section-title{font-size:12px;font-weight:600;padding:6px 8px;margin-top:8px;background-color:#f3f4f6;border:1px solid #000}
.summary-row{background-color:#f0f9ff}
.summary-row td{background-color:#f0f9ff}
.header-row{background-color:#f8fafc}
.header-row th{background-color:#f8fafc}
.factory-notice-block{margin-bottom:20px}
.page-break{display:block;page-break-after:always}
@media print{*{-webkit-print-color-adjust:exact;print-color-adjust:exact}.factory-notice-block{page-break-after:always}.factory-notice-block:last-child{page-break-after:auto}}
`;
</script>

<style scoped>
.notice-content {
  max-width: 297mm;
}

.wrap-break-word {
  word-break: break-word;
  white-space: normal;
  overflow-wrap: break-word;
}

.section-title {
  font-size: 12px;
  font-weight: 600;
  padding: 6px 8px;
  margin-top: 8px;
  background-color: #f3f4f6;
  border: 1px solid #000;
}

.summary-row {
  background-color: #f0f9ff;
}

.summary-row td {
  background-color: #f0f9ff;
}

.header-row {
  background-color: #f8fafc;
}

.header-row th {
  background-color: #f8fafc;
}

.bg-gray-50 {
  background-color: #f9fafb;
}

.factory-notice-block {
  margin-bottom: 20px;
}

.page-break {
  display: none;
}

@media print {
  .notice-content {
    max-width: 297mm;
  }
  table {
    page-break-inside: avoid;
  }
  .factory-notice-block {
    page-break-after: always;
  }
  .factory-notice-block:last-child {
    page-break-after: auto;
  }
  .page-break {
    display: block;
    page-break-after: always;
  }
  .summary-row,
  .summary-row td {
    background-color: #f0f9ff !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
  .header-row,
  .header-row th {
    background-color: #f8fafc !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
  .bg-gray-50 {
    background-color: #f9fafb !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
  .section-title {
    background-color: #f3f4f6 !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }
}
</style>