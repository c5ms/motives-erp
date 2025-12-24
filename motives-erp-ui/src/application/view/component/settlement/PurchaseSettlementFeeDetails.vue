<template>
  <app-panel title="扣补款明细" :icon="TableFile">
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing" :disabled="!canEdit">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAllItems()" v-if="!isAnyEditing" :disabled="!canEdit">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addItem()" :disabled="!canEdit">添加</el-button>
    </template>
    <div class="relative">
      <el-table :data="editableItems"
                border
                empty-text="暂无扣补款明细"
                :row-class-name="getRowClass"
                @row-dblclick="handleRowDblClick"
                :row-style="getRowStyle"
                show-summary
                :summary-method="summaryMethod"
                native-scrollbar>
        <el-table-column label="订单编号" prop="item.salesOrderId" width="200"  v-slot="{row}">
          <el-select v-if="row.isEditing" v-model="row.item.salesOrderId" filterable clearable placeholder="请选择订单编号" style="width: 100%" @change="() => onItemChanged(row)">
            <el-option v-for="order in salesOrders" :key="order.id" :value="order.id" :label="getSalesOrderOptionLabel(order)"/>
          </el-select>
          <span v-else>
            {{getSalesOrderLabel(row.item.salesOrderId) || '-'}}
          </span>
        </el-table-column>
        <el-table-column label="费用类型" prop="item.name" width="200" align="center"  v-slot="{row}">
          <app-dict-select v-if="row.isEditing" v-model="row.item.name" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable @change="() => onItemChanged(row)"/>
          <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.name"/>
        </el-table-column>
        <el-table-column label="扣补款类型" prop="item.type" width="120" align="center" v-slot="{row}">
          <app-dict-select v-if="row.isEditing"
                          v-model="row.item.type"
                          :dictionary="SysDictionary.SettlementOrderFeeDetailType"
                          @change="() => onItemChanged(row)"/>
          <app-dict-render v-else :dictionary="SysDictionary.SettlementOrderFeeDetailType" :value="row.item.type"/>
        </el-table-column>
        <el-table-column label="费用" prop="item.fee" width="150" align="right"  v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.fee"
                         type="number"
                         :precision="2"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else :style="{color: row.item.type === SettlementOrderFeeDetailType.DEDUCTION.name ? 'red' : row.item.type === SettlementOrderFeeDetailType.ADDITION.name ? 'green' : 'blue'}">
            <span v-if="row.item.type === SettlementOrderFeeDetailType.DEDUCTION.name">-</span>
            <span v-else-if="row.item.type === SettlementOrderFeeDetailType.ADDITION.name">+</span>
            {{row.item.fee != null ? utils.formatter.money(Math.abs(row.item.fee || 0), {currency: settlement.currency}) : '输入费用'}}
          </span>
        </el-table-column>
        <el-table-column label="备注" prop="item.remark" v-slot="{row}">
          <inline-editor v-if="row.isEditing"
                         v-model="row.item.remark"
                         type="text"
                         :is-editing="row.isEditing"
                         @change="() => onItemChanged(row)"/>
          <span v-else>{{ row.item.remark || '-' }}</span>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center" header-align="center" v-slot="{row}">
          <app-array-editor-state :item="row"/>
          <el-button-group>
            <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit"/>
            <el-button type="danger" :icon="Delete" @click="handleDelete(row)" :disabled="!canEdit"/>
          </el-button-group>
        </el-table-column>
      </el-table>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {Back, Check, Delete, Edit, Plus, TableFile} from "@icon-park/vue-next";
import {computed, toRefs, watch, ref} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import utils from "@/framework/util/Utils.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type SettlementOrderFeeDetailsCommand from "@/application/model/command/SettlementOrderFeeDetailsCommand.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  settlementOrderId?: number;
}>()

const {settlement} = toRefs(props)

const loading = useLoading()
const emits = defineEmits(['saved'])
const items = ref<SettlementOrderFeeDetailDto[]>([])
const salesOrders = ref<SalesOrderVo[]>([])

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

const loadItems = async () => {
  if (!props.settlementOrderId) {
    items.value = []
    return
  }
  try {
    items.value = await purchaseSettlementApi.feeDetails(props.settlementOrderId)
  } catch (error) {
    console.error('加载扣补款明细失败:', error)
    items.value = []
  }
}

const loadSalesOrders = async () => {
  if (!settlement.value?.id) {
    salesOrders.value = []
    return
  }
  try {
    salesOrders.value = await purchaseSettlementApi.salesOrders(settlement.value.id)
  } catch (error) {
    console.error('加载销售订单列表失败:', error)
    salesOrders.value = []
  }
}

