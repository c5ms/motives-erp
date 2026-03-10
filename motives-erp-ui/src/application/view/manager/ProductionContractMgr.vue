<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">

      <template #form>
        <app-grid-param label="生产工厂">
          <factory-select-v2 v-model="contractGridParams.query.productionFactoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="contractGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.ProductionContractStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号"/>
        </app-grid-param>
        <app-grid-param label="大货订单号">
          <el-input v-model.trim="contractGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="contractGridParams.query.styleId" clearable placeholder="全部"/>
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
              <el-button :icon="CopyDocument" circle type="primary" @click.stop="handleCopyContract(contract)"/>
              <el-button :disabled="!contract.$action?.delete" :icon="Delete" circle type="danger" @click.stop="() => handleDeleteContract(contract)"/>
            </template>
            <div class="space-y-1 text-xs">
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">生产工厂：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.productionFactory?.shortName || contract.productionFactory?.name || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">客户：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.customer?.shortName || contract.customer?.name || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">往来帐户：</span>
                <span class="font-medium text-gray-800 truncate">{{ contract.company?.name || '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">签订日期：</span>
                <span>{{ contract.signingDate ? utils.formatter.date(contract.signingDate, SystemFormats.date) : '-' }}</span>
              </div>
              <div class="flex items-center gap-1">
                <span class="text-gray-500 w-18 shrink-0">总加工数量：</span>
                <span>{{ contract.totalQuantity != null ? utils.formatter.number(contract.totalQuantity, {digits: 0}) : '-' }}</span>
              </div>
            </div>
            <template #footer>
              <div class="space-y-1">
                <div class="flex items-center gap-1 mb-1">
                  <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contract.status"/>
                  <app-dict-render :dictionary="BizDictionary.Currency" :value="contract.paymentCurrency"/>
                  <app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="contract.paymentMethod" plain/>
                </div>
                <div class="bg-linear-to-r from-blue-50 to-indigo-50 rounded p-1.5 mb-1 border border-gray-100">
                  <div class="flex justify-between items-center mb-0.5">
                    <span class="text-xs text-gray-600">含税总金额</span>
                    <span class="text-sm font-bold text-orange-600">{{ contract.totalAmountWithTax != null ? utils.formatter.money(contract.totalAmountWithTax, {currency: contract.paymentCurrency}) : (contract.totalAmount != null ? utils.formatter.money(contract.totalAmount, {currency: contract.paymentCurrency}) : '-') }}</span>
                  </div>
                  <div class="flex justify-between items-center text-xs text-gray-500">
                    <span>不含税：{{ contract.totalAmount != null ? utils.formatter.money(contract.totalAmount, {currency: contract.paymentCurrency}) : '-' }}</span>
                    <span>税额：{{ contract.taxAmount != null ? utils.formatter.money(contract.taxAmount, {currency: contract.paymentCurrency}) : '-' }}</span>
                  </div>
                </div>
                <div class="flex justify-between items-center text-xs text-gray-500">
                  <span>收款工厂：{{ contract.paymentFactory?.name || '-' }}</span>
                  <span>创建于 {{ contract.createAt ? utils.formatter.date(contract.createAt, SystemFormats.date) : '' }}</span>
                </div>
              </div>
            </template>
          </app-panel>
        </div>
        <div v-if="contractGrid.rows.length === 0" class="text-center py-12 text-gray-400">
          <el-empty description="暂无加工合同数据"/>
        </div>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建加工合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class=" p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'往来帐户必填'}]" label="往来帐户" prop="companyId">
            <company-select v-model="contractCreator.data.companyId" :disabled="contractCreator.isEdit" placeholder="请选择往来帐户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'收款工厂必填'}]" label="收款工厂" prop="paymentFactoryId">
            <factory-select-v2 v-model="contractCreator.data.paymentFactoryId" :disabled="contractCreator.isEdit" placeholder="请选择收款工厂" @select="handlePaymentFactorySelect"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'生产工厂必填'}]" label="生产工厂" prop="productionFactoryId">
            <factory-select-v2 v-model="contractCreator.data.productionFactoryId" :disabled="contractCreator.isEdit" placeholder="请选择生产工厂" @select="handleProductionFactorySelect"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractCreator.data.signingPlace" :disabled="contractCreator.isEdit" clearable maxlength="50" placeholder="请输入签约地点"/>
          </el-form-item>
          <el-form-item label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractCreator.data.signingDate" :disabled="contractCreator.isEdit" format="YYYY-MM-DD" placeholder="请选择签订日期" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="税率" prop="taxRate">
            <el-input type="number" v-model="contractCreator.data.taxRate" :controls="false" :disabled="contractCreator.isEdit" :max="100" :min="0" align="left" placeholder="请输入税率"/>
          </el-form-item>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="contractCreator.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :disabled="contractCreator.isEdit" clearable placeholder="请选择付款方式"/>
          </el-form-item>
          <el-form-item label="付款币种" prop="paymentCurrency">
            <app-dict-select v-model="contractCreator.data.paymentCurrency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" clearable placeholder="请选择付款币种"/>
          </el-form-item>
          <el-form-item label="付款期限" prop="paymentTerm">
            <el-input v-model.trim="contractCreator.data.paymentTerm" :disabled="contractCreator.isEdit" clearable maxlength="100" placeholder="请输入付款期限"/>
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" :type="ClauseType.PRODUCTION_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-contract-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Check, CopyDocument, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionContractApi from '@/application/api/productionContractApi.ts';
import type {ProductionContractDto} from '@/application/model/dto/ProductionContractDto';
import type {ProductionContractQuery} from '@/application/model/query/ProductionContractQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ProductionContractEdit from "@/application/view/domain/production/ProductionContractEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {ClauseDto} from "@/application/model/dto/ClauseDto"
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import utils from "@/framework/util/Utils.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import {onQuickAction} from "@/framework/util/QuickActions.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const contractGrid = useDataGrid<ProductionContractDto>();
const contractGridParams = useDataGridParams<ProductionContractQuery>({})
const contractCreator = useDataEditor<ProductionContractDto>();

