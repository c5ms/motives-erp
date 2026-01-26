<template>
  <app-page>
    <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment">
      <template #form>
        <app-grid-params-field label="出货编号">
          <el-input v-model="shipmentGridParams.query.no" clearable placeholder="请输入出货编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="大货订单ID">
          <el-input-number v-model="shipmentGridParams.query.bulkOrderId" :controls="false" clearable placeholder="大货订单ID"/>
        </app-grid-params-field>
        <app-grid-params-field label="加工厂">
          <factory-select v-model="shipmentGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="shipmentGridParams.query.status" :dictionary="SysDictionary.ShipmentStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="出货日期" label-width="4em">
          <el-date-picker
            v-model="shipmentDateRange"
            type="daterange"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="handleShipmentDateRangeChange"
          />
        </app-grid-params-field>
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
          <el-table-column label="出货编号" prop="no" width="120" :formatter="appGridFormatter.link(handleEditShipment)"/>
          <el-table-column label="出货日期" prop="shipmentDate" width="110" :formatter="appGridFormatter.date('YYYY-MM-DD')"/>
          <el-table-column label="大货订单" prop="bulkOrder.no" width="120" v-slot="{row}">
            <bulk-order-link v-if="row.bulkOrder?.id && row.bulkOrder?.no" :id="row.bulkOrder.id" :display="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column label="客户" prop="bulkOrder.customer.shortName" width="100"/>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column label="客户订单号" prop="bulkOrder.customerOrderNo" width="120"/>
          <el-table-column label="加工厂" prop="factory.shortName" width="100"/>
          <el-table-column label="出货数量" prop="quantity" align="right" width="90" :formatter="appGridFormatter.number()"/>
          <el-table-column label="单价" prop="unitPrice" v-slot="{row}" align="right" width="100">
            <span v-if="row.unitPrice != null">{{ XEUtils.commafy(row.unitPrice, {digits: 2}) }} {{ row.currency }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="总金额" prop="totalAmount" v-slot="{row}" align="right" width="120">
            <span v-if="row.totalAmount != null">{{ XEUtils.commafy(row.totalAmount, {digits: 2}) }} {{ row.currency }}</span>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="币种" prop="currency" align="center" width="70"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.ShipmentStatus)"/>
          <el-table-column label="生产排产ID" prop="productionScheduleId" width="100" align="center"/>
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date('YYYY-MM-DD HH:mm:ss')"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyShipment(row)"></el-button>
              <el-button :disabled="!ShipmentService.canDelete(row)" :icon="Delete" @click="deleteShipment(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    
    <app-editor-window :editor="shipmentEditor" height="700px" title="出货管理" width="1000px">
      <app-editor-view :editor="shipmentEditor" show-logs @save="saveShipment">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!ShipmentService.canEdit(shipmentEditor.data)" :icon="Save" :loading="shipmentEditor.isLoading" @click="saveShipment">保存</el-button>
            <el-button :disabled="!ShipmentService.canDelete(shipmentEditor.data)" :icon="Delete" :loading="shipmentEditor.isLoading" @click="deleteShipment(shipmentEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="shipmentForm" :model="shipmentEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{required:true,message:'出货日期必填'}]" label="出货日期" prop="shipmentDate">
                    <el-date-picker v-model="shipmentEditor.data.shipmentDate" clearable format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'大货订单必填'}]" label="大货订单ID" prop="bulkOrderId">
                    <el-input-number v-model="shipmentEditor.data.bulkOrderId" :controls="false" :min="1" placeholder="大货订单ID" style="width: 100%"/>
                  </el-form-item>
                  <el-form-item :rules="[{required:true,message:'加工厂必填'}]" label="加工厂" prop="factoryId">
                    <factory-select v-model="shipmentEditor.data.factoryId" clearable placeholder="请选择加工厂"/>
                  </el-form-item>
                  <el-form-item label="生产排产ID" prop="productionScheduleId">
                    <el-input-number v-model="shipmentEditor.data.productionScheduleId" :controls="false" :min="1" placeholder="生产排产ID" style="width: 100%"/>
                  </el-form-item>
                  <el-form-item label="出货数量" prop="quantity">
                    <el-input-number v-model="shipmentEditor.data.quantity" :controls="false" :min="0" placeholder="出货数量" style="width: 100%"/>
                  </el-form-item>
                  <el-form-item label="单价" prop="unitPrice">
                    <el-input-number v-model="shipmentEditor.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" placeholder="单价" style="width: 100%"/>
                  </el-form-item>
                  <el-form-item label="总金额" prop="totalAmount">
                    <el-input-number v-model="shipmentEditor.data.totalAmount" :controls="false" :min="0" :precision="2" :step="1" placeholder="总金额" style="width: 100%"/>
                  </el-form-item>
                  <el-form-item label="币种" prop="currency">
                    <app-dict-select v-model="shipmentEditor.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择币种"/>
                  </el-form-item>
                  <el-form-item label="状态" prop="status">
                    <app-dict-select v-model="shipmentEditor.data.status" :dictionary="SysDictionary.ShipmentStatus" placeholder="请选择状态"/>
                  </el-form-item>
                </div>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="shipmentEditor.data.remark" type="textarea" :rows="3" clearable maxlength="1000" placeholder="请输入备注"/>
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef} from "vue";
import {Add, Copy, Delete, Save, Search, Undo, CloseOne} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import shipmentApi from "@/application/api/shipmentApi.ts";
import type ShipmentDto from "@/application/model/dto/ShipmentDto";
import type ShipmentQuery from "@/application/model/query/ShipmentQuery";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import ShipmentService from "@/application/service/ShipmentService.ts";
import ShipmentStatus from "@/application/model/enums/ShipmentStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";

