<template>
  <app-page v-show="!id">
    <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment">

      <template #form>
        <app-grid-param label="出运单号">
          <el-input v-model.trim="shipmentGridParams.query.no" clearable placeholder="请输入出运单号"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="shipmentGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model.trim="shipmentGridParams.query.invoiceNo" clearable placeholder="请输入发票号"/>
        </app-grid-param>
        <app-grid-param label="创建时间">
          <el-date-picker v-model="shipmentGridParams.query.createAtStart" clearable placeholder="开始日期"  type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="shipmentGridParams.query.createAtEnd" clearable placeholder="结束日期"  type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateShipment()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryShipment()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryShipment(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="shipmentGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleOpenShipment)" label="出运单号" prop="no" width="160"/>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="发票号" prop="invoiceNo" width="140"/>
          <el-table-column label="款号" width="160" show-overflow-tooltip>
            <template #default="{row}">
              <span>{{ formatStyleNos(row.styleNos) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总件数" prop="quantity" width="90" align="right">
            <template #default="{row}">
              <span>{{ row.quantity != null ? utils.formatter.number(row.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="总毛重" width="100" align="right">
            <template #default="{row}">
              <span>{{ row.grossWeight != null ? utils.formatter.number(row.grossWeight, {digits: 2}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际走货船期" prop="actualShipDate" width="120" align="center">
            <template #default="{row}">
              <span>{{ row.actualShipDate ? utils.formatter.date(row.actualShipDate) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运输方式" prop="transportType" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.TransportType)"/>
          <el-table-column label="总金额" width="120" align="right">
            <template #default="{row}">
              <span>{{ row.totalAmount != null ? utils.formatter.money(row.totalAmount, {currency: row.currency}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="110" align="center">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.BulkShipmentStatus" :value="row.status"/>
            </template>
          </el-table-column>
          <el-table-column label="出运状态" prop="deliveryStatus" width="100" align="center">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.BulkShipmentDeliveryStatus" :value="row.deliveryStatus"/>
            </template>
          </el-table-column>
          <el-table-column label="核料状态" prop="materialRemainStatus" width="100" align="center">
            <template #default="{row}">
              <app-dict-render :dictionary="SysDictionary.BulkShipmentMaterialRemainStatus" :value="row.materialRemainStatus"/>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="120" show-overflow-tooltip/>
          <el-table-column label="创建时间" prop="createAt" width="140" :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center"/>
          <el-table-column label="更新时间" prop="updateAt" width="140" :formatter="appGridFormatter.date(SystemFormats.datetime)" align="center"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :icon="Copy" type="primary" @click="handleCopyShipment(row)"/>
              <el-button :icon="Delete" type="danger" @click="handleDeleteShipment(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="shipmentCreator" height="320px" title="创建大货出运单" width="720px">
    <app-editor-view :editor="shipmentCreator" show-logs @save="saveShipment">
      <el-form ref="ShipmentCreateForm" :model="shipmentCreator.data" label-width="7em" @submit.prevent>
        <div class="grid grid-cols-2 gap-x-4 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="shipmentCreator.data.customerId" :disabled="shipmentCreator.isEdit" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item label="发票号" prop="invoiceNo">
            <el-input v-model.trim="shipmentCreator.data.invoiceNo" :disabled="shipmentCreator.isEdit" clearable maxlength="100"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="shipmentCreator.data.remark" :disabled="shipmentCreator.isEdit" :rows="3" clearable maxlength="1000" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="shipmentCreator.isLoading" size="default" type="primary" @click="saveShipment">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-shipment-edit v-if="!!id" :id="id" @back="backToList" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import type BulkShipmentDto from '@/application/model/dto/BulkShipmentDto.ts';
import type BulkShipmentQuery from '@/application/model/query/BulkShipmentQuery.ts';
import type BulkShipmentCreateCommand from '@/application/model/command/BulkShipmentCreateCommand.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import BulkShipmentEdit from "@/application/view/domain/bulk/BulkShipmentEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {get} from "@vueuse/core";
import {SystemFormats} from "@/application/common/const.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import utils from "@/framework/util/Utils.ts";

function formatStyleNos(arr?: string[]) {
  if (!arr?.length) return "-";
  return arr.join("、");
}

const shipmentGrid = useDataGrid<BulkShipmentDto>();
const shipmentGridParams = useDataGridParams<BulkShipmentQuery>({})
const shipmentCreator = useDataEditor<BulkShipmentCreateCommand>();

const shipmentCreateForm = useTemplateRef<FormInstance>('ShipmentCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryShipment = async (reset: boolean = false) => {
  try {
    reset && shipmentGridParams.reset();
    shipmentGrid.startLoading();
    const result = await bulkShipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result)
  } finally {
    shipmentGrid.finishLoading();
  }
};

const handleDeleteShipment = async (shipment: BulkShipmentDto) => {
  try {
    await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该大货出运单吗？');
    shipmentGrid.startLoading();
    await bulkShipmentApi.delete(shipment.id!);
    Notifier.messageSuccess('大货出运单已删除');
    await queryShipment();
  } catch (e) {
    // 用户取消操作，忽略错误
  } finally {
    shipmentGrid.finishLoading();
  }
};

const handleCreateShipment = async () => {
  shipmentCreator.edit({
    customerId: undefined as unknown as number,
    invoiceNo: "",
    remark: "",
  } as BulkShipmentCreateCommand);
};

const saveShipment = async () => {
  await get(shipmentCreateForm)?.validate();
  try {
    const saveData = {...shipmentCreator.data} as BulkShipmentCreateCommand;
    shipmentCreator.startWriting();
    const newShipment = await bulkShipmentApi.create(saveData);
    Notifier.messageSuccess("大货出运单已保存")
    shipmentCreator.close();
    if (newShipment?.id) {
      handleOpenShipment(newShipment);
    }
  } catch (e) {
    shipmentCreator.addError(e as Error);
  } finally {
    shipmentCreator.finishWriting();
  }
};

const handleOpenShipment = (shipment: BulkShipmentDto) => {
  if (shipment?.id) {
    openById(shipment.id);
  }
};

const handleCopyShipment = async (shipment: BulkShipmentDto) => {
  try {
    const fullShipment = await bulkShipmentApi.getById(shipment.id!);
    shipmentCreator.edit({
      customerId: fullShipment.customerId,
      invoiceNo: fullShipment.invoiceNo,
      remark: fullShipment.remark,
    } as BulkShipmentCreateCommand);
  } catch (e) {
    console.error('复制大货出运单失败:', e);
    Notifier.messageError('复制大货出运单失败');
  }
};

onBackToList(() => queryShipment())
</script>
