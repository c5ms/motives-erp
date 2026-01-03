<template>
  <app-page v-show="!id">
    <app-grid-view :grid="contractGrid" pagination query-form-label-width="5em" show-query-form @query="queryContract">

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
        <el-button :icon="Add" type="primary" @click="handleCreateContract()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryContract()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryContract(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="contractGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleOpenContract)" label="合同编号" prop="no" width="140"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" align="center" label="物料类别" prop="materialCategory" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PurchaseType)" align="center" label="采购方式" prop="purchaseType" width="120"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PurchasePurpose)" align="center" label="采购目的" prop="purpose" width="100"/>
          <el-table-column align="center" label="合同账期" prop="contractTerm" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Incoterms)" align="center" label="价格条款" prop="incoterms" width="100"/>
          <el-table-column align="center" label="对色光源" prop="lightSource" width="100"/>
          <el-table-column label="公司抬头" prop="companyProfile.name" width="120"/>
          <el-table-column v-slot="{row}" align="right" label="含税总金额" prop="totalAmountWithTax" width="120">
            <span>{{ row.totalAmountWithTax != null ? utils.formatter.money(row.totalAmountWithTax, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="不含税总金额" prop="totalAmount" width="120">
            <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="税额" prop="taxAmount" width="120">
            <span>{{ row.taxAmount != null ? utils.formatter.money(row.taxAmount, {currency: row.currency}) : '-' }}</span>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" align="center" label="付款方式" prop="paymentMethod" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" align="center" label="币种" prop="currency" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PurchaseContractStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PurchaseContractSettlementStatus)" align="center" label="结算状态" prop="settlementStatus" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="更新时间" prop="updateAt" width="160"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="120">
            <el-button :disabled="!PurchaseContractService.canDelete(row)" :icon="Delete" type="danger" @click="handleDeleteContract(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="contractCreator" height="700px" title="创建采购合同" width="600px">
    <app-editor-view :editor="contractCreator" show-logs @save="saveContract">
      <el-form ref="ContractCreateForm" :model="contractCreator.data" label-width="8em" @submit.prevent>
        <div class=" p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId">
            <supplier-select v-model="contractCreator.data.supplierId" :disabled="contractCreator.isEdit" placeholder="请选择供应商"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select v-model="contractCreator.data.customerId" :disabled="contractCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'公司抬头必填'}]" label="公司抬头" prop="companyProfileId">
            <company-profile-select v-model="contractCreator.data.companyProfileId" :disabled="contractCreator.isEdit" placeholder="请选择公司抬头"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'合同币种必填'}]" label="合同币种" prop="currency">
            <app-dict-select v-model="contractCreator.data.currency" :dictionary="BizDictionary.Currency" :disabled="contractCreator.isEdit" placeholder="请选择合同币种"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'物料类别必填'}]" label="物料类别" prop="materialCategory">
            <app-dict-select v-model="contractCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="contractCreator.isEdit" placeholder="请选择物料类别"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'采购方式必填'}]" label="采购方式" prop="purchaseType">
            <app-dict-select v-model="contractCreator.data.purchaseType" :dictionary="SysDictionary.PurchaseType" :disabled="contractCreator.isEdit" placeholder="请选择采购方式"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'采购目的必填'}]" label="采购目的" prop="purpose">
            <app-dict-select v-model="contractCreator.data.purpose" :dictionary="SysDictionary.PurchasePurpose" :disabled="contractCreator.isEdit" placeholder="请选择采购目的"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'合同账期必填'}]" label="合同账期" prop="contractTerm">
            <el-input v-model.trim="contractCreator.data.contractTerm" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入合同账期"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'价格条款必填'}]" label="价格条款" prop="incoterms">
            <app-dict-select v-model="contractCreator.data.incoterms" :dictionary="BizDictionary.Incoterms" :disabled="contractCreator.isEdit" placeholder="请选择价格条款"/>
          </el-form-item>
          <el-form-item label="对色光源" prop="lightSource">
            <el-input v-model.trim="contractCreator.data.lightSource" :disabled="contractCreator.isEdit" maxlength="50" placeholder="请输入对色光源"/>
          </el-form-item>
          <el-form-item label="合同条款" prop="clauseId">
            <clause-select v-model="contractCreator.data.clauseId" :disabled="contractCreator.isEdit" :type="ClauseType.PURCHASE_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="contractCreator.isLoading" size="default" type="primary" @click="saveContract">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <purchase-contract-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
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
import SupplierSelect from "@/application/view/component/support/SupplierSelect.vue";
import CustomerSelect from "@/application/view/component/support/CustomerSelect.vue";
import CompanyProfileSelect from "@/application/view/component/support/CompanyProfileSelect.vue";
import ClauseSelect from "@/application/view/component/support/ClauseSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import PurchaseContractService from "@/application/service/PurchaseContractService.ts";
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
  if (!PurchaseContractService.canDelete(contract)) {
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

