<template>
  <div class="space-y-2">
    <div v-if="loading" class="text-center py-8 text-gray-500">加载明细数据中...</div>
    <div v-else>
      <div class="bg-gray-50 rounded p-4">
        <div class="flex items-center justify-between mb-2">
          <span class="font-semibold text-lg">{{ cost.no ?? '走货成本单' }}</span>
          <el-tag :type="statusTagType">{{ SysDictionary.BulkCostStatus.findLabel(cost.status) }}</el-tag>
        </div>
        <div class="grid grid-cols-4 gap-4 text-sm">
          <div>
            <span class="text-gray-500">客户：</span>
            <span>{{ cost.customer?.shortName ?? '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">大货款号：</span>
            <span>{{ cost.style?.bulkStyleNo ?? '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">款描：</span>
            <span>{{ cost.style?.styleDescription ?? '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">出货数量：</span>
            <span>{{ cost.totalShipQuantity ?? '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">报关日期：</span>
            <span>{{ cost.customsAcceptanceDate ?? '-' }}</span>
          </div>
          <div>
            <span class="text-gray-500">创建时间：</span>
            <span>{{ cost.createAt ?? '-' }}</span>
          </div>
        </div>
      </div>

      <app-panel title="成本汇总">
        <el-descriptions :column="4" border>
          <el-descriptions-item label="收汇金额(USD)">{{ cost.foreignExchangeAmount != null ? utils.formatter.money(cost.foreignExchangeAmount, { currency: 'USD' }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="利润(USD)">
            <span :class="profitClass">{{ cost.profit != null ? utils.formatter.money(cost.profit, { currency: 'USD' }) : '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="利润率">
            <span class="font-semibold">{{ cost.profitRate != null ? `${cost.profitRate.toFixed(2)}%` : '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="总成本(USD)">
            <span class="font-semibold">{{ cost.totalCostUsd != null ? utils.formatter.money(cost.totalCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="美金成本合计">{{ cost.coreCostUsd != null ? utils.formatter.money(cost.coreCostUsd, { currency: 'USD' }) : '-' }}(不含税)</el-descriptions-item>
          <el-descriptions-item label="物料成本">{{ cost.materialCostUsd != null ? utils.formatter.money(cost.materialCostUsd, { currency: 'USD' }) : '-' }}(不含税)</el-descriptions-item>
          <el-descriptions-item label="加工成本">{{ cost.processingCostUsd != null ? utils.formatter.money(cost.processingCostUsd, { currency: 'USD' }) : '-' }}(不含税)</el-descriptions-item>
          <el-descriptions-item label="出运成本">{{ cost.shippingCost != null ? utils.formatter.money(cost.shippingCost, { currency: 'USD' }) : '-' }}(不含税)</el-descriptions-item>
          <el-descriptions-item label="税金成本">{{ cost.taxCostUsd != null ? utils.formatter.money(cost.taxCostUsd, { currency: 'USD' }) : '-' }}(自动汇总)</el-descriptions-item>
          <el-descriptions-item label="物料出口费用">{{ cost.materialExportCostUsd != null ? utils.formatter.money(cost.materialExportCostUsd, { currency: 'USD' }) : '-' }}(不含税)</el-descriptions-item>
          <el-descriptions-item label="佣金比例1">{{ cost.commissionRate1 != null ? `${cost.commissionRate1}%` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="佣金成本1">{{ cost.commissionCost1 != null ? utils.formatter.money(cost.commissionCost1, { currency: 'USD' }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="佣金比例2">{{ cost.commissionRate2 != null ? `${cost.commissionRate2}%` : '-' }}</el-descriptions-item>
          <el-descriptions-item label="佣金成本2">{{ cost.commissionCost2 != null ? utils.formatter.money(cost.commissionCost2, { currency: 'USD' }) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="其他杂费">{{ cost.otherCost != null ? utils.formatter.money(cost.otherCost, { currency: 'USD' }) : '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel title="汇率信息">
        <el-table v-if="cost.exchangeRates && cost.exchangeRates.length > 0" :data="cost.exchangeRates" border size="small">
          <el-table-column label="币种" min-width="100" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? row.currency ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="汇率" min-width="120" v-slot="{ row }">
            <span>{{ row.rate?.toFixed(4) ?? '-' }}</span>
          </el-table-column>
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无汇率信息</div>
      </app-panel>

      <app-panel title="出货单明细">
        <el-table v-if="shipments && shipments.length > 0" :data="shipments" border size="small">
          <el-table-column label="发票号" prop="invoiceNo" min-width="140" />
          <el-table-column label="出货单号" prop="no" min-width="140" />
          <el-table-column label="订单号" min-width="130" v-slot="{ row }">
            <span>{{ row.bulkOrder?.no ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="排产工厂" min-width="100" v-slot="{ row }">
            <span>{{ row.outboundFactory?.shortName ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="出货日期" min-width="100" v-slot="{ row }">
            <span>{{ row.shipDate ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="出货数量" prop="shipQuantity" min-width="100" />
          <el-table-column label="币种" min-width="70" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.currency ?? row.bulkOrder?.currency) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="收汇金额" min-width="120" v-slot="{ row }">
            <span>{{ row.forexExchangeAmount != null ? utils.formatter.money(row.forexExchangeAmount, { currency: row.currency ?? row.bulkOrder?.currency }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="物料成本(USD)" min-width="120" v-slot="{ row }">
            <span>{{ row.materialCostUsd != null ? utils.formatter.money(row.materialCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="加工成本(USD)" min-width="120" v-slot="{ row }">
            <span>{{ row.processingCostUsd != null ? utils.formatter.money(row.processingCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="出运成本(USD)" min-width="120" v-slot="{ row }">
            <span>{{ row.shippingCostUsd != null ? utils.formatter.money(row.shippingCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="佣金1(USD)" min-width="110" v-slot="{ row }">
            <span>{{ row.commissionCost1Usd != null ? utils.formatter.money(row.commissionCost1Usd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="佣金2(USD)" min-width="110" v-slot="{ row }">
            <span>{{ row.commissionCost2Usd != null ? utils.formatter.money(row.commissionCost2Usd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="其他杂费(USD)" min-width="110" v-slot="{ row }">
            <span>{{ row.allocatedOtherCostUsd != null ? utils.formatter.money(row.allocatedOtherCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="最后走货" min-width="85" v-slot="{ row }">
            <el-tag v-if="row.isFinal" type="success" size="small">最后走货</el-tag>
            <el-tag v-else type="info" size="small">分批走货</el-tag>
          </el-table-column>
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无出货单明细</div>
      </app-panel>

      <app-panel title="物料成本明细">
        <el-table v-if="materialCosts && materialCosts.length > 0" :data="materialCosts" border size="small">
          <el-table-column label="往来账户" min-width="100" v-slot="{ row }">
            <span>{{ row.company?.shortName ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="供应商" min-width="100" v-slot="{ row }">
            <span>{{ row.supplier?.shortName ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="发票号" min-width="140" v-slot="{ row }">
            <span>{{ row.bulkShipment?.invoiceNo ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="物料名称" min-width="180" v-slot="{ row }">
            <div>{{ row.material?.invoiceName ?? '-' }}</div>
            <div v-if="row.materialColor" class="text-xs text-gray-400">颜色：{{ row.materialColor }}</div>
          </el-table-column>
          <el-table-column label="物料分类" min-width="80" v-slot="{ row }">
            <span>{{ SysDictionary.MaterialCategory.findLabel(row.material?.category) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="大货订单" min-width="130" v-slot="{ row }">
            <span>{{ row.bulkOrder?.no ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="消耗数量" min-width="140" v-slot="{ row }">
            <div>{{ utils.formatter.number(row.consumeQty, { digits: 2 }) }} {{ row.baseUnit ?? '' }}</div>
          </el-table-column>
          <el-table-column label="成本金额" min-width="120" v-slot="{ row }">
            <span>{{ row.consumeAmount != null ? utils.formatter.money(row.consumeAmount, { currency: row.currency }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="币种" min-width="60" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="物料成本(USD)" min-width="120" v-slot="{ row }">
            <span>{{ row.consumeAmountUsd != null ? utils.formatter.money(row.consumeAmountUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="出运费用(USD)" min-width="120" v-slot="{ row }">
            <span>{{ row.totalFreightCostUsd != null && row.totalFreightCostUsd > 0 ? utils.formatter.money(row.totalFreightCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无物料成本明细</div>
      </app-panel>

      <app-panel title="加工成本明细">
        <el-table v-if="processingCosts && processingCosts.length > 0" :data="processingCosts" border size="small">
          <el-table-column label="往来账户" min-width="100" v-slot="{ row }">
            <span>{{ row.settlementCompany?.shortName ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="收款工厂" min-width="100" v-slot="{ row }">
            <span>{{ row.paymentFactory?.shortName ?? row.paymentFactory?.name ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="出货单号" prop="no" min-width="120" />
          <el-table-column label="发票号" prop="invoiceNo" min-width="120" />
          <el-table-column label="走货日期" prop="shipDate" min-width="90" />
          <el-table-column label="订单编号" min-width="120" v-slot="{ row }">
            <span>{{ row.bulkOrder?.no ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="走货数量" prop="shipQuantity" min-width="90" />
          <el-table-column label="结算数量" prop="settledQty" min-width="90" />
          <el-table-column label="结算单价" min-width="100" v-slot="{ row }">
            <span>{{ row.settledUnitPrice != null ? utils.formatter.money(row.settledUnitPrice, { currency: row.productionSchedule?.currency }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="总成本额" min-width="110" v-slot="{ row }">
            <span>{{ row.processingCost != null ? utils.formatter.money(row.processingCost, { currency: row.productionSchedule?.currency }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="币种" min-width="60" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.productionSchedule?.currency) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="总成本(USD)" min-width="110" v-slot="{ row }">
            <span>{{ row.processingCostUsd != null ? utils.formatter.money(row.processingCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无加工成本明细</div>
      </app-panel>

      <app-panel title="出运费用明细">
        <el-table v-if="shippingCostDetails && shippingCostDetails.length > 0" :data="shippingCostDetails" border size="small">
          <el-table-column label="发票号" prop="invoiceNo" min-width="140" />
          <el-table-column label="出货日期" prop="shipDate" min-width="100" />
          <el-table-column label="出货数量" prop="shipQuantity" min-width="100" />
          <el-table-column label="费用类型" min-width="100" v-slot="{ row }">
            <span>{{ SysDictionary.FeeType.findLabel(row.feeType) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="货代" prop="forwarderName" min-width="120" />
          <el-table-column label="币种" min-width="70" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="原币金额" min-width="120" v-slot="{ row }">
            <span>{{ row.shippingCostOriginal != null ? utils.formatter.money(row.shippingCostOriginal, { currency: row.currency }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="汇率" min-width="80" v-slot="{ row }">
            <span>{{ row.rate?.toFixed(4) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="美元成本" min-width="120" v-slot="{ row }">
            <span>{{ row.shippingCostUsd != null ? utils.formatter.money(row.shippingCostUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="付款方" prop="payerName" min-width="120" />
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无出运费用明细</div>
      </app-panel>

      <app-panel title="其他费用明细">
        <el-table v-if="cost.otherFeeDetails && cost.otherFeeDetails.length > 0" :data="cost.otherFeeDetails" border size="small">
          <el-table-column label="费用编号" prop="no" min-width="140" />
          <el-table-column label="费用类型" min-width="120" v-slot="{ row }">
            <span>{{ SysDictionary.FeeType.findLabel(row.feeType) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="原币金额" min-width="130" v-slot="{ row }">
            <span>{{ row.amount != null ? utils.formatter.money(row.amount, { currency: row.currency || 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="币种" min-width="80" v-slot="{ row }">
            <span>{{ BizDictionary.Currency.findLabel(row.currency) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="折合美元" min-width="130" v-slot="{ row }">
            <span>{{ row.amountUsd != null ? utils.formatter.money(row.amountUsd, { currency: 'USD' }) : '-' }}</span>
          </el-table-column>
          <el-table-column label="付款方" prop="payerCompanyName" min-width="120" />
          <el-table-column label="收款方类型" min-width="100" v-slot="{ row }">
            <span>{{ SysDictionary.PayeeType.findLabel(row.payeeType) ?? '-' }}</span>
          </el-table-column>
          <el-table-column label="收款方" prop="payeeName" min-width="120" />
          <el-table-column label="备注" prop="remark" min-width="150" />
        </el-table>
        <div v-else class="text-gray-500 text-sm">暂无其他费用明细</div>
        <div v-if="cost.otherFeeDetails && cost.otherFeeDetails.length > 0" class="mt-2 text-right font-semibold">
          其他费用合计(USD): {{ utils.formatter.money(cost.otherCost ?? 0, { currency: 'USD' }) }}
        </div>
      </app-panel>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import type { BulkCostDto } from '@/application/model/dto/BulkCostDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';
import type { BulkMaterialCostDto } from '@/application/model/dto/BulkMaterialCostDto';
import type { BulkShipmentCostDetailDto } from '@/application/model/dto/BulkShipmentCostDetailDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import BulkCostStatus from '@/application/model/enums/BulkCostStatus.ts';
import bulkCostApi from '@/application/api/bulkCostApi.ts';

const props = defineProps<{
  cost: BulkCostDto;
}>();

const loading = ref(false);
const shipments = ref<BulkShipmentDto[]>([]);
const materialCosts = ref<BulkMaterialCostDto[]>([]);
const shippingCostDetails = ref<BulkShipmentCostDetailDto[]>([]);

const statusTagType = computed(() => {
  const status = props.cost.status;
  if (status === BulkCostStatus.DRAFT.name) return 'warning';
  if (status === BulkCostStatus.REVIEW.name) return 'info';
  if (status === BulkCostStatus.EFFECTIVE.name) return 'success';
  if (status === BulkCostStatus.CANCELLED.name || status === BulkCostStatus.REFUSE.name) return 'danger';
  return '';
});

const profitClass = computed(() => {
  const profit = props.cost.profit ?? 0;
  if (profit > 0) return 'text-green-600 font-bold';
  if (profit < 0) return 'text-red-600 font-bold';
  return 'text-gray-500';
});

const processingCosts = computed(() => {
  return shipments.value.filter(s => s.processingCost != null && s.processingCost > 0);
});

const loadDetailData = async () => {
  if (!props.cost.id) return;
  try {
    loading.value = true;
    const [shipmentData, materialData, shippingData] = await Promise.all([
      bulkCostApi.listBoundShipments(props.cost.id),
      bulkCostApi.listMaterialCosts(props.cost.id),
      bulkCostApi.listShippingCostDetails(props.cost.id),
    ]);
    shipments.value = shipmentData;
    materialCosts.value = materialData;
    shippingCostDetails.value = shippingData;
  } catch (e) {
    console.error('加载走货成本明细失败:', e);
  } finally {
    loading.value = false;
  }
};

watch(() => props.cost.id, () => {
  loadDetailData();
}, { immediate: true });
</script>
