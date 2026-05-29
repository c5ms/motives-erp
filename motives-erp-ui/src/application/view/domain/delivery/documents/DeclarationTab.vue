<template>
  <div class="declaration-tab">
    <div class="declaration-header">
      <h2 class="declaration-title">中华人民共和国海关出口货物报关单</h2>
      <div class="declaration-no">
        <span class="label">海关编号：</span>
        <span class="value">{{ declaration?.customsNo || '-' }}</span>
      </div>
    </div>

    <table class="declaration-table">
      <colgroup>
        <col class="col-label" />
        <col class="col-value" />
        <col class="col-label" />
        <col class="col-value" />
        <col class="col-label" />
        <col class="col-value" />
      </colgroup>

      <tbody>
        <tr class="section-header">
          <td colspan="6">基本信息</td>
        </tr>
        <tr>
          <td class="label">预录入编号</td>
          <td class="value">{{ declaration?.preEntryNo || '-' }}</td>
          <td class="label">海关编号</td>
          <td class="value">{{ declaration?.customsNo || '-' }}</td>
          <td class="label">申报日期</td>
          <td class="value">{{ formatDate(declaration?.declareDate) }}</td>
        </tr>
        <tr>
          <td class="label">出口日期</td>
          <td class="value">{{ formatDate(declaration?.exportDate) }}</td>
          <td class="label">申报单位</td>
          <td class="value">{{ declaration?.declareUnit || '-' }}</td>
          <td class="label">报关员</td>
          <td class="value">{{ declaration?.customsStaff || '-' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="6">收发货信息</td>
        </tr>
        <tr>
          <td class="label">境内发货人</td>
          <td class="value">{{ declaration?.domesticSender || '-' }}</td>
          <td class="label">境内发货人编码</td>
          <td class="value">{{ declaration?.domesticSenderCode || '-' }}</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>
        <tr>
          <td class="label">境外收货人</td>
          <td class="value">{{ declaration?.overseasReceiver || '-' }}</td>
          <td class="label">境外收货人编码</td>
          <td class="value">{{ declaration?.overseasReceiverCode || '-' }}</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>
        <tr>
          <td class="label">生产销售单位</td>
          <td class="value">{{ declaration?.productionUnit || '-' }}</td>
          <td class="label">生产销售单位编码</td>
          <td class="value">{{ declaration?.productionUnitCode || '-' }}</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>

        <tr class="section-header">
          <td colspan="6">运输信息</td>
        </tr>
        <tr>
          <td class="label">运输方式</td>
          <td class="value">{{ transportModeLabel }}</td>
          <td class="label">运输工具名称</td>
          <td class="value">{{ declaration?.transportTool || '-' }}</td>
          <td class="label">提运单号</td>
          <td class="value">{{ declaration?.billNo || '-' }}</td>
        </tr>
        <tr>
          <td class="label">启运港</td>
          <td class="value">{{ portOfLoadingLabel }}</td>
          <td class="label">离境口岸</td>
          <td class="value">{{ exitPortLabel }}</td>
          <td class="label">出境关别</td>
          <td class="value">{{ exitCustomsLabel }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="6">贸易信息</td>
        </tr>
        <tr>
          <td class="label">监管方式</td>
          <td class="value">{{ superviseModeLabel }}</td>
          <td class="label">征免性质</td>
          <td class="value">{{ exemptionNatureLabel }}</td>
          <td class="label">许可证号</td>
          <td class="value">{{ declaration?.licenseNo || '-' }}</td>
        </tr>
        <tr>
          <td class="label">贸易国别</td>
          <td class="value">{{ tradeCountryLabel }}</td>
          <td class="label">运抵国别</td>
          <td class="value">{{ arrivalCountryLabel }}</td>
          <td class="label">指运港</td>
          <td class="value">{{ destinationPortLabel }}</td>
        </tr>
        <tr>
          <td class="label">成交方式</td>
          <td class="value">{{ dealModeLabel }}</td>
          <td class="label">合同协议号</td>
          <td class="value">{{ declaration?.contractNo || '-' }}</td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>

        <tr class="section-header">
          <td colspan="6">货物信息</td>
        </tr>
        <tr>
          <td class="label">包装种类</td>
          <td class="value">{{ packageTypeLabel }}</td>
          <td class="label">件数</td>
          <td class="value text-right">{{ declaration?.packageCount || '-' }}</td>
          <td class="label">毛重(千克)</td>
          <td class="value text-right">{{ formatWeight(declaration?.grossWeight) }}</td>
        </tr>
        <tr>
          <td class="label">净重(千克)</td>
          <td class="value text-right">{{ formatWeight(declaration?.netWeight) }}</td>
          <td class="label"></td>
          <td class="value"></td>
          <td class="label"></td>
          <td class="value"></td>
        </tr>

        <tr class="section-header">
          <td colspan="6">费用信息</td>
        </tr>
        <tr>
          <td class="label">运费</td>
          <td class="value text-right">{{ formatMoney(declaration?.freight) }}</td>
          <td class="label">保费</td>
          <td class="value text-right">{{ formatMoney(declaration?.insurance) }}</td>
          <td class="label">杂费</td>
          <td class="value text-right">{{ formatMoney(declaration?.otherFee) }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="6">随附单证</td>
        </tr>
        <tr>
          <td class="label">随附单证</td>
          <td class="value" colspan="5">{{ declaration?.attachedDocs || '-' }}</td>
        </tr>
        <tr>
          <td class="label">标记唛码</td>
          <td class="value" colspan="5">{{ declaration?.marksRemarks || '-' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="6">确认事项</td>
        </tr>
        <tr>
          <td class="label">特殊关系确认</td>
          <td class="value">{{ declaration?.specialRelationConfirm ? '是' : '否' }}</td>
          <td class="label">价格影响确认</td>
          <td class="value">{{ declaration?.priceInfluenceConfirm ? '是' : '否' }}</td>
          <td class="label">支付特许权使用费确认</td>
          <td class="value">{{ declaration?.royaltyPaymentConfirm ? '是' : '否' }}</td>
        </tr>

        <tr class="section-header">
          <td colspan="6">备注</td>
        </tr>
        <tr>
          <td class="label">备注</td>
          <td class="value" colspan="5">{{ declaration?.remark || '-' }}</td>
        </tr>
      </tbody>
    </table>

    <div v-if="declaration?.items?.length" class="declaration-items">
      <h3 class="items-title">商品列表</h3>
      <table class="items-table">
        <thead>
          <tr>
            <th class="w-12">项号</th>
            <th class="w-20">商品编码</th>
            <th>商品名称</th>
            <th>规格型号</th>
            <th class="w-16">数量</th>
            <th class="w-12">单位</th>
            <th class="w-16">单价</th>
            <th class="w-20">总价</th>
            <th class="w-12">币制</th>
            <th class="w-16">原产国</th>
            <th class="w-16">最终国</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in declaration.items" :key="item.id">
            <td class="text-center">{{ item.itemNo || '-' }}</td>
            <td class="text-center">{{ item.hsCode || '-' }}</td>
            <td>{{ item.goodsName || '-' }}</td>
            <td>{{ item.goodsSpec || '-' }}</td>
            <td class="text-right">{{ formatNumber(item.declareQty) }}</td>
            <td class="text-center">{{ item.declareUnit || '-' }}</td>
            <td class="text-right">{{ formatMoney(item.declarePrice) }}</td>
            <td class="text-right">{{ formatMoney(item.declareTotalPrice) }}</td>
            <td class="text-center">{{ item.currency || '-' }}</td>
            <td class="text-center">{{ getCountryLabel(item.originCountry) }}</td>
            <td class="text-center">{{ getCountryLabel(item.finalCountry) }}</td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="declaration-footer">
      <div class="footer-row">
        <span class="label">报关员：</span>
        <span class="value">{{ declaration?.customsStaff || '-' }}</span>
        <span class="label ml-8">报关员证号：</span>
        <span class="value">{{ declaration?.customsStaffId || '-' }}</span>
        <span class="label ml-8">联系电话：</span>
        <span class="value">{{ declaration?.customsStaffPhone || '-' }}</span>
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

const transportModeLabel = computed(() => {
  if (!props.declaration?.transportMode) return '-';
  return SysDictionary.TransportType.findLabel(props.declaration.transportMode) || props.declaration.transportMode;
});

const portOfLoadingLabel = computed(() => {
  if (!props.exportOrder?.portOfLoading) return '-';
  return BizDictionary.Port.findLabel(props.exportOrder.portOfLoading) || props.exportOrder.portOfLoading;
});

const exitPortLabel = computed(() => {
  if (!props.declaration?.exitPort) return '-';
  return BizDictionary.Port.findLabel(props.declaration.exitPort) || props.declaration.exitPort;
});

const exitCustomsLabel = computed(() => {
  if (!props.declaration?.exitCustoms) return '-';
  return BizDictionary.Customs.findLabel(props.declaration.exitCustoms) || props.declaration.exitCustoms;
});

const superviseModeLabel = computed(() => {
  if (!props.declaration?.superviseMode) return '-';
  return props.declaration.superviseMode;
});

const exemptionNatureLabel = computed(() => {
  if (!props.declaration?.exemptionNature) return '-';
  return props.declaration.exemptionNature;
});

const tradeCountryLabel = computed(() => {
  if (!props.declaration?.tradeCountry) return '-';
  return BizDictionary.Country.findLabel(props.declaration.tradeCountry) || props.declaration.tradeCountry;
});

const arrivalCountryLabel = computed(() => {
  if (!props.declaration?.arrivalCountry) return '-';
  return BizDictionary.Country.findLabel(props.declaration.arrivalCountry) || props.declaration.arrivalCountry;
});

const destinationPortLabel = computed(() => {
  if (!props.declaration?.destinationPort) return '-';
  return BizDictionary.Port.findLabel(props.declaration.destinationPort) || props.declaration.destinationPort;
});

const dealModeLabel = computed(() => {
  if (!props.declaration?.dealMode) return '-';
  return props.declaration.dealMode;
});

const packageTypeLabel = computed(() => {
  if (!props.declaration?.packageType) return '-';
  return props.declaration.packageType;
});

const getCountryLabel = (code?: string) => {
  if (!code) return '-';
  return BizDictionary.Country.findLabel(code) || code;
};
</script>

<style scoped>
.declaration-tab {
  font-size: 14px;
  color: #333;
}

.declaration-header {
  text-align: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 2px solid #333;
}

.declaration-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0 0 12px 0;
}

.declaration-no {
  font-size: 14px;
}

.declaration-no .label {
  color: #666;
}

.declaration-no .value {
  font-weight: 500;
}

.declaration-table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed;
  margin-bottom: 20px;
}

.col-label {
  width: 10%;
}

.col-value {
  width: 23.33%;
}

.declaration-table td {
  border: 1px solid #333;
  padding: 8px 12px;
  vertical-align: middle;
}

.declaration-table .label {
  background-color: #f5f5f5;
  font-weight: 500;
  text-align: center;
  color: #333;
}

.declaration-table .value {
  background-color: #fff;
}

.declaration-table .text-right {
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

.declaration-items {
  margin-top: 20px;
}

.items-title {
  font-size: 16px;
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

.declaration-footer {
  margin-top: 20px;
  padding: 16px;
  background-color: #f9f9f9;
  border: 1px solid #ddd;
}

.footer-row {
  display: flex;
  align-items: center;
}

.footer-row .label {
  color: #666;
}

.footer-row .value {
  font-weight: 500;
}

.ml-8 {
  margin-left: 32px;
}
</style>