<template>
  <div class="single-file-upload">
    <div 
      class="file-input-wrapper border rounded px-3 py-2 flex items-center gap-2 cursor-pointer transition-colors"
      :class="{ 
        'bg-gray-50 text-gray-400 cursor-not-allowed': disabled,
        'hover:border-blue-400': !disabled
      }"
      @click="handleClick"
    >
      <el-icon class="file-icon">
        <Document />
      </el-icon>
      
      <span class="file-name flex-1 truncate">
        <template v-if="fileId">
          {{ displayName }}
        </template>
        <template v-else>
          {{ placeholder }}
        </template>
      </span>
      
      <div class="action-buttons flex gap-1" v-if="fileId && !disabled">
        <el-button 
          v-if="canPreview"
          :icon="View"
          size="small"
          @click.stop="handlePreview"
        />
        
        <el-button 
          :icon="Download"
          size="small"
          @click.stop="handleDownload"
        />
        
        <el-button 
          v-if="clearable"
          :icon="Close"
          size="small"
          @click.stop="handleClear"
        />
      </div>
      
      <div class="action-buttons flex gap-1" v-if="fileId && disabled">
        <el-button 
          v-if="canPreview"
          :icon="View"
          size="small"
          disabled
        />
        
        <el-button 
          :icon="Download"
          size="small"
          disabled
        />
      </div>
    </div>
    
    <input 
      ref="fileInput"
      type="file"
      :accept="accept"
      @change="handleFileChange"
      style="display: none"
    />
    
    <el-dialog v-model="previewVisible" title="文件预览" width="80%">
      <div v-if="fileInfo" style="height: 70vh; display: flex; align-items: center; justify-content: center; overflow: auto">
        <img v-if="isImageFile(fileInfo)" :alt="fileInfo.originalName" :src="previewUrl" style="max-width: 100%; max-height: 100%; object-fit: contain" />
        <iframe v-else-if="isPdfFile(fileInfo)" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
        <iframe v-else-if="isTextFile(fileInfo)" :src="previewUrl" style="width: 100%; height: 100%; border: none"></iframe>
        <div v-else style="text-align: center; color: #909399">
          <p>该文件类型不支持在线预览</p>
          <el-button :icon="Download" type="primary" @click="handleDownload">下载文件</el-button>
        </div>
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button :icon="Download" type="primary" @click="handleDownload">下载</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Close, Document, Download, View } from '@element-plus/icons-vue';
import sysFileApi from '@/application/api/sysFileApi.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';
import Notifier from '@/framework/util/Notifier.ts';

interface Props {
  modelValue?: number | null;
  placeholder?: string;
  disabled?: boolean;
  clearable?: boolean;
  accept?: string;
  maxSize?: number;
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: null,
  placeholder: '请选择文件',
  disabled: false,
  clearable: false,
  accept: undefined,
  maxSize: 0,
});

const emits = defineEmits<{
  'update:modelValue': [value: number | null];
}>();

const fileId = computed(() => props.modelValue);
const fileInfo = ref<SysFileDto | null>(null);
const previewVisible = ref(false);
const previewUrl = ref('');
const fileInput = ref<HTMLInputElement>();

watch(fileId, async (newId) => {
  if (newId) {
    try {
      fileInfo.value = await sysFileApi.getById(newId);
    } catch (e) {
      console.error('加载文件信息失败:', e);
      fileInfo.value = null;
    }
  } else {
    fileInfo.value = null;
  }
}, { immediate: true });

const displayName = computed(() => {
  return fileInfo.value?.originalName || '已选择文件';
});

const canPreview = computed(() => {
  if (!fileInfo.value) return false;
  return isImageFile(fileInfo.value) || isPdfFile(fileInfo.value) || isTextFile(fileInfo.value);
});

const isImageFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) return false;
  const imageExtensions = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg', 'ico'];
  const imageContentTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/bmp', 'image/webp', 'image/svg+xml', 'image/x-icon'];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return !!(ext && imageExtensions.includes(ext)) || !!(contentType && imageContentTypes.some(type => contentType.startsWith(type)));
};

const isPdfFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) return false;
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return ext === 'pdf' || contentType === 'application/pdf';
};

const isTextFile = (file: SysFileDto): boolean => {
  if (!file.extension && !file.contentType) return false;
  const textExtensions = ['txt', 'md', 'json', 'xml', 'html', 'htm', 'css', 'js', 'ts', 'vue', 'java', 'py', 'sh', 'log', 'csv'];
  const textContentTypes = ['text/plain', 'text/html', 'text/css', 'text/javascript', 'application/json', 'application/xml', 'text/xml', 'text/csv'];
  const ext = file.extension?.toLowerCase();
  const contentType = file.contentType?.toLowerCase();
  return !!(ext && textExtensions.includes(ext)) || !!(contentType && textContentTypes.some(type => contentType.startsWith(type)));
};

const handleClick = () => {
  if (props.disabled) return;
  fileInput.value?.click();
};

const handleFileChange = async (e: Event) => {
  const file = (e.target as HTMLInputElement).files?.[0];
  if (!file) return;
  
  if (props.maxSize && file.size > props.maxSize) {
    Notifier.messageError(`文件大小不能超过 ${props.maxSize / 1024 / 1024}MB`);
    return;
  }
  
  try {
    const result = await sysFileApi.upload('DEFAULT', undefined, file, file.name).await();
    
    if (result?.id) {
      emits('update:modelValue', result.id);
      Notifier.messageSuccess('文件上传成功');
    }
  } catch (e) {
    Notifier.messageError('文件上传失败');
    console.error('文件上传失败:', e);
  }
  
  (e.target as HTMLInputElement).value = '';
};

const handleClear = () => {
  emits('update:modelValue', null);
};

const handlePreview = () => {
  if (!fileId.value) return;
  previewUrl.value = sysFileApi.getPreviewUrl(fileId.value);
  previewVisible.value = true;
};

const handleDownload = async () => {
  if (!fileId.value) return;
  try {
    await sysFileApi.download(fileId.value);
  } catch (e) {
    Notifier.messageError('文件下载失败');
    console.error('文件下载失败:', e);
  }
};
</script>

<style scoped>
.single-file-upload {
  width: 100%;
}

.file-input-wrapper {
  min-height: 32px;
  border-color: #dcdfe6;
}

.file-input-wrapper:not(.bg-gray-50):hover {
  border-color: #409eff;
}

.file-name {
  font-size: 14px;
}

.action-buttons .el-button {
  padding: 5px 8px;
}
</style>