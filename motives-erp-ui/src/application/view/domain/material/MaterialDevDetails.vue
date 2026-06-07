<template>
  <app-panel :icon="List">
    <template #title>
      <span>采购明细（采购填写）</span>
    </template>
    <template #buttons>
      <div class="space-x-1 inline-block">
        <el-button-group>
          <el-button v-if="!isAnyEditing && canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd()">添加明细</el-button>
          <el-button v-if="isAnyEditing" :disabled="!canEdit" :icon="Check" :loading="loading.isLoading" type="primary" @click="saveAll()">保存全部</el-button>
          <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
        </el-button-group>
      </div>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border cell-class-name="rich-cell" empty-text="暂无采购明细（可手动添加）" height="100%" @row-dblclick="(row: EditableItem<MaterialDevDetailDto>) => handleStartEdit(row)">
      <el-table-column v-slot="{ row }" label="供应商" width="200">
        <supplier-select v-if="row.isEditing" v-model="row.item.supplierId" @change="handleSupplierChange(row)" />
        <span v-if="!row.isEditing && row.item.supplier">{{ row.item.supplier.shortName }}</span>
        <span v-if="!row.isEditing && !row.item.supplier" class="text-gray-400">未选择</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="开发类别" width="120">
        <rich-cell-editor v-model="row.item.devCategory" :is-editing="row.isEditing" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="情况说明" width="200">
        <rich-cell-editor v-model="row.item.situationDescription" :is-editing="row.isEditing" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="物料字典" width="250">
        <material-select v-if="row.isEditing" v-model="row.item.materialId" :status="MaterialStatus.DRAFT.name" :unbound-only="true" @change="markChanged(row)" />
        <material-cell v-if="!row.isEditing && row.item.material" :material="row.item.material" :border="true" :show-id="true" :show-main="true" />
        <span v-if="!row.isEditing && !row.item.material" class="text-gray-400">未选择</span>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right" align="center">
        <template #default="{ row }">
          <el-button :disabled="!canEdit" :icon="Delete" type="warning" @click="markDeleted(row)"></el-button>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, List, Plus, Delete } from '@element-plus/icons-vue';
import type { MaterialDevDetailDto } from '@/application/model/dto/MaterialDevDetailDto';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import materialDevOrderApi from '@/application/api/materialDevOrderApi';
import supplierApi from '@/application/api/supplierApi';
import MaterialStatus from '@/application/model/enums/MaterialStatus.ts';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import AppPanel from '@/framework/component/AppPanel.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import MaterialSelect from '@/application/view/domain/material/select/MaterialSelectV2.vue';
import MaterialCell from '@/application/view/support/cell/MaterialCell.vue';
import SupplierSelect from '@/application/view/support/select/SupplierSelectV2.vue';
import XEUtils from 'xe-utils/ctor';

const props = defineProps<{
  order?: MaterialDevOrderDto;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const loading = useLoading();

// 规则：仅待办（PENDING）和开发中（ONGOING）可编辑采购明细
const canEdit = computed(() => props.order?.status === 'PENDING' || props.order?.status === 'ONGOING');

const { markChanged, startEdit, addItem, markDeleted, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<MaterialDevDetailDto>([]);

const load = async () => {
  if (!props.order?.id) return;
  try {
    loading.startLoading();
    initial(props.order.details || []);
  } catch (error) {
    Notifier.messageError((error as Error).message || '加载明细失败');
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.order?.id, load, { immediate: true });

const handleStartEdit = (row: EditableItem<MaterialDevDetailDto>) => {
  if (!canEdit.value) return;
  startEdit(row);
};

const handleAdd = () => {
  addItem({
    materialId: undefined,
    supplierId: undefined,
    devCategory: '',
    situationDescription: '',
  } as MaterialDevDetailDto);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对明细有更改未保存，确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  if (!props.order?.id) return;
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null && id > 0);
      if (ids.length > 0) {
        await materialDevOrderApi.deleteDetails(props.order.id, ids);
      }
    }

    if (changed.length > 0) {
      const saved = await materialDevOrderApi.saveDetails(props.order.id, changed);
      XEUtils.merge(changed, saved);
    }

    emits('saved');
    merge();
    Notifier.messageSuccess('明细已保存');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    loading.finishLoading();
  }
};

const handleSupplierChange = async (row: EditableItem<MaterialDevDetailDto>) => {
  markChanged(row);
  if (row.item.supplierId) {
    try {
      const supplier = await supplierApi.getById(row.item.supplierId);
      row.item.supplier = supplier;
    } catch (error) {
      // ignore
    }
  }
};

const getRowClass = ({ row }: { row: EditableItem<MaterialDevDetailDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

defineExpose({
  load
});
</script>
