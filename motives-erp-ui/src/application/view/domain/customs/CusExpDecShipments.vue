<template>
  <app-panel :icon="Box" title="">
    <template #title>
      <span>大货出运列表</span>
      （<span>{{ shipments.length }} 条</span>）
    </template>
    <template #buttons>
      <el-button :icon="Refresh" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table :data="shipments" border empty-text="暂无大货出运（请先添加报关委托）" row-key="id" show-overflow-tooltip>
      <el-table-column label="报关委托号" prop="cusExpRequestNo" width="140"/>
      <el-table-column label="走货编号" prop="no" width="140"/>
      <el-table-column label="客户" prop="customer.shortName" width="100"/>
      <el-table-column label="订单" width="130" v-slot="{row}">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="工厂" prop="factory.shortName" width="100"/>
      <el-table-column label="发票号" prop="invoiceNo" width="110"/>
      <el-table-column label="走货船期" prop="shipDate" width="105" :formatter="appGridFormatter.date(SystemFormats.date)"/>
      <el-table-column label="付款方式" prop="paymentMethod" width="90" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
      <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)"/>
      <el-table-column label="走货数量" prop="quantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
      <el-table-column label="总毛重" prop="totalGrossWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
      <el-table-column label="总净重" prop="totalNetWeight" width="90" align="right" :formatter="appGridFormatter.number(3)"/>
      <el-table-column label="总体积" prop="totalVolume" width="80" align="right" :formatter="appGridFormatter.number(3)"/>
      <el-table-column label="总价" prop="totalAmount" width="95" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="备注" prop="remark" min-width="100" show-overflow-tooltip/>
      <el-table-column label="运输状态" prop="deliveringStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentDelivering)"/>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Box, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { CusExpDecDto } from "@/application/model/dto/CusExpDecDto.ts"
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto"
import cusExpDecApi from "@/application/api/cusExpDecApi.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";

const props = defineProps<{
  dec: CusExpDecDto | null;
}>();

const shipments = ref<BulkShipmentDto[]>([]);

const loadShipments = async () => {
  if (!props.dec?.id) return;
  shipments.value = await cusExpDecApi.listBulkShipments(props.dec.id);
};

watch(() => props.dec?.version, () => {
  loadShipments();
}, {immediate: true});
</script>