const contractCreateForm = useTemplateRef<FormInstance>('ContractCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryContract = async (reset: boolean = false) => {
  try {
    reset && contractGridParams.reset();
    contractGrid.startLoading();
    const result = await productionContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result)
  } finally {
    contractGrid.finishLoading();
  }
};

const handleDeleteContract = async (contract: ProductionContractDto) => {
  if (!contract.$action?.delete) {
    Notifier.messageWarning('只有草稿或撤销状态的加工合同可以删除');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该加工合同吗？');
  try {
    contractGrid.startLoading();
    await productionContractApi.delete(contract.id!);
    Notifier.messageSuccess('加工合同已删除');
    await queryContract();
  } finally {
    contractGrid.finishLoading();
  }
};

const handleCreateContract = async () => {
  contractCreator.edit({
    taxRate: 13,
    signingDate: utils.formatter.date(new Date(), SystemFormats.date),
  });
};

onQuickAction<any>(SystemDefaults.QUICK_ACTION_CREATE_PRODUCTION_CONTRACT, (data) => {
    contractCreator.edit({
      taxRate: 13,
      paymentCurrency: data?.currency ?? SystemDefaults.currency,
      productionFactoryId: data?.factoryId,
      paymentFactoryId: data?.factoryId,
      customerId: data?.customerId,
      signingDate: utils.formatter.date(new Date(), SystemFormats.date),
    });
  }
);

const handleCopyContract = async (contract: ProductionContractDto) => {
  try {
    const fullContract = await productionContractApi.getById(contract.id!);

    contractCreator.edit({
      productionFactoryId: fullContract.productionFactoryId,
      customerId: fullContract.customerId,
      companyId: fullContract.companyId,
      clauseId: fullContract.clauseId,
      clauseContent: fullContract.clauseContent,
      signingPlace: fullContract.signingPlace,
      signingDate: fullContract.signingDate,
      taxRate: fullContract.taxRate,
      paymentMethod: fullContract.paymentMethod,
      paymentFactoryId: fullContract.paymentFactoryId,
      paymentCurrency: fullContract.paymentCurrency,
      paymentTerm: fullContract.paymentTerm,
      status: ProductionContractStatus.DRAFT.name,
    });
  } catch (e) {
    console.error('复制加工合同失败:', e);
    Notifier.messageError('复制加工合同失败');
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

const handlePaymentFactorySelect = (factory: any) => {
  if (factory?.paymentMethod) {
    contractCreator.data.paymentMethod = factory.paymentMethod;
  }
  if (factory?.paymentTerm) {
    contractCreator.data.paymentTerm = factory.paymentTerm;
  }
  if (!contractCreator.data.productionFactoryId) {
    contractCreator.data.productionFactoryId = factory.id;
  }
};

const handleProductionFactorySelect = (factory: any) => {
  // 生产工厂选择时的处理逻辑
};

const saveContract = async () => {
  await get(contractCreateForm)?.validate();
  try {
    const saveData = {...contractCreator.data} as ProductionContractDto;
    contractCreator.startWriting();
    const newContract = await productionContractApi.save(saveData);
    Notifier.messageSuccess("加工合同已保存")
    contractCreator.close();
    handleOpenContract(newContract);
  } catch (e) {
    contractCreator.addError(e as Error);
  } finally {
    contractCreator.finishWriting();
  }
};

const handleOpenContract = (contract: ProductionContractDto) => {
  openById(contract.id)
};

onBackToList(() => queryContract())
</script>
