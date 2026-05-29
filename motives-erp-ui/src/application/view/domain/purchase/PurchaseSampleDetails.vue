<template>
  <app-panel :icon="List" title="样料明细">
    <template #buttons>
      <el-button-group>
        <el-button v-if="canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd()">添加明细</el-button>
        <el-button v-if="isAnyEditing" :disabled="!canEdit" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存全部</el-button>
        <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消修改</el-button>
      </el-button-group>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border cell-class-name="rich-cell" empty-text="暂无样料明细" size="small" @row-dblclick="(row: EditableItem<PurchaseSampleDetailDto>) => handleStartEdit(row)">
      <el-table-column v-slot="{ row }" label="开发需求" min-width="150">
        <rich-cell-editor v-model="row.item.devRequirement" :is-editing="row.isEditing && canEdit" :required="true" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="款号/品号" min-width="100">
        <rich-cell-editor v-model="row.item.styleNo" :is-editing="row.isEditing && canEdit" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="颜色" min-width="80">
        <rich-cell-editor v-model="row.item.color" :is-editing="row.isEditing && canEdit" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样衣件数" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.samplePieceCount" :is-editing="row.isEditing && canEdit" :required="true" type="number" :precision="0" @change="handleQuantityCalculation(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样品单耗" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.sampleConsumption" :is-editing="row.isEditing && canEdit" :required="true" type="number" :precision="4" @change="handleQuantityCalculation(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="单耗单位" min-width="80">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.consumptionUnit" :dictionary="BizDictionary.MaterialUnit" placeholder="选择单位" @change="markChanged(row)" />
        <app-dict-render v-if="!row.isEditing || !canEdit" :dictionary="BizDictionary.MaterialUnit" :value="row.item.consumptionUnit" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="需求数量" min-width="80" align="right">
        <span>{{ row.item.demandQuantity ?? '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="申请数量" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.applicationQuantity" :is-editing="row.isEditing && canEdit" :required="true" type="number" :precision="4" @change="handleFeeCalculation(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="交期" min-width="100">
        <el-date-picker v-if="row.isEditing && canEdit" v-model="row.item.deliveryDate" type="date" value-format="YYYY-MM-DD" placeholder="选择交期" style="width: 100%" @change="markChanged(row)" />
        <span v-if="!row.isEditing || !canEdit">{{ row.item.deliveryDate ?? '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="结算方式" min-width="100">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.settlementMethod" :dictionary="SysDictionary.SettlementMethod" placeholder="选择结算方式" @change="markChanged(row)" />
        <app-dict-render v-if="!row.isEditing || !canEdit" :dictionary="SysDictionary.SettlementMethod" :value="row.item.settlementMethod" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="开票类型" min-width="100">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.invoiceType" :dictionary="SysDictionary.InvoiceType" placeholder="选择开票类型" @change="markChanged(row)" />
        <app-dict-render v-if="!row.isEditing || !canEdit" :dictionary="SysDictionary.InvoiceType" :value="row.item.invoiceType" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="物料品号" min-width="100">
        <rich-cell-editor v-model="row.item.materialNo" :is-editing="row.isEditing && canEdit" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="大货单价" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.bulkUnitPrice" :is-editing="row.isEditing && canEdit" type="number" :precision="4" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样品单价" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.sampleUnitPrice" :is-editing="row.isEditing && canEdit" type="number" :precision="4" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样品费" min-width="80" align="right">
        <span>{{ row.item.sampleFee ?? '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="小批量上机费" min-width="100" align="right">
        <rich-cell-editor v-model="row.item.smallBatchMachineFee" :is-editing="row.isEditing && canEdit" type="number" :precision="2" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="染色小缸费" min-width="100" align="right">
        <rich-cell-editor v-model="row.item.dyeingSmallVatFee" :is-editing="row.isEditing && canEdit" type="number" :precision="2" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="版费" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.patternFee" :is-editing="row.isEditing && canEdit" type="number" :precision="2" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="其它费用" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.otherFee" :is-editing="row.isEditing && canEdit" type="number" :precision="2" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="其它费用说明" min-width="120">
        <rich-cell-editor v-model="row.item.otherFeeDescription" :is-editing="row.isEditing && canEdit" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样品费总计" min-width="100" align="right">
        <span>{{ utils.formatter.money(row.item.sampleFeeTotal, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="减免金额" min-width="80" align="right">
        <rich-cell-editor v-model="row.item.savedAmount" :is-editing="row.isEditing && canEdit" type="number" :precision="2" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column v-slot="{ row }" label="样品费申请总额" min-width="120" align="right">
        <span>{{ utils.formatter.money(row.item.sampleFeeApplicationAmount, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column v-slot="{ row }" label="备注" min-width="150">
        <rich-cell-editor v-model="row.item.remark" :is-editing="row.isEditing && canEdit" @change="markChanged(row)" />
      </el-table-column>
      <el-table-column label="操作" width="60" fixed="right" align="center">
        <template #default="{ row }">
          <el-button :disabled="!canEdit" :icon="Delete" type="warning" @click="markDeleted(row)" />
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, List, Plus, Delete } from '@element-plus/icons-vue';
import type { PurchaseSampleDetailDto } from '@/application/model/dto/PurchaseSampleDetailDto';
import type { PurchaseSampleApplicationDto } from '@/application/model/dto/PurchaseSampleApplicationDto';
import purchaseSampleApplicationApi from '@/application/api/purchaseSampleApplicationApi';
import Notifier from '@/framework/util/Notifier';
import { useLoading } from '@/framework/util/UseLoading';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import utils from '@/framework/util/Utils';
import XEUtils from 'xe-utils/ctor';

const props = defineProps<{
  application?: PurchaseSampleApplicationDto;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const loading = useLoading();

const canEdit = computed(() => 
  props.application?.status === 'DRAFT' 
  || (props.application?.status === 'SUBMITTED' && props.application?.customerDesignated === false)
);

const { markChanged, markDeleted, startEdit, addItem, getChangedItems, merge, restore, initial, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<PurchaseSampleDetailDto>([]);

const load = async () => {
  initial(props.application?.details || []);
};

watch(() => props.application?.version, load, { immediate: true });

const handleStartEdit = (row: EditableItem<PurchaseSampleDetailDto>) => {
  if (!canEdit.value) return;
  startEdit(row);
};

const handleAdd = () => {
  addItem({
    devRequirement: '',
    styleNo: '',
    color: '',
    materialNo: '',
    remark: '',
  } as PurchaseSampleDetailDto);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对明细有更改未保存，确认取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  if (!props.application?.id) return;
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    // 1. 校验必填字段
    for (let index = 0; index < editableItems.length; index++) {
      const item = editableItems[index];
      if (!item.item.devRequirement) {
        Notifier.messageError(`第${index + 1}行开发需求不能为空`);
        return;
      }
      if (!item.item.samplePieceCount) {
        Notifier.messageError(`第${index + 1}行样衣件数不能为空`);
        return;
      }
      if (!item.item.sampleConsumption) {
        Notifier.messageError(`第${index + 1}行样品单耗不能为空`);
        return;
      }
      if (!item.item.applicationQuantity) {
        Notifier.messageError(`第${index + 1}行申请数量不能为空`);
        return;
      }
      
    }

    // 2. 删除已标记删除的明细
    if (deleted.length > 0) {
      const ids = deleted.map(item => item?.id).filter(id => id != null && id > 0);
      if (ids.length > 0) {
        await purchaseSampleApplicationApi.deleteDetails(props.application.id, ids as number[]);
      }
    }

    // 3. 保存修改的明细
    if (changed.length > 0) {
      const saved = await purchaseSampleApplicationApi.saveDetails(props.application.id, changed);
      XEUtils.merge(changed, saved);
    }

    emits('saved');
    merge();
    Notifier.messageSuccess('明细已保存');
  } catch (error) {
    Notifier.messageError((error as Error).message || '保存失败');
  } finally {
    loading.finishLoading();
  }
};

const handleQuantityCalculation = (row: EditableItem<PurchaseSampleDetailDto>) => {
  markChanged(row);
  // 公式：需求数量 = 样衣数量 × 样品单耗
  if (row.item.samplePieceCount && row.item.sampleConsumption) {
    row.item.demandQuantity = row.item.samplePieceCount * row.item.sampleConsumption;
    // 联动计算样品费
    if (row.item.sampleUnitPrice && row.item.applicationQuantity) {
      row.item.sampleFee = row.item.sampleUnitPrice * row.item.applicationQuantity;
    }
  }
};

const handleFeeCalculation = (row: EditableItem<PurchaseSampleDetailDto>) => {
  markChanged(row);
  // 公式：样品费 = 样品单价 × 申请数量
  if (row.item.sampleUnitPrice && row.item.applicationQuantity) {
    row.item.sampleFee = row.item.sampleUnitPrice * row.item.applicationQuantity;
  }
};

const getRowClass = ({ row }: { row: EditableItem<PurchaseSampleDetailDto> }) => {
  if (row.isDeleted) return 'text-gray-300 line-through';
  return '';
};

defineExpose({
  load
});
</script>