<template>
  <el-dialog v-model="visible" title="延期归还" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="当前归还日期">
        <span>{{ borrowData?.returnDueDate || '-' }}</span>
      </el-form-item>
      <el-form-item label="新归还日期" prop="newDueDate">
        <el-date-picker v-model="form.newDueDate" :value-format="SystemConsts.format_date" type="date" placeholder="新归还日期" style="width: 200px" />
      </el-form-item>
      <el-form-item label="延期备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="延期备注（选填）" maxlength="500" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleExtendDueDate">确认延期</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch, computed, useTemplateRef } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentDto';
import Notifier from '@/framework/util/Notifier';
import { SystemConsts } from '@/application/common/SystemConsts.ts';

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
  newDueDate: '',
  remark: '',
});

const rules = computed<FormRules>(() => ({
  newDueDate: [
    { required: true, message: '新归还日期不能为空', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('新归还日期不能为空'));
        } else if (props.borrowData && props.borrowData.returnDueDate) {
          const currentDate = new Date(props.borrowData.returnDueDate);
          const newDate = new Date(value);
          if (newDate <= currentDate) {
            callback(new Error('新归还日期必须大于当前归还日期'));
          } else {
            callback();
          }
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
      form.value.newDueDate = '';
      form.value.remark = '';
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleExtendDueDate = async () => {
  if (!props.borrowId) {
    Notifier.messageError('借样单ID不存在');
    return;
  }

  try {
    await formRef.value?.validate();
    await sampleGarmentBorrowApi.extendDueDate(props.borrowId, form.value.newDueDate);
    Notifier.notifySuccess('延期成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '延期失败');
    }
  }
};

const handleClose = () => {
  form.value.newDueDate = '';
  form.value.remark = '';
  visible.value = false;
};
</script>