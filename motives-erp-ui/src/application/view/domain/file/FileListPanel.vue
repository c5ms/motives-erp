<template>
  <app-panel :icon="List" class="w-full">
    <template #title>
      <span>{{ title }}</span>
    </template>
    <template #buttons>
      <span v-if="pendingFiles.length > 0" class="text-sm text-gray-500">待上传: {{ pendingFiles.length }} 个文件</span>
      <el-button v-if="editable" :icon="Plus" size="small" type="primary" @click="handleSelectFiles">选择文件</el-button>
      <el-button v-if="editable" :icon="Upload" :loading="uploading" size="small" type="success" @click="handleUploadAll">上传</el-button>
    </template>

    <div
      :class="{
        'border-blue-400 bg-blue-50': isDragOver && editable,
        'border-gray-200': !isDragOver || !editable,
      }"
      class="min-h-32 transition-colors"
      @dragleave="handleDragLeave"
      @dragover="handleDragOver"
      @drop="handleDrop"
    >
      <el-table :data="tableData" border class="w-full" empty-text="暂无文件，可以拖拽文件到此处或点击选择文件" row-key="key" show-overflow-tooltip>
        <el-table-column label="文件名" min-width="200" prop="name" show-overflow-tooltip>
          <template #default="{ row }">
            <div class="flex items-center gap-2">
              <el-icon v-if="row.status === 'pending'" class="text-gray-400">
                <Document />
              </el-icon>
              <el-icon v-else-if="row.status === 'uploading'" class="text-blue-500">
                <Loading />
              </el-icon>
              <el-icon v-else-if="row.status === 'success'" class="text-green-500">
                <Check />
              </el-icon>
              <el-icon v-else-if="row.status === 'error'" class="text-red-500">
                <Close />
              </el-icon>
              <span>{{ displayFileName(row) }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="大小" prop="size" width="130">
          <template #default="{ row }">
            <span v-if="row.size">{{ formatFileSize(row.size) }}</span>
            <span v-else class="text-gray-400">-</span>
          </template>
        </el-table-column>
        <el-table-column label="上传进度" prop="progress" width="200">
          <template #default="{ row }">
            <el-progress v-if="row.status === 'uploading'" :percentage="row.progress || 0" :status="row.status === 'error' ? 'exception' : undefined" :stroke-width="8" />
            <span v-else-if="row.status === 'success'" class="text-green-500 text-sm">上传成功</span>
            <span v-else-if="row.status === 'error'" class="text-red-500 text-sm">{{ row.errorMessage || '上传失败' }}</span>
            <span v-else class="text-gray-400 text-sm">等待上传</span>
          </template>
        </el-table-column>
        <el-table-column align="center" fixed="right" label="操作" width="180">
          <template #default="{ row }">
            <el-button-group>
              <el-button :disabled="row.status !== 'success' || !row.fileId" :icon="View" size="small" @click="handlePreview(row)">预览</el-button>
              <el-button v-if="canDeleteFile" :icon="Delete" size="small" type="danger" @click="handleRemove(row)">删除</el-button>
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="previewDialogVisible" :title="previewFile?.name || '文件预览'" width="80%" @close="handlePreviewDialogClose">
      <div v-if="previewFile" style="height: 70vh; display: flex; align-items: center; justify-content: center; overflow: auto">
        <img v-if="isImageFile(previewFile)" :alt="previewFile.name" :src="previewUrl" style="max-width: 100%; max-height: 100%; object-fit: contain" />
        <iframe v-else-if="isPdfFile(previewFile)" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
        <iframe v-else-if="isTextFile(previewFile)" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
        <div v-else style="text-align: center; color: #909399">
          <p>该文件类型不支持在线预览</p>
          <el-button :icon="Download" type="primary" @click="handleDownloadFile(previewFile)">下载文件</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewDialogVisible = false">关闭</el-button>
        <el-button v-if="previewFile" :icon="Download" type="primary" @click="handleDownloadFile(previewFile)">下载</el-button>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Check, Close, Delete, Document, Download, List, Loading, Plus, Upload, View } from '@element-plus/icons-vue';
