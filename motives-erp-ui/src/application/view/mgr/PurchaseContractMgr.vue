<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" @query="queryContract" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="contractGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="contractGridParams.query.status" :dictionary="SysDictionary.PurchaseContractStatus" clearable placeholder="全部"/>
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
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="物料类别" prop="materialCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="采购方式" prop="purchaseType" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseType)"/>
          <el-table-column label="采购目的" prop="purpose" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchasePurpose)"/>
          <el-table-column label="合同账期" prop="contractTerm" width="100" align="center"/>
          <el-table-column label="价格条款" prop="incoterms" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.Incoterms)"/>
          <el-table-column label="对色光源" prop="lightSource" width="100" align="center"/>
          <el-table-column label="公司抬头" prop="companyProfile.name" width="120"/>
          <el-table-column label="含税总金额" prop="totalAmountWithTax" width="120" align="right" v-slot="{row}">
            <span>{{ row.totalAmountWithTax != null ? utils.formatter.money(row.totalAmountWithTax, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column label="不含税总金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
            <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column label="税额" prop="taxAmount" width="120" align="right" v-slot="{row}">
            <span>{{ row.taxAmount != null ? utils.formatter.money(row.taxAmount, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column label="付款方式" prop="paymentMethod" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
          <el-table-column label="币种" prop="currency" width="100" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseContractStatus)"/>
          <el-table-column label="结算状态" prop="settlementStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseContractSettlementStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button type="danger" :icon="Delete" @click="handleDeleteContract(row)" :disabled="!purchaseContractUtils.canDelete(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="700px" :editor="contractCreator" title="创建采购合同">
    <app-editor-view :editor="contractCreator" @save="saveContract" show-logs>
      <el-form ref="ContractCreateForm" :model="contractCreator.data" @submit.prevent label-width="8em">
        <div class=" p-4 pr-8">
          <el-form-item label="供应商" prop="supplierId" :rules="[{required:true,message:'供应商必填'}]">
            <supplier-select v-model="contractCreator.data.supplierId" :disabled="contractCreator.isEdit" placeholder="请选择供应商"/>
          </el-form-item>
          <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'客户必填'}]">
            <customer-select v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="公司抬头" prop="companyProfileId" :rules="[{required:true,message:'公司抬头必填'}]">
            <company-profile-select v-model="contractCreator.data.companyProfileId" :disabled="contractCreator.isEdit" placeholder="请选择公司抬头"/>
          </el-form-item>
          <el-form-item label="合同币种" prop="currency" :rules="[{required:true,message:'合同币种必填'}]">
            <app-dict-select v-model="contractCreator.data.currency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" placeholder="请选择合同币种"/>
          </el-form-item>
          <el-form-item label="物料类别" prop="materialCategory" :rules="[{required:true,message:'物料类别必填'}]">
            <app-dict-select v-model="contractCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="contractCreator.isEdit" placeholder="请选择物料类别"/>
          </el-form-item>
          <el-form-item label="采购方式" prop="purchaseType" :rules="[{required:true,message:'采购方式必填'}]">
            <app-dict-select v-model="contractCreator.data.purchaseType" :dictionary="SysDictionary.PurchaseType" :disabled="contractCreator.isEdit" placeholder="请选择采购方式"/>
          </el-form-item>
          <el-form-item label="采购目的" prop="purpose" :rules="[{required:true,message:'采购目的必填'}]">
            <app-dict-select v-model="contractCreator.data.purpose" :dictionary="SysDictionary.PurchasePurpose" :disabled="contractCreator.isEdit" placeholder="请选择采购目的"/>
          </el-form-item>
          <el-form-item label="合同账期" prop="contractTerm" :rules="[{required:true,message:'合同账期必填'}]">
            <el-input v-model.trim="contractCreator.data.contractTerm" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入合同账期"/>
          </el-form-item>
          <el-form-item label="价格条款" prop="incoterms" :rules="[{required:true,message:'价格条款必填'}]">
            <app-dict-select v-model="contractCreator.data.incoterms" :dictionary="BizDictionary.Incoterms" :disabled="contractCreator.isEdit" placeholder="请选择价格条款"/>
          </el-form-item>
          <el-form-item label="对色光源" prop="lightSource">
            <el-input v-model.trim="contractCreator.data.lightSource" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入对色光源"/>
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" placeholder="请选择合同条款" :type="ClauseType.PURCHASE_CONTRACT.name" @change="handleClauseChange"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="contractCreator.isLoading" @click="saveContract" :icon="Save">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <purchase-contract-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import purchaseContractApi from '@/application/api/purchaseContractApi.ts';
import type {PurchaseContractDto} from '@/application/model/dto/PurchaseContractDto';
import type {PurchaseContractQuery} from '@/application/model/query/PurchaseContractQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import PurchaseContractEdit from "@/application/view/component/purchase/PurchaseContractEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import CompanyProfileSelect from "@/application/view/component/select/CompanyProfileSelect.vue";
import ClauseSelect from "@/application/view/component/select/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import purchaseContractUtils from "@/application/service/PurchaseContractService.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";

const contractGrid = useDataGrid<PurchaseContractDto>();
const contractGridParams = useDataGridParams<PurchaseContractQuery>({})
const contractCreator = useDataEditor<PurchaseContractDto>();

const contractCreateForm = useTemplateRef<FormInstance>('ContractCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryContract = async (reset: boolean = false) => {
  try {
    reset && contractGridParams.reset();
    contractGrid.startLoading();
    const result = await purchaseContractApi.query(contractGridParams.query, contractGrid.pagination);
    contractGrid.updatePage(result)
  } finally {
    contractGrid.finishLoading();
  }
};

const handleDeleteContract = async (contract: PurchaseContractDto) => {
  if (!purchaseContractUtils.canDelete(contract)) {
    Notifier.messageWarning('只有草稿或撤销状态的采购合同可以删除');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该采购合同吗？');
  try {
    contractGrid.startLoading();
    await purchaseContractApi.delete(contract.id!);
    Notifier.messageSuccess('采购合同已删除');
    await queryContract();
  } finally {
    contractGrid.finishLoading();
  }
};

const handleCreateContract = async () => {
  contractCreator.edit({});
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
    const saveData = {...contractCreator.data} as PurchaseContractDto;
    contractCreator.startWriting();
    const newContract = await purchaseContractApi.save(saveData);
    Notifier.messageSuccess("采购合同已保存")
    contractCreator.close();
    handleOpenContract(newContract);
  } catch (e) {
    contractCreator.addError(e as Error);
  } finally {
    contractCreator.finishWriting();
  }
};

const handleOpenContract = (contract: PurchaseContractDto) => {
  openById(contract.id)
};

onBackToList(() => queryContract())
</script>

