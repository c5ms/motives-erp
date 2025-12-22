<template>
  <app-panel title="其他费用" :icon="FileText">
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Plus" @click="handleAdd()" :disabled="!canEdit">新增</el-button>
      <el-button type="success" :loading="loading.isLoading" :icon="Check" @click="saveAll()" v-if="isAnyEditing">保存</el-button>
      <el-button type="primary" :loading="loading.isLoading" :icon="Back" @click="cancelEdit()" v-if="isAnyEditing">取消</el-button>
    </template>

    <el-table :data="editableItems" border empty-text="暂无其他费用" :row-class-name="getRowClass" native-scrollbar row-key="item.id" show-overflow-tooltip>
      <el-table-column label="订单编号" prop="item.salesOrderNo" width="120" v-slot="{row}">
        <sales-order-detail-link v-if="row.item.salesOrderNo" :no="row.item.salesOrderNo"/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="费用类型" prop="item.feeType" width="120" align="center" v-slot="{row}">
        <app-dict-select v-if="row.isEditing && canEdit && row.item.status !== 'EFFECTIVE'" v-model="row.item.feeType" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable @change="markChanged(row)"/>
        <app-dict-render v-else :dictionary="bizDictionary.FeeType" :value="row.item.feeType"/>
      </el-table-column>
      <el-table-column label="其他费用" prop="item.otherFee" width="120" align="right" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit && row.item.status !== 'EFFECTIVE'" v-model="row.item.otherFee" type="number" :precision="2" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.otherFee != null ? utils.formatter.money(row.item.otherFee, {currency: order.currency}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="费用说明" prop="item.otherFeeDesc" width="600" v-slot="{row}">
        <inline-editor v-if="row.isEditing && canEdit && row.item.status !== 'EFFECTIVE'" v-model="row.item.otherFeeDesc" type="text" :is-editing="row.isEditing" @change="markChanged(row)"/>
        <span v-else>{{ row.item.otherFeeDesc || '-' }}</span>
      </el-table-column>
      <el-table-column label="状态" prop="item.status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOtherFeeStatus)"/>
      <el-table-column label="操作" width="300" align="center" fixed="right" v-slot="{row}">
        <el-button-group>
          <el-button type="primary" :icon="Edit" @click="handleStartEdit(row)" :disabled="row.isEditing || !canEdit || row.item.status === 'EFFECTIVE'" size="small">编辑</el-button>
          <el-button type="success" :icon="Check" @click="handleSubmit(row)" :disabled="row.item.status === 'EFFECTIVE' || !canEdit" size="small">提交</el-button>
          <el-button type="warning" :icon="Undo" @click="handleRevoke(row)" :disabled="row.item.status !== 'EFFECTIVE' || !canEdit" size="small">撤销</el-button>
          <el-button type="danger" :icon="Delete" @click="markDeleted(row)" :disabled="!canEdit || row.item.status === 'EFFECTIVE'" size="small">删除</el-button>
        </el-button-group>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAddDialog" title="新增其他费用" width="600px" :close-on-click-modal="false" :close-on-press-escape="false">
      <el-form ref="addForm" :model="newFee" label-width="8em" :rules="addFormRules">
        <el-form-item label="订单编号" prop="salesOrderId" :rules="[{required: true, message: '订单编号必填'}]">
          <el-select v-model="newFee.salesOrderId" placeholder="请选择订单编号" filterable style="width: 100%">
            <el-option v-for="option in availableSalesOrderOptions" :key="option.value" :label="option.label" :value="option.value"/>
          </el-select>
        </el-form-item>
        <el-form-item label="费用类型" prop="feeType">
          <app-dict-select v-model="newFee.feeType" :dictionary="bizDictionary.FeeType" placeholder="请选择费用类型" clearable/>
        </el-form-item>
        <el-form-item label="其他费用" prop="otherFee" :rules="[{required: true, message: '其他费用必填'}, {type: 'number', min: 0, message: '其他费用必须大于等于0'}]">
          <el-input-number v-model="newFee.otherFee" :precision="2" :min="0" :controls="false" style="width: 100%"/>
        </el-form-item>
        <el-form-item label="费用说明" prop="otherFeeDesc">
          <el-input v-model.trim="newFee.otherFeeDesc" type="textarea" :rows="3" maxlength="500" clearable/>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAdd()" :loading="loading.isLoading">确定</el-button>
      </template>
    </el-dialog>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, ref, toRefs, watch} from "vue";
import {Back, Check, Delete, Edit, FileText, Plus, Undo} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import type {MaterialPurchaseOtherFeeDto} from "@/application/model/dto/MaterialPurchaseOtherFeeDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import {EditableItem, useArrayEditor} from "@/framework/util/useArrayEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import InlineEditor from "@/application/view/component/common/InlineEditor.vue";
import utils from "@/framework/util/Utils.ts";
import materialPurchaseOrderUtils from "@/application/service/MaterialPurchaseOrderService.ts";
import SalesOrderDetailLink from "@/application/view/component/order/SalesOrderDetailLink.vue";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  order: MaterialPurchaseOrderDto;
}>()

const loading = useLoading()
const emits = defineEmits(['saved'])
const {order} = toRefs(props)
const canEdit = computed(() => materialPurchaseOrderUtils.canEdit(order.value))
const showAddDialog = ref(false)
const addForm = ref<FormInstance>()
const availableSalesOrderOptions = ref<Array<{label: string, value: number}>>([])

