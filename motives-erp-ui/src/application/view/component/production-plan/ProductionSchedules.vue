<template>
  <div>
    <app-toolbar>
      <el-button type="primary" :icon="Plus" @click="handleAdd" :disabled="!plan?.id || !productionPlanService.canSchedule(plan)">新增排产</el-button>
    </app-toolbar>

    <el-empty v-if="(plan.schedules?.length||0)<=0" description="尚未排产"/>
    <div v-else class="mt-2 grid grid-cols-4 gap-1 md:grid-cols-3 2xl:grid-cols-4">
      <app-card v-for="sc in plan.schedules">
        <template #title>
          <div class=" space-x-2 text-sm justify-center">
            <span>#{{sc.id}}</span>
            <span>{{ sc.factory?.name }}</span>
            <span>{{ sc.quantity }} 件</span>
            <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="sc.status"/>
            <app-tag type="success" v-if="sc.contracted">已签合同</app-tag>
            <app-tag type="warning" v-if="!sc.contracted">未签合同</app-tag>
          </div>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="productionPlanService.canSchedule(plan) && productionScheduleService.canEdit(sc)" type="primary" :icon="Edit" @click="handleEdit(sc)"></el-button>
            <el-button v-if="productionPlanService.canSchedule(plan) && productionScheduleService.canSubmit(sc)" type="success" :icon="Check" @click="handleSubmit(sc)"></el-button>
            <el-button v-if="productionPlanService.canSchedule(plan) && productionScheduleService.canCancel(sc)" type="warning" :icon="Close" @click="handleCancel(sc)"></el-button>
            <el-button v-if="productionScheduleService.canDelete(sc)" type="danger" :icon="Delete" @click="handleDelete(sc)"></el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="space-y-1">
            <el-descriptions :column="2" size="small" border>
              <el-descriptions-item label="工厂交期">
                <span>{{ sc.deliveryDate || '-' }}</span>
                <span class="text-gray-500 ml-1" v-if="sc.deliveryDate">({{ utils.formatter.timeAge(sc.deliveryDate!) }})</span>
              </el-descriptions-item>
              <el-descriptions-item label="主面料">
                <span>{{ sc.fabricArrivalDate || '-' }}</span>
                <span class="text-gray-500 ml-1" v-if="sc.fabricArrivalDate">({{ utils.formatter.timeAge(sc.fabricArrivalDate!) }})</span>
              </el-descriptions-item>
              <el-descriptions-item label="加工费" :span="2">
              <span class="font-bold text-red-600">
                {{ sc.quantity || 0 }}件 × {{ sc.unitPrice ? utils.formatter.money(sc.unitPrice, {currency: sc.currency}) : '-' }}/件 = {{ sc.totalAmount ? utils.formatter.money(sc.totalAmount, {currency: sc.currency}) : '-' }}
              </span>
              </el-descriptions-item>
            </el-descriptions>
            <el-table :data="sc.items" border style="width: 100%">
              <el-table-column label="颜色" prop="salesOrderItem.color"/>
              <el-table-column label="尺码" prop="salesOrderItem.size"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="80" align="right"/>
              <el-table-column label="排产数量" prop="quantity" width="80" class-name="text-blue-500 font-bold" align="right"/>
            </el-table>
          </div>
        </template>
      </app-card>
    </div>

    <app-editor-window width="800px" height="800px" :editor="scheduleEditor" title="排产计划">
      <app-editor-view :editor="scheduleEditor" @save="saveSchedule" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="scheduleEditor.isWriting" @click="handleMaxSchedule" :icon="UpSquare" :disabled="!productionPlanService.canSchedule(plan)">全量排产</el-button>
            <el-button :loading="scheduleEditor.isWriting" @click="saveSchedule" :icon="Save" :disabled="!productionPlanService.canSchedule(plan) || !productionScheduleService.canEdit(scheduleEditor.data)">保存排产</el-button>
          </el-button-group>
        </template>
        <div class="px-4">
          <el-descriptions :column="2" border class="mb-4">
            <el-descriptions-item label="订单编号">
              <sales-order-detail-dialog v-if="plan.salesOrder?.no" :no="plan.salesOrder.no"/>
              <span v-else class="text-gray-400">-</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户订单号">{{ plan.salesOrder?.customerOrderNo || '-' }}{{ plan.salesOrder?.customerOrderItemNo ? '-' + plan.salesOrder.customerOrderItemNo : '' }}</el-descriptions-item>
            <el-descriptions-item label="客户">{{ plan.customer?.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="款号">{{ plan.styleNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="订单件数">{{ plan.salesOrder?.totalQuantity || 0 }}</el-descriptions-item>
            <el-descriptions-item label="订单交期">{{ plan.salesOrder?.deliveryDate || '-' }}</el-descriptions-item>
          </el-descriptions>
          <el-form ref="scheduleFormRef" :model="scheduleEditor.data" @submit.prevent label-width="8em">
            <app-field-set title="工厂及费用" CLASS="border border-gray-200 p-3 rounded bg-sky-50">
              <div class="grid grid-cols-2 ">
                <el-form-item label="生产工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]" class="col-span-2">
                  <factory-select v-model="scheduleEditor.data.factoryId" placeholder="请选择工厂" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
                <el-form-item label="工厂交期" prop="deliveryDate" :rules="[{required: true, message: '请选择工厂交期', trigger: 'change'}]">
                  <el-date-picker v-model="scheduleEditor.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择交期" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
                <el-form-item label="面料到场日" prop="fabricArrivalDate" :rules="[{required: true, message: '请选择主面料到场日', trigger: 'change'}]">
                  <el-date-picker v-model="scheduleEditor.data.fabricArrivalDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择主面料到场日" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
              </div>

              <div class="grid grid-cols-2">
                <el-form-item label="加工费币种" prop="currency" :rules="[{required: true, message: '请选择币种', trigger: 'change'}]">
                  <app-dict-select v-model="scheduleEditor.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
                <el-form-item label="加工费单价" prop="unitPrice" :rules="[{required: true, message: '请输入单价', trigger: 'blur'}]">
                  <el-input-number v-model="scheduleEditor.data.unitPrice" :precision="2" :min="0" :controls="false" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
              </div>
            </app-field-set>
          </el-form>

          <div class="mt-1">
            <el-table :data="scheduleEditor.data.items" border>
              <el-table-column label="颜色" prop="salesOrderItem.color" width="100"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="80"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="100" align="right"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="100" align="right"/>
              <el-table-column label="待排数量" prop="produced" width="100" align="right" v-slot="{row}">
                {{ (row.planItem.demand || 0) - (row.planItem.scheduled || 0) }}
              </el-table-column>
              <el-table-column label="本次排产" prop="quantity" width="200" align="left" v-slot="{row}">
                <el-input-number v-model="row.quantity" :step="1" :min="0" align="left" :disabled="!productionPlanService.canSchedule(plan)"/>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </div>
</template>

<script setup lang="ts">
import Notifier from "@/framework/util/Notifier.ts";
import {useTemplateRef} from "vue";
import {Check, Close, Delete, Edit, Plus, Save, UpSquare} from "@icon-park/vue-next";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import FactorySelect from "@/application/view/component/select/FactorySelect.vue";
import productionScheduleService from "@/application/service/ProductionScheduleService.ts";
import productionPlanService from "@/application/service/ProductionPlanService.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {FormInstance} from "element-plus";

import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import ProductionScheduleStatus from "@/application/model/enums/ProductionScheduleStatus.ts";
import AppCard from "@/framework/component/AppCard.vue";
import AppToolbar from "@/framework/component/AppToolbar.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppFieldSet from "@/framework/component/AppFieldSet.vue";
import AppTag from "@/framework/component/AppTag.vue";
import SalesOrderDetailDialog from "@/application/view/component/order/SalesOrderDetailDialog.vue";

const props = defineProps<{
  plan: ProductionPlanDto;
}>()

const emits = defineEmits(['refresh']);

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const handleAdd = () => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许新增排产');
    return;
  }
  const items = props.plan.items?.map((planItem: ProductionPlanItemDto) => ({
    planItemId: planItem.id,
    salesOrderItemId: planItem.salesOrderItemId,
    salesOrderItem: planItem.salesOrderItem,
    planItem: planItem,
    quantity: (planItem.demand || 0) - (planItem.scheduled || 0)
  } as ProductionScheduleItemDto))

  scheduleEditor.edit({
    factoryId: undefined,
    status: ProductionScheduleStatus.DRAFT.name,
    items: items
  });
};

const handleEdit = (schedule: ProductionScheduleDto) => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许修改排产');
    return;
  }
  scheduleEditor.edit(schedule);
};

