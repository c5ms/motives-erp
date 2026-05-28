<template>
  <el-dialog v-model="visible" title="创建订舱委托" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="6em" @submit.prevent>
      <el-form-item label="订舱说明" prop="bookingInstruction">
        <el-input v-model.trim="form.bookingInstruction" clearable maxlength="500" placeholder="请输入订舱说明" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="箱型" prop="containerType">
        <el-input v-model="form.containerType" clearable placeholder="请输入箱型，如 40HQ" />
      </el-form-item>
      <el-form-item label="箱量" prop="containerQuantity">
        <el-input-number v-model="form.containerQuantity" :min="1" placeholder="请输入箱量" />
      </el-form-item>
      <el-form-item label="箱装" prop="containerMode">
        <app-dict-select v-model="form.containerMode" :dictionary="SysDictionary.ContainerMode" clearable />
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
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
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
  bookingInstruction: '',
  containerType: undefined as string | undefined,
  containerQuantity: undefined as number | undefined,
  containerMode: undefined as string | undefined,
});

const rules: FormRules = {
  bookingInstruction: [{ required: true, message: '请输入订舱说明', trigger: 'blur' }],
};

const open = () => {
  form.value = {
    bookingInstruction: '',
    containerType: undefined,
    containerQuantity: undefined,
    containerMode: undefined,
  };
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
    const result = await shipmentBookingApi.createFromShipmentOrder({
      shipmentOrderId: props.shipmentOrderId!,
      bookingInstruction: form.value.bookingInstruction,
      containerType: form.value.containerType,
      containerQuantity: form.value.containerQuantity,
      containerMode: form.value.containerMode,
    });
    Notifier.messageSuccess('创建订舱委托成功');
    emit('success', result);
    handleClose();
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>