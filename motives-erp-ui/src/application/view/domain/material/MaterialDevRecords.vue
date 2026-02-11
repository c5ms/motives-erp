<template>
  <app-panel :icon="TableFile" title="采购记录（采购填写）">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="primary" @click="saveAll">保存</el-button>
      <el-button v-if="!isAnyEditing && canHandle" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit">取消</el-button>
      <el-button v-if="MaterialDevOrderService.canHandle(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew">添加</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无采购记录" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="供应商" prop="item.supplier" width="140" v-slot="{ row }">
        <supplier-select-v2 v-if="row.isEditing && canHandle" v-model="row.item.supplierId" class="w-full" @select="onSupplierSelect(row, $event)"/>
        <span v-else>{{ row.item.supplier?.shortName || '-' }}</span>
      </el-table-column>
      <el-table-column label="开发类别" prop="item.devCategory" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.devCategory" :is-editing="row.isEditing && canHandle" @change="() => onItemChanged(row)"/>
      </el-table-column>
      <el-table-column label="情况说明" prop="item.situationRemark" min-width="180" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.situationRemark" :is-editing="row.isEditing && canHandle" @change="() => onItemChanged(row)"/>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="130" v-slot="{ row }">
        <app-array-editor-state :item="row"/>
        <el-button-group>
          <el-button :disabled="!MaterialDevOrderService.canHandle(order)" :icon="Copy" type="primary" @click="copyOne(row)"/>
          <el-button :disabled="!MaterialDevOrderService.canHandle(order)" :icon="Delete" type="warning" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed } from "vue";
import { Back, Check, Copy, Delete, Edit, Plus, TableFile } from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import materialDevOrderApi from "@/application/api/materialDevOrderApi.ts";
import type MaterialDevOrderDto from "@/application/model/dto/MaterialDevOrderDto.ts";
import type MaterialDevRecordDto from "@/application/model/dto/MaterialDevRecordDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import { useLoading } from "@/framework/util/UseLoading.ts";
import { EditableItem, useArrayEditor } from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import MaterialDevOrderService from "@/application/service/MaterialDevOrderService.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import type SupplierDto from "@/application/model/dto/SupplierDto.ts";

const props = defineProps<{
  order: MaterialDevOrderDto;
}>();

const loading = useLoading();
const emits = defineEmits(["saved"]);

const itemList = computed(() => props.order?.records ?? []);
const canHandle = computed(() => MaterialDevOrderService.canHandle(props.order));

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  insertItem,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange,
} = useArrayEditor<MaterialDevRecordDto>(itemList);

const onItemChanged = (row: EditableItem<MaterialDevRecordDto>) => {
  markChanged(row);
};

const onSupplierSelect = (row: EditableItem<MaterialDevRecordDto>, supplier: SupplierDto | null) => {
  if (supplier) {
    row.item.supplier = { id: supplier.id, shortName: supplier.shortName, name: supplier.name };
  } else {
    row.item.supplier = undefined;
  }
  markChanged(row);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm("您对采购记录有更改未保存，确认要取消编辑吗？");
  }
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await materialDevOrderApi.deleteRecords(props.order.id!, ids);
    }

    if (changed.length > 0) {
      const saved = await materialDevOrderApi.saveRecords(props.order.id!, changed);
      XEUtils.merge(changed!, saved);
    }

    emits("saved");
    merge();
    Notifier.messageSuccess("采购记录已保存");
  } catch (e) {
    Notifier.messageError("保存失败: " + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => {
  addItem({} as MaterialDevRecordDto);
};

const copyOne = (row: EditableItem<MaterialDevRecordDto>) => {
  const idx = editableItems.indexOf(row);
  const cloned = XEUtils.clone(row.item, true) as MaterialDevRecordDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<MaterialDevRecordDto>) => {
  if (canHandle.value && !row.isEditing) {
    startEdit(row);
  }
};

const getRowClass = ({ row }: { row: EditableItem<MaterialDevRecordDto> }) => {
  return row.isDeleted ? "text-gray-300 line-through" : "";
};
</script>
