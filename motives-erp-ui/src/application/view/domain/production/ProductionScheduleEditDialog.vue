<template>
  <app-window v-model="visible" :title="scheduleEditor.isEdit ? `编辑排产 #${scheduleEditor.data.id}` : '新建排产'" width="700px" height="500px" @close="handleClose">
    <div v-if="scheduleEditor.data" class="h-full flex flex-col p-4">
      <el-form ref="scheduleFormRef" :model="scheduleEditor.data" label-width="7em" @submit.prevent class="flex-1 overflow-y-auto space-y-4">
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
      <div class="flex justify-end space-x-2 pt-4">
        <el-button @click="handleClose">取消</el-button>
        <el-button type="danger" :icon="Delete" @click="handleDelete" v-if="scheduleEditor.isEdit && permissions.delete(scheduleEditor.data)">删除</el-button>
        <el-button type="primary" :icon="Save" :loading="scheduleEditor.isWriting" @click="handleSave" v-if="canSchedule">{{ scheduleEditor.isEdit ? '更新' : '保存' }}</el-button>
      </div>
    </div>
  </app-window>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import {Delete, Save, UpSquare} from "@icon-park/vue-next";
import AppWindow from "@/framework/component/AppWindow.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import type {FormInstance} from "element-plus";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import ProductionScheduleService from "@/application/service/ProductionScheduleService.ts";
import ProductionPlanService from "@/application/service/ProductionPlanService.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import type ProductionScheduleItemDto from "@/application/model/dto/ProductionScheduleItemDto.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import type ProductionPlanItemDto from "@/application/model/dto/ProductionPlanItemDto.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import ProductionScheduleItemStatLine from "./ProductionScheduleItemStatLine.vue";
import {SystemDefaults} from "@/application/common/const.ts";

const props = defineProps<{
  plan: ProductionPlanDto;
  modelValue: boolean;
}>();

const emits = defineEmits<{
  'update:modelValue': [value: boolean];
  saved: [];
  deleted: [];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
});

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');

const canSchedule = computed(() => {
  return ProductionPlanService.canSchedule(props.plan);
});

const permissions = {
  delete(schedule: ProductionScheduleDto) {
    return canSchedule.value && ProductionScheduleService.canDelete(schedule);
  }
};

const handleClose = () => {
  visible.value = false;
  scheduleEditor.close();
};

const handleMaxSchedule = () => {
  if (!canSchedule.value) {
    Notifier.messageWarning('生产计划已排产完成，不允许修改排产');
    return;
  }
  scheduleEditor.data.items?.forEach((item: ProductionScheduleItemDto) => {
    const pendingQty = (item.planItem?.demand || 0) - (item.planItem?.scheduled || 0);
    if (!!item.id) {
      item.quantity = (item.quantity || 0) + Math.max(0, pendingQty);
    } else {
      item.quantity = Math.max(0, pendingQty);
    }
  });
  Notifier.messageSuccess('已自动填充待排数量');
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
          const originalTotalQty = item._mergedItems.reduce((sum, oi) => sum + (oi.quantity || 0), 0);
          const currentTotalQty = item.quantity || 0;
          const isQuantityUnchanged = originalTotalQty === currentTotalQty;
          const allOriginalItemsExist = item._mergedPlanItems.every(pi => item._mergedItems!.some(oi => oi.planItemId === pi.id));
          
          if (isQuantityUnchanged && allOriginalItemsExist && scheduleEditor.isEdit) {
            item._mergedItems.forEach(originalItem => {
              itemsToSave.push({
                id: originalItem.id,
                planItemId: originalItem.planItemId,
                bulkOrderItemId: originalItem.bulkOrderItemId,
                bulkOrderItem: originalItem.bulkOrderItem,
                planItem: originalItem.planItem,
                quantity: originalItem.quantity || 0
              } as ProductionScheduleItemDto);
            });
          } else {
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
    handleClose();
    emits('saved');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const handleDelete = async () => {
  if (!scheduleEditor.data.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该排产记录吗？');
    await productionScheduleApi.deleteSchedule(scheduleEditor.data.id);
    Notifier.messageSuccess('删除成功');
    handleClose();
    emits('deleted');
  } catch (error) {
    console.error('删除排产失败:', error);
  }
};

const openNew = () => {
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
  visible.value = true;
};

const openEdit = (schedule: ProductionScheduleDto) => {
  if (schedule.items && schedule.items.length > 0) {
    const mergedItems = mergeItemsByColor(schedule.items);
    scheduleEditor.edit({
      ...schedule,
      items: mergedItems
    });
  } else {
    scheduleEditor.edit(schedule);
  }
  visible.value = true;
};

defineExpose({
  openNew,
  openEdit
});

watch(visible, (newVal) => {
  if (!newVal) {
    scheduleEditor.close();
  }
});
</script>
