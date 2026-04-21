<template>
  <div v-if="booking" class="delivery-booking-print-content">
    <div ref="printRootRef" class="print-content">
      <div class="print-body">
        <table class="w-full border-collapse text-xs text-black">
          <tbody>
            <tr>
              <td class="border border-black text-center text-lg font-bold py-3" colspan="12">订仓委托</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">发票号</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ invoiceNosText }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">客户组</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ booking.customer?.groupName || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">业务员</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ booking.customer?.salesman || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">订舱编号</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ booking.no || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">日期</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ formatDate(booking.createAt) }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">打印日期</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ printDate }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50 align-top w-label-xs" rowspan="2">品名</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">中文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ firstRequest?.shipper || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 align-top w-label-xs" rowspan="2">收货人</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">中文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ firstRequest?.consignee || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 align-top w-label-xs" rowspan="2">目的港</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">中文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ portOfDestinationLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">外文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ firstRequest?.shipper || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">外文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ firstRequest?.consignee || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">外文</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ portOfDestinationLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">发货人(SHIPPER)</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ firstRequest?.shipper || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">收货人(CONSIGNEE)</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ firstRequest?.consignee || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50 w-label-xs">通知人(NOTIFY)</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ firstRequest?.notifier || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">件数</td>
              <td class="border border-black px-1 py-1 text-right" colspan="2">{{ booking.totalCarton || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">要求到仓日期</td>
              <td class="border border-black px-1 py-1" colspan="2">{{ formatDate(booking.cargoReadyAt) }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">是否分票报关</td>
              <td class="border border-black px-1 py-1" colspan="2">-</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">总箱数</td>
              <td class="border border-black px-1 py-1 text-right" colspan="2">{{ booking.totalContainerQuantity || '-' }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">是否合票出单</td>
              <td class="border border-black px-1 py-1" colspan="6">-</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">毛重</td>
              <td class="border border-black px-1 py-1 text-right" colspan="10">{{ formatNumber(booking.totalGrossWeight) }} KG</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">体积</td>
              <td class="border border-black px-1 py-1 text-right" colspan="10">{{ formatNumber(booking.totalVolume) }} CBM</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">运输方式</td>
              <td class="border border-black px-1 py-1" colspan="3">{{ transportTypeLabel }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">价格条款</td>
              <td class="border border-black px-1 py-1" colspan="5">-</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">箱型箱量</td>
              <td class="border border-black px-1 py-1" colspan="4">{{ containerTypeText }}</td>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">装箱时间</td>
              <td class="border border-black px-1 py-1" colspan="4">{{ formatDate(booking.shippedAt) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-1 py-1 bg-gray-50" colspan="2">订舱联系人</td>
              <td class="border border-black px-1 py-1" colspan="10">-</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, ref, toRef } from 'vue';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import HtmlPrintUtil from '@/framework/util/UseHtmlPrint.ts';
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import Notifier from '@/framework/util/Notifier';

const PRINT_STYLES = `
.print-content{padding:0;background:transparent;box-shadow:none;border-radius:0}
.print-body{padding:10mm;width:190mm;box-sizing:border-box;margin:0 auto;height:257mm}
table{width:100%;border-collapse:collapse;font-size:14px;color:#000;height:100%}
td{border:1px solid #000;padding:10px 8px;vertical-align:middle}
.bg-gray-50{background-color:#f9fafb}
.text-center{text-align:center}
.text-right{text-align:right}
.font-bold{font-weight:700}
.text-lg{font-size:18px}
.py-3{padding-top:16px;padding-bottom:16px}
.py-1{padding-top:10px;padding-bottom:10px}
.px-1{padding-left:8px;padding-right:8px}
.align-top{vertical-align:top}
.w-label-sm{width:5em}
.w-label-xs{width:3em}
@media print{.print-body{padding:0;width:100%;height:100%}*{-webkit-print-color-adjust:exact;print-color-adjust:exact}@page{size:A4 portrait;margin:10mm}}
`;

const props = defineProps<{
  booking?: DeliveryBookingDto;
  requests?: DeliveryRequestDto[];
}>();

const booking = toRef(props, 'booking');
const requests = toRef(props, 'requests');
const printRootRef = ref<HTMLElement | null>(null);

const firstRequest = computed(() => {
  return requests.value?.[0];
});

const printDate = computed(() => {
  return utils.formatter.date(new Date().toISOString());
});

const formatDate = (date?: string | Date) => {
  if (!date) return '-';
  if (typeof date === 'string') {
    return utils.formatter.date(date);
  }
  return utils.formatter.date(date.toISOString());
};

const formatNumber = (value?: number) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const invoiceNosText = computed(() => {
  if (!booking.value?.invoiceNos?.length) return '-';
  return booking.value.invoiceNos.join(' / ');
});

const transportTypeLabel = computed(() => {
  if (!firstRequest.value?.transportType) return '-';
  return SysDictionary.TransportType.findLabel(firstRequest.value.transportType) || firstRequest.value.transportType;
});

const portOfDestinationLabel = computed(() => {
  if (!firstRequest.value?.portOfDestination) return '-';
  return bizDictionary.Port.findLabel(firstRequest.value.portOfDestination) || firstRequest.value.portOfDestination;
});

const containerTypeText = computed(() => {
  if (!firstRequest.value) return '-';
  const type = firstRequest.value.containerType || '-';
  const qty = firstRequest.value.containerQuantity || '-';
  return `${type} × ${qty}`;
});

const handlePrint = async () => {
  const el = printRootRef.value;
  if (!el) return;
  const html = el.outerHTML;
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `订舱委托-${booking.value?.no ?? ''}`,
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
.delivery-booking-print-content {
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

.px-1 {
  padding-left: 8px;
  padding-right: 8px;
}

.py-1 {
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

.w-label-xs {
  width: 3em;
}

.align-top {
  vertical-align: top;
}

@media print {
  .delivery-booking-print-content {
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
