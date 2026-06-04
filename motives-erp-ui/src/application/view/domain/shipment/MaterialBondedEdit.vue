<template>
  <el-form :model="form" :rules="rules" label-width="8em" @submit.prevent>
    <div class="grid grid-cols-2 gap-4">
      <el-form-item label="电子手册" prop="emlHeadId">
        <sas-npts-eml-head-select-v2 v-model="form.emlHeadId" @select="handleEmlHeadSelect" />
      </el-form-item>
      <el-form-item label="手册项号" prop="emlImgNo">
        <el-input-number v-model="form.emlImgNo" :min="1" :precision="0" controls-position="right" />
      </el-form-item>
    </div>

    <div class="grid grid-cols-2 gap-4">
      <el-form-item label="保税数量" prop="bondedQty">
        <el-input-number v-model="form.bondedQty" :min="0" :precision="2" controls-position="right" @change="calculateBondedAmount" />
      </el-form-item>
      <el-form-item label="保税金额">
        <span class="text-primary font-semibold">{{ bondedAmountDisplay }}</span>
      </el-form-item>
    </div>

    <div class="flex justify-end gap-2 mt-4">
      <el-button @click="emits('cancel')">取消</el-button>
      <el-button :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </div>
  </el-form>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import type { MaterialBondedDto } from '@/application/model/dto/MaterialBondedDto';
import type { MaterialImportDto } from '@/application/model/dto/MaterialImportDto';
import SasNptsEmlHeadSelectV2 from '@/application/view/support/select/SasNptsEmlHeadSelectV2.vue';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto';

const props = defineProps<{
  dto: MaterialBondedDto | null;
  materialImport: MaterialImportDto | null;
}>();

const emits = defineEmits<{
  (e: 'save', dto: MaterialBondedDto): void;
  (e: 'cancel'): void;
}>();

const form = ref<MaterialBondedDto>({
  id: undefined,
  version: undefined,
  materialImportId: undefined,
  emlHeadId: undefined,
  emlImgNo: undefined,
  bondedQty: undefined,
  bondedAmount: undefined,
});

const saving = ref(false);

const rules = {
  emlHeadId: [{ required: true, message: '请选择电子手册', trigger: 'blur' }],
  emlImgNo: [{ required: true, message: '请输入手册项号', trigger: 'blur' }],
  bondedQty: [{ required: true, message: '请输入保税数量', trigger: 'blur' }],
};

// 公式：保税金额 = 报关单价 × 保税数量
const bondedAmount = computed(() => {
  if (!props.materialImport?.customsUnitPrice || !form.value.bondedQty) return undefined;
  return props.materialImport.customsUnitPrice * form.value.bondedQty;
});

const bondedAmountDisplay = computed(() => {
  return bondedAmount.value ? `${bondedAmount.value.toFixed(2)} CNY` : '-';
});

function calculateBondedAmount() {
  form.value.bondedAmount = bondedAmount.value;
}

function handleEmlHeadSelect(handbook: SasNptsEmlHeadDto | null) {
  // 可以在这里处理电子手册选择后的逻辑
}

async function handleSave() {
  calculateBondedAmount();
  emits('save', form.value);
}

onMounted(() => {
  if (props.dto) {
    form.value = { ...props.dto };
  }
});
</script>