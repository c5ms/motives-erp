<template>
  <div class="invoice-tab">
    <div class="invoice-header">
      <h2 class="invoice-title">商业发票</h2>
      <h3 class="invoice-title-en">COMMERCIAL INVOICE</h3>
    </div>

    <table class="invoice-table">
      <colgroup>
        <col class="col-label" />
        <col class="col-value" />
        <col class="col-label" />
        <col class="col-value" />
      </colgroup>

      <tbody>
        <tr class="section-header">
          <td colspan="4">发票信息</td>
        </tr>
        <tr>
          <td class="label">发票编号</td>
          <td class="value">{{ exportOrder?.invoiceNo || '-' }}</td>
          <td class="label">发票日期</td>
          <td class="value">{{ formatDate(exportOrder?.exportDate) }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">卖方信息 SELLER</td>
        </tr>
        <tr>
          <td class="label">卖方名称</td>
          <td class="value" colspan="3">{{ exportOrder?.seller?.shortName || exportOrder?.seller?.name || '-' }}</td>
        </tr>
        <tr>
          <td class="label">卖方地址</td>
          <td class="value" colspan="3">{{ exportOrder?.seller?.address || '-' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">买方信息 BUYER</td>
        </tr>
        <tr>
          <td class="label">买方名称</td>
          <td class="value" colspan="3">{{ buyerInfo?.shortName || buyerInfo?.name || '-' }}</td>
        </tr>
        <tr>
          <td class="label">买方地址</td>
          <td class="value" colspan="3">{{ buyerInfo?.address || '-' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">运输信息 TRANSPORT DETAILS</td>
        </tr>
        <tr>
          <td class="label">起运港</td>
          <td class="value">{{ portOfLoadingLabel }}</td>
          <td class="label">目的港</td>
          <td class="value">{{ portOfDestinationLabel }}</td>
        </tr>
        <tr>
          <td class="label">运输方式</td>
          <td class="value">{{ transportTypeLabel }}</td>
          <td class="label">价格条款</td>
          <td class="value">{{ incotermsLabel }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">货物明细 GOODS DESCRIPTION</td>
        </tr>
      </tbody>
    </table>

    <div v-if="declaration?.items?.length" class="invoice-items">
      <table class="items-table">
        <thead>
          <tr>
            <th class="w-8">序号</th>
            <th>商品描述 Description</th>
            <th class="w-16">HS编码</th>
            <th class="w-16">数量 Quantity</th>
            <th class="w-12">单位 Unit</th>
            <th class="w-20">单价 Unit Price</th>
            <th class="w-24">总价 Total Price</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(item, index) in declaration.items" :key="item.id">
            <td class="text-center">{{ index + 1 }}</td>
            <td>
              <div class="goods-name">{{ item.goodsName || '-' }}</div>
              <div v-if="item.goodsNameEn" class="goods-name-en">{{ item.goodsNameEn }}</div>
            </td>
            <td class="text-center">{{ item.hsCode || '-' }}</td>
            <td class="text-right">{{ formatNumber(item.declareQty) }}</td>
            <td class="text-center">{{ item.declareUnit || '-' }}</td>
            <td class="text-right">{{ formatMoney(item.declarePrice) }} {{ item.currency || 'USD' }}</td>
            <td class="text-right">{{ formatMoney(item.declareTotalPrice) }} {{ item.currency || 'USD' }}</td>
          </tr>
        </tbody>
        <tfoot>
          <tr class="total-row">
            <td colspan="6" class="text-right label">总计 TOTAL:</td>
            <td class="text-right value">{{ formatMoney(totalValue) }} USD</td>
          </tr>
        </tfoot>
      </table>
    </div>

    <table class="invoice-table">
      <tbody>
        <tr class="section-header">
          <td colspan="4">包装信息 PACKING</td>
        </tr>
        <tr>
          <td class="label">总件数</td>
          <td class="value text-right">{{ declaration?.packageCount || exportOrder?.totalCarton || '-' }} 件</td>
          <td class="label">总毛重</td>
          <td class="value text-right">{{ formatWeight(declaration?.grossWeight || exportOrder?.totalGrossWeight) }} KGS</td>
        </tr>
        <tr>
          <td class="label">总净重</td>
          <td class="value text-right">{{ formatWeight(declaration?.netWeight || exportOrder?.totalNetWeight) }} KGS</td>
          <td class="label">总体积</td>
          <td class="value text-right">{{ formatVolume(exportOrder?.totalVolume) }} CBM</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">备注 REMARKS</td>
        </tr>
        <tr>
          <td class="label">备注</td>
          <td class="value" colspan="3">{{ exportOrder?.remark || '-' }}</td>
        </tr>
      </tbody>
    </table>

    <div class="invoice-footer">
      <div class="signature-area">
        <div class="signature-label">卖方签字 Seller's Signature:</div>
        <div class="signature-line"></div>
      </div>
      <div class="date-area">
        <div class="date-label">日期 Date:</div>
        <div class="date-value">{{ formatDate(exportOrder?.exportDate) }}</div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { ExportDeclaration } from '@/application/model/dto/ExportDeclaration';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';

const props = defineProps<{
  exportOrder?: ExportOrderDto;
  declaration?: ExportDeclaration;
}>();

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

const formatWeight = (value?: number) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 3 });
};

const formatVolume = (value?: number) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 3 });
};

