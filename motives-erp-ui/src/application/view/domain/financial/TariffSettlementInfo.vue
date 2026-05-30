<template>
  <app-panel :icon="Document" title="结算信息">
    <template #buttons>
      <el-button-group>
        <el-button v-if="!isEditing" :disabled="!canEdit" :icon="Edit" :loading="saving" type="primary" @click="startEdit">编辑</el-button>
        <el-button v-if="isEditing" :disabled="!canEdit" :icon="Check" :loading="saving" type="success" @click="handleSave">保存</el-button>
        <el-button v-if="isEditing" :disabled="!canEdit" :icon="Back" :loading="saving" type="primary" @click="cancelEdit">取消</el-button>
      </el-button-group>
    </template>
    <el-form ref="formRef" :disabled="!isEditing" :model="form" class="pt-3 pr-6 grid grid-cols-3" label-width="7em">
      <el-form-item label="客户">
        <span>{{ settlement?.customerShortName ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="币种">
        <span>{{ BizDictionary.Currency.findLabel(settlement?.currency ?? '') }}</span>
      </el-form-item>
      <el-form-item label="往来账户">
        <span>{{ settlement?.companyShortName ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="收款货代">
        <span>{{ settlement?.payeeShortName ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="结算人" prop="settler">
        <el-input v-model.trim="form.settler" clearable maxlength="30" placeholder="请输入结算人" />
      </el-form-item>
      <el-form-item label="结算日期" prop="settlementDate">
        <el-date-picker v-model="form.settlementDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="请选择结算日期" />
      </el-form-item>
      <el-form-item label="创建人">
        <span>{{ settlement?.creator ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="申请部门">
        <span>{{ settlement?.department ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="付款单编号">
        <span>{{ settlement?.paymentRequestNo ?? '-' }}</span>
      </el-form-item>
      <el-form-item label="付款状态">
        <app-tag v-if="settlement?.isPaid" type="success" text>已付款</app-tag>
        <app-tag v-else type="warning" text>未付款</app-tag>
      </el-form-item>
      <el-form-item label="备注" prop="remark" class="col-span-3">
        <el-input v-model.trim="form.remark" :rows="2" clearable maxlength="500" placeholder="请输入备注" type="textarea" />
      </el-form-item>
    </el-form>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch, useTemplateRef } from 'vue';
import { Back, Check, Document, Edit } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppTag from '@/framework/component/AppTag.vue';
import BizDictionary from '@/application/dictionary/BizDictionary';
import tariffSettlementApi from '@/application/api/tariffSettlementApi';
import Notifier from '@/framework/util/Notifier';
import type { TariffSettlementDto } from '@/application/model/dto/TariffSettlementDto';

const props = withDefaults(
  defineProps<{
    settlement?: TariffSettlementDto;
    canEdit?: boolean;
  }>(),
  {
    settlement: undefined,
    canEdit: false,
  },
);

const emits = defineEmits<{ (e: 'changed'): void }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const isEditing = ref(false);
const saving = ref(false);

const buildFormFromProps = () => {
  const s = props.settlement;
  return {
    settler: s?.settler ?? '',
    settlementDate: s?.settlementDate,
    remark: s?.remark ?? '',
  };
};

const form = ref(buildFormFromProps());
const originalForm = ref({ ...form.value });
const didAutoStartEdit = ref(false);

watch(
  () => props.settlement,
  s => {
    form.value = buildFormFromProps();
    originalForm.value = { ...form.value };

    const isCreate = !s?.settler && !s?.settlementDate && !s?.remark;
    if (!didAutoStartEdit.value && isCreate && props.canEdit) {
      isEditing.value = true;
      didAutoStartEdit.value = true;
    }
  },
  { immediate: true },
);

const startEdit = () => {
  originalForm.value = { ...form.value };
  isEditing.value = true;
};

const cancelEdit = () => {
  form.value = { ...originalForm.value };
  isEditing.value = false;
  formRef.value?.clearValidate();
};

const handleSave = async () => {
  const settlementId = props.settlement?.id;
  if (!settlementId) return;
  try {
    saving.value = true;
    await tariffSettlementApi.save({
      id: settlementId,
      settler: form.value.settler,
      settlementDate: form.value.settlementDate,
      remark: form.value.remark,
    } as TariffSettlementDto);
    Notifier.messageSuccess('结算信息已保存');
    isEditing.value = false;
    emits('changed');
  } finally {
    saving.value = false;
  }
};
</script>