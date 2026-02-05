<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" pagination query-form-label-width="5em" show-query-form @query="queryOrder">

      <template #form>
        <app-grid-params-field label="出运委托号">
          <el-input v-model.trim="orderGridParams.query.no" clearable placeholder="请输入出运委托号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="orderGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="目的港">
          <el-input v-model.trim="orderGridParams.query.destinationPort" clearable placeholder="请输入目的港"/>
        </app-grid-params-field>
        <app-grid-params-field label="创建时间">
          <el-date-picker v-model="orderGridParams.query.createAtStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-params-field>
        <app-grid-params-field label="至">
          <el-date-picker v-model="orderGridParams.query.createAtEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateOrder()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryOrder()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="orderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="出运委托号" prop="no" width="160">
            <template #default="{row}">
              <el-link type="primary" underline="always" @click="handleOpenOrder(row)">{{ displayNo(row.no) || '-' }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="发票号" width="180" show-overflow-tooltip>
            <template #default="{row}">
              <span>{{ formatInvoiceNos(row.invoiceNos) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="目的港" prop="destinationPort" width="120"/>
          <el-table-column label="总件数" prop="quantity" width="90" align="right">
            <template #default="{row}">
              <span>{{ row.quantity != null ? utils.formatter.number(row.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总箱数" prop="boxes" width="90" align="right">
            <template #default="{row}">
              <span>{{ row.boxes != null ? utils.formatter.number(row.boxes) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总毛重" width="100" align="right">
            <template #default="{row}">
              <span>{{ row.grossWeight != null ? utils.formatter.number(row.grossWeight, {digits: 2}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="体积" width="100" align="right">
            <template #default="{row}">
              <span>{{ row.volume != null ? utils.formatter.number(row.volume, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="110" align="center">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.ShipmentOrderStatus" :value="row.status"/>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip/>
          <el-table-column label="创建时间" prop="createAt" width="140" :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="80">
            <el-button :icon="Delete" type="danger" @click="handleDeleteOrder(row)"/>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="orderCreator" height="320px" title="创建出运委托" width="720px">
    <app-editor-view :editor="orderCreator" show-logs @save="saveOrder">
      <el-form ref="OrderCreateForm" :model="orderCreator.data" label-width="7em" @submit.prevent>
        <div class="grid grid-cols-2 gap-x-4 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="orderCreator.data.customerId" :disabled="orderCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <app-dict-select v-model="orderCreator.data.category" :dictionary="SysDictionary.ShipmentOrderCategory" clearable placeholder="请选择分类" style="width:100%"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="orderCreator.data.remark" :disabled="orderCreator.isEdit" :rows="3" clearable maxlength="1000" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="orderCreator.isLoading" size="default" type="primary" @click="saveOrder">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <shipment-order-edit v-if="!!id" :id="id" @back="backToList" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type ShipmentOrderDto from '@/application/model/dto/ShipmentOrderDto.ts';
import type ShipmentOrderQuery from '@/application/model/query/ShipmentOrderQuery.ts';
import type ShipmentOrderCreateCommand from '@/application/model/command/ShipmentOrderCreateCommand.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import ShipmentOrderEdit from "@/application/view/domain/logistics/ShipmentOrderEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import utils from "@/framework/util/Utils.ts";

function displayNo(no: string | { value?: string } | undefined) {
  if (no == null) return '-';
  return typeof no === 'string' ? no : (no as { value?: string }).value ?? '-';
}

function formatInvoiceNos(arr?: string[]) {
  if (!arr?.length) return '-';
  return arr.join('、');
}

const orderGrid = useDataGrid<ShipmentOrderDto>();
const orderGridParams = useDataGridParams<ShipmentOrderQuery>({});
const orderCreator = useDataEditor<ShipmentOrderCreateCommand>();

const orderCreateForm = useTemplateRef<FormInstance>('OrderCreateForm');
const {id, backToList, openById, onBackToList} = useOpenById();

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await shipmentOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleDeleteOrder = async (order: ShipmentOrderDto) => {
  try {
    await Notifier.messageConfirm('确认删除该出运委托吗？');
    orderGrid.startLoading();
    await shipmentOrderApi.delete(order.id!);
    Notifier.messageSuccess('出运委托已删除');
    await queryOrder();
  } catch (e) {
    // 用户取消操作，忽略错误
  } finally {
    orderGrid.finishLoading();
  }
};

const handleCreateOrder = async () => {
  orderCreator.edit({
    customerId: undefined as unknown as number,
    category: undefined,
    remark: '',
  } as ShipmentOrderCreateCommand);
};

const saveOrder = async () => {
  await get(orderCreateForm)?.validate();
  try {
    const saveData = {...orderCreator.data} as ShipmentOrderCreateCommand;
    orderCreator.startWriting();
    const newOrder = await shipmentOrderApi.create(saveData);
    Notifier.messageSuccess('出运委托已保存');
    orderCreator.close();
    if (newOrder?.id) {
      handleOpenOrder(newOrder);
    }
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleOpenOrder = (order: ShipmentOrderDto) => {
  if (order?.id) {
    openById(order.id);
  }
};

onBackToList(() => queryOrder());
</script>