const saveSchedule = async () => {
  if (!scheduleFormRef.value) return;
  if (!productionPlanService.canSchedule(props.plan)) {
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
    const saved = await productionPlanApi.saveSchedule(props.plan.id, scheduleEditor.data);
    scheduleEditor.merge(saved);
    scheduleEditor.addSuccess(scheduleEditor.data.id ? '排产记录已更新' : '排产记录已创建')
    emits('refresh');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const handleDelete = async (schedule: ProductionScheduleDto) => {
  await Notifier.messageConfirm('确认删除该排产记录吗？');
  await productionPlanApi.deleteSchedule(schedule.id!);
  Notifier.messageSuccess('排产记录已删除');
  emits('refresh');
};

const handleSubmit = async (schedule: ProductionScheduleDto) => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许提交排产');
    return;
  }
  await Notifier.messageConfirm('确认提交该排产记录吗？提交后将生效并更新生产计划的排产数量。');
  await productionPlanApi.submitSchedule(schedule.id!);
  Notifier.messageSuccess('排产记录已提交');
  emits('refresh');

};

const handleCancel = async (schedule: ProductionScheduleDto) => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许撤销排产');
    return;
  }
  await Notifier.messageConfirm('确认撤销该排产记录吗？撤销后将重新计算生产计划的排产数量。');
  await productionPlanApi.cancelSchedule(schedule.id!);
  Notifier.messageSuccess('排产记录已撤销');
  emits('refresh');

};

const handleMaxSchedule = () => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许修改排产');
    return;
  }
  scheduleEditor.data.items?.forEach((item: ProductionScheduleItemDto) => {
    const pendingQty = (item.planItem?.demand || 0) - (item.planItem?.scheduled || 0);
    item.quantity = Math.max(0, pendingQty);
  });
};
</script>
