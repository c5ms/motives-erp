<template>
  <el-dialog v-model="visible" title="办结借样单" width="600px" @close="handleClose">
    <el-form :model="form" label-width="100px">
      <el-form-item label="借样明细">
        <el-table :data="items" border size="small">
          <el-table-column label="款号" width="120">
            <template #default="{ row }">
              {{ row.stock?.style?.styleNo || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="颜色/尺码" width="120">
            <template #default="{ row }">
              {{ row.stock?.color || '-' }} / {{ row.stock?.size || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="借出数量" prop="borrowQty" width="100" align="right" />
          <el-table-column label="物流单号" min-width="200">
            <template #default="{ row, $index }">
              <el-input v-model="form.items[$index].trackingNumber" clearable maxlength="100" placeholder="物流单号（选填）" />
            </template>
          </el-table-column>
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
import { ref, watch, computed } from 'vue';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import type { SampleGarmentBorrowItemDto } from '@/application/model/dto/SampleGarmentDto';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  modelValue: boolean;
  borrowId?: number;
  items: SampleGarmentBorrowItemDto[];
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'success': [];
}>();

const visible = ref(props.modelValue);
const form = ref<{
  items: Array<{ itemId: number; trackingNumber?: string }>;
}>({
  items: [],
});

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val && props.items) {
      form.value.items = props.items.map(item => ({
        itemId: item.id!,
        trackingNumber: '',
      }));
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleComplete = async () => {
  if (!props.borrowId) {
    Notifier.messageError('借样单ID不存在');
    return;
  }

  try {
    await sampleGarmentBorrowApi.complete({
      borrowId: props.borrowId,
      items: form.value.items,
    });
    Notifier.notifySuccess('办结成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    Notifier.messageError((error as Error).message || '办结失败');
  }
};

const handleClose = () => {
  form.value.items = [];
  visible.value = false;
};
</script>