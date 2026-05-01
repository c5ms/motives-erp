<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">
      <template #form>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="contractGridParams.query.supplierId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="contractGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="物料大类">
          <app-dict-select v-model="contractGridParams.query.materialCategory" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户指定">
          <el-select v-model="contractGridParams.query.isCustomerSpecified" clearable placeholder="全部">
            <el-option label="是" :value="true" />
            <el-option label="否" :value="false" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="采购原因">
          <app-dict-select v-model="contractGridParams.query.purpose" :dictionary="SysDictionary.MaterialPurchasePurpose" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="往来账户">
          <company-select v-model="contractGridParams.query.companyId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="合同状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseContractStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="结算状态">
          <app-dict-select v-model="contractGridParams.query.settlementStatus" :dictionary="SysDictionary.SettlementStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateContract()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryContract()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryContract(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="contractGrid.rows" border show-overflow-tooltip>
          <el-table-column label="合同编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenContract)" />
          <el-table-column label="往来账户" width="120">
            <template #default="{ row }">
              {{ row.company?.shortName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="供应商" prop="supplier.shortName" width="120" />
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="物料大类" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.materialCategory" text />
            </template>
          </el-table-column>
          <el-table-column label="客户指定" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isCustomerSpecified" type="warning" text>客户指定</app-tag>
              <app-tag v-else type="success" text>自主采购</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="采购原因" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialPurchasePurpose" :value="row.purpose" text />
            </template>
          </el-table-column>
          <el-table-column label="金额信息" width="250" align="right">
            <template #default="{ row }">
              <div class="leading-tight">
                <div class="flex justify-end items-center gap-1">
                  <span class="text-orange-600 font-bold">
                    {{ utils.formatter.money(row.totalAmountWithTax, { currency: row.currency }) || '-' }}
                  </span>
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="row.currency" text />
                </div>
                <div class="flex justify-end items-center gap-2 text-xs text-gray-500 mt-0.5">
                  <span>不含税: {{ utils.formatter.money(row.totalAmount, { currency: row.currency }) || '-' }}</span>
                  <span>税额: {{ utils.formatter.money(row.taxAmount, { currency: row.currency }) || '-' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="合同状态" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="结算状态" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SettlementStatus" :value="row.settlementStatus" />
            </template>
          </el-table-column>
          <el-table-column label="付款方式" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="row.paymentMethod" text />
            </template>
          </el-table-column>
          <el-table-column label="签订日期" prop="signingDate" width="100" />
          <el-table-column label="创建时间" width="100">
            <template #default="{ row }">
              {{ row.createAt ? utils.formatter.date(row.createAt, 'YYYY-MM-DD') : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group size="small">
                <el-button :disabled="!row.$action?.review" :icon="Check" type="warning" @click="handleReviewContract(row)" />
                <el-button :icon="CopyDocument" type="primary" @click="handleCopyContract(row)" />
                <el-button :disabled="!row.$action?.delete" :icon="Delete" type="danger" @click="handleDeleteContract(row)" />
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建采购合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '往来帐户必填' }]" label="往来帐户" prop="companyId">
            <company-select v-model="contractCreator.data.companyId" :disabled="contractCreator.isEdit" placeholder="请选择往来帐户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '供应商必填' }]" label="供应商" prop="supplierId">
            <supplier-select-v2 v-model="contractCreator.data.supplierId" :disabled="contractCreator.isEdit" placeholder="请选择供应商" @select="handleSupplierSelect" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '合同币种必填' }]" label="合同币种" prop="currency">
            <app-dict-select v-model="contractCreator.data.currency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" placeholder="请选择合同币种" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '物料大类必填' }]" label="物料大类" prop="materialCategory">
            <app-dict-select v-model="contractCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="contractCreator.isEdit" placeholder="请选择物料大类" />
          </el-form-item>
          <el-form-item label="客户指定" prop="isCustomerSpecified">
            <el-checkbox v-model="contractCreator.data.isCustomerSpecified">客户指定采购</el-checkbox>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '采购原因必填' }]" label="采购原因" prop="purpose">
            <app-dict-select v-model="contractCreator.data.purpose" :dictionary="SysDictionary.MaterialPurchasePurpose" :disabled="contractCreator.isEdit" placeholder="请选择采购原因" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '合同账期必填' }]" label="合同账期" prop="paymentTerm">
            <el-input v-model.trim="contractCreator.data.paymentTerm" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入合同账期" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '价格条款必填' }]" label="价格条款" prop="incoterms">
            <app-dict-select v-model="contractCreator.data.incoterms" :dictionary="SysDictionary.Incoterms" :disabled="contractCreator.isEdit" placeholder="请选择价格条款" />
          </el-form-item>
          <el-form-item label="对色光源" prop="lightSource">
            <el-input v-model.trim="contractCreator.data.lightSource" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入对色光源" />
          </el-form-item>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractCreator.data.signingPlace" :disabled="contractCreator.isEdit" clearable maxlength="50" placeholder="请输入签约地点" />
          </el-form-item>
          <el-form-item label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractCreator.data.signingDate" :disabled="contractCreator.isEdit" clearable placeholder="请选择签订日期" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" :type="ClauseType.PURCHASE_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <purchase-contract-edit v-if="!!id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { useTemplateRef, onMounted, ref, watch } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi.ts';
