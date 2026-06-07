<template>
  <app-panel title="物料装箱明细">
    <template #buttons>
      <el-button v-if="isAnyEditing && editable" :icon="Check" :loading="isSaving" type="success" size="small" @click="handleSaveAll">保存</el-button>
      <el-button v-if="isAnyEditing && editable" :icon="Close" type="warning" size="small" @click="handleCancel">取消</el-button>
    </template>

    <el-table :data="editableItems" border  row-key="id" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick">
      <el-table-column label="进仓编号" prop="warehouseNo" width="140">
        <template #default="{ row }">
          <span>{{ row.item.warehouseNo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="出运单编号" prop="bulkShipmentOrderNo" width="140">
        <template #default="{ row }">
          {{ row.item.bulkShipmentOrderNo  }}
        </template>
      </el-table-column>


      <el-table-column label="供应商" prop="supplierVo" width="150">
        <template #default="{ row }">
          <span>{{ row.item.supplierVo?.shortName || row.item.supplierVo?.name || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="货物类型" prop="goodType" width="90" align="center">
        <template #default="{ row }">
          <span>{{ SysDictionary.DeliveryType.findLabel(row.item.goodType) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计件数" prop="estimatedQty" width="90" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.item.estimatedQty, 0) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际件数" prop="actualQty" width="110" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="editable" v-model="row.item.actualQty" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else-if="row.item.actualQty != null">{{ formatNumber(row.item.actualQty, 0) }}</span>
          <span v-else class="text-gray-400">待填</span>
        </template>
      </el-table-column>
      <el-table-column label="预计重量" prop="estimatedWeight" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.item.estimatedWeight) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际重量" prop="actualWeight" width="110" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="editable" v-model="row.item.actualWeight" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else-if="row.item.actualWeight != null">{{ formatNumber(row.item.actualWeight) }}</span>
          <span v-else class="text-gray-400">待填</span>
        </template>
      </el-table-column>
      <el-table-column label="预计体积" prop="estimatedVolume" width="100" align="right">
        <template #default="{ row }">
          <span>{{ formatNumber(row.item.estimatedVolume) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="实际体积" prop="actualVolume" width="110" align="right">
        <template #default="{ row }">
          <rich-cell-editor v-if="editable" v-model="row.item.actualVolume" :is-editing="row.isEditing" type="number" @change="markChanged(row)" />
          <span v-else-if="row.item.actualVolume != null">{{ formatNumber(row.item.actualVolume) }}</span>
          <span v-else class="text-gray-400">待填</span>
        </template>
      </el-table-column>
      <el-table-column label="包装单位" prop="packingUnit" width="100" align="center">
        <template #default="{ row }">
          <span>{{ row.item.packingUnit || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="负责人" prop="responsiblePerson" width="100">
        <template #default="{ row }">
          <span>{{ row.item.responsiblePerson || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="到仓状态" prop="isStocked" width="80" align="center" >
        <template #default="{ row }">
          <el-checkbox v-if="editable && row.isEditing" v-model="row.item.isStocked" size="small" @change="markChanged(row)" />
          <app-tag v-else-if="row.item.isStocked" text type="success">已到仓</app-tag>
          <app-tag v-else text type="danger">未到仓</app-tag>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { onMounted, ref, watch } from 'vue';
import { Check, Close } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import utils from '@/framework/util/Utils';
import notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi';
import type { MaterialPackingDto } from '@/application/model/dto/MaterialPackingDto';

const props = defineProps<{
  bookingId: number;
  editable?: boolean;
}>();

const emits = defineEmits<{
  (e: 'updated'): void;
}>();

const loading = useLoading();
const isSaving = ref(false);

const { markChanged, startEdit, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<MaterialPackingDto>([]);

const formatNumber = (val?: number | null, digits: number = 2) => (val != null ? utils.formatter.number(val, { digits }) : '-');

const getRowClass = ({ row }: { row: EditableItem<MaterialPackingDto> }) => {
  if (row.isDeleted) return 'row-deleted';
  if (row.isNew) return 'row-new';
  if (row.isChanged) return 'row-changed';
  return '';
};

const load = async () => {
  if (!props.bookingId) {
    initial([]);
    return;
  }
  try {
    loading.startLoading();
    const data = await shipmentBookingApi.listMaterialPackings(props.bookingId);
    initial(data);
  } finally {
    loading.finishLoading();
  }
};

const handleRowDblClick = (row: EditableItem<MaterialPackingDto>) => {
  if (!row.isEditing && props.editable) startEdit(row);
};

const handleSaveAll = async () => {
  const { changed } = getChangedItems();
  if (changed.length === 0) {
    notifier.messageWarning('没有需要保存的更改');
    return;
  }

  try {
    isSaving.value = true;
    const itemsToSave = editableItems
      .filter(item => !item.isDeleted && item.isChanged)
      .map(item => item.item);
    await shipmentBookingApi.batchUpdateMaterialPackings(props.bookingId, itemsToSave);
    merge();
    emits('updated');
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

const handleOpenShipmentOrder = (shipmentOrderId: number) => {
  window.open(`/shipmentOrder/${shipmentOrderId}`, '_blank');
};

watch(() => props.bookingId, () => {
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
