<template>
  <app-panel title="成衣走货计划">
    <template #title>
      <span>成衣走货计划</span>
      <span v-if="bulks.length" class="ml-2 text-gray-500">({{ bulks.length }} 个)</span>
    </template>
    <template #buttons>
      <el-button :icon="Refresh" :loading="isLoading" @click="loadBulks">刷新</el-button>
    </template>

    <el-table :data="bulks" border empty-text="暂无关联的成衣走货计划" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column type="expand" width="50">
        <template #default="{ row }">
          <div v-if="getFeeAllocations(row.id).length > 0" class="p-4">
            <div class="mb-2 text-sm text-gray-500">费用分摊明细</div>
            <el-table :data="getFeeAllocations(row.id)" border size="small">
              <el-table-column label="往来账户" width="120">
                <template #default="{ row }">{{ row.payerName ?? '-' }}</template>
              </el-table-column>
              <el-table-column label="费用类型" width="120">
                <template #default="{ row }">
                  <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" />
                </template>
              </el-table-column>
              <el-table-column label="货代公司" width="120">
                <template #default="{ row }">{{ row.forwarderName ?? '-' }}</template>
              </el-table-column>
              <el-table-column label="币种" width="80" align="center">
                <template #default="{ row }">
                  <app-dict-render v-if="row.currency" :dictionary="BizDictionary.Currency" :value="row.currency" />
                </template>
              </el-table-column>
              <el-table-column label="分摊金额" width="120" align="right">
                <template #default="{ row }">
                  {{ row.allocatedAmount != null ? utils.formatter.money(row.allocatedAmount, { currency: row.currency }) : '-' }}
                </template>
              </el-table-column>
            </el-table>
            <div class="mt-2 text-right font-medium">
              运输成本合计：{{ utils.formatter.money(row.shippingCost ?? 0, { currency: row.currency ?? 'USD' }) }}
            </div>
          </div>
          <div v-else class="p-4 text-center text-gray-400">暂无费用分摊明细</div>
        </template>
      </el-table-column>
      <el-table-column label="走货发票号" prop="invoiceNo" width="140" fixed="left">
        <template #default="{ row }">
          <bulk-shipment-link v-if="row.id" :id="row.id" :no="row.invoiceNo" />
          <span v-else>{{ row.invoiceNo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.BulkShipmentStatus)" align="center" label="确认状态" prop="status" width="90" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('已走货', '待走货')" align="center" label="走货状态" prop="isShipped" width="85" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('已结算', '未结算')" align="center" label="结算状态" prop="isSettled" width="85" />
      <el-table-column :formatter="appGridFormatter.yesOrNo('最后出货', '分批出货')" align="center" label="最后出货" prop="isFinal" width="85" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="大货款号" prop="style.bulkStyleNo" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="款名" prop="style.styleName" width="120" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="走货船期" prop="shipDate" width="100" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="90" />
      <el-table-column label="客户订单号" width="120">
        <template #default="{ row }">
          {{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="大货单号" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="出货工厂" prop="outboundFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="接单工厂" prop="takingFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" label="价格条款" prop="incoterms" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="90" />
      <el-table-column label="运输成本" prop="shippingCost" width="120" align="right">
        <template #default="{ row }">
          {{ row.shippingCost != null && row.shippingCost > 0 ? utils.formatter.money(row.shippingCost, { currency: row.currency ?? 'USD' }) : '-' }}
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" min-width="100" prop="remark" show-overflow-tooltip />
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import BulkShipmentLink from '@/application/view/support/link/BulkShipmentLink.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto.ts';
import type { LogisticsFeeAllocationDto } from '@/application/model/dto/LogisticsFeeAllocationDto.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';

const props = defineProps<{
  bookingId: number;
  booking?: ShipmentBookingDto;
}>();

const { isLoading, startLoading, finishLoading } = useLoading();
const bulks = ref<BulkShipmentDto[]>([]);
const feeAllocations = ref<LogisticsFeeAllocationDto[]>([]);

const loadBulks = async () => {
  try {
    startLoading();
    bulks.value = await shipmentBookingApi.listBulkShipments(props.bookingId);
  } finally {
    finishLoading();
  }
};

const loadFeeAllocations = async () => {
  try {
    feeAllocations.value = await shipmentBookingApi.listFeeAllocations(props.bookingId);
  } catch (e) {
    console.error('加载费用分摊明细失败:', e);
  }
};

const getFeeAllocations = (bulkShipmentId: number) => {
  return feeAllocations.value.filter(a => a.bulkShipmentId === bulkShipmentId);
};

const refreshFeeAllocations = async () => {
  await loadFeeAllocations();
};

defineExpose({
  refreshFeeAllocations,
});

onMounted(async () => {
  await loadBulks();
  await loadFeeAllocations();
});
</script>