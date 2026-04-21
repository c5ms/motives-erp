<template>
  <app-panel :icon="Document" title="收料批次">
    <template #buttons>
      <el-button-group>
        <el-button v-if="isAnyEditing && canEdit" :icon="MagicStick" type="warning" @click="fillReceiveQty">一键入库</el-button>
        <el-button v-if="isAnyEditing" :disabled="!canEdit" :icon="Check" :loading="loading.isLoading" type="success" @click="handleSaveItems">保存</el-button>
        <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" @click="handleCancelEdit">取消</el-button>
        <el-button v-if="!isAnyEditing && canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll">编辑</el-button>
      </el-button-group>
    </template>

    <el-table :data="editableItems" row-key="item.id" border empty-text="暂无收料记录" show-overflow-tooltip native-scrollbar @row-dblclick="handleRowDblClick">
      <el-table-column label="合同行号" prop="item.contractEntryId" width="80" align="center" />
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
      <el-table-column label="本次发料量" width="100" align="right" class-name="editable-column">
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
      <el-table-column label="本次入库量" width="100" align="right" class-name="editable-column">
        <template #default="{ row }">
          <div class="bg-sky-50 h-full flex items-center justify-end">
            <template v-if="row.isEditing && canEdit">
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
      <el-table-column label="出运状态" width="70" align="center" :formatter="appGridFormatter.yesOrNo('已出运', '未出运')" />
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
import type { MaterialPurchaseReceiptDto } from '@/application/model/dto/MaterialPurchaseReceiptDto';
import type { MaterialPurchaseReceiptItemDto } from '@/application/model/dto/MaterialPurchaseReceiptItemDto';
import type { EditableItem } from '@/framework/util/useArrayEditor';
import { useArrayEditor } from '@/framework/util/useArrayEditor';
import { useLoading } from '@/framework/util/UseLoading';
import materialPurchaseReceiptApi from '@/application/api/materialPurchaseReceiptApi';
import MaterialPurchaseReceiptService from '@/application/service/MaterialPurchaseReceiptService';
import Notifier from '@/framework/util/Notifier';
import utils from '@/framework/util/Utils';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import bizDictionary from '@/application/dictionary/BizDictionary';

const props = defineProps<{
  receipt?: MaterialPurchaseReceiptDto;
}>();

const emits = defineEmits<{
  saved: [];
}>();

const loading = useLoading();

const canEdit = computed(() => props.receipt?.id && MaterialPurchaseReceiptService.canEdit(props.receipt));

const currency = computed(() => props.receipt?.contract?.currency || 'CNY');

const settlementLabel = (baseLabel: string) => {
  return props.receipt?.isSettled ? `（实际）${baseLabel}` : `（预计）${baseLabel}`;
};

const { markChanged, restore, getChangedItems, merge, initial, editableItems, isAnyChange, startEditAll, startEdit, isAnyEditing } = useArrayEditor<MaterialPurchaseReceiptItemDto>(props.receipt?.items || []);

watch(
  () => props.receipt?.items,
  items => {
    initial(items || []);
  },
  { deep: true },
);

const canDeleteItem = (item: MaterialPurchaseReceiptItemDto) => {
  return canEdit.value && item.id;
};

const handleRowDblClick = (row: EditableItem<MaterialPurchaseReceiptItemDto>) => {
  if (canEdit.value && !row.isEditing) {
    startEdit(row);
  }
};

const handleSaveItems = async () => {
  if (!canEdit.value || !props.receipt?.id) return;
  const { changed } = getChangedItems();
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改');
    return;
  }
  try {
    loading.startLoading();
    await materialPurchaseReceiptApi.updateItems(props.receipt.id, changed);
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

const handleDeleteItem = async (item: MaterialPurchaseReceiptItemDto) => {
  if (!item.id || !props.receipt?.id) return;
  await Notifier.messageConfirm('确认删除该收料单条目吗？');
  try {
    loading.startLoading();
    await materialPurchaseReceiptApi.removeItem(props.receipt.id, item.id);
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

const getReceiveQtyDiffClass = (row: EditableItem<MaterialPurchaseReceiptItemDto>) => {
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
