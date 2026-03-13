<template>
  <el-dialog
    v-model="visible"
    :close-on-click-modal="false"
    title="导入账单明细"
    width="42em"
    @close="clearFile"
  >
    <div class="p-6">
      <div
        :class="{ 'border-blue-400 bg-blue-50': isDragOver, 'border-gray-300': !isDragOver }"
        class="border-2 border-dashed rounded-xl p-12 text-center transition-colors cursor-pointer min-h-[200px] flex flex-col items-center justify-center"
        @click="triggerFileInput"
        @dragleave="handleDragLeave"
        @dragover.prevent="handleDragOver"
        @drop.prevent="handleDrop"
      >
        <el-icon class="text-gray-400 mb-4" :size="56">
          <Upload/>
        </el-icon>
        <p class="text-base font-medium text-gray-700 mb-2">拖拽 Excel 文件到此处</p>
        <p class="text-sm text-gray-500 mb-1">或点击此区域选择文件</p>
        <p class="text-xs text-gray-400">支持 .xlsx、.xls，单个文件不超过 10MB</p>
      </div>
      <input
        ref="fileInputRef"
        accept=".xlsx,.xls"
        class="hidden"
        type="file"
        @change="handleFileSelect"
      />
      <div v-if="selectedFile" class="mt-4 p-3 bg-gray-50 rounded-lg flex items-center justify-between">
        <span class="text-sm font-medium truncate">{{ selectedFile.name }}</span>
        <span class="text-xs text-gray-500 ml-2 shrink-0">({{ formatFileSize(selectedFile.size) }})</span>
        <el-button :icon="Delete" class="ml-2 shrink-0" size="small" type="danger" @click="clearFile">删除</el-button>
      </div>
      <div class="mt-4 p-4 bg-blue-50 rounded-lg text-sm text-gray-700 flex items-center justify-between gap-4">
        <p class="flex-1">请按系统提供的 Excel 模板填写账单明细数据后上传，表头名称与模板一致即可，列顺序可任意。</p>
        <el-button :icon="Download" type="primary" @click="handleDownloadTemplate">下载模板</el-button>
      </div>
    </div>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :disabled="!selectedFile" :loading="importing" type="primary" @click="handleConfirm">
        确认导入
      </el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef} from "vue";
import {Delete, Download, Upload} from "@element-plus/icons-vue";
import Notifier from "@/framework/util/Notifier.ts";
import logisticsBillRequestApi from "@/application/api/logisticsBillRequestApi.ts";

const props = defineProps<{
  modelValue: boolean;
  logisticsBillRequestId: number | undefined;
}>();

const emits = defineEmits<{
  "update:modelValue": [value: boolean];
  success: [];
}>();

const visible = computed({
  get: () => props.modelValue,
  set: (v) => emits("update:modelValue", v),
});

const fileInputRef = useTemplateRef<HTMLInputElement>("fileInputRef");
const selectedFile = ref<File | null>(null);
const importing = ref(false);
const isDragOver = ref(false);

const triggerFileInput = () => fileInputRef.value?.click();

const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return "0 B";
  const k = 1024;
  const sizes = ["B", "KB", "MB"];
  const i = Math.min(Math.floor(Math.log(bytes) / Math.log(k)), 2);
  return (bytes / Math.pow(k, i)).toFixed(2) + " " + sizes[i];
};

const isValidFile = (file: File): boolean => {
  const name = file.name.toLowerCase();
  if (!name.endsWith(".xlsx") && !name.endsWith(".xls")) {
    Notifier.messageError("只支持 Excel 文件(.xlsx 或 .xls)");
    return false;
  }
  if (file.size > 10 * 1024 * 1024) {
    Notifier.messageError("文件大小不能超过 10MB");
    return false;
  }
  return true;
};

const handleFileSelect = (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (file && isValidFile(file)) selectedFile.value = file;
};

const handleDragOver = () => {
  isDragOver.value = true;
};
const handleDragLeave = () => {
  isDragOver.value = false;
};
const handleDrop = (e: DragEvent) => {
  isDragOver.value = false;
  const file = e.dataTransfer?.files?.[0];
  if (file && isValidFile(file)) selectedFile.value = file;
};

const clearFile = () => {
  selectedFile.value = null;
  if (fileInputRef.value) fileInputRef.value.value = "";
};

const TEMPLATE_FILENAME = "快递账单模板.xlsx";

const handleDownloadTemplate = async () => {
  const base = (import.meta.env.BASE_URL ?? "/").replace(/\/$/, "") || "";
  const url = base ? `${base}/${TEMPLATE_FILENAME}` : `/${TEMPLATE_FILENAME}`;
  try {
    const res = await fetch(url);
    if (!res.ok) throw new Error("模板文件获取失败");
    const blob = await res.blob();
    const blobUrl = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = blobUrl;
    link.download = TEMPLATE_FILENAME;
    link.click();
    URL.revokeObjectURL(blobUrl);
  } catch (e) {
    Notifier.messageError((e as Error).message ?? "下载失败");
  }
};

const handleConfirm = async () => {
  if (!selectedFile.value || props.logisticsBillRequestId == null) return;
  try {
    importing.value = true;
    const result = await logisticsBillRequestApi.importLogisticsBills(props.logisticsBillRequestId, selectedFile.value);
    if (result.success) {
      Notifier.messageSuccess(result.message + (result.successCount > 0 ? `，共 ${result.successCount} 条` : ""));
      visible.value = false;
      clearFile();
      emits("success");
    } else {
      Notifier.messageError(result.message);
    }
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    importing.value = false;
  }
};
</script>
