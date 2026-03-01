<template>
  <app-page>
    <el-card>
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-lg font-semibold">生成前端模型</span>
        </div>
      </template>
      
      <el-form :model="formData" label-width="120px">
        <el-form-item label="输出目录">
          <el-input 
            v-model="formData.outputDir" 
            placeholder="默认输出到 motives-erp-ui/src/application/model"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-button 
            :loading="generating" 
            type="primary" 
            @click="handleGenerate"
          >
            生成模型
          </el-button>
        </el-form-item>
      </el-form>

      <el-divider/>

      <div v-if="result.length > 0">
        <h3 class="mb-2 text-md font-semibold">生成结果</h3>
        <ul class="list-disc list-inside text-sm text-gray-600">
          <li v-for="item in result" :key="item">{{ item }}</li>
        </ul>
      </div>
    </el-card>
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from "vue";
import { ElMessage } from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import frontendModelGenerateApi from "@/application/api/frontendModelGenerateApi";

const formData = ref({
  outputDir: ''
});

const generating = ref(false);
const result = ref<string[]>([]);

const handleGenerate = async () => {
  generating.value = true;
  try {
    const response = await frontendModelGenerateApi.generate(formData.value.outputDir || undefined);
    result.value = response.generated || [];
    ElMessage.success(`成功生成 ${result.value.length} 个模型文件`);
  } catch (error) {
    ElMessage.error('生成失败');
    console.error(error);
  } finally {
    generating.value = false;
  }
};
</script>
