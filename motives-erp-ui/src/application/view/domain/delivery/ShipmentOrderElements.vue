<template>
  <app-panel :icon="Document" title="报关信息" :isLoading="loading">
    <template #buttons>
      <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="saving" type="success" @click="handleSave">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Close" type="warning" @click="handleCancel">取消</el-button>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </template>

    <el-alert type="info" :closable="false" class="mb-2">
      修改的信息将保存到款式/物料主数据，后续报关自动使用。
    </el-alert>

    <el-table :data="editableItems" border max-height="400" :row-class-name="getRowClass">
      <el-table-column label="类型" width="70" align="center">
        <template #default="{ row }">{{ row.item.type === 'BULK' ? '款式' : '物料' }}</template>
      </el-table-column>
      <el-table-column label="编号" prop="item.entityCode" width="120" show-overflow-tooltip />
      <el-table-column label="名称" prop="item.entityName" min-width="120" show-overflow-tooltip />
      <el-table-column label="HS编码" width="130">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.hsCode" :is-editing="row.isEditing" maxlength="10" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="申报要素" min-width="200">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.gdsModelDesc" :is-editing="row.isEditing" type="textarea" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="报关单位" width="100">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.customsUnit" :is-editing="row.isEditing" @change="markChanged(row)" />
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Document, Edit, Check, Close, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import { useArrayEditor } from '@/framework/util/useArrayEditor';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';
import type { MissingDeclarationElementDto } from '@/application/model/dto/MissingDeclarationElementDto';
import type { FillDeclarationElementCommand } from '@/application/model/command/FillDeclarationElementCommand';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import Notifier from '@/framework/util/Notifier.ts';

const props = defineProps<{ request: ShipmentOrderDto | null }>();
const emits = defineEmits<{ (e: 'saved'): void }>();

const loading = ref(false);
const saving = ref(false);

const {
  startEditAll,
  markChanged,
  getChangedItems,
  merge,
  restore,
  editableItems,
  isAnyEditing,
  isAnyChange,
  initial
} = useArrayEditor<MissingDeclarationElementDto>([]);

const getRowClass = ({ row }: { row: { isEditing?: boolean; isChanged?: boolean } }) => {
  if (row.isEditing) return 'bg-blue-50';
  if (row.isChanged) return 'bg-yellow-50';
  return '';
};

const load = async () => {
  if (!props.request?.id) {
    initial([]);
    return;
  }
  loading.value = true;
  try {
    const data = await shipmentOrderApi.getDeclarationElements(props.request.id);
    initial(data || []);
  } catch (e) {
    Notifier.messageError('加载报关信息失败');
  } finally {
    loading.value = false;
  }
};

const handleSave = async () => {
  if (!props.request?.id) return;
  saving.value = true;
  try {
    const { changed } = getChangedItems();
    if (changed.length === 0) {
      merge();
      return;
    }
    const commands: FillDeclarationElementCommand[] = changed.map((item: MissingDeclarationElementDto) => ({
      type: item.type!,
      entityId: item.entityId!,
      hsCode: item.hsCode,
      gdsModelDesc: item.gdsModelDesc,
      customsUnit: item.customsUnit,
      domesticSource: item.domesticSource,
    }));
    await shipmentOrderApi.updateElements(props.request.id, commands);
    merge();
    Notifier.messageSuccess('保存成功');
    emits('saved');
  } catch (e) {
    Notifier.messageError('保存失败');
  } finally {
    saving.value = false;
  }
};

const handleCancel = async () => {
  if (isAnyChange.value) {
    if (await Notifier.messageConfirm('有未保存的更改，确定取消？')) {
      restore();
    }
  } else {
    restore();
  }
};

watch(() => props.request?.id, load, { immediate: true });
</script>
