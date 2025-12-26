<template>
  <app-panel :icon="List">
    <template #title>
     <div class="flex items-center w-full justify-between">
       <span>物料计划</span>
       <span>
      <app-dict-render :dictionary="SysDictionary.SalesOrderPlanMaterialStatus" :value="props.plan.materialPlanStatus" />
      </span>
     </div>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Calculator" @click="handleCalculate" :disabled="salesOrderPlanService.isClosed(props.plan)">计算物料需求</el-button>
    </template>
    <el-table :data="mrpPlans" border empty-text="暂无物料计划" native-scrollbar row-key="id" show-overflow-tooltip>
      <el-table-column type="expand" width="50"  v-slot="{row}">
          <div class="p-4 pl-12 bg-sky-100">
            <el-table :data="row.items || []" border size="small" empty-text="该计划为空">
              <el-table-column label="订单项" width="400" v-slot="{row: item}">
                <div v-if="item.salesOrderItem" class="space-x-1 flex">
                  <span>{{ item.salesOrderItem.color || '-' }}</span>
                  <span>-</span>
                  <span>{{ item.salesOrderItem.size || '-' }}</span>
                  <span>-</span>
                  <span>
                    <span>{{ item.salesOrderItem.totalQuantity || 0 }}</span>
                    <app-dict-render v-if="row.salesOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.salesOrder.unit" plain class="ml-1"/>
                  </span>
                </div>
              </el-table-column>
              <el-table-column label="物料颜色" prop="materialColor" width="90" />
              <el-table-column label="物料尺码" prop="materialSize" width="90" />
              <el-table-column label="订单数量" prop="salesOrderItem.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="单用量" prop="materialConsumption" width="60" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="损耗率" prop="materialLossRate" width="60" :formatter="appGridFormatter.suffix('%')"/>
              <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="采购进度" prop="acquiredQty" width="200" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row: item}">
                <progress-line :value="item.acquiredQty || 0" :total="item.demandQty || 0" warning-if-overflow/>
              </el-table-column>
              <el-table-column label="未采" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
            </el-table>
          </div>
      </el-table-column>
      <el-table-column label="#" prop="id" width="60" />
      <el-table-column label="订单编号" width="120" v-slot="{row}">
        <sales-order-detail-link v-if="row.salesOrder?.no" :no="row.salesOrder.no"/>
      </el-table-column>
      <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="120" v-slot="{row}">
        <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="单用量" prop="salesOrderMaterial.consumption" width="60" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="损耗率" prop="salesOrderMaterial.lossRate" width="60" :formatter="appGridFormatter.suffix('%')"/>
      <el-table-column label="物料类型" width="80" v-slot="{row}">
        <app-dict-render  :dictionary="SysDictionary.MaterialCategory" :value="row.material.category" plain/>
      </el-table-column>
      <el-table-column label="物料分类" width="80" v-slot="{row}">
        <app-dict-render v-if="row.material?.category === MaterialCategory.FABRIC.name && row.material" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory" plain/>
        <app-dict-render v-if="row.material?.category === MaterialCategory.ACCESSORY.name && row.material" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory" plain/>
      </el-table-column>
      <el-table-column label="物料名称" prop="material.name" min-width="150"/>
      <el-table-column label="采购进度" prop="acquiredQty" width="200" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row}">
        <progress-line :value="row.acquiredQty || 0" :total="row.demandQty" warning-if-overflow/>
      </el-table-column>
      <el-table-column label="未采数量" prop="pendingQty" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="单位" prop="material.unit" align="center" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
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
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import salesOrderPlanApi from "@/application/api/salesOrderPlanApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import type SalesOrderPlanDto from "@/application/model/dto/SalesOrderPlanDto.ts";
import SalesOrderDetailLink from "@/application/view/component/sales-order/SalesOrderDetailLink.vue";
import salesOrderPlanService from "@/application/service/SalesOrderPlanService.ts";
import AppTag from "@/framework/component/AppTag.vue";

const props = defineProps<{
  mrpPlans: MaterialPlanDto[];
  plan: SalesOrderPlanDto;
}>()

const emits = defineEmits(['submitted'])

const loading = useLoading()

const handleCalculate = async () => {
  try {
    await Notifier.messageConfirm('确认提交物料需求吗？')
    loading.startLoading()
    await salesOrderPlanApi.submitMaterialPlan(props.plan.id!)
    Notifier.messageSuccess('物料需求计算完成')
    emits('submitted')
  } finally {
    loading.finishLoading()
  }
}
</script>
