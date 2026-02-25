<template>
  <app-panel :icon="List" title="盘点明细">
    <template #buttons>
      <el-button v-if="isAnyEditing || localAdded.length > 0" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing && InventoryCollateOrderService.canEdit(order)" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAll()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
      <el-button :disabled="!InventoryCollateOrderService.canEdit(order)" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAddInventory()">添加库存</el-button>
    </template>
    <div class="relative">
      <el-table :data="displayRows" :row-class-name="getRowClass" border empty-text="暂无明细" @row-dblclick="handleRowDblClick">
        <el-table-column v-slot="{row}" label="ID" width="60" align="center">
          <span>{{ row.item.id ?? '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="库存ID" width="80" align="center">
          <span>{{ row.item.inventoryId ?? row.item.inventory?.id ?? '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料" min-width="280">
          <material-cell
            v-if="row.item.inventory?.material"
            :material="row.item.inventory.material"
            :columns="2"
            show-main
            border
          />
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="供应商" min-width="150">
          <supplier-cell v-if="row.item.inventory?.supplier" :supplier="row.item.inventory.supplier" border/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="位置" min-width="150">
          <factory-cell v-if="row.item.inventory?.locationType === InventoryLocationType.FACTORY.name && row.item.inventory?.factory" :factory="row.item.inventory.factory" show-biz-type border/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="转换" width="140" align="center">
          <div v-if="row.item.inventory?.material?.conversionRate != null && !('isDeleted' in row && row.isDeleted)" class="flex items-center justify-center space-x-0.5 text-xs">
            <span class="text-gray-400">转换：</span>
            <span>1</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(row.item.inventory?.material?.purchaseUnit!) }}</span>
            <span>=</span>
            <span class="font-semibold text-amber-600">{{ row.item.inventory?.material?.conversionRate }}</span>
            <span>{{ bizDictionary.MaterialUnit.findLabel(row.item.inventory?.material?.baseUnit!) }}</span>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="数量信息" width="200">
          <div v-if="row.item.inventory && !('isDeleted' in row && row.isDeleted)" class="rich-cell-box">
            <div class="space-y-1 text-xs">
              <div class="flex justify-between">
                <span class="text-gray-500">总数量:</span>
                <span>{{ formatNumber(row.item.inventory.totalQty) }}{{ row.item.inventory.material?.purchaseUnit ? unitLabel(row.item.inventory.material.purchaseUnit) : '' }}</span>
              </div>
              <div class="flex justify-between">
                <span class="text-gray-500">可用数量:</span>
                <span>{{ formatNumber(row.item.inventory.availableQty) }}{{ row.item.inventory.material?.purchaseUnit ? unitLabel(row.item.inventory.material.purchaseUnit) : '' }}</span>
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
              :disabled="row.isEditing || !InventoryCollateOrderService.canEdit(order)"
              :icon="Edit"
              type="primary"
              size="small"
              @click="startEdit(row)"
            />
            <el-button
              v-if="!('isDeleted' in row && row.isDeleted)"
              :disabled="!('isLocalAdded' in row && row.isLocalAdded) && !InventoryCollateOrderService.canEdit(order)"
              :icon="Delete"
              type="warning"
              size="small"
              @click="'isLocalAdded' in row && row.isLocalAdded ? removeLocalAdded(row) : markDeleted(row)"
            />
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>

    <inventory-select-window-multi v-model="showInventorySelector" :exclude-inventory-ids="excludeInventoryIds" @change="handleInventorySelected"/>
  </app-panel>
</template>

<script lang="ts" setup>
import {ref, computed, watch} from "vue";
import {Check, Back, Delete, Edit, List, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {InventoryCollateOrderDto} from "@/application/model/dto/InventoryCollateOrderDto";
import type {InventoryCollateOrderItemDto} from "@/application/model/dto/InventoryCollateOrderItemDto";
import inventoryCollateOrderApi from "@/application/api/inventoryCollateOrderApi.ts";
import type {InventoryDto} from "@/application/model/dto/InventoryDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import InventoryCollateOrderService from "@/application/service/InventoryCollateOrderService.ts";
import InventoryCollateOrderStatus from "@/application/model/dict/InventoryCollateOrderStatus.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import InventoryLocationType from "@/application/model/dict/InventoryLocationType.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import AppTag from "@/framework/component/AppTag.vue";
import utils from "@/framework/util/Utils.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InventorySelectWindowMulti from "@/application/view/support/select/InventorySelectWindowMulti.vue";

const props = defineProps<{
  order: InventoryCollateOrderDto;
}>();

const emits = defineEmits(['saved']);
const loading = useLoading();
const showInventorySelector = ref(false);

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
} = useArrayEditor<InventoryCollateOrderItemDto>(props.order.items || []);

watch(() => props.order.items, (newItems) => {
  initial(newItems || []);
}, { deep: true });

type LocalAddedRow = { item: { inventoryId: number; inventory: InventoryDto; quantity?: number }; isEditing: boolean; isDeleted: boolean; isLocalAdded: true };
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

const excludeInventoryIds = computed(() => {
  const ids: number[] = [];
  editableItems.forEach((r) => {
    if (!r.isDeleted && r.item.inventoryId != null) ids.push(r.item.inventoryId);
  });
  localAdded.value.forEach((item) => {
    if (item.inventoryId != null) ids.push(item.inventoryId);
  });
  return ids;
});

const formatNumber = (value?: number | null) => {
  if (value == null) return "-";
  return utils.formatter.number(value, { digits: 2 });
};

const unitLabel = (code?: string | null) => {
  if (!code) return "";
  return bizDictionary.MaterialUnit.findLabel(code) || code;
};

const handleAddInventory = () => {
  showInventorySelector.value = true;
};

const handleInventorySelected = (inventories: InventoryDto[]) => {
  if (!inventories?.length) return;
  const existingIds = new Set(displayRows.value.map((row) => row.item.inventoryId).filter((id): id is number => id != null));
  const toAdd = inventories.filter((inv) => inv.id != null && !existingIds.has(inv.id));
  toAdd.forEach((inv) => {
    localAdded.value.push({ inventoryId: inv.id!, inventory: inv, quantity: undefined });
    existingIds.add(inv.id!);
  });
  if (toAdd.length < inventories.length) {
    Notifier.messageWarning(`已跳过 ${inventories.length - toAdd.length} 条已在明细中的库存`);
  }
};

const canEditQuantity = (row: EditableItem<InventoryCollateOrderItemDto> | LocalAddedRow) => {
  const s = props.order.status;
  if (s === InventoryCollateOrderStatus.ONGOING.name) return false;
  if ('isLocalAdded' in row && row.isLocalAdded) return true;
  return (s === InventoryCollateOrderStatus.DRAFT.name || s === InventoryCollateOrderStatus.REFUSE.name) && row.isEditing;
};

const removeLocalAdded = (row: LocalAddedRow) => {
  localAdded.value = localAdded.value.filter((x) => x.inventoryId !== row.item.inventoryId);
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
    const { deleted } = getChangedItems();
    if (deleted.length > 0) {
      const ids = deleted.map((item) => item!.id!).filter((id) => id != null);
      await inventoryCollateOrderApi.deleteItems(props.order.id!, ids);
    }
    const serverRows = displayRows.value.filter((r) => !('isLocalAdded' in r && r.isLocalAdded)) as EditableItem<InventoryCollateOrderItemDto>[];
    const body = [
      ...serverRows
        .filter((r) => !r.isDeleted && r.item.id != null)
        .map((r) => ({ itemId: r.item.id!, quantity: r.item.quantity })),
      ...localAdded.value.map((item) => ({ inventoryId: item.inventoryId, quantity: item.quantity }))
    ];
    if (body.length > 0) {
      await inventoryCollateOrderApi.saveItems(props.order.id!, body);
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

const getRowClass = ({ row }: { row: EditableItem<InventoryCollateOrderItemDto> | LocalAddedRow }) => {
  const r = row as { isDeleted?: boolean };
  return r.isDeleted ? "text-gray-300 line-through" : "";
};

const handleRowDblClick = (row: EditableItem<InventoryCollateOrderItemDto> | LocalAddedRow) => {
  if ("isLocalAdded" in row && row.isLocalAdded) return;
  if (InventoryCollateOrderService.canEdit(props.order) && !(row as EditableItem<InventoryCollateOrderItemDto>).isEditing) {
    startEdit(row as EditableItem<InventoryCollateOrderItemDto>);
  }
};
</script>
