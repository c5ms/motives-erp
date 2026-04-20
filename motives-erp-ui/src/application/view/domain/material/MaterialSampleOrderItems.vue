<template>
  <app-panel :icon="Tickets" title="开发明细">
    <template #buttons>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="primary" @click="saveAll">保存</el-button>
      <el-button v-if="!isAnyEditing && (canHandle || canEdit)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit">取消</el-button>
      <el-button v-if="MaterialDevOrderService.canEdit(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="addNew">添加</el-button>
    </template>
    <el-table :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无开发明细" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="需求" prop="item.devRequirement" min-width="130" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.devRequirement" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="品号" prop="item.materialCode" width="130" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.materialCode" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="颜色" prop="item.color" width="80" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.color" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="样衣件数" prop="item.sampleQty" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.sampleQty" :is-editing="row.isEditing && canEdit" :precision="0" type="number" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="打样单耗" prop="item.unitConsumption" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.unitConsumption" :is-editing="row.isEditing && canEdit" type="number" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="使用单位" prop="item.useUnit" width="70" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.useUnit" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="需求数量" prop="item.demandQty" align="right" width="90" v-slot="{ row }">
        <span>{{ computedDemandQty(row.item) ?? '-' }}</span>
      </el-table-column>
      <el-table-column label="申请数量" prop="item.applyQty" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.applyQty" :is-editing="row.isEditing && canEdit" type="number" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="样品类别" prop="item.sampleCategory" width="90" v-slot="{ row }">
        <rich-cell-editor v-model="row.item.sampleCategory" :is-editing="row.isEditing && canEdit" @change="() => onItemChanged(row)" />
      </el-table-column>
      <el-table-column label="供应商" prop="item.supplier" width="130" v-slot="{ row }">
        <supplier-select-v2 v-if="row.isEditing && canHandle" v-model="row.item.supplierId" class="w-full" @select="s => onSupplierSelect(row, s)" />
        <span v-else>{{ row.item.supplier?.shortName || '-' }}</span>
      </el-table-column>
      <el-table-column label="交期" prop="item.deliveryDate" width="100" v-slot="{ row }">
        <el-date-picker v-if="row.isEditing && canHandle" v-model="row.item.deliveryDate" value-format="YYYY-MM-DD" placeholder="交期" size="small" type="date" @change="() => onItemChanged(row)" />
        <span v-else>{{ row.item.deliveryDate ? Utils.formatter.date(row.item.deliveryDate, SystemConsts.format_date) : '-' }}</span>
      </el-table-column>
      <el-table-column label="结算方式" prop="item.settlementMethod" width="90" v-slot="{ row }">
        <app-dict-select v-if="row.isEditing && canHandle" v-model="row.item.settlementMethod" :dictionary="SysDictionary.SettlementMethod" clearable placeholder="结算方式" size="small" @change="() => onItemChanged(row)" />
        <app-dict-render v-else :dictionary="SysDictionary.SettlementMethod" :value="row.item.settlementMethod" />
      </el-table-column>
      <el-table-column label="开票类型" prop="item.invoiceType" width="100" v-slot="{ row }">
        <app-dict-select v-if="row.isEditing && canHandle" v-model="row.item.invoiceType" :dictionary="SysDictionary.InvoiceType" clearable placeholder="开票类型" size="small" @change="() => onItemChanged(row)" />
        <app-dict-render v-else :dictionary="SysDictionary.InvoiceType" :value="row.item.invoiceType" />
      </el-table-column>
      <el-table-column label="币种" prop="item.currency" width="70" v-slot="{ row }">
        <app-dict-select v-if="row.isEditing && canHandle" v-model="row.item.currency" :dictionary="BizDictionary.Currency" clearable placeholder="币种" size="small" @change="() => onItemChanged(row)" />
        <app-dict-render v-else :dictionary="BizDictionary.Currency" :value="row.item.currency" />
      </el-table-column>
      <el-table-column label="大货单价" prop="item.bulkUnitPrice" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.bulkUnitPrice" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.bulkUnitPrice, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="样品单价" prop="item.sampleUnitPrice" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.sampleUnitPrice" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.sampleUnitPrice, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="样品费" prop="item.sampleFee" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.sampleFee" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.sampleFee, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="上机费" prop="item.pilotRunFee" align="right" width="80" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.pilotRunFee" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.pilotRunFee, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="版费" prop="item.plateFee" align="right" width="80" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.plateFee" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.plateFee, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="其他费用" prop="item.otherFee" align="right" width="80" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.otherFee" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.otherFee, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="样品费总计" prop="item.sampleFeeTotal" align="right" width="100" v-slot="{ row }">
        <span>{{ Utils.formatter.money(row.item.sampleFeeTotal, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="节省金额" prop="item.savedAmount" align="right" width="90" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.savedAmount" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.savedAmount, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="样品费申请额" prop="item.sampleFeeApplyAmount" align="right" width="110" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.sampleFeeApplyAmount" type="number" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ Utils.formatter.money(row.item.sampleFeeApplyAmount, { currency: row.item.currency }) }}</span>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="100" v-slot="{ row }">
        <rich-cell-editor v-if="row.isEditing && canHandle" v-model="row.item.remark" :is-editing="true" @change="() => onItemChanged(row)" />
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column align="center" fixed="right" label="操作" width="140" v-slot="{ row }">
        <app-array-editor-state :item="row" />
        <el-button-group>
          <el-button :disabled="row.isEditing || !MaterialDevOrderService.canHandle(props.order)" :icon="Edit" type="primary" @click="startEdit(row)" />
          <el-button :disabled="!MaterialDevOrderService.canEdit(order)" :icon="CopyDocument" type="primary" @click="copyOne(row)" />
          <el-button :disabled="!MaterialDevOrderService.canEdit(order)" :icon="Delete" type="warning" @click="markDeleted(row)" />
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed } from 'vue';
import { Back, Check, CopyDocument, Delete, Edit, Plus, Tickets } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import materialSampleApi from '@/application/api/materialSampleApi.ts';
import type { MaterialSampleOrderDto } from '@/application/model/dto/MaterialSampleOrderDto';
import type { MaterialDevRequirementDto } from '@/application/model/dto/MaterialDevRequirementDto';
import Notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { EditableItem, useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import XEUtils from 'xe-utils/ctor';
import MaterialDevOrderService from '@/application/service/MaterialSampleOrderService.ts';
import AppArrayEditorState from '@/framework/component/AppArrayEditorState.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import Utils from '@/framework/util/Utils.ts';
import type { SupplierDto } from '@/application/model/dto/SupplierDto';

const props = defineProps<{
  order: MaterialSampleOrderDto;
}>();

const loading = useLoading();
const emits = defineEmits(['saved']);

const itemList = computed(() => props.order?.items ?? []);

const canEdit = computed(() => MaterialDevOrderService.canEdit(props.order));
const canHandle = computed(() => MaterialDevOrderService.canHandle(props.order));

const { markChanged, markDeleted, startEdit, startEditAll, addItem, insertItem, getChangedItems, merge, restore, editableItems, isAnyEditing, isAnyChange } = useArrayEditor<MaterialDevRequirementDto>(itemList);

function computedDemandQty(item: MaterialDevRequirementDto): number | undefined {
  const u = item.unitConsumption;
  const q = item.sampleQty;
  if (u != null && q != null) return Number(u) * Number(q);
  return item.demandQty;
}

const onItemChanged = (row: EditableItem<MaterialDevRequirementDto>) => {
  markChanged(row);
};

const onSupplierSelect = (row: EditableItem<MaterialDevRequirementDto>, supplier: SupplierDto | null) => {
  if (supplier) {
    row.item.supplier = { id: supplier.id, shortName: supplier.shortName, name: supplier.name };
  } else {
    row.item.supplier = undefined;
  }
  markChanged(row);
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对明细有更改未保存，确认要取消编辑吗？');
  }
  restore();
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const { deleted, changed } = getChangedItems();

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await materialSampleApi.deleteItems(props.order.id!, ids);
    }

    if (changed.length > 0) {
      const savedItems = await materialSampleApi.saveItems(props.order.id!, changed);
      XEUtils.merge(changed!, savedItems);
    }

    emits('saved');
    merge();
    Notifier.messageSuccess('明细已保存');
  } catch (e) {
    Notifier.messageError('保存失败: ' + (e as Error).message);
  } finally {
    loading.finishLoading();
  }
};

const addNew = () => {
  addItem({} as MaterialDevRequirementDto);
};

const copyOne = (row: EditableItem<MaterialDevRequirementDto>) => {
  const idx = editableItems.indexOf(row);
  const cloned = XEUtils.clone(row.item, true) as MaterialDevRequirementDto;
  delete cloned.id;
  insertItem(idx + 1, cloned);
};

const handleRowDblClick = (row: EditableItem<MaterialDevRequirementDto>) => {
  if (MaterialDevOrderService.canHandle(props.order) || (MaterialDevOrderService.canEdit(props.order) && !row.isEditing)) {
    startEdit(row);
  }
};

const getRowClass = ({ row }: { row: EditableItem<MaterialDevRequirementDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};
</script>
