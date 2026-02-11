<template>
  <app-panel :icon="TableFile" title="出运费明细">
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
        <el-table-column v-slot="{row}" fixed="left" type="expand" width="50">
          <div class="p-3 w-256 bg-blue-50">
            <delivery-settlement-item-fee-details
              v-if="settlementOrderId && row.item.settlementOrderItemId"
              :bulk-order-id="row.item.bulkOrderId"
              :settlement="settlement"
              :settlement-order-id="settlementOrderId"
              :settlement-order-item-id="row.item.settlementOrderItemId"
              @saved="handleFeeDetailsSaved"/>
          </div>
        </el-table-column>
        <el-table-column v-slot="{row}" fixed="left" label="订单编号" prop="item.bulkOrder.no" width="130">
          <span>{{ row.item.bulkOrder?.no || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" fixed="left" label="款号" prop="item.bulkOrder.styleNo" width="130">
          <span>{{ row.item.bulkOrder?.styleNo || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" fixed="left" label="客户订单号" prop="item.bulkOrder.customerOrderNo" width="160">
          <span>
            {{ row.item.bulkOrder?.customerOrderNo + (row.item.bulkOrder?.customerOrderItemNo ? '-' + row.item.bulkOrder?.customerOrderItemNo : '') }}
          </span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="已结数量" prop="item.settledQuantity" width="100">
          <span>{{ row.item.settledQuantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="出运数量" prop="item.quantity" width="100">
          <span>{{ row.item.quantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="出运单价" prop="item.price" width="100">
          <span>{{ utils.formatter.money(row.item.price || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="出运总金额" prop="shippingTotalAmount" width="140">
          <span>
            {{ utils.formatter.money((row.item.price || 0) * (row.item.quantity || 0), {currency: settlement.currency}) }}
          </span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="结算数量" prop="item.adjustedQuantity" width="100">
          <rich-cell-editor v-if="row.isEditing"
                           v-model="row.item.adjustedQuantity"
                           :is-editing="row.isEditing"
                           :precision="2"
                           type="number"
                           @change="() => onItemChanged(row)"/>
          <span v-else style="color: blue;"> {{ row.item.adjustedQuantity ?? '输入数量' }} </span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="结算单价" prop="item.adjustedPrice" width="100">
          <rich-cell-editor v-if="row.isEditing"
                           v-model="row.item.adjustedPrice"
                           :is-editing="row.isEditing"
                           :precision="2"
                           type="number"
                           @change="() => onItemChanged(row)"/>
          <span v-else style="color: blue;"> {{ row.item.adjustedPrice != null ? utils.formatter.money(row.item.adjustedPrice, {currency: settlement.currency}) : '输入单价' }} </span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="结算总金额" prop="item.adjustedQuantity" width="100">
          <span v-if="row.item.adjustedPrice != null && row.item.adjustedQuantity != null">
            {{ utils.formatter.money((row.item.adjustedPrice || 0) * (row.item.adjustedQuantity || 0), {currency: settlement.currency}) }}
          </span>
          <span v-else></span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="center" header-align="center" label="操作" width="130">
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
import type DeliverySettlementDto from "@/application/model/dto/DeliverySettlementDto";
import type DeliverySettlementItemDto from "@/application/model/dto/DeliverySettlementItemDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import deliverySettlementApi from "@/application/api/deliverySettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import type SettlementRequestOrderItemsCommand from "@/application/model/command/SettlementRequestOrderItemsCommand.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import DeliverySettlementItemFeeDetails from "@/application/view/domain/settlement/DeliverySettlementItemFeeDetails.vue";

const props = defineProps<{
  settlement: DeliverySettlementDto;
  items: DeliverySettlementItemDto[];
  settlementOrderId?: number;
}>();

const {items, settlement} = toRefs(props);

const loading = useLoading();
const emits = defineEmits(['saved', 'fee-details-saved']);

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
    await Notifier.messageConfirm('您对结算出运费明细有更改未保存，您确认要取消编辑吗？');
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
    if (column.property === 'item.settledQuantity') {
      const total = data.reduce((sum, row) => sum + (row.item.settledQuantity ?? 0), 0);
      sums[index] = Number(total.toFixed(2));
    } else if (columnLabel === '出运数量' && column.property === 'item.quantity') {
      const total = data.reduce((sum, row) => sum + (row.item.quantity ?? 0), 0);
      sums[index] = Number(total.toFixed(2));
    } else if (column.property === 'shippingTotalAmount') {
      const totalAmount = data.reduce((sum, row) => {
        const price = row.item.price || 0;
        const qty = row.item.quantity || 0;
        return sum + price * qty;
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else if (columnLabel === '结算数量' && column.property === 'item.adjustedQuantity') {
      const total = data.reduce((sum, row) => sum + (row.item.adjustedQuantity ?? 0), 0);
      sums[index] = Number(total.toFixed(2));
    } else if (columnLabel === '结算总金额') {
      const totalAmount = data.reduce((sum, row) => {
        const price = row.item.adjustedPrice ?? 0;
        const qty = row.item.adjustedQuantity ?? 0;
        return sum + price * qty;
      }, 0);
      sums[index] = formatMoney(totalAmount);
    } else {
      sums[index] = '';
    }
  });
  return sums;
};

const handleFeeDetailsSaved = () => {
  emits('fee-details-saved');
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
        if (item.settlementOrderItemId != null) {
          return item.adjustedQuantity != null && item.adjustedPrice != null;
        }
        return item.adjustedQuantity != null && item.adjustedQuantity > 0 &&
          item.adjustedPrice != null && item.adjustedPrice > 0;
      });

    if (validItems.length === 0) {
      Notifier.messageWarning('没有可保存的数据，请确保结算数量和结算单价都已填写');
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
    Notifier.messageSuccess('结算出运费明细已保存');
    emits('saved');
  } catch (e) {
    console.error('保存结算出运费明细失败:', e);
  } finally {
    loading.finishLoading();
  }
};
</script>
