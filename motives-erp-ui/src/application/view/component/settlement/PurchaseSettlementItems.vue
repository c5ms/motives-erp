<template>
  <app-panel title="物料项明细" :icon="TableFile">
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing" :disabled="!canEdit">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAllItems()" v-if="!isAnyEditing" :disabled="!canEdit">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems"
                border
                empty-text="暂无物料项"
                :row-class-name="getRowClass"
                @row-dblclick="handleRowDblClick"
                :row-style="getRowStyle"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column type="expand" width="50" fixed="left" v-slot="{row}">
          <div class="p-3 w-256 bg-blue-50">
            <purchase-settlement-item-fee-details
              v-if="settlementOrderId && row.item.settlementOrderItemId"
              :settlement="settlement"
              :settlement-order-id="settlementOrderId"
              :settlement-order-item-id="row.item.settlementOrderItemId"
              :bulk-order-id="row.item.bulkOrderId"
              @saved="handleFeeDetailsSaved"/>
          </div>
        </el-table-column>
        <el-table-column label="订单编号" prop="item.bulkOrder.no" width="120" fixed="left" v-slot="{row}">
          <span>{{ row.item.bulkOrder?.no || '-' }}</span>
        </el-table-column>
        <el-table-column label="款号" prop="item.bulkOrder.styleNo" width="120" fixed="left" v-slot="{row}">
          <span>{{ row.item.bulkOrder?.styleNo || '-' }}</span>
        </el-table-column>
        <el-table-column label="客户订单号" prop="item.bulkOrder.customerOrderNo" width="160" fixed="left" v-slot="{row}">
          <span>
            {{row.item.bulkOrder.customerOrderNo + (row.item.bulkOrder.customerOrderItemNo ? '-' + row.item.bulkOrder.customerOrderItemNo : '') }}
          </span>
        </el-table-column>
        <el-table-column label="物料" prop="item.supplierMaterial.name" width="130" fixed="left" v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.name || '-' }}</span>
        </el-table-column>
        <el-table-column label="颜色" prop="item.supplierMaterial.color" width="130" fixed="left" v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.color || '-' }}</span>
        </el-table-column>
        <el-table-column label="规格说明" prop="item.supplierMaterial.specification" width="160"  v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.specification || '-' }}</span>
        </el-table-column>
        <el-table-column label="已结数量" prop="item.settledQuantity" width="100" align="right"  v-slot="{row}">
          <span>{{ row.item.settledQuantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column label="订单数量" prop="item.quantity" width="100" align="right"  v-slot="{row}">
          <span>{{ row.item.quantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column label="订单单价" prop="item.price" width="100" align="right"  v-slot="{row}">
          <span>{{ utils.formatter.money(row.item.price || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column label="订单总金额" prop="purchaseTotalAmount" width="140" align="right" v-slot="{row}">
          <span>
            {{utils.formatter.money((row.item.price || 0) * (row.item.quantity || 0), {currency: settlement.currency})}}
          </span>
        </el-table-column>
        <el-table-column label="结算数量" prop="item.adjustedQuantity" width="100" align="right"  v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.adjustedQuantity"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else style="color: blue;"> {{row.item.adjustedQuantity ?? '输入数量'}} </span>
        </el-table-column>
        <el-table-column label="结算单价" prop="item.adjustedPrice" width="100" align="right"  v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.adjustedPrice"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else style="color: blue;"> {{row.item.adjustedPrice != null ? utils.formatter.money(row.item.adjustedPrice, {currency: settlement.currency}) : '输入单价'}} </span>
        </el-table-column>
        <el-table-column label="结算金额" prop="item.adjustedQuantity" width="100" align="right"  v-slot="{row}">
          <span v-if="row.item.adjustedPrice != null && row.item.adjustedQuantity != null">
            {{utils.formatter.money((row.item.adjustedPrice || 0) * (row.item.adjustedQuantity || 0), {currency: settlement.currency})}}
          </span>
          <span v-else></span>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" header-align="center" v-slot="{row}">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit"/>
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Edit, TableFile} from "@icon-park/vue-next";
import {computed, toRefs, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type PurchaseSettlementItemDto from "@/application/model/dto/PurchaseSettlementItemDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import type SettlementOrderItemsCommand from "@/application/model/command/SettlementOrderItemsCommand.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import PurchaseSettlementItemFeeDetails from "@/application/view/component/settlement/PurchaseSettlementItemFeeDetails.vue";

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
  return currentOrder.value?.status === SettlementOrderStatus.UNSETTLED.name && settlement.value?.status !== SettlementStatus.COMPLETED.name && settlement.value?.status !== SettlementStatus.CANCEL.name;
});

const formatMoney = (amount?: number | null) => {
  const currency = settlement.value?.currency || 'CNY'
  return utils.formatter.money(amount || 0, {currency})
}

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
    return { cursor: 'not-allowed' };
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
    } else if (columnLabel === '结算金额') {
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
    
    const command: SettlementOrderItemsCommand = {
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


