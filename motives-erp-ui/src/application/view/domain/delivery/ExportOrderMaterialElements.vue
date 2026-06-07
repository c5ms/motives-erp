<template>
  <app-panel :icon="Document" title="物料申报要素" :isLoading="loading">

    <template #title>
      <span>物料申报要素</span>
      <span class="text-xs text-orange-600">(修改的信息将保存到物料主数据，并同步更新出口物料的海关编码，后续报关自动使用)</span>
    </template>
    <template #buttons>
      <el-button v-if="!isAnyEditing" :icon="Edit" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="saving" type="success" @click="handleSave">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Close" type="warning" @click="handleCancel">取消</el-button>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </template>

    <el-table :data="editableItems" border max-height="400" :row-class-name="getRowClass">
      <el-table-column label="类型" width="70" align="center">
        <template #default>物料</template>
      </el-table-column>
      <el-table-column label="供应商品号" prop="item.supplierArticle" width="100" show-overflow-tooltip />
      <el-table-column label="我司品号" prop="item.internalArticle" width="100" show-overflow-tooltip />
      <el-table-column label="客户品号" prop="item.customerArticle" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.customerArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="开票品名" prop="item.invoiceName" min-width="120" show-overflow-tooltip />
      <el-table-column label="开票品名英文" width="150" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.invoiceNameEn ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="成分" prop="item.composition" width="120" show-overflow-tooltip />
      <el-table-column label="成分英文" width="150" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.compositionEn ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加工方式" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.technique ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="纱织" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.construction ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="密度" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.density ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="克重" width="80" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.weight ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="颜色" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.color ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="颜色英文" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.colorEn ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="规格" prop="item.specification" width="100" show-overflow-tooltip />
      <el-table-column label="采购单位" width="80" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.purchaseUnit ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="基本单位" width="80" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.baseUnit ?? '-' }}</template>
      </el-table-column>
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
      <el-table-column label="更新时间" width="160" align="center">
        <template #default="{ row }">
          {{ row.item.customsAt ? new Date(row.item.customsAt).toLocaleString() : '-' }}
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
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { UpdateMaterialCustomsCommand } from '@/application/model/command/UpdateMaterialCustomsCommand';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import Notifier from '@/framework/util/Notifier.ts';

const props = defineProps<{ order: ExportOrderDto | null }>();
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
} = useArrayEditor<MaterialDto>([]);

const getRowClass = ({ row }: { row: { isEditing?: boolean; isChanged?: boolean } }) => {
  if (row.isEditing) return 'bg-blue-50';
  if (row.isChanged) return 'bg-yellow-50';
  return '';
};

const load = async () => {
  if (!props.order?.id) {
    initial([]);
    return;
  }
  loading.value = true;
  try {
    const data = await exportOrderApi.listCustomsMaterials(props.order.id);
    initial(data || []);
  } catch (e) {
    Notifier.messageError('加载物料申报要素失败');
  } finally {
    loading.value = false;
  }
};

const handleSave = async () => {
  if (!props.order?.id) return;
  saving.value = true;
  try {
    const { changed } = getChangedItems();
    if (changed.length === 0) {
      merge();
      return;
    }
    const commands: UpdateMaterialCustomsCommand[] = changed.map((item: MaterialDto) => ({
      materialId: item.id!,
      hsCode: item.hsCode,
      gdsModelDesc: item.gdsModelDesc,
      customsUnit: item.customsUnit,
    }));
    await exportOrderApi.updateMaterialCustomsInfo(props.order.id, commands);
    merge();
    Notifier.messageSuccess('保存成功，物料出货的海关编码已同步更新');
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

watch(() => props.order?.id, load, { immediate: true });
</script>
