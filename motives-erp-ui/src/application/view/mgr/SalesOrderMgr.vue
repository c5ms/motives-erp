<template>
  <app-page v-show="!id">
    <app-grid-view :grid="salesOrderGrid" @query="querySalesOrder" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="编号">
          <el-input v-model="salesOrderGridParams.query.no" clearable placeholder="请输入编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select v-model="salesOrderGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="salesOrderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="salesOrderGridParams.query.status" :dictionary="SysDictionary.SalesOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户订单号">
          <el-input v-model="salesOrderGridParams.query.customerOrderNo" clearable placeholder="请输入客户订单号"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateSalesOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySalesOrder()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySalesOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="salesOrderGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="订单编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenSalesOrder)"/>
          <el-table-column label="类型" prop="orderType" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderType)"/>
          <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderStatus)"/>
          <el-table-column label="报价" prop="quotationStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderQuotationStatus)"/>
          <el-table-column label="预算" prop="budgetStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderBudgetStatus)"/>
          <el-table-column label="排产" prop="scheduleStatus" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SalesOrderScheduleStatus)"/>
          <el-table-column label="客户" prop="customerName" width="120"/>
          <el-table-column label="客户单号" prop="customerOrderNo" width="140" v-slot="{row}">
            <span>{{ row.customerOrderNo + '' + (row.customerOrderItemNo ? '-' + row.customerOrderItemNo : '') }} </span>
          </el-table-column>
          <el-table-column label="来单日期" prop="orderDate" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="款号" prop="styleNo" width="100"/>
          <el-table-column label="品名" prop="productName" width="100"/>
          <el-table-column label="件数" prop="totalQuantity" width="100" align="right"/>
          <el-table-column label="颜色" prop="colors" width="150" :formatter="appGridFormatter.array()"/>
          <el-table-column label="尺码" prop="sizes" width="150" :formatter="appGridFormatter.array()"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="180" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopySalesOrder(row)"/>
              <el-button :icon="Delete" @click="deleteSalesOrder(row)" :disabled="!salesOrderUtils.canDelete(row)"/>
              <el-button type="primary" :icon="Send" @click="handleApplyProductionPlan(row)" >申请排产</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window width="1000px" height="560px" :editor="salesOrderCreator" title="创建销售订单">
    <app-editor-view :editor="salesOrderCreator" @save="saveSalesOrder" show-logs>
      <el-form ref="salesOrderCreateForm" :model="salesOrderCreator.data" @submit.prevent label-width="10em">
        <div class="grid grid-cols-2 p-8 pr-12">
          <el-form-item label="客户名称" prop="customerId" :rules="[{required: true, message: '客户必填'}]">
            <customer-select v-model="salesOrderCreator.data.customerId"/>
          </el-form-item>
          <el-form-item label="订单类型" prop="orderType" :rules="[{required: true, message: '订单类型必填'}]">
            <app-dict-select v-model="salesOrderCreator.data.orderType" :dictionary="SysDictionary.SalesOrderType" placeholder="请选择" clearable/>
          </el-form-item>
          <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '款号必填'}]">
            <el-input v-model.trim="salesOrderCreator.data.styleNo" maxlength="50" clearable placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="订单款季" prop="season">
            <el-input v-model.trim="salesOrderCreator.data.season" maxlength="50" clearable placeholder="请输入款季"/>
          </el-form-item>
          <el-form-item label="来单日期" prop="orderDate" :rules="[{required: true, message: '订单日期必填'}]">
            <el-date-picker v-model="salesOrderCreator.data.orderDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
          </el-form-item>
          <el-form-item label="大货交期" prop="deliveryDate" :rules="[{required: true, message: '大货交期必填'}]">
            <el-date-picker v-model="salesOrderCreator.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
          </el-form-item>
          <el-form-item label="客户单号" prop="customerOrderNo" :rules="[{required: true, message: '客户单号必填'}]">
            <el-input v-model.trim="salesOrderCreator.data.customerOrderNo" maxlength="50" clearable placeholder="请输入客户单号"/>
          </el-form-item>
          <el-form-item label="客户子单号" prop="customerOrderItemNo">
            <el-input v-model.trim="salesOrderCreator.data.customerOrderItemNo" maxlength="50" clearable placeholder="请输入客户子单号"/>
          </el-form-item>
          <el-form-item label="成衣单价" prop="unitPrice" :rules="[{required: true, message: '成衣单价必填'}]">
            <el-input-number align="left" v-model="salesOrderCreator.data.unitPrice" :precision="2" :step="1" :controls="false" :min="0" placeholder="单价" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="成交币种" prop="currency" :rules="[{required: true, message: '币种必填'}]">
            <app-dict-select v-model="salesOrderCreator.data.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable/>
          </el-form-item>
          <el-form-item label="款式描述" prop="styleDescription" class="col-span-2">
            <el-input v-model.trim="salesOrderCreator.data.styleDescription" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入款描述"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="salesOrderCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="salesOrderCreator.isLoading" @click="saveSalesOrder" :icon="Save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <app-page v-if="id" use-scroll animated>
    <sales-order-edit :id="id!" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Copy, Delete, Save, Search, Send, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto";
