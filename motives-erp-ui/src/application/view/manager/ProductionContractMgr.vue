<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select-v2 v-model="contractGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="contractGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.ProductionContractStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateContract()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryContract()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryContract(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="contractGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleOpenContract)" label="合同编号" prop="no" width="140"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="150"/>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="公司抬头" prop="companyProfile.name" width="150"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="签订日期" prop="signingDate" width="100"/>
          <el-table-column :formatter="appGridFormatter.number()" align="right" label="总加工数量" prop="totalQuantity" width="100"/>
          <el-table-column v-slot="{row}" align="right" label="总金额" prop="totalAmount" width="120">
            <span>{{ row.totalAmountWithTax != null ? formatMoney(row.totalAmountWithTax, row.paymentCurrency) : (row.totalAmount != null ? formatMoney(row.totalAmount, row.paymentCurrency) : '-') }}</span>
          </el-table-column>
          <el-table-column label="付款方式" prop="paymentMethod" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
          <el-table-column label="付款币种" prop="paymentCurrency" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="收款工厂" prop="receivingFactory.name" width="120"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionContractStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="160">
            <el-button-group>
              <el-button :icon="Copy" type="primary" @click="handleCopyContract(row)"/>
              <el-button :disabled="!ProductionContractService.canDelete(row)" :icon="Delete" type="danger" @click="handleDeleteContract(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建加工合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class=" p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'公司抬头必填'}]" label="公司抬头" prop="companyProfileId">
            <company-profile-select v-model="contractCreator.data.companyProfileId" :disabled="contractCreator.isEdit" placeholder="请选择公司抬头"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'加工厂必填'}]" label="加工厂" prop="factoryId">
            <factory-select-v2 v-model="contractCreator.data.factoryId" :disabled="contractCreator.isEdit" placeholder="请选择加工厂"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractCreator.data.signingPlace" :disabled="contractCreator.isEdit" clearable maxlength="50" placeholder="请输入签约地点"/>
          </el-form-item>
          <el-form-item label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractCreator.data.signingDate" :disabled="contractCreator.isEdit" format="YYYY-MM-DD" placeholder="请选择签订日期"  type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="税率" prop="taxRate">
            <el-input-number v-model="contractCreator.data.taxRate" :controls="false" :disabled="contractCreator.isEdit" :max="100" :min="0" align="left" placeholder="请输入税率"/>
          </el-form-item>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="contractCreator.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :disabled="contractCreator.isEdit" clearable placeholder="请选择付款方式"/>
          </el-form-item>
          <el-form-item label="收款工厂" prop="receivingFactoryId">
            <factory-select-v2 v-model="contractCreator.data.receivingFactoryId" :disabled="contractCreator.isEdit" clearable placeholder="请选择收款工厂"/>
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
        <el-button :icon="Save" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-contract-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionContractApi from '@/application/api/productionContractApi.ts';
import type ProductionContractDto from '@/application/model/dto/ProductionContractDto';
import type {ProductionContractQuery} from '@/application/model/query/ProductionContractQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ProductionContractEdit from "@/application/view/domain/production/ProductionContractEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import CompanyProfileSelect from "@/application/view/support/select/CompanyProfileSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import ProductionContractService from "@/application/service/ProductionContractService.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import utils from "@/framework/util/Utils.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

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
  if (!ProductionContractService.canDelete(contract)) {
    Notifier.messageWarning('只有未作或草稿状态的加工合同可以删除');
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
  contractCreator.edit({});
};

const handleCopyContract = async (contract: ProductionContractDto) => {
  try {
    const fullContract = await productionContractApi.getById(contract.id!);

    contractCreator.edit({
      factoryId: fullContract.factoryId,
      customerId: fullContract.customerId,
      companyProfileId: fullContract.companyProfileId,
      clauseId: fullContract.clauseId,
      clauseContent: fullContract.clauseContent,
      signingPlace: fullContract.signingPlace,
      signingDate: fullContract.signingDate,
      taxRate: fullContract.taxRate,
      paymentMethod: fullContract.paymentMethod,
      receivingFactoryId: fullContract.receivingFactoryId,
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

const formatMoney = (amount: number | null | undefined, currency?: string | null) => {
  if (amount == null) {
    return '-';
  }
  return utils.formatter.money(amount, {currency: currency || 'CNY', digits: 2});
};
</script>
