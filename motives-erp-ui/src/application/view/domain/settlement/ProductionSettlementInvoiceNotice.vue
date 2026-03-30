<template>
  <app-panel v-if="settlement" :icon="Tickets" :is-loading="loading" allow-collapse title="开票通知单">
    <template #buttons>
      <el-button :disabled="!notice" type="primary" @click="handlePrint">打印</el-button>
    </template>
    <div v-if="notice">
      <div ref="printRootRef" class="invoice-notice-content">
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <colgroup>
            <col class="w-[9em]"/>
            <col/>
            <col class="w-[9em]"/>
            <col/>
          </colgroup>
          <tbody>
          <tr>
            <td class="border border-black text-center text-base font-bold py-2" colspan="4">开票通知单</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">需方：</td>
            <td class="border border-black px-1 py-1">{{ notice.header.buyerName }}</td>
            <td class="border border-black px-1 py-1">供方：</td>
            <td class="border border-black px-1 py-1">{{ notice.header.supplierName }}</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">结算单号：</td>
            <td class="border border-black px-1 py-1">{{ notice.header.settlementNo }}</td>
            <td class="border border-black px-1 py-1">加工合同号：</td>
            <td class="border border-black px-1 py-1">{{ notice.header.contractNo }}</td>
          </tr>
          <tr>
            <td class="border border-black text-center font-semibold px-1 py-1" colspan="2">开票信息</td>
            <td class="border border-black text-center font-semibold px-1 py-1" colspan="2">开票备注</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">名称：</td>
            <td class="border border-black px-1 py-1">{{ notice.billing.name }}</td>
            <td class="border border-black px-1 py-1 align-top min-h-[72px] whitespace-pre-wrap" colspan="2" rowspan="4">{{ notice.noticeRemark }}</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">纳税识别号：</td>
            <td class="border border-black px-1 py-1">{{ notice.billing.taxId }}</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">地址、电话：</td>
            <td class="border border-black px-1 py-1">{{ notice.billing.addressPhone }}</td>
          </tr>
          <tr>
            <td class="border border-black px-1 py-1">开户行及账号：</td>
            <td class="border border-black px-1 py-1">{{ notice.billing.bankAccount }}</td>
          </tr>
          </tbody>
        </table>

        <table class="w-full border-collapse table-fixed text-xs text-black mt-2">
          <thead>
          <tr class="header-row">
            <th class="border border-black px-1 py-1 font-semibold text-center">出货单号</th>
            <th class="border border-black px-1 py-1 font-semibold text-center">出货日期</th>
            <th class="border border-black px-1 py-1 font-semibold text-center">数量</th>
            <th class="border border-black px-1 py-1 font-semibold text-right">结算单价(含税)</th>
            <th class="border border-black px-1 py-1 font-semibold text-right">结算金额(含税)</th>
            <th class="border border-black px-1 py-1 font-semibold text-right">扣补款</th>
            <th class="border border-black px-1 py-1 font-semibold text-right">发票单价(含税)</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, idx) in notice.shipmentRows" :key="'s' + idx">
            <td class="border border-black px-1 py-1 wrap-break-word">{{ row.shipmentNo }}</td>
            <td class="border border-black px-1 py-1 text-center wrap-break-word">{{ row.shipDate }}</td>
            <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtNum(row.shipQuantity) }}</td>
            <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtPrice(row.settledUnitPrice) }}</td>
            <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtMoney(row.settledAmount) }}</td>
            <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtMoney(row.totalFeeAmount) }}</td>
            <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtPrice(row.invoiceUnitPrice) }}</td>
          </tr>
          <tr v-if="!notice.shipmentRows.length">
            <td class="border border-black text-center text-gray-500 py-3" colspan="7">暂无出货单</td>
          </tr>
          <tr class="font-semibold">
            <td class="border border-black px-1 py-1" colspan="2">合计</td>
            <td class="border border-black px-1 py-1 text-right">{{ fmtNum(notice.totalShipQuantity) }}</td>
            <td class="border border-black px-1 py-1 text-right"/>
            <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(notice.totalSettledAmount) }}</td>
            <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(notice.totalFeeAmount) }}</td>
            <td class="border border-black px-1 py-1 text-right"/>
          </tr>
          </tbody>
        </table>

        <div class="section-title mt-3">扣补款明细</div>
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <thead>
          <tr class="header-row">
            <th class="border border-black px-1 py-1 font-semibold text-center">费用类型</th>
            <th class="border border-black px-1 py-1 font-semibold text-right">金额</th>
            <th class="border border-black px-1 py-1 font-semibold text-center">备注</th>
          </tr>
          </thead>
          <tbody>
          <tr v-for="(row, idx) in notice.feeRows" :key="'f' + idx">
            <td class="border border-black px-1 py-1 wrap-break-word">{{ feeLabel(row.feeType) }}</td>
            <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(row.amount) }}</td>
            <td class="border border-black px-1 py-1 wrap-break-word">{{ row.remark || '-' }}</td>
          </tr>
          <tr v-if="!notice.feeRows.length">
            <td class="border border-black text-center text-gray-500 py-3" colspan="3">暂无扣补款</td>
          </tr>
          <tr class="summary-row">
            <td class="border border-black px-2 py-1.5 font-bold text-center">合计 ({{ notice.feeRows.length }} 条)</td>
            <td class="border border-black px-2 py-1.5 text-right font-bold">{{ fmtMoney(notice.totalFeeAmount) }}</td>
            <td class="border border-black px-2 py-1.5 text-center">-</td>
          </tr>
          </tbody>
        </table>
      </div>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, toRef, watch, withDefaults } from "vue";