import Utils from '@/framework/util/Utils.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';
import Notifier from '@/framework/util/Notifier.ts';
import AppPanel from '@/framework/component/AppPanel.vue';

interface FileItem {
  key: string;
  name: string;
  size?: number;
  file?: File;
  fileId?: number;
  fileType?: string;
  displayName?: string;
  status: 'pending' | 'uploading' | 'success' | 'error';
  progress?: number;
  errorMessage?: string;
  sysFile?: SysFileDto;
}

interface Props {
  title?: string;
  category: string;
  bizId: number;
  accept?: string;
  maxSize?: number;
  editable?: boolean;
  fileTypeOptions?: string[];
}

const props = withDefaults(defineProps<Props>(), {
  title: '附件列表',
  accept: undefined,
  maxSize: 0,
  editable: true,
  fileTypeOptions: undefined,
});

const emits = defineEmits<{
  change: [];
}>();

const isDragOver = ref(false);
const uploading = ref(false);
const pendingFiles = ref<FileItem[]>([]);
const uploadedFiles = ref<SysFileDto[]>([]);
const previewDialogVisible = ref(false);
const previewFile = ref<SysFileDto | null>(null);
const previewUrl = ref<string>('');

const tableData = computed(() => {
  const uploadedItems = uploadedFiles.value.map(file => ({
    ...file,
    key: `uploaded-${file.id}`,
    status: 'success' as const,
    fileId: file.id,
  }));
  return [...pendingFiles.value, ...uploadedItems];
});

const canDeleteFile = computed(() => {
  return props.editable;
});

const displayFileName = (row: FileItem | SysFileDto): string => {
  if ('displayName' in row && row.displayName) {
    return row.displayName;
  }
  if ('sysFile' in row && row.sysFile?.displayName) {
    return row.sysFile.displayName;
  }
  if ('originalName' in row && row.originalName) {
    return row.originalName;
  }
  return 'name' in row ? (row.name ?? '未命名文件') : '未命名文件';
};

const getFileId = (row: FileItem | SysFileDto): number | undefined => {
  if ('fileId' in row) return row.fileId;
  if ('id' in row) return row.id;
  return undefined;
};

const loadUploadedFiles = async () => {
  if (!props.category || !props.bizId) {
    uploadedFiles.value = [];
    return;
  }
  
  try {
    uploadedFiles.value = await sysFileApi.listByBiz(props.category, props.bizId);
  } catch (e) {
    console.error('加载附件列表失败:', e);
    uploadedFiles.value = [];
  }
};

watch(() => [props.category, props.bizId], loadUploadedFiles, { immediate: true });

const handleSelectFiles = async () => {
  if (!props.editable) return;
  try {
    const files = await Utils.files.select({
      multiple: true,
      accept: props.accept,
      maxSize: props.maxSize,
    });
    addFiles(files);
  } catch (e) {
    if ((e as Error).message !== '未选择文件') {
      console.error('选择文件失败:', e);
    }
  }
};

const handleDragOver = (e: DragEvent) => {
  if (!props.editable) return;
  e.preventDefault();
  e.stopPropagation();
  isDragOver.value = true;
};

const handleDragLeave = (e: DragEvent) => {
  if (!props.editable) return;
  e.preventDefault();
  e.stopPropagation();
  isDragOver.value = false;
};

const handleDrop = (e: DragEvent) => {
  if (!props.editable) return;
  e.preventDefault();
  e.stopPropagation();
  isDragOver.value = false;

  const files = e.dataTransfer?.files;
  if (files && files.length > 0) {
    const fileArray = Array.from(files);
    if (props.maxSize && props.maxSize > 0) {
      for (const file of fileArray) {
        if (file.size > props.maxSize) {
          Notifier.messageError(`文件[${file.name}]超过大小限制`);
          return;
        }
      }
    }
    addFiles(fileArray);
  }
};

