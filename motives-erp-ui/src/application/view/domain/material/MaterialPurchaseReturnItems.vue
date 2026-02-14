<template>
  <app-panel :icon="List">
    <template #title>
      <span>退料单条目</span>
    </template>
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="handleSaveItems" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && permissions.edit()">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="handleCancelEdit" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plan" @click="handleAddReceiptItems()" :disabled="!permissions.add()">添加退料条目</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无退料单条目" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column align="center" label="ID" prop="item.id" width="80"/>
      <el-table-column v-slot="{row}" label="业务" min-width="260">
        <bulk-order-cell v-if="row.item.bulkOrder" :bulk-order="row.item.bulkOrder" show-biz-type border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="物料" min-width="300">
        <material-cell v-if="row.item.material" :material="row.item.material" :columns="2" show-main border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="供应商" min-width="150">
        <supplier-cell v-if="row.item.supplier" :supplier="row.item.supplier" border/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="收料工厂" min-width="150">
        <factory-cell v-if="row.item.receiveFactory" :factory="row.item.receiveFactory" border/>
      </el-table-column>
      <el-table-column label="退料情况" v-slot="{row}" width="350">
        <div class="rich-cell-box">
          <div class="grid grid-cols-1 text-xs space-y-1">
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">收料</span>
              <span class="text-gray-800 ">{{ utils.formatter.number(row.item.receiveQty, {digits: 2}) }}{{ unitLabel(row.item.material?.purchaseUnit) }}</span>
            </div>
            <div class="flex items-center space-x-1">
              <span class="text-gray-500">可退</span>
              <span class="">{{ utils.formatter.number(getReturnableQty(row.item), {digits: 2}) }}{{ unitLabel(row.item.material?.purchaseUnit) }}</span>
            </div>
            <template v-if="row.isEditing && permissions.edit()">
              <div class="flex items-center justify-end ">
                <span class="text-gray-500">退料</span>
                <rich-cell-editor v-model="row.item.returnQty" type="number" :precision="2" :is-editing="true" @change="markChanged(row)"/>
                <span v-if="row.item.material?.baseUnit">{{ unitLabel(row.item.material.purchaseUnit) }}</span>
              </div>
            </template>
            <div v-else class="text-orange-600 font-semibold flex items-center space-x-1">
              <span class="text-gray-500">退料</span>
              <span>   {{ utils.formatter.number(row.item.returnQty, {digits: 2}) }}{{ row.item.material?.purchaseUnit ? ' ' + unitLabel(row.item.material.purchaseUnit) : '' }}</span>
            </div>
          </div>
        </div>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right" align="center" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !permissions.edit()"/>
          <el-button type="danger" :icon="Delete" @click="handleDeleteItem(row.item)" :loading="loading.isLoading" :disabled="!permissions.delete(row.item)">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showReceiptItemSelector" title="选择退料条目" width="1200px" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-table row-key="receiptItemId" border :data="returnableItems" show-overflow-tooltip empty-text="暂无可退料的收料条目">
        <el-table-column label="ID" prop="receiptItemId" width="80"/>
        <el-table-column label="订单" min-width="200"  v-slot="{row}">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
        </el-table-column>
        <el-table-column label="物料" min-width="260" v-slot="{row}">
            <material-cell v-if="row.material" :material="row.material" show-main border :columns="2"/>
        </el-table-column>
        <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
        <el-table-column label="收料工厂" min-width="120" v-slot="{row}">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" border/>
        </el-table-column>
        <el-table-column label="数量" width="160">
          <template #default="{row}">
            <div class="flex flex-col gap-1 text-sm">
              <div class="flex justify-between">
                <span class="text-gray-500">收料</span>
                <span>{{ utils.formatter.number(row.receiveQty, {digits: 2}) }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">可退</span>
                <span class="text-orange-600">{{ utils.formatter.number(getReturnableQty(row), {digits: 2}) }}</span>
              </div>
              <div class="flex items-center justify-between gap-2">
                <span class="text-gray-500">退料</span>
                <el-input type="number" v-model="row.returnQty" :min="0" :max="getReturnableQty(row)" :precision="2" size="small" controls-position="right"/>
              </div>
            </div>
          </template>
        </el-table-column>
      </el-table>
      <template #footer>
        <div class="flex justify-between items-center">
          <span class="text-gray-600">已选择 {{ selectedReturnableItems.length }} 个条目</span>
          <div class="flex gap-2">
            <el-button @click="showReceiptItemSelector = false">取消</el-button>
            <el-button type="primary" @click="handleConfirmReceiptItemSelect" :disabled="selectedReturnableItems.length === 0">确定 ({{ selectedReturnableItems.length }})</el-button>
          </div>
        </div>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plan} from "@icon-park/vue-next";
