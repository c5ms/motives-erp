<template>
  <el-dialog v-model="visible" title="归还样衣" width="800px" @close="handleClose">
    <el-form ref="formRef" :model="form" label-width="8em" @submit.prevent>
      <el-table :data="form.items" border height="300" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="库存ID" width="100" align="center">
          <template #default="{ row }">
            {{ row.stock?.id || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="款号" width="120">
          <template #default="{ row }">
            {{ row.stock?.style?.bulkStyleNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            {{ row.stock?.color || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="尺码" width="100">
          <template #default="{ row }">
            {{ row.stock?.size || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="借出数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.borrowQty || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="已归还数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.returnedQty || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="已丢失数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.lostQty || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="未归还数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.unreturnedQty || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="归还数量" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-input-number v-model="row.returnQty" :max="row.unreturnedQty || 0" :min="0" :precision="0" controls-position="right" size="small" />
          </template>
        </el-table-column>
      </el-table>

      <el-form-item class="mt-4" label="备注" prop="remark">
        <el-input v-model.trim="form.remark" clearable maxlength="500" placeholder="请输入备注" type="textarea" />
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
import type { FormInstance } from 'element-plus';
import Notifier from '@/framework/util/Notifier.ts';
import { sampleGarmentBorrowRecordApi } from '@/application/api/sampleGarmentBorrowRecordApi.ts';
import type { SampleGarmentBorrowLineDto } from '@/application/model/dto/SampleGarmentBorrowDto.ts';

interface ReturnItem extends SampleGarmentBorrowLineDto {
  returnQty?: number;
}

const props = defineProps<{
  borrowId?: number;
  lines?: SampleGarmentBorrowLineDto[];
}>();

const emit = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref<{
  items: ReturnItem[];
  remark: string;
  selectedItems: ReturnItem[];
}>({
  items: [],
  remark: '',
  selectedItems: [],
});

const handleSelectionChange = (selection: ReturnItem[]) => {
  form.value.selectedItems = selection;
};

const open = () => {
  form.value.items = (props.lines || [])
    .filter((line) => (line.unreturnedQty || 0) > 0)
    .map((line) => ({
      ...line,
      returnQty: 0,
    }));
  form.value.remark = '';
  form.value.selectedItems = [];
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
};

const handleSubmit = async () => {
  const validItems = form.value.selectedItems.filter((item) => (item.returnQty || 0) > 0);
  if (validItems.length === 0) {
    Notifier.messageWarning('请选择要归还的明细并填写归还数量');
    return;
  }

  for (const item of validItems) {
    if ((item.returnQty || 0) > (item.unreturnedQty || 0)) {
      Notifier.messageWarning(`归还数量不能超过未归还数量（${item.unreturnedQty}）`);
      return;
    }
  }

  try {
    loading.value = true;
    await Promise.all(
      validItems.map((item) =>
        sampleGarmentBorrowRecordApi.return({
          borrowId: props.borrowId!,
          borrowLineId: item.id!,
          qty: item.returnQty!,
          remark: form.value.remark,
        }),
      ),
    );
    Notifier.messageSuccess('归还成功');
    emit('success');
    handleClose();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>
