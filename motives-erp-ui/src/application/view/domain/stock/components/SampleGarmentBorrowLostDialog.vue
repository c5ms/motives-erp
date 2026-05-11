<template>
  <el-dialog v-model="visible" title="确认丢失" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="借出数量">
        <span>{{ borrowData?.borrowQty || '-' }}</span>
      </el-form-item>
      <el-form-item label="已归还">
        <span>{{ borrowData?.returnedQty || '-' }}</span>
      </el-form-item>
      <el-form-item label="已丢失">
        <span>{{ borrowData?.lostQty || '-' }}</span>
      </el-form-item>
      <el-form-item label="可丢失数量">
        <span>{{ maxLostQty }}</span>
      </el-form-item>
      <el-form-item label="丢失数量" prop="lostQty">
        <el-input-number
          v-model="form.lostQty"
          :min="1"
          :max="maxLostQty"
          :precision="0"
          controls-position="right"
          style="width: 200px"
        />
      </el-form-item>
      <el-form-item label="丢失备注">
        <el-input v-model="form.lostRemark" type="textarea" :rows="2" placeholder="丢失备注（选填）" maxlength="500" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="danger" @click="handleConfirmLost">确认丢失</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch, computed, useTemplateRef } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentDto';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  modelValue: boolean;
  borrowId?: number;
  borrowData?: SampleGarmentBorrowDto;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'success': [];
}>();

const visible = ref(props.modelValue);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref({
  lostQty: 0,
  lostRemark: '',
});

const maxLostQty = computed(() => {
  if (!props.borrowData) return 0;
  return props.borrowData.borrowQty - props.borrowData.returnedQty - props.borrowData.lostQty;
});

const rules = computed<FormRules>(() => ({
  lostQty: [
    { required: true, message: '丢失数量不能为空', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (!value || value <= 0) {
          callback(new Error('丢失数量必须大于0'));
        } else if (value > maxLostQty.value) {
          callback(new Error('丢失数量不能超过可丢失数量'));
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
}));

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val) {
      form.value.lostQty = 0;
      form.value.lostRemark = '';
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleConfirmLost = async () => {
  if (!props.borrowId) {
    Notifier.messageError('借样单ID不存在');
    return;
  }

  try {
    await formRef.value?.validate();
    await sampleGarmentBorrowApi.confirmLost({
      borrowId: props.borrowId,
      lostQty: form.value.lostQty,
      lostRemark: form.value.lostRemark,
    });
    Notifier.notifySuccess('确认丢失成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '确认丢失失败');
    }
  }
};

const handleClose = () => {
  form.value.lostQty = 0;
  form.value.lostRemark = '';
  visible.value = false;
};
</script>