const getSalesOrderOptionLabel = (order: SalesOrderVo) => {
  if (!order) {
    return ''
  }
  if (order.no && order.styleNo) {
    return `${order.no}(${order.styleNo})`
  }
  if (order.no) {
    return order.no
  }
  if (order.styleNo) {
    return order.styleNo
  }
  return ''
}

const getSalesOrderLabel = (salesOrderId?: number) => {
  if (!salesOrderId) {
    return null
  }
  const order = salesOrders.value.find(o => o.id === salesOrderId)
  if (!order) {
    return null
  }
  return getSalesOrderOptionLabel(order)
}

watch(() => props.settlementOrderId, () => {
  loadItems()
}, {immediate: true})

watch(() => settlement.value?.id, () => {
  loadSalesOrders()
}, {immediate: true})

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  restore,
  getChangedItems,
  merge,
  initial,
  addItem: addEditableItem,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<SettlementOrderFeeDetailDto>(items.value)

watch(items, (newItems) => {
  initial(newItems || [])
}, {deep: true})

const onItemChanged = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  markChanged(row)
}

const handleStartEdit = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  startEdit(row)
}

const handleDelete = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  markDeleted(row)
}

const startEditAllItems = () => {
  startEditAll()
}

const addItem = () => {
  const newItem: SettlementOrderFeeDetailDto = {
    salesOrderId: undefined,
    name: '',
    type: SettlementOrderFeeDetailType.DEDUCTION.name,
    fee: 0,
    remark: ''
  }
  addEditableItem(newItem)
  const lastItem = editableItems[editableItems.length - 1]
  if (lastItem) {
    startEdit(lastItem)
  }
}

const handleRowDblClick = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowStyle = ({row}: { row: EditableItem<SettlementOrderFeeDetailDto> }) => {
  if (!canEdit.value) {
    return { cursor: 'not-allowed' };
  }
  return {};
}

const getRowClass = ({row}: { row: EditableItem<SettlementOrderFeeDetailDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对扣补款明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
  loadItems()
}

const summaryMethod = ({columns, data}: { columns: any[]; data: EditableItem<SettlementOrderFeeDetailDto>[] }) => {
  const sums: (string | number)[] = []
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计'
      return
    }
    const columnLabel = column.label
    if (columnLabel === '费用') {
      const totalAmount = data.reduce((sum, row) => {
        const fee = row.item.fee || 0
        if (row.item.type === SettlementOrderFeeDetailType.DEDUCTION.name) {
          return sum - fee
        } else {
          return sum + fee
        }
      }, 0)
      sums[index] = formatMoney(totalAmount)
    } else {
      sums[index] = ''
    }
  })
  return sums
}

const saveAll = async () => {
  if (!settlement.value?.id || !props.settlementOrderId) {
    return
  }
  try {
    loading.startLoading()
    const {changed, deleted} = getChangedItems()
    
    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null)
      await purchaseSettlementApi.deleteOrderFeeDetails(settlement.value.id, props.settlementOrderId, ids)
    }
    
    if (changed.length > 0) {
      for (let i = 0; i < editableItems.length; i++) {
        const item = editableItems[i].item;
        if (item.salesOrderId == null) {
          Notifier.messageWarning(`第${i + 1}行：订单编号不能为空`)
          return
        }
        if (!item.name || item.name.trim() === '') {
          Notifier.messageWarning(`第${i + 1}行：费用类型不能为空`)
          return
        }
        if (item.fee == null) {
          Notifier.messageWarning(`第${i + 1}行：费用不能为空`)
          return
        }
      }
      
      const command: SettlementOrderFeeDetailsCommand = {
        settlementId: settlement.value.id,
        settlementOrderId: props.settlementOrderId,
        items: changed.map((item: SettlementOrderFeeDetailDto) => ({
          id: item.id ?? undefined,
          salesOrderId: item.salesOrderId!,
          name: item.name!,
          type: item.type!,
          fee: item.fee!,
          remark: item.remark ?? undefined
        }))
      }
      
      await purchaseSettlementApi.saveOrderFeeDetails(command)
    }
    
    merge()
    Notifier.messageSuccess('扣补款明细已保存')
    await loadItems()
    emits('saved')
  } catch (e) {
    console.error('保存扣补款明细失败:', e)
  } finally {
    loading.finishLoading()
  }
}
</script>
