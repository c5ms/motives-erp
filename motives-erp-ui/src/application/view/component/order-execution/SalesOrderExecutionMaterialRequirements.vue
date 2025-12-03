<template>
  <app-panel :icon="List">
    <template #title>
      <span>物料需求计划</span>
    </template>

    <el-table :data="props.requirements" border empty-text="暂无物料需求" native-scrollbar>
      <el-table-column label="订单编号" width="140" v-slot="{row}">
        <span v-if="row.order?.orderNo">{{ row.order.orderNo }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户订单号" width="110" v-slot="{row}">
        <span v-if="row.order?.customerOrderNo">{{ row.order.customerOrderNo + '' + (row.order.customerOrderItemNo ? '-' + row.order.customerOrderItemNo : '') }} </span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="款号" width="80" v-slot="{row}">
        <span v-if="row.order?.styleNo">{{ row.order.styleNo }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="订单项" width="130" v-slot="{row}">
        <span v-if="row.orderItem && row.order">
          {{ row.orderItem.color || '-' }}-{{ row.orderItem.size || '-' }}-{{ row.orderItem.originalQuantity || 0 }}
          <app-dict-render v-if="row.order.unit" :dictionary="bizDictionary.GarmentUnit" :value="row.order.unit" plain class="ml-1"/>
        </span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="客户" width="120" v-slot="{row}">
        <span v-if="row.customer?.name">{{ row.customer.name }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料类型" width="80" align="center" v-slot="{row}">
        <app-dict-render v-if="row.materialCategory" :dictionary="SysDictionary.MaterialCategory" :value="row.materialCategory" plain/>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料分类" width="80" v-slot="{row}">
        <app-dict-render v-if="row.materialCategory === MaterialCategory.FABRIC.name && row.material" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory" plain/>
        <app-dict-render v-if="row.materialCategory === MaterialCategory.ACCESSORY.name && row.material" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory" plain/>
        <span v-if="!row.material" class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料名称" min-width="150" v-slot="{row}">
        <div v-if="row.material">
          <div class="font-bold text-blue-600">{{ row.material.name }}</div>
        </div>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料颜色" prop="color" width="90" v-slot="{row}">
        <span v-if="row.color" class="font-bold text-blue-600">{{ row.color }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="物料尺码" prop="size" width="90" v-slot="{row}">
        <span v-if="row.size" class="font-bold text-blue-600">{{ row.size }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="需求数量" prop="demandQty" width="90" align="right" :formatter="appGridFormatter.decimal(2)"/>
      <el-table-column label="需求数量" prop="purchasedQty" width="90" align="right" :formatter="appGridFormatter.decimal(2)"/>
      <el-table-column label="待采数量" prop="purchasableQty" width="90" align="right" :formatter="appGridFormatter.decimal(2)"/>
      <el-table-column label="单位" prop="material.unit" width="60" :formatter="appGridFormatter.dict(bizDictionary.MaterialUnit,true)"/>
      <el-table-column label="状态" prop="status" width="100" align="center" v-slot="{row}">
        <app-dict-render :dictionary="SysDictionary.MaterialRequirementStatus" :value="row.status"/>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script setup lang="ts">
import {List} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {MaterialRequirementDto} from "@/application/model/dto/MaterialRequirementDto.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";

const props = defineProps<{
  requirements: MaterialRequirementDto[];
}>()
</script>

