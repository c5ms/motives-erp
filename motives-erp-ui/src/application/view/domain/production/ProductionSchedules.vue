<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <bulk-order-cell :bulk-order="props.plan.bulkOrder!" :customer="props.plan.customer"/>

    <div class="flex justify-center items-center space-x-1 border p-1 border-gray-200 bg-blue-50 w-full">
      <div class="w-12">
        <app-tag v-if="plan.scheduleCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!plan.scheduleCompleted" type="primary">未完成</app-tag>
      </div>
      <div class="grow">
        <progress-line :value="plan.scheduled || 0" :total="plan.demand || 0" warning-if-overflow />
      </div>
      <el-button type="primary" :icon="Check" @click="handleCompleteSchedule" v-if="!plan.scheduleCompleted" :disabled="plan.scheduleCompleted">完成排产</el-button>
      <el-button type="primary" :icon="Play" @click="handlePendingSchedule" v-if="plan.scheduleCompleted" :disabled="!plan.scheduleCompleted">继续排产</el-button>
    </div>

    <div class="flex-1 flex gap-1 grow">
      <app-panel title="排产列表" :isLoading="isLoading" class="flex-1">
        <template #buttons>
          <el-button v-if="isDev" type="warning" :icon="MagicStick"  :loading="isRandomFilling" @click="handleRandomFill">随机排产</el-button>
          <el-button type="primary" :icon="Refresh"  :loading="isLoading" @click="querySchedules()">刷新</el-button>
        </template>
        <div class="space-y-2">
          <el-table  row-key="id" border :data="schedules" highlight-current-row show-overflow-tooltip @row-click="handleSelectSchedule" :row-class-name="getRowClassName">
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
            <el-table-column label="合同状态" prop="contractStatus" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ProductionScheduleContractStatus)" />
          </el-table>
        </div>
      </app-panel>
      <app-panel class="flex-1">
        <template #title>
          {{scheduleEditor.isEdit ? `编辑排产 #${scheduleEditor.data.id}` : '新建排产'}}
        </template>
        <template #buttons>
          <el-button type="primary" :icon="AddOne"  @click="handleNew" v-if="scheduleEditor.isEdit && canSchedule">新建</el-button>
          <el-button type="danger" :icon="Delete"  @click="handleDelete(scheduleEditor.data)" v-if="scheduleEditor.isEdit && permissions.delete(scheduleEditor.data)">删除</el-button>
          <el-button type="primary" :icon="Save"  :loading="scheduleEditor.isWriting" @click="handleSave" v-if="canSchedule">{{ scheduleEditor.isEdit ? '更新' : '保存' }}</el-button>
        </template>
        <el-form ref="scheduleFormRef" :model="scheduleEditor.data" label-width="7em" @submit.prevent>
          <el-form-item label="生产工厂" prop="factoryId" :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]">
            <factory-select v-if="scheduleEditor.isCreate" v-model="scheduleEditor.data.factoryId" placeholder="请选择工厂" :disabled="scheduleEditor.isEdit || !canSchedule"/>
            <span v-else>{{scheduleEditor.data.factory?.shortName || '-'}}</span>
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
            <el-table :data="scheduleEditor.data.items" border stripe >
              <el-table-column label="颜色" prop="bulkOrderItem.color" width="100" align="center" class-name="font-semibold"/>
              <el-table-column label="订单数量" prop="bulkOrderItem.totalQuantity" width="80" align="right" class-name="text-gray-600"/>
              <el-table-column label="已排数量" prop="planItem.scheduled" width="80" align="right" class-name="text-blue-500"/>
              <el-table-column label="待排数量" width="80" align="right" v-slot="{row}" class-name="text-orange-600 font-semibold">
                {{ (row.planItem?.demand || 0) - (row.planItem?.scheduled || 0) }}
              </el-table-column>
              <el-table-column label="排产数量" prop="quantity" min-width="80" align="left">
                <template #header>
                  <div class="flex justify-between">
                    <span>排产数量</span>
                    <el-button text :loading="scheduleEditor.isWriting" @click="handleMaxSchedule" :icon="UpSquare" :disabled="!canSchedule" >全量排产</el-button>
                  </div>
                </template>
                <template #default="{row}">
                  <el-input-number v-model="row.quantity" :step="1" :min="0"  :disabled="!canSchedule"/>
                </template>
              </el-table-column>
            </el-table>
            <production-schedule-item-stat-line v-if="scheduleEditor.data.items && scheduleEditor.data.items.length > 0" :items="scheduleEditor.data.items" :unit-price="scheduleEditor.data.unitPrice" :currency="scheduleEditor.data.currency"/>
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </div>
</template>

