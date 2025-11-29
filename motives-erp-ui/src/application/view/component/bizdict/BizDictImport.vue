<template>
  <el-dialog v-model="visible" title="快速导入业务字典" width="900px" :close-on-click-modal="false" @close="handleClose">
    <div class="space-y-4">
      <div class="bg-blue-50 p-3 rounded text-sm">
        <div class="font-semibold mb-2">使用说明：</div>
        <ul class="list-disc list-inside space-y-1 text-gray-700">
          <li>支持 CSV 格式，每行一条字典记录</li>
          <li>支持逗号（,）或空格分隔</li>
          <li>格式：编码,名称,描述（至少包含编码和名称，描述可选）</li>
          <li>示例：CODE001,字典名称1,这是描述</li>
          <li>示例：CODE002 字典名称2 这是描述（空格分隔）</li>
        </ul>
      </div>

      <div>
        <div class="mb-2 font-semibold">粘贴内容：</div>
        <el-input v-model="csvContent" type="textarea" :rows="8" placeholder="请粘贴CSV格式的内容，支持逗号或空格分隔" @input="handleInput"/>
      </div>

      <div>
        <el-checkbox v-model="autoSubmit">自动提交导入的字典项</el-checkbox>
      </div>

      <div v-if="previewData.length > 0">
        <div class="mb-2 font-semibold">导入预览（共 {{ previewData.length }} 条）：</div>
        <el-table :data="previewData" border max-height="300" highlight-current-row>
          <el-table-column label="编码" prop="code" width="150"/>
          <el-table-column label="名称" prop="label" width="200"/>
          <el-table-column label="描述" prop="description"/>
          <el-table-column label="状态" width="100" align="center" v-slot="{row}">
            <el-tag v-if="row.importStatus === 'success'" type="success" size="small">成功</el-tag>
            <el-tag v-else-if="row.importStatus === 'error'" type="danger" size="small">失败</el-tag>
            <el-tag v-else-if="row.importStatus === 'pending'" type="info" size="small">待导入</el-tag>
            <span v-else>-</span>
          </el-table-column>
          <el-table-column label="错误信息" prop="errorMessage" v-if="hasError" show-overflow-tooltip/>
        </el-table>
      </div>

      <div v-if="importResult" class="text-sm">
        <div class="text-green-600">成功：{{ importResult.success }} 条</div>
        <div class="text-red-600">失败：{{ importResult.failed }} 条</div>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :loading="isImporting" :disabled="previewData.length === 0" @click="handleImport">确定导入</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import {computed, ref, watch} from "vue";
import type {BizDictDto} from "@/application/model/dto/BizDictDto";
import bizDictApi from "@/application/api/bizDictApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {DictionarySchema} from "@/framework/util/Dictionary.ts";
import SysEnums from "@/application/model/SysDictionary.ts";
import BizDictStatus from "@/application/model/enums/BizDictStatus.ts";

interface PreviewItem extends BizDictDto {
  importStatus?: 'pending' | 'success' | 'error';
  errorMessage?: string;
}

interface ImportResult {
  success: number;
  failed: number;
}

const props = defineProps<{
  modelValue: boolean;
  dictionary: DictionarySchema;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'imported': [];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
});

const csvContent = ref('');
const previewData = ref<PreviewItem[]>([]);
const isImporting = ref(false);
const importResult = ref<ImportResult | null>(null);
const autoSubmit = ref(true);

const hasError = computed(() => previewData.value.some(item => item.importStatus === 'error'));

const parseCSV = (content: string): PreviewItem[] => {
  if (!content || !content.trim()) {
    return [];
  }

  const lines = content.split('\n').map(line => line.trim()).filter(line => line.length > 0);
  const result: PreviewItem[] = [];

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    let parts: string[];

    if (line.includes(',')) {
      parts = line.split(',').map(part => part.trim());
    } else {
      parts = line.split(/\s+/).filter(part => part.length > 0);
    }

    if (parts.length >= 2) {
      const item: PreviewItem = {
        dictionary: props.dictionary.code,
        code: parts[0],
        label: parts[1],
        description: parts[2] || '',
        status: BizDictStatus.DRAFT.name,
        extension: {},
        importStatus: 'pending'
      };
      result.push(item);
    }
  }

  return result;
};

const handleInput = () => {
  previewData.value = parseCSV(csvContent.value);
  importResult.value = null;
  previewData.value.forEach(item => {
    item.importStatus = 'pending';
    item.errorMessage = undefined;
  });
};

const handleImport = async () => {
  if (previewData.value.length === 0) {
    return;
  }

  await Notifier.messageConfirm(`确定要导入 ${previewData.value.length} 条字典记录吗？`);

  isImporting.value = true;
  importResult.value = {success: 0, failed: 0};

  try {
    const itemsToImport = previewData.value.map(item => ({
      dictionary: item.dictionary,
      code: item.code,
      label: item.label,
      description: item.description,
      status: item.status,
      extension: item.extension
    }));
    await bizDictApi.batchImport({items: itemsToImport, autoSubmit: autoSubmit.value});
    previewData.value.forEach(item => {
      item.importStatus = 'success';
      importResult.value!.success++;
    });
  } catch (error: any) {
    previewData.value.forEach(item => {
      item.importStatus = 'error';
      item.errorMessage = error?.message || '批量保存失败';
      importResult.value!.failed++;
    });
  }

  isImporting.value = false;

  if (importResult.value.failed === 0) {
    Notifier.messageSuccess(`成功导入 ${importResult.value.success} 条记录`);
    emit('imported');
    handleClose();
  } else {
    Notifier.messageWarning(`导入完成：成功 ${importResult.value.success} 条，失败 ${importResult.value.failed} 条`);
  }
};

const handleClose = () => {
  csvContent.value = '';
  previewData.value = [];
  importResult.value = null;
  autoSubmit.value = true;
  visible.value = false;
};

watch(() => props.dictionary, () => {
  if (props.dictionary && previewData.value.length > 0) {
    previewData.value.forEach(item => {
      item.dictionary = props.dictionary.code;
    });
  }
});
</script>

