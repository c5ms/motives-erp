<template>
  <div class="space-y-4">
    <app-panel title="采购条目" :icon="List">
      <el-table :data="entryList" border empty-text="暂无条目数据" native-scrollbar row-key="id" show-overflow-tooltip :showHeader="false">

        <el-table-column label="订单" min-width="300" v-slot="{row}">
          <bulk-order-summary :bulk-order="row.bulkOrder"/>
        </el-table-column>
        <el-table-column label="品名" min-width="220" align="left" v-slot="{row}">
          <div v-if="row.material" class="text-sm space-y-0.5 grid grid-cols-1">
            <div><span class="text-gray-600 ">品名：</span>
              <span class="text-blue-700 font-semibold">{{ row.material.name || '' }} </span>
              <span> {{ row.material.supplierProductNo || '' }} </span>
            </div>
            <div><span class="text-gray-600">开票品名：</span>{{ row.material.invoiceName || '' }}</div>
            <div><span class="text-gray-600">报关品名：</span>{{ row.material.customsName || '' }}</div>
          </div>
        </el-table-column>
        <el-table-column label="颜色/尺码" align="left" v-slot="{row}">
          <div class="text-sm space-y-0.5">
            <div><span class="text-gray-600">颜色：</span> <span class="text-blue-700 font-semibold">{{ row.materialColor || '' }}</span></div>
            <div><span class="text-gray-600">尺码：</span> <span class="text-blue-700 font-semibold">{{ row.materialSize || '' }}</span></div>
            <div><span class="text-gray-600">成分：</span>{{ row.material?.composition || '' }}</div>
          </div>
        </el-table-column>
        <!--      <el-table-column label="幅宽克重" align="left" v-slot="{row}">
                <div v-if="row.material" class="text-sm space-y-0.5">
                  <div><span class="text-gray-600">规格：</span>{{ row.material.specification || '' }}</div>
                  <div><span class="text-gray-600">幅宽：</span>{{ row.material.width || '' }}</div>
                  <div><span class="text-gray-600">克重：</span>{{ row.material.weight != null ? utils.formatter.number(row.material.weight, {digits: 2}) + 'g' : '' }}</div>
                </div>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>-->
        <el-table-column label="数量 x 单价 = 金额" min-width="180" align="right" v-slot="{row}">
          <div v-if="row.quantity != null && row.unitPrice != null && row.material?.purchaseUnit" class="text-sm space-y-0.5 text-right">
            <div class="text-blue-700 font-semibold">
              {{ utils.formatter.number(row.quantity, {digits: 2}) }}
              <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.material.purchaseUnit" plain/>
            </div>
            <div class="text-gray-500">
              × {{ utils.formatter.money(row.unitPrice, {currency: props.currency || SystemDefaults.currency}) }}
            </div>
            <div class="text-blue-700 font-semibold border-t border-gray-200 pt-0.5">
              = {{ utils.formatter.money(row.totalAmountWithTax, {currency: props.currency || SystemDefaults.currency}) }}
            </div>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>

      </el-table>
    </app-panel>

  </div>
</template>

<script setup lang="ts">
import {FileText, List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import BulkOrderSummary from "@/application/view/component/bulk/BulkOrderSummary.vue";
import type {PurchaseContractEntryDto} from "@/application/model/dto/PurchaseContractEntryDto";
import type {PurchaseContractItemFeeDto} from "@/application/model/dto/PurchaseContractItemFeeDto.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemDefaults} from "@/application/common/const.ts";
import BulkOrderDetailLink from "@/application/view/component/bulk/BulkOrderDetailLink.vue";

const props = defineProps<{
  entryList?: Array<PurchaseContractEntryDto>;
  currency?: string;
}>()

</script>

