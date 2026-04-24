<template>
  <app-panel title="打样条目">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && SampleOrderService.canEdit(sampleOrder)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button v-if="SampleOrderService.canEdit(sampleOrder)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew()">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无打样条目" @row-dblclick="handleRowDblClick">
        <el-table-column label="#" type="index" width="50" />
        <el-table-column v-slot="{ row }" label="颜色" prop="item.color" width="100">
          <rich-cell-editor v-model="row.item.color" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="尺码" prop="item.size" width="80">
          <rich-cell-editor v-model="row.item.size" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row }" align="right" label="数量" prop="item.quantity" width="80">
          <rich-cell-editor v-model="row.item.quantity" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" :precision="0" type="number" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row }" label="描述" min-width="120" prop="item.description">
          <rich-cell-editor v-model="row.item.description" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" @change="markChanged(row)" />
        </el-table-column>
        <el-table-column v-slot="{ row, $index }" align="center" fixed="right" label="操作" width="160">
          <app-array-editor-state :item="row" />
          <el-button-group>
            <el-button :disabled="row.isEditing || !SampleOrderService.canEdit(sampleOrder)" :icon="Edit" type="primary" @click="startEdit(row)" />
            <el-button :disabled="!SampleOrderService.canEdit(sampleOrder)" :icon="CopyDocument" type="primary" @click="copyOne($index, row.item)" />
            <el-button :disabled="!SampleOrderService.canEdit(sampleOrder)" :icon="Delete" type="warning" @click="markDeleted(row)" />
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import { Back, Check, CopyDocument, Delete, Edit, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderItemDto } from '@/application/model/dto/SampleOrderItemDto.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import XEUtils from 'xe-utils/ctor';
import SampleOrderService from '@/application/service/SampleOrderService.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';

const props = defineProps<{ sampleOrder: SampleOrderDto }>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const { markChanged, markDeleted, startEdit, startEditAll, addItem, insertItem, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<SampleOrderItemDto>(computed(() => props.sampleOrder?.items ?? []));

const cancelEdit = async () => {
  if (isAnyChange.value) await Notifier.messageConfirm('您对打样条目有更改未保存，确认取消编辑吗？');
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();
    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await sampleOrderApi.deleteItems(props.sampleOrder.id!, ids);
    }
    if (changed.length > 0) {
      const itemsWithType = changed.map(item => ({ ...item }));
      const savedItems = await sampleOrderApi.saveItems(props.sampleOrder.id!, itemsWithType);
      XEUtils.merge(changed!, savedItems);
    }
    emits('saved');
    merge();
    Notifier.messageSuccess('打样条目已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => addItem({} as SampleOrderItemDto);

const copyOne = (idx: number, from: SampleOrderItemDto) => {
  const cloned = XEUtils.clone(from, true) as SampleOrderItemDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<SampleOrderItemDto>) => {
  if (SampleOrderService.canEdit(props.sampleOrder) && !row.isEditing) startEdit(row);
};

const getRowClass = ({ row }: { row: EditableItem<SampleOrderItemDto> }) => (row.isDeleted ? 'text-gray-300 line-through' : '');
</script>
