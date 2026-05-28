<template>
  <div class="space-y-1">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ contract.no ?? '加工合同' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.ProductionContractStatus.findLabel(contract.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">生产工厂：</span>
          <span>{{ contract.productionFactory?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">收款工厂：</span>
          <span>{{ contract.paymentFactory?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">客户：</span>
          <span>{{ contract.customer?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">币种：</span>
          <span>{{ bizDictionary.Currency.findLabel(contract.paymentCurrency ?? '') ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">总加工数量：</span>
          <span>{{ contract.totalQuantity != null ? utils.formatter.number(contract.totalQuantity) : '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">总金额：</span>
          <span class="font-semibold">{{ formatTotalAmount }}</span>
        </div>
        <div>
          <span class="text-gray-500">税率：</span>
          <span>{{ contract.taxRate != null ? `${contract.taxRate}%` : '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">状态：</span>
          <span>{{ SysDictionary.ProductionContractStatus.findLabel(contract.status) ?? '-' }}</span>
        </div>
      </div>
    </div>

    <app-panel title="基本信息">
      <el-descriptions :column="4" border>
        <el-descriptions-item label="往来帐户">{{ contract.company?.shortName ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="签约地点">{{ contract.signingPlace ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="签订日期">{{ contract.signingDate ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="税率">{{ contract.taxRate != null ? `${contract.taxRate}%` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式">{{ bizDictionary.PaymentMethod.findLabel(contract.paymentMethod) ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="收款工厂">{{ contract.paymentFactory?.shortName ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="生产工厂">{{ contract.productionFactory?.shortName ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款币种">{{ bizDictionary.Currency.findLabel(contract.paymentCurrency ?? '') ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款账期" :span="4">{{ contract.paymentTerm ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </app-panel>

    <app-panel title="排产明细">
      <el-table :data="schedules" border empty-text="暂无排产明细" row-key="id" show-overflow-tooltip>
        <el-table-column align="right" label="排产编号" prop="id" width="80" />
        <el-table-column v-slot="{ row }" label="大货订单" min-width="260">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" border />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="款式" min-width="100">
          <style-cell :style="row.style" border />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="加工工厂" min-width="170">
          <factory-cell v-if="row.factory" :factory="row.factory" border show-region />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="客户" min-width="150">
          <customer-cell v-if="row.customer" :customer="row.customer" border />
        </el-table-column>
        <el-table-column v-slot="{ row }" align="right" label="数量·交期" width="150">
          <div class="rich-cell-box flex flex-col space-y-1">
            <div class="flex justify-between gap-1">
              <span class="text-gray-500 shrink-0">数量</span>
              <span class="text-gray-800">{{ utils.formatter.number(row.scheduleQty, { digits: 0 }) || '-' }} 件</span>
            </div>
            <div class="flex justify-between gap-1">
              <span class="text-gray-500 shrink-0">交期</span>
              <span>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemConsts.format_date) : '-' }}</span>
            </div>
          </div>
        </el-table-column>
        <el-table-column v-slot="{ row }" align="right" label="单价·币种" width="150">
          <div class="rich-cell-box flex flex-col space-y-1">
            <div class="flex justify-between gap-1">
              <span class="text-gray-500 shrink-0">单价</span>
              <span class="text-gray-800">{{ row.unitPrice != null && row.unitPrice !== '' ? utils.formatter.money(Number(row.unitPrice), { currency: row.currency ?? contract.paymentCurrency }) : '待定' }}</span>
            </div>
            <div class="flex justify-between gap-1">
              <span class="text-gray-500 shrink-0">币种</span>
              <span>{{ row.currency ? (bizDictionary.Currency.findLabel(row.currency) ?? '-') : '-' }}</span>
            </div>
          </div>
        </el-table-column>
        <el-table-column v-slot="{ row }" label="加工费·附加费" min-width="180">
          <div class="rich-cell-box flex flex-col space-y-0.5">
            <div class="flex items-center gap-1">
              <span class="text-gray-500 shrink-0">加工费</span>
              <span class="font-bold text-orange-600">{{ utils.formatter.money(row.productionAmount ?? 0, { currency: row.currency ?? contract.paymentCurrency }) }}</span>
            </div>
            <div class="flex items-center gap-1">
              <span class="text-gray-500 shrink-0">附加费</span>
              <span class="font-bold text-orange-600">{{ utils.formatter.money(row.extraAmount ?? 0, { currency: row.currency ?? contract.paymentCurrency }) }}</span>
            </div>
          </div>
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import ProductionContractStatus from '@/application/model/enums/ProductionContractStatus.ts';
import productionContractApi from '@/application/api/productionContractApi.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import StyleCell from '@/application/view/support/cell/StyleCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import CustomerCell from '@/application/view/support/cell/CustomerCell.vue';

const props = defineProps<{
  contract: ProductionContractDto;
}>();

const schedules = ref<ProductionScheduleDto[]>([]);

const statusTagType = computed(() => {
  const status = props.contract.status;
  if (status === ProductionContractStatus.DRAFT.name) return 'info';
  if (status === ProductionContractStatus.REVIEWING.name) return 'warning';
  if (status === ProductionContractStatus.EFFECTIVE.name) return 'success';
  if (status === ProductionContractStatus.REVOKED.name || status === ProductionContractStatus.REFUSED.name) return 'danger';
  return '';
});

const formatTotalAmount = computed(() => {
  const amount = props.contract.totalAmountWithTax ?? props.contract.totalAmount;
  return amount != null ? utils.formatter.money(amount, { currency: props.contract.paymentCurrency }) : '-';
});

const loadData = async () => {
  if (!props.contract?.id) return;
  try {
    schedules.value = await productionContractApi.listSchedules(props.contract.id) || [];
  } catch (e) {
    console.error('加载排产明细失败:', e);
  }
};

watch(() => props.contract?.id, loadData, { immediate: true });
onMounted(loadData);
</script>