import purchasePositionApi from '@/application/api/purchasePositionApi.ts';
import type { MaterialPurchaseContractDto } from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type { MaterialPurchaseContractQuery } from '@/application/model/query/MaterialPurchaseContractQuery.ts';
import type { PurchasePositionDto } from '@/application/model/dto/PurchasePositionDto';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import PurchaseContractEdit from '@/application/view/domain/material/MaterialPurchaseContractEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import ClauseSelect from '@/application/view/support/select/ClauseSelect.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import type { ClauseDto } from '@/application/model/dto/ClauseDto';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import ClauseType from '@/application/model/enums/ClauseType.ts';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import utils from '@/framework/util/Utils.ts';
import { onQuickAction } from '@/framework/util/QuickActions.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppTag from '@/framework/component/AppTag.vue';
import { get } from '@vueuse/core';

const contractGrid = useDataGrid<MaterialPurchaseContractDto>();
const contractGridParams = useDataGridParams<MaterialPurchaseContractQuery>({});
const contractCreator = useDataEditor<MaterialPurchaseContractDto>();
const contractCreateForm = useTemplateRef<FormInstance>('ContractCreateForm');
const { id, backToList, openById, onBackToList } = useOpenById();

onMounted(() => {
  queryContract();
});

const queryContract = async (reset: boolean = false) => {
  try {
    reset && contractGridParams.reset();
    contractGrid.startLoading();
    const result = await materialPurchaseContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result);
  } finally {
    contractGrid.finishLoading();
  }
};

const handleDeleteContract = async (contract: MaterialPurchaseContractDto) => {
  if (!contract.$action?.delete) {
    Notifier.messageWarning('只有草稿或撤销状态的采购合同可以删除');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该采购合同吗？');
  try {
    contractGrid.startLoading();
    await materialPurchaseContractApi.delete(contract.id!);
    Notifier.messageSuccess('采购合同已删除');
    await queryContract();
  } finally {
    contractGrid.finishLoading();
  }
};

const handleCreateContract = async () => {
  contractCreator.edit({});
};

const handleSupplierSelect = (supplier: SupplierDto | null) => {
  if (!supplier || contractCreator.data?.id) {
    return;
  }
  if (supplier.paymentTerm && !contractCreator.data.paymentTerm) {
    contractCreator.data.paymentTerm = supplier.paymentTerm;
  }
  if (supplier.paymentMethod && !contractCreator.data.paymentMethod) {
    contractCreator.data.paymentMethod = supplier.paymentMethod;
  }
  if (supplier.settlementCurrency && !contractCreator.data.currency) {
    contractCreator.data.currency = supplier.settlementCurrency;
  }
};

const handleClauseChange = (clause: ClauseDto) => {
  if (clause) {
    contractCreator.data.clauseId = clause.id;
    if (clause.content) {
      contractCreator.data.clauseContent = clause.content;
    }
  } else {
    contractCreator.data.clauseId = undefined;
    contractCreator.data.clauseContent = undefined;
  }
};

const saveContract = async () => {
  await get(contractCreateForm)?.validate();
  try {
    const saveData = { ...contractCreator.data } as MaterialPurchaseContractDto;
    contractCreator.startWriting();
    const newContract = await materialPurchaseContractApi.save(saveData);
    Notifier.messageSuccess('采购合同已保存');
    contractCreator.close();
    handleOpenContract(newContract);
  } catch (e) {
    contractCreator.addError(e as Error);
  } finally {
    contractCreator.finishWriting();
  }
};

const handleOpenContract = (contract: MaterialPurchaseContractDto) => {
  openById(contract.id);
};

const handleCopyContract = (contract: MaterialPurchaseContractDto) => {
  const copyData: MaterialPurchaseContractDto = {
    supplierId: contract.supplierId,
    customerId: contract.customerId,
    companyId: contract.companyId,
    currency: contract.currency,
    materialCategory: contract.materialCategory,
    isCustomerSpecified: contract.isCustomerSpecified,
    purpose: contract.purpose,
    incoterms: contract.incoterms,
    lightSource: contract.lightSource,
    clauseId: contract.clauseId,
    clauseContent: contract.clauseContent,
    signingPlace: contract.signingPlace,
    signingDate: contract.signingDate,
    paymentTerm: contract.paymentTerm,
    paymentMethod: contract.paymentMethod,
    taxRate: contract.taxRate,
  };
  contractCreator.edit(copyData);
};

const handleReviewContract = async (contract: MaterialPurchaseContractDto) => {
  if (!contract.$action?.review) {
    Notifier.messageWarning('只有草稿或撤销状态的采购合同可以审批');
    return;
  }
  await Notifier.messageConfirm('确认提交该采购合同进行审批吗？');
  try {
    contractGrid.startLoading();
    await materialPurchaseContractApi.review(contract.id!);
    Notifier.messageSuccess('采购合同已提交审批');
    await queryContract();
  } finally {
    contractGrid.finishLoading();
  }
};

onQuickAction(SystemConsts.quick_action_create_purchase_contract, async (contractData: any) => {
  contractCreator.edit({
    supplierId: contractData.supplierId,
    customerId: contractData.customerId,
    currency: contractData.currency,
    purpose: contractData.purpose,
    materialCategory: contractData.materialCategory,
    isCustomerSpecified: contractData.isCustomerSpecified,
    paymentMethod: contractData.paymentMethod,
    paymentTerm: contractData.paymentTerm,
  });
});

onBackToList(() => queryContract());
</script>
