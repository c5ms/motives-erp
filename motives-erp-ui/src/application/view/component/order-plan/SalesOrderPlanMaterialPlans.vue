<template>
  <app-panel :icon="List">
    <template #title>
      <span>物料需求</span>
    </template>
    <template #buttons>
      <el-button type="primary" :loading="loading.isLoading" :icon="Calculator" @click="handleCalculate">提交物料需求</el-button>
    </template>
    <el-table :data="mrpPlans" border empty-text="暂无物料需求" native-scrollbar row-key="id">
      <el-table-column type="expand" width="50">
        <template #default="{row}">
          <div class="p-4 pl-12  ">
            <el-table :data="row.requirements || []" border size="small" empty-text="暂无需求明细">
              <el-table-column label="订单编号" width="120" v-slot="{row: req}">
                <span v-if="req.salesOrder?.no">{{ req.salesOrder.no }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>
              <el-table-column label="客户订单号" width="150" v-slot="{row: req}">
                <span v-if="req.salesOrder">{{ req.salesOrder.customerOrderNo }}{{ req.salesOrder.customerOrderItemNo ? '-' + req.salesOrder.customerOrderItemNo : '' }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>
              <el-table-column label="订单项" width="180" v-slot="{row: req}">
                <div v-if="req.salesOrderItem" class="space-x-1 flex">
                  <span>{{ req.salesOrderItem.color || '-' }}</span>
                  <span>-</span>
                  <span>{{ req.salesOrderItem.size || '-' }}</span>
                  <span>-</span>
                  <span>
                    <span>{{ req.salesOrderItem.totalQuantity || 0 }}</span>
                    <app-dict-render v-if="req.salesOrder?.unit" :dictionary="bizDictionary.GarmentUnit" :value="req.salesOrder.unit" plain class="ml-1"/>
                  </span>
                </div>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>
              <el-table-column label="物料颜色" prop="materialColor" width="90" v-slot="{row: req}">
                <span v-if="req.materialColor">{{ req.materialColor }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>
              <el-table-column label="物料尺码" prop="materialSize" width="90" v-slot="{row: req}">
                <span v-if="req.materialSize" class="font-bold text-blue-600">{{ req.materialSize }}</span>
                <span v-else class="text-gray-400">-</span>
              </el-table-column>
              <el-table-column label="需求数量" prop="demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="已获取数量" prop="acquiredQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="待获取数量" prop="pendingQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
              <el-table-column label="已采/需求" prop="acquiredQty" width="200" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row: req}">
                <progress-line :value="req.acquiredQty || 0" :total="req.demandQty" warning-if-overflow/>
              </el-table-column>
              <el-table-column label="状态" prop="status" width="100" align="center" v-slot="{row: req}">
                <app-dict-render :dictionary="SysDictionary.MaterialRequirementStatus" :value="req.status"/>
              </el-table-column>
            </el-table>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="订单编号" width="120" v-slot="{row}">
        <span v-if="row.salesOrder?.no">{{ row.salesOrder.no }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户订单号" prop="salesOrder.customerOrderNo" width="120" v-slot="{row}">
        <span>{{ row.salesOrder?.customerOrderNo }}{{ row.salesOrder?.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '' }}</span>
      </el-table-column>
      <el-table-column label="订单数量" prop="salesOrder.totalQuantity" width="90" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="单用量" prop="salesOrderMaterial.consumption" width="60" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="损耗率" prop="salesOrderMaterial.lossRate" width="60" :formatter="appGridFormatter.suffix('%')"/>
      <el-table-column label="物料类型" width="80" v-slot="{row}">
        <app-dict-render v-if="row.material?.subcategory" :dictionary="SysDictionary.MaterialCategory" :value="getMaterialCategory(row.material.subcategory)" plain/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料分类" width="80" v-slot="{row}">
        <app-dict-render v-if="getMaterialCategory(row.material?.subcategory) === MaterialCategory.FABRIC.name && row.material" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory" plain/>
        <app-dict-render v-if="getMaterialCategory(row.material?.subcategory) === MaterialCategory.ACCESSORY.name && row.material" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory" plain/>
        <span v-if="!row.material" class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料名称" min-width="150" v-slot="{row}">
        <div v-if="row.material">
          <div class="font-bold text-blue-600">{{ row.material.name }}</div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="已采/需求" prop="acquiredQty" width="200" align="right" :formatter="appGridFormatter.number(2)" v-slot="{row}">
        <progress-line :value="row.acquiredQty || 0" :total="row.demandQty" warning-if-overflow/>
      </el-table-column>
      <el-table-column label="待采数量" prop="pendingQty" width="90" align="right" :formatter="appGridFormatter.number(2)"/>
      <el-table-column label="单位" prop="material.unit" align="center" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
      <el-table-column label="状态" prop="status" width="100" align="center" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialPlanStatus" :value="row.status"/>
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

const props = defineProps<{
  mrpPlans: MaterialPlanDto[];
  plan: SalesOrderPlanDto;
}>()

const emits = defineEmits(['calculated'])

const loading = useLoading()

const getMaterialCategory = (subcategory?: string): string | undefined => {
  if (!subcategory) return undefined
  const fabricCodes = bizDictionary.FabricType.entries.map(entry => entry.code)
  if (fabricCodes.includes(subcategory)) {
    return MaterialCategory.FABRIC.name
  }
  const accessoryCodes = bizDictionary.AccessoryType.entries.map(entry => entry.code)
  if (accessoryCodes.includes(subcategory)) {
    return MaterialCategory.ACCESSORY.name
  }
  return undefined
}

const handleCalculate = async () => {
  try {
    await Notifier.messageConfirm('确认提交物料需求吗？')
    loading.startLoading()
    await salesOrderPlanApi.submitMaterialPlan(props.plan.id!)
    Notifier.messageSuccess('物料需求计算完成')
    emits('calculated')
  } finally {
    loading.finishLoading()
  }
}
</script>
