<template>
  <div class="space-y-4">
    <app-panel :icon="List" title="采购条目">
      <el-table :data="entryList" border cell-class-name="rich-cell" empty-text="暂无条目数据" row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{row}" label="订单信息" min-width="160">
          <bulk-order-cell :bulk-order="row.bulkOrder"/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料信息" min-width="200">
          <material-cell :columns="2" :material="row.material" show-color show-header show-spec/>
        </el-table-column>
        <el-table-column v-slot="{row}" align="right" label="采购数量" min-width="150">
          <div v-if="row.quantity != null && row.unitPrice != null && row.material?.purchaseUnit" class="text-right">
            <div class="font-semibold">
              {{ utils.formatter.number(row.quantity, {digits: 2}) || '' }}
              {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) || row.material.purchaseUnit }}
            </div>
            <div class="text-xs text-gray-500">
              {{ row.unitPrice ? formatMoney(row.unitPrice, props.currency) : '' }}
              {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
              /
              {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) || row.material.purchaseUnit }}
            </div>
            <div class="text-xs text-orange-500">
              <span>共计：</span>
              {{ row.totalAmountWithTax ? formatMoney(row.totalAmountWithTax, props.currency) : '' }}
              {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
            </div>
            <div class="text-xs text-gray-500">
              <span v-if="row.deliveryDate">交期：{{ utils.formatter.date(row.deliveryDate) }}</span>
            </div>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row}" label="收料工厂" min-width="120">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel :icon="FactoryBuilding" title="收料工厂">
      <template #buttons>
        <el-button v-if="canEdit" :icon="Edit" type="primary" @click="handleEdit">编辑</el-button>
        <el-button v-if="isEditing" :icon="Check" :loading="isSaving" type="success" @click="handleSave">保存</el-button>
        <el-button v-if="isEditing" :icon="Close" @click="handleCancel">取消</el-button>
      </template>
      <el-table :data="receiveFactoryList" border empty-text="暂无收料工厂数据" row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{row}" label="工厂" min-width="200">
          <factory-cell v-if="row.factory" :factory="row.factory"/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column v-slot="{row, $index}" label="联系人" min-width="120">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].contactName" clearable maxlength="100" size="small"/>
          <span v-else>{{ row.contactName || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row, $index}" label="联系电话" min-width="120">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].contactPhone" clearable maxlength="50" size="small"/>
          <span v-else>{{ row.contactPhone || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row, $index}" label="地址" min-width="200">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].address" clearable maxlength="500" size="small"/>
          <span v-else>{{ row.address || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row, $index}" label="备注" min-width="200">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].remark" clearable maxlength="500" size="small"/>
          <span v-else>{{ row.remark || '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

  </div>
</template>

<script lang="ts" setup>
import {Check, Close, Edit, FactoryBuilding, List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractEntryDto} from "@/application/model/dto/PurchaseContractEntryDto.ts";
import type {PurchaseContractReceiveFactoryDto} from "@/application/model/dto/PurchaseContractReceiveFactoryDto.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemDefaults} from "@/application/common/const.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import purchaseContractApi from "@/application/api/purchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {ref} from "vue";

const props = defineProps<{
  entryList?: Array<PurchaseContractEntryDto>;
  currency?: string;
  receiveFactoryList?: Array<PurchaseContractReceiveFactoryDto>;
  contractId?: number;
  canEdit?: boolean;
}>()

const emits = defineEmits(['saved'])

const isEditing = ref(false)
const isSaving = ref(false)
const editingData = ref<PurchaseContractReceiveFactoryDto[]>([])

const handleEdit = () => {
  editingData.value = props.receiveFactoryList ? props.receiveFactoryList.map(item => ({...item})) : []
  isEditing.value = true
}

const handleCancel = () => {
  isEditing.value = false
  editingData.value = []
}

const handleSave = async () => {
  if (!props.contractId) {
    Notifier.messageWarning('合同ID不能为空')
    return
  }
  try {
    isSaving.value = true
    await purchaseContractApi.saveReceiveFactories(props.contractId, editingData.value)
    Notifier.messageSuccess('收料工厂信息已保存')
    isEditing.value = false
    emits('saved')
  } catch (e) {
    Notifier.messageError((e as Error).message || '保存失败')
  } finally {
    isSaving.value = false
  }
}

const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency || SystemDefaults.currency});
};

</script>

