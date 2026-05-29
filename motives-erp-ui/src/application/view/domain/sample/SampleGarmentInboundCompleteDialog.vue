<template>
  <el-dialog v-model="visible" title="办结样衣入库单" width="700px" destroy-on-close @close="handleClose">
    <el-form ref="formRef" :model="formData" label-width="8em">
      <el-table :data="formData.items" border row-key="itemId" max-height="400">
        <el-table-column label="颜色" prop="color" width="100" />
        <el-table-column label="尺码" prop="size" width="100" />
        <el-table-column label="数量" prop="qty" width="100" align="right" />
        <el-table-column label="成分" prop="composition" min-width="150" />
        <el-table-column label="库位备注" min-width="150">
          <template #default="{ row }">
            <el-input v-model="row.locationRemark" clearable placeholder="请输入库位备注" maxlength="200" />
          </template>
        </el-table-column>
      </el-table>
    </el-form>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="loading" type="primary" @click="handleComplete">确认办结</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, watch } from 'vue';
import type { FormInstance } from 'element-plus';
import Notifier from '@/framework/util/Notifier';
import { sampleGarmentInboundApi } from '@/application/api/sampleGarmentInboundApi';
import type { SampleGarmentInboundLineDto } from '@/application/model/dto/SampleGarmentInboundDto';

const props = defineProps<{
  inboundId?: number;
  lines: SampleGarmentInboundLineDto[];
}>();

const emit = defineEmits<{
  success: [];
}>();

const visible = ref(false);
const loading = ref(false);
const formRef = useTemplateRef<FormInstance>('formRef');

interface CompleteItem {
  itemId: number;
  color?: string;
  size?: string;
  qty?: number;
  composition?: string;
  locationRemark?: string;
}

const formData = ref<{
  items: CompleteItem[];
}>({
  items: [],
});

const open = () => {
  visible.value = true;
};

const handleClose = () => {
  visible.value = false;
  formData.value.items = [];
};

const handleComplete = async () => {
  if (!props.inboundId) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  await Notifier.messageConfirm('确认办结该入库单？办结后将生成库存记录。');
  try {
    loading.value = true;
    await sampleGarmentInboundApi.complete({
      id: props.inboundId,
      items: formData.value.items.map(item => ({
        lineId: item.itemId,
        locationRemark: item.locationRemark,
      })),
    });
    Notifier.messageSuccess('办结成功');
    emit('success');
    handleClose();
  } finally {
    loading.value = false;
  }
};

watch(visible, (v) => {
  if (v && props.lines.length > 0) {
    formData.value.items = props.lines.map(line => ({
      itemId: line.id!,
      color: line.color,
      size: line.size,
      qty: line.qty,
      composition: line.composition,
      locationRemark: '',
    }));
  }
});

defineExpose({ open });
</script>