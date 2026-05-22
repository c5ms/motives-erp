<template>
  <div class="space-y-1">
    <div class="bg-gray-50 rounded p-4">
      <div class="flex items-center justify-between mb-2">
        <span class="font-semibold text-lg">{{ order.no ?? '采购单' }}</span>
        <el-tag :type="statusTagType">{{ SysDictionary.PurchaseOrderStatus.findLabel(order.status) }}</el-tag>
      </div>
      <div class="grid grid-cols-4 gap-4 text-sm">
        <div>
          <span class="text-gray-500">供应商：</span>
          <span>{{ order.supplier?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">物料类别：</span>
          <span>{{ SysDictionary.MaterialCategory.findLabel(order.materialCategory) ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">币种：</span>
          <span>{{ bizDictionary.Currency.findLabel(order.currency ?? '') ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">含税总额：</span>
          <span class="font-semibold">{{ utils.formatter.money(order.totalAmountWithTax, { currency: order.currency }) ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">服务客户：</span>
          <span>{{ order.customer?.shortName ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">客户指定：</span>
          <span>{{ order.isCustomerSpecified ? '客户指定' : '否' }}</span>
        </div>
        <div>
          <span class="text-gray-500">采购原因：</span>
          <span>{{ SysDictionary.PurchasePurpose.findLabel(order.purpose ?? '') ?? '-' }}</span>
        </div>
        <div>
          <span class="text-gray-500">结算状态：</span>
          <span>{{ SysDictionary.SettlementStatus.findLabel(order.settlementStatus) ?? '-' }}</span>
        </div>
      </div>
    </div>

    <app-panel title="基本信息">
      <el-descriptions :column="4" border>
        <el-descriptions-item label="往来帐户">{{ order.company?.shortName ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="签约地点">{{ order.signingPlace ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="签订日期">{{ order.signingDate ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="税率">{{ order.taxRate != null ? `${order.taxRate}%` : '-' }}</el-descriptions-item>
        <el-descriptions-item label="合同账期">{{ order.paymentTerm ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="价格条款">{{ SysDictionary.Incoterms.findLabel(order.incoterms) ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="对色光源">{{ order.lightSource ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="付款方式">{{ bizDictionary.PaymentMethod.findLabel(order.paymentMethod) ?? '-' }}</el-descriptions-item>
      </el-descriptions>
    </app-panel>

    <app-panel title="采购明细">
      <el-table :data="schedules" border empty-text="暂无采购明细" row-key="id" show-overflow-tooltip>
        <el-table-column align="right" label="计划编号" prop="id" width="80" />
        <el-table-column v-slot="{ row }" label="业务" min-width="260">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border />
          <purchase-order-cell v-if="row.purchaseOrder" :order="row.purchaseOrder as any" border />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="物料" min-width="300">
          <material-cell :columns="2" :material="row.material" show-main border />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="数量·金额" min-width="120">
          <div class="flex flex-col .5 rich-cell-box">
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">数量</span>
              <span class="text-gray-800">{{ utils.formatter.number(row.purchaseQuantity, { digits: 2 }) || '-' }} {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">金额</span>
              <span class="font-bold text-orange-600">{{ utils.formatter.money(row.purchaseAmount ?? 0, { currency: order?.currency }) }}</span>
            </div>
          </div>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel title="采购汇总">
      <el-table :data="order?.entries" border empty-text="暂无条目数据" row-key="id" show-overflow-tooltip>
        <el-table-column label="ID" prop="id" width="60" />
        <el-table-column label="物料分类" prop="material.category" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
        <el-table-column label="开票品名" prop="material.invoiceName" min-width="140" />
        <el-table-column label="供应商品号" prop="material.supplierArticle" width="120" />
        <el-table-column label="客户品号" prop="material.customerArticle" width="120" />
        <el-table-column label="颜色" prop="material.color" width="80" />
        <el-table-column label="规格" prop="material.specification" width="100" />
        <el-table-column label="成分" prop="material.composition" />
        <el-table-column label="采购数量" prop="purchaseQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="采购单位" prop="material.purchaseUnit" width="80" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
        <el-table-column label="交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
        <el-table-column label="单价" prop="contractUnitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="币种" prop="currency" width="80" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
        <el-table-column label="含税总额" prop="totalAmountWithTax" width="120" align="right" :formatter="appGridFormatter.number(2)" />
      </el-table>
    </app-panel>

    <app-panel title="附加费用">
      <el-table :data="fees" border empty-text="暂无附加费用" row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{ row }" label="费用类型" width="150">
          <app-dict-render :dictionary="SysDictionary.FeeType" :value="row.feeType" text />
        </el-table-column>
        <el-table-column v-slot="{ row }" align="right" label="金额" width="150">
          <span>{{ utils.formatter.money(row.amount, { currency: order?.currency }) }}</span>
        </el-table-column>
        <el-table-column v-slot="{ row }" label="备注">
          <span>{{ row.remark || '-' }}</span>
        </el-table-column>
      </el-table>
      <div v-if="fees.length > 0" class="text-right p-2 bg-gray-50 border border-gray-200 mt-1 w-full">
        <span class="text-red-600 font-bold">费用合计：{{ utils.formatter.money(feeTotal, { currency: order?.currency }) }}</span>
      </div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import type { PurchaseScheduleDto } from '@/application/model/dto/PurchaseScheduleDto.ts';
import type { PurchaseOrderFeeDto } from '@/application/model/dto/PurchaseOrderFeeDto.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { SystemConsts } from '@/application/common/SystemConsts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import PurchaseOrderCell from '@/application/view/support/cell/PurchaseOrderCell.vue';

const props = defineProps<{
  order: PurchaseOrderDto;
}>();

const schedules = ref<PurchaseScheduleDto[]>([]);
const fees = ref<PurchaseOrderFeeDto[]>([]);

const statusTagType = computed(() => {
  const status = props.order.status;
  if (status === PurchaseOrderStatus.DRAFT.name) return 'info';
  if (status === PurchaseOrderStatus.REVIEW.name) return 'warning';
  if (status === PurchaseOrderStatus.EFFECTIVE.name) return 'success';
  if (status === PurchaseOrderStatus.REVOKED.name || status === PurchaseOrderStatus.REFUSE.name) return 'danger';
  return '';
});

const feeTotal = computed(() => fees.value.reduce((sum, r) => sum + (r.amount ?? 0), 0));

const loadData = async () => {
  if (!props.order?.id) return;
  try {
    schedules.value = await purchaseOrderApi.listSchedules(props.order.id) || [];
    fees.value = await purchaseOrderApi.listFees(props.order.id) || [];
  } catch (e) {
    console.error('加载采购单明细失败:', e);
  }
};

watch(() => props.order?.id, loadData, { immediate: true });
onMounted(loadData);
</script>