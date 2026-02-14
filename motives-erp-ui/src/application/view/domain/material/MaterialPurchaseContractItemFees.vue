<template>
  <app-panel :icon="FileText" title="附加费用">
    <template #buttons>
      <el-button :disabled="!canEdit" :icon="Plus" :loading="loading.isLoading" type="primary" @click="handleAdd()">新增</el-button>
      <el-button v-if="isAnyEditing" :icon="Check" :loading="loading.isLoading" type="success" @click="saveAll()">保存</el-button>
      <el-button v-if="isAnyEditing" :icon="Back" :loading="loading.isLoading" type="primary" @click="cancelEdit()">取消</el-button>
    </template>
    <el-table  :data="editableItems" :row-class-name="getRowClass" border empty-text="暂无附加费用" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column v-slot="{row}" align="center" label="操作" width="60">
        <app-array-editor-state :item="row"/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="center" label="费用类型">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="bizDictionary.FeeType" clearable placeholder="请选择费用类型" @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.feeType"/>
      </el-table-column>
      <el-table-column v-slot="{row}" align="right" label="费用金额">
        <rich-cell-editor v-if="row.isEditing && canEdit" v-model="row.item.amount" :is-editing="row.isEditing" :precision="2" type="number" @change="markChanged(row)"/>
        <span v-else>{{ row.item.amount != null ? utils.formatter.money(row.item.amount, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column v-slot="{row}" label="备注">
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
import {computed, watch} from "vue";
import {Back, Check, Delete, Edit, FileText, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseContractItemFeeDto} from "@/application/model/dto/MaterialPurchaseContractItemFeeDto.ts";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import RichCellEditor from "@/application/view/common/RichCellEditor.vue";
import utils from "@/framework/util/Utils.ts";
import purchaseContractUtils from "@/application/service/MaterialPurchaseContractService.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";

const props = defineProps<{
  contract: MaterialPurchaseContractDto;
  contractItemId: number;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const canEdit = computed(() => purchaseContractUtils.canEdit(props.contract))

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
} = useArrayEditor<MaterialPurchaseContractItemFeeDto>([])

const currency = computed(() => props.contract?.currency || 'CNY')

const loadExtraFees = async () => {
  if (!props.contractItemId) {
    initial([])
    return
  }
  const item = props.contract?.items?.find(i => i.id === props.contractItemId)
  if (item?.fees) {
    initial(item.fees)
  } else {
    initial([])
  }
}

watch(() => props.contractItemId, () => {
  loadExtraFees()
}, {immediate: true})

watch(() => props.contract?.items, () => {
  loadExtraFees()
}, {deep: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对附加费用有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {deleted, changed} = getChangedItems()

    if (editableItems && editableItems.length > 0) {
      for (let i = 0; i < editableItems.length; i++) {
        const editableItem = editableItems[i]
        if (editableItem.isDeleted) continue

        const item = editableItem.item
        if (item.amount == null || item.amount < 0) {
          Notifier.messageError(`第${i + 1}行：附加费用必填且必须大于等于0`)
          return
        }
      }
    }

    if (deleted && deleted.length > 0) {
      for (const item of deleted) {
        if (item && item.id && props.contract?.id) {
          await materialPurchaseContractApi.deleteItemFee(props.contract.id, props.contractItemId, item.id)
        }
      }
    }

    if (changed && changed.length > 0) {
      if (props.contract?.id) {
        for (const item of changed) {
          item.purchaseContractItemId = props.contractItemId
          await materialPurchaseContractApi.saveItemFee(props.contract.id, item)
        }
      }
    }

    merge()
    Notifier.messageSuccess("附加费用已保存")
    emits('saved')
    await loadExtraFees()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存附加费用失败:', e)
      Notifier.messageError("保存失败: " + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleAdd = () => {
  const newFee: MaterialPurchaseContractItemFeeDto = {
    purchaseContractItemId: props.contractItemId,
    feeType: undefined,
    amount: undefined,
    remark: undefined
  }
  addItem(newFee)
  const newRow = editableItems.value.find(item => !item.item.id && item.item === newFee)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleStartEdit = (row: EditableItem<MaterialPurchaseContractItemFeeDto>) => {
  startEdit(row)
}

const handleRowDblClick = (row: EditableItem<MaterialPurchaseContractItemFeeDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseContractItemFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

