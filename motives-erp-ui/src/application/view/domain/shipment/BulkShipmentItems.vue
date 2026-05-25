<template>
  <app-panel :icon="Tickets" title="出货明细">
    <template #buttons>
      <el-button v-if="isAnyEditing && canEdit" :icon="MagicStick" type="warning" @click="fillScheduleQty">一键填排产</el-button>
      <el-button v-if="isAnyEditing && canEdit" :icon="Delete" type="info" @click="clearAll">清零</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无出货明细">
      <el-table-column label="尺码" prop="item.size" width="80" />
      <el-table-column label="颜色" prop="item.color" width="100" />
      <el-table-column label="订单数量" width="90" align="right">
        <template #default="{ row }">
          <span class="text-gray-500">{{ getOrderQty(row.item.size, row.item.color) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="排产数量" width="90" align="right">
        <template #default="{ row }">
          <span class="text-gray-500">{{ getScheduleQty(row.item.size, row.item.color) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="已走货" width="90" align="right">
        <template #default="{ row }">
          <span class="text-gray-500">{{ getDeliveredQty(row.item.size, row.item.color) }}</span>
        </template>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="本次走货" prop="item.shipQuantity" width="120">
        <div class="flex items-center justify-end gap-1">
          <el-input-number v-if="row.isEditing && canEdit" v-model="row.item.shipQuantity" :controls="false" :min="0" :precision="0" style="width: 100%" @change="markChanged(row)" />
          <span v-else>{{ row.item.shipQuantity ?? 0 }}</span>
        </div>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注" min-width="120" prop="item.remark">
        <el-input v-if="row.isEditing && canEdit" v-model="row.item.remark" clearable @change="markChanged(row)" />
        <span v-else>{{ row.item.remark || '' }}</span>
      </el-table-column>
    </el-table>

    <div class="text-right p-2 bg-gray-50 border-x border-b border-gray-200">
      <span class="text-gray-600">订单合计：</span>
      <span class="font-semibold text-gray-800">{{ totalOrderQty }}</span>
      <span class="ml-4 text-gray-600">排产合计：</span>
      <span class="font-semibold text-gray-800">{{ totalScheduleQty }}</span>
      <span class="ml-4 text-gray-600">已走货合计：</span>
      <span class="font-semibold text-gray-800">{{ totalDeliveredQty }}</span>
      <span class="ml-4 text-gray-600">本次合计：</span>
      <span class="font-semibold text-gray-800">{{ totalQuantity }}</span>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, Delete, Edit, MagicStick, Tickets } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentItemDto } from '@/application/model/dto/BulkShipmentItemDto';
import type { ProductionScheduleItemDto } from '@/application/model/dto/ProductionScheduleItemDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import BulkShipmentStatus from '@/application/model/enums/BulkShipmentStatus.ts';

const props = defineProps<{
  bulkShipment: BulkShipmentDto;
  scheduleItems: ProductionScheduleItemDto[];
}>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const canEdit = computed(() => props.bulkShipment.status === BulkShipmentStatus.DRAFT.name);

const { markChanged, startEditAll, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<BulkShipmentItemDto>(props.bulkShipment.items ?? []);

const scheduleItemMap = computed(() => {
  const map = new Map<string, ProductionScheduleItemDto>();
  props.scheduleItems.forEach(item => {
    const key = `${item.size ?? ''}|${item.color ?? ''}`;
    map.set(key, item);
  });
  return map;
});

const getOrderQty = (size?: string, color?: string): number => {
  const key = `${size ?? ''}|${color ?? ''}`;
  return scheduleItemMap.value.get(key)?.orderQuantity ?? 0;
};

const getScheduleQty = (size?: string, color?: string): number => {
  const key = `${size ?? ''}|${color ?? ''}`;
  return scheduleItemMap.value.get(key)?.scheduleQty ?? 0;
};

const getDeliveredQty = (size?: string, color?: string): number => {
  const key = `${size ?? ''}|${color ?? ''}`;
  return scheduleItemMap.value.get(key)?.deliveredQty ?? 0;
};

const totalOrderQty = computed(() => {
  return props.scheduleItems.reduce((sum, item) => sum + (item.orderQuantity ?? 0), 0);
});

const totalScheduleQty = computed(() => {
  return props.scheduleItems.reduce((sum, item) => sum + (item.scheduleQty ?? 0), 0);
});

const totalDeliveredQty = computed(() => {
  return props.scheduleItems.reduce((sum, item) => sum + (item.deliveredQty ?? 0), 0);
});

const totalQuantity = computed(() => {
  return editableItems.filter(row => !row.isDeleted).reduce((sum, row) => sum + (row.item.shipQuantity ?? 0), 0);
});

watch(
  () => props.bulkShipment.items,
  newItems => {
    if (newItems) {
      restore();
    }
  },
  { deep: true },
);

const fillScheduleQty = () => {
  editableItems.forEach(row => {
    if (!row.isDeleted) {
      const scheduleQty = getScheduleQty(row.item.size, row.item.color);
      const deliveredQty = getDeliveredQty(row.item.size, row.item.color);
      row.item.shipQuantity = Math.max(0, scheduleQty - deliveredQty);
      markChanged(row);
    }
  });
  Notifier.messageSuccess('已填充排产数量');
};

const clearAll = () => {
  editableItems.forEach(row => {
    if (!row.isDeleted) {
      row.item.shipQuantity = 0;
      markChanged(row);
    }
  });
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您有未保存的更改，确认取消？');
  }
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { changed } = getChangedItems();

    if (changed.length > 0) {
      await bulkShipmentApi.saveItems(props.bulkShipment.id!, changed);
    }

    emits('saved');
    merge();
    Notifier.messageSuccess('出货明细已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};
</script>
