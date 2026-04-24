<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="结算编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入结算编号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.MaterialPurchaseSettlementStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="params.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="合同编号">
          <el-input v-model="params.query.contractNo" clearable placeholder="请输入合同编号" />
        </app-grid-param>
        <app-grid-param label="收料单编号">
          <el-input v-model="params.query.receiptNo" clearable placeholder="请输入收料单编号" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column fixed label="结算编号" min-width="130" prop="no" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseSettlementStatus)" />
          <el-table-column label="付款" prop="isPaid" align="center" width="60">
            <template #default="{ row }">
              <app-tag v-if="row.isPaid" type="success" size="small">已付</app-tag>
              <app-tag v-else type="info" size="small">未付</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="结算日期" prop="settlementDate" align="center" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="结算人" prop="settler" min-width="90" />
          <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
          <el-table-column label="客户" min-width="100">
            <template #default="{ row }">
              {{ row.contract?.customer?.shortName ?? row.contract?.customer?.name ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="合同编号" prop="contract.no" min-width="120" />
          <el-table-column label="币种" prop="contract.currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="物料类别" prop="contract.materialCategory" align="center" width="88" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
          <el-table-column label="收料单数" align="center" width="80">
            <template #default="{ row }">
              {{ row.receipts?.length ?? 0 }}
            </template>
          </el-table-column>
          <el-table-column label="条目数" align="center" width="64">
            <template #default="{ row }">
              {{ row.items?.length ?? 0 }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="结算总金额" min-width="120" prop="totalSettledAmount" :formatter="appGridFormatter.moneyFromRow(r => r.contract?.currency)" />
          <el-table-column align="right" label="合同附加费用" min-width="120" prop="totalContractFeeAmount" :formatter="appGridFormatter.moneyFromRow(r => r.contract?.currency)" />
          <el-table-column align="right" label="结算附加费用" min-width="120" prop="totalSettlementFeeAmount" :formatter="appGridFormatter.moneyFromRow(r => r.contract?.currency)" />
          <el-table-column align="right" label="总金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.contract?.currency)" />
          <el-table-column label="备注" min-width="140" prop="remark" />
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="更新时间" prop="updateAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="版本" prop="version" align="center" width="64" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="createEditor" title="创建采购结算单" width="500px" height="300px">
    <app-editor-view :editor="createEditor" @save="saveCreate">
      <el-form ref="createForm" :model="createEditor.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{ required: true, message: '请选择合同' }]" label="采购合同" prop="contractNo">
          <material-purchase-contract-select v-model="createEditor.data.contractNo" effective-only @select="handleSelectContract" />
        </el-form-item>
        <el-form-item v-if="contractLoading || selectedContract" label="合同信息">
          <div v-loading="contractLoading" class="min-h-14 text-sm text-gray-600 space-y-0.5">
            <template v-if="selectedContract">
              <div>供应商：{{ selectedContract.supplier?.shortName ?? '-' }}</div>
              <div>客户：{{ selectedContract.customer?.shortName ?? '-' }}</div>
              <div>物料类型：{{ SysDictionary.MaterialCategory.findLabel(selectedContract.materialCategory) }}</div>
            </template>
          </div>
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="createEditor.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-purchase-settlement-edit v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted" />
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import MaterialPurchaseContractSelect from '@/application/view/support/select/MaterialPurchaseContractSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid';
import useDataGridParams from '@/framework/util/useDataGridParams';
import useDataEditor from '@/framework/util/useDataEditor';
import { useOpenById } from '@/framework/util/useOpenById';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import { SystemConsts } from '@/application/common/SystemConsts';
import materialPurchaseSettlementApi from '@/application/api/materialPurchaseSettlementApi';
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi';
import type { MaterialPurchaseSettlementDto } from '@/application/model/dto/MaterialPurchaseSettlementDto';
import type { MaterialPurchaseSettlementQuery } from '@/application/model/query/MaterialPurchaseSettlementQuery';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto';
import MaterialPurchaseSettlementEdit from '@/application/view/domain/settlement/MaterialPurchaseSettlementEdit.vue';
import Notifier from '@/framework/util/Notifier';
import AppTag from '@/framework/component/AppTag.vue';

const { id, backToList, openById } = useOpenById();
const grid = useDataGrid<MaterialPurchaseSettlementDto>();
const params = useDataGridParams<MaterialPurchaseSettlementQuery>({});

const createEditor = useDataEditor<{ contractNo: string; contractId?: number }>();
const createForm = useTemplateRef<FormInstance>('createForm');
const selectedContract = ref<MaterialPurchaseContractDto | null>(null);
const contractLoading = ref(false);

const handleOpen = (row: MaterialPurchaseSettlementDto) => openById(row.id);

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await materialPurchaseSettlementApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSaved = () => {
  query();
};

const handleDeleted = () => {
  backToList();
  query();
};

const handleCreate = () => {
  selectedContract.value = null;
  contractLoading.value = false;
  createEditor.edit({ contractNo: '' });
};

const handleSelectContract = async (contract: MaterialPurchaseContractDto | null) => {
  createEditor.data.contractId = contract?.id;
  if (!contract?.id) {
    selectedContract.value = null;
    return;
  }
  try {
    contractLoading.value = true;
    selectedContract.value = await materialPurchaseContractApi.getById(contract.id);
  } catch {
    selectedContract.value = contract;
  } finally {
    contractLoading.value = false;
  }
};

const saveCreate = async () => {
  await createForm.value?.validate();
  if (!createEditor.data.contractId) {
    Notifier.messageWarning('请选择采购合同');
    return;
  }
  try {
    createEditor.startWriting();
    const settlement = await materialPurchaseSettlementApi.create(createEditor.data.contractId!);
    createEditor.close();
    openById(settlement.id);
  } finally {
    createEditor.finishWriting();
  }
};

query();
</script>
