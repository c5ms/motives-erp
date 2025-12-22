<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <el-descriptions :column="2" border size="small">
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
      <el-descriptions-item label="订单件数">
        <span class="font-semibold text-blue-600">{{ props.plan.salesOrder?.totalQuantity || 0 }}</span>
      </el-descriptions-item>
      <el-descriptions-item label="订单交期">
        <span class="font-semibold">{{ plan.salesOrder?.deliveryDate || '-' }}</span>
      </el-descriptions-item>
    </el-descriptions>

    <div class="flex justify-center items-center space-x-1 border p-1 border-gray-200 bg-blue-50 w-full">
      <div class="w-12">
        <app-tag v-if="plan.scheduleCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!plan.scheduleCompleted" type="primary">未完成</app-tag>
      </div>
      <div class="grow">
        <progress-line :value="plan.scheduled || 0" :total="plan.demand || 0" warning-if-overflow />
      </div>
      <el-button type="primary" :icon="Check" @click="handleCompleteSchedule" v-if="!plan.scheduleCompleted" :disabled="plan.scheduleCompleted">完成排产</el-button>
      <el-button type="primary" :icon="Undo" @click="handlePendingSchedule" v-if="plan.scheduleCompleted" :disabled="!plan.scheduleCompleted">继续排产</el-button>
    </div>

    <div class="flex-1 flex gap-1 grow">
      <app-panel title="排产列表" :isLoading="isLoading" class="flex-1">
        <template #buttons>
          <el-button v-if="isDev" type="warning" :icon="MagicStick" size="small" :loading="isRandomFilling" @click="handleRandomFill">随机排产</el-button>
          <el-button type="primary" :icon="Refresh" size="small" :loading="isLoading" @click="querySchedules()">刷新</el-button>
        </template>
        <div class="space-y-2">
          <production-schedule-chart :schedules="schedules"/>
          <el-table height="auto" row-key="id" border :data="schedules" highlight-current-row show-overflow-tooltip @row-click="handleSelectSchedule" :row-class-name="getRowClassName">
            <el-table-column label="#" prop="id" width="60" align="center"/>
            <el-table-column label="工厂" prop="factory.shortName" v-slot="{row}">
              <span class="font-semibold text-blue-500">{{ row.factory?.shortName || '-' }}</span>
            </el-table-column>
            <el-table-column label="工厂交期" prop="deliveryDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
            <el-table-column label="面料到场" prop="fabricArrivalDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
            <el-table-column label="排产数量" prop="quantity" width="60" align="right" v-slot="{row}">
              <span class="font-semibold text-orange-600">{{ row.quantity || 0 }}</span>
            </el-table-column>
            <el-table-column label="加工单价" width="80" align="right" v-slot="{row}">
              <span class="text-orange-600">{{ row.unitPrice ? formatMoney(row.unitPrice, row.currency) : '-' }}</span>
            </el-table-column>
            <el-table-column label="总金额" width="80" align="right" v-slot="{row}">
              <span class="font-bold text-orange-600">{{ row.totalAmount ? formatMoney(row.totalAmount, row.currency) : '-' }}</span>
            </el-table-column>
            <el-table-column label="合同状态" width="80" align="center" v-slot="{row}">
              <app-tag type="success" size="small" v-if="row.contracted">已签合同</app-tag>
              <app-tag type="warning" size="small" v-else>未签合同</app-tag>
            </el-table-column>
          </el-table>
        </div>
      </app-panel>
      <app-panel class="flex-1">
        <template #title>
          {{scheduleEditor.isEdit ? `编辑排产 #${scheduleEditor.data.id}` : '新建排产'}}
        </template>
        <template #buttons>
          <el-button type="primary" :icon="AddOne" size="small" @click="handleNew" v-if="scheduleEditor.isEdit && canSchedule">新建</el-button>
          <el-button type="danger" :icon="Delete" size="small" @click="handleDelete(scheduleEditor.data)" v-if="scheduleEditor.isEdit && permissions.delete(scheduleEditor.data)">删除</el-button>
          <el-button type="primary" :icon="Save" size="small" :loading="scheduleEditor.isWriting" @click="handleSave" v-if="canSchedule">{{ scheduleEditor.isEdit ? '更新' : '保存' }}</el-button>
        </template>
        <el-form ref="scheduleFormRef" :model="scheduleEditor.data" label-width="7em" @submit.prevent>
          <el-form-item label="生产工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
            <factory-select v-model="scheduleEditor.data.factoryId" placeholder="请选择工厂" :disabled="scheduleEditor.isEdit || !canSchedule"/>
          </el-form-item>
          <el-form-item label="工厂交期" prop="deliveryDate" :rules="[{required: true, message: '请选择工厂交期', trigger: 'change'}]">
            <el-date-picker v-model="scheduleEditor.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期" :disabled="scheduleEditor.isEdit || !canSchedule"/>
          </el-form-item>
          <el-form-item label="面料到场日" prop="fabricArrivalDate" :rules="[{required: true, message: '请选择主面料到场日', trigger: 'change'}]">
            <el-date-picker v-model="scheduleEditor.data.fabricArrivalDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择主面料到场日" :disabled="scheduleEditor.isEdit || !canSchedule"/>
          </el-form-item>
          <el-form-item label="加工费币种" prop="currency" :rules="[{required: true, message: '请选择币种', trigger: 'change'}]" >
            <app-dict-select  v-model="scheduleEditor.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" :disabled="scheduleEditor.isEdit || !canSchedule"/>
          </el-form-item>
          <el-form-item label="加工费单价" prop="unitPrice" :rules="[{required: true, message: '请输入单价', trigger: 'blur'}]">
            <el-input-number v-model="scheduleEditor.data.unitPrice" align="left" :precision="2" :min="0" :controls="false" :disabled="scheduleEditor.isEdit || !canSchedule"/>
          </el-form-item>
          <el-form-item label="排产项目" v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0">
            <el-table :data="scheduleEditor.data.items" border stripe size="small">
              <el-table-column label="颜色" prop="salesOrderItem.color" width="60" align="center" class-name="font-semibold"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="60" align="center" class-name="font-semibold"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="80" align="right" class-name="text-gray-600"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="80" align="right" class-name="text-blue-500"/>
              <el-table-column label="待排数量" width="80" align="right" v-slot="{row}" class-name="text-orange-600 font-semibold">
                {{ (row.planItem?.demand || 0) - (row.planItem?.scheduled || 0) }}
              </el-table-column>
              <el-table-column label="排产数量" prop="quantity" min-width="80" align="left">
                <template #header>
                  <div class="flex justify-between">
                    <span>排产数量</span>
                    <el-button text :loading="scheduleEditor.isWriting" @click="handleMaxSchedule" :icon="UpSquare" :disabled="!canSchedule" size="small">全量排产</el-button>
                  </div>
                </template>
                <template #default="{row}">
                  <el-input-number v-model="row.quantity" :step="1" :min="0"  :disabled="!canSchedule"/>
                </template>
              </el-table-column>
            </el-table>
            <div v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0" class="bg-gray-50 px-3 py-2 border border-gray-200 mt-1">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-600">排产数量合计：</span>
                <span class="font-bold text-blue-600 text-lg">{{ getTotalScheduleQuantity() }} 件</span>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </div>