import type MaterialPurchaseReturnDto from "@/application/model/dto/MaterialPurchaseReturnDto.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import type MaterialPurchaseReturnItemDto from "@/application/model/dto/MaterialPurchaseReturnItemDto.ts";
import materialPurchaseReturnApi from "@/application/api/materialPurchaseReturnApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialPurchaseReturnStatus from "@/application/model/enums/MaterialPurchaseReturnStatus.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";

const unitLabel = (code?: string | null) => BizDictionary.MaterialUnit.findLabel(code) || code || '';

const getReturnableQty = (row: MaterialPurchaseReturnItemDto & { returnQty?: number }) => {
  const receive = row.receiveQty ?? 0;
  const returned = row.returnedQty ?? 0;
  return receive - returned;
};

const props = defineProps<{
  items: MaterialPurchaseReturnItemDto[];
  returnId?: number;
  returnData?: MaterialPurchaseReturnDto;
  receiptId?: number;
}>();

const permissions = {
  add() {
    return (props.returnData?.status === MaterialPurchaseReturnStatus.DRAFT.name || props.returnData?.status === MaterialPurchaseReturnStatus.CANCELED.name) && !!props.returnId && !!props.receiptId;
  },
  edit() {
    return props.returnData?.status === MaterialPurchaseReturnStatus.DRAFT.name || props.returnData?.status === MaterialPurchaseReturnStatus.CANCELED.name;
  },
  delete(item: MaterialPurchaseReturnItemDto) {
    return (props.returnData?.status === MaterialPurchaseReturnStatus.DRAFT.name || props.returnData?.status === MaterialPurchaseReturnStatus.CANCELED.name) && !!item.id;
  }
};

const {
  markChanged,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyChange,
  startEditAll,
  startEdit,
  isAnyEditing
} = useArrayEditor<MaterialPurchaseReturnItemDto>(props.items || []);

watch(() => props.items, (newItems) => {
  initial(JSON.parse(JSON.stringify(newItems || [])));
}, {deep: true});

const handleRowDblClick = (row: EditableItem<MaterialPurchaseReturnItemDto>) => {
  if (permissions.edit() && !row.isEditing) {
    startEdit(row);
  }
};

const handleSaveItems = async () => {
  if (!permissions.edit()) {
    Notifier.messageWarning('退料单已生效，不允许修改');
    return;
  }
  if (!props.returnId) {
    Notifier.messageWarning('请先保存退料单');
    return;
  }
  const {changed} = getChangedItems();
  if (changed.length === 0) {
    Notifier.messageWarning('没有需要保存的修改');
    return;
  }
  try {
    loading.startLoading();
    const saved = await materialPurchaseReturnApi.updateItems(props.returnId, changed);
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

const emits = defineEmits(['saved']);

const loading = useLoading();
const showReceiptItemSelector = ref(false);
const returnableItems = ref<(MaterialPurchaseReturnItemDto & { returnQty?: number })[]>([]);

const selectedReturnableItems = computed(() => {
  return returnableItems.value.filter(r => (r.returnQty ?? 0) > 0);
});

const handleAddReceiptItems = () => {
  if (!permissions.add()) {
    Notifier.messageWarning('退料单已生效，不允许添加');
    return;
  }
  if (!props.returnId || !props.receiptId) {
    Notifier.messageWarning('请先保存退料单');
    return;
  }
  showReceiptItemSelector.value = true;
};

const loadReturnableItems = async () => {
  if (!props.returnId) return;
  try {
    const rows = await materialPurchaseReturnApi.listReturnableReceiptItems(props.returnId);
    returnableItems.value = (rows || []).map(r => ({...r, returnQty: 0}));
  } catch (e) {
    Notifier.messageError('加载可退料条目失败');
  }
};

const handleConfirmReceiptItemSelect = async () => {
  const toAdd = returnableItems.value.filter(r => (r.returnQty ?? 0) > 0);
  if (toAdd.length === 0) {
    Notifier.messageWarning('请选择要退料的条目并填写退料数量');
    return;
  }
  const itemDtos = toAdd.map(r => ({
    receiptItemId: r.receiptItemId,
    returnQty: r.returnQty
  }));
  if (!props.returnId) return;
  try {
    loading.startLoading();
    await materialPurchaseReturnApi.addItemsFromReceiptItems(props.returnId, itemDtos);
    Notifier.messageSuccess('添加成功');
    showReceiptItemSelector.value = false;
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

const handleDeleteItem = async (row: MaterialPurchaseReturnItemDto) => {
  if (!permissions.delete(row)) {
    Notifier.messageWarning('退料单已生效，不允许删除');
    return;
  }
  if (!row.id || !props.returnId) return;
  await Notifier.messageConfirm('确认删除该退料条目吗？');
  try {
    loading.startLoading();
    await materialPurchaseReturnApi.removeItem(props.returnId, row.id);
    Notifier.messageSuccess('删除成功');
    emits('saved');
  } finally {
    loading.finishLoading();
  }
};

watch(showReceiptItemSelector, (show) => {
  if (show) {
    loadReturnableItems();
  } else {
    returnableItems.value = [];
  }
});
</script>
