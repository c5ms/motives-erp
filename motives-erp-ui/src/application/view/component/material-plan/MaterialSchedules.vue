<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <el-descriptions :column="2" border size="small" direction="horizontal">
      <el-descriptions-item label="订单编号">
        <sales-order-detail-link v-if="props.plan.salesOrder?.no" :no="props.plan.salesOrder.no"/>
        <span v-else class="text-gray-400">-</span>
      </el-descriptions-item>
      <el-descriptions-item label="客户订单号">
        <span class="font-semibold">{{ props.plan.salesOrder?.customerOrderNo || '-' }}{{ props.plan.salesOrder?.customerOrderItemNo ? '-' + props.plan.salesOrder.customerOrderItemNo : '' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="客户">{{ props.plan.customer?.shortName || '-' }}</el-descriptions-item>
      <el-descriptions-item label="款号">
        <span class="font-mono font-semibold">{{ props.plan.styleNo || '-' }}</span>
      </el-descriptions-item>
    </el-descriptions>
    <el-descriptions :column="9" border size="small" direction="vertical">
      <el-descriptions-item label="物料" >
        <span class="font-semibold text-blue-600">{{ props.plan.material?.name || '-' }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="部位" >
        <span>{{ plan.salesOrderMaterial.part }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="物料类型" >
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="plan.salesOrderMaterial.category" plain/>
      </el-descriptions-item>
      <el-descriptions-item label="物料分类" >
        <app-dict-render v-if="plan.salesOrderMaterial.category === MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="plan.salesOrderMaterial.subcategory" plain/>
        <app-dict-render v-if="plan.salesOrderMaterial.category === MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="plan.salesOrderMaterial.subcategory" plain/>
      </el-descriptions-item>
      <el-descriptions-item label="损耗率" >
        <span>{{ plan.salesOrderMaterial.lossRate }}%</span>
      </el-descriptions-item>
      <el-descriptions-item label="规格">
        <span>{{ plan.salesOrderMaterial?.specification }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="成分">
        <span>{{ plan.salesOrderMaterial?.composition }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="幅宽">
        <span>{{ plan.salesOrderMaterial?.width }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="克重">
        <span>{{ plan.salesOrderMaterial?.gramWeight }}</span>
      </el-descriptions-item>
    </el-descriptions>

    <div class="flex justify-center items-center space-x-1 border p-1 border-gray-200 bg-blue-50 w-full">
      <div class="grow">
        <progress-line :value="plan.acquiredQty || 0" :total="plan.demandQty || 0" warning-if-overflow />
      </div>
      <span class="text-sm text-gray-600 ml-2">已采购: {{ plan.acquiredQty || 0 }} / 需求: {{ plan.demandQty || 0 }}</span>
    </div>

    <app-panel title="采购计划列表" :isLoading="isLoading" class="flex-1">
      <template #buttons>
        <el-button type="primary" :icon="Plus" size="small" :loading="isLoading" @click="handleAddNew">新增采购计划</el-button>
        <el-button type="primary" :icon="Refresh" size="small" :loading="isLoading" @click="querySchedules()">刷新</el-button>
      </template>
      <el-table height="auto" row-key="id" border :data="editableSchedules" highlight-current-row show-overflow-tooltip native-scrollbar>
        <el-table-column type="expand" width="50" v-slot="{row}">
          <material-schedule-items :items="row.item.items" :disabled="row.item.ordered || !row.isEditing" :is-saving="savingScheduleId === row.item.id" :supplier-id="row.item.supplierId" :material-id="props.plan.materialId" :unit-price="row.item.unitPrice" :currency="row.item.currency" @change="handleItemsChange(row)"/>
        </el-table-column>
        <el-table-column label="#" prop="item.id" width="60" align="center" v-slot="{row}">
          <span v-if="row.item.id">{{ row.item.id }}</span>
          <app-tag type="info" size="small" v-else>新建</app-tag>
        </el-table-column>
        <el-table-column label="供应商" min-width="150" v-slot="{row}">
          <supplier-select v-if="row.isEditing && !row.item.ordered" v-model="row.item.supplierId" placeholder="请选择供应商" @change="handleScheduleChange(row)" style="width: 100%"/>
          <span v-else class="font-semibold text-blue-500">{{ row.item.supplier?.shortName || '-' }}</span>
        </el-table-column>
        <el-table-column label="交期" width="140" v-slot="{row}">
          <el-date-picker v-if="row.isEditing && !row.item.ordered" v-model="row.item.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期" @change="handleScheduleChange(row)" style="width: 100%"/>
          <span v-else>{{ row.item.deliveryDate || '-' }}</span>
        </el-table-column>
        <el-table-column label="币种" width="100" align="center" v-slot="{row}">
          <app-dict-select v-if="row.isEditing && !row.item.ordered" v-model="row.item.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" @change="handleScheduleChange(row)" style="width: 100%"/>
          <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="row.item.currency"/>
        </el-table-column>
        <el-table-column label="单价" width="120" align="right" v-slot="{row}">
          <el-input-number v-if="row.isEditing && !row.item.ordered" v-model="row.item.unitPrice" :precision="8" :min="0" :controls="false" @change="handleScheduleChange(row)" style="width: 100%"/>
          <span v-else class="text-orange-600">{{ row.item.unitPrice ? formatMoney(row.item.unitPrice, row.item.currency) : '-' }}</span>
        </el-table-column>
        <el-table-column label="采购数量" width="100" align="right" v-slot="{row}">
          <span class="font-semibold text-orange-600">{{ row.item.quantity || 0 }}</span>
        </el-table-column>
        <el-table-column label="总金额" width="120" align="right" v-slot="{row}">
          <span class="font-bold text-orange-600">{{ row.item.totalAmount ? formatMoney(row.item.totalAmount, row.item.currency) : '-' }}</span>
        </el-table-column>
        <el-table-column label="下单状态" width="100" align="center" v-slot="{row}">
          <app-tag type="success" size="small" v-if="row.item.ordered">已下单</app-tag>
          <app-tag type="warning" size="small" v-else>未下单</app-tag>
        </el-table-column>
        <el-table-column label="采购单号" prop="item.purchaseOrderNo" width="140" v-slot="{row}">
          <span v-if="row.item.purchaseOrderNo" class="text-blue-600 cursor-pointer" @click.stop="handleOpenPurchaseOrder(row.item)">{{ row.item.purchaseOrderNo }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="操作" width="200" align="center" fixed="right" v-slot="{row}">
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleEdit(row)" :disabled="row.isEditing || row.item.ordered" size="small" v-if="!row.isEditing && !row.item.ordered">编辑</el-button>
            <el-button type="success" :icon="Check" @click="handleSave(row)" :loading="savingScheduleId === row.item.id" :disabled="!row.isEditing || row.item.ordered" size="small" v-if="row.isEditing">保存</el-button>
            <el-button type="warning" :icon="Close" @click="handleCancel(row)" :disabled="savingScheduleId === row.item.id" size="small" v-if="row.isEditing">取消</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete(row.item)" :disabled="row.item.ordered || row.isEditing" size="small" v-if="!row.isEditing && !row.item.ordered">删除</el-button>
          </el-button-group>
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script setup lang="ts">
import {Check, Close, Delete, Edit, Plus, Refresh} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import materialScheduleApiV2 from "@/application/api/materialScheduleApiV2.ts";
import type MaterialScheduleDto from "@/application/model/dto/MaterialScheduleDto.ts";
import type MaterialScheduleItemDto from "@/application/model/dto/MaterialScheduleItemDto.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import type MaterialPlanDtoV2 from "@/application/model/dto/MaterialPlanDtoV2.ts";
import type MaterialPlanItemDto from "@/application/model/dto/MaterialPlanItemDto.ts";
import {onMounted, ref} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import materialPlanApiV2 from "@/application/api/materialPlanApiV2.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialScheduleItems from "./MaterialScheduleItems.vue";

const props = defineProps<{
  plan: MaterialPlanDtoV2;
}>();

const emits = defineEmits<{
  changed: [];
}>();

interface EditableSchedule {
  item: MaterialScheduleDto;
  isEditing: boolean;
  originalItem?: MaterialScheduleDto;
}

const schedules = ref<MaterialScheduleDto[]>([]);
const editableSchedules = ref<EditableSchedule[]>([]);
const isLoading = ref(false);
const savingScheduleId = ref<number | undefined>();

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await materialScheduleApiV2.listByPlanId(props.plan.id!);
    editableSchedules.value = schedules.value.map(schedule => ({
      item: {...schedule},
      isEditing: false
    }));
  } finally {
    isLoading.value = false;
  }
};

const handleAddNew = () => {
  const items = props.plan.items?.map((planItem: MaterialPlanItemDto) => ({
    planItemId: planItem.id,
    salesOrderItemId: planItem.salesOrderItemId,
    salesOrderItem: planItem.salesOrderItem,
    planItem: {
      id: planItem.id,
      demandQty: planItem.demandQty,
      acquiredQty: planItem.acquiredQty,
      pendingQty: planItem.pendingQty,
      materialColor: planItem.materialColor,
      materialSize: planItem.materialSize,
      materialConsumption: planItem.materialConsumption,
      materialLossRate: planItem.materialLossRate
    },
    quantity: Math.max(0, (Number(planItem.demandQty) || 0) - (Number(planItem.acquiredQty) || 0))
  } as MaterialScheduleItemDto));

  const newSchedule: MaterialScheduleDto = {
    supplierId: undefined,
    currency: SystemDefaults.currency,
    items: items
  };

  editableSchedules.value.unshift({
    item: newSchedule,
    isEditing: true,
    originalItem: undefined
  });
};

const handleEdit = (row: EditableSchedule) => {
  row.originalItem = {...row.item};
  row.isEditing = true;
  if (!row.item.items || row.item.items.length === 0) {
    const items = props.plan.items?.map((planItem: MaterialPlanItemDto) => ({
      planItemId: planItem.id,
      salesOrderItemId: planItem.salesOrderItemId,
      salesOrderItem: planItem.salesOrderItem,
      planItem: {
        id: planItem.id,
        demandQty: planItem.demandQty,
        acquiredQty: planItem.acquiredQty,
        pendingQty: planItem.pendingQty,
        materialColor: planItem.materialColor,
        materialSize: planItem.materialSize,
        materialConsumption: planItem.materialConsumption,
        materialLossRate: planItem.materialLossRate
      },
      quantity: Math.max(0, (Number(planItem.demandQty) || 0) - (Number(planItem.acquiredQty) || 0))
    } as MaterialScheduleItemDto));
    row.item.items = items;
  }
};

const handleCancel = (row: EditableSchedule) => {
  if (row.originalItem) {
    row.item = {...row.originalItem};
  } else {
    const index = editableSchedules.value.findIndex(s => s === row);
    if (index !== -1) {
      editableSchedules.value.splice(index, 1);
    }
  }
  row.isEditing = false;
  row.originalItem = undefined;
};

const handleScheduleChange = (row: EditableSchedule) => {
  calculateTotalAmount(row.item);
};

const handleItemsChange = (row: EditableSchedule) => {
  if (row.item.items) {
    row.item.quantity = row.item.items.reduce((sum: number, item: MaterialScheduleItemDto) => sum + (Number(item.quantity) || 0), 0);
    calculateTotalAmount(row.item);
  }
};

const calculateTotalAmount = (schedule: MaterialScheduleDto) => {
  if (schedule.unitPrice && schedule.quantity) {
    schedule.totalAmount = Number(schedule.unitPrice) * Number(schedule.quantity);
  } else {
    schedule.totalAmount = undefined;
  }
};

const handleSave = async (row: EditableSchedule) => {
  if (!row.item.supplierId) {
    Notifier.messageWarning('请选择供应商');
    return;
  }
  if (!row.item.deliveryDate) {
    Notifier.messageWarning('请选择交期');
    return;
  }
  if (!row.item.currency) {
    Notifier.messageWarning('请选择币种');
    return;
  }
  if (!row.item.unitPrice || row.item.unitPrice <= 0) {
    Notifier.messageWarning('请输入单价');
    return;
  }
  if (!row.item.items || row.item.items.length === 0) {
    Notifier.messageWarning('没有可采购的项目');
    return;
  }
  const hasQuantity = row.item.items.some(item => (Number(item.quantity) || 0) > 0);
  if (!hasQuantity) {
    Notifier.messageWarning('请至少设置一条采购数量大于0的明细');
    return;
  }
  if (!props.plan?.id) {
    Notifier.messageError('物料需求计划ID不存在');
    return;
  }

  try {
    savingScheduleId.value = row.item.id;
    const saved = await materialScheduleApiV2.saveSchedule(props.plan.id, row.item);
    row.item = {...saved};
    row.isEditing = false;
    row.originalItem = undefined;
    Notifier.messageSuccess(row.item.id ? '采购计划已更新' : '采购计划已创建');
    await querySchedules();
    await refreshPlan();
    emits('changed');
  } catch (e) {
    console.error('保存采购计划失败:', e);
  } finally {
    savingScheduleId.value = undefined;
  }
};

const handleDelete = async (schedule: MaterialScheduleDto) => {
  if (!schedule.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该采购计划吗？');
    isLoading.value = true;
    await materialScheduleApiV2.deleteSchedule(schedule.id);
    Notifier.messageSuccess('删除成功');
    await querySchedules();
    await refreshPlan();
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};

const refreshPlan = async () => {
  try {
    const updated = await materialPlanApiV2.getById(props.plan.id!);
    Object.assign(props.plan, updated);
  } catch (e) {
    console.error('刷新物料计划失败:', e);
  }
};

const handleOpenPurchaseOrder = (schedule: MaterialScheduleDto) => {
  if (schedule.purchaseOrderId) {
    window.open(`/materialPurchaseOrder/${schedule.purchaseOrderId}`, '_blank');
  }
};

onMounted(async () => {
  await querySchedules();
});

</script>
