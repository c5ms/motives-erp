<template>
  <app-panel :icon="Tickets" title="物料项明细">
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
                empty-text="暂无物料项"
                show-summary
                @row-dblclick="handleRowDblClick"
      >
        <el-table-column v-slot="{row}" fixed="left" type="expand" width="50">
          <div class="p-3 w-256 bg-blue-50">
            <purchase-settlement-item-fee-details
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
        <el-table-column v-slot="{row}" fixed="left" label="客户订单号" prop="item.bulkOrder.po" width="160">
          <span>
            {{ row.item.bulkOrder.po + (row.item.bulkOrder.poItem ? '-' + row.item.bulkOrder.poItem : '') }}
          </span>
        </el-table-column>
        <el-table-column v-slot="{row}" fixed="left" label="物料" min-width="200" prop="item.material.invoiceName" show-overflow-tooltip>
          <span>{{ materialDisplayLabel(row.item.material) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" fixed="left" label="颜色" prop="item.material.color" min-width="120" show-overflow-tooltip>
          <span>{{ materialColorLabel(row.item.material) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="已结数量" prop="item.settledQuantity" width="100">
          <span>{{ row.item.settledQuantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="订单数量" prop="item.quantity" width="100">
          <span>{{ row.item.quantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="已收货数量" prop="item.receivedQty" width="110">
          <span>{{ row.item.receivedQty ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="已退货数量" prop="item.returnedQty" width="110">
          <span>{{ row.item.returnedQty ?? 0 }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="订单单价" prop="item.price" width="100">
          <span>{{ utils.formatter.money(row.item.price || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="订单总金额" prop="purchaseTotalAmount" width="140">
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
import {Back, Check, Edit, Tickets} from "@element-plus/icons-vue";
import {computed, toRefs, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseSettlementDto} from "@/application/model/dto/PurchaseSettlementDto"
import type {PurchaseSettlementItemDto} from "@/application/model/dto/PurchaseSettlementItemDto"
import type {MaterialDto} from "@/application/model/dto/MaterialDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import PurchaseSettlementItemFeeDetails from "@/application/view/domain/settlement/PurchaseSettlementItemFeeDetails.vue";
import type {SettlementRequestOrderUpdateItemsCommand} from "@/application/model/command/SettlementRequestOrderUpdateItemsCommand.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  items: PurchaseSettlementItemDto[];
  settlementOrderId?: number;
}>()

const {items, settlement} = toRefs(props)

const loading = useLoading()
const emits = defineEmits(['saved', 'fee-details-saved'])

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
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

const materialDisplayLabel = (m?: Partial<MaterialDto> | null) => {
  const base = m?.invoiceName?.trim() || m?.invoiceNameEn?.trim() || "-";
  const art = m?.supplierArticle?.trim();
  if (art) return `${base}（${art}）`;
  return base;
};

const materialColorLabel = (m?: Partial<MaterialDto> | null) => {
  return m?.color?.trim() || m?.colorEn?.trim() || "-";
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
} = useArrayEditor<PurchaseSettlementItemDto>(items.value || [])

watch(items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const ensureAdjustFields = (item: PurchaseSettlementItemDto) => {
}

const onItemChanged = (row: EditableItem<PurchaseSettlementItemDto>) => {
  ensureAdjustFields(row.item)
  markChanged(row)
}

const handleStartEdit = (row: EditableItem<PurchaseSettlementItemDto>) => {
  ensureAdjustFields(row.item)
  startEdit(row)
}

const startEditAllItems = () => {
  editableItems.forEach(row => ensureAdjustFields(row.item))
  startEditAll()
}

const handleRowDblClick = (row: EditableItem<PurchaseSettlementItemDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowStyle = ({row}: { row: EditableItem<PurchaseSettlementItemDto> }) => {
  if (!canEdit.value) {
    return {cursor: 'not-allowed'};
  }
  return {};
}

const getRowClass = ({row}: { row: EditableItem<PurchaseSettlementItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对结算物料项明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const summaryMethod = ({columns, data}: { columns: any[]; data: EditableItem<PurchaseSettlementItemDto>[] }) => {
  const sums: (string | number)[] = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    const columnLabel = column.label
    if (column.property === 'item.settledQuantity') {
      const total = data.reduce((sum, row) => sum + (row.item.settledQuantity ?? 0), 0)
      sums[index] = Number(total.toFixed(2))
    } else if (column.property === 'item.quantity') {
      const total = data.reduce((sum, row) => sum + (row.item.quantity ?? 0), 0)
      sums[index] = Number(total.toFixed(2))
    } else if (column.property === 'item.receivedQty') {
      const total = data.reduce((sum, row) => sum + (row.item.receivedQty ?? 0), 0)
      sums[index] = Number(total.toFixed(2))
    } else if (column.property === 'item.returnedQty') {
      const total = data.reduce((sum, row) => sum + (row.item.returnedQty ?? 0), 0)
      sums[index] = Number(total.toFixed(2))
    } else if (column.property === 'purchaseTotalAmount') {
      const totalAmount = data.reduce((sum, row) => {
        const price = row.item.price || 0
        const qty = row.item.quantity || 0
        return sum + price * qty
      }, 0)
      sums[index] = formatMoney(totalAmount)
    } else if (columnLabel === '结算数量' && column.property === 'item.adjustedQuantity') {
      const total = data.reduce((sum, row) => sum + (row.item.adjustedQuantity ?? 0), 0)
      sums[index] = Number(total.toFixed(2))
    } else if (columnLabel === '结算总金额') {
      const totalAmount = data.reduce((sum, row) => {
        const price = row.item.adjustedPrice ?? 0
        const qty = row.item.adjustedQuantity ?? 0
        return sum + price * qty
      }, 0)
      sums[index] = formatMoney(totalAmount)
    } else {
      sums[index] = ''
    }
  })
  return sums
}

const handleFeeDetailsSaved = () => {
  emits('fee-details-saved')
}

const saveAll = async () => {
  if (!settlement.value?.id) {
    return
  }
  try {
    loading.startLoading()
    const validItems = editableItems
      .filter((row: EditableItem<PurchaseSettlementItemDto>) => !row.isDeleted)
      .map((row: EditableItem<PurchaseSettlementItemDto>) => row.item)
      .filter((item: PurchaseSettlementItemDto) => {
        if (item.settlementOrderItemId != null) {
          return item.adjustedQuantity != null && item.adjustedPrice != null
        }
        return item.adjustedQuantity != null && item.adjustedQuantity > 0 &&
          item.adjustedPrice != null && item.adjustedPrice > 0
      })

    if (validItems.length === 0) {
      Notifier.messageWarning('没有可保存的数据，请确保结算数量和结算单价都已填写')
      return
    }

    if (!props.settlementOrderId) {
      Notifier.messageWarning('没有可用的结算单')
      return
    }

    const command: SettlementRequestOrderUpdateItemsCommand = {
      settlementId: settlement.value.id,
      settlementOrderId: props.settlementOrderId,
      items: validItems.map((item: PurchaseSettlementItemDto) => ({
        id: item.settlementOrderItemId ?? undefined,
        purchaseItemId: item.purchaseItemId!,
        bulkOrderId: item.bulkOrderId,
        price: item.adjustedPrice!,
        quantity: item.adjustedQuantity!,
        remark: item.adjustedRemark ?? undefined
      }))
    }

    await purchaseSettlementApi.saveOrderItems(command)
    merge()
    Notifier.messageSuccess('结算物料项明细已保存')
    emits('saved')
  } catch (e) {
    console.error('保存结算物料项明细失败:', e)
  } finally {
    loading.finishLoading()
  }
}
</script>


