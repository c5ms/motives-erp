<template>
  <app-panel title="排产表" :icon="Schedule" :allow-maximize="false">
    <template #buttons>
      <el-button type="primary" :icon="AddOne" @click="handleAdd" :disabled="!permissions.add()">排产</el-button>
    </template>

    <el-empty v-if="(plan.schedules?.length||0)<=0" description="尚未排产，请点击上方排产按钮进行排产"/>
    <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 2xl:grid-cols-4 gap-3">
      <app-card v-for="sc in plan.schedules" >
        <template #title>
          <div class="flex items-center justify-between space-x-2">
            <div class="flex items-center space-x-2">
              <span class="text-xs text-gray-500 font-mono">#{{ sc.id }}</span>
              <span class="font-semibold text-blue-500">{{ sc.factory?.name }}</span>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-sm font-bold text-orange-600">{{ sc.quantity || 0 }}</span>
              <span class="text-xs text-gray-500">件</span>
            </div>
          </div>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="permissions.edit(sc)" type="primary" size="small" :icon="Setting" @click="handleEdit(sc)" title="编辑排产"></el-button>
            <el-button v-if="permissions.delete(sc)" type="danger" size="small" :icon="Delete" @click="handleDelete(sc)" title="删除排产"></el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="space-y-2">
            <div class="grid grid-cols-2 gap-2">
              <div class="bg-blue-50 p-2 rounded border border-blue-300">
                <div class="text-xs text-gray-600 mb-1">工厂交期</div>
                <div class="font-semibold text-blue-700 space-x-2">
                  <span>{{ sc.deliveryDate || '-' }}</span>
                  <span v-if="sc.deliveryDate" class="text-xs text-gray-500 mt-0.5">{{ utils.formatter.timeAge(sc.deliveryDate!) }}</span>
                </div>

              </div>
              <div class="bg-green-50 p-2 rounded border border-green-300">
                <div class="text-xs text-gray-600 mb-1">面料到场</div>
                <div class="font-semibold text-green-700 space-x-2">
                  <span>{{ sc.fabricArrivalDate || '-' }}</span>
                  <span v-if="sc.fabricArrivalDate" class="text-xs text-gray-500 mt-0.5">{{ utils.formatter.timeAge(sc.fabricArrivalDate!) }}</span></div>
              </div>
            </div>
            <div class="bg-orange-50 p-2 rounded border border-orange-200">
              <div class="text-xs text-gray-600 mb-1">加工费用</div>
              <div class="space-y-0.5">
                <div class="text-sm">
                  <span class="font-semibold">{{ sc.quantity || 0 }}</span>
                  <span class="text-gray-500"> 件 × </span>
                  <span class="font-semibold text-orange-600">{{ sc.unitPrice ? utils.formatter.money(sc.unitPrice, {currency: sc.currency}) : '-' }}</span>
                  <span class="text-gray-500"> /件</span>
                  <span class="text-base font-bold text-orange-600 pt-1">
                    = {{ sc.totalAmount ? utils.formatter.money(sc.totalAmount, {currency: sc.currency}) : '-' }}
                  </span>
                </div>

              </div>
            </div>

            <el-table v-if="props.showDetail" :data="sc.items" border size="small" :show-header="true">
              <el-table-column label="颜色" prop="salesOrderItem.color"  align="center"/>
              <el-table-column label="尺码" prop="salesOrderItem.size"  align="center"/>
              <el-table-column label="订单" prop="salesOrderItem.totalQuantity"  align="right" class-name="text-gray-600"/>
              <el-table-column label="排产" prop="quantity"  align="left" class-name="text-blue-600 font-bold"/>
            </el-table>

          </div>
        </template>
        <template #footer>
          <div class="flex items-center justify-between">
            <div class="space-x-1">
              <app-tag type="success" size="small" v-if="sc.contracted">已签合同</app-tag>
              <app-tag type="warning" size="small" v-else>未签合同</app-tag>
            </div>
            <div class="text-xs text-gray-500">
              共 {{ sc.items?.length || 0 }} 个明细
            </div>
          </div>
        </template>
      </app-card>
    </div>

    <app-editor-window width="900px" height="850px" :editor="scheduleEditor" title="排产计划">
      <app-editor-view :editor="scheduleEditor" @save="saveSchedule" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="scheduleEditor.isWriting" @click="handleMaxSchedule" :icon="UpSquare" :disabled="!productionPlanService.canSchedule(plan)" type="info">全量排产</el-button>
            <el-button :loading="scheduleEditor.isWriting" @click="saveSchedule" :icon="Save" :disabled="!productionPlanService.canSchedule(plan) || !productionScheduleService.canEdit(scheduleEditor.data)" type="primary">保存排产</el-button>
          </el-button-group>
        </template>
        <div class="px-4 py-2">
          <div class="bg-gradient-to-r from-blue-50 to-sky-50 border border-blue-200 rounded-lg p-3 mb-4">
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="订单编号">
                <sales-order-no-render v-if="plan.salesOrder?.no" :no="plan.salesOrder.no"/>
                <span v-else class="text-gray-400">-</span>
              </el-descriptions-item>
              <el-descriptions-item label="客户订单号">
                <span class="font-semibold">{{ plan.salesOrder?.customerOrderNo || '-' }}{{ plan.salesOrder?.customerOrderItemNo ? '-' + plan.salesOrder.customerOrderItemNo : '' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="客户">{{ plan.customer?.name || '-' }}</el-descriptions-item>
              <el-descriptions-item label="款号">
                <span class="font-mono font-semibold">{{ plan.styleNo || '-' }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="订单件数">
                <span class="font-semibold text-blue-600">{{ plan.salesOrder?.totalQuantity || 0 }}</span>
              </el-descriptions-item>
              <el-descriptions-item label="订单交期">
                <span class="font-semibold">{{ plan.salesOrder?.deliveryDate || '-' }}</span>
              </el-descriptions-item>
            </el-descriptions>
          </div>
          <el-form ref="scheduleFormRef" :model="scheduleEditor.data" @submit.prevent label-width="9em">
            <app-field-set title="工厂及费用信息" class="border border-gray-200 p-4 rounded-lg bg-sky-50 mb-4">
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
                <el-form-item label="加工费币种" prop="currency" :rules="[{required: true, message: '请选择币种', trigger: 'change'}]">
                  <app-dict-select v-model="scheduleEditor.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
                <el-form-item label="加工费单价" prop="unitPrice" :rules="[{required: true, message: '请输入单价', trigger: 'blur'}]">
                  <el-input-number v-model="scheduleEditor.data.unitPrice" :precision="2" :min="0" :controls="false" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
                </el-form-item>
              </div>
            </app-field-set>
          </el-form>

          <div class="border border-gray-200 rounded-lg overflow-hidden">
            <div class="bg-gray-50 px-3 py-2 border-b border-gray-200">
              <div class="flex items-center justify-between">
                <span class="font-semibold text-gray-700">排产明细</span>
                <span class="text-xs text-gray-500">共 {{ scheduleEditor.data.items?.length || 0 }} 项</span>
              </div>
            </div>
            <el-table :data="scheduleEditor.data.items" border stripe size="default" class="w-full">
              <el-table-column label="颜色" prop="salesOrderItem.color" width="90" align="center" class-name="font-semibold"/>
              <el-table-column label="尺码" prop="salesOrderItem.size" width="80" align="center" class-name="font-semibold"/>
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="100" align="right" class-name="text-gray-600"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="100" align="right" class-name="text-blue-500"/>
              <el-table-column label="待排数量" width="100" align="right" v-slot="{row}" class-name="text-orange-600 font-semibold">
                {{ (row.planItem.demand || 0) - (row.planItem.scheduled || 0) }}
              </el-table-column>
              <el-table-column label="本次排产" prop="quantity" min-width="150" align="left" v-slot="{row}">
                <el-input-number v-model="row.quantity" :step="1" :min="0" :max="(row.planItem.demand || 0) - (row.planItem.scheduled || 0)" style="width: 100%" :disabled="!productionPlanService.canSchedule(plan)"/>
              </el-table-column>
            </el-table>
            <div v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0" class="bg-gray-50 px-3 py-2 border-t border-gray-200">
              <div class="flex items-center justify-between text-sm">
                <span class="text-gray-600">本次排产合计：</span>
                <span class="font-bold text-blue-600 text-lg">{{ getTotalScheduleQuantity() }} 件</span>
              </div>
            </div>
          </div>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-panel>
</template>

<script setup lang="ts">
import Notifier from "@/framework/util/Notifier.ts";
import {useTemplateRef} from "vue";
import {AddOne, Delete, Save, Schedule, Setting, UpSquare} from "@icon-park/vue-next";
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
import AppCard from "@/framework/component/AppCard.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import utils from "@/framework/util/Utils.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppFieldSet from "@/framework/component/AppFieldSet.vue";
import AppTag from "@/framework/component/AppTag.vue";
import SalesOrderNoRender from "@/application/view/component/order/SalesOrderNoRender.vue";
import AppPanel from "@/framework/component/AppPanel.vue";

const props = defineProps<{
  plan: ProductionPlanDto;
  showDetail?: boolean;
}>()

const emits = defineEmits(['refresh']);

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const permissions = {
  add() {
    return productionPlanService.canSchedule(props.plan);
  },
  edit(sc: ProductionScheduleDto) {
    return productionPlanService.canSchedule(props.plan) && productionScheduleService.canEdit(sc);
  },
  delete(sc: ProductionScheduleDto) {
    return productionPlanService.canSchedule(props.plan) && productionScheduleService.canDelete(sc)
  }
}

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

const handleMaxSchedule = () => {
  if (!productionPlanService.canSchedule(props.plan)) {
    Notifier.messageWarning('生产计划已排产完成，不允许修改排产');
    return;
  }
  scheduleEditor.data.items?.forEach((item: ProductionScheduleItemDto) => {
    const pendingQty = (item.planItem?.demand || 0) - (item.planItem?.scheduled || 0);
    item.quantity = Math.max(0, pendingQty);
  });
  Notifier.messageSuccess('已自动填充待排数量');
};

const getTotalScheduleQuantity = () => {
  if (!scheduleEditor.data.items) return 0;
  return scheduleEditor.data.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
};
</script>
