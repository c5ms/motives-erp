<template>
  <app-panel :icon="List">
    <template #title>
      <div class="flex items-center w-full justify-between space-x-2">
        <span>物料需求</span>
      </div>
    </template>
    <el-table :data="materialPlans" border empty-text="暂无物料计划" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column type="expand" width="50" v-slot="{row}">
        <div class="p-4 pl-12 bg-sky-100">
          <el-table :data="row.items || []" border  empty-text="该计划为空">
            <el-table-column label="订单项" width="400" v-slot="{row: item}">
              <div v-if="item.bulkOrderItem" class="space-x-1 flex">
                <span>{{ item.bulkOrderItem.color || '-' }}</span>
                <span>-</span>
                <span>{{ item.bulkOrderItem.size || '-' }}</span>
                <span>-</span>
                <span>
                    <span>{{ item.bulkOrderItem.totalQuantity || 0 }}</span>
                    <app-dict-render v-if="row.bulkOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.bulkOrder.unit" plain class="ml-1"/>
                  </span>
              </div>
            </el-table-column>
            <el-table-column label="物料颜色" prop="materialColor" width="90"/>
            <el-table-column label="物料尺码" prop="materialSize" width="90"/>
            <el-table-column label="订单数量" prop="bulkOrderItem.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="单用量" prop="materialConsumption" width="60" :formatter="appGridFormatter.number(2)"/>
            <el-table-column label="损耗率" prop="materialLossRate" width="60" :formatter="appGridFormatter.suffix('%')"/>
            <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
          </el-table>
        </div>
      </el-table-column>
      <el-table-column label="#" prop="id" width="60"/>
      <el-table-column label="订单编号" width="120" v-slot="{row}">
        <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
      </el-table-column>
      <el-table-column label="客户订单号" prop="bulkOrder.customerOrderNo" width="120" v-slot="{row}">
        <span>{{ row.bulkOrder?.customerOrderNo }}{{ row.bulkOrder?.customerOrderItemNo ? '-' + row.bulkOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column label="订单数量" prop="bulkOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="物料类型" width="80" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" plain/>
      </el-table-column>
      <el-table-column label="物料名称" prop="material.name" min-width="150"/>
      <el-table-column label="物料颜色" prop="materialColor" width="90"/>
      <el-table-column label="物料尺码" prop="materialSize" width="90"/>
      <el-table-column label="采购进度" prop="acquiredQty" width="160" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row}">
        <progress-line :value="row.acquiredQty || 0" :total="row.demandQty" warning-if-overflow/>
      </el-table-column>
      <el-table-column label="未采数量" prop="pendingQty" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="转换比率" prop="material.conversionRate" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="采购单位" prop="material.purchaseUnit" align="center" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
      <el-table-column label="采购完成" width="100" align="center" v-slot="{row}">
        <app-tag v-if="row.purchaseCompleted" type="success">已完成</app-tag>
        <app-tag v-if="!row.purchaseCompleted" type="primary">未完成</app-tag>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {Calculator, List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type MaterialPlanDto from "@/application/model/dto/MaterialPlanDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import bulkPlanApi from "@/application/api/bulkPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type BulkPlanDto from "@/application/model/dto/BulkPlanDto.ts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import BulkPlanService from "@/application/service/BulkPlanService.ts";
import AppTag from "@/framework/component/AppTag.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";

defineProps<{
  materialPlans: MaterialPlanDto[];
  plan: BulkPlanDto;
}>()

const emits = defineEmits(['submitted'])

</script>
