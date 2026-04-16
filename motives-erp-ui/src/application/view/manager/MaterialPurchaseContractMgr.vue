<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">

      <template #form>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="contractGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="contractGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="物料大类">
          <app-dict-select v-model="contractGridParams.query.materialCategory" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户指定">
          <el-select v-model="contractGridParams.query.isCustomerSpecified" clearable placeholder="全部">
            <el-option label="是" :value="true"/>
            <el-option label="否" :value="false"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="采购原因">
          <app-dict-select v-model="contractGridParams.query.purpose" :dictionary="SysDictionary.MaterialPurchasePurpose" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="往来账户">
          <company-select v-model="contractGridParams.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="合同状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseContractStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="结算状态">
          <app-dict-select v-model="contractGridParams.query.settlementStatus" :dictionary="SysDictionary.SettlementStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号"/>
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
        <div class="grid grid-cols-3 xl:grid-cols-4 2xl:grid-cols-5 3xl:grid-cols-6 gap-1 p-1">
          <app-panel v-for="contract in contractGrid.rows" :key="contract.id" interactive @click="() => handleOpenContract(contract)">
            <template #title>{{ contract.no }}</template>
            <template #buttons>
              <el-button :disabled="!contract.$action?.review" :icon="Check" circle type="warning" @click.stop="() => handleReviewContract(contract)"/>
              <el-button :icon="CopyDocument" circle type="primary" @click.stop="handleCopyContract(contract)"/>
              <el-button :disabled="!contract.$action?.delete" :icon="Delete" circle type="danger" @click.stop="() => handleDeleteContract(contract)"/>
            </template>
            <div class="space-y-1 text-xs">
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">供应商：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.supplier?.shortName || contract.supplier?.name || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">客户：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.customer?.shortName || contract.customer?.name || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">物料大类：</span>
                <span>{{ SysDictionary.MaterialCategory.findLabel(contract.materialCategory!) }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">客户指定：</span>
                <span>{{ contract.isCustomerSpecified ? '客户指定' : '自主采购' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">采购原因：</span>
                <span>{{ SysDictionary.MaterialPurchasePurpose.findLabel(contract.purpose!) }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">往来账户：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.company?.name || '-' }}</span>
              </div>
            </div>
            <template #footer>
              <div class="space-y-1">
                <div class="flex items-center gap-1 mb-1">
                  <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="contract.status"/>
                  <app-dict-render :dictionary="SysDictionary.SettlementStatus" :value="contract.settlementStatus"/>
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="contract.currency"/>
                  <app-dict-render :dictionary="SysDictionary.MaterialPurchasePurpose" :value="contract.purpose"/>
                  <app-tag v-if="contract.isCustomerSpecified">客户指定</app-tag>
                  <app-tag v-if="!contract.isCustomerSpecified">自主采购</app-tag>
                  <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contract.materialCategory"/>
                </div>
                <div class="bg-linear-to-r from-blue-50 to-indigo-50 rounded p-1.5 mb-1 border border-gray-100">
                  <div class="flex justify-between items-center mb-0.5">
                    <span class="text-xs text-gray-600">含税总金额</span>
                    <span class="text-sm font-bold text-orange-600">{{ contract.totalAmountWithTax != null ? utils.formatter.money(contract.totalAmountWithTax, {currency: contract.currency}) : '-' }}</span>
                  </div>
                  <div class="flex justify-between items-center text-xs text-gray-500">
                    <span>不含税：{{ contract.totalAmount != null ? utils.formatter.money(contract.totalAmount, {currency: contract.currency}) : '-' }}</span>
                    <span>税额：{{ contract.taxAmount != null ? utils.formatter.money(contract.taxAmount, {currency: contract.currency}) : '-' }}</span>
                  </div>
                </div>
                <div class="flex justify-between items-center text-xs text-gray-500">
                  <div class="flex items-center gap-2">
                    <span>付款方式：<app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="contract.paymentMethod" plain/></span>
                  </div>
                  <span>创建于 {{ contract.createAt ? utils.formatter.date(contract.createAt, SystemConsts.format_date) : '' }}</span>
                </div>
              </div>
            </template>
          </app-panel>
        </div>
        <div v-if="contractGrid.rows.length === 0" class="text-center py-12 text-gray-400">
          <el-empty description="暂无采购合同数据"/>
        </div>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建采购合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class=" p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'往来帐户必填'}]" label="往来帐户" prop="companyId">
            <company-select v-model="contractCreator.data.companyId" :disabled="contractCreator.isEdit" placeholder="请选择往来帐户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId">
            <supplier-select-v2 v-model="contractCreator.data.supplierId" :disabled="contractCreator.isEdit" placeholder="请选择供应商" @select="handleSupplierSelect"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'合同币种必填'}]" label="合同币种" prop="currency">
            <app-dict-select v-model="contractCreator.data.currency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" placeholder="请选择合同币种"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'物料大类必填'}]" label="物料大类" prop="materialCategory">
            <app-dict-select v-model="contractCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="contractCreator.isEdit" placeholder="请选择物料大类"/>
          </el-form-item>
          <el-form-item label="客户指定" prop="isCustomerSpecified">
            <el-checkbox v-model="contractCreator.data.isCustomerSpecified">客户指定采购</el-checkbox>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'采购原因必填'}]" label="采购原因" prop="purpose">
            <app-dict-select v-model="contractCreator.data.purpose" :dictionary="SysDictionary.MaterialPurchasePurpose" :disabled="contractCreator.isEdit" placeholder="请选择采购原因"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'合同账期必填'}]" label="合同账期" prop="paymentTerm">
            <el-input v-model.trim="contractCreator.data.paymentTerm" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入合同账期"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'价格条款必填'}]" label="价格条款" prop="incoterms">
            <app-dict-select v-model="contractCreator.data.incoterms" :dictionary="BizDictionary.Incoterms" :disabled="contractCreator.isEdit" placeholder="请选择价格条款"/>
          </el-form-item>
          <el-form-item label="对色光源" prop="lightSource">
            <el-input v-model.trim="contractCreator.data.lightSource" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入对色光源"/>
          </el-form-item>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractCreator.data.signingPlace" :disabled="contractCreator.isEdit" clearable maxlength="50" placeholder="请输入签约地点"/>
          </el-form-item>
          <el-form-item label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractCreator.data.signingDate" :disabled="contractCreator.isEdit" clearable placeholder="请选择签订日期" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" :type="ClauseType.PURCHASE_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <purchase-contract-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef, onMounted, ref, watch} from "vue";
