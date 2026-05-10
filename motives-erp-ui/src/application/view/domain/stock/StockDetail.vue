<template>
  <app-window v-model="show" height="85%" title="库存详情" width="1000px" @close="handleClose">
    <div v-if="detail.isLoading" class="text-center py-12">加载中...</div>
    <div v-else-if="detail.isReady && detail.data" class="space-y-4 p-4">
      <app-panel title="库存信息" :icon="House">
        <el-descriptions :column="2" border label-width="7em">
          <el-descriptions-item label="库存ID">{{ detail.data.id }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.StockStatus" :value="detail.data.status" />
          </el-descriptions-item>
          <el-descriptions-item label="类型">
            <app-dict-render :dictionary="SysDictionary.StockType" :value="detail.data.stockType" />
          </el-descriptions-item>
          <el-descriptions-item label="出清">
            <app-tag v-if="detail.data.status === 'EMPTY'" type="warning">已出清</app-tag>
            <app-tag v-else type="success">未出清</app-tag>
          </el-descriptions-item>
          <!-- 样衣库存特殊字段 -->
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="入库单号">
            <el-button v-if="detail.data.inboundNo" type="primary" link @click="openInboundDetail">{{ detail.data.inboundNo }}</el-button>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="款式">
            {{ detail.data.style?.styleName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="颜色">
            {{ detail.data.color || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="尺码">
            {{ detail.data.size || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="成分描述" :span="2">
            {{ detail.data.composition || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="样衣类型">
            <app-dict-render :dictionary="SysDictionary.SampleGarmentType" :value="detail.data.sampleGarmentType" />
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="客户">
            {{ detail.data.customer?.shortName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="存放位置">
            {{ detail.data.warehouse?.name || '-' }}
          </el-descriptions-item>
          <!-- 物料库存字段 -->
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="供应商">
            <supplier-cell v-if="detail.data.supplier" :supplier="detail.data.supplier" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="工厂">
            <factory-cell v-if="detail.data.factory" :factory="detail.data.factory" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="相关业务" :span="2">
            <div v-if="detail.data.bulkOrder || detail.data.purchaseRequest" class="space-y-1">
              <bulk-order-cell v-if="detail.data.bulkOrder" :bulk-order="detail.data.bulkOrder" show-biz-type />
              <purchase-request-cell v-if="detail.data.purchaseRequest" :order="detail.data.purchaseRequest" />
            </div>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="物料" :span="2">
            <material-cell v-if="detail.data.material" :material="detail.data.material" :columns="2" show-main show-others />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="总数量">
            <span class="font-semibold">{{ formatNumber(detail.data.totalQty) }}{{ unitLabel(detail.data.material?.purchaseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="可用数量">
            <span class="font-semibold text-orange-600">{{ formatNumber(detail.data.availableQty) }}{{ unitLabel(detail.data.material?.purchaseUnit) }}</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType !== 'SAMPLE_GARMENT'" label="总量(基本)">
            <span>{{ formatNumber((detail.data.totalQty ?? 0) * (detail.data.material?.conversionRate ?? 1)) }}{{ unitLabel(detail.data.material?.baseUnit) }}</span>
          </el-descriptions-item>
          <!-- 样衣库存数量 -->
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="总数量">
            <span class="font-semibold">{{ formatNumber(detail.data.totalQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item v-if="detail.data.stockType === 'SAMPLE_GARMENT'" label="可用数量">
            <span class="font-semibold text-orange-600">{{ formatNumber(detail.data.availableQty) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="成本价">{{ formatMoney(detail.data.unitPrice) }}</el-descriptions-item>
          <el-descriptions-item label="总成本">{{ formatMoney(detail.data.totalValue) }}</el-descriptions-item>
          <el-descriptions-item label="入库时间">
            {{ detail.data.stockInTime ? utils.formatter.date(detail.data.stockInTime, SystemConsts.format_datetime) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="出库时间">
            {{ detail.data.stockOutTime ? utils.formatter.date(detail.data.stockOutTime, SystemConsts.format_datetime) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel title="库存交易记录" :icon="List">
        <el-table :data="transactionRows" border empty-text="暂无交易记录" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="70" align="center" />
          <el-table-column label="库存影响" prop="direction" width="80">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.StockTransactionType" :value="row.direction" />
            </template>
          </el-table-column>
          <el-table-column label="业务场景" prop="operation" width="100">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.StockTransactionBiz" :value="row.operation" />
            </template>
          </el-table-column>
          <el-table-column label="变更数量" prop="changeQty" align="right">
            <template #default="{ row }">
              <span :class="(row.changeQty ?? 0) >= 0 ? 'text-green-600' : 'text-red-600'">
                {{ formatNumber(row.changeQty) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="业务日期" prop="businessDate" width="120">
            <template #default="{ row }">
              {{ row.businessDate ? utils.formatter.date(row.businessDate, SystemConsts.format_date) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作时间" prop="transactionTime" width="170">
            <template #default="{ row }">
              {{ row.transactionTime ? utils.formatter.date(row.transactionTime, SystemConsts.format_datetime) : '-' }}
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
    <div v-else-if="!detail.isLoading" class="text-center py-12 text-gray-500">库存不存在</div>

    <sample-garment-inbound-detail v-model="showInboundDetail" :inbound-id="selectedInboundId" />
  </app-window>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { House, List } from '@element-plus/icons-vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import type { StockDto } from '@/application/model/dto/StockDto.ts';
import type { StockTransactionDto } from '@/application/model/dto/StockTransactionDto.ts';
import stockApi from '@/application/api/stockApi.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import SupplierCell from '@/application/view/support/cell/SupplierCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import PurchaseRequestCell from '@/application/view/support/cell/PurchaseRequestCell.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppTag from '@/framework/component/AppTag.vue';
import SampleGarmentInboundDetail from '@/application/view/domain/stock/components/SampleGarmentInboundDetail.vue';

const props = defineProps<{
  modelValue: boolean;
  stockId?: number;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
}>();

const show = ref(props.modelValue);
watch(
  () => props.modelValue,
  v => (show.value = v),
);
watch(show, v => emits('update:modelValue', v));

const detail = useDataDetail<StockDto>();
const transactionRows = ref<StockTransactionDto[]>([]);
const showInboundDetail = ref(false);
const selectedInboundId = ref<number | undefined>();

const openInboundDetail = () => {
  if (detail.data?.inboundId) {
    selectedInboundId.value = detail.data.inboundId;
    showInboundDetail.value = true;
  }
};

const formatMoney = (amount?: number | null) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, { currency: 'CNY', digits: 2 });
};

const formatNumber = (value?: number | null) => {
  if (value == null) return '-';
  return utils.formatter.number(value, { digits: 2 });
};

const unitLabel = (code?: string | null) => {
  if (!code) return '';
  return bizDictionary.MaterialUnit.findLabel(code) || code;
};

const loadDetail = async () => {
  if (!props.stockId) return;
  try {
    detail.startLoading();
    const [stock, transactions] = await Promise.all([stockApi.getById(props.stockId), stockApi.listTransactions(props.stockId)]);
    detail.load(stock);
    transactionRows.value = transactions ?? [];
  } finally {
    detail.finishLoading();
  }
};

const handleClose = () => {
  show.value = false;
};

watch(
  [() => props.modelValue, () => props.stockId],
  ([modelVal, id]) => {
    if (modelVal && id) {
      loadDetail();
    }
  },
  { immediate: true },
);
</script>
