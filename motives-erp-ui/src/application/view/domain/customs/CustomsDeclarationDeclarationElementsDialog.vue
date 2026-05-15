<template>
  <el-dialog v-model="visible" title="申报要素编辑" width="900px" @close="handleClose">
    <div v-if="loading" class="flex justify-center py-8">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
    </div>
    <div v-else>
      <div class="mb-3 flex justify-end" style="height: 32px">
        <el-button v-show="!isAnyEditing" :icon="Edit" type="primary" @click="startEditAll()">编辑</el-button>
        <el-button v-show="isAnyEditing" :icon="Check" :loading="saving" type="success" @click="handleSave()">保存</el-button>
        <el-button v-show="isAnyEditing" :icon="Back" @click="cancelEdit()">取消</el-button>
      </div>
      <el-table :data="editableItems" border row-key="id" show-overflow-tooltip :row-class-name="getRowClass" height="300">
        <el-table-column label="项号" prop="item.gdsNo" width="70" />
        <el-table-column label="商品编码" prop="item.gdsHsCode" width="120" />
        <el-table-column label="商品名称" prop="item.gdsName" min-width="150" />
        <el-table-column label="申报数量" prop="item.declQty" width="100" />
        <el-table-column label="单位" prop="item.declUnit" width="60" />
        <el-table-column label="HS编码" min-width="120">
          <template #default="{ row }">
            <rich-cell-editor v-model="row.item.hsCode" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
          </template>
        </el-table-column>
        <el-table-column label="报关品名" min-width="150">
          <template #default="{ row }">
            <rich-cell-editor v-model="row.item.declarationName" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
          </template>
        </el-table-column>
        <el-table-column label="申报要素" min-width="300">
          <template #default="{ row }">
            <div v-if="row.isEditing" class="autosize-textarea-wrapper">
              <textarea v-model="row.item.declarationElement" class="autosize-textarea" @input="autoResizeTextarea" @change="markChanged(row)"></textarea>
            </div>
            <pre v-else class="whitespace-pre-wrap text-wrap leading-4">{{ row.item.declarationElement }}</pre>
          </template>
        </el-table-column>
        <el-table-column label="单位" min-width="80">
          <template #default="{ row }">
            <rich-cell-editor v-model="row.item.unit" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
          </template>
        </el-table-column>
        <el-table-column label="境内货源地" min-width="120">
          <template #default="{ row }">
            <rich-cell-editor v-model="row.item.domesticSource" :is-editing="row.isEditing" type="text" @change="markChanged(row)" />
          </template>
        </el-table-column>
      </el-table>
    </div>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Loading, Edit, Check, Back } from '@element-plus/icons-vue';
import { useArrayEditor, EditableItem } from '@/framework/util/useArrayEditor';
import customsDeclarationApi from '@/application/api/customsDeclarationApi';
import declarationElementApi from '@/application/api/declarationElementApi';
import type { CusDeclareGoodDto } from '@/application/model/dto/CusDeclareGoodDto';
import DeclarationElementType from '@/application/model/enums/DeclarationElementType';
import notifier from '@/framework/util/Notifier';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';

const props = defineProps<{
  modelValue: boolean;
  declarationFileId: number | null;
  goodType?: string | { name: string };
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
  (e: 'saved'): void;
}>();

const visible = ref(false);
const loading = ref(false);
const saving = ref(false);

const { markChanged, restore, merge, startEditAll, editableItems, isAnyEditing, isAnyChange, initial } = useArrayEditor<CusDeclareGoodDto>([]);

watch(
  () => props.modelValue,
  async val => {
    visible.value = val;
    if (val && props.declarationFileId) {
      await loadGoods();
    }
  },
);

watch(visible, val => {
  emits('update:modelValue', val);
});

const loadGoods = async () => {
  if (!props.declarationFileId) return;
  loading.value = true;
  try {
    const goods = await customsDeclarationApi.listDeclarationGoods(props.declarationFileId);
    await fillLatestTemplates(goods);
    initial(goods);
  } finally {
    loading.value = false;
  }
};

