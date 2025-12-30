<template>
  <app-panel title="扣补款列表" :icon="FileText">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAdd()" :disabled="!canEdit">新增</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>
    <el-table :data="editableItems || []" border empty-text="暂无扣补款明细" :row-class-name="getRowClass" native-scrollbar row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick" size="small" :show-header="true">
      <el-table-column label="#" width="60" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" v-slot="{row}">
        <app-array-editor-state :item="row"/>
        <span> {{ row.item.id }}</span>
      </el-table-column>
      <el-table-column label="费用类型" width="200" align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.name" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.name"/>
      </el-table-column>
      <el-table-column label="扣补款类型" width="120" align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.type" :dictionary="SysDictionary.SettlementOrderFeeDetailType" @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="SysDictionary.SettlementOrderFeeDetailType" :value="row.item.type"/>
      </el-table-column>
      <el-table-column label="费用" width="150" align="right" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.fee" type="number" :precision="2" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else :style="{color: row.item.type === SettlementOrderFeeDetailType.DEDUCTION.name ? 'red' : row.item.type === SettlementOrderFeeDetailType.ADDITION.name ? 'green' : 'blue'}">
          <span v-if="row.item.type === SettlementOrderFeeDetailType.DEDUCTION.name">-</span>
          <span v-else-if="row.item.type === SettlementOrderFeeDetailType.ADDITION.name">+</span>
          {{row.item.fee != null ? utils.formatter.money(Math.abs(row.item.fee || 0), {currency: currency}) : '-'}}
        </span>
      </el-table-column>
      <el-table-column label="备注" min-width="300" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.remark" type="text" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit" size="small"/>
          <el-button type="danger" :icon="Delete" @click="markDeleted(row)" :disabled="!canEdit" size="small"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, watch, ref} from "vue";
import {Back, Check, Delete, Edit, FileText, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type SettlementOrderFeeDetailDto from "@/application/model/dto/SettlementOrderFeeDetailDto";
import purchaseSettlementApi from "@/application/api/purchaseSettlementApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import type PurchaseSettlementDto from "@/application/model/dto/PurchaseSettlementDto";
import SettlementOrderFeeDetailType from "@/application/model/enums/SettlementOrderFeeDetailType.ts";
import SettlementOrderStatus from "@/application/model/enums/SettlementOrderStatus.ts";
import SettlementStatus from "@/application/model/enums/SettlementStatus.ts";
import type SettlementOrderFeeDetailsCommand from "@/application/model/command/SettlementOrderFeeDetailsCommand.ts";

const props = defineProps<{
  settlement: PurchaseSettlementDto;
  settlementOrderId: number;
  settlementOrderItemId: number;
  bulkOrderId?: number;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const items = ref<SettlementOrderFeeDetailDto[]>([])

const currentOrder = computed(() => {
  if (!props.settlementOrderId || !props.settlement?.orders) {
    return null;
  }
  return props.settlement.orders.find(order => order.id === props.settlementOrderId) || null;
});

const canEdit = computed(() => {
  return currentOrder.value?.status === SettlementOrderStatus.UNSETTLED.name && props.settlement?.status !== SettlementStatus.COMPLETED.name && props.settlement?.status !== SettlementStatus.CANCEL.name;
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
} = useArrayEditor<SettlementOrderFeeDetailDto>([])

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
      const command: SettlementOrderFeeDetailsCommand = {
        settlementId: props.settlement.id,
        settlementOrderId: props.settlementOrderId,
        items: changed.map((item: SettlementOrderFeeDetailDto) => ({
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
  const newFee: SettlementOrderFeeDetailDto = {
    settlementOrderItemId: props.settlementOrderItemId,
    bulkOrderId: props.bulkOrderId,
    name: '',
    type: SettlementOrderFeeDetailType.DEDUCTION.name,
    fee: 0,
    remark: ''
  }
  addItem(newFee)
  const newRow = editableItems.find((item: EditableItem<SettlementOrderFeeDetailDto>) => !item.item.id && item.isNew)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleStartEdit = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  startEdit(row)
}

const handleRowDblClick = (row: EditableItem<SettlementOrderFeeDetailDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<SettlementOrderFeeDetailDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>



