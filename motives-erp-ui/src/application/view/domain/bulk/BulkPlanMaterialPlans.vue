<template>
  <app-panel :icon="List">
    <template #title>
      <div class="flex items-center w-full justify-between space-x-2">
        <span>物料需求</span>
      </div>
    </template>
    <el-table :data="materialPlans" border empty-text="暂无物料计划" row-key="id" show-overflow-tooltip>
      <el-table-column v-slot="{row}" type="expand" width="50">
        <div class="p-4 pl-12 bg-sky-100">
          <el-table :data="row.items || []" border empty-text="该计划为空">
            <el-table-column v-slot="{row: item}" label="订单项" width="300">
              <div v-if="item.bulkOrderItem" class="space-x-1 flex flex-wrap">
                <span class="text-blue-600">{{ item.bulkOrderItem.color || '-' }}</span>
                <span>/</span>
                <span class="text-green-600">{{ item.bulkOrderItem.size || '-' }}</span>
                <span class="text-gray-400">×</span>
                <span class="font-semibold">{{ item.bulkOrderItem.totalQuantity || 0 }}</span>
                <app-dict-render v-if="row.bulkOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.bulkOrder.unit" class="ml-1" plain/>
              </div>
            </el-table-column>
            <el-table-column :formatter="appGridFormatter.number(2)" label="订单数量" prop="bulkOrderItem.totalQuantity" width="100"/>
            <el-table-column :formatter="appGridFormatter.number(2)" label="单用量" prop="materialConsumption" width="60"/>
            <el-table-column :formatter="appGridFormatter.suffix('%')" label="损耗率" prop="materialLossRate" width="60"/>
            <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="需求数量" prop="demandQty" width="100"/>
          </el-table>
        </div>
      </el-table-column>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column v-slot="{row}" label="订单编号" width="120">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
      </el-table-column>
      <el-table-column v-slot="{row}" label="客户订单号" prop="bulkOrder.customerOrderNo" width="120">
        <span>{{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" label="订单数量" prop="bulkOrder.totalQuantity" width="90"/>
      <el-table-column v-slot="{row}" label="物料" min-width="200">
        <div class="flex items-center space-x-2">
          <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material?.category" plain/>
          <span class="font-semibold">{{ row.material?.name }}</span>
          <span v-if="row.material?.color" class="text-xs text-gray-500">颜色: {{ row.material.color }}</span>
          <span v-if="row.material?.specification" class="text-xs text-gray-500">规格: {{ row.material.specification }}</span>
        </div>
      </el-table-column>
      <el-table-column v-slot="{row}" :formatter="appGridFormatter.number(2)" align="right" label="采购进度" prop="acquiredQty" width="160">
        <progress-line :total="row.demandQty" :value="(row.transferQty||0)+(row.purchaseQty||0)" warning-if-overflow/>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="未采数量" prop="pendingQty" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="转换比率" prop="material.conversionRate" width="90"/>
      <el-table-column :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)" align="center" label="采购单位" prop="material.purchaseUnit" width="80"/>
      <el-table-column v-slot="{row}" align="center" label="采购完成" width="100">
        <app-tag v-if="row.isCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!row.isCompleted" type="primary">未完成</app-tag>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";

defineProps<{
  materialPlans: MaterialPlanDto[];
  plan: BulkPlanDto;
}>()

const emits = defineEmits(['submitted'])

</script>