const fillLatestTemplates = async (goods: CusDeclareGoodDto[]) => {
  for (const good of goods) {
    if (good.styleId) {
      try {
        const template = await declarationElementApi.getLatestByStyle(good.styleId);
        if (template) {
          if (!good.hsCode) good.hsCode = template.hsCode;
          if (!good.declarationName) good.declarationName = template.declarationName;
          if (!good.declarationElement) good.declarationElement = template.declarationElement;
          if (!good.unit) good.unit = template.unit;
          if (!good.domesticSource) good.domesticSource = template.domesticSource;
        } else {
          const defaultElement = await declarationElementApi.buildDefault('BULK', good.styleId, undefined);
          if (defaultElement && !good.declarationElement) {
            good.declarationElement = defaultElement;
          }
        }
      } catch (e) {
        console.warn('获取款式申报要素模板失败:', good.styleId, e);
      }
    } else if (good.materialId) {
      try {
        const template = await declarationElementApi.getLatestByMaterial(good.materialId);
        if (template) {
          if (!good.hsCode) good.hsCode = template.hsCode;
          if (!good.declarationName) good.declarationName = template.declarationName;
          if (!good.declarationElement) good.declarationElement = template.declarationElement;
          if (!good.unit) good.unit = template.unit;
          if (!good.domesticSource) good.domesticSource = template.domesticSource;
        } else {
          const defaultElement = await declarationElementApi.buildDefault('MATERIAL', undefined, good.materialId);
          if (defaultElement && !good.declarationElement) {
            good.declarationElement = defaultElement;
          }
        }
      } catch (e) {
        console.warn('获取物料申报要素模板失败:', good.materialId, e);
      }
    }
  }
};

const parseDeclarationElement = (element: string | undefined): { stuff: string; goodsSpec: string; goodsModel: string; goodsBrand: string } => {
  const result = { stuff: '', goodsSpec: '', goodsModel: '', goodsBrand: '' };
  if (!element) return result;

  const parts = element.split(';');
  for (const part of parts) {
    const [key, value] = part.split(':');
    if (key === '成份') result.stuff = value || '';
    else if (key === '规格') result.goodsSpec = value || '';
    else if (key === '型号') result.goodsModel = value || '';
    else if (key === '品牌') result.goodsBrand = value || '';
  }
  return result;
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await notifier.messageConfirm('您有更改未保存，确认要取消编辑吗？');
  }
  restore();
};

const handleSave = async () => {
  if (!editableItems.length) {
    notifier.messageWarning('没有需要保存的数据');
    return;
  }
  saving.value = true;
  try {
    const goodTypeName = typeof props.goodType === 'string' ? props.goodType : (props.goodType?.name ?? DeclarationElementType.BULK.name);
    const updates = editableItems.map(item => {
      const good = item.item;
      const parsed = parseDeclarationElement(good.declarationElement);
      return {
        cusDeclareGoodId: good.id!,
        hsCode: good.hsCode,
        declarationName: good.declarationName,
        declarationElement: good.declarationElement,
        stuff: parsed.stuff,
        goodsSpec: parsed.goodsSpec,
        goodsModel: parsed.goodsModel,
        goodsBrand: parsed.goodsBrand,
        unit: good.unit,
        domesticSource: good.domesticSource,
        type: goodTypeName,
        styleId: good.styleId,
        materialId: good.materialId,
      };
    });
    await customsDeclarationApi.updateDeclarationElements(updates);
    notifier.messageSuccess('保存成功');
    merge();
    emits('saved');
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    saving.value = false;
  }
};

const handleClose = () => {
  visible.value = false;
  initial([]);
};

const getRowClass = ({ row }: { row: EditableItem<CusDeclareGoodDto> }) => {
  return row.isChanged ? 'bg-yellow-50' : '';
};

const autoResizeTextarea = (event: Event) => {
  const textarea = event.target as HTMLTextAreaElement;
  textarea.style.height = 'auto';
  textarea.style.height = textarea.scrollHeight + 'px';
};
</script>

<style scoped>
.autosize-textarea-wrapper {
  width: 100%;
  min-height: 32px;
}

.autosize-textarea {
  width: 100%;
  min-height: 32px;
  padding: 4px 8px;
  font-size: 14px;
  line-height: 1.5;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  resize: none;
  overflow: hidden;
  background-color: #fefce8;
  outline: none;
  box-sizing: border-box;
}

.autosize-textarea:focus {
  border-color: #409eff;
  background-color: #fef9c3;
}
</style>