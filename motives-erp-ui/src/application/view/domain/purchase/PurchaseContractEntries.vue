<template>
  <div class="space-y-4">
    <app-panel title="采购条目" :icon="List">
      <el-table :data="entryList" border empty-text="暂无条目数据" native-scrollbar row-key="id" show-overflow-tooltip>
        <el-table-column label="订单信息" min-width="160" v-slot="{row}">
          <bulk-order-cell :bulk-order="row.bulkOrder"/>
        </el-table-column>
        <el-table-column label="物料信息" min-width="200" v-slot="{row}">
          <material-cell :material="row.material" show-composition :material-color="row.materialColor" :material-size="row.materialSize"/>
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
      </el-table>
    </app-panel>

  </div>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseContractEntryDto} from "@/application/model/dto/PurchaseContractEntryDto.ts";
import utils from "@/framework/util/Utils.ts";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemDefaults} from "@/application/common/const.ts";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";

const props = defineProps<{
  entryList?: Array<PurchaseContractEntryDto>;
  currency?: string;
}>()

const formatMoney = (amount?: number, currency?: string) => {
  if (amount == null) return '-';
  return utils.formatter.money(amount, {currency: currency || SystemDefaults.currency});
};

</script>