const addFiles = (files: File[]) => {
  for (const file of files) {
    const key = `pending-${Date.now()}-${Math.random()}`;
    pendingFiles.value.push({
      key,
      name: file.name,
      size: file.size,
      file,
      status: 'pending',
    });
  }
};

const handleUploadAll = async () => {
  if (!props.editable) return;
  const filesToUpload = pendingFiles.value.filter(f => f.status === 'pending' || f.status === 'error');
  if (filesToUpload.length === 0) {
    Notifier.messageWarning('没有待上传的文件');
    return;
  }

  uploading.value = true;

  for (const fileItem of filesToUpload) {
    if (!fileItem.file) continue;

    try {
      fileItem.status = 'uploading';
      fileItem.progress = 0;

      const result = await sysFileApi
        .upload(props.category, props.bizId, fileItem.file, fileItem.name, fileItem.fileType, fileItem.displayName)
        .onProgress(percent => {
          fileItem.progress = percent;
        })
        .await();

      if (result?.id) {
        fileItem.status = 'success';
        fileItem.fileId = result.id;
        fileItem.sysFile = result;

        const index = pendingFiles.value.findIndex(f => f.key === fileItem.key);
        if (index >= 0) {
          pendingFiles.value.splice(index, 1);
          uploadedFiles.value.push(result);
        }
      }
    } catch (e) {
      fileItem.status = 'error';
      fileItem.errorMessage = (e as Error).message || '上传失败';
      console.error('文件上传失败:', e);
    }
  }

  uploading.value = false;
  emits('change');
  Notifier.messageSuccess(`上传完成`);
};

const handleRemove = async (row: FileItem | SysFileDto) => {
  if (!props.editable) return;
  if ('status' in row && row.status === 'uploading') {
    Notifier.messageWarning('文件正在上传中，无法删除');
    return;
  }

  await Notifier.messageConfirm('确定要删除该文件吗？');
  try {
    const fileId = getFileId(row);
    if (fileId) {
      await sysFileApi.delete(fileId);
      uploadedFiles.value = uploadedFiles.value.filter(f => f.id !== fileId);
      emits('change');
      Notifier.messageSuccess('文件已删除');
    } else if ('key' in row) {
      const index = pendingFiles.value.findIndex(f => f.key === row.key);
      if (index >= 0) {
        pendingFiles.value.splice(index, 1);
      }
    }
  } catch (e) {
    Notifier.messageError('文件删除失败');
  }
};

const isImageFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const imageExtensions = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'];
  const imageContentTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/bmp', 'image/webp', 'image/svg+xml', 'image/x-icon'];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return !!(ext && imageExtensions.includes(ext)) || !!(contentType && imageContentTypes.some(type => contentType.startsWith(type)));
};

const isPdfFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return ext === 'pdf' || contentType === 'application/pdf';
};

const isTextFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) {
    return false;
  }
  const textExtensions = ['txt', 'md', 'json', 'xml', 'html', 'htm', 'css', 'js', 'ts', 'vue', 'java', 'py', 'sh', 'log', 'csv'];
  const textContentTypes = ['text/plain', 'text/html', 'text/css', 'text/javascript', 'application/json', 'application/xml', 'text/xml', 'text/csv'];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return !!(ext && textExtensions.includes(ext)) || !!(contentType && textContentTypes.some(type => contentType.startsWith(type)));
};

const handlePreview = (row: FileItem | SysFileDto) => {
  const sysFile = 'sysFile' in row ? row.sysFile : row;
  const fileId = getFileId(row);
  
  if (sysFile && fileId) {
    previewFile.value = sysFile;
    previewUrl.value = sysFileApi.getPreviewUrl(fileId);
    previewDialogVisible.value = true;
  }
};

const handlePreviewDialogClose = () => {
  previewFile.value = null;
  previewUrl.value = '';
};

const handleDownloadFile = async (file: SysFileDto) => {
  if (!file?.id) {
    return;
  }
  try {
    await sysFileApi.download(file.id);
  } catch (e) {
    Notifier.messageError('文件下载失败');
  }
};

const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 Bytes';
  const k = 1024;
  const sizes = ['Bytes', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};
</script>
