<template>
  <el-dialog v-model="visible" append-to-body width="80%" @close="handleClose" title="选择供应商">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="supplierGrid" pagination query-form-label-width="5em" show-query-form @query="querySupplier">
        <template #form>
          <app-grid-param label="名称">
            <el-input v-model="supplierGridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="简称">
            <el-input v-model="supplierGridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="supplierGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="querySupplier()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="querySupplier(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="supplierGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectSupplier">
            <el-table-column label="#" prop="id" width="60" />
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelectSupplier)" />
            <el-table-column label="简称" prop="shortName" width="150" />
            <el-table-column label="代码" prop="code" width="100" />
            <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
            <el-table-column label="地域" prop="region" width="80" :formatter="appGridFormatter.dict(SysDictionary.Region)" />
            <el-table-column label="电话" prop="phone" width="130" />
            <el-table-column label="大货" prop="isBulk" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
            <el-table-column label="样品" prop="isSample" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
            <el-table-column label="面料" prop="isFabric" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
            <el-table-column label="辅料" prop="isAccessory" align="center" width="70" :formatter="appGridFormatter.onTrue('是', 'success')" />
            <el-table-column label="预付定金" prop="requiresAdvancePayment" align="center" width="80" :formatter="appGridFormatter.onTrue('需要', 'success')" />
            <el-table-column label="预付比例" prop="advancePaymentRatio" align="center" width="90">
              <template #default="{ row }">
                {{ row.advancePaymentRatio != null ? row.advancePaymentRatio.toFixed(2) + '%' : '-' }}
              </template>
            </el-table-column>
            <el-table-column label="GRS" prop="isGrsCertification" align="center" width="70" :formatter="appGridFormatter.onTrue('有', 'success')" />
            <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" />
            <el-table-column label="付款账期" prop="paymentTerm" width="100" show-overflow-tooltip />
            <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
            <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip />
            <el-table-column label="帐号" prop="bankAccount" width="130" show-overflow-tooltip />
            <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip />
            <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
            <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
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
import supplierApi from '@/application/api/supplierApi.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';
import type { SupplierQuery } from '@/application/model/query/SupplierQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const emits = defineEmits<{
  change: [supplier: SupplierDto | null];
}>();

const visible = defineModel<boolean>();

const supplierGrid = useDataGrid<SupplierDto>();
const supplierGridParams = useDataGridParams<SupplierQuery>({});

const querySupplier = async (reset: boolean = false) => {
  try {
    reset && supplierGridParams.reset();
    // supplierGridParams.query.status = PartnerStatus.ENABLED.name
    supplierGrid.startLoading();
    const result = await supplierApi.query(supplierGridParams.query, supplierGrid.pagination);
    supplierGrid.updatePage(result);
  } finally {
    supplierGrid.finishLoading();
  }
};

const handleSelectSupplier = (row: SupplierDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    querySupplier();
  }
});
</script>
