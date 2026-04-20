<template>
  <app-panel :icon="Tickets" title="出运明细">
    <div class="relative inline-block">
      <el-table
        :data="rows"
        border
        empty-text="暂无出运明细"
        header-align="center"
      >
        <el-table-column
          header-align="center"
          label="订单"
          prop="bulkOrder.no"
          width="200"
        >
          <template #default="{ row }">
            <span>{{ row.bulkOrder?.no }}</span>
          </template>
        </el-table-column>
        <el-table-column
          header-align="center"
          label="发票号"
          prop="invoiceNo"
          width="200"
        >
          <template #default="{ row }">
            <span>{{ row.invoiceNo || '' }}</span>
          </template>
        </el-table-column>
        <el-table-column
          header-align="center"
          label="工厂"
          prop="factory"
          width="200"
        >
          <template #default="{ row }">
            <span>{{ row.factory?.shortName || row.factory?.name }}</span>
          </template>
        </el-table-column>
        <el-table-column
          header-align="center"
          label="走货日期"
          prop="shipDate"
          width="160"
        >
          <template #default="{ row }">
            <span>{{ row.shipDate }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="right"
          header-align="center"
          label="计划数量"
          prop="shipQuantity"
          width="120"
        >
          <template #default="{ row }">
            <span>{{ row.shipQuantity }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="right"
          header-align="center"
          label="总毛重"
          prop="totalGrossWeight"
          width="140"
        >
          <template #default="{ row }">
            <span>{{ row.totalGrossWeight }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="right"
          header-align="center"
          label="总净重"
          prop="totalNetWeight"
          width="140"
        >
          <template #default="{ row }">
            <span>{{ row.totalNetWeight }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="right"
          header-align="center"
          label="总体积"
          prop="totalVolume"
          width="140"
        >
          <template #default="{ row }">
            <span>{{ row.totalVolume }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="right"
          header-align="center"
          label="总价"
          prop="totalAmount"
          width="180"
        >
          <template #default="{ row }">
            <span>{{ formatMoney(row.totalAmount) }}</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {Tickets} from "@element-plus/icons-vue";
import {computed, ref, toRefs} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import utils from "@/framework/util/Utils.ts";
import type {DeliveryBookingSettlementDto} from "@/application/model/dto/DeliveryBookingSettlementDto";
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto";
import deliveryBookingSettlementApi from "@/application/api/deliveryBookingSettlementApi.ts";

const props = defineProps<{
  settlement: DeliveryBookingSettlementDto;
}>();

const {settlement} = toRefs(props);

const shipments = ref<BulkShipmentDto[]>([]);

const rows = computed(() => shipments.value);

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || "CNY";
  return utils.formatter.money(amount || 0, {currency});
};

const loadItems = async () => {
  if (!settlement.value?.id) {
    shipments.value = [];
    return;
  }
  shipments.value = await deliveryBookingSettlementApi.shipments(settlement.value.id);
};

defineExpose({
  loadItems,
});
</script>

