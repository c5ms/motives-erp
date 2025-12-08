<template>
  <app-page v-show="!id">
    <app-grid-view :grid="purchaseOrderGrid" @query="queryPurchaseOrder" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="采购单编号">
          <el-input v-model="purchaseOrderGridParams.query.orderNo" clearable placeholder="请输入采购单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="purchaseOrderGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="purchaseOrderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料类型">
          <app-dict-select v-model="purchaseOrderGridParams.query.materialCategory" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购类型">
          <app-dict-select v-model="purchaseOrderGridParams.query.type" :dictionary="SysDictionary.PurchaseOrderItemType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="purchaseOrderGridParams.query.status" :dictionary="SysDictionary.PurchaseOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreatePurchaseOrder()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryPurchaseOrder()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryPurchaseOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="purchaseOrderGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="采购单编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenPurchaseOrder)"/>
          <el-table-column label="客户" prop="customer.name" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="120"/>
          <el-table-column label="物料类型" prop="materialCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="采购类型" prop="type" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseOrderItemType)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseOrderStatus)"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyPurchaseOrder(row)"/>
              <el-button :icon="Delete" @click="deletePurchaseOrder(row)" :disabled="!purchaseOrderUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="purchaseOrderCreator" title="创建采购单">
    <app-editor-view :editor="purchaseOrderCreator" @save="savePurchaseOrder" show-logs>
      <el-form ref="purchaseOrderCreateForm" :model="purchaseOrderCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="物料类型" prop="materialCategory" class="col-span-2" :rules="[{required:true,message:'物料类型不能为空'}]">
            <app-dict-select v-model="purchaseOrderCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型" :disabled="purchaseOrderCreator.isEdit"/>
          </el-form-item>
          <el-form-item label="采购类型" prop="type" class="col-span-2" :rules="[{required:true,message:'采购类型不能为空'}]">
            <app-dict-select v-model="purchaseOrderCreator.data.type" :dictionary="SysDictionary.PurchaseOrderItemType" placeholder="请选择采购类型" :disabled="purchaseOrderCreator.isEdit"/>
          </el-form-item>
          <el-form-item label="客户" prop="customerId" class="col-span-2" :rules="[{required:true,message:'客户不能为空'}]">
            <customer-select v-model="purchaseOrderCreator.data.customerId" placeholder="请选择客户" :disabled="purchaseOrderCreator.isEdit"/>
          </el-form-item>
          <el-form-item label="款号" prop="styleNo" class="col-span-2" :rules="[{required:true,message:'款号不能为空'}]">
            <el-input v-model.trim="purchaseOrderCreator.data.styleNo" :disabled="purchaseOrderCreator.isEdit" maxlength="50" clearable placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="purchaseOrderCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="purchaseOrderCreator.isLoading" @click="savePurchaseOrder" :icon="Save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <purchase-order-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import type {PurchaseOrderDto} from '@/application/model/dto/PurchaseOrderDto';
import type {PurchaseOrderQuery} from '@/application/model/query/PurchaseOrderQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import PurchaseOrderEdit from "@/application/view/component/purchase/PurchaseOrderEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import purchaseOrderUtils from "@/application/service/PurchaseOrderService.ts";
import {SystemFormats} from "@/application/common/const.ts";
import PurchaseOrderStatus from "@/application/model/enums/PurchaseOrderStatus.ts";

const purchaseOrderGrid = useDataGrid<PurchaseOrderDto>();
const purchaseOrderGridParams = useDataGridParams<PurchaseOrderQuery>()
const purchaseOrderCreator = useDataEditor<PurchaseOrderDto>();

const purchaseOrderCreateForm = useTemplateRef<FormInstance>('purchaseOrderCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryPurchaseOrder = async (reset: boolean = false) => {
  try {
    reset && purchaseOrderGridParams.reset();
    purchaseOrderGrid.startLoading();
    const result = await purchaseOrderApi.query(purchaseOrderGridParams.query, purchaseOrderGrid.pagination);
    purchaseOrderGrid.updatePage(result)
  } finally {
    purchaseOrderGrid.finishLoading();
  }
};

const deletePurchaseOrder = async (purchaseOrder: PurchaseOrderDto) => {
  await Notifier.messageConfirm('您确定要删除该采购单吗？')
  try {
    purchaseOrderCreator.startWriting();
    await purchaseOrderApi.delete(purchaseOrder.id!);
    purchaseOrderCreator.addWarning("采购单已删除");
    purchaseOrderCreator.close();
    await queryPurchaseOrder();
  } catch (e) {
    purchaseOrderCreator.addError(e as Error);
  } finally {
    purchaseOrderCreator.finishWriting();
  }
};

const handleCreatePurchaseOrder = async () => {
  purchaseOrderCreator.edit({})
};

const savePurchaseOrder = async () => {
  await get(purchaseOrderCreateForm)?.validate();
  try {
    const saveData = {...purchaseOrderCreator.data} as PurchaseOrderDto;
    purchaseOrderCreator.startWriting();
    const newPurchaseOrder = await purchaseOrderApi.save(saveData);
    Notifier.messageSuccess("采购单已保存")
    purchaseOrderCreator.close();
    handleOpenPurchaseOrder(newPurchaseOrder);
  } catch (e) {
    purchaseOrderCreator.addError(e as Error);
  } finally {
    purchaseOrderCreator.finishWriting();
  }
};

const handleOpenPurchaseOrder = (purchaseOrder: PurchaseOrderDto) => {
  openById(purchaseOrder.id)
};

const handleCopyPurchaseOrder = (purchaseOrder: PurchaseOrderDto) => {
  try {
    const copy = XEUtils.clone(purchaseOrder, true) as PurchaseOrderDto;
    delete copy.id;
    delete copy.version;
    delete copy.no;
    copy.status = PurchaseOrderStatus.DRAFT.name;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    purchaseOrderCreator.edit(copy);
  } catch (e) {
    purchaseOrderCreator.addError(e as Error);
  }
};

onBackToList(() => queryPurchaseOrder())
</script>
