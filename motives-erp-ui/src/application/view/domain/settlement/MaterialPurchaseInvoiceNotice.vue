<template>
  <app-panel v-if="settlement" :icon="Tickets" :is-loading="loading" allow-collapse title="开票通知单">
    <template #buttons>
      <el-button :disabled="!notice" type="primary" @click="handlePrint">打印</el-button>
    </template>
    <div v-if="notice">
      <div ref="printRootRef" class="invoice-notice-content">
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <colgroup>
            <col class="w-[9em]" />
            <col />
            <col class="w-[9em]" />
            <col />
            <col />
            <col />
            <col />
            <col />
            <col />
            <col />
            <col />
            <col />
          </colgroup>
          <tbody>
            <tr>
              <td class="border border-black text-center text-base font-bold py-2" colspan="12">开票通知单</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">需方：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.header.buyerName }}</td>
              <td class="border border-black px-1 py-1">供方：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.header.supplierName }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">结算单号：</td>
              <td class="border border-black px-1 py-1" colspan="11">{{ notice.header.invoiceRegisterNo }}</td>
            </tr>
            <tr>
              <td class="border border-black text-center font-semibold px-1 py-1" colspan="6">开票信息</td>
              <td class="border border-black text-center font-semibold px-1 py-1" colspan="6">开票备注</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">名称：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.billing.name }}</td>
              <td class="border border-black px-1 py-1 align-top min-h-[72px] whitespace-pre-wrap" colspan="6" rowspan="4">{{ notice.noticeRemark }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">纳税识别号：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.billing.taxId }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">地址、电话：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.billing.addressPhone }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1">开户行及账号：</td>
              <td class="border border-black px-1 py-1" colspan="5">{{ notice.billing.bankAccount }}</td>
            </tr>
          </tbody>
        </table>

        <table class="w-full border-collapse table-fixed text-xs text-black mt-2">
          <thead>
            <tr class="header-row">
              <th class="border border-black px-1 py-1 font-semibold text-center">开票名称</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">品号</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">色号</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">有效幅宽</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">纱支</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">密度</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">克重</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">成份</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">单位</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">发票数量</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">发票单价(含税)</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">发票金额(含税)</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, idx) in notice.mainRows" :key="'m' + idx">
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.invoiceName }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.itemNo }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.colorNo }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.effectiveWidth }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.yarnCount }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.density }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.weight }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.composition }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.unit }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtNum(row.invoiceQty) }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtInvoicePrice(row.unitPriceWithTax) }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtMoney(row.amountWithTax) }}</td>
            </tr>
            <tr v-if="!notice.mainRows.length">
              <td class="border border-black text-center text-gray-500 py-3" colspan="12">暂无开票明细</td>
            </tr>
            <tr class="font-semibold">
              <td class="border border-black px-1 py-1" colspan="9">合计</td>
              <td class="border border-black px-1 py-1 text-right">{{ fmtNum(notice.mainTotalQty) }}</td>
              <td class="border border-black px-1 py-1 text-right" />
              <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(notice.mainTotalAmount) }}</td>
            </tr>
          </tbody>
        </table>

        <div class="section-title">采购入库明细</div>
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <thead>
            <tr class="header-row">
              <th class="border border-black px-1 py-1 font-semibold text-center">开票名称</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">品号</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">色号</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">入库数量</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">入库单价</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">入库金额</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">入库时间</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">采购单号</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">收料工厂</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, idx) in notice.contractRows" :key="'c' + idx">
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.invoiceName }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.itemNo }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.colorNo }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtNum(row.storageQty) }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtInvoicePrice(row.storageUnitPrice) }}</td>
              <td class="border border-black px-1 py-1 text-right wrap-break-word">{{ fmtMoney(row.storageAmount) }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.storageTime }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.contractNo }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.receivingFactory }}</td>
            </tr>
            <tr class="summary-row">
              <td class="border border-black px-2 py-1.5 font-bold text-center" colspan="3">合计 ({{ notice.contractRows.length }} 条)</td>
              <td class="border border-black px-2 py-1.5 text-right font-bold">数量：{{ fmtNum(notice.contractTotalQty) }}</td>
              <td class="border border-black px-2 py-1.5 text-center">—</td>
              <td class="border border-black px-2 py-1.5 text-right font-bold">金额：{{ fmtMoney(notice.contractTotalAmount) }}</td>
              <td class="border border-black px-2 py-1.5 text-center" colspan="3">—</td>
            </tr>
            <tr v-if="!notice.contractRows.length">
              <td class="border border-black text-center text-gray-500 py-3" colspan="9">暂无明细</td>
            </tr>
          </tbody>
        </table>

        <div class="section-title mt-3">扣补款明细</div>
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <thead>
            <tr class="header-row">
              <th class="border border-black px-1 py-1 font-semibold text-center">费用类型</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">扣款说明</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">金额</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, idx) in notice.deductionRows" :key="'d' + idx">
              <td class="border border-black px-1 py-1 wrap-break-word">{{ feeLabel(row.feeType) }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.description }}</td>
              <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(row.amount) }}</td>
            </tr>
            <tr class="summary-row">
              <td class="border border-black px-2 py-1.5 font-bold text-center" colspan="2">合计 ({{ notice.deductionRows.length }} 条)</td>
              <td class="border border-black px-2 py-1.5 text-right font-bold">金额：{{ fmtMoney(notice.deductionTotal) }}</td>
            </tr>
            <tr v-if="!notice.deductionRows.length">
              <td class="border border-black text-center text-gray-500 py-3" colspan="3">暂无扣补款</td>
            </tr>
          </tbody>
        </table>

        <div v-if="notice.otherFeeRows.length > 0" class="section-title mt-3">关联费用列表</div>
        <table v-if="notice.otherFeeRows.length > 0" class="w-full border-collapse table-fixed text-xs text-black">
          <thead>
            <tr class="header-row">
              <th class="border border-black px-1 py-1 font-semibold text-center">费用编号</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">费用类型</th>
              <th class="border border-black px-1 py-1 font-semibold text-right">金额</th>
              <th class="border border-black px-1 py-1 font-semibold text-center">备注</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(row, idx) in notice.otherFeeRows" :key="'of' + idx">
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.no }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ feeLabel(row.feeType) }}</td>
              <td class="border border-black px-1 py-1 text-right">{{ fmtMoney(row.amount) }}</td>
              <td class="border border-black px-1 py-1 wrap-break-word">{{ row.remark || '-' }}</td>
            </tr>
            <tr class="summary-row">
              <td class="border border-black px-2 py-1.5 font-bold text-center" colspan="3">合计 ({{ notice.otherFeeRows.length }} 条)</td>
              <td class="border border-black px-2 py-1.5 text-right font-bold">金额：{{ fmtMoney(notice.otherFeeTotal) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Tickets } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import purchaseOrderApi from '@/application/api/purchaseOrderApi';
import purchaseSettlementApi from '@/application/api/purchaseSettlementApi';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { PurchaseSettlementDto } from '@/application/model/dto/PurchaseSettlementDto';
import HtmlPrintUtil from '@/framework/util/UseHtmlPrint.ts';
import utils from '@/framework/util/Utils';
import BizDictionary from '@/application/dictionary/BizDictionary';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  settlement?: PurchaseSettlementDto | null;
}>();

