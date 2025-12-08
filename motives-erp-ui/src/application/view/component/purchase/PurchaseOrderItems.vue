<template>
  <app-panel title="采购明细" :icon="List" :is-loading="loading.isLoading">
    <template #title>
      <span>采购明细</span>
      （<span>{{ items.length }}个</span>）
    </template>
    <template #buttons>
      <el-button type="primary" :icon="Plus" @click="showMaterialSelector = true">添加可采购物料</el-button>
    </template>

    <el-table row-key="id" border :data="props.purchaseOrder.items" show-overflow-tooltip native-scrollbar empty-text="暂无采购明细">
      <el-table-column label="订单编号" prop="salesOrder.no" width="120" />
      <el-table-column label="客户订单号" width="100" v-slot="{row}">
        <span v-if="row.salesOrder?.customerOrderNo">{{ row.salesOrder.customerOrderNo + '' + (row.salesOrder.customerOrderItemNo ? '-' + row.salesOrder.customerOrderItemNo : '') }}</span>
        <span v-else class="text-gray-400">-</span>
      </el-table-column>
      <el-table-column label="款号" prop="salesOrder.styleNo" width="80"/>
      <el-table-column label="物料分类" prop="material.subcategory" width="80" v-slot="{row}">
        <app-dict-render v-if="row.material.category===MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="row.material.subcategory"/>
        <app-dict-render v-if="row.material.category===MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="row.material.subcategory"/>
      </el-table-column>
      <el-table-column label="物料名称" prop="material.name" min-width="150" />
      <el-table-column label="颜色" prop="requirement.color" width="90"/>
      <el-table-column label="尺码" prop="requirement.size" width="90"/>
      <el-table-column label="需求数量" prop="requirement.demandQty" width="100" align="right" :formatter="appGridFormatter.number(2)"/>

      <el-table-column label="供应商" prop="supplier.name" width="120" />
      <el-table-column label="单价" prop="unitPrice" width="100" align="right" :formatter="appGridFormatter.money('CNY')"/>
      <el-table-column label="金额" prop="amount" width="100" align="right" :formatter="appGridFormatter.money('CNY')"/>
      <el-table-column label="备注" prop="remark" min-width="200"/>
    </el-table>
    <purchasable-material-selector v-model="showMaterialSelector" :purchase-order-id="purchaseOrder.id!" @confirm="handleAddMaterials"/>
  </app-panel>
</template>

<script setup lang="ts">
import {ref} from 'vue'
import {List, Plus} from "@icon-park/vue-next";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {PurchaseOrderDto} from "@/application/model/dto/PurchaseOrderDto.ts";
import type {PurchaseOrderItemDto} from "@/application/model/dto/PurchaseOrderItemDto.ts";
import type {SalesOrderMaterialDto} from "@/application/model/dto/SalesOrderMaterialDto.ts";
import purchaseOrderApi from "@/application/api/purchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import {useLoading} from "@/framework/util/UseLoading.ts";
import PurchasableMaterialSelector from "@/application/view/component/purchase/PurchasableMaterialSelector.vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  purchaseOrder: PurchaseOrderDto
}>()

const emits = defineEmits(['items-changed'])

const showMaterialSelector = ref(false)
const loading = useLoading()
const items = ref<PurchaseOrderItemDto[]>([])

const handleAddMaterials = async (selectedMaterials: SalesOrderMaterialDto[]) => {
  if (selectedMaterials.length === 0) {
    Notifier.messageWarning('请选择要添加的物料')
    return
  }

  try {
    loading.startLoading()
    await purchaseOrderApi.addItems(props.purchaseOrder.id!, selectedMaterials.map(material => material.id!))
    Notifier.messageSuccess('添加成功')
    emits('items-changed')
  } catch (error) {
    console.error('添加物料失败:', error)
    Notifier.messageError('添加物料失败')
  } finally {
    loading.finishLoading()
  }
}

</script>
