<template>
  <el-dialog v-model="visible" title="导入用户" width="50em" :close-on-click-modal="false">
    <div class="p-4">
      <!-- 文件拖拽区域 -->
      <div 
        class="border-2 border-dashed border-gray-300 rounded-lg p-8 text-center transition-colors"
        :class="{
          'border-blue-400 bg-blue-50': isDragOver,
          'border-gray-300': !isDragOver
        }"
        @drop="handleDrop"
        @dragover="handleDragOver"
        @dragleave="handleDragLeave"
        @click="triggerFileInput"
      >
        <div class="flex flex-col items-center">
          <el-icon size="48" class="text-gray-400 mb-4">
            <Upload />
          </el-icon>
          <p class="text-lg font-medium text-gray-700 mb-2">拖拽Excel文件到此处</p>
          <p class="text-sm text-gray-500 mb-4">或点击选择文件</p>
          <el-button type="primary" :icon="Upload">选择文件</el-button>
        </div>
      </div>

      <!-- 隐藏的文件输入 -->
      <input 
        ref="fileInput" 
        type="file" 
        accept=".xlsx,.xls" 
        @change="handleFileSelect" 
        style="display: none"
      />

      <!-- 已选择的文件信息 -->
      <div v-if="selectedFile" class="mt-4 p-3 bg-gray-50 rounded-lg">
        <div class="flex items-center justify-between">
          <div class="flex items-center">
            <el-icon class="text-green-500 mr-2">
              <FileDoc />
            </el-icon>
            <span class="font-medium">{{ selectedFile.name }}</span>
            <span class="text-sm text-gray-500 ml-2">({{ formatFileSize(selectedFile.size) }})</span>
          </div>
          <el-button type="danger" :icon="Delete" size="small" @click="clearFile">删除</el-button>
        </div>
      </div>

      <!-- 导入说明 -->
      <div class="mt-4 p-3 bg-blue-50 rounded-lg">
        <h4 class="font-medium text-blue-800 mb-2">导入说明：</h4>
        <ul class="text-sm text-gray-700 space-y-1">
          <li>• 支持.xlsx和.xls格式的Excel文件</li>
          <li>• 请确保Excel文件是从 <a class="text-blue-500" href="https://oa.dingtalk.com/contacts.htm#/contacts">钉钉后台</a>  导出的 </li>
          <li>• 如果用户已存在，将更新其信息</li>
          <li>• 如果用户不存在，将创建新用户</li>
        </ul>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button 
          type="primary" 
          :loading="importing" 
          :disabled="!selectedFile"
          @click="handleImport"
        >
          {{ importing ? '导入中...' : '确认导入' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { Upload, FileDoc, Delete } from '@icon-park/vue-next';
import Notifier from '@/framework/util/Notifier.ts';
import dingUserApi from '@/application/api/dingUserApi.ts';

const props = defineProps<{
  modelValue: boolean
}>()

const emits = defineEmits<{
  'update:modelValue': [value: boolean]
  'success': []
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emits('update:modelValue', value)
})

const fileInput = ref<HTMLInputElement>()
const selectedFile = ref<File | null>(null)
const importing = ref(false)
const isDragOver = ref(false)

const handleDragOver = (e: DragEvent) => {
  e.preventDefault()
  isDragOver.value = true
}

const handleDragLeave = (e: DragEvent) => {
  e.preventDefault()
  isDragOver.value = false
}

const handleDrop = (e: DragEvent) => {
  e.preventDefault()
  isDragOver.value = false
  
  const files = e.dataTransfer?.files
  if (files && files.length > 0) {
    const file = files[0]
    if (isValidFile(file)) {
      selectedFile.value = file
    }
  }
}

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileSelect = (e: Event) => {
  const target = e.target as HTMLInputElement
  const file = target.files?.[0]
  if (file && isValidFile(file)) {
    selectedFile.value = file
  }
}

const isValidFile = (file: File): boolean => {
  const validTypes = ['.xlsx', '.xls']
  const fileName = file.name.toLowerCase()
  const isValidType = validTypes.some(type => fileName.endsWith(type))
  
  if (!isValidType) {
    Notifier.messageError('只支持Excel文件(.xlsx或.xls)')
    return false
  }
  
  if (file.size > 10 * 1024 * 1024) { // 10MB
    Notifier.messageError('文件大小不能超过10MB')
    return false
  }
  
  return true
}

const formatFileSize = (bytes: number): string => {
  if (bytes === 0) return '0 Bytes'
  const k = 1024
  const sizes = ['Bytes', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

const clearFile = () => {
  selectedFile.value = null
  if (fileInput.value) {
    fileInput.value.value = ''
  }
}

const handleImport = async () => {
  if (!selectedFile.value) return
  
  try {
    importing.value = true
    
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    
    const result = await dingUserApi.importExcel(formData)
    
    if (result.success) {
      Notifier.messageSuccess(`导入成功！共导入 ${result.successCount} 个用户`)
      emits('success')
      handleCancel()
    } else {
      Notifier.messageError(`导入失败：${result.message}`)
    }
  } catch (error) {
    Notifier.messageError(`导入失败：${(error as Error).message}`)
  } finally {
    importing.value = false
  }
}

const handleCancel = () => {
  clearFile()
  visible.value = false
}
</script>

<style scoped>
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}
</style>
