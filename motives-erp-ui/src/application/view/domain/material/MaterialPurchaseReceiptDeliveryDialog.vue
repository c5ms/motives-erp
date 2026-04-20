<template>
  <el-dialog v-model="visible" title="编辑发货信息" width="700px" :close-on-click-modal="false">
    <el-table :data="formData" border>
      <el-table-column label="收货工厂" prop="factoryName" width="120" />
      <el-table-column label="发货地址" min-width="180">
        <template #default="{ row }">
          <el-input v-model.trim="row.deliveryAddress" placeholder="请输入发货地址" maxlength="200" clearable />
        </template>
      </el-table-column>
      <el-table-column label="联系人" width="120">
        <template #default="{ row }">
          <el-input v-model.trim="row.deliveryContact" placeholder="联系人" maxlength="50" clearable />
        </template>
      </el-table-column>
      <el-table-column label="联系电话" width="130">
        <template #default="{ row }">
          <el-input v-model.trim="row.deliveryPhone" placeholder="联系电话" maxlength="30" clearable />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" align="center">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleReset(row)">重置</el-button>
        </template>
      </el-table-column>
    </el-table>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, reactive } from 'vue';
import materialPurchaseReceiptApi from '@/application/api/materialPurchaseReceiptApi';
import Notifier from '@/framework/util/Notifier';
import type { DeliveryInfo } from '@/application/model/dto/MaterialPurchaseReceiptDto';

const props = defineProps<{
  receiptId?: number;
  deliveryInfos?: DeliveryInfo[];
}>();

const emits = defineEmits<{
  saved: [];
}>();

const visible = ref(false);
const saving = ref(false);
const formData = reactive<DeliveryInfo[]>([]);

const open = () => {
  formData.length = 0;
  if (props.deliveryInfos) {
    formData.push(...JSON.parse(JSON.stringify(props.deliveryInfos)));
  }
  visible.value = true;
};

const handleReset = (row: DeliveryInfo) => {
  row.deliveryAddress = row.defaultAddress;
  row.deliveryContact = row.defaultContact;
  row.deliveryPhone = row.defaultPhone;
};

const handleSave = async () => {
  if (!props.receiptId) return;
  try {
    saving.value = true;
    await materialPurchaseReceiptApi.saveDeliveryInfos(props.receiptId, formData);
    Notifier.messageSuccess('发货信息已保存');
    visible.value = false;
    emits('saved');
  } finally {
    saving.value = false;
  }
};

defineExpose({ open });
</script>
