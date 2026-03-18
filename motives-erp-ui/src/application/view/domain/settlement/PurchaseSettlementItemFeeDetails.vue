<template>
  <app-panel :icon="Document" title="扣补款列表">
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd()">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>
    <el-table :data="editableItems || []" :row-class-name="getRowClass" :show-header="true" border empty-text="暂无扣补款明细" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column v-slot="{row}" :formatter="appGridFormatter.onEmpty('新')" label="#" prop="item.id" width="60">
        <app-array-editor-state :item="row"/>
        <span> {{ row.item.id }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="费用类型" width="200">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.name" :dictionary="bizDictionary.FeeType" clearable placeholder="请选择费用类型" @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.name"/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="扣补款类型" width="130">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.type" :dictionary="SysDictionary.SettlementRequestOrderFeeDetailType" @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="SysDictionary.SettlementRequestOrderFeeDetailType" :value="row.item.type"/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="right" label="费用" width="150">
        <rich-cell-editor v-if="row.isEditing && canEdit" v-model="row.item.fee" :is-editing="row.isEditing" :precision="2" type="number" @change="markChanged(row)"/>
        <span v-else :style="{color: row.item.type === SettlementRequestOrderFeeDetailType.DEDUCTION.name ? 'red' : row.item.type === SettlementRequestOrderFeeDetailType.ADDITION.name ? 'green' : 'blue'}">
          <span v-if="row.item.type === SettlementRequestOrderFeeDetailType.DEDUCTION.name">-</span>
          <span v-else-if="row.item.type === SettlementRequestOrderFeeDetailType.ADDITION.name">+</span>
          {{ row.item.fee != null ? utils.formatter.money(Math.abs(row.item.fee || 0), {currency: currency}) : '-' }}
        </span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="备注" min-width="300">
        <rich-cell-editor v-if="row.isEditing && canEdit" v-model="row.item.remark" :is-editing="row.isEditing" type="text" @change="markChanged(row)"/>
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
        <el-button-group>
          <el-button :disabled="row.isEditing || !canEdit" :icon="Edit" type="primary" @click="handleStartEdit(row)"/>
          <el-button :disabled="!canEdit" :icon="Delete" type="danger" @click="markDeleted(row)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {Back, Check, Delete, Document, Edit, Plus} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {SettlementRequestOrderFeeDetailDto} from "@/application/model/dto/SettlementRequestOrderFeeDetailDto"
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import type {PurchaseSettlementDto} from "@/application/model/dto/PurchaseSettlementDto"
import SettlementRequestOrderFeeDetailType from "@/application/model/enums/SettlementRequestOrderFeeDetailType.ts";
import SettlementRequestOrderStatus from "@/application/model/enums/SettlementRequestOrderStatus.ts";
import SettlementRequestStatus from "@/application/model/enums/SettlementRequestStatus.ts";
import type {SettlementRequestOrderUpdateFeeDetailsCommand} from "@/application/model/command/SettlementRequestOrderUpdateFeeDetailsCommand.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  settlementOrderId: number;
  settlementOrderItemId: number;
  bulkOrderId?: number;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const items = ref<SettlementRequestOrderFeeDetailDto[]>([])

const currentOrder = computed(() => {
  if (!props.settlementOrderId || !props.settlement?.orders) {
    return null;
  }
  return props.settlement.orders.find(order => order.id === props.settlementOrderId) || null;
});

const canEdit = computed(() => {
  return currentOrder.value?.status === SettlementRequestOrderStatus.UNSETTLED.name && props.settlement?.status !== SettlementRequestStatus.COMPLETED.name && props.settlement?.status !== SettlementRequestStatus.CANCEL.name;
});

const currency = computed(() => props.settlement?.currency || 'CNY')

const {
  markChanged,
  markDeleted,
  startEdit,
  addItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<SettlementRequestOrderFeeDetailDto>([])

const loadFeeDetails = async () => {
  if (!props.settlementOrderId) {
    initial([])
    return
  }
  try {
    const allFeeDetails = await purchaseSettlementApi.feeDetails(props.settlementOrderId)
    const filteredFeeDetails = allFeeDetails.filter(fee => fee.settlementOrderItemId === props.settlementOrderItemId)
    initial(filteredFeeDetails)
  } catch (error) {
    console.error('加载扣补款明细失败:', error)
    initial([])
  }
}

watch(() => props.settlementOrderItemId, () => {
  loadFeeDetails()
}, {immediate: true})

watch(() => props.settlementOrderId, () => {
  loadFeeDetails()
}, {immediate: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对扣补款明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  if (!props.settlement?.id || !props.settlementOrderId) {
    return
  }
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()

    if (editableItems && editableItems.length > 0) {
      for (let i = 0; i < editableItems.length; i++) {
        const editableItem = editableItems[i]
        if (editableItem.isDeleted) continue

        const item = editableItem.item
        if (!item.name || item.name.trim() === '') {
          Notifier.messageWarning(`第${i + 1}行：费用类型不能为空`)
          return
        }
        if (item.fee == null) {
          Notifier.messageWarning(`第${i + 1}行：费用不能为空`)
          return
        }
      }
    }

    if (deleted && deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null)
      if (ids.length > 0) {
        await purchaseSettlementApi.deleteOrderFeeDetails(props.settlement.id, props.settlementOrderId, ids)
      }
    }

    if (changed && changed.length > 0) {
      const command: SettlementRequestOrderUpdateFeeDetailsCommand = {
        settlementId: props.settlement.id,
        settlementOrderId: props.settlementOrderId,
        items: changed.map((item: SettlementRequestOrderFeeDetailDto) => ({
          id: item.id ?? undefined,
          settlementOrderItemId: props.settlementOrderItemId,
          bulkOrderId: item.bulkOrderId ?? props.bulkOrderId!,
          name: item.name!,
          type: item.type!,
          fee: item.fee!,
          remark: item.remark ?? undefined
        }))
      }
      await purchaseSettlementApi.saveOrderFeeDetails(command)
    }

    merge()
    Notifier.messageSuccess("扣补款明细已保存")
    await loadFeeDetails()
    emits('saved')
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存扣补款明细失败:', e)
      Notifier.messageError("保存失败: " + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleAdd = () => {
  const newFee: SettlementRequestOrderFeeDetailDto = {
    settlementOrderItemId: props.settlementOrderItemId,
    bulkOrderId: props.bulkOrderId,
    name: '',
    type: SettlementRequestOrderFeeDetailType.DEDUCTION.name,
    fee: 0,
    remark: ''
  }
  addItem(newFee)
  const newRow = editableItems.find((item: EditableItem<SettlementRequestOrderFeeDetailDto>) => !item.item.id && item.isNew)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleStartEdit = (row: EditableItem<SettlementRequestOrderFeeDetailDto>) => {
  startEdit(row)
}

const handleRowDblClick = (row: EditableItem<SettlementRequestOrderFeeDetailDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<SettlementRequestOrderFeeDetailDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>



