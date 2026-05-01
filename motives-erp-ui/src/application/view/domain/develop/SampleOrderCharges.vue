<template>
  <app-panel title="收费明细">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && SampleOrderService.canEdit(sampleOrder)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button v-if="SampleOrderService.canEdit(sampleOrder)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew()">添加</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无收费明细" @row-dblclick="handleRowDblClick">
      <el-table-column label="#" type="index" width="50" />
      <el-table-column v-slot="{ row }" label="费用类型" prop="item.feeType" width="120">
        <app-dict-select v-if="row.isEditing && SampleOrderService.canEdit(sampleOrder)" v-model="row.item.feeType" :dictionary="SysDictionary.FeeType" clearable placeholder="请选择" @change="markChanged(row)" />
        <app-dict-render v-else :dictionary="SysDictionary.FeeType" :value="row.item.feeType" />
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="金额" prop="item.amount" width="120">
        <rich-cell-editor v-model="row.item.amount" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" :precision="2" type="number" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注" min-width="120" prop="item.remark">
        <rich-cell-editor v-model="row.item.remark" :is-editing="row.isEditing && SampleOrderService.canEdit(sampleOrder)" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row, $index }" align="center" fixed="right" label="操作" width="150">
        <app-array-editor-state :item="row" />
        <el-button-group>
          <el-button :disabled="row.isEditing || !SampleOrderService.canEdit(sampleOrder)" :icon="Edit" type="primary" @click="startEdit(row)" />
          <el-button :disabled="!SampleOrderService.canEdit(sampleOrder)" :icon="CopyDocument" type="primary" @click="copyOne($index, row.item)" />
          <el-button :disabled="!SampleOrderService.canEdit(sampleOrder)" :icon="Delete" type="warning" @click="markDeleted(row)" />
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

import { Back, Check, CopyDocument, Delete, Edit, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderChargeDto } from '@/application/model/dto/SampleOrderChargeDto.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import XEUtils from 'xe-utils/ctor';
import SampleOrderService from '@/application/service/SampleOrderService.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';

const props = defineProps<{ sampleOrder: SampleOrderDto }>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const { markChanged, markDeleted, startEdit, startEditAll, addItem, insertItem, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<SampleOrderChargeDto>(computed(() => props.sampleOrder?.charges ?? []));

const cancelEdit = async () => {
  if (isAnyChange.value) await Notifier.messageConfirm('您对收费明细有更改未保存，确认取消编辑吗？');
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();
    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await sampleOrderApi.deleteCharges(props.sampleOrder.id!, ids);
    }
    if (changed.length > 0) {
      const chargesWithType = changed.map(item => ({ ...item }));
      const savedCharges = await sampleOrderApi.saveCharges(props.sampleOrder.id!, chargesWithType);
      XEUtils.merge(changed!, savedCharges);
    }
    emits('saved');
    merge();
    Notifier.messageSuccess('收费明细已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => addItem({} as SampleOrderChargeDto);

const copyOne = (idx: number, from: SampleOrderChargeDto) => {
  const cloned = XEUtils.clone(from, true) as SampleOrderChargeDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<SampleOrderChargeDto>) => {
  if (SampleOrderService.canEdit(props.sampleOrder) && !row.isEditing) startEdit(row);
};

const getRowClass = ({ row }: { row: EditableItem<SampleOrderChargeDto> }) => (row.isDeleted ? 'text-gray-300 line-through' : '');
</script>
