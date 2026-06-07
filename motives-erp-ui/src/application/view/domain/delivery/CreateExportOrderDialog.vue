<template>
  <el-dialog v-model="visible" title="创建出口单" width="500px" @close="handleClose">
    <el-form ref="formRef" :model="form" label-width="4em" @submit.prevent>
      <el-form-item label="备注" prop="remark">
        <el-input v-model.trim="form.remark" clearable maxlength="500" placeholder="请输入备注（可选）" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleSubmit">确认创建出口单</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import Notifier from '@/framework/util/Notifier.ts';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';

const props = defineProps<{
  bulkShipmentOrderId?: number;
  shipmentOrder?: BulkShipmentOrderDto;
}>();

const emit = defineEmits<{
  success: [exportOrder: ExportOrderDto];
  close: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref({
  remark: '',
});

const open = () => {
  form.value = {
    remark: '',
  };
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
  emit('close');
};

const handleSubmit = async () => {
  try {
    loading.value = true;
    const result = await bulkShipmentOrderApi.createExportOrder(props.bulkShipmentOrderId!, form.value.remark || undefined);
    Notifier.messageSuccess('创建出口单成功');
    emit('success', result);
    handleClose();
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>