<template>
  <el-dialog v-model="visible" title="办结出库单" width="600px" @close="handleClose">
    <el-form :model="form" label-width="100px">
      <el-form-item label="快递单号">
        <div class="tracking-nos-container">
          <div v-for="(no, index) in form.trackingNos" :key="index" class="tracking-no-item">
            <el-input v-model="form.trackingNos[index]" placeholder="请输入快递单号（选填）" style="width: 300px" />
            <el-button v-if="form.trackingNos.length > 1" type="danger" :icon="Delete" circle @click="removeTrackingNo(index)" />
          </div>
          <el-button type="primary" :icon="Plus" @click="addTrackingNo">添加快递单号</el-button>
        </div>
      </el-form-item>

      <el-form-item label="出库明细">
        <el-table :data="items" border size="small">
          <el-table-column label="款号" width="120">
            <template #default="{ row }">
              {{ row.stock?.style?.styleNo || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="颜色" prop="stock.color" width="100" />
          <el-table-column label="尺码" prop="stock.size" width="100" />
          <el-table-column label="出库数量" prop="qty" width="100" align="right" />
        </el-table>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleComplete">确认办结</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Plus, Delete } from '@element-plus/icons-vue';
import { sampleGarmentOutboundApi } from '@/application/api/sampleGarmentApi';
import type { SampleGarmentOutboundItemDto } from '@/application/model/dto/SampleGarmentDto';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  modelValue: boolean;
  outboundId?: number;
  items: SampleGarmentOutboundItemDto[];
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'success': [];
}>();

const visible = ref(props.modelValue);
const form = ref({
  trackingNos: [''],
});

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val) {
      form.value.trackingNos = [''];
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const addTrackingNo = () => {
  form.value.trackingNos.push('');
};

const removeTrackingNo = (index: number) => {
  form.value.trackingNos.splice(index, 1);
};

const handleComplete = async () => {
  const validNos = form.value.trackingNos.filter((no) => no && no.trim());

  if (!props.outboundId) {
    Notifier.messageError('出库单ID不存在');
    return;
  }

  try {
    await sampleGarmentOutboundApi.complete({
      id: props.outboundId,
      trackingNos: validNos.length > 0 ? validNos.join(',') : '',
    });
    Notifier.notifySuccess('办结成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    Notifier.messageError((error as Error).message || '办结失败');
  }
};

const handleClose = () => {
  form.value.trackingNos = [''];
  visible.value = false;
};
</script>

<style scoped>
.tracking-nos-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tracking-no-item {
  display: flex;
  gap: 10px;
  align-items: center;
}
</style>