</template>

<script setup lang="ts">
import {AddOne, Check, Delete, Refresh, Save, Undo, UpSquare} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import {computed, onMounted, ref, useTemplateRef} from "vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {FormInstance} from "element-plus";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import productionScheduleService from "@/application/service/ProductionScheduleService.ts";
import productionPlanService from "@/application/service/ProductionPlanService.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import ProductionScheduleChart from "./ProductionScheduleChart.vue";

const props = defineProps<{
  plan: ProductionPlanDto;
}>();

const emits = defineEmits<{
  changed: [];
}>();

const schedules = ref<ProductionScheduleDto[]>([]);
const isLoading = ref(false);
const isRandomFilling = ref(false);
const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const isDev = !import.meta.env.PROD;

const canSchedule = computed(() => {
  return productionPlanService.canSchedule(props.plan);
});

const permissions = {
  edit(schedule: ProductionScheduleDto) {
    return canSchedule.value && productionScheduleService.canEdit(schedule);
  },
  delete(schedule: ProductionScheduleDto) {
    return canSchedule.value && productionScheduleService.canDelete(schedule);
  }
};

const formatMoney = (amount: number, currency?: string) => {
  return utils.formatter.money(amount, {currency: currency || 'CNY'});
};

const querySchedules = async () => {
  try {
    isLoading.value = true;
    schedules.value = await productionScheduleApi.listByPlanId(props.plan.id!);
  } finally {
    isLoading.value = false;
  }
};

