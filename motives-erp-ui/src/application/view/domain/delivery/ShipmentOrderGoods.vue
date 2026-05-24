<template>
  <app-panel title="货物明细">
    <template #buttons>
      <el-button :disabled="!canEditEstimated" :icon="Plus" type="primary" size="small" @click="handleAdd">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="isSaving" type="success" size="small" @click="handleSaveAll">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Close" type="warning" size="small" @click="handleCancel">取消</el-button>
    </template>

    <el-table :data="editableItems" border height="300" row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
      <el-table-column label="状态" width="60" align="center">
        <template #default="{ row }">
          <app-array-editor-state :item="row" />
        </template>
      </el-table-column>
      <el-table-column label="类型" prop="goodType" width="100" align="center">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditEstimated" v-model="row.item.goodType" :is-editing="row.isEditing" type="select" :options="goodTypeOptions" @change="markChanged(row)" />
          <span v-else>{{ SysDictionary.DeliveryType.findLabel(row.item.goodType) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="包装单位" prop="packingUnit" width="120">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditEstimated" v-model="row.item.packingUnit" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
          <span v-else>{{ row.item.packingUnit || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计件数" prop="estimatedQty" width="100" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditEstimated" v-model="row.item.estimatedQty" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.estimatedQty) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计重量" prop="estimatedWeight" width="120" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditEstimated" v-model="row.item.estimatedWeight" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.estimatedWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计体积" prop="estimatedVolume" width="120" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditEstimated" v-model="row.item.estimatedVolume" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.estimatedVolume) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际件数" prop="actualQty" width="100" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditActual" v-model="row.item.actualQty" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.actualQty) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际重量" prop="actualWeight" width="120" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditActual" v-model="row.item.actualWeight" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.actualWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际体积" prop="actualVolume" width="120" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="canEditActual" v-model="row.item.actualVolume" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else>{{ formatNumber(row.item.actualVolume) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="已到仓" prop="isStocked" width="80" align="center">
        <template #default="{ row }">
          <app-tag v-if="row.item.isStocked" text type="success">是</app-tag>
          <app-tag v-else text type="warning">否</app-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="canEditEstimated || canEditActual" label="操作" width="80" align="center" fixed="right">
        <template #default="{ row }">
          <el-button :icon="Delete" circle size="small" type="danger" @click="handleDelete(row)" />
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, watch } from 'vue';
import { Check, Close, Delete, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import utils from '@/framework/util/Utils';
import notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import shipmentOrderApi from '@/application/api/shipmentOrderApi';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto';

const props = defineProps<{
  orderId: number;
  order?: ShipmentOrderDto;
  canEditEstimated?: boolean;
  canEditActual?: boolean;
}>();

const emits = defineEmits<{
  (e: 'updated', dto: ShipmentOrderDto): void;
}>();

const loading = useLoading();
const isSaving = ref(false);

const { markChanged, markDeleted, startEdit, addItem, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<ShipmentOrderGoodDto>([]);

const goodTypeOptions = computed(() => {
  return [
    { value: 'BULK', label: '大货' },
    { value: 'MATERIAL', label: '物料' },
  ];
});

const formatNumber = (val?: number | null) => (val != null ? utils.formatter.number(val, { digits: 2 }) : '-');

const getRowClass = ({ row }: { row: EditableItem<ShipmentOrderGoodDto> }) => {
  if (row.isDeleted) return 'row-deleted';
  if (row.isNew) return 'row-new';
  if (row.isChanged) return 'row-changed';
  return '';
};

const load = async () => {
  if (!props.orderId) {
    initial([]);
    return;
  }
  try {
    loading.startLoading();
    const data = props.order?.goods || [];
    initial(data);
  } finally {
    loading.finishLoading();
  }
};

const handleAdd = () => {
  addItem({
    goodType: props.order?.goodType,
    packingUnit: undefined,
    estimatedQty: undefined,
    estimatedWeight: undefined,
    estimatedVolume: undefined,
    actualQty: undefined,
    actualWeight: undefined,
    actualVolume: undefined,
    isStocked: false,
  });
  const newRow = editableItems[editableItems.length - 1];
  if (newRow) startEdit(newRow);
};

const handleRowDblClick = (row: EditableItem<ShipmentOrderGoodDto>) => {
  if (!row.isEditing && (props.canEditEstimated || props.canEditActual)) startEdit(row);
};

const handleDelete = (row: EditableItem<ShipmentOrderGoodDto>) => {
  if (row.isNew) {
    markDeleted(row);
  } else {
    notifier.messageConfirm('确定要删除该货物明细吗？').then(() => {
      markDeleted(row);
    });
  }
};

const handleSaveAll = async () => {
  const { changed, deleted } = getChangedItems();
  if (changed.length === 0 && deleted.length === 0) {
    notifier.messageWarning('没有需要保存的更改');
    return;
  }

  try {
    isSaving.value = true;
    const allGoods = editableItems
      .filter(item => !item.isDeleted)
      .map(item => item.item);
    const saved = await shipmentOrderApi.saveGoods(props.orderId, allGoods);
    merge();
    emits('updated', saved);
    notifier.messageSuccess('保存成功');
  } catch (error) {
    notifier.messageError('保存失败: ' + (error as Error).message);
  } finally {
    isSaving.value = false;
  }
};

const handleCancel = async () => {
  if (isAnyChange.value) {
    await notifier.messageConfirm('您有未保存的更改，确认取消吗？');
  }
  restore();
};

watch(() => props.order, () => {
  load();
}, { immediate: true });

onMounted(load);
</script>

<style scoped>
.row-new {
  background-color: #f0f9ff;
}

.row-changed {
  background-color: #fefce8;
}

.row-deleted {
  background-color: #fef2f2;
  text-decoration: line-through;
}
</style>