import type {FormInstance} from "element-plus";
import {Check, CopyDocument, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi.ts';
import purchaseRoleApi from "@/application/api/purchaseRoleApi.ts";
import type {MaterialPurchaseContractDto} from '@/application/model/dto/MaterialPurchaseContractDto.ts';
import type {MaterialPurchaseContractQuery} from '@/application/model/query/MaterialPurchaseContractQuery.ts';
import type {PurchaseRoleDto} from "@/application/model/dto/PurchaseRoleDto";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import PurchaseContractEdit from "@/application/view/domain/material/MaterialPurchaseContractEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {ClauseDto} from "@/application/model/dto/ClauseDto";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import { SystemConsts } from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import {onQuickAction} from "@/framework/util/QuickActions.ts";
import type {SupplierDto} from "@/application/model/dto/SupplierDto"
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";

const contractGrid = useDataGrid<MaterialPurchaseContractDto>();
const contractGridParams = useDataGridParams<MaterialPurchaseContractQuery>({})
const contractCreator = useDataEditor<MaterialPurchaseContractDto>();
const contractCreateForm = useTemplateRef<FormInstance>('ContractCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

onMounted(() => {
  queryContract()
})

const queryContract = async (reset: boolean = false) => {
  try {
    reset && contractGridParams.reset();
    contractGrid.startLoading();
    const result = await materialPurchaseContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result)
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
    const saveData = {...contractCreator.data} as MaterialPurchaseContractDto;
    contractCreator.startWriting();
    const newContract = await materialPurchaseContractApi.save(saveData);
    Notifier.messageSuccess("采购合同已保存")
    contractCreator.close();
    handleOpenContract(newContract);
  } catch (e) {
    contractCreator.addError(e as Error);
  } finally {
    contractCreator.finishWriting();
  }
};

const handleOpenContract = (contract: MaterialPurchaseContractDto) => {
  openById(contract.id)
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
})


onBackToList(() => queryContract())
</script>

