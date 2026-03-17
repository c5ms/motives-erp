<template>
  <app-panel :icon="List" title="盘点明细">
    <template #buttons>
      <el-button v-if="isAnyEditing || localAdded.length > 0" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && StockCollateOrderService.canEdit(order)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button :disabled="!StockCollateOrderService.canEdit(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddStock()">添加库存</el-button>
    </template>
    <div class="relative">
      <el-table :data="displayRows" :row-class-name="getRowClass" border empty-text="暂无明细" @row-dblclick="handleRowDblClick">
        <el-table-column v-slot="{row}" label="ID" width="60" align="center">
          <span>{{ row.item.id ?? '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="Stock ID" width="80" align="center">
          <span>{{ row.item.stockId ?? '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料" min-width="280">
          <material-cell
            v-if="row.item.stock?.material"
            :material="row.item.stock.material"
            :columns="2"
            show-main
            border
          />
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="供应商" min-width="150">
          <supplier-cell v-if="row.item.stock?.supplier" :supplier="row.item.stock.supplier" border/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="位置" min-width="150">
          <factory-cell v-if="row.item.stock?.factory" :factory="row.item.stock.factory" show-biz-type border/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="转换" width="140" align="center">
          <div v-if="row.item.stock?.material?.conversionRate != null && !('isDeleted' in row && row.isDeleted)" class="flex items-center justify-center space-x-0.5 text-xs">
            <span class="text-gray-400">转换：</span>
            <span>1</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(row.item.stock?.material?.purchaseUnit!) }}</span>
            <span>=</span>
            <span class="font-semibold text-amber-600">{{ row.item.stock?.material?.conversionRate }}</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(row.item.stock?.material?.baseUnit!) }}</span>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="数量信息" width="200">
          <div v-if="row.item.stock && !('isDeleted' in row && row.isDeleted)" class="rich-cell-box">
            <div class="space-y-1 text-xs">
              <div class="flex justify-between">
                <span class="text-gray-500">总数量:</span>
                <span>{{ formatNumber(row.item.stock.totalQty) }}{{ row.item.stock.material?.purchaseUnit ? unitLabel(row.item.stock.material.purchaseUnit) : '' }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">可用数量:</span>
                <span>{{ formatNumber(row.item.stock.availableQty) }}{{ row.item.stock.material?.purchaseUnit ? unitLabel(row.item.stock.material.purchaseUnit) : '' }}</span>
              </div>
            </div>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="盘点数量(采购单位)" width="140" align="right">
          <el-input-number
            v-if="canEditQuantity(row) && !('isDeleted' in row && row.isDeleted)"
            v-model="row.item.quantity"
            :min="0"
            :precision="2"
            :controls="false"
            size="small"
            class="w-full"
            @change="row.isLocalAdded ? undefined : markChanged(row)"
          />
          <span v-else>{{ formatNumber(row.item.quantity) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" fixed="right" header-align="center" label="操作" width="160">
          <app-array-editor-state v-if="!('isLocalAdded' in row && row.isLocalAdded)" :item="row"/>
          <app-tag v-else type="warning">新</app-tag>
          <el-button-group>
            <el-button
              v-if="!('isLocalAdded' in row && row.isLocalAdded) && !('isDeleted' in row && row.isDeleted)"
              :disabled="row.isEditing || !StockCollateOrderService.canEdit(order)"
              :icon="Edit"
              type="primary"
              size="small"
              @click="startEdit(row)"
            />
            <el-button
              v-if="!('isDeleted' in row && row.isDeleted)"
              :disabled="!('isLocalAdded' in row && row.isLocalAdded) && !StockCollateOrderService.canEdit(order)"
              :icon="Delete"
              type="warning"
              size="small"
              @click="'isLocalAdded' in row && row.isLocalAdded ? removeLocalAdded(row) : markDeleted(row)"
            />
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>

    <stock-select-window-multi v-model="showStockSelector" :exclude-stock-ids="excludeStockIds" @change="handleStockSelected"/>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {Back, Check, Delete, Edit, List, Plus} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {StockCollateOrderDto} from "@/application/model/dto/StockCollateOrderDto";
import type {StockCollateOrderItemDto} from "@/application/model/dto/StockCollateOrderItemDto";
import stockCollateOrderApi from "@/application/api/stockCollateOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import StockCollateOrderService from "@/application/service/StockCollateOrderService.ts";
import StockCollateOrderStatus from "@/application/model/enums/StockCollateOrderStatus.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import StockSelectWindowMulti from "@/application/view/support/select/StockSelectWindowMulti.vue";
import type { StockDto } from '@/application/model/dto/StockDto.ts';

const props = defineProps<{
  order: StockCollateOrderDto;
}>();

const emits = defineEmits(['saved']);
const loading = useLoading();
const showStockSelector = ref(false);

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<StockCollateOrderItemDto>(props.order.items || []);

watch(() => props.order.items, (newItems) => {
  initial(newItems || []);
}, {deep: true});

type LocalAddedRow = { item: { stockId: number; stock?: StockDto; quantity?: number }; isEditing: boolean; isDeleted: boolean; isLocalAdded: true };
const localAdded = ref<LocalAddedRow['item'][]>([]);

const displayRows = computed(() => {
  const fromEditor = editableItems;
  const localRows: LocalAddedRow[] = localAdded.value.map((item) => ({
    item,
    isEditing: true,
    isDeleted: false,
    isChanged: false,
    isLocalAdded: true as const
  }));
  return [...fromEditor, ...localRows];
});

const excludeStockIds = computed(() => {
  const ids: number[] = [];
  editableItems.forEach((r) => {
    if (!r.isDeleted && r.item.stockId != null) ids.push(r.item.stockId);
  });
  localAdded.value.forEach((item) => {
    if (item.stockId != null) ids.push(item.stockId);
  });
  return ids;
});

const formatNumber = (value?: number | null) => {
  if (value == null) return "-";
  return utils.formatter.number(value, {digits: 2});
};

const unitLabel = (code?: string | null) => {
  if (!code) return "";
  return bizDictionary.MaterialUnit.findLabel(code) || code;
};

const handleAddStock = () => {
  showStockSelector.value = true;
};

const handleStockSelected = (stocks: StockDto[]) => {
  if (!stocks?.length) return;
  const existingIds = new Set(displayRows.value.map((row) => row.item.stockId).filter((id): id is number => id != null));
  const toAdd = stocks.filter((s) => s.id != null && !existingIds.has(s.id));
  toAdd.forEach((s) => {
    localAdded.value.push({ stockId: s.id!, stock: s, quantity: undefined });
    existingIds.add(s.id!);
  });
  if (toAdd.length < stocks.length) {
    Notifier.messageWarning(`已跳过 ${stocks.length - toAdd.length} 条已在明细中的库存`);
  }
};

const canEditQuantity = (row: EditableItem<StockCollateOrderItemDto> | LocalAddedRow) => {
  const s = props.order.status;
  if (s === StockCollateOrderStatus.ONGOING.name) return false;
  if ('isLocalAdded' in row && row.isLocalAdded) return true;
  return (s === StockCollateOrderStatus.DRAFT.name || s === StockCollateOrderStatus.REFUSE.name) && row.isEditing;
};

const removeLocalAdded = (row: LocalAddedRow) => {
  localAdded.value = localAdded.value.filter((x) => x.stockId !== row.item.stockId);
};

const cancelEdit = async () => {
  if (isAnyChange.value || localAdded.value.length > 0) {
    await Notifier.messageConfirm("您对盘点明细有更改未保存，确认要取消编辑吗？");
  }
  restore();
  localAdded.value = [];
};

const saveAll = async () => {
  try {
    loading.startLoading();
    const {deleted} = getChangedItems();
    if (deleted.length > 0) {
      const ids = deleted.map((item) => item!.id!).filter((id) => id != null);
      await stockCollateOrderApi.deleteItems(props.order.id!, ids);
    }
    const serverRows = displayRows.value.filter((r) => !('isLocalAdded' in r && r.isLocalAdded)) as EditableItem<StockCollateOrderItemDto>[];
    const body = [
      ...serverRows
        .filter((r) => !r.isDeleted && r.item.id != null)
        .map((r) => ({itemId: r.item.id!, stockId: r.item.stockId, quantity: r.item.quantity})),
      ...localAdded.value.map((item) => ({stockId: item.stockId, quantity: item.quantity}))
    ];
    if (body.length > 0) {
      await stockCollateOrderApi.saveItems(props.order.id!, body);
    }
    localAdded.value = [];
    merge();
    emits("saved");
    Notifier.messageSuccess("保存成功");
  } catch (e) {
    console.error(e);
  } finally {
    loading.finishLoading();
  }
};

const getRowClass = ({row}: { row: EditableItem<StockCollateOrderItemDto> | LocalAddedRow }) => {
  const r = row as { isDeleted?: boolean };
  return r.isDeleted ? "text-gray-300 line-through" : "";
};

const handleRowDblClick = (row: EditableItem<StockCollateOrderItemDto> | LocalAddedRow) => {
  if ("isLocalAdded" in row && row.isLocalAdded) return;
  if (StockCollateOrderService.canEdit(props.order) && !(row as EditableItem<StockCollateOrderItemDto>).isEditing) {
    startEdit(row as EditableItem<StockCollateOrderItemDto>);
  }
};
</script>
