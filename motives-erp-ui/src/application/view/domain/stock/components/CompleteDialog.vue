<template>
  <el-dialog v-model="visible" title="办结入库单" width="800px">
    <el-table :data="items" border>
      <el-table-column label="款号" width="150">
        <template #default="{ row }">
          {{ row.style?.styleNo || '-' }}
        </template>
      </el-table-column>
      
      <el-table-column label="颜色" prop="color" width="100" />
      <el-table-column label="尺码" prop="size" width="100" />
      <el-table-column label="数量" prop="qty" width="80" align="center" />
      
      <el-table-column label="存放位置说明">
        <template #default="{ row, $index }">
          <el-input 
            v-model="commands[$index].locationRemark"
            placeholder="请输入存放位置说明"
            maxlength="500"
          />
        </template>
      </el-table-column>
    </el-table>
    
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" @click="handleComplete">确认办结</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import sampleGarmentInboundApi from '@/application/api/sampleGarmentInboundApi';
import type { SampleGarmentInboundItemDto } from '@/application/model/dto/SampleGarmentInboundItemDto';
import type { CompleteItemCommand } from '@/application/model/command/CompleteItemCommand';
import Notifier from '@/framework/util/Notifier';

const props = defineProps<{
  modelValue: boolean;
  inboundId?: number;
  items: SampleGarmentInboundItemDto[];
}>();

const emit = defineEmits<{
  'update:modelValue': [value: boolean];
  'success': [];
}>();

const visible = ref(props.modelValue);
const commands = ref<CompleteItemCommand[]>([]);

watch(() => props.modelValue, (val) => {
  visible.value = val;
  if (val && props.items) {
    commands.value = props.items.map(item => ({
      itemId: item.id || 0,
      locationRemark: item.locationRemark || '',
    }));
  }
});

watch(visible, (val) => {
  emit('update:modelValue', val);
});

const handleComplete = async () => {
  if (!props.inboundId) {
    Notifier.messageError('入库单ID不存在');
    return;
  }
  try {
    await sampleGarmentInboundApi.complete(props.inboundId, commands.value);
    Notifier.notifySuccess('办结成功');
    emit('success');
    visible.value = false;
  } catch (error) {
    Notifier.messageError((error as Error).message || '办结失败');
  }
};
</script>