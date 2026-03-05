<template>
  <app-panel :icon="Box" title="">
    <template #title>
      <span>出运货物明细</span>
      （<span>{{ shipments.length }} 条</span>）
    </template>
    <template #buttons>
      <el-button :icon="Refresh" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table :data="shipments" border empty-text="暂无大货出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip>
      <el-table-column label="出运委托号" prop="deliveryRequest.no" width="140"/>
      <el-table-column label="走货编号" prop="no" width="140"/>
      <el-table-column label="客户" prop="customer.shortName" width="100"/>
      <el-table-column v-slot="{row}" label="订单" width="130">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="出货工厂" prop="outboundFactory.shortName" width="100"/>
      <el-table-column label="接单工厂" prop="takingFactory.shortName" width="100"/>
      <el-table-column label="走货发票号" prop="invoiceNo" width="110"/>
      <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="走货船期" prop="shipDate" width="105"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" label="运输方式" prop="transportType" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="80"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价值" prop="totalAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总纸箱" prop="cartonQuantity" width="95"/>
      <el-table-column label="备注" min-width="100" prop="remark" show-overflow-tooltip/>
      <el-table-column v-slot="{row}" align="center" label="到仓情况" width="120">
        <div class="flex items-center justify-between px-2">
          <app-tag v-if="row.isStocked" size="small" type="success">已到仓</app-tag>
          <app-tag v-else size="small" type="info">未到仓</app-tag>
          <el-button :type="row.isStocked ? 'primary' : 'primary'" @click="handleToggleStocked(row)">{{ row.isStocked ? '未到仓' : '已到仓' }}</el-button>
        </div>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, watch} from "vue";
import {Box, Refresh} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {DeliveryBookingDto} from "@/application/model/dto/DeliveryBookingDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto"
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import notifier from "@/framework/util/Notifier.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  booking: DeliveryBookingDto | null;
}>();

const shipments = ref<BulkShipmentDto[]>([]);

const loadShipments = async () => {
  if (!props.booking?.id) return;
  shipments.value = await deliveryBookingApi.listBulkShipments(props.booking.id);
};

const handleToggleStocked = async (row: BulkShipmentDto) => {
  if (!row.id) return;
  const newStatus = !row.isStocked;
  try {
    await notifier.messageConfirm(newStatus ? '确认标记为已到仓？' : '确认标记为未到仓？');
    await deliveryBookingApi.markStocked(row.id, newStatus);
    notifier.messageSuccess('操作成功');
    await loadShipments();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '操作失败');
  }
};

watch(() => props.booking?.version, () => {
  loadShipments();
}, {immediate: true});
</script>
