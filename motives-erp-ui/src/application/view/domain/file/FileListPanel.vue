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
  fileIds?: number[];
  directory?: string;
  accept?: string;
  maxSize?: number;
  editable?: boolean;
  canDelete?: boolean;
  fileTypeOptions?: string[];
}

const props = withDefaults(defineProps<Props>(), {
  fileIds: () => [],
  directory: '/',
  accept: undefined,
  maxSize: 0,
  editable: true,
  canDelete: undefined,
  fileTypeOptions: undefined,
});

const emits = defineEmits<{
  'update:fileIds': [value: number[]];
  change: [fileIds: number[]];
}>();

const isDragOver = ref(false);
const uploading = ref(false);
const pendingFiles = ref<FileItem[]>([]);
const uploadedFiles = ref<Map<number, FileItem>>(new Map());
const previewDialogVisible = ref(false);
const previewFile = ref<SysFileDto | null>(null);
const previewUrl = ref<string>('');

const tableData = computed(() => {
  return [...pendingFiles.value, ...Array.from(uploadedFiles.value.values())];
});

const canDeleteFile = computed(() => {
  if (props.canDelete !== undefined) {
    return props.canDelete;
  }
  return props.editable;
});

const displayFileName = (row: FileItem): string => {
  if (row.displayName) {
    return row.displayName;
  }
  if (row.sysFile?.displayName) {
    return row.sysFile.displayName;
  }
  if (row.sysFile?.originalName) {
    return row.sysFile.originalName;
  }
  return row.name;
};

const loadUploadedFiles = async () => {
  if (!props.fileIds || props.fileIds.length === 0) {
    uploadedFiles.value.clear();
    return;
  }

  try {
    const sysFiles = await sysFileApi.listByIds(props.fileIds);
    const fileMap = new Map<number, SysFileDto>();
    for (const sysFile of sysFiles) {
      if (sysFile.id) {
        fileMap.set(sysFile.id, sysFile);
      }
    }

    for (const fileId of props.fileIds) {
      const sysFile = fileMap.get(fileId);
      if (sysFile) {
        uploadedFiles.value.set(fileId, {
          key: `uploaded-${fileId}`,
          name: sysFile.name || sysFile.originalName || `文件${fileId}`,
          size: sysFile.size,
          fileId: fileId,
          status: 'success',
          sysFile: sysFile,
        });
      }
    }
  } catch (e) {
    console.error('批量加载文件失败:', e);
  }

  const currentFileIds = new Set(props.fileIds);
  for (const [fileId] of uploadedFiles.value.entries()) {
    if (!currentFileIds.has(fileId)) {
      uploadedFiles.value.delete(fileId);
    }
  }
};

watch(() => props.fileIds, loadUploadedFiles, { immediate: true });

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
  const uploadedFileIds: number[] = [];

  for (const fileItem of filesToUpload) {
    if (!fileItem.file) continue;

    try {
      fileItem.status = 'uploading';
      fileItem.progress = 0;

      const result = await sysFileApi
        .upload(props.directory || undefined, fileItem.file, fileItem.name, fileItem.fileType, fileItem.displayName)
        .onProgress(percent => {
          fileItem.progress = percent;
        })
        .await();

      if (result?.id) {
        fileItem.status = 'success';
        fileItem.fileId = result.id;
        fileItem.sysFile = result;
        uploadedFileIds.push(result.id);

        const index = pendingFiles.value.findIndex(f => f.key === fileItem.key);
        if (index >= 0) {
          pendingFiles.value.splice(index, 1);
          uploadedFiles.value.set(result.id, fileItem);
        }
      }
    } catch (e) {
      fileItem.status = 'error';
      fileItem.errorMessage = (e as Error).message || '上传失败';
      console.error('文件上传失败:', e);
    }
  }

  uploading.value = false;

  if (uploadedFileIds.length > 0) {
    const newFileIds = [...props.fileIds, ...uploadedFileIds];
    emits('update:fileIds', newFileIds);
    emits('change', newFileIds);
    Notifier.messageSuccess(`成功上传 ${uploadedFileIds.length} 个文件`);
  }
};

const handleRemove = async (row: FileItem) => {
  if (!props.editable) return;
  if (row.status === 'uploading') {
    Notifier.messageWarning('文件正在上传中，无法删除');
    return;
  }

  if (row.fileId) {
    await Notifier.messageConfirm('确定要删除该文件吗？');
    try {
      await sysFileApi.delete(row.fileId);
      uploadedFiles.value.delete(row.fileId);
      const newFileIds = props.fileIds.filter(id => id !== row.fileId);
      emits('update:fileIds', newFileIds);
      emits('change', newFileIds);
      Notifier.messageSuccess('文件已删除');
    } catch (e) {
      Notifier.messageError('文件删除失败');
    }
  } else {
    const index = pendingFiles.value.findIndex(f => f.key === row.key);
    if (index >= 0) {
      pendingFiles.value.splice(index, 1);
    }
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

const handlePreview = (row: FileItem) => {
  if (!row.sysFile && row.fileId) {
    sysFileApi.getById(row.fileId).then(file => {
      if (file) {
        row.sysFile = file;
        previewFile.value = file;
        previewUrl.value = sysFileApi.getPreviewUrl(row.fileId!);
        previewDialogVisible.value = true;
      }
    });
  } else if (row.sysFile) {
    previewFile.value = row.sysFile;
    previewUrl.value = sysFileApi.getPreviewUrl(row.fileId!);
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
