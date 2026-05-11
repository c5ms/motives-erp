<template>
  <el-dialog v-model="visible" title="签收确认" width="500px" @close="handleClose">
    <el-form :model="form" label-width="100px">
      <el-form-item label="签收备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="签收备注（选填）" maxlength="500" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleConfirmReceived">确认签收</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  modelValue: boolean;
  borrowId?: number;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'success': [];
}>();

const visible = ref(props.modelValue);
const form = ref({
  remark: '',
});

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val) {
      form.value.remark = '';
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleConfirmReceived = async () => {
  if (!props.borrowId) {
    Notifier.messageError('借样单ID不存在');
    return;
  }

  try {
    await sampleGarmentBorrowApi.confirmReceived({
      borrowId: props.borrowId,
      remark: form.value.remark,
    });
    Notifier.notifySuccess('签收成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    Notifier.messageError((error as Error).message || '签收失败');
  }
};

const handleClose = () => {
  form.value.remark = '';
  visible.value = false;
};
</script>