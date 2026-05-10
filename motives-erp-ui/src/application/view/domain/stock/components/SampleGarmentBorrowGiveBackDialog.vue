<template>
  <el-dialog v-model="visible" title="归还样衣" width="900px" @close="handleClose">
    <el-table :data="tableData" border>
      <el-table-column label="库存ID" prop="stockId" width="100" />
      <el-table-column label="款号" width="150">
        <template #default="{ row }">
          <span v-if="row.stock?.style">{{ row.stock.style.styleNo }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="颜色" width="100">
        <template #default="{ row }">
          <span v-if="row.stock">{{ row.stock.color }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="尺码" width="80">
        <template #default="{ row }">
          <span v-if="row.stock">{{ row.stock.size }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="借出数量" prop="borrowQty" width="100" align="center" />
      <el-table-column label="已归还" prop="returnedQty" width="80" align="center" />
      <el-table-column label="已丢失" prop="lostQty" width="80" align="center" />
      <el-table-column label="可归还" width="80" align="center">
        <template #default="{ row }">
          <span>{{ row.unreturnedQty || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column label="本次归还" width="150" align="center">
        <template #default="{ row }">
          <el-input-number
            v-model="row.currentReturnQty"
            :min="0"
            :max="row.unreturnedQty || 0"
            :precision="0"
            controls-position="right"
            size="small"
          />
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-4 text-right">
      <span class="text-gray-600">总归还数量：</span>
      <span class="text-lg font-bold text-primary">{{ totalReturnQty }}</span>
    </div>

    <div class="mt-4">
      <el-input
        v-model="form.returnRemark"
        type="textarea"
        :rows="2"
        placeholder="归还备注（选填）"
        maxlength="500"
      />
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" :disabled="totalReturnQty === 0" @click="handleGiveBack">确认归还</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch, computed } from 'vue';
import type { SampleGarmentBorrowDto, SampleGarmentBorrowItemDto } from '@/application/model/dto/SampleGarmentDto';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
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
const form = ref({
  returnRemark: '',
});

interface TableDataRow extends SampleGarmentBorrowItemDto {
  unreturnedQty?: number;
  currentReturnQty?: number;
}

const tableData = ref<TableDataRow[]>([]);

const totalReturnQty = computed(() => {
  return tableData.value.reduce((sum, row) => sum + (row.currentReturnQty || 0), 0);
});

watch(
  () => props.modelValue,
  (val) => {
    visible.value = val;
    if (val && props.borrowData?.items) {
      tableData.value = props.borrowData.items.map(item => ({
        ...item,
        unreturnedQty: (item.borrowQty || 0) - (item.returnedQty || 0) - (item.lostQty || 0),
        currentReturnQty: 0,
      }));
      form.value.returnRemark = '';
    }
  }
);

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleGiveBack = async () => {
  if (!props.borrowId) {
    Notifier.messageError('借样单ID不存在');
    return;
  }

  if (totalReturnQty.value === 0) {
    Notifier.messageError('归还数量不能为0');
    return;
  }

  try {
    const items = tableData.value
      .filter(row => row.currentReturnQty && row.currentReturnQty > 0)
      .map(row => ({
        itemId: row.id!,
        returnQty: row.currentReturnQty!,
      }));

    await sampleGarmentBorrowApi.giveBack({
      borrowId: props.borrowId,
      items: items,
      returnRemark: form.value.returnRemark,
    });
    Notifier.notifySuccess('归还成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    if (error !== 'cancel') {
      Notifier.messageError((error as Error).message || '归还失败');
    }
  }
};

const handleClose = () => {
  form.value.returnRemark = '';
  visible.value = false;
};
</script>