import { Tickets } from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import productionSettlementV2Api from "@/application/api/productionSettlementV2Api";
import type { ProductionSettlementV2Dto } from "@/application/model/dto/ProductionSettlementV2Dto";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto";
import type { ProductionSettlementFeeDto } from "@/application/model/dto/ProductionSettlementFeeDto";
import HtmlPrintUtil from "@/framework/util/UseHtmlPrint.ts";
import utils from "@/framework/util/Utils";
import BizDictionary from "@/application/dictionary/BizDictionary";
import Notifier from "@/framework/util/Notifier";

const props = withDefaults(defineProps<{
  settlement?: ProductionSettlementV2Dto;
}>(), {
  settlement: undefined,
});

const settlement = toRef(props, 'settlement');
const loading = ref(false);
const shipments = ref<BulkShipmentDto[]>([]);
const printRootRef = ref<HTMLElement | null>(null);

type NoticeHeader = {
  buyerName: string;
  supplierName: string;
  settlementNo: string;
  contractNo: string;
};

type NoticeBilling = {
  name: string;
  taxId: string;
  addressPhone: string;
  bankAccount: string;
};

type ShipmentRow = {
  shipmentNo: string;
  shipDate: string;
  shipQuantity: number;
  settledUnitPrice: number;
  settledAmount: number;
  totalFeeAmount: number;
  invoiceUnitPrice: number;
};

type FeeRow = {
  feeType: string;
  amount: number;
  remark: string;
};

type Notice = {
  header: NoticeHeader;
  billing: NoticeBilling;
  noticeRemark: string;
  shipmentRows: ShipmentRow[];
  totalShipQuantity: number;
  totalSettledAmount: number;
  totalFeeAmount: number;
  feeRows: FeeRow[];
};

const n = (v: unknown): number => (typeof v === "number" && !Number.isNaN(v) ? v : 0);
const s = (v: unknown): string => (v == null ? "" : String(v));

const buildNotice = (
  settlement: ProductionSettlementV2Dto,
  shipments: BulkShipmentDto[]
): Notice => {
  const company = settlement.company;
  const buyerName = s(company?.name);
  const supplierName = s(settlement.productionFactory?.shortName ?? settlement.productionFactory?.name);

  const billingName = s(company?.name);
  const taxId = s(company?.unifiedCode);
  const addressPhone = [company?.address, company?.phone].filter(Boolean).join(" ").trim();
  const bankAccount = [company?.bankName, company?.bankAccount].filter(Boolean).join(" ").trim();

  const header: NoticeHeader = {
    buyerName,
    supplierName,
    settlementNo: s(settlement.no),
    contractNo: s(settlement.contract?.no),
  };

  const billing: NoticeBilling = {
    name: billingName,
    taxId,
    addressPhone,
    bankAccount,
  };

  const shipmentRows: ShipmentRow[] = shipments.map((sh) => ({
    shipmentNo: s(sh.no),
    shipDate: sh.shipDate ? utils.formatter.date(sh.shipDate) : '',
    shipQuantity: n(sh.shipQuantity),
    settledUnitPrice: n(sh.settledUnitPrice),
    settledAmount: n(sh.settledAmount),
    totalFeeAmount: n(sh.totalFeeAmount),
    invoiceUnitPrice: n(sh.invoiceUnitPrice),
  }));

  const totalShipQuantity = shipmentRows.reduce((sum, r) => sum + n(r.shipQuantity), 0);
  const totalSettledAmount = shipmentRows.reduce((sum, r) => sum + n(r.settledAmount), 0);
  const totalFeeAmount = shipmentRows.reduce((sum, r) => sum + n(r.totalFeeAmount), 0);

  const feeRows: FeeRow[] = shipments.flatMap((sh) =>
    (sh.fees ?? []).map((f) => ({
      feeType: s(f.feeType),
      amount: n(f.amount),
      remark: s(f.remark),
    }))
  );

  const noticeRemark = s(settlement.contract?.no) + (settlement.invoiceRemark ? "\n" + s(settlement.invoiceRemark) : "");

  return {
    header,
    billing,
    noticeRemark,
    shipmentRows,
    totalShipQuantity,
    totalSettledAmount,
    totalFeeAmount,
    feeRows,
  };
};

