<template>
  <app-panel :icon="Box" title="">
    <template #title>
      <span>{{ isMaterial ? '物料出运明细' : '出运货物明细' }}</span>
      （<span>{{ isMaterial ? materialShipments.length : shipments.length }} 条</span>）
    </template>
    <template #buttons>
      <el-button :icon="Coin" type="warning" :disabled="isBookingEffective" :loading="recalculatingCosts" @click="handleRecalculateCosts">成本核算</el-button>
      <el-button :icon="Refresh" :disabled="recalculatingCosts" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table v-if="!isMaterial" :data="shipmentWithCosts" border empty-text="暂无大货出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column type="expand">
        <template #default="{row}">
          <div class="p-4 bg-gray-50">
            <div class="mb-2 text-sm text-gray-500">费用项分摊明细</div>
            <el-table :data="row.allocations" border size="small">
              <el-table-column label="费用类型" width="120">
                <template #default="{row}">
                  <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType"/>
                </template>
              </el-table-column>
              <el-table-column label="货代" width="120" prop="forwarderName"/>
              <el-table-column label="币种" width="80" align="center">
                <template #default="{row}">
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="row.currency"/>
                </template>
              </el-table-column>
              <el-table-column label="分摊金额" width="120" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.allocatedAmount, {currency: row.currency, digits: 2}) }}</template>
              </el-table-column>
            </el-table>
            <div v-if="row.allocations?.length === 0" class="text-center py-4 text-gray-400">暂无费用分摊明细</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="出运委托号" width="140">
        <template #default="{row}">{{ row.shipment.deliveryRequest?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="走货发票号" width="140">
        <template #default="{row}">{{ row.shipment.invoiceNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100">
        <template #default="{row}">{{ row.shipment.customer?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="订单" width="130">
        <template #default="{row}">
          <bulk-order-link v-if="row.shipment.bulkOrder?.no" :no="row.shipment.bulkOrder.no"/>
        </template>
      </el-table-column>
      <el-table-column label="出货工厂" width="100">
        <template #default="{row}">{{ row.shipment.outboundFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="接单工厂" width="100">
        <template #default="{row}">{{ row.shipment.takingFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="走货船期" width="105">
        <template #default="{row}">{{ row.shipment.shipDate ? utils.formatter.date(row.shipment.shipDate, SystemConsts.format_date) : '-' }}</template>
      </el-table-column>
      <el-table-column label="付款方式" width="90">
        <template #default="{row}">
          <app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="row.shipment.paymentMethod"/>
        </template>
      </el-table-column>
      <el-table-column label="运输方式" width="90">
        <template #default="{row}">
          <app-dict-render :dictionary="SysDictionary.TransportType" :value="row.shipment.transportType"/>
        </template>
      </el-table-column>
      <el-table-column label="走货数量" width="85" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.shipQuantity, {digits: 0}) }}</template>
      </el-table-column>
      <el-table-column label="总毛重" width="90" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.totalGrossWeight, {digits: 3}) }}</template>
      </el-table-column>
      <el-table-column label="总净重" width="90" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.totalNetWeight, {digits: 3}) }}</template>
      </el-table-column>
      <el-table-column label="总体积" width="80" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.totalVolume, {digits: 3}) }}</template>
      </el-table-column>
      <el-table-column label="总价值" width="95" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.totalAmount, {digits: 2}) }}</template>
      </el-table-column>
      <el-table-column label="运输成本" width="95" align="right">
        <template #default="{row}">
          <span v-if="row.shipment.shippingCost != null && row.shipment.shippingCost > 0">{{ utils.formatter.number(row.shipment.shippingCost, {digits: 2}) }}</span>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="80">
        <template #default="{ row }">
          <el-button v-if="row.shipment.customsTaxRate != null && row.shipment.customsTaxRate > 0" link type="primary" @click="showBulkTaxRateDetail(row)">
            {{ (row.shipment.customsTaxRate * 100).toFixed(2) }}
          </el-button>
          <span v-else>{{ row.shipment.customsTaxRate != null ? (row.shipment.customsTaxRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="税金" prop="shipment.customsTaxAmount" width="95"/>
      <el-table-column label="总纸箱" width="95" align="right">
        <template #default="{row}">{{ utils.formatter.number(row.shipment.cartonQuantity, {digits: 2}) }}</template>
      </el-table-column>
      <el-table-column label="备注" min-width="100" show-overflow-tooltip>
        <template #default="{row}">{{ row.shipment.remark ?? '-' }}</template>
      </el-table-column>
    </el-table>

    <el-table v-else :data="materialShipmentWithCosts" border empty-text="暂无物料出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip>
      <el-table-column type="expand">
        <template #default="{row}">
          <div class="p-4 bg-gray-50">
            <div class="mb-2 text-sm text-gray-500">费用项分摊明细</div>
            <el-table :data="row.allocations" border size="small">
              <el-table-column label="费用类型" width="120">
                <template #default="{row}">
                  <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType"/>
                </template>
              </el-table-column>
              <el-table-column label="货代" width="120" prop="forwarderName"/>
              <el-table-column label="币种" width="80" align="center">
                <template #default="{row}">
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="row.currency"/>
                </template>
              </el-table-column>
              <el-table-column label="分摊金额" width="120" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.allocatedAmount, {currency: row.currency, digits: 2}) }}</template>
              </el-table-column>
            </el-table>
            <div v-if="row.allocations?.length === 0" class="text-center py-4 text-gray-400">暂无费用分摊明细</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="采购单号" prop="shipment.purchaseOrder.no" min-width="110"/>
      <el-table-column label="物料名称" min-width="120">
        <template #default="{ row }">{{ row.shipment.material?.invoiceName ?? row.shipment.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商品号" prop="shipment.material.supplierArticle" width="110"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" label="采购单位" prop="shipment.material.purchaseUnit" width="85"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商" prop="shipment.supplier.shortName" width="100"/>
      <el-table-column align="center" label="供应商自报关" width="110">
        <template #default="{ row }">
          <app-tag v-if="row.shipment.supplierCustoms" size="small" type="success">是</app-tag>
          <app-tag v-else size="small" type="info">否</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="大货订单" width="100">
        <template #default="{ row }">{{ row.shipment.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100">
        <template #default="{ row }">{{ row.shipment.customer?.shortName }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{ row }">{{ row.shipment.style?.styleNo ?? row.shipment.style?.styleName ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="送仓编号" prop="shipment.warehouseNo" width="120"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="收料数量" prop="shipment.materialBatch.receiveQty" width="95"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="海关编码" prop="shipment.hsCode" width="110"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="出运数量" prop="shipment.shipQuantity" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="shipment.totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="shipment.totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="shipment.totalVolume" width="90"/>
      <el-table-column label="币种" width="72" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="BizDictionary.Currency" :value="row.shipment.currency"/>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="合同单价" prop="shipment.contractUnitPrice" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="结算单价" prop="shipment.settledUnitPrice" width="95"/>
      <el-table-column align="right" label="开票单价" width="95">
        <template #default="{ row }">{{ row.shipment.materialBatch?.invoiceUnitPrice != null ? utils.formatter.number(row.shipment.materialBatch.invoiceUnitPrice, {digits: 2}) : '-' }}</template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="80">
        <template #default="{ row }">
          <el-button v-if="row.shipment.tariffRate != null && row.shipment.tariffRate > 0" link type="primary" @click="showMaterialTaxRateDetail(row)">
            {{ (row.shipment.tariffRate * 100).toFixed(2) }}
          </el-button>
          <span v-else>{{ row.shipment.tariffRate != null ? (row.shipment.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="税金" prop="shipment.tariffAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(4)" align="right" label="人民币汇率" prop="shipment.cnyExchangeRate" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="人民币总金额" prop="shipment.cnyAmount" width="105" fixed="right"/>
      <el-table-column align="right" label="报关总金额(USD)" width="115" fixed="right">
        <template #default="{ row }">{{ utils.formatter.money(row.shipment.totalAmount, {currency: 'USD', digits: 2}) }}</template>
      </el-table-column>
      <el-table-column align="right" label="运输成本" width="95" fixed="right">
        <template #default="{ row }">
          <span v-if="row.shipment.allocatedShippingCost != null && row.shipment.allocatedShippingCost > 0">{{ utils.formatter.number(row.shipment.allocatedShippingCost, {digits: 2}) }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="原币出口总金额" width="105" fixed="right">
        <template #default="{ row }">
          <span v-if="row.shipment.totalAmount != null">{{ utils.formatter.number(row.shipment.totalAmount, {digits: 2}) }}</span>
          <span v-else-if="isOverseasBooking">--</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>

    <tax-rate-detail-dialog ref="taxRateDetailRef"/>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch, useTemplateRef} from "vue";
import {Box, Coin, Refresh} from "@element-plus/icons-vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import TaxRateDetailDialog from "@/application/view/domain/delivery/TaxRateDetailDialog.vue";
import type {DeliveryBookingDto} from "@/application/model/dto/DeliveryBookingDto"
import type {BulkCostDto} from "@/application/model/dto/BulkCostDto.ts"
import type {MaterialShipmentDto} from "@/application/model/dto/MaterialShipmentDto.ts"
import type {DeliveryRequestDto} from "@/application/model/dto/DeliveryRequestDto"
import type {DeliveryBookingFeeAllocationDto} from "@/application/api/deliveryBookingApi.ts";
import deliveryBookingApi from "@/application/api/deliveryBookingApi.ts";
import deliveryRequestApi from "@/application/api/deliveryRequestApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import notifier from "@/framework/util/Notifier.ts";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  booking: DeliveryBookingDto | null;
}>();

const isMaterial = computed(() => props.booking?.goodType === 'MATERIAL');
const isOverseasBooking = computed(() => props.booking?.buyer?.region === 'OVERSEAS');
const isBookingEffective = computed(() => props.booking?.status === 'EFFECTIVE');
const shipments = ref<BulkCostDto[]>([]);
const materialShipments = ref<MaterialShipmentDto[]>([]);
const feeAllocations = ref<Record<number, DeliveryBookingFeeAllocationDto[]>>({});
const materialFeeAllocations = ref<Record<number, DeliveryBookingFeeAllocationDto[]>>({});
const taxRateDetailRef = useTemplateRef<InstanceType<typeof TaxRateDetailDialog>>('taxRateDetailRef');
const deliveryRequests = ref<DeliveryRequestDto[]>([]);

interface ShipmentWithCosts {
  id: number;
  shipment: BulkCostDto;
  allocations: DeliveryBookingFeeAllocationDto[];
}

interface MaterialShipmentWithCosts {
  id: number;
  shipment: MaterialShipmentDto;
  allocations: DeliveryBookingFeeAllocationDto[];
}

const shipmentWithCosts = computed<ShipmentWithCosts[]>(() => {
  return shipments.value.map(s => {
    const allocations = feeAllocations.value[s.id!] ?? [];
    return {
      id: s.id!,
      shipment: s,
      allocations
    };
  });
});

const materialShipmentWithCosts = computed<MaterialShipmentWithCosts[]>(() => {
  return materialShipments.value.map(s => {
    const allocations = materialFeeAllocations.value[s.id!] ?? [];
    return {
      id: s.id!,
      shipment: s,
      allocations
    };
  });
});

const recalculatingCosts = ref(false);

const loadShipments = async () => {
  if (!props.booking?.id) return;
  if (isMaterial.value) {
    materialShipments.value = await deliveryBookingApi.listMaterialShipments(props.booking.id);
    try {
      materialFeeAllocations.value = await deliveryBookingApi.listMaterialShipmentFeeAllocationsByBooking(props.booking.id);
    } catch {
      materialFeeAllocations.value = {};
    }
    // 加载出运委托数据用于税率查询
    const requestIds = materialShipments.value.map(s => s.deliveryRequestId).filter(Boolean) as number[];
    if (requestIds.length > 0) {
      const requests = await Promise.all(requestIds.map(id => deliveryRequestApi.getById(id)));
      deliveryRequests.value = requests.filter(Boolean) as DeliveryRequestDto[];
    } else {
      deliveryRequests.value = [];
    }
  } else {
    shipments.value = await deliveryBookingApi.listBulkShipments(props.booking.id);
    try {
      feeAllocations.value = await deliveryBookingApi.listShipmentFeeAllocationsByBooking(props.booking.id);
    } catch {
      feeAllocations.value = {};
    }
    // 从大货出运获取出运委托数据
    deliveryRequests.value = shipments.value.map(s => s.deliveryRequest).filter(Boolean) as DeliveryRequestDto[];
  }
};

const handleRecalculateCosts = async () => {
  if (!props.booking?.id) return;
  try {
    recalculatingCosts.value = true;
    await deliveryBookingApi.recalculateCosts(props.booking.id);
    notifier.messageSuccess('成本核算完成');
    await loadShipments();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '成本核算失败');
  } finally {
    recalculatingCosts.value = false;
  }
};

watch(() => [props.booking?.id, props.booking?.version], () => {
  loadShipments();
}, {immediate: true});

const showMaterialTaxRateDetail = (row: MaterialShipmentWithCosts) => {
  // 从出运委托列表获取信息
  const firstRequest = deliveryRequests.value[0];
  if (!firstRequest?.portOfDestination || !firstRequest?.shipDate) {
    notifier.messageWarning('缺少目的港或船期信息，无法查询税率明细');
    return;
  }
  taxRateDetailRef.value?.open(firstRequest.portOfDestination, firstRequest.shipDate);
};

const showBulkTaxRateDetail = (row: ShipmentWithCosts) => {
  const firstRequest = deliveryRequests.value[0];
  if (!firstRequest?.portOfDestination || !firstRequest?.shipDate) {
    notifier.messageWarning('缺少目的港或船期信息，无法查询税率明细');
    return;
  }
  taxRateDetailRef.value?.open(firstRequest.portOfDestination, firstRequest.shipDate);
};

defineExpose({ loadShipments });
</script>
