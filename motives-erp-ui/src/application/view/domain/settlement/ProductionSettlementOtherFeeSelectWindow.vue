<template>
  <el-dialog v-model="visible" append-to-body title="选择登记费用" width="70%" @close="handleClose">
    <div class="p-2 h-[60vh]">
      <app-grid-view :grid="feeGrid" pagination show-query-form @query="queryFees">
        <template #form>
          <app-grid-param label="费用编号">
            <el-input v-model="feeGridParams.query.no" clearable placeholder="请输入费用编号" />
          </app-grid-param>
          <app-grid-param label="费用类型">
            <app-dict-select v-model="feeGridParams.query.feeType" :dictionary="SysDictionary.FeeType" placeholder="全部" clearable />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryFees()">查询</el-button>
          <el-button :icon="RefreshLeft" @click="queryFees(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="feeGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelect">
            <el-table-column label="费用编号" prop="no" width="120" :formatter="appGridFormatter.link(handleSelect)" />
            <el-table-column label="费用类型" prop="feeType" width="100" :formatter="appGridFormatter.dict(SysDictionary.FeeType)" />
            <el-table-column label="金额" prop="amount" width="100" align="right">
              <template #default="{ row }">
                {{ utils.formatter.money(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column label="付款状态" width="80" align="center">
              <template #default="{ row }">
                <app-tag v-if="row.isPaid" type="success" text>已付款</app-tag>
                <app-tag v-else type="warning" text>未付款</app-tag>
              </template>
            </el-table-column>
            <el-table-column label="收款方" width="100">
              <template #default="{ row }">
                {{ row.factoryName || '-' }}
              </template>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="200" />
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import productionSettlementApi from '@/application/api/productionSettlementApi';
import SysDictionary from '@/application/dictionary/SysDictionary';
import utils from '@/framework/util/Utils';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto';

const emits = defineEmits<{ selected: [fee: OtherFeeDto] }>();
const visible = defineModel<boolean>();
const props = defineProps<{ settlementId: number }>();

const feeGrid = useDataGrid<OtherFeeDto>();
const feeGridParams = useDataGridParams<{ no?: string; feeType?: string }>({});
const availableFees = ref<OtherFeeDto[]>([]);

const queryFees = async (reset = false) => {
  try {
    if (reset) feeGridParams.reset();
    feeGrid.startLoading();
    const fees = await productionSettlementApi.listAvailableOtherFees(props.settlementId);
    availableFees.value = fees;
    let filtered = fees;
    if (feeGridParams.query.no) {
      filtered = filtered.filter(f => f.no?.includes(feeGridParams.query.no!));
    }
    if (feeGridParams.query.feeType) {
      filtered = filtered.filter(f => f.feeType === feeGridParams.query.feeType);
    }
    feeGrid.updatePage({ items: filtered, total: filtered.length });
  } finally {
    feeGrid.finishLoading();
  }
};

const handleSelect = (row: OtherFeeDto) => {
  emits('selected', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) queryFees();
});
</script>