const notice = computed<Notice | null>(() =>
  settlement.value ? buildNotice(settlement.value, shipments.value) : null
);

watch(
  () => [settlement.value?.id, settlement.value?.version] as const,
  async ([settlementId]) => {
    if (settlementId == null) {
      shipments.value = [];
      return;
    }
    try {
      loading.value = true;
      shipments.value = await productionSettlementV2Api.listBoundShipments(settlementId);
    } catch {
      shipments.value = [];
    } finally {
      loading.value = false;
    }
  },
  { immediate: true }
);

const fmtNum = (v: number) => utils.formatter.number(v, { digits: 2 });
const fmtMoney = (v: number) => utils.formatter.money(v);
const fmtPrice = (v: number) => {
  if (v == null || v === 0) return '-';
  return v.toFixed(4);
};

const feeLabel = (code: string) => BizDictionary.FeeType.findLabel(code) ?? code;

const handlePrint = async () => {
  const el = printRootRef.value;
  if (!el) return;
  const html = el.outerHTML;
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `开票通知单-${notice.value?.header.settlementNo ?? ""}`,
    customStyles: `${PS_PRINT_BASE}${PS_PRINT_RULES}`,
    autoPrint: false,
    autoClose: true,
    margin: "5mm",
    orientation: "portrait",
    useCurrentPageCss: false,
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
};

const PS_PRINT_BASE = `body{background:#fff}.print-content{background:#fff;box-shadow:none}`;

const PS_PRINT_RULES = `
.invoice-notice-content{max-width:210mm}
.mx-auto{margin-left:auto;margin-right:auto}
.bg-white{background:#fff}
.p-4{padding:16px}
.rounded{border-radius:6px}
.shadow-sm{box-shadow:none}
.w-full{width:100%}
.border-collapse{border-collapse:collapse}
.table-fixed{table-layout:fixed}
.text-xs{font-size:12px}
.text-sm{font-size:14px}
.text-base{font-size:16px}
.text-black{color:#000}
.font-bold{font-weight:700}
.font-semibold{font-weight:600}
.text-center{text-align:center}
.text-right{text-align:right}
.whitespace-nowrap{white-space:nowrap}
.wrap-break-word{word-break:break-word}
.whitespace-pre-wrap{white-space:pre-wrap}
.mt-2{margin-top:8px}
.mt-3{margin-top:12px}
.py-1{padding-top:4px;padding-bottom:4px}
.py-1\.5{padding-top:6px;padding-bottom:6px}
.py-2{padding-top:8px;padding-bottom:8px}
.py-3{padding-top:12px;padding-bottom:12px}
.px-1{padding-left:4px;padding-right:4px}
.px-2{padding-left:8px;padding-right:8px}
.border{border:1px solid #000}
.border-black{border-color:#000}
.inline-block{display:inline-block}
.align-top{vertical-align:top}
.min-h-\\[72px\\]{min-height:72px}
.text-gray-500{color:#6b7280}
.section-title{font-size:13px;font-weight:600;padding:6px 0;margin-top:8px;border-bottom:1px solid #000}
.summary-row{background-color:#f0f9ff}
.summary-row td{background-color:#f0f9ff}
.header-row{background-color:#f8fafc}
.header-row th{background-color:#f8fafc}
@media print{*{-webkit-print-color-adjust:exact;print-color-adjust:exact}}
`;
</script>

<style scoped>
.invoice-notice-content {
  max-width: 210mm;
}

.section-title {
  font-size: 13px;
  font-weight: 600;
  padding: 6px 0;
  margin-top: 8px;
  border-bottom: 1px solid #000;
}

.section-title:first-of-type {
  margin-top: 0;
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

.min-h-\[72px\] {
  min-height: 72px;
}

@media print {
  .invoice-notice-content {
    max-width: 210mm;
  }
  table {
    page-break-inside: avoid;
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
}
</style>