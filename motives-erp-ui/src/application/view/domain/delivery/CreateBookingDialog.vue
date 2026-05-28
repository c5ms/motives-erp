<template>
  <el-dialog v-model="visible" title="创建订舱委托" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="6em" @submit.prevent>
      <el-form-item label="备注" prop="remark">
        <el-input v-model.trim="form.remark" clearable maxlength="500" placeholder="请输入备注" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import Notifier from '@/framework/util/Notifier.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';

const props = defineProps<{
  shipmentOrderId?: number;
}>();

const emit = defineEmits<{
  success: [booking: ShipmentBookingDto];
  close: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref({
  remark: '',
});

const rules: FormRules = {
  remark: [{ required: true, message: '请输入备注', trigger: 'blur' }],
};

const open = () => {
  form.value.remark = '';
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
  emit('close');
};

const handleSubmit = async () => {
  await formRef.value?.validate();

  try {
    loading.value = true;
    const result = await shipmentBookingApi.createFromShipmentOrder(props.shipmentOrderId!, form.value.remark);
    Notifier.messageSuccess('创建订舱委托成功');
    emit('success', result);
    handleClose();
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>