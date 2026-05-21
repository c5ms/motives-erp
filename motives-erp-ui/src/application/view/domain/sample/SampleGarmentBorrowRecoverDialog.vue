<template>
  <el-dialog v-model="visible" title="找回丢失样衣" width="800px" @close="handleClose">
    <el-form ref="formRef" :model="form" label-width="8em" @submit.prevent>
      <el-table :data="form.items" border height="300" row-key="id" @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column label="操作记录ID" width="120">
          <template #default="{ row }">
            {{ row.id || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="库存编号" width="150">
          <template #default="{ row }">
            {{ row.borrowLine?.stock?.no || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="款号" width="150">
          <template #default="{ row }">
            {{ row.borrowLine?.stock?.styleNo || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="颜色" width="100">
          <template #default="{ row }">
            {{ row.borrowLine?.stock?.color || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="尺码" width="100">
          <template #default="{ row }">
            {{ row.borrowLine?.stock?.size || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="丢失数量" width="100" align="right">
          <template #default="{ row }">
            {{ row.qty || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="丢失原因" min-width="150">
          <template #default="{ row }">
            {{ row.remark || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作时间" width="160">
          <template #default="{ row }">
            {{ row.operationTime || '-' }}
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
import type { SampleGarmentBorrowRecordDto } from '@/application/model/dto/SampleGarmentBorrowRecordDto.ts';

const props = defineProps<{
  records?: SampleGarmentBorrowRecordDto[];
}>();

const emit = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');
const form = ref<{
  items: SampleGarmentBorrowRecordDto[];
  remark: string;
  selectedItems: SampleGarmentBorrowRecordDto[];
}>({
  items: [],
  remark: '',
  selectedItems: [],
});

const handleSelectionChange = (selection: SampleGarmentBorrowRecordDto[]) => {
  form.value.selectedItems = selection;
};

const open = () => {
  form.value.items = (props.records || []).filter((record) => record.operationType === 'LOST');
  form.value.remark = '';
  form.value.selectedItems = [];
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
};

const handleSubmit = async () => {
  if (form.value.selectedItems.length === 0) {
    Notifier.messageWarning('请选择要找回的丢失记录');
    return;
  }

  try {
    loading.value = true;
    await Promise.all(
      form.value.selectedItems.map((item) =>
        sampleGarmentBorrowRecordApi.recover({
          recordId: item.id!,
          remark: form.value.remark,
        }),
      ),
    );
    Notifier.messageSuccess('已找回丢失样衣');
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
