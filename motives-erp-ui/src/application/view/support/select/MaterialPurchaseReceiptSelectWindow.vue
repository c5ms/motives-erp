<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择收料单">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="receiptGrid" pagination query-form-label-width="5em" show-query-form @query="queryReceipt">
        <template #form>
          <app-grid-param label="收料单编号">
            <el-input v-model="receiptGridParams.query.no" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="收料日期">
            <el-date-picker v-model="receiptGridParams.query.receiveDateStart" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="开始日期" />
          </app-grid-param>
          <app-grid-param label="至">
            <el-date-picker v-model="receiptGridParams.query.receiveDateEnd" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="结束日期" />
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="receiptGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseReceiptStatus" placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryReceipt()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryReceipt(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="receiptGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectReceipt">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="收料单编号" prop="no" width="140" :formatter="appGridFormatter.link(handleSelectReceipt)" />
            <el-table-column label="合同编号" prop="contract.no" width="140" />
            <el-table-column label="供应商" prop="supplier.shortName" width="150" />
            <el-table-column label="物料类型" prop="materialCategory" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
            <el-table-column label="收料日期" prop="receiveDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
            <el-table-column label="收料人" prop="receiver" width="100" />
            <el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseReceiptStatus)" />
            <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
          </el-table>
        </template>
      </app-grid-view>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { watch } from 'vue';
import { RefreshLeft, Search } from '@element-plus/icons-vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import materialPurchaseReceiptApi from '@/application/api/materialPurchaseReceiptApi.ts';
import type { MaterialPurchaseReceiptDto } from '@/application/model/dto/MaterialPurchaseReceiptDto';
import type { MaterialPurchaseReceiptQuery } from '@/application/model/query/MaterialPurchaseReceiptQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import MaterialPurchaseReceiptStatus from '@/application/model/enums/MaterialPurchaseReceiptStatus.ts';
import { SystemConsts } from '@/application/common/SystemConsts';

const emits = defineEmits<{
  change: [receipt: MaterialPurchaseReceiptDto | null];
}>();

const visible = defineModel<boolean>();

const props = withDefaults(
  defineProps<{
    effectiveOnly?: boolean;
  }>(),
  {
    effectiveOnly: true,
  },
);

const receiptGrid = useDataGrid<MaterialPurchaseReceiptDto>();
const receiptGridParams = useDataGridParams<MaterialPurchaseReceiptQuery>({});

const queryReceipt = async (reset = false) => {
  try {
    reset && receiptGridParams.reset();
    if (props.effectiveOnly) {
      receiptGridParams.query.status = MaterialPurchaseReceiptStatus.EFFECTIVE.name;
    }
    receiptGrid.startLoading();
    const result = await materialPurchaseReceiptApi.query(receiptGridParams.query, receiptGrid.pagination);
    receiptGrid.updatePage(result);
  } finally {
    receiptGrid.finishLoading();
  }
};

const handleSelectReceipt = (row: MaterialPurchaseReceiptDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryReceipt();
  }
});
</script>