const loading = ref(false);
const contract = ref<PurchaseOrderDto | null>(null);
const receiptItems = ref<MaterialBatchDto[]>([]);
const printRootRef = ref<HTMLElement | null>(null);

type NoticeBilling = { name: string; taxId: string; addressPhone: string; bankAccount: string };
type NoticeHeader = { buyerName: string; supplierName: string; invoiceRegisterNo: string };
type MainRow = {
  invoiceName: string;
  itemNo: string;
  colorNo: string;
  effectiveWidth: string;
  yarnCount: string;
  density: string;
  weight: string;
  composition: string;
  unit: string;
  invoiceQty: number;
  unitPriceWithTax: number;
  amountWithTax: number;
};
type ContractRow = {
  invoiceName: string;
  itemNo: string;
  colorNo: string;
  storageQty: number;
  storageUnitPrice: number;
  storageAmount: number;
  storageTime: string;
  contractNo: string;
  receivingFactory: string;
};
type DeductionRow = { feeType: string; description: string; amount: number };
type OtherFeeRow = { no: string; feeType: string; amount: number; remark: string };
type Notice = {
  currency?: string;
  header: NoticeHeader;
  billing: NoticeBilling;
  noticeRemark: string;
  mainRows: MainRow[];
  mainTotalQty: number;
  mainTotalAmount: number;
  contractRows: ContractRow[];
  contractTotalQty: number;
  contractTotalAmount: number;
  deductionRows: DeductionRow[];
  deductionTotal: number;
  otherFeeRows: OtherFeeRow[];
  otherFeeTotal: number;
};

