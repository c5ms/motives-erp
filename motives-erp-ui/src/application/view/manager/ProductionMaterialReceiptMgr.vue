<template>
  <app-page v-show="!id">
    <app-grid-view :grid="receiptGrid" pagination query-form-label-width="6em" show-query-form @query="queryReceipt">

      <template #form>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="receiptGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="收料单编号">
          <el-input v-model.trim="receiptGridParams.query.no" clearable placeholder="请输入收料单编号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="receiptGridParams.query.status" :dictionary="SysDictionary.ProductionMaterialReceiptStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="收料日期">
          <el-date-picker v-model="receiptGridParams.query.receiveDateStart" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="开始日期"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="receiptGridParams.query.receiveDateEnd" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="结束日期"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateReceipt()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReceipt()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryReceipt(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="receiptGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="收料单编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenReceipt)"/>
          <el-table-column label="工厂" prop="factory.shortName" width="150"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
          <el-table-column label="物料类型" prop="materialCategory" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="收料日期" prop="receiveDate" align="center" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="收料人" prop="receiver" width="100"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionMaterialReceiptStatus)"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :icon="Copy" title="复制" type="primary" @click="handleCopyReceipt(row)"/>
              <el-button :disabled="!canDelete(row)" :icon="Delete" type="danger" @click="handleDeleteReceipt(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="receiptCreator" height="600px" title="创建生产收料单" width="700px">
    <app-editor-view :editor="receiptCreator" show-logs @save="saveReceipt">
      <el-form ref="ReceiptCreateForm" :model="receiptCreator.data" label-width="8em" @submit.prevent class="p-4 pr-8">
        <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId">
          <supplier-select-v2 v-model="receiptCreator.data.supplierId" :disabled="receiptCreator.isEdit" placeholder="请选择供应商"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'工厂必填'}]" label="工厂" prop="factoryId">
          <factory-select-v2 v-model="receiptCreator.data.factoryId" :disabled="receiptCreator.isEdit" placeholder="请选择工厂"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'物料类型必填'}]" label="物料类型" prop="materialCategory">
          <app-dict-select v-model="receiptCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="receiptCreator.isEdit" placeholder="请选择物料类型"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'收料日期必填'}]" label="收料日期" prop="receiveDate">
          <el-date-picker v-model="receiptCreator.data.receiveDate" :disabled="receiptCreator.isEdit" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="请选择收料日期"/>
        </el-form-item>
        <el-form-item label="收料人" prop="receiver">
          <el-input v-model.trim="receiptCreator.data.receiver" :disabled="receiptCreator.isEdit" maxlength="100" clearable placeholder="请输入收料人"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model.trim="receiptCreator.data.remark" :disabled="receiptCreator.isEdit" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="receiptCreator.isLoading" size="default" type="primary" @click="saveReceipt">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-material-receipt-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionMaterialReceiptApi from '@/application/api/productionMaterialReceiptApi.ts';
import type ProductionMaterialReceiptDto from '@/application/model/dto/ProductionMaterialReceiptDto';
import type ProductionMaterialReceiptQuery from '@/application/model/query/ProductionMaterialReceiptQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ProductionMaterialReceiptEdit from "@/application/view/domain/material/ProductionMaterialReceiptEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {SystemFormats} from "@/application/common/const.ts";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import ProductionMaterialReceiptService from "@/application/service/ProductionMaterialReceiptService.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";

const receiptGrid = useDataGrid<ProductionMaterialReceiptDto>();
const receiptGridParams = useDataGridParams<ProductionMaterialReceiptQuery>({})
const receiptCreator = useDataEditor<ProductionMaterialReceiptDto>();

const receiptCreateForm = useTemplateRef<FormInstance>('ReceiptCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryReceipt = async (reset: boolean = false) => {
  try {
    reset && receiptGridParams.reset();
    receiptGrid.startLoading();
    const result = await productionMaterialReceiptApi.query(receiptGridParams.query, receiptGrid.pagination);
    receiptGrid.updatePage(result)
  } finally {
    receiptGrid.finishLoading();
  }
};

const canDelete = (receipt: ProductionMaterialReceiptDto) => {
  return !!receipt?.id && ProductionMaterialReceiptService.canDelete(receipt);
};

const handleCopyReceipt = (receipt: ProductionMaterialReceiptDto) => {
  receiptCreator.edit({
    factoryId: receipt.factoryId,
    supplierId: receipt.supplierId,
    materialCategory: receipt.materialCategory,
    receiveDate: receipt.receiveDate,
    receiver: receipt.receiver,
    remark: receipt.remark
  });
};

const handleDeleteReceipt = async (receipt: ProductionMaterialReceiptDto) => {
  if (!canDelete(receipt)) {
    Notifier.messageWarning('无法删除该收料单');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该收料单吗？');
  try {
    receiptGrid.startLoading();
    await productionMaterialReceiptApi.delete(receipt.id!);
    Notifier.messageSuccess('收料单已删除');
    await queryReceipt();
  } finally {
    receiptGrid.finishLoading();
  }
};

const handleCreateReceipt = async () => {
  receiptCreator.edit({});
};

const saveReceipt = async () => {
  await get(receiptCreateForm)?.validate();
  try {
    const saveData = {...receiptCreator.data} as ProductionMaterialReceiptDto;
    receiptCreator.startWriting();
    const newReceipt = await productionMaterialReceiptApi.save(saveData);
    Notifier.messageSuccess("收料单已保存")
    receiptCreator.close();
    handleOpenReceipt(newReceipt);
  } catch (e) {
    receiptCreator.addError(e as Error);
  } finally {
    receiptCreator.finishWriting();
  }
};

const handleOpenReceipt = (receipt: ProductionMaterialReceiptDto) => {
  openById(receipt.id)
};

onBackToList(() => queryReceipt())
</script>
