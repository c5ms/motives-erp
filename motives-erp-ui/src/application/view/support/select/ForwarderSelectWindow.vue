<template>
  <el-dialog v-model="visible" append-to-body width="80%" title="选择货代公司" @close="handleClose">
    <div class="p-2 size-full h-[70vh]">
      <app-grid-view :grid="forwarderGrid" pagination query-form-label-width="5em" show-query-form @query="queryForwarder">
        <template #form>
          <app-grid-param label="名称">
            <el-input v-model="forwarderGridParams.query.name" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="简称">
            <el-input v-model="forwarderGridParams.query.shortName" clearable>
              <template #prepend>包含</template>
            </el-input>
          </app-grid-param>
          <app-grid-param label="状态">
            <app-dict-select v-model="forwarderGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
          </app-grid-param>
        </template>

        <template #buttons>
          <el-button :icon="Search" type="primary" @click="queryForwarder()">查询</el-button>
          <el-button :icon="RefreshLeft" type="primary" @click="queryForwarder(true)">重置</el-button>
        </template>

        <template #data>
          <el-table :data="forwarderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleSelectForwarder">
            <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleSelectForwarder)" />
            <el-table-column label="简称" prop="shortName" width="150" />
            <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
            <el-table-column label="电话" prop="phone" width="130" />
            <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" />
            <el-table-column label="付款账期" prop="paymentTerm" width="100" show-overflow-tooltip />
            <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
            <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip />
            <el-table-column label="帐号" prop="bankAccount" width="130" show-overflow-tooltip />
            <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip />
            <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
            <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" />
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
import forwarderApi from '@/application/api/forwarderApi.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto';
import type { ForwarderQuery } from '@/application/model/query/ForwarderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';

const emits = defineEmits<{
  change: [forwarder: ForwarderDto | null];
}>();

const visible = defineModel<boolean>();

const forwarderGrid = useDataGrid<ForwarderDto>();
const forwarderGridParams = useDataGridParams<ForwarderQuery>({});

const queryForwarder = async (reset: boolean = false) => {
  try {
    reset && forwarderGridParams.reset();
    forwarderGridParams.query.status = PartnerStatus.ENABLED.name;
    forwarderGrid.startLoading();
    const result = await forwarderApi.query(forwarderGridParams.query, forwarderGrid.pagination);
    forwarderGrid.updatePage(result);
  } finally {
    forwarderGrid.finishLoading();
  }
};

const handleSelectForwarder = (row: ForwarderDto) => {
  emits('change', row);
  visible.value = false;
};

const handleClose = () => {
  visible.value = false;
};

watch(visible, newVal => {
  if (newVal) {
    queryForwarder();
  }
});
</script>
