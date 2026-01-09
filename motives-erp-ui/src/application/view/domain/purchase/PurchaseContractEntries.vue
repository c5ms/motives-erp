<template>
  <div class="space-y-4">
    <app-panel title="采购条目" :icon="List">
      <el-table :data="entryList" border empty-text="暂无条目数据" native-scrollbar row-key="id" show-overflow-tooltip>
        <el-table-column label="订单信息" min-width="160" v-slot="{row}">
          <bulk-order-cell :bulk-order="row.bulkOrder"/>
        </el-table-column>
        <el-table-column label="物料信息" min-width="200" v-slot="{row}">
          <material-cell :material="row.material" show-composition />
        </el-table-column>
        <el-table-column label="规格信息" min-width="140" v-slot="{row}">
          <div class="h-[5em]">
            <div class="font-semibold">
              <span>颜色：</span>
              <span>
                {{ row.materialColor }}
              </span>
            </div>
            <div class="font-semibold">
              <span>尺码：</span>
              <span>{{ row.materialSize }}</span>
            </div>
          </div>
        </el-table-column>
        <el-table-column label="采购数量" min-width="150" align="right" v-slot="{row}">
          <div v-if="row.quantity != null && row.unitPrice != null && row.material?.purchaseUnit" class="h-[4em] text-right">
            <div class="font-semibold">
              {{ utils.formatter.number(row.quantity, {digits: 2}) || '' }}
              {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
            </div>
            <div class="text-xs text-gray-500">
              {{ row.unitPrice ? formatMoney(row.unitPrice, props.currency) : '' }}
              {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
              /
              {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
            </div>
            <div class="text-xs text-orange-500">
              <span>共计：</span>
              {{ row.totalAmountWithTax ? formatMoney(row.totalAmountWithTax, props.currency) : '' }}
              {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
            </div>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="收料工厂" min-width="120" v-slot="{row}">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
          <span v-if="row.deliveryDate">{{ utils.formatter.date(row.deliveryDate) }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

    <app-panel title="收料工厂" :icon="FactoryBuilding">
      <template #buttons>
        <el-button v-if="canEdit" :icon="Edit" type="primary" @click="handleEdit">编辑</el-button>
        <el-button v-if="isEditing" :icon="Check" type="success" @click="handleSave" :loading="isSaving">保存</el-button>
        <el-button v-if="isEditing" :icon="Close" @click="handleCancel">取消</el-button>
      </template>
      <el-table :data="receiveFactoryList" border empty-text="暂无收料工厂数据" native-scrollbar row-key="id" show-overflow-tooltip>
        <el-table-column label="工厂" min-width="200" v-slot="{row}">
          <factory-cell v-if="row.factory" :factory="row.factory"/>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="联系人" min-width="120" v-slot="{row, $index}">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].contactName" maxlength="100" clearable size="small"/>
          <span v-else>{{ row.contactName || '-' }}</span>
        </el-table-column>
        <el-table-column label="联系电话" min-width="120" v-slot="{row, $index}">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].contactPhone" maxlength="50" clearable size="small"/>
          <span v-else>{{ row.contactPhone || '-' }}</span>
        </el-table-column>
        <el-table-column label="地址" min-width="200" v-slot="{row, $index}">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].address" maxlength="500" clearable size="small"/>
          <span v-else>{{ row.address || '-' }}</span>
        </el-table-column>
        <el-table-column label="备注" min-width="200" v-slot="{row, $index}">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].remark" maxlength="500" clearable size="small"/>
          <span v-else>{{ row.remark || '-' }}</span>
        </el-table-column>
      </el-table>
    </app-panel>

  </div>
</template>

<script setup lang="ts">
import {FactoryBuilding, List} from "@icon-park/vue-next";
import {Check, Close, Edit} from "@icon-park/vue-next";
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