const {
  markChanged,
  markDeleted,
  startEdit,
  startEditAll,
  addItem,
  getChangedItems,
  merge,
  restore,
  initial,
  editableItems,
  isAnyEditing,
  isAnyChange
} = useArrayEditor<MaterialPurchaseOtherFeeDto>([])

const newFee = ref<MaterialPurchaseOtherFeeDto>({
  salesOrderId: undefined,
  feeType: undefined,
  otherFee: undefined,
  otherFeeDesc: undefined
})

const addFormRules = {
  salesOrderId: [{required: true, message: '订单编号必填', trigger: 'change'}],
  otherFee: [{required: true, message: '其他费用必填', trigger: 'blur'}, {type: 'number', min: 0, message: '其他费用必须大于等于0', trigger: 'blur'}]
}

const loadOtherFees = async () => {
  if (!order.value?.id) return
  try {
    loading.startLoading();
    const fees = await materialPurchaseOrderApi.listOtherFees(order.value.id);
    initial(fees);
  } finally {
    loading.finishLoading();
  }
};

const loadAvailableSalesOrders = async () => {
  if (!order.value?.id) return
  try {
    const salesOrderIds = await materialPurchaseOrderApi.listAvailableSalesOrderIds(order.value.id);
    const options = await Promise.all(salesOrderIds.map(async (id) => {
      try {
        const salesOrder = await salesOrderApi.getById(id);
        return {
          label: salesOrder?.no || `订单ID: ${id}`,
          value: id
        };
      } catch {
        return {
          label: `订单ID: ${id}`,
          value: id
        };
      }
    }));
    availableSalesOrderOptions.value = options;
  } catch (e) {
    console.error('加载可用订单编号失败:', e);
  }
};

watch(() => order.value?.id, (newId) => {
  if (newId) {
    loadOtherFees();
    loadAvailableSalesOrders();
  } else {
    initial([]);
  }
}, {immediate: true})

const cancelEdit = async () => {
  if (isAnyChange.value) {
    await Notifier.messageConfirm('您对其他费用有更改未保存，您确认要取消编辑吗？')
  }
  restore()
}

const saveAll = async () => {
  try {
    loading.startLoading();
    const {deleted, changed} = getChangedItems();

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

    if (deleted.length > 0) {
      for (const item of deleted) {
        if (item.id) {
          await materialPurchaseOrderApi.deleteOtherFee(item.id);
        }
      }
    }

    if (changed.length > 0) {
      if (order.value?.id) {
        for (const item of changed) {
          await materialPurchaseOrderApi.saveOtherFee(order.value.id, item);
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
  newFee.value = {
    salesOrderId: undefined,
    feeType: undefined,
    otherFee: undefined,
    otherFeeDesc: undefined
  }
  showAddDialog.value = true
}

const handleConfirmAdd = async () => {
  if (!addForm.value) return
  try {
    await addForm.value.validate()
    if (!order.value?.id) {
      Notifier.messageWarning('采购单ID不存在')
      return
    }
    loading.startLoading()
    const saved = await materialPurchaseOrderApi.saveOtherFee(order.value.id, newFee.value)
    addItem(saved)
    showAddDialog.value = false
    Notifier.messageSuccess('其他费用已添加')
    await loadOtherFees()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('添加其他费用失败:', e)
      Notifier.messageError('添加失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleSubmit = async (row: EditableItem<MaterialPurchaseOtherFeeDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存该费用')
    return
  }
  try {
    await Notifier.messageConfirm('确认提交该其他费用吗？')
    loading.startLoading()
    const submitted = await materialPurchaseOrderApi.submitOtherFee(row.item.id)
    row.item.status = submitted.status
    Notifier.messageSuccess('其他费用提交成功')
    await loadOtherFees()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交其他费用失败:', e)
      Notifier.messageError('提交失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleRevoke = async (row: EditableItem<MaterialPurchaseOtherFeeDto>) => {
  if (!row.item.id) {
    Notifier.messageWarning('请先保存该费用')
    return
  }
  try {
    await Notifier.messageConfirm('确认撤销该其他费用吗？')
    loading.startLoading()
    const revoked = await materialPurchaseOrderApi.revokeOtherFee(row.item.id)
    row.item.status = revoked.status
    Notifier.messageSuccess('其他费用撤销成功')
    await loadOtherFees()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('撤销其他费用失败:', e)
      Notifier.messageError('撤销失败: ' + (e as Error).message)
    }
  } finally {
    loading.finishLoading()
  }
}

const handleStartEdit = (row: EditableItem<MaterialPurchaseOtherFeeDto>) => {
  if (row.item.status === 'EFFECTIVE') {
    Notifier.messageWarning('已提交的其他费用无法编辑，请先撤销')
    return
  }
  startEdit(row)
}

const handleStartEditAll = () => {
  const hasEffectiveItems = editableItems.value.some(item => item.item.status === 'EFFECTIVE')
  if (hasEffectiveItems) {
    Notifier.messageWarning('存在已提交的其他费用，无法批量编辑，请先撤销已提交的费用')
    return
  }
  editableItems.value.forEach(item => {
    if (item.item.status !== 'EFFECTIVE' && !item.isDeleted) {
      startEdit(item)
    }
  })
}

const getRowClass = ({row}: { row: EditableItem<MaterialPurchaseOtherFeeDto> }) => {
  return row.isDeleted ? 'text-gray-300 line-through' : ''
}
</script>

