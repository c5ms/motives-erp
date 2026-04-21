<template>
  <app-window v-model="visible" :height="height" :icon="List" :title="title" :width="width" @close="handleClose">
    <template #buttons>
      <el-button :disabled="resultItems.length === 0" :icon="Check" type="primary" @click="confirm">保存</el-button>
    </template>
    <div class="p-4 space-y-4">
      <div class="text-sm text-gray-500" style="color: red">提示：将纵向的值与横向的值进行排列组合，用"-"符号拼接后追加到订单明细的尺码字段中</div>
      <div class="grid grid-cols-2 gap-4">
        <div>
          <div class="mb-2 font-medium">纵向的值（每行一个）</div>
          <el-input v-model="verticalValues" :rows="10" placeholder="请输入纵向的值，每行一个" type="textarea" />
        </div>
        <div>
          <div class="mb-2 font-medium">横向的值（每行一个）</div>
          <el-input v-model="horizontalValues" :rows="10" placeholder="请输入横向的值，每行一个" type="textarea" />
        </div>
      </div>
      <div>
        <div class="mb-2 font-medium">结果列表（共{{ resultItems.length }}项）</div>
        <div class="border rounded overflow-auto max-h-96">
          <el-table :data="resultItems" border max-height="400">
            <el-table-column align="center" label="序号" type="index" width="60" />
            <el-table-column label="拼接结果" min-width="200" prop="size" />
          </el-table>
        </div>
      </div>
    </div>
  </app-window>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import { Check, List } from '@element-plus/icons-vue';
import AppWindow from '@/framework/component/AppWindow.vue';
import Notifier from '@/framework/util/Notifier.ts';

const visible = defineModel<boolean>({ default: false });

interface Props {
  title?: string;
  width?: string;
  height?: string;
}

const props = withDefaults(defineProps<Props>(), {
  title: '笛卡尔积生成',
  width: '70%',
  height: '70%',
});

const emits = defineEmits<{
  confirm: [items: string[]];
}>();

const verticalValues = ref('');
const horizontalValues = ref('');

const verticalList = computed(() => {
  return verticalValues.value
    .split('\n')
    .map(s => s.trim())
    .filter(s => s.length > 0);
});

const horizontalList = computed(() => {
  return horizontalValues.value
    .split('\n')
    .map(s => s.trim())
    .filter(s => s.length > 0);
});

const resultItems = computed<{ size: string }[]>(() => {
  const items: { size: string }[] = [];
  const vList = verticalList.value;
  const hList = horizontalList.value;

  for (const vertical of vList) {
    for (const horizontal of hList) {
      items.push({
        size: `${vertical}-${horizontal}`,
      });
    }
  }

  return items;
});

const confirm = () => {
  if (resultItems.value.length === 0) {
    Notifier.messageWarning('请至少输入一组纵向和横向的值');
    return;
  }

  if (verticalList.value.length === 0 || horizontalList.value.length === 0) {
    Notifier.messageWarning('请至少输入一组纵向和横向的值');
    return;
  }

  const sizes = resultItems.value.map(item => item.size);
  emits('confirm', sizes);
  visible.value = false;
  verticalValues.value = '';
  horizontalValues.value = '';
};

const handleClose = () => {
  visible.value = false;
};

watch(
  () => visible.value,
  newVal => {
    if (!newVal) {
      verticalValues.value = '';
      horizontalValues.value = '';
    }
  },
);
</script>
