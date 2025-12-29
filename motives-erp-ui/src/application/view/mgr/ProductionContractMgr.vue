<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" @query="queryContract" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="contractGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.ProductionContractStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同编号">
          <el-input v-model.trim="contractGridParams.query.no" clearable placeholder="请输入合同编号"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateContract()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryContract()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryContract(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="contractGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="合同编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenContract)"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="120"/>
          <el-table-column label="公司抬头" prop="companyProfile.name" width="120"/>
          <el-table-column label="签订日期" prop="signingDate" width="100" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="总加工数量" prop="totalQuantity" width="100" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="付款方式" prop="paymentMethod" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
          <el-table-column label="付款币种" prop="paymentCurrency" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="收款工厂" prop="receivingfactory.shortName" width="120"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionContractStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="160" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button type="primary" :icon="Copy" @click="handleCopyContract(row)"/>
              <el-button type="danger" :icon="Delete" @click="handleDeleteContract(row)" :disabled="!productionContractUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="contractCreator" title="创建加工合同">
    <app-editor-view :editor="contractCreator" @save="saveContract" show-logs>
      <el-form ref="ContractCreateForm" :model="contractCreator.data" @submit.prevent label-width="8em">
        <div class=" p-4 pr-8">
          <el-form-item label="公司抬头" prop="companyProfileId" :rules="[{required:true,message:'公司抬头必填'}]">
            <company-profile-select v-model="contractCreator.data.companyProfileId" :disabled="contractCreator.isEdit" placeholder="请选择公司抬头"/>
          </el-form-item>
          <el-form-item label="加工厂" prop="factoryId" :rules="[{required:true,message:'加工厂必填'}]">
            <factory-select v-model="contractCreator.data.factoryId" :disabled="contractCreator.isEdit" placeholder="请选择加工厂"/>
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" placeholder="请选择合同条款" @change="handleClauseChange"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="contractCreator.isLoading" @click="saveContract" :icon="Save">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <production-contract-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionContractApi from '@/application/api/productionContractApi.ts';
import type {ProductionContractDto} from '@/application/model/dto/ProductionContractDto';
import type {ProductionContractQuery} from '@/application/model/query/ProductionContractQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ProductionContractEdit from "@/application/view/component/production/ProductionContractEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import CompanyProfileSelect from "@/application/view/component/select/CompanyProfileSelect.vue";
import ClauseSelect from "@/application/view/component/select/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import productionContractUtils from "@/application/service/ProductionContractService.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProductionContractStatus from "@/application/model/enums/ProductionContractStatus.ts";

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
  if (!productionContractUtils.canDelete(contract)) {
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
</script>
