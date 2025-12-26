<template>
  <app-panel title="其他费用" :icon="FileText">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAdd()" :disabled="!canEdit">新增</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无其他费用" :row-class-name="getRowClass" native-scrollbar row-key="item.id" show-overflow-tooltip @row-dblclick="handleRowDblClick">
      <el-table-column label="订单编号" width="220" v-slot="{row}">
        <el-select v-if="row.isEditing && canEdit" v-model="row.item.salesOrderId" filterable placeholder="请选择订单编号" style="width: 100%" @change="(value) => handleSalesOrderChange(row, value)">
          <el-option v-for="option in availableSalesOrderOptions" :key="option" :label="option.label" :value="option"/>
        </el-select>
        <sales-order-detail-link v-else-if="row.item.salesOrderNo" :no="row.item.salesOrderNo"/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户订单号" width="180" v-slot="{row}">
        <span>{{ row.item.salesOrder?.customerOrderNo || '-' }}{{ row.item.salesOrder?.customerOrderItemNo ? '-' + row.item.salesOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column label="订单款号" prop="item.salesOrder.styleNo" width="100"/>
      <el-table-column label="费用类型" width="120" align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && canEdit" v-model="row.item.feeType" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.feeType"/>
      </el-table-column>
      <el-table-column label="费用金额" width="120" align="right" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.otherFee" type="number" :precision="2" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.otherFee != null ? utils.formatter.money(row.item.otherFee, {currency: contract.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="费用说明" min-width="600" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit" v-model="row.item.otherFeeDesc" type="text" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.otherFeeDesc || '-' }}</span>
      </el-table-column>
      <el-table-column label="操作" width="150" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit" size="small"/>
          <el-button type="danger" :icon="Delete" @click="markDeleted(row)" :disabled="!canEdit" size="small"/>
        </el-button-group>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, toRefs, watch} from "vue";
import {Back, Check, Delete, Edit, FileText, Plus} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";
import type {PurchaseOtherFeeDto} from "@/application/model/dto/PurchaseOtherFeeDto.ts";
import purchaseContractApi from "@/application/api/purchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import purchaseContractUtils from "@/application/service/PurchaseContractService.ts";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type SalesOrderDto from "@/application/model/dto/SalesOrderDto.ts";
import type SalesOrderVo from "@/application/model/vo/SalesOrderVo.ts";

const props = defineProps<{
  contract: PurchaseContractDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const {contract} = toRefs(props)
const salesOrders = ref<SalesOrderDto[]>([])
const canEdit = computed(() => purchaseContractUtils.canEdit(contract))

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
} = useArrayEditor<PurchaseOtherFeeDto>([])

const loadOtherFees = async () => {
  if (!contract?.id) return
  try {
    loading.startLoading();
    const fees = await purchaseContractApi.listOtherFees(contract.id);
    initial(fees);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailableSalesOrders = async () => {
  if (!contract?.id) return
  try {
    salesOrders = await purchaseContractApi.listRelatedSalesOrders(contract.id);
  } catch (e) {
    console.error('加载可用订单编号失败:', e);
  }
};

const handleSalesOrderChange = (row: EditableItem<PurchaseOtherFeeDto>, orderId: number | null) => {
  const order = salesOrders.filter(x => x.id === orderId)[0];
  if (!order) {
    row.item.salesOrder = undefined
    markChanged(row)
    return
  }
  row.item.salesOrder = order as SalesOrderVo
  markChanged(row)
}

watch(() => contract?.id, (newId) => {
  if (newId) {
    loadOtherFees();
    loadAvailableSalesOrders();
  } else {
    initial([]);
  }
}, {immediate: true})

const cancelEdit = async () => {
  if (isAnyChange) {
    await Notifier.messageConfirm('您对其他费用有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading();
    const {deleted, changed} = getChangedItems();

    if (editableItems && editableItems.length > 0) {
      for (let i = 0; i < editableItems.length; i++) {
        const editableItem = editableItems[i];
        if (editableItem.isDeleted) continue;

        const item = editableItem.item;
        if (!item.salesOrderId) {
          Notifier.messageError(`第${i + 1}行：订单编号必填`)
          return
        }
        if (item.otherFee == null || item.otherFee < 0) {
          Notifier.messageError(`第${i + 1}行：其他费用必填且必须大于等于0`)
          return
        }
      }
    }

    if (deleted && deleted.length > 0) {
      for (const item of deleted) {
        if (item && item.id) {
          await purchaseContractApi.deleteOtherFee(item.id);
        }
      }
    }

    if (changed && changed.length > 0) {
      if (contract?.id) {
        for (const item of changed) {
          await purchaseContractApi.saveOtherFee(contract.id, item);
        }
      }
    }

    merge()
    Notifier.messageSuccess("其他费用已保存");
    emits('saved')
    await loadOtherFees()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存其他费用失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
}

const handleAdd = () => {
  const newFee: PurchaseOtherFeeDto = {
    salesOrderId: undefined,
    feeType: undefined,
    otherFee: undefined,
    otherFeeDesc: undefined
  }
  addItem(newFee)
  const newRow = editableItems.find(item => !item.item.id && item.item === newFee)
  if (newRow) {
    startEdit(newRow)
  }
}

const handleStartEdit = (row: EditableItem<PurchaseOtherFeeDto>) => {
  startEdit(row)
}

const handleRowDblClick = (row: EditableItem<PurchaseOtherFeeDto>) => {
  if (!row.isEditing && canEdit) {
    handleStartEdit(row)
  }
}

const getRowClass = ({row}: { row: EditableItem<PurchaseOtherFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>
