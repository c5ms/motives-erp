<template>
  <app-panel :icon="TableFile" title="出运费用明细">
    <template #buttons>
      <el-button v-if="isAnyEditing" :disabled="!canEdit" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="!isAnyEditing" :disabled="!canEdit" :icon="Edit" :loading="loading.isLoading" type="primary" @click="startEditAllItems()">编辑</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems"
                :row-class-name="getRowClass"
                :row-style="getRowStyle"
                :summary-method="summaryMethod"
                border
                empty-text="暂无出运费项"
                show-summary
                @row-dblclick="handleRowDblClick"
      >
        <el-table-column v-slot="{row}" align="center" label="费用类型" width="250">
          <app-dict-render :dictionary="bizDictionary.FeeType" :value="row.item.feeType"/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="预计金额" prop="item.expectedAmount" width="200">
          <span>{{ utils.formatter.money(row.item.expectedAmount || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="已结算金额" prop="item.settledAmount" width="200">
          <span>{{ utils.formatter.money(row.item.settledAmount || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="结算金额" prop="item.adjustedPrice" width="200">
          <rich-cell-editor v-if="row.isEditing"
                            v-model="row.item.adjustedPrice"
                            :is-editing="row.isEditing"
                            :precision="2"
                            type="number"
                            @change="() => onItemChanged(row)"/>
          <span v-else style="color: blue;"> {{ row.item.adjustedPrice != null ? utils.formatter.money(row.item.adjustedPrice, {currency: settlement.currency}) : '输入金额' }} </span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="备注" prop="item.feeRemark" width="150">
          <span>{{ row.item.feeRemark || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" header-align="center" label="操作" width="150">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button :disabled="row.isEditing || !canEdit" :icon="Edit" type="primary" @click="handleStartEdit(row)"/>
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script lang="ts" setup>
import {Back, Check, Edit, TableFile} from "@icon-park/vue-next";
import {computed, toRefs, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type { DeliverySettlementDto } from "@/application/model/dto/DeliverySettlementDto";
import type { DeliverySettlementItemDto } from "@/application/model/dto/DeliverySettlementItemDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import deliverySettlementApi from "@/application/api/deliverySettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import type { SettlementRequestOrderItemsCommand } from "@/application/model/command/SettlementRequestOrderItemsCommand"
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";

const props = defineProps<{
  settlement: DeliverySettlementDto;
  items: DeliverySettlementItemDto[];
  settlementOrderId?: number;
}>();

const {items, settlement} = toRefs(props);

const loading = useLoading();
const emits = defineEmits(['saved']);

const currentOrder = computed(() => {
  if (!props.settlementOrderId || !settlement.value?.orders) {
    return null;
  }
  return settlement.value.orders.find(order => order.id === props.settlementOrderId) || null;
});

const canEdit = computed(() => {
  return currentOrder.value?.status === SettlementRequestOrderStatus.UNSETTLED.name && settlement.value?.status !== SettlementRequestStatus.COMPLETED.name && settlement.value?.status !== SettlementRequestStatus.CANCEL.name;
});

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY';
  return utils.formatter.money(amount || 0, {currency});
};

const {
  markChanged,
  startEdit,
  startEditAll,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<DeliverySettlementItemDto>(items.value || []);

watch(items, (newItems) => {
  initial(newItems || []);
}, {deep: true});

const ensureAdjustFields = (item: DeliverySettlementItemDto) => {
  if (item.adjustedQuantity == null) {
    item.adjustedQuantity = 1;
  }
};

const onItemChanged = (row: EditableItem<DeliverySettlementItemDto>) => {
  ensureAdjustFields(row.item);
  markChanged(row);
};

const handleStartEdit = (row: EditableItem<DeliverySettlementItemDto>) => {
  ensureAdjustFields(row.item);
  startEdit(row);
};

const startEditAllItems = () => {
  editableItems.forEach(row => ensureAdjustFields(row.item));
  startEditAll();
};

const handleRowDblClick = (row: EditableItem<DeliverySettlementItemDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row);
  }
};

const getRowStyle = ({row}: { row: EditableItem<DeliverySettlementItemDto> }) => {
  if (!canEdit.value) {
    return {cursor: 'not-allowed'};
  }
  return {};
};

const getRowClass = ({row}: { row: EditableItem<DeliverySettlementItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : '';
};

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对结算出运费用明细有更改未保存，您确认要取消编辑吗？');
  }
  restore();
};

const summaryMethod = ({columns, data}: { columns: any[]; data: EditableItem<DeliverySettlementItemDto>[] }) => {
  const sums: (string | number)[] = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计';
      return;
    }
    const columnLabel = column.label;
    if (columnLabel === '预计金额' && column.property === 'item.expectedAmount') {
      const totalAmount = data.reduce((sum, row) => {
        const amount = row.item.expectedAmount || 0;
        return sum + amount;
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else if (columnLabel === '已结算金额' && column.property === 'item.settledAmount') {
      const totalAmount = data.reduce((sum, row) => {
        const amount = row.item.settledAmount || 0;
        return sum + amount;
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else if (columnLabel === '结算金额' && column.property === 'item.adjustedPrice') {
      const totalAmount = data.reduce((sum, row) => {
        const amount = row.item.adjustedPrice || 0;
        return sum + amount;
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else {
      sums[index] = '';
    }
  });
  return sums;
};

const saveAll = async () => {
  if (!settlement.value?.id) {
    return;
  }
  try {
    loading.startLoading();
    const validItems = editableItems
      .filter((row: EditableItem<DeliverySettlementItemDto>) => !row.isDeleted)
      .map((row: EditableItem<DeliverySettlementItemDto>) => row.item)
      .filter((item: DeliverySettlementItemDto) => {
        if (item.adjustedQuantity == null) {
          item.adjustedQuantity = 1;
        }
        if (item.settlementOrderItemId != null) {
          return item.adjustedPrice != null;
        }
        return item.adjustedPrice != null && item.adjustedPrice > 0;
      });

    if (validItems.length === 0) {
      Notifier.messageWarning('没有可保存的数据，请确保结算金额都已填写');
      return;
    }

    if (!props.settlementOrderId) {
      Notifier.messageWarning('没有可用的结算单');
      return;
    }

    const command: SettlementRequestOrderItemsCommand = {
      settlementId: settlement.value.id,
      settlementOrderId: props.settlementOrderId,
      items: validItems.map((item: DeliverySettlementItemDto) => ({
        id: item.settlementOrderItemId ?? undefined,
        deliveryItemId: item.deliveryItemId!,
        bulkOrderId: item.bulkOrderId,
        price: item.adjustedPrice!,
        quantity: item.adjustedQuantity!,
        remark: item.adjustedRemark ?? undefined
      }))
    };

    await deliverySettlementApi.saveOrderItems(command);
    merge();
    Notifier.messageSuccess('结算出运费用明细已保存');
    emits('saved');
  } catch (e) {
    console.error('保存结算出运费用明细失败:', e);
  } finally {
    loading.finishLoading();
  }
};
</script>