const portOfLoadingLabel = computed(() => {
  if (!props.exportOrder?.portOfLoading) return '-';
  return BizDictionary.Port.findLabel(props.exportOrder.portOfLoading) || props.exportOrder.portOfLoading;
});

const portOfDestinationLabel = computed(() => {
  if (!props.exportOrder?.portOfDestination) return '-';
  return BizDictionary.Port.findLabel(props.exportOrder.portOfDestination) || props.exportOrder.portOfDestination;
});

const transportTypeLabel = computed(() => {
  if (!props.exportOrder?.bulkShipmentOrderVo?.transportType) return '-';
  return SysDictionary.TransportType.findLabel(props.exportOrder.bulkShipmentOrderVo.transportType) || props.exportOrder.bulkShipmentOrderVo.transportType;
});

const incotermsLabel = computed(() => {
  if (!props.exportOrder?.incoterms) return '-';
  return SysDictionary.Incoterms.findLabel(props.exportOrder.incoterms) || props.exportOrder.incoterms;
});

const buyerInfo = computed(() => {
  if (!props.exportOrder) return null;
  if (props.exportOrder.buyerType === 'COMPANY') return props.exportOrder.buyerCompanyVo;
  if (props.exportOrder.buyerType === 'CUSTOMER') return props.exportOrder.buyerCustomerVo;
  if (props.exportOrder.buyerType === 'FACTORY') return props.exportOrder.buyerFactoryVo;
  return null;
});

const totalValue = computed(() => {
  if (props.declaration?.items?.length) {
    return props.declaration.items.reduce((sum, item) => sum + (item.declareTotalPrice || 0), 0);
  }
  return props.exportOrder?.totalValue || 0;
});
</script>

<style scoped>
.invoice-tab {
  font-size: 14px;
  color: #333;
  max-width: 800px;
  margin: 0 auto;
}

.invoice-header {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #333;
}

.invoice-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 8px 0;
}

.invoice-title-en {
  font-size: 14px;
  font-weight: normal;
  margin: 0;
  color: #666;
}

.invoice-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
  margin-bottom: 16px;
}

.col-label {
  width: 15%;
}

.col-value {
  width: 35%;
}

.invoice-table td {
  border: 1px solid #333;
  padding: 8px 12px;
  vertical-align: middle;
}

.invoice-table .label {
  background-color: #f5f5f5;
  font-weight: 500;
  text-align: left;
  color: #333;
  font-size: 13px;
}

.invoice-table .value {
  background-color: #fff;
}

.invoice-table .text-right {
  text-align: right;
}

.section-header {
  background-color: #e8e8e8;
}

.section-header td {
  font-weight: bold;
  text-align: center;
  padding: 10px 12px;
  border-bottom: 2px solid #333;
}

.invoice-items {
  margin-bottom: 16px;
}

.items-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
}

.items-table th,
.items-table td {
  border: 1px solid #333;
  padding: 8px 10px;
}

.items-table th {
  background-color: #f5f5f5;
  font-weight: 500;
  text-align: center;
  font-size: 13px;
}

.items-table td {
  vertical-align: middle;
}

.items-table .text-center {
  text-align: center;
}

.items-table .text-right {
  text-align: right;
}

.goods-name {
  font-weight: 500;
}

.goods-name-en {
  font-size: 12px;
  color: #666;
  margin-top: 4px;
}

.total-row {
  background-color: #f9f9f9;
}

.total-row .label {
  font-weight: bold;
  padding-right: 16px;
}

.total-row .value {
  font-weight: bold;
}

.invoice-footer {
  margin-top: 40px;
  display: flex;
  justify-content: space-between;
}

.signature-area {
  width: 300px;
}

.signature-label {
  font-size: 13px;
  color: #666;
  margin-bottom: 40px;
}

.signature-line {
  border-bottom: 1px solid #333;
  height: 1px;
}

.date-area {
  width: 200px;
}

.date-label {
  font-size: 13px;
  color: #666;
  margin-bottom: 8px;
}

.date-value {
  font-weight: 500;
}
</style>
