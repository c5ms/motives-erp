<template>
  <div class="space-y-4">
    <app-panel :icon="List" title="采购条目">
      <el-table :data="entryList" border empty-text="暂无条目数据" row-key="id" show-overflow-tooltip>
        <el-table-column v-slot="{row}" label="业务" min-width="200">
          <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" show-biz-type border/>
          <material-preparation-cell v-if="row.preparation" :preparation="row.preparation as any" border/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="物料信息" min-width="260">
          <material-cell :columns="4" :material="row.material" show-main show-others border/>
        </el-table-column>
        <el-table-column v-slot="{row}" label="数量/交期" width="180">
          <div class="rich-cell-box">
            <div class="flex items-center justify-between ">
              <div class="flex flex-col space-y-1">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">数量：</span>
                  <span class="text-gray-800 font-semibold">
                  {{ utils.formatter.number(row.quantity, {digits: 2}) || '-' }}
                  {{ BizDictionary.MaterialUnit.findLabel(row.material.purchaseUnit) }}
                </span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">交期：</span>
                  <span class="text-gray-800">
                  {{ row.deliveryDate ? utils.formatter.date(row.deliveryDate) : '-' }}
                </span>
                </div>
              </div>
            </div>
          </div>
        </el-table-column>
        <el-table-column v-slot="{row}" label="单价/总金额" width="180">
          <div class="rich-cell-box">
            <div class="flex items-center justify-between ">
              <div class="flex flex-col space-y-1">
                <div class="flex items-center  space-x-1">
                  <span class="text-gray-500">单价：</span>
                  <span class="text-gray-800 font-semibold">
                  {{ formatMoney(row.unitPrice, props.currency) }}
                  {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
                  /
                  {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}
                </span>
                </div>
                <div class="flex items-center  space-x-1">
                  <span class="text-gray-500">总额：</span>
                  <span class="font-bold text-orange-600">
                  {{ row.totalAmountWithTax ? formatMoney(row.totalAmountWithTax, props.currency) : '-' }}
                  {{ BizDictionary.Currency.findLabel(props.currency || SystemDefaults.currency) || props.currency || SystemDefaults.currency }}
                </span>
                </div>
              </div>
            </div>
          </div>
        </el-table-column>
        <el-table-column v-slot="{row}" label="收料工厂" min-width="130">
          <div class="rich-cell-box">
          <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory"/>
          </div>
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
        <el-table-column v-slot="{row, $index}" label="联系人" min-width="130">
          <el-input v-if="isEditing" v-model.trim="editingData[$index].contactName" clearable maxlength="100" size="small"/>
          <span v-else>{{ row.contactName || '-' }}</span>
        </el-table-column>
        <el-table-column v-slot="{row, $index}" label="联系电话" min-width="130">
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
import type {MaterialPurchaseContractEntryDto} from "@/application/model/dto/MaterialPurchaseContractEntryDto.ts";
import type {MaterialPurchaseContractReceiveFactoryDto} from "@/application/model/dto/MaterialPurchaseContractReceiveFactoryDto.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemDefaults} from "@/application/common/const.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import MaterialPreparationCell from "@/application/view/support/cell/MaterialPreparationCell.vue";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {ref} from "vue";

const props = defineProps<{
  entryList?: Array<MaterialPurchaseContractEntryDto>;
  currency?: string;
  receiveFactoryList?: Array<MaterialPurchaseContractReceiveFactoryDto>;
  contractId?: number;
  canEdit?: boolean;
}>()

const emits = defineEmits(['saved'])

const isEditing = ref(false)
const isSaving = ref(false)
const editingData = ref<MaterialPurchaseContractReceiveFactoryDto[]>([])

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
    await materialPurchaseContractApi.saveReceiveFactories(props.contractId, editingData.value)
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