const shipmentForm = useTemplateRef<FormInstance>('shipmentForm')
const shipmentEditor = useDataEditor<ShipmentDto>();
const shipmentGrid = useDataGrid<ShipmentDto>();
const shipmentGridParams = useDataGridParams<ShipmentQuery>({})

const shipmentDateRange = ref<string[]>([])

const queryShipment = async (reset: boolean = false) => {
  try {
    reset && shipmentGridParams.reset();
    shipmentGrid.startLoading();
    const result = await shipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result);
  } finally {
    shipmentGrid.finishLoading();
  }
};

const handleShipmentDateRangeChange = (dates: string[] | null) => {
  if (dates && dates.length === 2) {
    shipmentGridParams.query.shipmentDateFrom = dates[0]
    shipmentGridParams.query.shipmentDateTo = dates[1]
  } else {
    shipmentGridParams.query.shipmentDateFrom = undefined
    shipmentGridParams.query.shipmentDateTo = undefined
  }
}

const handleCreateShipment = () => {
  shipmentEditor.edit({
    shipmentDate: new Date().toISOString().split('T')[0],
    status: ShipmentStatus.DRAFT.name
  });
}

const handleEditShipment = async (row: ShipmentDto) => {
  try {
    const data = await shipmentApi.getById(row.id!);
    shipmentEditor.edit(data);
  } catch (e) {
    shipmentEditor.addError(e as Error);
  }
}

const handleCopyShipment = (row: ShipmentDto) => {
  try {
    const copyData = XEUtils.clone(row, true);
    delete copyData.id;
    delete copyData.version;
    delete copyData.no;
    copyData.shipmentDate = new Date().toISOString().split('T')[0];
    shipmentEditor.edit(copyData);
  } catch (e) {
    shipmentEditor.addError(e as Error);
  }
}

const saveShipment = async () => {
  await shipmentForm.value?.validate();
  try {
    shipmentEditor.startWriting();
    const response = await shipmentApi.save(shipmentEditor.data);
    shipmentEditor.merge(response);
    shipmentEditor.addSuccess("出货已保存");
    await queryShipment();
  } catch (e) {
    shipmentEditor.addError(e as Error);
  } finally {
    shipmentEditor.finishWriting();
  }
}

const deleteShipment = async (shipment: ShipmentDto) => {
  if (!ShipmentService.canDelete(shipment)) {
    return
  }
  
  await Notifier.messageConfirm('您确定要删除该出货吗？');
  try {
    shipmentEditor.startWriting();
    await shipmentApi.delete(shipment.id!);
    await queryShipment();
    shipmentEditor.addWarning("出货已删除");
    shipmentEditor.close();
  } catch (e) {
    shipmentEditor.addError(e as Error);
  } finally {
    shipmentEditor.finishWriting();
  }
}

onMounted(() => {
  queryShipment();
});
</script>
