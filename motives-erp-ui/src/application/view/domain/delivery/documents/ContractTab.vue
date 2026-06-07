<template>
  <div class="contract-tab">
    <div class="contract-header">
      <h2 class="contract-title">销售合同</h2>
      <h3 class="contract-title-en">SALES CONTRACT</h3>
      <div class="contract-no">
        <span class="label">合同编号：</span>
        <span class="value">{{ declaration?.contractNo || '-' }}</span>
      </div>
    </div>

    <table class="contract-table">
      <colgroup>
        <col class="col-label" />
        <col class="col-value" />
        <col class="col-label" />
        <col class="col-value" />
      </colgroup>

      <tbody>
        <tr class="section-header">
          <td colspan="4">合同信息 CONTRACT INFORMATION</td>
        </tr>
        <tr>
          <td class="label">合同编号</td>
          <td class="value">{{ declaration?.contractNo || '-' }}</td>
          <td class="label">签订日期</td>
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
        <tr>
          <td class="label">联系人</td>
          <td class="value">{{ exportOrder?.seller?.contactPerson || '-' }}</td>
          <td class="label">联系电话</td>
          <td class="value">{{ exportOrder?.seller?.phone || '-' }}</td>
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
        <tr>
          <td class="label">联系人</td>
          <td class="value">{{ (buyerInfo as any)?.contactPerson || '-' }}</td>
          <td class="label">联系电话</td>
          <td class="value">{{ (buyerInfo as any)?.phone || '-' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">运输条款 TRANSPORT TERMS</td>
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
        <tr>
          <td class="label">装运期限</td>
          <td class="value">{{ formatDate(exportOrder?.exportDate) }}</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>
      </tbody>
    </table>

    <div v-if="declaration?.items?.length" class="contract-items">
      <h3 class="items-title">货物明细 GOODS DETAILS</h3>
      <table class="items-table">
        <thead>
          <tr>
            <th class="w-8">序号</th>
            <th>商品名称 Description</th>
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
              <div v-if="item.goodsSpec" class="goods-spec">{{ item.goodsSpec }}</div>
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
            <td colspan="6" class="text-right label">合同总金额 CONTRACT TOTAL:</td>
            <td class="text-right value">{{ formatMoney(totalValue) }} USD</td>
          </tr>
        </tfoot>
      </table>
    </div>

    <table class="contract-table">
      <tbody>
        <tr class="section-header">
          <td colspan="4">付款条款 PAYMENT TERMS</td>
        </tr>
        <tr>
          <td class="label">付款方式</td>
          <td class="value" colspan="3">{{ paymentMethodLabel }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">包装条款 PACKING TERMS</td>
        </tr>
        <tr>
          <td class="label">包装方式</td>
          <td class="value">{{ packageTypeLabel }}</td>
          <td class="label">总箱数</td>
          <td class="value text-right">{{ declaration?.packageCount || exportOrder?.totalCarton || '-' }} CTNS</td>
        </tr>
        <tr>
          <td class="label">总毛重</td>
          <td class="value text-right">{{ formatWeight(declaration?.grossWeight || exportOrder?.totalGrossWeight) }} KGS</td>
          <td class="label">总净重</td>
          <td class="value text-right">{{ formatWeight(declaration?.netWeight || exportOrder?.totalNetWeight) }} KGS</td>
        </tr>
        <tr>
          <td class="label">总体积</td>
          <td class="value text-right">{{ formatVolume(exportOrder?.totalVolume) }} CBM</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>

        <tr class="section-header">
          <td colspan="4">质量条款 QUALITY TERMS</td>
        </tr>
        <tr>
          <td class="label">质量标准</td>
          <td class="value" colspan="3">按卖方提供的样品及规格为准</td>
        </tr>
        <tr>
          <td class="label">检验条款</td>
          <td class="value" colspan="3">买方有权在货物到达目的港后对货物进行检验</td>
        </tr>

        <tr class="section-header">
          <td colspan="4">其他条款 OTHER TERMS</td>
        </tr>
        <tr>
          <td class="label">索赔条款</td>
          <td class="value" colspan="3">如有质量问题，买方应在货物到达目的港后30天内提出索赔</td>
        </tr>
        <tr>
          <td class="label">不可抗力</td>
          <td class="value" colspan="3">因不可抗力导致不能履行合同，双方均不承担责任</td>
        </tr>
        <tr>
          <td class="label">备注</td>
          <td class="value" colspan="3">{{ exportOrder?.remark || '-' }}</td>
        </tr>
      </tbody>
    </table>

    <div class="contract-footer">
      <div class="signature-section">
        <div class="party-info">
          <div class="party-name">卖方 Seller:</div>
          <div class="party-company">{{ exportOrder?.seller?.shortName || exportOrder?.seller?.name || '-' }}</div>
        </div>
        <div class="signature-area">
          <div class="signature-label">签字 Signature:</div>
          <div class="signature-line"></div>
        </div>
        <div class="date-area">
          <div class="date-label">日期 Date:</div>
          <div class="date-value">{{ formatDate(exportOrder?.exportDate) }}</div>
        </div>
      </div>

      <div class="signature-section">
        <div class="party-info">
          <div class="party-name">买方 Buyer:</div>
          <div class="party-company">{{ buyerInfo?.shortName || buyerInfo?.name || '-' }}</div>
        </div>
        <div class="signature-area">
          <div class="signature-label">签字 Signature:</div>
          <div class="signature-line"></div>
        </div>
        <div class="date-area">
          <div class="date-label">日期 Date:</div>
          <div class="date-value">{{ formatDate(exportOrder?.exportDate) }}</div>
        </div>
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

const paymentMethodLabel = computed(() => {
  if (!props.exportOrder?.bulkShipmentOrderVo?.paymentMethod) return '-';
  return props.exportOrder.bulkShipmentOrderVo.paymentMethod;
});

const packageTypeLabel = computed(() => {
  if (!props.declaration?.packageType) return '-';
  return props.declaration.packageType;
});

const totalValue = computed(() => {
  if (props.declaration?.items?.length) {
    return props.declaration.items.reduce((sum, item) => sum + (item.declareTotalPrice || 0), 0);
  }
  return props.exportOrder?.totalValue || 0;
});
</script>

<style scoped>
.contract-tab {
  font-size: 14px;
  color: #333;
  max-width: 800px;
  margin: 0 auto;
}

.contract-header {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #333;
}

.contract-title {
  font-size: 18px;
  font-weight: bold;
  margin: 0 0 8px 0;
}

.contract-title-en {
  font-size: 14px;
  font-weight: normal;
  margin: 0 0 12px 0;
  color: #666;
}

.contract-no {
  font-size: 14px;
}

.contract-no .label {
  color: #666;
}

.contract-no .value {
  font-weight: 500;
}

.contract-table {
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

.contract-table td {
  border: 1px solid #333;
  padding: 8px 12px;
  vertical-align: middle;
}

.contract-table .label {
  background-color: #f5f5f5;
  font-weight: 500;
  text-align: left;
  color: #333;
  font-size: 13px;
}

.contract-table .value {
  background-color: #fff;
}

.contract-table .text-right {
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

.contract-items {
  margin-bottom: 16px;
}

.items-title {
  font-size: 14px;
  font-weight: bold;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #333;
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
  font-size: 12px;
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

.goods-spec {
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

.contract-footer {
  margin-top: 40px;
  display: flex;
  justify-content: space-between;
  gap: 40px;
}

.signature-section {
  width: 340px;
}

.party-info {
  margin-bottom: 24px;
}

.party-name {
  font-weight: bold;
  font-size: 14px;
  margin-bottom: 8px;
}

.party-company {
  font-size: 13px;
  color: #666;
}

.signature-area {
  margin-bottom: 16px;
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
  margin-bottom: 8px;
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
