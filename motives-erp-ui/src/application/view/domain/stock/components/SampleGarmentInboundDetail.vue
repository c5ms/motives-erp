<template>
  <app-window v-model="show" title="样衣入库单详情" width="1100px" height="600px" @close="handleClose">
    <div v-if="detail.isLoading" class="text-center py-12">加载中...</div>
    <div v-else-if="detail.isReady && detail.data" class="px-4 py-2">
      <el-divider content-position="left">基本信息</el-divider>
      <div class="grid grid-cols-3 gap-2">
        <el-form-item label="单号">
          <span>{{ detail.data.no || '-' }}</span>
        </el-form-item>
        <el-form-item label="状态">
          <app-dict-render :dictionary="SysDictionary.SampleGarmentInboundStatus" :value="detail.data.status" />
        </el-form-item>
        <el-form-item label="仓库">
          <span>{{ detail.data.warehouse?.name || '-' }}</span>
        </el-form-item>
      </div>
      <div class="grid grid-cols-1">
        <el-form-item label="备注">
          <span class="whitespace-pre-wrap">{{ detail.data.reason || '-' }}</span>
        </el-form-item>
      </div>

      <el-divider content-position="left">入库明细</el-divider>
      <el-table :data="detail.data.items || []" border height="320" row-key="id">
        <el-table-column label="款号" width="160">
          <template #default="{ row }">
            {{ row.style?.styleNo || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            {{ row.color || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="尺码" width="100">
          <template #default="{ row }">
            {{ row.size || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="数量" width="100" align="center">
          <template #default="{ row }">
            {{ row.qty || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="样衣类型" width="120">
          <template #default="{ row }">
            <app-dict-render :dictionary="SysDictionary.SampleGarmentType" :value="row.sampleGarmentType" />
          </template>
        </el-table-column>

        <el-table-column label="单价" width="100" align="right">
          <template #default="{ row }">
            {{ row.unitPrice || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="成分描述" min-width="180">
          <template #default="{ row }">
            {{ row.composition || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="存放位置" width="150" v-if="detail.data.status === 'EXECUTED'">
          <template #default="{ row }">
            {{ row.locationRemark || '-' }}
          </template>
        </el-table-column>
      </el-table>
    </div>
    <div v-else-if="!detail.isLoading" class="text-center py-12 text-gray-500">入库单不存在</div>
  </app-window>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto.ts';
import sampleGarmentInboundApi from '@/application/api/sampleGarmentInboundApi.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';

const props = defineProps<{
  modelValue: boolean;
  inboundId?: number;
}>();

const emits = defineEmits<{
  (e: 'update:modelValue', value: boolean): void;
}>();

const show = ref(props.modelValue);
watch(
  () => props.modelValue,
  v => (show.value = v),
);
watch(show, v => emits('update:modelValue', v));

const detail = useDataDetail<SampleGarmentInboundDto>();

const loadDetail = async () => {
  if (!props.inboundId) return;
  try {
    detail.startLoading();
    const data = await sampleGarmentInboundApi.getById(props.inboundId);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleClose = () => {
  show.value = false;
};

watch(
  [() => props.modelValue, () => props.inboundId],
  ([modelVal, id]) => {
    if (modelVal && id) {
      loadDetail();
    }
  },
  { immediate: true },
);
</script>