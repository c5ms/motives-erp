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
        <template #default="{row}">{{ row.shipment.shipmentOrder?.no ?? '-' }}</template>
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
          <span>{{ row.shipment.customsTaxRate != null ? (row.shipment.customsTaxRate * 100).toFixed(2) : '-' }}</span>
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

<el-table v-else :data="materialShipmentWithCosts" border empty-text="暂无物料出运（请先添加订舱委托）" row-key="id" show-overflow-tooltip native-scrollbar>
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
              <el-table-column label="货代" prop="forwarderName" width="120"/>
              <el-table-column label="币种" width="72" align="center">
                <template #default="{row}">
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="row.currency"/>
                </template>
              </el-table-column>
              <el-table-column label="分摊金额" width="120" align="right">
                <template #default="{row}">{{ utils.formatter.money(row.allocatedAmount, {currency: row.currency, digits: 2}) }}</template>
              </el-table-column>
            </el-table>
            <div v-if="row.allocations && row.allocations.length === 0" class="text-center py-4 text-gray-400">暂无费用分摊明细</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="出运状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.ShipmentProgress" :value="row.shipment.materialBatch?.shipmentProgress" />
        </template>
      </el-table-column>
      <el-table-column label="报关状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.CustomsProgress" :value="row.shipment.materialBatch?.customsProgress" />
        </template>
      </el-table-column>
      <el-table-column label="收料单号" width="120">
        <template #default="{ row }">{{ row.shipment.materialBatch?.materialReceiptNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="物料" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.material?.invoiceName ?? row.shipment.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.material?.supplierArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="大货订单" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.style?.styleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.purchaseOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.supplier?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="往来账户" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.company?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.customer?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="收料工厂" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.receiveFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="130" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.emlHead?.emlNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="送仓编号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.warehouseNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="出运数量" prop="shipment.shipQuantity" width="110" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="采购单位" prop="shipment.material.purchaseUnit" width="85" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
      <el-table-column label="品牌" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.brand ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="境内货源地" width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.inlandOrigin ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="海关编码" width="110" show-overflow-tooltip>
        <template #default="{ row }">{{ row.shipment.hsCode ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="总毛重" width="90" align="right" :formatter="appGridFormatter.number(3)" prop="shipment.totalGrossWeight" />
      <el-table-column label="总净重" width="90" align="right" :formatter="appGridFormatter.number(3)" prop="shipment.totalNetWeight" />
      <el-table-column label="总体积" width="90" align="right" :formatter="appGridFormatter.number(3)" prop="shipment.totalVolume" />
      <el-table-column label="成本单价" prop="shipment.costUnitPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.shipment.purchaseOrder?.currency)" />
      <el-table-column label="成本率" prop="shipment.costRate" width="80" align="right" :formatter="appGridFormatter.percent(2)" />
      <el-table-column label="美元汇率" prop="shipment.exchangeRate" width="80" align="right" :formatter="appGridFormatter.number(4)" />
      <el-table-column label="报关单价" prop="shipment.customsUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="清关单价" prop="shipment.clearanceUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="税率(%)" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.shipment.tariffRate != null ? (row.shipment.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="税金" prop="shipment.tariffAmount" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="合同币种" prop="shipment.currency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="报关总金额(USD)" prop="shipment.totalAmount" width="115" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="出运费用" prop="shipment.allocatedShippingCost" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.shipment.purchaseOrder?.currency)" />
</el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch, useTemplateRef} from "vue";
import {Box, Coin, Refresh} from "@element-plus/icons-vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {LogisticsAcceptanceDto} from "@/application/model/dto/LogisticsAcceptanceDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto.ts"
import type {MaterialShipmentDto} from "@/application/model/dto/MaterialShipmentDto.ts"
import type {ShipmentOrderDto} from "@/application/model/dto/ShipmentOrderDto"
import type {LogisticsFeeAllocationDto} from "@/application/api/logisticsAcceptanceApi.ts";
import logisticsAcceptanceApi from "@/application/api/logisticsAcceptanceApi.ts";
import shipmentOrderApi from "@/application/api/shipmentOrderApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import notifier from "@/framework/util/Notifier.ts";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  booking: LogisticsAcceptanceDto | null;
}>();

const isMaterial = computed(() => props.booking?.goodType === 'MATERIAL');
const isOverseasBooking = computed(() => props.booking?.buyer?.region === 'OVERSEAS');
const isBookingEffective = computed(() => props.booking?.status === 'EFFECTIVE');
const shipments = ref<BulkShipmentDto[]>([]);
const materialShipments = ref<MaterialShipmentDto[]>([]);
const feeAllocations = ref<Record<number, LogisticsFeeAllocationDto[]>>({});
const materialFeeAllocations = ref<Record<number, LogisticsFeeAllocationDto[]>>({});
const shipmentOrders = ref<ShipmentOrderDto[]>([]);

interface ShipmentWithCosts {
  id: number;
  shipment: BulkShipmentDto;
  allocations: LogisticsFeeAllocationDto[];
}

interface MaterialShipmentWithCosts {
  id: number;
  shipment: MaterialShipmentDto;
  allocations: LogisticsFeeAllocationDto[];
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
    materialShipments.value = await logisticsAcceptanceApi.listMaterialShipments(props.booking.id);
    try {
      materialFeeAllocations.value = await logisticsAcceptanceApi.listMaterialShipmentFeeAllocationsByAcceptance(props.booking.id);
    } catch {
      materialFeeAllocations.value = {};
    }
    // 加载出运委托数据用于税率查询
    const requestIds = materialShipments.value.map(s => s.shipmentOrderId).filter(Boolean) as number[];
    if (requestIds.length > 0) {
      const requests = await Promise.all(requestIds.map(id => shipmentOrderApi.getById(id)));
      shipmentOrders.value = requests.filter(Boolean) as ShipmentOrderDto[];
    } else {
      shipmentOrders.value = [];
    }
  } else {
    shipments.value = await logisticsAcceptanceApi.listBulkShipments(props.booking.id);
    try {
      feeAllocations.value = await logisticsAcceptanceApi.listShipmentFeeAllocationsByAcceptance(props.booking.id);
    } catch {
      feeAllocations.value = {};
    }
    // 从大货出运获取出运委托数据
    shipmentOrders.value = shipments.value.map(s => s.shipmentOrder).filter(Boolean) as ShipmentOrderDto[];
  }
};

const handleRecalculateCosts = async () => {
  if (!props.booking?.id) return;
  try {
    recalculatingCosts.value = true;
    await logisticsAcceptanceApi.recalculateCosts(props.booking.id);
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

defineExpose({ loadShipments });
</script>
