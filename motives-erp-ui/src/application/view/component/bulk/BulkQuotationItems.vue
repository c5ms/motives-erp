<template>
  <app-panel title="报价明细" :icon="TableFile">
    <template #buttons>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Edit" @click="startEditAll()" v-if="!isAnyEditing && BulkQuotationService.canEdit(quotation)">编辑</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="addNew()" v-if="BulkQuotationService.canEdit(quotation)">添加</el-button>
    </template>
    <el-table :data="editableItems" border empty-text="暂无报价明细" :row-class-name="getRowClass" @row-dblclick="handleRowDblClick" native-scrollbar>
      <el-table-column label="报价编号" prop="item.no" width="150"  v-slot="{row}" fixed="left">
        <span>{{ row.item.no || '-' }}</span>
      </el-table-column>
      <el-table-column label="颜色" prop="item.color" width="120"  v-slot="{row}" fixed="left">
        <inline-editor v-model="row.item.color" :is-editing="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="数量" prop="item.qty" width="80" align="right"  v-slot="{row}" :formatter="appGridFormatter.number()">
        <inline-editor v-model="row.item.qty" type="number" :precision="0" :is-editing="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="单件成本" prop="item.unitCost" width="90" align="right"  v-slot="{row}">
        <inline-editor v-if="row.isEditing && BulkQuotationService.canEdit(quotation)" v-model="row.item.unitCost" type="number" :precision="2" :is-editing="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="handleUnitCostChange(row)"/>
        <span v-else-if="row.item.unitCost && row.item.currency">{{ utils.formatter.money(row.item.unitCost, {currency: row.item.currency}) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="单件报价" prop="item.unitPrice" width="90" align="right"  v-slot="{row}">
        <inline-editor v-if="row.isEditing && BulkQuotationService.canEdit(quotation)" v-model="row.item.unitPrice" type="number" :precision="2" :is-editing="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="handleUnitPriceChange(row)"/>
        <span v-else-if="row.item.unitPrice && row.item.currency">{{ utils.formatter.money(row.item.unitPrice, {currency: row.item.currency}) }}</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="GP%" prop="item.gp" width="90" align="right"  v-slot="{row}">
        <span v-if="row.item.gp != null && !isNaN(row.item.gp)">{{ utils.formatter.number(row.item.gp, {digits: 2}) }}%</span>
        <span v-else>-</span>
      </el-table-column>
      <el-table-column label="币种" prop="item.currency" width="90" align="center"  v-slot="{row}">
        <app-dict-select v-model="row.item.currency" :dictionary="bizDictionary.Currency" v-if="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="markChanged(row)" placeholder="全部" clearable/>
        <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="row.item.currency"/>
      </el-table-column>
      <el-table-column label="返单" prop="item.isReturn" width="90" align="center"  v-slot="{row}">
        <input type="checkbox" v-model="row.item.isReturn" :disabled="!row.isEditing || !BulkQuotationService.canEdit(quotation)" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="价格条款" prop="item.incoterms" width="150" align="center"  v-slot="{row}">
        <app-dict-select v-model="row.item.incoterms" :dictionary="bizDictionary.Incoterms" v-if="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="markChanged(row)" placeholder="全部" clearable/>
        <app-dict-render v-else :dictionary="bizDictionary.Incoterms" :value="row.item.incoterms"/>
      </el-table-column>
      <el-table-column label="备注" prop="item.remark" min-width="140" align="left"  v-slot="{row}">
        <inline-editor v-model="row.item.remark" :is-editing="row.isEditing && BulkQuotationService.canEdit(quotation)" @change="markChanged(row)"/>
      </el-table-column>
      <el-table-column label="操作" width="160" align="center"  v-slot="{row,$index}" fixed="right">
        <app-array-editor-state :item="row"/>
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="startEdit(row)" :disabled="row.isEditing || !BulkQuotationService.canEdit(quotation)"/>
          <el-button type="primary" :icon="Copy" @click="copyOne($index,row.item)" :disabled="!BulkQuotationService.canEdit(quotation)"/>
          <el-button type="warning" :icon="Delete" @click="markDeleted(row)" :disabled="!BulkQuotationService.canEdit(quotation)"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {watch, toRefs} from "vue";
import {Back, Check, Copy, Delete, Edit, Plus, TableFile} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import quotationApi from "@/application/api/quotationApi.ts";
import BulkQuotationDto from "@/application/model/dto/BulkQuotationDto.ts";
import BulkQuotationItemDto from "@/application/model/dto/BulkQuotationItemDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import XEUtils from "xe-utils/ctor";
import AppArrayEditorState from "@/framework/component/AppArrayEditorState.vue";
import BulkQuotationService from "@/application/service/BulkQuotationService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import utils from "@/framework/util/Utils.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";

const props = defineProps<{
  quotation: BulkQuotationDto
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const {id, items} = toRefs(props.quotation)

const calculateGp = (item: BulkQuotationItemDto) => {
  if (item.unitPrice != null && item.unitCost != null && item.unitPrice > 0) {
    const gp = ((item.unitPrice - item.unitCost) / item.unitPrice) * 100
    item.gp = Number(gp.toFixed(2))
  } else {
    item.gp = undefined
  }
}

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  insertItem,
  restore,
  getChangedItems,
  merge,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<BulkQuotationItemDto>((items.value || []).map(item => {
  if (item.gp == null || isNaN(item.gp)) {
    calculateGp(item);
  }
  return item;
}))

watch(items, (newItems) => {
  if (newItems) {
    const itemsWithGp = newItems.map(item => {
      if (item.gp == null || isNaN(item.gp)) {
        calculateGp(item);
      }
      return item;
    });
    initial(itemsWithGp);
  }
}, {deep: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对报价明细有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading()

    const {deleted, changed} = getChangedItems()

    if (deleted.length > 0) {
      const ids = deleted.map(item => item!.id!).filter(id => id != null);
      await quotationApi.deleteItems(props.quotation.id!, ids)
    }

    if (changed.length > 0) {
      const savedItems = await quotationApi.saveItems(props.quotation.id!, changed);
      XEUtils.merge(changed!, savedItems)
    }

    emits('saved')
    merge()
    Notifier.messageSuccess("报价明细已保存")
  } catch (e) {
    console.error('保存报价明细失败:', e)
    Notifier.messageError("保存失败: " + (e as Error).message)
  } finally {
    loading.finishLoading();
  }
}

const addNew = () => {
  addItem({
    isReturn: false,
    currency: 'USD'
  } as BulkQuotationItemDto);
}

const copyOne = (idx: number, from: BulkQuotationItemDto) => {
  const cloned = XEUtils.clone(from, true) as BulkQuotationItemDto
  delete cloned.id
  delete cloned.version
  insertItem(idx + 1, cloned)
}

const handleUnitCostChange = (row: EditableItem<BulkQuotationItemDto>) => {
  calculateGp(row.item)
  markChanged(row)
}

const handleUnitPriceChange = (row: EditableItem<BulkQuotationItemDto>) => {
  calculateGp(row.item)
  markChanged(row)
}

const handleRowDblClick = (row: EditableItem<BulkQuotationItemDto>) => {
  if (BulkQuotationService.canEdit(props.quotation) && !row.isEditing) {
    startEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<BulkQuotationItemDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

