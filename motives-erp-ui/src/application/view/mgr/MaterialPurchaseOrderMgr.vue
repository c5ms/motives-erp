<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" @query="queryOrder" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="orderGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="orderGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="orderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同号">
          <el-input v-model.trim="orderGridParams.query.customContractNo" clearable placeholder="请输入合同号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="合同状态">
          <app-dict-select v-model="orderGridParams.query.contractStatus" :dictionary="SysDictionary.MaterialPurchaseContractStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购类型">
          <app-dict-select v-model="orderGridParams.query.purchaseType" :dictionary="SysDictionary.PurchaseType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="采购目的">
          <app-dict-select v-model="orderGridParams.query.purpose" :dictionary="SysDictionary.PurchasePurpose" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateOrder()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryOrder()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="orderGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="采购单编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenOrder)"/>
          <el-table-column label="供应商" prop="supplier.name" width="120"/>
          <el-table-column label="客户" prop="customer.shortName" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="200" v-slot="{row}">
            <div class="flex flex-wrap gap-1" v-if="row.styleNo">
              <el-tag v-for="(styleNo, index) in getStyleNos(row.styleNo)" :key="index" size="small" :type="getMaterialCategoryTagType(row.materialCategory)">{{ styleNo }}</el-tag>
              <el-tag v-if="getStyleNos(row.styleNo).length < (row.styleNo.split('、').length)" size="small" :type="getMaterialCategoryTagType(row.materialCategory)" :title="row.styleNo">等{{ row.styleNo.split('、').length }}个</el-tag>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="交期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="采购类型" prop="purchaseType" width="120" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchaseType)"/>
          <el-table-column label="物料类型" prop="materialCategory" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="采购目的" prop="purpose" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchasePurpose)"/>
          <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOrderStatus)"/>
          <el-table-column label="合同状态" prop="materialPurchaseContract.status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseContractStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyOrder(row)"/>
              <el-button :icon="Delete" @click="deleteOrder(row)" :disabled="!materialPurchaseOrderUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="orderCreator" title="创建物料采购订单">
    <app-editor-view :editor="orderCreator" @save="saveOrder" show-logs>
      <el-form ref="OrderCreateForm" :model="orderCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="供应商" prop="supplierId" class="col-span-2" :rules="[{required:true,message:'供应商必填'}]">
            <supplier-select v-model="orderCreator.data.supplierId" :disabled="orderCreator.isEdit" placeholder="请选择供应商"/>
          </el-form-item>
          <el-form-item label="客户" prop="customerId">
            <customer-select v-model="orderCreator.data.customerId" clearable placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="交期" prop="deliveryDate" :rules="[{required:true,message:'请选择交期'}]">
            <el-date-picker v-model="orderCreator.data.deliveryDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择交期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="采购类型" prop="purchaseType" :rules="[{required:true,message:'请选择采购类型'}]">
            <app-dict-select v-model="orderCreator.data.purchaseType" :dictionary="SysDictionary.PurchaseType" placeholder="请选择采购类型"/>
          </el-form-item>
          <el-form-item label="物料类型" prop="materialCategory" :rules="[{required:true,message:'请选择物料类型'}]">
            <app-dict-select v-model="orderCreator.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型"/>
          </el-form-item>
          <el-form-item label="采购目的" prop="purpose" :rules="[{required:true,message:'请选择采购目的'}]">
            <app-dict-select v-model="orderCreator.data.purpose" :dictionary="SysDictionary.PurchasePurpose" placeholder="请选择采购目的"/>
          </el-form-item>
          <el-form-item label="税率" prop="taxRate" :rules="[{required:true,message:'请输入税率'},{type:'number',min:0,max:100,message:'税率必须在0-100之间'}]">
            <el-input-number v-model="orderCreator.data.taxRate" :precision="2" :min="0" :max="100" :controls="false" style="width: 100%" placeholder="请输入税率"/>
          </el-form-item>
          <el-form-item label="币种" prop="currency" :rules="[{required:true,message:'请选择币种'}]">
            <app-dict-select v-model="orderCreator.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="orderCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="orderCreator.isLoading" @click="saveOrder" :icon="Save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="!!id" use-scroll animated>
    <material-purchase-order-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import XEUtils from "xe-utils/ctor";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import materialPurchaseOrderApi from '@/application/api/materialPurchaseOrderApi.ts';
