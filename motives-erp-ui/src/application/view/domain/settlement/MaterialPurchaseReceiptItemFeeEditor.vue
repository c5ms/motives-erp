<template>
  <el-dialog
    v-model="visible"
    :close-on-click-modal="false"
    :title="dialogTitle"
    width="800px"
    @close="handleClose"
  >
    <el-table
      :data="editableItems"
      :row-class-name="getRowClass"
      border
      empty-text="暂无扣补款"
      show-overflow-tooltip
      size="small"
    >
      <el-table-column v-slot="{ row }" label="费用类型" min-width="140" prop="item.feeType">
        <rich-cell-editor
          v-model="row.item.feeType"
          :is-editing="row.isEditing"
          type="select"
          :options="feeTypeOptions"
          @change="() => markChanged(row)"
        >
          <template #display>
            <app-dict-render :dictionary="BizDictionary.FeeType" :value="row.item.feeType" text/>
          </template>
        </rich-cell-editor>
      </el-table-column>
      <el-table-column v-slot="{ row }" align="right" label="金额" prop="item.amount" width="120">
        <rich-cell-editor
          v-model="row.item.amount"
          :is-editing="row.isEditing"
          :precision="2"
          type="number"
          @change="() => markChanged(row)"
        >
          <template #display>
            {{ utils.formatter.money(row.item.amount, { currency: currency }) }}
          </template>
        </rich-cell-editor>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注" min-width="160" prop="item.remark">
        <rich-cell-editor
          v-model="row.item.remark"
          :is-editing="row.isEditing"
          type="text"
          @change="() => markChanged(row)"
        />
      </el-table-column>
      <el-table-column v-slot="{ row, $index }" align="center" fixed="right" label="操作" width="140">
        <app-array-editor-state :item="row"/>
        <el-button-group>
          <el-button :disabled="row.isEditing" :icon="Edit" size="small" type="primary" @click="startEdit(row)"/>
          <el-button :disabled="row.isEditing" :icon="CopyDocument" size="small" type="primary" @click="copyOne($index, row.item)"/>
          <el-button :icon="Delete" size="small" type="warning" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>

    <div class="flex justify-between items-center p-2 bg-gray-50 border border-t-0 border-gray-200 mt-2">
      <el-button :icon="Plus" size="small" type="primary" @click="addNew">添加</el-button>
      <span class="text-red-600 font-bold">合计：{{ utils.formatter.money(feeSummary, { currency: currency }) }}</span>
    </div>

    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button :loading="saving" type="primary" @click="handleSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, ref, toRefs, watch } from "vue";
import { CopyDocument, Delete, Edit, Plus } from "@element-plus/icons-vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import BizDictionary from "@/application/dictionary/BizDictionary";
import utils from "@/framework/util/Utils";
import materialPurchaseSettlementApi from "@/application/api/materialPurchaseSettlementApi";
import Notifier from "@/framework/util/Notifier";
import { EditableItem, useArrayEditor } from "@/framework/util/useArrayEditor";
import type { MaterialPurchaseReceiptItemDto } from "@/application/model/dto/MaterialPurchaseReceiptItemDto";
import type { MaterialPurchaseSettlementFeeDto } from "@/application/model/dto/MaterialPurchaseSettlementFeeDto";
import XEUtils from "xe-utils/ctor";

const props = defineProps<{
  modelValue: boolean;
  item?: MaterialPurchaseReceiptItemDto;
  settlementId: number;
  currency?: string;
}>();

const emits = defineEmits<{
  (e: "update:modelValue", value: boolean): void;
  (e: "saved"): void;
}>();

const { currency } = toRefs(props);
const saving = ref(false);

const {
  markChanged,
  markDeleted,
  startEdit,
  addItem,
  insertItem,
  initial,
  editableItems,
  isAnyChange,
} = useArrayEditor<MaterialPurchaseSettlementFeeDto>([]);

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emits("update:modelValue", value),
});

const dialogTitle = computed(() => {
  const materialName = props.item?.material?.invoiceName || "物料";
  return `扣补款 - ${materialName}`;
});

const feeTypeOptions = computed(() => [
  { label: "请选择", value: "" },
  ...BizDictionary.FeeType.entries.map(e => ({ label: e.label, value: e.code })),
]);

const feeSummary = computed(() => {
  return editableItems
    .filter(r => !r.isDeleted)
    .reduce((sum, r) => sum + (r.item.amount ?? 0), 0);
});

watch(
  () => props.item,
  (item) => {
    if (item && props.modelValue) {
      initial(item.fees ?? []);
    }
  },
  { immediate: true, deep: true }
);

watch(
  () => props.modelValue,
  (val) => {
    if (val && props.item) {
      initial(props.item.fees ?? []);
    }
  }
);

const getRowClass = ({ row }: { row: EditableItem<MaterialPurchaseSettlementFeeDto> }) => {
  return row.isDeleted ? "text-gray-300 line-through" : "";
};

const addNew = () => {
  addItem({ feeType: "", amount: 0, remark: "" });
};

const copyOne = (idx: number, from: MaterialPurchaseSettlementFeeDto) => {
  const cloned = XEUtils.clone(from, true) as MaterialPurchaseSettlementFeeDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleClose = () => {
  visible.value = false;
};

const handleSave = async () => {
  if (!props.item?.id || !props.settlementId) return;

  for (let i = 0; i < editableItems.length; i++) {
    const row = editableItems[i];
    if (row.isDeleted) continue;
    if (!row.item.feeType?.trim()) {
      Notifier.messageWarning(`第 ${i + 1} 行：请选择费用类型`);
      return;
    }
  }

  const fees = editableItems
    .filter(r => !r.isDeleted)
    .map(r => r.item);

  try {
    saving.value = true;
    await materialPurchaseSettlementApi.updateItemFees(props.settlementId, props.item.id, fees);
    Notifier.messageSuccess("扣补款已保存");
    visible.value = false;
    emits("saved");
  } finally {
    saving.value = false;
  }
};
</script>