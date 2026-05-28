<template>
  <div v-if="booking" class="shipment-booking-print-content">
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
              <td class="border border-black text-center text-lg font-bold py-3" colspan="6">订舱委托书</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">编号</td>
              <td class="border border-black px-2 py-1.5">{{ booking.no || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">打印日期</td>
              <td class="border border-black px-2 py-1.5">{{ printDate }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">创建日期</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(booking.createAt) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">出货账户</td>
              <td class="border border-black px-2 py-1.5">{{ booking.companyVo?.shortName || booking.companyVo?.name || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">出货类型</td>
              <td class="border border-black px-2 py-1.5">{{ businessModeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">货物类型</td>
              <td class="border border-black px-2 py-1.5">{{ goodTypeLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">起运港</td>
              <td class="border border-black px-2 py-1.5">{{ portOfLoadingLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">目的港</td>
              <td class="border border-black px-2 py-1.5">{{ portOfDestinationLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">计划入仓日期</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(booking.warehouseDate) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">计划交货日期</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(booking.deliveryDate) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">柜型</td>
              <td class="border border-black px-2 py-1.5">{{ booking.containerType || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">柜量</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ booking.containerQuantity || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">运输方式</td>
              <td class="border border-black px-2 py-1.5">{{ transportTypeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">发票号列表</td>
              <td class="border border-black px-2 py-1.5" colspan="3">{{ invoiceNosText }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">收货方类型</td>
              <td class="border border-black px-2 py-1.5">{{ consigneeTypeLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">{{ consigneeTargetLabel }}</td>
              <td class="border border-black px-2 py-1.5">{{ consigneeTargetName }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">收货人</td>
              <td class="border border-black px-2 py-1.5">{{ booking.consignee || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">收货人英文</td>
              <td class="border border-black px-2 py-1.5" colspan="3">{{ booking.consigneeEn || '-' }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">收货人地址</td>
              <td class="border border-black px-2 py-1.5">{{ booking.consigneeAddress || '-' }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50 align-top">通知方</td>
              <td class="border border-black px-2 py-1.5" colspan="5">
                <div class="whitespace-pre-wrap min-h-[40px]">{{ booking.notifier || '-' }}</div>
              </td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">实际装箱日期</td>
              <td class="border border-black px-2 py-1.5">{{ formatDate(booking.packingDate) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">费用分摊方式</td>
              <td class="border border-black px-2 py-1.5">{{ feeAllocationMethodLabel }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">预估数量</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalEstimatedQty) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">预估重量(KG)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalEstimatedWeight) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">预估体积(CBM)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalEstimatedVolume) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">实际数量</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalActualQty) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">实际重量(KG)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalActualWeight) }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50">实际体积(CBM)</td>
              <td class="border border-black px-2 py-1.5 text-right">{{ formatNumber(booking.totalActualVolume) }}</td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50">状态</td>
              <td class="border border-black px-2 py-1.5">{{ statusLabel }}</td>
              <td class="border border-black px-2 py-1.5 bg-gray-50"></td>
              <td class="border border-black px-2 py-1.5"></td>
              <td class="border border-black px-2 py-1.5 bg-gray-50"></td>
              <td class="border border-black px-2 py-1.5"></td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50 align-top">订舱说明</td>
              <td class="border border-black px-2 py-1.5" colspan="5">
                <div class="whitespace-pre-wrap min-h-[60px]">{{ booking.bookingInstruction || '-' }}</div>
              </td>
            </tr>
            <tr>
              <td class="border border-black px-2 py-1.5 bg-gray-50 align-top">备注</td>
              <td class="border border-black px-2 py-1.5" colspan="5">
                <div class="whitespace-pre-wrap min-h-[60px]">{{ booking.remark || '-' }}</div>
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
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';
import HtmlPrintUtil from '@/framework/util/UseHtmlPrint.ts';
import utils from '@/framework/util/Utils';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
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
.min-h-\\[40px\\]{min-height:40px}
.min-h-\\[60px\\]{min-height:60px}
@media print{.print-body{padding:0;width:100%;height:100%}*{-webkit-print-color-adjust:exact;print-color-adjust:exact}@page{size:A4 portrait;margin:10mm}}
`;

const props = defineProps<{
  booking?: ShipmentBookingDto;
}>();

const booking = toRef(props, 'booking');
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

const invoiceNosText = computed(() => {
  if (!booking.value?.invoiceNos?.length) return '-';
  return booking.value.invoiceNos.join(', ');
});

const businessModeLabel = computed(() => {
  if (!booking.value?.businessMode) return '-';
  return SysDictionary.BusinessMode.findLabel(booking.value.businessMode) || booking.value.businessMode;
});

const goodTypeLabel = computed(() => {
  if (!booking.value?.goodType) return '-';
  return SysDictionary.DeliveryType.findLabel(booking.value.goodType) || booking.value.goodType;
});

const portOfLoadingLabel = computed(() => {
  if (!booking.value?.portOfLoading) return '-';
  return BizDictionary.Port.findLabel(booking.value.portOfLoading) || booking.value.portOfLoading;
});

const portOfDestinationLabel = computed(() => {
  if (!booking.value?.portOfDestination) return '-';
  return BizDictionary.Port.findLabel(booking.value.portOfDestination) || booking.value.portOfDestination;
});

const transportTypeLabel = computed(() => {
  if (!booking.value?.transportType) return '-';
  return SysDictionary.TransportType.findLabel(booking.value.transportType) || booking.value.transportType;
});

const consigneeTypeLabel = computed(() => {
  if (!booking.value?.consigneeType) return '-';
  return SysDictionary.ConsigneeType.findLabel(booking.value.consigneeType) || booking.value.consigneeType;
});

const consigneeTargetLabel = computed(() => {
  if (booking.value?.consigneeType === 'CUSTOMER') return '收货客户';
  if (booking.value?.consigneeType === 'FACTORY') return '收货工厂';
  return '收货方';
});

const consigneeTargetName = computed(() => {
  if (booking.value?.consigneeType === 'CUSTOMER') {
    return booking.value.consigneeCustomerVo?.shortName || booking.value.consigneeCustomerVo?.name || '-';
  }
  if (booking.value?.consigneeType === 'FACTORY') {
    return booking.value.consigneeFactoryVo?.shortName || booking.value.consigneeFactoryVo?.name || '-';
  }
  return '-';
});

const feeAllocationMethodLabel = computed(() => {
  if (!booking.value?.feeAllocationMethod) return '-';
  return SysDictionary.FeeAllocationMethod.findLabel(booking.value.feeAllocationMethod) || booking.value.feeAllocationMethod;
});

const statusLabel = computed(() => {
  if (!booking.value?.status) return '-';
  return SysDictionary.ShipmentBookingStatus.findLabel(booking.value.status) || booking.value.status;
});

const handlePrint = async () => {
  const el = printRootRef.value;
  if (!el) return;
  const html = el.outerHTML;
  const res = await HtmlPrintUtil.printHtml(html, {
    title: `订舱委托书-${booking.value?.no ?? ''}`,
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
.shipment-booking-print-content {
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

.min-h-\[40px\] {
  min-height: 40px;
}

.min-h-\[60px\] {
  min-height: 60px;
}

@media print {
  .shipment-booking-print-content {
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
