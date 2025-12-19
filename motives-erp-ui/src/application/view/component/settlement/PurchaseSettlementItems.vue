<template>
  <app-panel title="物料项明细" :icon="TableFile">
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAllItems()" v-if="!isAnyEditing">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems"
                border
                empty-text="暂无物料项"
                :row-class-name="getRowClass"
                @row-dblclick="handleRowDblClick"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column label="订单编号" prop="item.salesOrder.no" width="120" header-align="center" v-slot="{row}">
          <sales-order-detail-dialog v-if="row.item.salesOrder?.no" :no="row.item.salesOrder.no"/>
        </el-table-column>
        <el-table-column label="款号" prop="item.salesOrder.styleNo" width="120" header-align="center" v-slot="{row}">
          <span>{{ row.item.salesOrder?.styleNo || '-' }}</span>
        </el-table-column>
        <el-table-column label="客户订单号" prop="item.salesOrder.customerOrderNo" width="160" header-align="center" v-slot="{row}">
          <span>
            {{row.item.salesOrder.customerOrderNo + (row.item.salesOrder.customerOrderItemNo ? '-' + row.item.salesOrder.customerOrderItemNo : '') }}
          </span>
        </el-table-column>
        <el-table-column label="物料" prop="item.supplierMaterial.name" width="130" header-align="center" v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.name || '-' }}</span>
        </el-table-column>
        <el-table-column label="颜色" prop="item.supplierMaterial.name" width="130" header-align="center" v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.name || '-' }}</span>
        </el-table-column>
        <el-table-column label="规格说明" prop="item.supplierMaterial.specification" width="160" header-align="center" v-slot="{row}">
          <span>{{ row.item.supplierMaterial?.specification || '-' }}</span>
        </el-table-column>
        <el-table-column label="已结算数量" prop="item.settledQuantity" width="100" align="right" header-align="center" v-slot="{row}">
          <span>{{ row.item.settledQuantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column label="采购单价" prop="item.price" width="100" align="right" header-align="center" v-slot="{row}">
          <span>{{ utils.formatter.money(row.item.price || 0, {currency: settlement.currency}) }}</span>
        </el-table-column>
        <el-table-column label="采购数量" prop="item.quantity" width="100" align="right" header-align="center" v-slot="{row}">
          <span>{{ row.item.quantity ?? 0 }}</span>
        </el-table-column>
        <el-table-column label="采购总金额" prop="purchaseTotalAmount" width="140" align="right" header-align="center" v-slot="{row}">
          <span>
            {{
              utils.formatter.money(
                (row.item.price || 0) * (row.item.quantity || 0),
                {currency: settlement.currency}
              )
            }}
          </span>
        </el-table-column>
        <el-table-column label="结算单价" prop="item.adjustedPrice" width="100" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.adjustedPrice"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else> {{utils.formatter.money((row.item.adjustedPrice ?? row.item.price) || 0, {currency: settlement.currency})}} </span>
        </el-table-column>
        <el-table-column label="结算数量" prop="item.adjustedQuantity" width="100" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.adjustedQuantity"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else> {{row.item.quantity ?? 0}} </span>
        </el-table-column>
        <el-table-column label="结算总金额" prop="item.adjustedQuantity" width="100" align="right" header-align="center" v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.adjustedQuantity"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else> {{row.item.quantity ?? 0}} </span>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" header-align="center" v-slot="{row}">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing"/>
          </el-button-group>
        </el-table-column>
      </el-table>
      <purchase-settlement-stat-line :settlement="settlement"/>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Edit, TableFile} from "@icon-park/vue-next";
import {toRefs, watch} from "vue";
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
import PurchaseSettlementStatLine from "@/application/view/component/settlement/PurchaseSettlementStatLine.vue";
import SalesOrderDetailDialog from "@/application/view/component/order/SalesOrderDetailDialog.vue";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  items: PurchaseSettlementItemDto[];
}>()

const {items, settlement} = toRefs(props)

const loading = useLoading()
const emits = defineEmits(['saved'])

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
  if (item.adjustedPrice == null) {
    item.adjustedPrice = item.price ?? 0
  }
  if (item.adjustedQuantity == null) {
    item.adjustedQuantity = item.quantity ?? 0
  }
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
  if (!row.isEditing) {
    handleStartEdit(row)
  }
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
    if (column.property === 'item.settledQuantity') {
      const total = data.reduce((sum, row) => sum + (row.item.settledQuantity ?? 0), 0)
      sums[index] = total
    } else if (column.property === 'item.quantity') {
      const total = data.reduce((sum, row) => sum + (row.item.quantity ?? 0), 0)
      sums[index] = total
    } else if (column.property === 'purchaseTotalAmount') {
      const totalAmount = data.reduce((sum, row) => {
        const price = row.item.price || 0
        const qty = row.item.quantity || 0
        return sum + price * qty
      }, 0)
      sums[index] = formatMoney(totalAmount)
    } else {
      sums[index] = ''
    }
  })
  return sums
}

const saveAll = async () => {
  if (!settlement.value?.id) {
    return
  }
  try {
    loading.startLoading()
    const {changed} = getChangedItems()
    if (changed.length === 0) {
      return
    }
    const payload = changed
      .filter(item => item.id != null)
      .map(item => ({
        id: item.id!,
        adjustedPrice: item.adjustedPrice ?? null,
        adjustedQuantity: item.adjustedQuantity ?? null
      }))

    if (payload.length === 0) {
      return
    }

    await purchaseSettlementApi.adjustItems(settlement.value.id!, payload)
    merge()
    Notifier.messageSuccess('结算物料项明细已保存')
    emits('saved')
  } catch (e) {
    console.error('保存结算物料项明细失败:', e)
    Notifier.messageError('保存失败: ' + (e as Error).message)
  } finally {
    loading.finishLoading()
  }
}
</script>


