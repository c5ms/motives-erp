<template>
  <div class="p-4">
    <el-table :data="records" border v-loading="loading">
      <el-table-column label="款号" width="150">
        <template #default="{ row }">
          <span>{{ row.styleNo || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="颜色" width="100">
        <template #default="{ row }">
          <span>{{ row.color || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="尺码" width="80">
        <template #default="{ row }">
          <span>{{ row.size || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作类型" width="100" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowRecordType" :value="row.operationType" />
        </template>
      </el-table-column>
      <el-table-column label="数量" prop="qty" width="100" align="center" />
      <el-table-column label="备注" min-width="150">
        <template #default="{ row }">
          <span class="whitespace-pre-wrap">{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作时间" width="180">
        <template #default="{ row }">
          <span>{{ row.operationTime || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作人" width="120">
        <template #default="{ row }">
          <span>{{ row.operatorName || '-' }}</span>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="records.length === 0 && !loading" class="text-center text-gray-400 py-8">
      暂无操作记录
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import type { SampleGarmentBorrowRecordDto } from '@/application/model/dto/SampleGarmentDto';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import SysDictionary from '@/application/dictionary/SysDictionary';
import Notifier from '@/framework/util/Notifier';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{
  borrowId?: number;
}>();

const records = ref<SampleGarmentBorrowRecordDto[]>([]);
const loading = ref(false);

const loadRecords = async () => {
  if (!props.borrowId) return;

  loading.value = true;
  try {
    records.value = await sampleGarmentBorrowApi.getRecords(props.borrowId);
  } catch (error) {
    Notifier.messageError((error as Error).message || '加载操作记录失败');
    records.value = [];
  } finally {
    loading.value = false;
  }
};

watch(
  () => props.borrowId,
  (val) => {
    if (val) {
      loadRecords();
    } else {
      records.value = [];
    }
  },
  { immediate: true }
);

defineExpose({ loadRecords });
</script>