import type {MaterialPurchaseOrderDto} from '@/application/model/dto/MaterialPurchaseOrderDto';
import type {MaterialPurchaseOrderQuery} from '@/application/model/query/MaterialPurchaseOrderQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import MaterialPurchaseOrderEdit from "@/application/view/component/purchase/MaterialPurchaseOrderEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import materialPurchaseOrderUtils from "@/application/service/MaterialPurchaseOrderService.ts";
import {SystemFormats} from "@/application/common/const.ts";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus.ts";
import MaterialPurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const orderGrid = useDataGrid<MaterialPurchaseOrderDto>();
const orderGridParams = useDataGridParams<MaterialPurchaseOrderQuery>({})
const orderCreator = useDataEditor<MaterialPurchaseOrderDto>();

const orderCreateForm = useTemplateRef<FormInstance>('OrderCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await materialPurchaseOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result)
  } finally {
    orderGrid.finishLoading();
  }
};

const deleteOrder = async (order: MaterialPurchaseOrderDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该物料采购订单么? ')
  try {
    orderCreator.startWriting();
    await materialPurchaseOrderApi.delete(order.id!);
    orderCreator.addWarning("物料采购订单已删除");
    orderCreator.close();
    await queryOrder();
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleCreateOrder = async () => {
  orderCreator.edit({
    status: MaterialPurchaseOrderStatus.DRAFT.name,
    taxRate: 0
  });
};

const handleOpenOrder = (order: MaterialPurchaseOrderDto) => {
  openById(order.id)
};

const handleCopyOrder = async (order: MaterialPurchaseOrderDto) => {
  try {
    const orderDetail = await materialPurchaseOrderApi.getById(order.id!);
    if (orderDetail) {
      const copy = XEUtils.clone(orderDetail, true) as MaterialPurchaseOrderDto;
      delete copy.id;
      delete copy.version;
      delete copy.no;
      copy.status = MaterialPurchaseOrderStatus.DRAFT.name;
      if (copy.materialPurchaseContract) {
        copy.materialPurchaseContract.id = undefined;
        copy.materialPurchaseContract.version = undefined;
        copy.materialPurchaseContract.no = undefined;
        copy.materialPurchaseContract.status = MaterialPurchaseContractStatus.DRAFT.name;
      }
      copy.createAt = undefined;
      copy.updateAt = undefined;
      orderCreator.edit(copy);
    }
  } catch (e) {
    orderCreator.addError(e as Error);
  }
};

const saveOrder = async () => {
  try {
    await get(orderCreateForm)?.validate();
    
    const saveData = {...orderCreator.data} as MaterialPurchaseOrderDto;
    
    if (!saveData.supplierId) {
      Notifier.messageError('供应商必填');
      return;
    }
    if (!saveData.deliveryDate) {
      Notifier.messageError('交期必填');
      return;
    }
    if (saveData.taxRate == null) {
      Notifier.messageError('税率必填');
      return;
    }
    if (!saveData.currency) {
      Notifier.messageError('币种必填');
      return;
    }
    if (!saveData.purchaseType) {
      Notifier.messageError('采购类型必填');
      return;
    }
    if (!saveData.materialCategory) {
      Notifier.messageError('物料类型必填');
      return;
    }
    if (!saveData.purpose) {
      Notifier.messageError('采购目的必填');
      return;
    }
    
    orderCreator.startWriting();
    const newOrder = await materialPurchaseOrderApi.save(saveData);
    Notifier.messageSuccess("物料采购订单已保存")
    orderCreator.close();
    handleOpenOrder(newOrder);
  } catch (e) {
    if (e !== 'cancel') {
      orderCreator.addError(e as Error);
    }
  } finally {
    orderCreator.finishWriting();
  }
};

const getStyleNos = (styleNoStr: string | undefined): string[] => {
  if (!styleNoStr) {
    return [];
  }
  // 如果款号太多，只显示前3个，其他的用"等N个"表示
  const styleNos = styleNoStr.split('、');
  if (styleNos.length <= 3) {
    return styleNos;
  }
  return styleNos.slice(0, 3);
}

const getMaterialCategoryTagType = (category: string | undefined): string => {
  if (!category) return 'info';
  const categoryEntry = SysDictionary.MaterialCategory.findEntry(category);
  return categoryEntry?.type || 'info';
}

onBackToList(() => queryOrder())
</script>
