<template>
  <div v-if="request" class="delivery-request-print-content">
    <div ref="printRootRef" class="print-content">
      <div class="print-body">
        <table class="w-full border-collapse table-fixed text-xs text-black">
          <colgroup>
            <col class="w-[7em]" />
            <col />
            <col class="w-[7em]" />
            <col />
            <col class="w-[7em]" />
            <col />
          </colgroup>
          <tbody>
            <tr>
              <td class="border border-black text-center text-lg font-bold py-3" colspan="6">出运委托</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">编号</td>
              <td class="border border-black px-2 py-1.5">{{ request.no || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">打印日期</td>
              <td class="border border-black px-2 py-1.5">{{ printDate }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">创建日</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(request.createAt) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">运输方式</td>
              <td class="border border-black px-2 py-1.5">{{ transportTypeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">报关模式</td>
              <td class="border border-black px-2 py-1.5">{{ tradeModeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">货物类型</td>
              <td class="border border-black px-2 py-1.5">{{ deliveryTypeLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">起运地</td>
              <td class="border border-black px-2 py-1.5" colspan="5">{{ portOfLoadingLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">装货时间</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(request.shipDate) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">装货联系人</td>
              <td class="border border-black px-2 py-1.5">{{ request.loadingContact || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">联系电话</td>
              <td class="border border-black px-2 py-1.5">-</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">目的地</td>
              <td class="border border-black px-2 py-1.5" colspan="5">{{ portOfDestinationLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">到货时间</td>
              <td class="border border-black px-2 py-1.5">-</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">到货联系人</td>
              <td class="border border-black px-2 py-1.5">-</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">联系电话</td>
              <td class="border border-black px-2 py-1.5">-</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">发货人</td>
              <td class="border border-black px-2 py-1.5">{{ request.shipper || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">收货人</td>
              <td class="border border-black px-2 py-1.5">{{ request.consignee || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">通知人</td>
              <td class="border border-black px-2 py-1.5">{{ request.notifier || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">体积(CBM)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(request.totalVolume) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">重量(KG)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(request.totalGrossWeight) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">货值</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatMoney(request.totalValue) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">总纸箱数</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ request.totalCarton || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">订舱箱型</td>
              <td class="border border-black px-2 py-1.5">{{ containerModeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">集装箱数量</td>
              <td class="border border-black px-2 py-1.5">{{ request.containerQuantity || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">集装箱规格</td>
              <td class="border border-black px-2 py-1.5" colspan="5">{{ request.containerType || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">装箱方式</td>
              <td class="border border-black px-2 py-1.5">{{ request.packingDescription || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">装箱顺序</td>
              <td class="border border-black px-2 py-1.5">{{ request.packingSequence || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">预排箱号</td>
              <td class="border border-black px-2 py-1.5">{{ request.prePackingNo || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">实际箱号</td>
              <td class="border border-black px-2 py-1.5" colspan="5">{{ request.actualPackingNo || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">客户</td>
              <td class="border border-black px-2 py-1.5">{{ request.customerVo?.shortName || request.customerVo?.name || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">卖方</td>
              <td class="border border-black px-2 py-1.5" colspan="3">{{ request.seller?.name || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">发票号</td>
              <td class="border border-black px-2 py-1.5" colspan="5">{{ request.invoiceNo || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50 align-top">备注</td>
              <td class="border border-black px-2 py-1.5" colspan="5">
                <div class="whitespace-pre-wrap min-h-[60px]">{{ request.remark || '-' }}</div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, ref, toRef } from 'vue';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import HtmlPrintUtil from '@/framework/util/UseHtmlPrint.ts';
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import Notifier from '@/framework/util/Notifier';

const PRINT_STYLES = `
.print-content{padding:0;background:transparent;box-shadow:none;border-radius:0}
.print-body{padding:10mm;width:190mm;box-sizing:border-box;margin:0 auto;height:257mm}
table{width:100%;border-collapse:collapse;font-size:14px;color:#000;table-layout:fixed;height:100%}
col.w-\\[7em\\]{width:7em}
td{border:1px solid #000;padding:10px 8px;vertical-align:middle}
.bg-gray-50{background-color:#f9fafb}
.text-center{text-align:center}
.text-right{text-align:right}
.font-bold{font-weight:700}
.text-lg{font-size:18px}
.py-3{padding-top:16px;padding-bottom:16px}
.py-1\\.5{padding-top:10px;padding-bottom:10px}
.px-2{padding-left:8px;padding-right:8px}
.align-top{vertical-align:top}
.whitespace-pre-wrap{white-space:pre-wrap}
.min-h-\\[60px\\]{min-height:60px}
@media print{.print-body{padding:0;width:100%;height:100%}*{-webkit-print-color-adjust:exact;print-color-adjust:exact}@page{size:A4 portrait;margin:10mm}}
`;

const props = defineProps<{
  request?: DeliveryRequestDto;
}>();

const request = toRef(props, 'request');
const printRootRef = ref<HTMLElement | null>(null);

const printDate = computed(() => {
  return utils.formatter.date(new Date().toISOString());
});

const formatDate = (date?: string) => {
  if (!date) return '-';
  return utils.formatter.date(date);
};

const formatNumber = (value?: number) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const formatMoney = (value?: number) => {
  if (value == null) return '-';
  return utils.formatter.money(value);
};

const deliveryTypeLabel = computed(() => {
  if (!request.value?.deliveryType) return '-';
  return SysDictionary.DeliveryType.findLabel(request.value.deliveryType) || request.value.deliveryType;
});

const tradeModeLabel = computed(() => {
  if (!request.value?.tradeMode) return '-';
  return SysDictionary.DeliveryTradeMode.findLabel(request.value.tradeMode) || request.value.tradeMode;
});

const transportTypeLabel = computed(() => {
  if (!request.value?.transportType) return '-';
  return SysDictionary.TransportType.findLabel(request.value.transportType) || request.value.transportType;
});

const containerModeLabel = computed(() => {
  if (!request.value?.containerMode) return '-';
  return request.value.containerMode === 'LCL' ? '拼箱' : request.value.containerMode === 'FCL' ? '整箱' : request.value.containerMode;
});

const portOfLoadingLabel = computed(() => {
  if (!request.value?.portOfLoading) return '-';
  return bizDictionary.Port.findLabel(request.value.portOfLoading) || request.value.portOfLoading;
});

const portOfDestinationLabel = computed(() => {
  if (!request.value?.portOfDestination) return '-';
  return bizDictionary.Port.findLabel(request.value.portOfDestination) || request.value.portOfDestination;
});

const handlePrint = async () => {
  const el = printRootRef.value;
  if (!el) return;
  const html = el.outerHTML;
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `出运委托-${request.value?.no ?? ''}`,
    customStyles: PRINT_STYLES,
    autoPrint: false,
    autoClose: true,
    margin: '10mm',
    orientation: 'portrait',
    useCurrentPageCss: false,
  });
  if (!res.success && res.message) Notifier.messageError(res.message);
};

defineExpose({
  handlePrint,
});
</script>

<style scoped>
.delivery-request-print-content {
  position: absolute;
  left: -9999px;
  top: -9999px;
  visibility: hidden;
}

.print-content {
  width: 190mm;
  background: white;
  padding: 10mm;
  box-sizing: border-box;
  margin: 0 auto;
}

.print-body {
  width: 100%;
  height: 257mm;
}

.w-full {
  width: 100%;
}

.border-collapse {
  border-collapse: collapse;
}

.table-fixed {
  table-layout: fixed;
}

.text-xs {
  font-size: 14px;
}

.text-lg {
  font-size: 18px;
}

.text-black {
  color: #000;
}

.font-bold {
  font-weight: 700;
}

.text-center {
  text-align: center;
}

.text-right {
  text-align: right;
}

.px-2 {
  padding-left: 8px;
  padding-right: 8px;
}

.py-1\.5 {
  padding-top: 10px;
  padding-bottom: 10px;
}

.py-3 {
  padding-top: 16px;
  padding-bottom: 16px;
}

.border {
  border: 1px solid #000;
}

.border-black {
  border-color: #000;
}

.bg-gray-50 {
  background-color: #f9fafb;
}

.w-\[7em\] {
  width: 7em;
}

.align-top {
  vertical-align: top;
}

.whitespace-pre-wrap {
  white-space: pre-wrap;
}

.min-h-\[60px\] {
  min-height: 60px;
}

@media print {
  .delivery-request-print-content {
    position: static;
    left: auto;
    top: auto;
    visibility: visible;
  }

  .print-content {
    width: 100%;
    padding: 0;
  }

  .print-body {
    padding: 0;
    width: 100%;
    height: 100%;
  }

  table {
    page-break-inside: avoid;
  }

  .bg-gray-50 {
    background-color: #f9fafb !important;
    -webkit-print-color-adjust: exact;
    print-color-adjust: exact;
  }

  @page {
    size: A4 portrait;
    margin: 10mm;
  }
}
</style>
