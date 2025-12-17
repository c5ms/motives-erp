<template>
  <div class="p-4">
    <app-panel title="加工明细" :icon="List">
      <template #buttons>
        <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing" :disabled="readonly">保存</el-button>
        <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing" :disabled="readonly">编辑</el-button>
        <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing" :disabled="readonly">取消</el-button>
      </template>

      <el-table :data="editableItems" border empty-text="暂无加工明细" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar :disabled="readonly">
        <el-table-column label="ID" width="80" prop="item.id" :formatter="appGridFormatter.onEmpty('新')" fixed="left" v-slot="{row}">
          <div class="flex justify-between">
            <span>{{ row.item.id }}</span>
            <app-array-editor-state :item="row"/>
          </div>
        </el-table-column>
        <el-table-column label="颜色" width="100" v-slot="{row}">
          <span v-if="row.item.salesOrderItem?.color">{{ row.item.salesOrderItem.color }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="尺码" width="80" v-slot="{row}">
          <span v-if="row.item.salesOrderItem?.size">{{ row.item.salesOrderItem.size }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="订单数量" width="100" v-slot="{row}" align="right">
          <span v-if="row.item.salesOrderItem?.totalQuantity">{{ row.item.salesOrderItem.totalQuantity }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="待排产数量" width="120" v-slot="{row}" align="right">
          <span v-if="row.item.productionRequirement?.schedulePending != null">{{ row.item.productionRequirement.schedulePending }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="加工数量" prop="item.quantity" width="150" align="right">
          <template #default="{row}">
            <inline-editor v-if="row.isEditing && !readonly" v-model="row.item.quantity" type="number" :precision="2" :min="0" :is-editing="row.isEditing" @change="handleDetailChange(row)"/>
            <span v-else>{{ row.item.quantity != null ? utils.formatter.number(row.item.quantity, {digits: 2}) : '-' }}</span>
          </template>
        </el-table-column>
      </el-table>
    </app-panel>
  </div>
</template>

<script setup lang="ts">
import {computed, watch} from "vue";
import {Back, Check, Edit, List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {ProductionOrderItemDto} from "@/application/model/dto/ProductionOrderItemDto";
import type {ProductionOrderDetailDto} from "@/application/model/dto/ProductionOrderDetailDto";
import productionOrderApi from "@/application/api/productionOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  item: ProductionOrderItemDto | null;
  readonly?: boolean;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])

const readonly = computed(() => props.readonly ?? false)

const {
  markChanged,
  startEdit,
  startEditAll,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<ProductionOrderDetailDto>([])

const loadDetails = async () => {
  if (!props.item?.details) return
  try {
    loading.startLoading();
    initial([...props.item.details]);
  } finally {
    loading.finishLoading();
  }
};

watch(() => props.item, (newItem) => {
  if (newItem) {
    loadDetails()
  } else {
    initial([])
  }
}, {immediate: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对加工明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()
    const {changed} = getChangedItems()

    if (changed.length === 0) {
      merge()
      Notifier.messageWarning('没有需要保存的更改')
      return
    }

    if (!props.item?.id) {
      Notifier.messageError('加工项ID不存在')
      return
    }

    for (let i = 0; i < editableItems.length; i++) {
      const detail = editableItems[i].item;
      if (detail.quantity == null || detail.quantity < 0) {
        Notifier.messageError(`第${i + 1}行：加工数量必填且必须大于等于0`)
        return
      }
    }

    const itemDto: ProductionOrderItemDto = {
      ...props.item,
      details: editableItems.map(editable => editable.item)
    }
    const savedItem = await productionOrderApi.saveItem(itemDto)
    XEUtils.merge(changed!, savedItem.details || [])
    Notifier.messageSuccess('保存成功')
    merge()
    emits('saved')
  } catch (e) {
    console.error('保存加工明细失败:', e)
    Notifier.messageError('保存失败')
  } finally {
    loading.finishLoading()
  }
}

const handleRowDblClick = (row: EditableItem<ProductionOrderDetailDto>) => {
  if (!readonly.value) {
    startEdit(row)
  }
}

const handleDetailChange = (row: EditableItem<ProductionOrderDetailDto>) => {
  markChanged(row)
}

const getRowClass = ({row}: { row: EditableItem<ProductionOrderDetailDto> }) => {
  if (row.isEditing) return 'editing-row'
  if (row.isChanged) return 'changed-row'
  if (row.isDeleted) return 'deleted-row'
  return ''
}

</script>