import type SalesOrderItemDto from "@/application/model/dto/SalesOrderItemDto";
import type SalesOrderQuery from "@/application/model/query/SalesOrderQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import SalesOrderStatus from "@/application/model/enums/SalesOrderStatus.ts";
import salesOrderUtils from "@/application/service/SalesOrderService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import SalesOrderEdit from "@/application/view/component/order/SalesOrderEdit.vue";
import {get} from "@vueuse/core";
import SalesOrderType from "@/application/model/enums/SalesOrderType.ts";
import SalesOrderScheduleStatus from "@/application/model/enums/SalesOrderScheduleStatus.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";

const salesOrderCreateForm = useTemplateRef<FormInstance>("salesOrderCreateForm");
const salesOrderCreator = useDataEditor<SalesOrderDto>();
const salesOrderGrid = useDataGrid<SalesOrderDto>();
const salesOrderGridParams = useDataGridParams<SalesOrderQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById()

const querySalesOrder = async (reset: boolean = false) => {
  try {
    reset && salesOrderGridParams.reset();
    salesOrderGrid.startLoading();
    const result = await salesOrderApi.query(salesOrderGridParams.query, salesOrderGrid.pagination);
    salesOrderGrid.updatePage(result);
  } finally {
    salesOrderGrid.finishLoading();
  }
};

const deleteSalesOrder = async (salesOrder: SalesOrderDto) => {
  if (!salesOrder?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该订单吗？");
  try {
    salesOrderCreator.startWriting();
    await salesOrderApi.delete(salesOrder.id);
    salesOrderCreator.addWarning("订单已删除");
    salesOrderCreator.close();
    await querySalesOrder();
  } catch (e) {
    salesOrderCreator.addError(e as Error);
  } finally {
    salesOrderCreator.finishWriting();
  }
};

const handleCreateSalesOrder = () => {
  salesOrderCreator.edit({
    status: SalesOrderStatus.DRAFT.name,
    sizes: [],
    colors: [],
    items: [],
    orderType: SalesOrderType.FOREIGN.name,
    orderDate: utils.formatter.date(new Date(), SystemFormats.date)
  });
};

const handleOpenSalesOrder = (salesOrder: SalesOrderDto) => {
  openById(salesOrder.id)
};

const handleCopySalesOrder = (salesOrder: SalesOrderDto) => {
  try {
    const copy = XEUtils.clone(salesOrder, true) as SalesOrderDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.items?.forEach((item: SalesOrderItemDto) => {
      delete item.id;
    });
    salesOrderCreator.edit(copy);
  } catch (e) {
    salesOrderCreator.addError(e as Error);
  }
};

const saveSalesOrder = async () => {
  await get(salesOrderCreateForm)?.validate();
  try {
    const saveData = {...salesOrderCreator.data} as SalesOrderDto;
    salesOrderCreator.startWriting();
    const newSalesOrder = await salesOrderApi.save(saveData);
    Notifier.messageSuccess("订单已创建")
    salesOrderCreator.close();
    handleOpenSalesOrder(newSalesOrder);
  } catch (e) {
    salesOrderCreator.addError(e as Error);
  } finally {
    salesOrderCreator.finishWriting();
  }
};

const canApplyProductionPlan = (salesOrder: SalesOrderDto) => {
  return salesOrder?.id
    && salesOrder.status === SalesOrderStatus.EFFECTIVE.name
    && salesOrder.scheduleStatus === SalesOrderScheduleStatus.PENDING.name;
}

const handleApplyProductionPlan = async (salesOrder: SalesOrderDto) => {
  if (!salesOrder?.id) {
    return;
  }
  await Notifier.messageConfirm('确定要为该订单申请排产吗？');
  try {
    salesOrderCreator.startWriting();
    await salesOrderApi.applyProductionPlan(salesOrder.id);
    Notifier.messageSuccess('申请排产成功');
    await querySalesOrder();
  } catch (e) {
    salesOrderCreator.addError(e as Error);
  } finally {
    salesOrderCreator.finishWriting();
  }
}

onBackToList(() => querySalesOrder())
onMounted(querySalesOrder);
</script>

