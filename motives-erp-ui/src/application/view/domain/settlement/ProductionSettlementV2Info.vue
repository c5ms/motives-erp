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
      <el-form-item label="结算人" prop="settler">
        <el-input
          v-model.trim="form.settler"
          clearable
          maxlength="30"
          placeholder="请输入结算人"
        />
      </el-form-item>
      <el-form-item label="结算日期" prop="settlementDate">
        <el-date-picker
          v-model="form.settlementDate"
          type="date"
          value-format="YYYY-MM-DD"
          format="YYYY-MM-DD"
          placeholder="请选择结算日期"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark" class="col-span-3">
        <el-input
          v-model.trim="form.remark"
          clearable
          maxlength="500"
          placeholder="请输入备注"
        />
      </el-form-item>
      <el-form-item label="开票备注" prop="invoiceRemark" class="col-span-3">
        <el-input
          v-model.trim="form.invoiceRemark"
          clearable
          maxlength="500"
          placeholder="请输入开票备注（用于生成开票通知单）"
        />
      </el-form-item>
    </el-form>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch, withDefaults, useTemplateRef } from "vue";
import { Back, Check, Document, Edit } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import AppPanel from "@/framework/component/AppPanel.vue";
import productionSettlementV2Api from "@/application/api/productionSettlementV2Api";
import Notifier from "@/framework/util/Notifier";
import type { ProductionSettlementV2Dto } from "@/application/model/dto/ProductionSettlementV2Dto";
import { get } from "@vueuse/core";
import dayjs from "dayjs";

const props = withDefaults(defineProps<{
  settlement?: ProductionSettlementV2Dto;
  canEdit: boolean;
}>(), {
  settlement: undefined,
});

const emits = defineEmits<{ (e: "changed"): void }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const isEditing = ref(false);
const saving = ref(false);

const buildFormFromProps = () => {
  const s = props.settlement;
  const isCreate = !s?.settler && !s?.settlementDate && !s?.remark;
  return {
    settler: s?.settler ?? "",
    settlementDate: isCreate ? (s?.settlementDate || dayjs().format("YYYY-MM-DD")) : s?.settlementDate ?? "",
    remark: s?.remark ?? "",
    invoiceRemark: s?.invoiceRemark ?? "",
  };
};

const form = ref(buildFormFromProps());
const originalForm = ref({ ...form.value });
const didAutoStartEdit = ref(false);

watch(
  () => props.settlement,
  (s) => {
    form.value = buildFormFromProps();
    originalForm.value = { ...form.value };

    const isCreate = !s?.settler && !s?.settlementDate && !s?.remark;
    if (!didAutoStartEdit.value && isCreate && props.canEdit) {
      isEditing.value = true;
      didAutoStartEdit.value = true;
    }
  },
  { immediate: true }
);

const startEdit = () => {
  originalForm.value = { ...form.value };
  isEditing.value = true;
};

const cancelEdit = () => {
  form.value = { ...originalForm.value };
  isEditing.value = false;
  get(formRef)?.clearValidate();
};

const handleSave = async () => {
  const settlementId = props.settlement?.id;
  if (!settlementId) return;
  try {
    saving.value = true;
    await productionSettlementV2Api.save({
      id: settlementId,
      settler: form.value.settler,
      settlementDate: form.value.settlementDate,
      remark: form.value.remark,
      invoiceRemark: form.value.invoiceRemark,
    } as ProductionSettlementV2Dto);
    Notifier.messageSuccess("结算信息已保存");
    isEditing.value = false;
    emits("changed");
  } finally {
    saving.value = false;
  }
};
</script>