<script setup lang="ts">
import {AddOne, Check, Delete, Play, Refresh, Save, Undo, UpSquare} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import {computed, onMounted, ref, useTemplateRef} from "vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {FormInstance} from "element-plus";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import ProductionScheduleService from "@/application/service/ProductionScheduleService.ts";
import ProductionPlanService from "@/application/service/ProductionPlanService.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import utils from "@/framework/util/Utils.ts";
import ProductionScheduleItemStatLine from "./ProductionScheduleItemStatLine.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";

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
  return ProductionPlanService.canSchedule(props.plan);
});

const permissions = {
  edit(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canEdit(schedule);
  },
  delete(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canDelete(schedule);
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

const handleNew = () => {
  if (!canSchedule.value) {
    return;
  }
  const colorMap = new Map<string, {
    planItems: ProductionPlanItemDto[];
    totalQuantity: number;
    totalScheduled: number;
    totalDemand: number;
    totalPending: number;
    bulkOrderItem: any;
  }>();
  
  props.plan.items?.forEach((planItem: ProductionPlanItemDto) => {
    const color = planItem.bulkOrderItem?.color || '';
    const pendingQty = (planItem.demand || 0) - (planItem.scheduled || 0);
    
    if (colorMap.has(color)) {
      const existing = colorMap.get(color)!;
      existing.planItems.push(planItem);
      existing.totalQuantity += (planItem.bulkOrderItem?.totalQuantity || 0);
      existing.totalScheduled += (planItem.scheduled || 0);
      existing.totalDemand += (planItem.demand || 0);
      existing.totalPending += pendingQty;
    } else {
      colorMap.set(color, {
        planItems: [planItem],
        totalQuantity: planItem.bulkOrderItem?.totalQuantity || 0,
        totalScheduled: planItem.scheduled || 0,
        totalDemand: planItem.demand || 0,
        totalPending: pendingQty,
        bulkOrderItem: planItem.bulkOrderItem
      });
    }
  });
  
  const items = Array.from(colorMap.entries()).map(([color, data]) => ({
    planItemId: data.planItems[0].id!,
    bulkOrderItemId: data.planItems[0].bulkOrderItemId!,
    bulkOrderItem: {
      ...data.bulkOrderItem,
      color: color,
      totalQuantity: data.totalQuantity
    },
    planItem: {
      ...data.planItems[0],
      scheduled: data.totalScheduled,
      demand: data.totalDemand
    },
    quantity: data.totalPending,
    _mergedColor: color,
    _mergedPlanItems: data.planItems
  } as ProductionScheduleItemDto & {_mergedColor?: string; _mergedPlanItems?: ProductionPlanItemDto[]}));

  scheduleEditor.edit({
    factoryId: undefined,
    currency: SystemDefaults.currency,
    items: items
  } as ProductionScheduleDto);
};

const getRowClassName = ({row}: { row: ProductionScheduleDto }) => {
  return row.id === scheduleEditor.data.id ? 'current-row' : '';
};

const mergeItemsByColor = (items: ProductionScheduleItemDto[]): (ProductionScheduleItemDto & {_mergedColor?: string; _mergedPlanItems?: ProductionPlanItemDto[]; _mergedItems?: ProductionScheduleItemDto[]})[] => {
  if (!items || items.length === 0) {
    return [];
  }
  
  const colorMap = new Map<string, {
    planItems: ProductionPlanItemDto[];
    totalQuantity: number;
    totalScheduled: number;
    totalDemand: number;
    totalPending: number;
    totalScheduleQty: number;
    bulkOrderItem: any;
    firstItem: ProductionScheduleItemDto;
  }>();
  
  items.forEach((item: ProductionScheduleItemDto) => {
    const color = item.bulkOrderItem?.color || '';
    const planItem = item.planItem;
    if (!planItem) return;
    
    const pendingQty = (planItem.demand || 0) - (planItem.scheduled || 0);
    
    if (colorMap.has(color)) {
      const existing = colorMap.get(color)!;
      existing.planItems.push(planItem);
      existing.totalQuantity += (item.bulkOrderItem?.totalQuantity || 0);
      existing.totalScheduled += (planItem.scheduled || 0);
      existing.totalDemand += (planItem.demand || 0);
      existing.totalPending += pendingQty;
      existing.totalScheduleQty += (item.quantity || 0);
    } else {
      colorMap.set(color, {
        planItems: [planItem],
        totalQuantity: item.bulkOrderItem?.totalQuantity || 0,
        totalScheduled: planItem.scheduled || 0,
        totalDemand: planItem.demand || 0,
        totalPending: pendingQty,
        totalScheduleQty: item.quantity || 0,
        bulkOrderItem: item.bulkOrderItem,
        firstItem: item
      });
    }
  });
  
  return Array.from(colorMap.entries()).map(([color, data]) => ({
    id: data.firstItem.id,
    planItemId: data.planItems[0].id!,
    bulkOrderItemId: data.planItems[0].bulkOrderItemId!,
    bulkOrderItem: {
      ...data.bulkOrderItem,
      color: color,
      totalQuantity: data.totalQuantity
    },
    planItem: {
      ...data.planItems[0],
      scheduled: data.totalScheduled,
      demand: data.totalDemand
    },
    quantity: data.totalScheduleQty,
    _mergedColor: color,
    _mergedPlanItems: data.planItems,
    _mergedItems: items.filter(item => item.bulkOrderItem?.color === color)
  } as ProductionScheduleItemDto & {_mergedColor?: string; _mergedPlanItems?: ProductionPlanItemDto[]; _mergedItems?: ProductionScheduleItemDto[]}));
};

const handleSelectSchedule = (schedule: ProductionScheduleDto) => {
  if (schedule.items && schedule.items.length > 0) {
    const mergedItems = mergeItemsByColor(schedule.items);
    scheduleEditor.edit({
      ...schedule,
      items: mergedItems
    });
  } else {
    scheduleEditor.edit(schedule);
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
    
    const itemsToSave: ProductionScheduleItemDto[] = [];
    scheduleEditor.data.items?.forEach((item: ProductionScheduleItemDto & {_mergedColor?: string; _mergedPlanItems?: ProductionPlanItemDto[]; _mergedItems?: ProductionScheduleItemDto[]}) => {
      if ((item.quantity || 0) <= 0) {
        return;
      }
      
      if (item._mergedItems && item._mergedItems.length > 0) {
        if (item._mergedItems.length === 1) {
          const originalItem = item._mergedItems[0];
          itemsToSave.push({
            id: originalItem.id,
            planItemId: originalItem.planItemId,
            bulkOrderItemId: originalItem.bulkOrderItemId,
            bulkOrderItem: originalItem.bulkOrderItem,
            planItem: originalItem.planItem,
            quantity: item.quantity || 0
          } as ProductionScheduleItemDto);
        } else if (item._mergedPlanItems && item._mergedPlanItems.length > 1) {
          const totalPending = item._mergedPlanItems.reduce((sum, pi) => sum + Math.max(0, (pi.demand || 0) - (pi.scheduled || 0)), 0);
          if (totalPending > 0) {
            let remainingQty = item.quantity || 0;
            item._mergedPlanItems.forEach((planItem: ProductionPlanItemDto, index: number) => {
              const planItemPending = Math.max(0, (planItem.demand || 0) - (planItem.scheduled || 0));
              if (planItemPending > 0 && remainingQty > 0) {
                const ratio = planItemPending / totalPending;
                const allocatedQty = index === item._mergedPlanItems!.length - 1 
                  ? remainingQty 
                  : Math.floor((item.quantity || 0) * ratio);
                const originalItem = item._mergedItems!.find(oi => oi.planItemId === planItem.id);
                if (originalItem) {
                  itemsToSave.push({
                    id: originalItem.id,
                    planItemId: originalItem.planItemId,
                    bulkOrderItemId: originalItem.bulkOrderItemId,
                    bulkOrderItem: originalItem.bulkOrderItem,
                    planItem: originalItem.planItem,
                    quantity: allocatedQty
                  } as ProductionScheduleItemDto);
                  remainingQty -= allocatedQty;
                } else if (allocatedQty > 0) {
                  itemsToSave.push({
                    planItemId: planItem.id,
                    bulkOrderItemId: planItem.bulkOrderItemId,
                    bulkOrderItem: planItem.bulkOrderItem,
                    planItem: planItem,
                    quantity: allocatedQty
                  } as ProductionScheduleItemDto);
                  remainingQty -= allocatedQty;
                }
              }
            });
          }
        }
      } else if (item._mergedPlanItems && item._mergedPlanItems.length > 1) {
        const totalPending = item._mergedPlanItems.reduce((sum, pi) => sum + Math.max(0, (pi.demand || 0) - (pi.scheduled || 0)), 0);
        if (totalPending > 0) {
          let remainingQty = item.quantity || 0;
          item._mergedPlanItems.forEach((planItem: ProductionPlanItemDto, index: number) => {
            const planItemPending = Math.max(0, (planItem.demand || 0) - (planItem.scheduled || 0));
            if (planItemPending > 0 && remainingQty > 0) {
              const ratio = planItemPending / totalPending;
              const allocatedQty = index === item._mergedPlanItems!.length - 1 
                ? remainingQty 
                : Math.floor((item.quantity || 0) * ratio);
              if (allocatedQty > 0) {
                itemsToSave.push({
                  planItemId: planItem.id,
                  bulkOrderItemId: planItem.bulkOrderItemId,
                  bulkOrderItem: planItem.bulkOrderItem,
                  planItem: planItem,
                  quantity: allocatedQty
                } as ProductionScheduleItemDto);
                remainingQty -= allocatedQty;
              }
            }
          });
        } else {
          itemsToSave.push({
            planItemId: item.planItemId,
            bulkOrderItemId: item.bulkOrderItemId,
            bulkOrderItem: item.bulkOrderItem,
            planItem: item.planItem,
            quantity: item.quantity
          } as ProductionScheduleItemDto);
        }
      } else {
        itemsToSave.push({
          id: item.id,
          planItemId: item.planItemId,
          bulkOrderItemId: item.bulkOrderItemId,
          bulkOrderItem: item.bulkOrderItem,
          planItem: item.planItem,
          quantity: item.quantity
        } as ProductionScheduleItemDto);
      }
    });
    
    const scheduleDataToSave = {
      ...scheduleEditor.data,
      items: itemsToSave
    };
    
    scheduleEditor.startWriting();
    const saved = await productionScheduleApi.saveSchedule(props.plan.id, scheduleDataToSave);
    if (saved) {
      if (saved.items && saved.items.length > 0) {
        const mergedItems = mergeItemsByColor(saved.items);
        scheduleEditor.edit({
          ...saved,
          items: mergedItems
        });
      } else {
        scheduleEditor.merge(saved);
      }
    }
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
    if (!!item.id) {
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
