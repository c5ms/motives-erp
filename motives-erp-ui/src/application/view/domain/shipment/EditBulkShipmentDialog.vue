<template>
  <el-dialog v-model="visible" title="编辑成衣走货计划" width="600px" @close="handleClose">
    <el-form ref="formRef" :model="form" label-width="100px">
      <app-panel title="包装信息">
        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="总毛重(KG)" prop="totalGrossWeight">
            <el-input-number v-model="form.totalGrossWeight" :min="0" :precision="3" controls-position="right" class="w-full" />
          </el-form-item>
          <el-form-item label="总净重(KG)" prop="totalNetWeight">
            <el-input-number v-model="form.totalNetWeight" :min="0" :precision="3" controls-position="right" class="w-full" />
          </el-form-item>
          <el-form-item label="体积(M³)" prop="totalVolume">
            <el-input-number v-model="form.totalVolume" :min="0" :precision="3" controls-position="right" class="w-full" />
          </el-form-item>
          <el-form-item label="纸箱数量" prop="cartonQuantity">
            <el-input-number v-model="form.cartonQuantity" :min="0" :precision="0" controls-position="right" class="w-full" />
          </el-form-item>
          <el-form-item label="包装方式" prop="packing" class="col-span-2">
            <el-input v-model.trim="form.packing" clearable maxlength="100" />
          </el-form-item>
        </div>
      </app-panel>

      <app-panel class="mt-4" title="报关信息">
        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="品牌" prop="brand">
            <el-input v-model.trim="form.brand" clearable maxlength="100" />
          </el-form-item>
          <el-form-item label="境内货源地" prop="inlandOrigin">
            <el-input v-model.trim="form.inlandOrigin" clearable maxlength="100" />
          </el-form-item>
          <el-form-item label="HS编码" prop="hsCode">
            <el-input v-model.trim="form.hsCode" clearable maxlength="50" />
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="form.remark" clearable maxlength="1000" />
          </el-form-item>
        </div>
      </app-panel>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="submitting" type="primary" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import AppPanel from '@/framework/component/AppPanel.vue';
import bulkShipmentApi from '@/application/api/bulkShipmentApi';
import Notifier from '@/framework/util/Notifier';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto';

const props = defineProps<{
  bulkShipment?: BulkShipmentDto | null;
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  success: [];
}>();

const visible = ref(false);
const submitting = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');

const form = ref({
  totalGrossWeight: 0,
  totalNetWeight: 0,
  totalVolume: 0,
  cartonQuantity: 0,
  packing: '',
  brand: '',
  inlandOrigin: '',
  hsCode: '',
  remark: '',
});

const open = () => {
  if (props.bulkShipment) {
    form.value = {
      totalGrossWeight: props.bulkShipment.totalGrossWeight ?? 0,
      totalNetWeight: props.bulkShipment.totalNetWeight ?? 0,
      totalVolume: props.bulkShipment.totalVolume ?? 0,
      cartonQuantity: props.bulkShipment.cartonQuantity ?? 0,
      packing: props.bulkShipment.packing ?? '',
      brand: props.bulkShipment.brand ?? '',
      inlandOrigin: props.bulkShipment.inlandOrigin ?? '',
      hsCode: props.bulkShipment.hsCode ?? '',
      remark: props.bulkShipment.remark ?? '',
    };
  }
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
};

const handleSubmit = async () => {
  if (!props.bulkShipment?.id) return;
  
  submitting.value = true;
  try {
    await bulkShipmentApi.update({
      id: props.bulkShipment.id,
      ...form.value,
    });
    Notifier.messageSuccess('保存成功');
    emit('success');
    handleClose();
  } catch (e) {
    Notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    submitting.value = false;
  }
};

defineExpose({ open });
</script>