const getTotalScheduleQuantity = () => {
  if (!scheduleEditor.data.items) return 0;
  return scheduleEditor.data.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
};

const handleNew = () => {
  if (!canSchedule.value) {
    return;
  }
  const items = props.plan.items?.map((planItem: ProductionPlanItemDto) => ({
    planItemId: planItem.id,
    salesOrderItemId: planItem.salesOrderItemId,
    salesOrderItem: planItem.salesOrderItem,
    planItem: planItem,
    quantity: (planItem.demand || 0) - (planItem.scheduled || 0)
  } as ProductionScheduleItemDto));

  scheduleEditor.edit({
    factoryId: undefined,
    currency: SystemDefaults.currency,
    items: items
  } as ProductionScheduleDto);
};

const getRowClassName = ({row}: { row: ProductionScheduleDto }) => {
  return row.id === scheduleEditor.data.id ? 'current-row' : '';
};

const handleSelectSchedule = (schedule: ProductionScheduleDto) => {
  scheduleEditor.edit(schedule);
  if (schedule.items && schedule.items.length > 0) {
    scheduleEditor.data.items = schedule.items.map(item => ({
      ...item
    }));
  }
};

const handleSave = async () => {
  if (!scheduleFormRef.value) return;
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许保存排产');
    return;
  }
  try {
    await scheduleFormRef.value.validate();
    if (!scheduleEditor.data.items || scheduleEditor.data.items.length === 0) {
      Notifier.messageWarning('没有可排产的项目');
      return;
    }
    const hasQuantity = scheduleEditor.data.items.some(item => (item.quantity || 0) > 0);
    if (!hasQuantity) {
      Notifier.messageWarning('请至少设置一条排产数量大于0的明细');
      return;
    }
    if (!props.plan?.id) {
      Notifier.messageError('生产计划ID不存在');
      return;
    }
    scheduleEditor.startWriting();
    const saved = await productionScheduleApi.saveSchedule(props.plan.id, scheduleEditor.data);
    scheduleEditor.merge(saved);
    Notifier.messageSuccess(scheduleEditor.isEdit ? '排产记录已更新' : '排产记录已创建');
    await querySchedules();
    emits('changed');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const handleDelete = async (schedule: ProductionScheduleDto) => {
  if (!schedule.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该排产记录吗？');
    isLoading.value = true;
    await productionScheduleApi.deleteSchedule(schedule.id);
    Notifier.messageSuccess('删除成功');
    await querySchedules();
    handleNew();
    emits('changed');
  } finally {
    isLoading.value = false;
  }
};

const handleMaxSchedule = () => {
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许修改排产');
    return;
  }
  scheduleEditor.data.items?.forEach((item: ProductionScheduleItemDto) => {
    const pendingQty = (item.planItem?.demand || 0) - (item.planItem?.scheduled || 0);
    if (scheduleEditor.isEdit) {
      // 已保存的数据：当前排产数量 + 待排数量
      item.quantity = (item.quantity || 0) + Math.max(0, pendingQty);
    } else {
      // 新建数据：直接填充待排数量
      item.quantity = Math.max(0, pendingQty);
    }
  });
  Notifier.messageSuccess('已自动填充待排数量');
};

const handleCompleteSchedule = async () => {
  await Notifier.messageConfirm('确认完成排产吗？完成后将标记该生产计划的排产状态为已完成。');
  const updated = await productionPlanApi.completeSchedule(props.plan.id!);
  Object.assign(props.plan, updated);
  emits('changed');
};

const handlePendingSchedule = async () => {
  await Notifier.messageConfirm('确认重排吗？重排后将允许修改该生产计划的排产记录。');
  const updated = await productionPlanApi.pendingSchedule(props.plan.id!);
  Object.assign(props.plan, updated);
  emits('changed');
};


const handleRandomFill = async () => {
  try {
    await Notifier.messageConfirm('确认随机排产吗？将生成4条随机排产记录，尽量分配给不同工厂。');
    isRandomFilling.value = true;
    await productionScheduleApi.randomFill(props.plan.id!);
    Notifier.messageSuccess('随机排产完成');
    await querySchedules();
    emits('changed');
  } finally {
    isRandomFilling.value = false;
  }
};

onMounted(async () => {
  await querySchedules();
  if (canSchedule.value) {
    handleNew();
  }
});

</script>
