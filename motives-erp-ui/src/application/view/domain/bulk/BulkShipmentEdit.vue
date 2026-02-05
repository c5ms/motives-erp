<template>
  <app-page :is-loading="shipmentDetail.isLoading">
    <div v-if="shipmentDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="shipmentDetail.isLoading" title="大货出运单信息">
        <template #title>
          <span v-if="shipmentDetail.data!.no" class="ml-2">{{ shipmentDetail.data!.no }}</span>
          <app-dict-render v-if="shipmentDetail.data?.status" :dictionary="SysDictionary.BulkShipmentStatus" :value="shipmentDetail.data.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button :icon="Back" type="primary" @click="handleBack()">返回</el-button>
            <el-button v-if="shipmentDetail.isEditing" :icon="Check" :loading="shipmentDetail.isWriting" type="primary" @click="handleSaveShipment()">保存</el-button>
            <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.startEdit()">修改</el-button>
            <el-button v-if="shipmentDetail.isEditing" :icon="Back" :loading="shipmentDetail.isWriting" type="primary" @click="shipmentDetail.cancelEdit()">取消</el-button>
            <el-button v-if="permissions.submit()" :icon="Check" :loading="shipmentDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button v-if="permissions.revoke()" :icon="Close" :loading="shipmentDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
            <el-button v-if="permissions.canCreateMaterialRemain()" :icon="Notes" :loading="isCreatingMaterialRemain" type="success" @click="handleCreateMaterialRemains()">核料</el-button>
            <el-button v-if="permissions.delete()" :icon="Delete" :loading="shipmentDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="shipmentDetail.isReady" class="px-2 py-2 compact-form">
          <el-form ref="shipmentForm" :model="shipmentDetail.data" label-width="8em" @submit.prevent>
            <div class="pr-24">
              <el-divider class="!mt-1 !mb-3" content-position="left">基本信息</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="出运单号" prop="no">
                  <span>{{ shipmentDetail.data.no || '-' }}</span>
                </el-form-item>
                <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
                  <customer-select-v2 v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.customerId" :disabled="true" placeholder="请选择客户"/>
                  <span v-else>{{ shipmentDetail.data.customer?.shortName || '-' }}</span>
                </el-form-item>
                <el-form-item label="发票号" prop="invoiceNo">
                  <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.invoiceNo" clearable maxlength="100"/>
                  <span v-else>{{ shipmentDetail.data.invoiceNo || '-' }}</span>
                </el-form-item>
                <el-form-item label="品名" prop="productNames">
                  <span v-if="!(shipmentDetail.data.productNames?.length)">-</span>
                  <el-tag v-else v-for="(name, idx) in shipmentDetail.data.productNames" :key="idx" class="mr-1 mb-1" size="small">{{ name }}</el-tag>
                </el-form-item>
                <el-form-item label="款号" prop="styleNos">
                  <span v-if="!(shipmentDetail.data.styleNos?.length)">-</span>
                  <el-tag v-else v-for="(no, idx) in shipmentDetail.data.styleNos" :key="idx" class="mr-1 mb-1" size="small">{{ no }}</el-tag>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">运输与条款</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="实际走货船期" prop="actualShipDate">
                  <el-date-picker v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.actualShipDate" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                  <span v-else>{{ shipmentDetail.data.actualShipDate || '-' }}</span>
                </el-form-item>
                <el-form-item label="运输方式" prop="transportType">
                  <el-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.transportType" clearable placeholder="请选择">
                    <el-option v-for="o in transportOptions" :key="o.value" :label="o.label" :value="o.value"/>
                  </el-select>
                  <span v-else>{{ transportLabel(shipmentDetail.data.transportType) }}</span>
                </el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.PaymentMethod" :value="shipmentDetail.data.paymentMethod"/>
                </el-form-item>
                <el-form-item label="价格条款" prop="incoterms">
                  <app-dict-select v-if="shipmentDetail.isEditing" v-model="shipmentDetail.data.incoterms" :dictionary="BizDictionary.Incoterms" clearable placeholder="请选择"/>
                  <app-dict-render v-else :dictionary="BizDictionary.Incoterms" :value="shipmentDetail.data.incoterms"/>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">汇总信息</el-divider>
              <div class="grid grid-cols-6 gap-x-4">
                <el-form-item label="币种" prop="currency">
                  <app-dict-render v-if="shipmentDetail.data?.currency" :dictionary="BizDictionary.Currency" :value="shipmentDetail.data.currency"/>
                  <span v-else>-</span>
                </el-form-item>
                <el-form-item label="总金额" prop="totalAmount">
                  <span>{{ shipmentDetail.data.totalAmount != null ? utils.formatter.money(shipmentDetail.data.totalAmount, {currency: shipmentDetail.data.currency}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总件数" prop="quantity">
                  <span>{{ shipmentDetail.data.quantity != null ? utils.formatter.number(shipmentDetail.data.quantity) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总毛重" prop="grossWeight">
                  <span>{{ shipmentDetail.data.grossWeight != null ? utils.formatter.number(shipmentDetail.data.grossWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
                <el-form-item label="总净重" prop="netWeight">
                  <span>{{ shipmentDetail.data.netWeight != null ? utils.formatter.number(shipmentDetail.data.netWeight, {digits: 3}) : '-' }}</span>
                </el-form-item>
              </div>

              <el-divider class="!mt-4 !mb-3" content-position="left">备注</el-divider>
              <el-form-item label="备注" prop="remark">
                <el-input v-if="shipmentDetail.isEditing" v-model.trim="shipmentDetail.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                <span v-else>{{ shipmentDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <app-panel :icon="TableFile" title="出运明细">
        <template #buttons>
          <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Check" :loading="isSavingItems" type="success" @click="handleSaveItems()">保存</el-button>
          <el-button v-if="!isAnyEditing && permissions.canEditItems()" :icon="Edit" :loading="isSavingItems" type="primary" @click="startEditAll()">编辑</el-button>
          <el-button v-if="isAnyEditing && permissions.canEditItems()" :icon="Back" :loading="isSavingItems" type="primary" @click="handleCancelEdit()">取消</el-button>
          <el-button v-if="permissions.canEditItems()" :icon="Add" type="primary" @click="openAddSchedules()">添加排产</el-button>
        </template>

        <el-table :data="editableItems.filter(item => !item.isDeleted)" border empty-text="暂无出运明细" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
          <el-table-column label="排产ID" prop="item.productionScheduleId" width="90"/>
          <el-table-column label="订单编号" width="140">
            <template #default="{row}">
              <bulk-order-link v-if="row.item.bulkOrder?.no" :no="row.item.bulkOrder.no"/>
              <span v-else-if="row.item.bulkOrderId">{{ row.item.bulkOrderId }}</span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户订单号" width="160">
            <template #default="{row}">
              <span v-if="row.item.bulkOrder?.customerOrderNo">
                {{ row.item.bulkOrder.customerOrderNo }}{{ row.item.bulkOrder.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '' }}
              </span>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="加工合同编号" width="160">
            <template #default="{row}">
              <production-contract-link v-if="row.item.productionSchedule?.contractId" :contract-id="row.item.productionSchedule.contractId" :contract-no="row.item.productionSchedule.contractNo">
                {{ row.item.productionSchedule.contractNo || '-' }}
              </production-contract-link>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂" width="140">
            <template #default="{row}">
              <span>{{ row.item.factory?.shortName || row.item.factory?.name || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="大货交期" width="110" align="center">
            <template #default="{row}">
              <span>{{ row.item.bulkOrder?.deliveryDate ? utils.formatter.date(row.item.bulkOrder.deliveryDate) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="工厂交期" width="110" align="center">
            <template #default="{row}">
              <span>{{ row.item.deliveryDate || row.item.productionSchedule?.deliveryDate || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="排产数量" width="100" align="right">
            <template #default="{row}">
              <span>{{ row.item.productionSchedule?.quantity != null ? utils.formatter.number(row.item.productionSchedule.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已出运" width="90" align="right">
            <template #default="{row}">
              <span>{{ row.item.productionSchedule?.deliveredQty != null ? utils.formatter.number(row.item.productionSchedule.deliveredQty) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="出运数量" width="100" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.quantity" :controls="false" :min="0" :precision="0"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.quantity != null ? utils.formatter.number(row.item.quantity) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量占比" width="110" align="right">
            <template #default="{row}">
              <span v-if="row.item.quantity != null && totalQuantity > 0">{{ quantityRatio(row.item) }}</span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户走货船期" width="120" align="center">
            <template #default="{row}">
              <el-date-picker v-if="row.isEditing" v-model="row.item.customerShipDate" style="width: 100%" type="date" value-format="YYYY-MM-DD" @change="markChanged(row)"/>
              <span v-else>{{ row.item.customerShipDate ? utils.formatter.date(row.item.customerShipDate) : '-' }}</span>
            </template>
          </el-table-column>

          <el-table-column label="毛重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.grossWeight" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.grossWeight != null ? utils.formatter.number(row.item.grossWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="净重" width="110" align="right">
            <template #default="{row}">
              <el-input-number v-if="row.isEditing" v-model="row.item.netWeight" :controls="false" :min="0" :precision="3"  @change="markChanged(row)"/>
              <span v-else>{{ row.item.netWeight != null ? utils.formatter.number(row.item.netWeight, {digits: 3}) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="包装方式" min-width="120">
            <template #default="{row}">
              <el-input v-if="row.isEditing" v-model.trim="row.item.packingPacking" clearable @change="markChanged(row)"/>
              <span v-else>{{ row.item.packingPacking || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="160">
            <template #default="{row}">
              <el-input v-if="row.isEditing" v-model.trim="row.item.remark" clearable @change="markChanged(row)"/>
              <span v-else>{{ row.item.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="permissions.canEditItems()" label="操作" width="160" align="center" fixed="right">
            <template #default="{row}">
              <el-button-group>
                <el-button :disabled="row.isEditing" :icon="Edit" type="primary" @click="startEdit(row)"/>
                <el-button :icon="Delete" :loading="isSavingItems" type="danger" @click="handleRemoveItem(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
        <div class="mt-2 text-right bg-white p-2">
          <div class="text-red-600 font-bold text-lg">
            <span>总出运数量：{{ utils.formatter.number(totalQuantity) }}</span>
          </div>
        </div>
      </app-panel>

      <el-dialog v-model="addDialogVisible" :close-on-click-modal="false" :close-on-press-escape="false" title="选择排产" width="1200px">
        <div class="mb-4 flex items-center justify-between gap-4">
          <div class="text-gray-600">
            <span v-if="shipmentDetail.data?.currency">当前出运单币种：</span>
            <app-dict-render v-if="shipmentDetail.data?.currency" :dictionary="BizDictionary.Currency" :value="shipmentDetail.data.currency"/>
            <span v-if="shipmentDetail.data?.currency" class="ml-1">，仅可添加同币种（订单成衣币种）排产。</span>
            <span v-else>请选择排产，所选排产对应的订单须为相同成衣币种。</span>
          </div>
          <el-button :icon="Refresh" :loading="scheduleGrid.isLoading" type="primary" @click="loadSchedulesForSelector">刷新</el-button>
        </div>
        <el-table ref="scheduleTable" :data="scheduleGrid.rows" border empty-text="暂无可选择的排产" row-key="id" show-overflow-tooltip @selection-change="(selection: ProductionScheduleDto[])=>scheduleGrid.select(selection)" @row-click="handleScheduleRowClick">
          <el-table-column align="center" type="selection" width="55"/>
          <el-table-column label="ID" prop="id" width="80"/>
          <el-table-column v-slot="{row}" label="订单编号" prop="bulkOrder.no" width="120">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="客户订单号" width="150">
            {{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}
          </el-table-column>
          <el-table-column label="款号" prop="bulkOrder.styleNo" width="100"/>
          <el-table-column label="工厂" prop="factory.shortName" width="140"/>
          <el-table-column align="right" label="排产数量" prop="quantity" width="100"/>
          <el-table-column align="right" label="已出运数量" prop="deliveredQty" width="90">
            <template #default="{row}">
              <span>{{ row.deliveredQty != null ? utils.formatter.number(row.deliveredQty) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="工厂交期" prop="deliveryDate" width="100"/>
          <el-table-column label="订单币种" width="90" align="center">
            <template #default="{row}">
              <app-dict-render v-if="row.bulkOrder?.currency" :dictionary="BizDictionary.Currency" :value="row.bulkOrder.currency"/>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="加工合同编号" prop="contractNo" width="160"/>
        </el-table>
        <template #footer>
          <div class="flex justify-between items-center">
            <span class="text-gray-600">已选择 {{ scheduleGrid.selection.length }} 个排产</span>
            <div class="flex gap-2">
              <el-button @click="addDialogVisible = false">取消</el-button>
              <el-button :disabled="scheduleGrid.selection.length === 0" :loading="isAddingSchedules" type="primary" @click="handleConfirmAddSchedules">确定 ({{ scheduleGrid.selection.length }})</el-button>
            </div>
          </div>
        </template>
      </el-dialog>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {get} from "@vueuse/core";
import {Add, Back, Check, Close, Delete, Edit, FileText, Notes, Refresh, TableFile} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bulkShipmentApi from "@/application/api/bulkShipmentApi.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import type BulkShipmentDto from "@/application/model/dto/BulkShipmentDto.ts";
import type BulkShipmentItemDto from "@/application/model/dto/BulkShipmentItemDto.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkShipmentStatus from "@/application/model/enums/BulkShipmentStatus.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'back'])

const shipmentDetail = useDataDetail<BulkShipmentDto>()
const shipmentForm = useTemplateRef<FormInstance>('shipmentForm')

const permissions = {
  canStartEdit() {
    return !shipmentDetail.isEditing && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  canEditItems() {
    return shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  submit() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name && !shipmentDetail.isEditing;
  },
  revoke() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.EFFECTIVE.name && !shipmentDetail.isEditing;
  },
  delete() {
    return !!shipmentDetail.data?.id && shipmentDetail.data?.status === BulkShipmentStatus.DRAFT.name;
  },
  canCreateMaterialRemain() {
    // 仅提交后、且核料状态为待核料时才能创建核料单
    return !!shipmentDetail.data?.id
      && !shipmentDetail.isEditing
      && shipmentDetail.data?.status === BulkShipmentStatus.EFFECTIVE.name
      && shipmentDetail.data?.materialRemainStatus === 'PENDING'
      && shipmentDetail.data?.items
      && shipmentDetail.data.items.length > 0;
  }
}

const loadShipment = async () => {
  try {
    shipmentDetail.startLoading();
    const shipment = await bulkShipmentApi.getById(props.id);
    if (shipment) {
      shipmentDetail.load(shipment);
    } else {
      notifier.messageError('大货出运单不存在');
    }
  } catch (e) {
    notifier.messageError('加载大货出运单失败');
  } finally {
    shipmentDetail.finishLoading();
  }
};

function handleBack() {
  emits('back');
}

const isSavingItems = ref(false);
const isAddingSchedules = ref(false);
const isCreatingMaterialRemain = ref(false);
const addDialogVisible = ref(false);
const scheduleGrid = useDataGrid<ProductionScheduleDto>();

const {
  markChanged,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyChange,
  startEditAll,
  startEdit,
  isAnyEditing
} = useArrayEditor<BulkShipmentItemDto>(shipmentDetail.data?.items || [])

watch(
  () => shipmentDetail.data?.items,
  (newItems) => {
    initial(newItems || []);
  },
  {deep: true, immediate: true}
);

const totalQuantity = computed(() => {
  return editableItems
    .filter((item: EditableItem<BulkShipmentItemDto>) => !item.isDeleted)
    .reduce((sum: number, editableItem: EditableItem<BulkShipmentItemDto>) => sum + (editableItem.item.quantity || 0), 0);
});

function quantityRatio(row: BulkShipmentItemDto) {
  const total = totalQuantity.value;
  const q = row.quantity || 0;
  if (!total) return "-";
  const ratio = (q / total) * 100;
  return `${utils.formatter.number(ratio, {digits: 2})}%`;
}

const handleRowDblClick = (row: EditableItem<BulkShipmentItemDto>) => {
  if (!row.isEditing && permissions.canEditItems()) {
    startEdit(row);
  }
};

const handleCancelEdit = async () => {
  if (isAnyChange.value) {
    await notifier.messageConfirm('您有未保存的修改，确认要取消吗？');
  }
  restore();
};

const handleSaveShipment = async () => {
  try {
    await get(shipmentForm)?.validate();
    shipmentDetail.startWriting();
    const savedShipment = await bulkShipmentApi.save(shipmentDetail.data);
    shipmentDetail.merge(savedShipment);
    shipmentDetail.endEdit();
    notifier.messageSuccess("大货出运单信息已保存");
    emits('saved');
  } catch (e) {
    notifier.messageError('保存失败');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该大货出运单吗？');
    shipmentDetail.startWriting();
    await bulkShipmentApi.delete(shipmentDetail.data!.id!);
    notifier.messageSuccess('大货出运单删除成功');
    emits('deleted');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认提交该大货出运单吗？');
    shipmentDetail.startWriting();
    const submitted = await bulkShipmentApi.submit(shipmentDetail.data.id);
    shipmentDetail.merge(submitted);
    notifier.messageSuccess('大货出运单提交成功');
    emits('saved');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认撤销该大货出运单吗？');
    shipmentDetail.startWriting();
    const revoked = await bulkShipmentApi.revoke(shipmentDetail.data.id);
    shipmentDetail.merge(revoked);
    notifier.messageSuccess('大货出运单撤销成功');
    emits('saved');
  } finally {
    shipmentDetail.finishWriting();
  }
};

const handleCreateMaterialRemains = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    await notifier.messageConfirm('确认为该出运单创建生产核料单吗？将按照工厂+款号分组创建核料单。');
    isCreatingMaterialRemain.value = true;
    const remains = await bulkShipmentApi.createMaterialRemains(shipmentDetail.data.id);
    notifier.messageSuccess(`已成功创建 ${remains.length} 个核料单`);
    // 重新加载出运单数据以更新核料状态
    await loadShipment();
    emits('saved');
  } catch (e) {
    // 错误由全局处理
  } finally {
    isCreatingMaterialRemain.value = false;
  }
};

async function handleSaveItems() {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  const {changed, deleted} = getChangedItems();
  if (changed.length === 0 && deleted.length === 0) {
    notifier.messageWarning('没有需要保存的修改');
    return;
  }
  isSavingItems.value = true;
  try {
    if (deleted.length > 0) {
      const scheduleIdsToRemove = deleted
        .map(item => item.productionScheduleId)
        .filter(id => id != null) as number[];
      if (scheduleIdsToRemove.length > 0) {
        await bulkShipmentApi.removeSchedules(shipmentDetail.data.id, scheduleIdsToRemove);
      }
    }
    if (changed.length > 0) {
      const payload = changed.map(i => ({
        id: i.id,
        productionScheduleId: i.productionScheduleId,
        quantity: i.quantity,
        customerShipDate: i.customerShipDate,
        grossWeight: i.grossWeight,
        netWeight: i.netWeight,
        packingPacking: i.packingPacking,
        remark: i.remark,
      })) as BulkShipmentItemDto[];
      await bulkShipmentApi.updateItems(shipmentDetail.data.id, payload);
    }
    await loadShipment();
    merge();
    notifier.messageSuccess("明细已保存");
    emits('saved');
  } catch (e) {
    notifier.messageError('保存明细失败');
  } finally {
    isSavingItems.value = false;
  }
}

async function handleRemoveItem(row: EditableItem<BulkShipmentItemDto>) {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  if (!row.item.productionScheduleId) return;
  try {
    await notifier.messageConfirm('确认删除该出运明细吗？');
    isSavingItems.value = true;
    const updatedShipment = await bulkShipmentApi.removeSchedules(shipmentDetail.data.id, [row.item.productionScheduleId]);
    shipmentDetail.merge(updatedShipment);
    if (updatedShipment?.items) {
      initial(updatedShipment.items);
    }
    notifier.messageSuccess("已删除");
    emits('saved');
  } catch (e) {
    notifier.messageError('删除失败');
  } finally {
    isSavingItems.value = false;
  }
}

async function openAddSchedules() {
  if (!shipmentDetail.data?.id) {
    notifier.messageWarning('请先保存大货出运单');
    return;
  }
  addDialogVisible.value = true;
  await loadSchedulesForSelector();
}

const loadSchedulesForSelector = async () => {
  if (!shipmentDetail.data?.id) return;
  try {
    scheduleGrid.startLoading();
    const rows = await bulkShipmentApi.listAvailableSchedules(shipmentDetail.data.id);
    scheduleGrid.updateRows(rows || []);
  } catch (error) {
    console.error('加载排产失败:', error);
    notifier.messageError('加载排产失败');
  } finally {
    scheduleGrid.finishLoading();
  }
};

function handleScheduleRowClick(row: ProductionScheduleDto) {
  const table = document.querySelector('.el-dialog .el-table') as HTMLElement & { toggleRowSelection?: (row: unknown, selected?: boolean) => void };
  if (table?.toggleRowSelection && row) {
    const selected = scheduleGrid.selection.some((s: ProductionScheduleDto) => s.id === row.id);
    scheduleGrid.select(selected ? scheduleGrid.selection.filter((s: ProductionScheduleDto) => s.id !== row.id) : [...scheduleGrid.selection, row]);
  }
}

async function handleConfirmAddSchedules() {
  if (!shipmentDetail.data?.id || scheduleGrid.selection.length === 0) return;
  const selected = scheduleGrid.selection as ProductionScheduleDto[];
  const orderCurrencies = [...new Set(selected.map(s => s.bulkOrder?.currency).filter(Boolean))];
  if (orderCurrencies.length > 1) {
    notifier.messageWarning('所选排产对应的订单币种不一致，仅可添加同币种排产');
    return;
  }
  if (shipmentDetail.data.currency && selected.some(s => s.bulkOrder?.currency !== shipmentDetail.data?.currency)) {
    notifier.messageWarning('所选排产与当前出运单币种（订单币种）不一致，仅可添加同币种排产');
    return;
  }
  isAddingSchedules.value = true;
  try {
    const scheduleIds = selected.map((s: ProductionScheduleDto) => s.id!).filter(Boolean);
    const updated = await bulkShipmentApi.addSchedules(shipmentDetail.data.id, scheduleIds);
    shipmentDetail.merge(updated);
    if (updated?.items) {
      initial(updated.items);
    }
    addDialogVisible.value = false;
    scheduleGrid.clear();
    notifier.messageSuccess('已添加');
    emits('saved');
  } catch (e) {
    notifier.messageError('添加失败');
  } finally {
    isAddingSchedules.value = false;
  }
}

const transportOptions = [
  {label: "快递", value: "EXPRESS"},
  {label: "国内陆运", value: "DOMESTIC_LAND"},
  {label: "国际陆运", value: "INTERNATIONAL_LAND"},
  {label: "空运", value: "AIR_FREIGHT"},
  {label: "海运", value: "SEA_FREIGHT"},
];

function transportLabel(v?: string) {
  return transportOptions.find(o => o.value === v)?.label || (v || "-");
}

loadShipment();
</script>

<style scoped>
.compact-form :deep(.el-form-item) {
  margin-bottom: 14px;
}
.compact-form :deep(.el-form-item__label) {
  padding-right: 8px;
}
.compact-form :deep(.el-divider__text) {
  font-weight: 600;
  color: #409eff;
}
</style>