const n = (v: unknown): number => (typeof v === 'number' && !Number.isNaN(v) ? v : 0);
const s = (v: unknown): string => (v == null ? '' : String(v));
const roundMoney = (v: number): number => Math.round(v * 100) / 100;

const materialSpec = (m?: Partial<MaterialDto>) => ({
  invoiceName: s(m?.invoiceName),
  itemNo: s(m?.supplierArticle ?? m?.internalArticle),
  colorNo: s(m?.color),
  effectiveWidth: s(m?.specification),
  yarnCount: s(m?.construction),
  density: s(m?.density),
  weight: m?.weight != null ? s(m?.weight) : '',
  composition: s(m?.composition),
  unit: s(m?.purchaseUnit ?? m?.baseUnit),
});

const buildNotice = (settlement: PurchaseSettlementDto, c: PurchaseOrderDto | null, items: MaterialBatchDto[]): Notice => {
  const company = c?.company;
  const buyerName = s(company?.name);
  const supplierName = s(settlement.supplier?.shortName);

  const billingName = s(company?.name);
  const taxId = s(company?.unifiedCode);
  const addressPhone = [company?.address, company?.phone].filter(Boolean).join(' ').trim();
  const bankAccount = [company?.bankName, company?.bankAccount].filter(Boolean).join(' ').trim();

  const mainMap = new Map<string, MainRow>();
  for (const it of items) {
    const spec = materialSpec(it.material);
    const qty = n(it.settledQty);
    const invoicePrice = n(it.invoiceUnitPrice);
    const totalAmt = n(it.settledAmount) + n(it.totalFeeAmount);
    const key = [spec.invoiceName, spec.itemNo, spec.colorNo, spec.effectiveWidth, spec.yarnCount, spec.density, spec.weight, spec.composition, spec.unit, invoicePrice].join('\u0001');
    const prev = mainMap.get(key);
    if (!prev) {
      mainMap.set(key, { ...spec, invoiceQty: qty, unitPriceWithTax: invoicePrice, amountWithTax: totalAmt });
    } else {
      prev.invoiceQty += qty;
      prev.amountWithTax += totalAmt;
    }
  }
  const mainRows = [...mainMap.values()];
  const mainTotalQty = mainRows.reduce((sum, r) => sum + n(r.invoiceQty), 0);
  const mainTotalAmount = mainRows.reduce((sum, r) => sum + roundMoney(n(r.amountWithTax)), 0);

  const contractNo = s(c?.no);
  const contractRows: ContractRow[] = items.map((it: MaterialBatchDto) => {
    const spec = materialSpec(it.material);
    const qty = n(it.settledQty ?? it.receiveQty);
    const invoicePrice = n(it.invoiceUnitPrice);
    const totalAmt = n(it.settledAmount) + n(it.totalFeeAmount);
    const batch = it.materialReceiptBatchDate ?? '';
    const storageTime = batch ? utils.formatter.date(batch, 'YYYY/M/D') : '';
    return {
      ...spec,
      storageQty: qty,
      storageUnitPrice: invoicePrice,
      storageAmount: totalAmt,
      storageTime,
      contractNo,
      receivingFactory: s(it.receiveFactory?.name ?? it.receiveFactory?.shortName),
    };
  });
  const contractTotalQty = contractRows.reduce((sum, r) => sum + n(r.storageQty), 0);
  const contractTotalAmount = contractRows.reduce((sum, r) => sum + roundMoney(n(r.storageAmount)), 0);

  const deductionRows: DeductionRow[] = items.flatMap(it =>
    (it.fees ?? []).map(f => ({
      feeType: s(f.feeType),
      description: s(f.remark),
      amount: n(f.amount),
    })),
  );
  const deductionTotal = deductionRows.reduce((sum, r) => sum + roundMoney(n(r.amount)), 0);

  const otherFeeRows: OtherFeeRow[] = (settlement.otherFees ?? []).map(f => ({
    no: s(f.no),
    feeType: s(f.feeType),
    amount: n(f.amount),
    remark: s(f.remark),
  }));
  const otherFeeTotal = otherFeeRows.reduce((sum, r) => sum + roundMoney(n(r.amount)), 0);

  return {
    currency: c?.currency,
    header: { buyerName, supplierName, invoiceRegisterNo: s(settlement.no) },
    billing: { name: billingName, taxId, addressPhone, bankAccount },
    noticeRemark: contractNo + (settlement.invoiceRemark ? '\n' + s(settlement.invoiceRemark) : ''),
    mainRows,
    mainTotalQty,
    mainTotalAmount,
    contractRows,
    contractTotalQty,
    contractTotalAmount,
    deductionRows,
    deductionTotal,
    otherFeeRows,
    otherFeeTotal,
  };
};

