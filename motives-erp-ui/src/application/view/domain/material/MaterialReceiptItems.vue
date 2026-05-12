<template>
  <app-panel :icon="Document" title="收料批次">
    <template #buttons>
      <el-button-group>
        <el-button v-if="isAnyEditing && canEditReceiveQty" :icon="MagicStick" type="warning" @click="fillReceiveQty">一键入库</el-button>
        <el-button v-if="isAnyEditing" :disabled="!canEditReceiveQty" :icon="Check" :loading="loading.isLoading" type="success" @click="handleSaveItems">保存</el-button>
        <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" @click="handleCancelEdit">取消</el-button>
        <el-button v-if="!isAnyEditing && canEditReceiveQty" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      </el-button-group>
    </template>

    <el-table :data="editableItems" row-key="item.id" border empty-text="暂无收料记录" show-overflow-tooltip native-scrollbar @row-dblclick="handleRowDblClick">
      <el-table-column label="合同行号" prop="item.purchaseOrderEntryId" width="80" align="center" />
      <el-table-column label="供应商品号" prop="item.material.supplierArticle" width="130" />
      <el-table-column label="品名" prop="item.material.invoiceName" min-width="140" />
      <el-table-column label="颜色" prop="item.material.color" width="80" />
      <el-table-column label="规格" prop="item.material.specification" width="100" />
      <el-table-column label="用途" width="80">
        <template #default="{ row }">
          {{ row.item.vasBomItem?.purpose || row.item.bulkMaterial?.purpose || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="大货订单" width="100">
        <template #default="{ row }">
          {{ row.item.bulkOrder?.no || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="客户PO" width="100">
        <template #default="{ row }">
          {{ row.item.bulkOrder?.po || '-' }}
        </template>
      </el-table-column>
      <el-table-column label="款式编号" prop="item.style.styleNo" width="80" />
      <el-table-column label="收料工厂" prop="item.receiveFactory.shortName" width="70" />
      <el-table-column label="采购需求量" prop="item.productionMaterialRequest.purchaseDemandQty" width="80" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="工厂已收量" prop="item.productionMaterialRequest.receivedQty" width="80" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column label="预计发料" width="100" align="right" class-name="editable-column">
        <template #default="{ row }">
          <div class="bg-sky-50 h-full flex items-center justify-end">
            <template v-if="row.isEditing && canEdit">
              <el-input v-model.number="row.item.dispatchQty" type="number" :precision="2" size="small" @change="markChanged(row)" />
            </template>
            <template v-else>
              {{ utils.formatter.number(row.item.dispatchQty ?? 0, { digits: 2 }) }}
            </template>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="实际入库" width="100" align="right" class-name="editable-column">
        <template #default="{ row }">
          <div class="bg-sky-50 h-full flex items-center justify-end">
            <template v-if="row.isEditing && canEditReceiveQty">
              <el-input v-model.number="row.item.receiveQty" type="number" :precision="2" size="small" @change="markChanged(row)" />
            </template>
            <template v-else>
              <span :class="getReceiveQtyDiffClass(row)">
                {{ utils.formatter.number(row.item.receiveQty ?? 0, { digits: 2 }) }}
              </span>
            </template>
          </div>
        </template>
      </el-table-column>
      <el-table-column :label="settlementLabel('结算数量')" prop="item.settledQty" width="110" align="right" :formatter="appGridFormatter.number(2)" />
      <el-table-column :label="settlementLabel('结算单价')" prop="item.settledUnitPrice" width="110" align="right" :formatter="appGridFormatter.money(currency, 2)" />
      <el-table-column :label="settlementLabel('结算金额')" prop="item.settledAmount" width="110" align="right" :formatter="appGridFormatter.money(currency, 2)" />
      <el-table-column label="出运状态" prop="item.shipmentStatus" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)"/>
      <el-table-column label="备注" min-width="150" class-name="editable-column">
        <template #default="{ row }">
          <div class="bg-sky-50 h-full flex items-center">
            <template v-if="row.isEditing && canEdit">
              <el-input v-model="row.item.remark" maxlength="500" placeholder="备注" @change="markChanged(row)" />
            </template>
            <template v-else>{{ row.item.remark || '' }}</template>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right" align="center">
        <template #default="{ row }">
          <el-button :disabled="!canDeleteItem(row.item)" :icon="Delete" :loading="loading.isLoading" size="small" type="danger" @click="handleDeleteItem(row.item)" />
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { computed, watch } from 'vue';
import { Back, Check, Delete, Document, Edit, MagicStick } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { MaterialBatchDto } from '@/application/model/dto/MaterialBatchDto';
import type { EditableItem } from '@/framework/util/useArrayEditor';
import { useArrayEditor } from '@/framework/util/useArrayEditor';
import { useLoading } from '@/framework/util/UseLoading';
import materialReceiptApi from '@/application/api/materialReceiptApi';
import MaterialReceiptService from '@/application/service/MaterialReceiptService';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import SysDictionary from '@/application/dictionary/SysDictionary';
import bizDictionary from '@/application/dictionary/BizDictionary';
import CompleteStatus from '@/application/model/enums/CompleteStatus';
import AppDictRender from '@/framework/component/AppDictRender.vue';

const props = defineProps<{
  receipt?: MaterialReceiptDto;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const loading = useLoading();

const canEdit = computed(() => props.receipt?.id && MaterialReceiptService.canEdit(props.receipt));

const canEditReceiveQty = computed(() => props.receipt?.id && MaterialReceiptService.canEditReceiveQty(props.receipt));

const currency = computed(() => props.receipt?.purchaseOrder?.currency || 'CNY');

const settlementLabel = (baseLabel: string) => {
  return props.receipt?.isSettled ? `（实际）${baseLabel}` : `（预计）${baseLabel}`;
};

const { markChanged, restore, getChangedItems, merge, initial, editableItems, isAnyChange, startEditAll, startEdit, isAnyEditing } = useArrayEditor<MaterialBatchDto>(props.receipt?.items || []);

watch(
  () => props.receipt?.items,
  items => {
    initial(items || []);
  },
  { deep: true },
);

const canDeleteItem = (item: MaterialBatchDto) => {
  return canEdit.value && item.id;
};

const handleRowDblClick = (row: EditableItem<MaterialBatchDto>) => {
  if (canEditReceiveQty.value && !row.isEditing) {
    startEdit(row);
  }
};

const handleSaveItems = async () => {
  if (!canEditReceiveQty.value || !props.receipt?.id) return;
  const { changed } = getChangedItems();
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改');
    return;
  }
  try {
    loading.startLoading();
    await materialReceiptApi.updateBatches({ receiptId: props.receipt.id, items: changed });
    merge();
    Notifier.messageSuccess('保存成功');
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleCancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您有未保存的修改，确认要取消吗？');
  }
  restore();
};

const handleDeleteItem = async (item: MaterialBatchDto) => {
  if (!item.id || !props.receipt?.id) return;
  await Notifier.messageConfirm('确认删除该收料单条目吗？');
  try {
    loading.startLoading();
    await materialReceiptApi.removeBatch(props.receipt.id, item.id);
    Notifier.messageSuccess('删除成功');
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const fillReceiveQty = () => {
  editableItems.forEach(row => {
    if (!row.isDeleted && row.isEditing) {
      row.item.receiveQty = row.item.dispatchQty ?? 0;
      markChanged(row);
    }
  });
  Notifier.messageSuccess('已填充入库数量');
};

const getReceiveQtyDiffClass = (row: EditableItem<MaterialBatchDto>) => {
  const receiveQty = row.item.receiveQty ?? 0;
  const dispatchQty = row.item.dispatchQty ?? 0;
  if (receiveQty < dispatchQty) return 'text-red-600 font-semibold';
  if (receiveQty > dispatchQty) return 'text-green-600 font-semibold';
  return '';
};
</script>

<style scoped>
.editable-column {
  background-color: #f0f9ff;
}
</style>
