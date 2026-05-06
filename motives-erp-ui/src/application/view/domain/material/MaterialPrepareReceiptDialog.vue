<template>
  <el-dialog v-model="visible" title="备料物料收料" width="600px" :close-on-click-modal="false" @close="handleClose">
    <div class="mb-4">
      <div class="text-gray-600 mb-2">物料信息</div>
      <div class="grid grid-cols-3 gap-2 text-sm">
        <div>
          <span class="text-gray-500">供应商品号：</span>
          {{ entry?.material?.supplierArticle || '-' }}
        </div>
        <div>
          <span class="text-gray-500">品名：</span>
          {{ entry?.material?.invoiceName || '-' }}
        </div>
        <div>
          <span class="text-gray-500">颜色：</span>
          {{ entry?.material?.color || '-' }}
        </div>
        <div>
          <span class="text-gray-500">采购数量：</span>
          {{ fmtNum(entry?.purchaseQty || 0) }}
        </div>
        <div>
          <span class="text-gray-500">已收料数量：</span>
          {{ fmtNum(receivedQty) }}
        </div>
        <div>
          <span class="text-gray-500">待收料：</span>
          {{ fmtNum(pendingQty) }}
        </div>
      </div>
    </div>

    <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
      <el-form-item label="收料工厂" prop="factoryId">
        <factory-select-v2 v-model="form.factoryId" clearable placeholder="请选择收料工厂" style="width: 100%" />
      </el-form-item>
      <el-form-item label="收料数量" prop="receiveQty">
        <el-input v-model.number="form.receiveQty" type="number" :precision="2" placeholder="请输入收料数量">
          <template #append>{{ entry?.material?.purchaseUnit || '单位' }}</template>
        </el-input>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" maxlength="500" placeholder="备注" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleConfirm">确认收料</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, reactive, ref } from 'vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import materialReceiptApi from '@/application/api/materialReceiptApi';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import type { PurchaseOrderEntryDto } from '@/application/model/dto/PurchaseOrderEntryDto';
import type { FormInstance, FormRules } from 'element-plus';

const props = defineProps<{
  receiptId?: number;
  entry?: PurchaseOrderEntryDto;
}>();

const emits = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = ref<FormInstance>();

const form = reactive({
  factoryId: undefined as number | undefined,
  receiveQty: undefined as number | undefined,
  remark: '',
});

const rules: FormRules = {
  factoryId: [{ required: true, message: '请选择收料工厂', trigger: 'change' }],
  receiveQty: [{ required: true, message: '请输入收料数量', trigger: 'blur' }],
};

const fmtNum = (v: number) => utils.formatter.number(v, { digits: 2 });

const receivedQty = computed(() => {
  return props.entry?.settledQty || 0;
});

const pendingQty = computed(() => {
  const total = props.entry?.purchaseQty || 0;
  const received = receivedQty.value;
  return Math.max(0, total - received);
});

const open = (entry?: PurchaseOrderEntryDto) => {
  if (!props.receiptId) {
    Notifier.messageWarning('请先保存收料单');
    return;
  }
  if (!entry) {
    Notifier.messageWarning('合同条目不存在');
    return;
  }
  if (entry.isCompleted) {
    Notifier.messageWarning('该合同条目已标记收料完成，不可继续收料');
    return;
  }

  form.factoryId = undefined;
  form.receiveQty = pendingQty.value > 0 ? pendingQty.value : undefined;
  form.remark = '';
  visible.value = true;
};

const handleConfirm = async () => {
  if (!props.receiptId || !props.entry?.id) return;

  const valid = await formRef.value?.validate().catch(() => false);
  if (!valid) return;

  if (!form.factoryId) {
    Notifier.messageWarning('请选择收料工厂');
    return;
  }
  if (!form.receiveQty || form.receiveQty <= 0) {
    Notifier.messageWarning('收料数量必须大于0');
    return;
  }

  try {
    loading.value = true;
    await materialReceiptApi.addPrepareBatch({
        receiptId: props.receiptId,
        purchaseOrderEntryId: props.entry.id,
        factoryId: form.factoryId,
        receiveQty: form.receiveQty
      });
    visible.value = false;
    Notifier.messageSuccess('收料成功');
    emits('success');
  } finally {
    loading.value = false;
  }
};

const handleClose = () => {
  formRef.value?.resetFields();
};

defineExpose({ open });
</script>
