<template>
  <app-panel title="附加费用" :icon="FileText">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAdd()" :disabled="!canEdit">新增</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无附加费用" :row-class-name="getRowClass" row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick" >
      <el-table-column label="操作" width="60" align="center" v-slot="{row}">
        <app-array-editor-state :item="row"/>
      </el-table-column>
      <el-table-column label="费用类型"  align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.feeType"/>
      </el-table-column>
      <el-table-column label="费用金额"  align="right" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.amount" type="number" :precision="2" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.amount != null ? utils.formatter.money(row.item.amount, {currency: currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="备注" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.remark" type="text" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.remark || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit" />
          <el-button type="danger" :icon="Delete" @click="markDeleted(row)" :disabled="!canEdit" />
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, watch} from "vue";
import {Back, Check, Delete, Edit, FileText, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type ProductionContractItemFeeDto from "@/application/model/dto/ProductionContractItemFeeDto.ts";
import productionContractApi from "@/application/api/productionContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import productionContractUtils from "@/application/service/ProductionContractService.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto.ts";

const props = defineProps<{
  contract: ProductionContractDto;
  contractItemId: number;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const canEdit = computed(() => productionContractUtils.canEdit(props.contract))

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
} = useArrayEditor<ProductionContractItemFeeDto>([])

const currency = computed(() => props.contract?.paymentCurrency || 'CNY')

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
          await productionContractApi.deleteItemFee(props.contract.id, props.contractItemId, item.id)
        }
      }
    }

    if (changed && changed.length > 0) {
      if (props.contract?.id) {
        for (const item of changed) {
          item.productionContractItemId = props.contractItemId
          await productionContractApi.saveItemFee(props.contract.id, item)
        }
      }
    }

    merge()
    Notifier.messageSuccess("附加费用已保存")
    emits('saved')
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
  const newFee: ProductionContractItemFeeDto = {
    productionContractItemId: props.contractItemId,
    feeType: undefined,
    amount: undefined,
    remark: undefined
  }
  addItem(newFee)
  const newRow = editableItems.find(item => !item.item.id && item.item === newFee)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleStartEdit = (row: EditableItem<ProductionContractItemFeeDto>) => {
  startEdit(row)
}

const handleRowDblClick = (row: EditableItem<ProductionContractItemFeeDto>) => {
  if (!row.isEditing && canEdit.value) {
    handleStartEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<ProductionContractItemFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