const notice = computed<Notice | null>(() => (props.settlement ? buildNotice(props.settlement, contract.value, receiptItems.value) : null));

watch(
  () => [props.settlement?.id, props.settlement?.purchaseOrderId, props.settlement?.version] as const,
  async ([settlementId, purchaseOrderId]) => {
    if (purchaseOrderId == null) {
      contract.value = null;
      receiptItems.value = [];
      return;
    }
    try {
      loading.value = true;
      const [c, items] = await Promise.all([purchaseOrderApi.getById(purchaseOrderId), settlementId ? purchaseSettlementApi.listBoundBatches(settlementId) : Promise.resolve([])]);
      contract.value = c;
      receiptItems.value = items;
    } catch {
      contract.value = null;
      receiptItems.value = [];
    } finally {
      loading.value = false;
    }
  },
  { immediate: true },
);

const fmtNum = (v: number) => utils.formatter.number(v, { digits: 2 });

const fmtMoney = (v: number) => utils.formatter.number(v, { digits: 2 });

const fmtInvoicePrice = (v: number) => {
  if (v == null || v === 0) return '-';
  return v.toFixed(2);
};

const feeLabel = (code: string) => SysDictionary.FeeType.findLabel(code) ?? code;

const handlePrint = async () => {
  const el = printRootRef.value;
  if (!el) return;
  const html = el.outerHTML;
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `开票通知单-${notice.value?.header.invoiceRegisterNo ?? ''}`,
    customStyles: `${MP_PRINT_BASE}${MP_PRINT_RULES}`,
    autoPrint: false,
    autoClose: true,
    margin: '5mm',
    orientation: 'portrait',
    useCurrentPageCss: false,
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
};

const MP_PRINT_BASE = `body{background:#fff}.print-content{background:#fff;box-shadow:none}`;

const MP_PRINT_RULES = `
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
.gap-2{gap:8px}
.flex{display:flex}
.flex-wrap{flex-wrap:wrap}
.items-baseline{align-items:baseline}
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
.overflow-auto {
  max-height: 70vh;
}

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
