<template>
  <app-panel :icon="List" title="开发需求(业务填写)">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="primary" @click="saveAll">保存</el-button>
      <el-button v-if="!isAnyEditing && canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit">取消</el-button>
      <el-button v-if="MaterialDevOrderService.canEdit(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew">添加</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无开发需求" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="物料名称" prop="item.materialName" min-width="150" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.materialName" :is-editing="row.isEditing && canEdit" :required="true" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="服装款式" prop="item.garmentStyle" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.garmentStyle" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="使用部位" prop="item.usePart" width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.usePart" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="服装厂国家/地区" prop="item.factoryCountryRegion" width="130" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.factoryCountryRegion" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="品质要求" prop="item.qualityRequirement" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.qualityRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="价格要求" prop="item.priceRequirement" width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.priceRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="颜色要求" prop="item.colorRequirement" width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.colorRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="数量要求" prop="item.quantityRequirement" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.quantityRequirement" :is-editing="row.isEditing && canEdit" type="number" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="单位" prop="item.unit" width="70" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.unit" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="交期要求" prop="item.deliveryRequirement" width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.deliveryRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="检测要求" prop="item.inspectionRequirement" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.inspectionRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="成衣后处理" prop="item.garmentPostProcess" width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.garmentPostProcess" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="其他要求" prop="item.otherRequirement" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.otherRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="130" v-slot="{ row }">
        <app-array-editor-state :item="row" />
        <el-button-group>
          <el-button :disabled="!MaterialDevOrderService.canEdit(order)" :icon="CopyDocument" type="primary" @click="copyOne(row)" />
          <el-button :disabled="!MaterialDevOrderService.canEdit(order)" :icon="Delete" type="warning" @click="markDeleted(row)" />
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import { Back, Check, CopyDocument, Delete, Edit, List, Plus } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import materialDevOrderApi from '@/application/api/materialDevOrderApi.ts';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import XEUtils from 'xe-utils/ctor';
import MaterialDevOrderService from '@/application/service/MaterialDevOrderService.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';

const props = defineProps<{
  order: MaterialDevOrderDto;
}>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const itemList = computed(() => props.order?.requirements ?? []);
const canEdit = computed(() => MaterialDevOrderService.canEdit(props.order));

const { markChanged, markDeleted, startEdit, startEditAll, addItem, insertItem, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<MaterialDevRequirementDto>(itemList);

const onItemChanged = (row: EditableItem<MaterialDevRequirementDto>) => {
  markChanged(row);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对开发需求有更改未保存，确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await materialDevOrderApi.deleteRequirements(props.order.id!, ids);
    }

    if (changed.length > 0) {
      const saved = await materialDevOrderApi.saveRequirements(props.order.id!, changed);
      XEUtils.merge(changed!, saved);
    }

    emits('saved');
    merge();
    Notifier.messageSuccess('开发需求已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => {
  addItem({} as MaterialDevRequirementDto);
};

const copyOne = (row: EditableItem<MaterialDevRequirementDto>) => {
  const idx = editableItems.indexOf(row);
  const cloned = XEUtils.clone(row.item, true) as MaterialDevRequirementDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<MaterialDevRequirementDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const getRowClass = ({ row }: { row: EditableItem<MaterialDevRequirementDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};
</script>
