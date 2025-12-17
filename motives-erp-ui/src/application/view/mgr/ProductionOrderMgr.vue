<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" @query="queryOrder" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="orderGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.ProductionOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="加工单类型">
          <app-dict-select v-model="orderGridParams.query.type" :dictionary="SysDictionary.ProductionOrderType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="加工模式">
          <app-dict-select v-model="orderGridParams.query.productionMode" :dictionary="SysDictionary.ProductionMode" clearable placeholder="全部"/>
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
          <el-table-column label="加工单编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenOrder)"/>
          <el-table-column label="加工厂" prop="factory.name" width="120"/>
          <el-table-column label="客户" prop="customer.name" width="120"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="加工模式" prop="productionMode" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionMode)"/>
          <el-table-column label="加工单类型" prop="type" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionOrderType)"/>
          <el-table-column label="交期" prop="deliveryDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionOrderStatus)"/>
          <el-table-column label="合同编号" width="140" v-slot="{row}">
            <span v-if="row.contract?.no">{{ row.contract.no }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="合同单价" prop="contract.unitPrice" width="100" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="合同总价" prop="contract.totalAmount" width="100" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="合同状态" width="100" align="center" v-slot="{row}">
            <app-dict-render v-if="row.contract?.status" :dictionary="SysDictionary.ProductionContractStatus" :value="row.contract.status"/>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" prop="remark"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button type="danger" :icon="Delete" @click="handleDeleteOrder(row)" :disabled="!productionOrderUtils.canDelete(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="600px" height="500px" :editor="orderCreator" title="创建加工单">
    <app-editor-view :editor="orderCreator" @save="saveOrder" show-logs>
      <el-form ref="OrderCreateForm" :model="orderCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="加工厂" prop="factoryId" class="col-span-2" :rules="[{required:true,message:'加工厂必填'}]">
            <factory-select v-model="orderCreator.data.factoryId" :disabled="orderCreator.isEdit" placeholder="请选择加工厂"/>
          </el-form-item>
            <el-form-item label="客户" prop="customerId" class="col-span-2" :rules="[{required:true,message:'客户必填'}]">
              <customer-select v-model="orderCreator.data.customerId" :disabled="orderCreator.isEdit" clearable placeholder="请选择客户"/>
            </el-form-item>
            <el-form-item label="款号" prop="styleNo" :rules="[{required:true,message:'款号必填'},{max:50,message:'款号长度不能超过50个字符'}]">
              <el-input v-model.trim="orderCreator.data.styleNo" :disabled="orderCreator.isEdit" maxlength="50" clearable placeholder="请输入款号"/>
            </el-form-item>
          <el-form-item label="加工模式" prop="productionMode">
            <app-dict-select v-model="orderCreator.data.productionMode" :dictionary="SysDictionary.ProductionMode" placeholder="请选择加工模式"/>
          </el-form-item>
          <el-form-item label="加工单类型" prop="type">
            <app-dict-select v-model="orderCreator.data.type" :dictionary="SysDictionary.ProductionOrderType" placeholder="请选择加工单类型"/>
          </el-form-item>
          <el-form-item label="交期" prop="deliveryDate">
            <el-date-picker v-model="orderCreator.data.deliveryDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择交期" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="加工单价" prop="unitPrice">
            <el-input-number v-model="orderCreator.data.unitPrice" :precision="2" :min="0" placeholder="请输入加工单价" style="width: 100%"/>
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
    <production-order-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionOrderApi from '@/application/api/productionOrderApi.ts';
import type {ProductionOrderDto} from '@/application/model/dto/ProductionOrderDto';
import type {ProductionOrderQuery} from '@/application/model/query/ProductionOrderQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ProductionOrderEdit from "@/application/view/component/production/ProductionOrderEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import ProductionMode from "@/application/model/enums/ProductionMode.ts";
import ProductionOrderType from "@/application/model/enums/ProductionOrderType.ts";
import productionOrderUtils from "@/application/service/ProductionOrderService.ts";

const orderGrid = useDataGrid<ProductionOrderDto>();
const orderGridParams = useDataGridParams<ProductionOrderQuery>({})
const orderCreator = useDataEditor<ProductionOrderDto>();

const orderCreateForm = useTemplateRef<FormInstance>('OrderCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await productionOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result)
  } finally {
    orderGrid.finishLoading();
  }
};

const handleDeleteOrder = async (order: ProductionOrderDto) => {
  if (!productionOrderUtils.canDelete(order)) {
    Notifier.messageWarning('只有草稿状态的加工单可以删除');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该加工单吗？');
  try {
    orderGrid.startLoading();
    await productionOrderApi.delete(order.id!);
    Notifier.messageSuccess('加工单已删除');
    await queryOrder();
  } finally {
    orderGrid.finishLoading();
  }
};

const handleCreateOrder = async () => {
  orderCreator.edit({
    productionMode: ProductionMode.OUTSOURCING.name,
    type: ProductionOrderType.SALES_ORDER.name
  });
};

const saveOrder = async () => {
  await get(orderCreateForm)?.validate();
  try {
    const saveData = {...orderCreator.data} as ProductionOrderDto;
    orderCreator.startWriting();
    const newOrder = await productionOrderApi.save(saveData);
    Notifier.messageSuccess("加工单已保存")
    orderCreator.close();
    handleOpenOrder(newOrder);
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleOpenOrder = (order: ProductionOrderDto) => {
  openById(order.id)
};

onBackToList(() => queryOrder())
</script>
