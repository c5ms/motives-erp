<template>
  <el-table :data="items" border empty-text="暂无明细项" stripe>
    <el-table-column align="center" label="合同项ID" prop="purchaseContractItemId" width="80"/>
    <el-table-column v-slot="{row}" align="left" label="订单编号" min-width="120">
      <span class="font-semibold">{{ row.purchaseContractItem?.bulkOrder?.no || '-' }}</span>
    </el-table-column>
    <el-table-column label="订单款号" prop="purchaseContractItem.bulkOrder.styleNo" width="100"/>
    <el-table-column v-slot="{row}" label="供应物料" min-width="250">
      <span class="text-gray-600">{{ formatSupplierMaterial(row.supplierMaterial) || '-' }}</span>
    </el-table-column>
    <el-table-column v-slot="{row}" align="left" label="颜色" width="100">
      <span class="text-gray-600">{{ row.supplierMaterial?.color || '-' }}</span>
    </el-table-column>
    <el-table-column v-slot="{row}" label="规格" width="120">
      <span class="text-gray-600">{{ row.supplierMaterial?.specification || '-' }}</span>
    </el-table-column>
    <el-table-column v-slot="{row}" label="成分" width="120">
      <span class="text-gray-600">{{ row.supplierMaterial?.composition || '-' }}</span>
    </el-table-column>
    <el-table-column v-slot="{row}" align="right" label="合同数量" width="100">
      <span class="font-semibold">{{ row.purchaseContractItem?.quantity ? utils.formatter.number(row.purchaseContractItem.quantity, {digits: 2}) : '-' }}</span>
    </el-table-column>
    <el-table-column align="right" label="发货数量" prop="qty" width="140">
      <template #default="{row}">
        <el-input-number v-if="!disabled" v-model="row.qty" :controls="false" :min="0" :precision="2" align="left" @change="handleChange"/>
        <span v-else>{{ utils.formatter.number(row.qty, {digits: 2}) }}</span>
      </template>
    </el-table-column>
    <el-table-column v-slot="{row}" label="备注" min-width="150">
      <el-input v-if="!disabled" v-model.trim="row.remark" maxlength="500" placeholder="备注" @change="handleChange"/>
      <span v-else class="text-gray-600">{{ row.remark || '-' }}</span>
    </el-table-column>
  </el-table>
  <purchase-shipment-item-stat-line :items="items"/>
</template>

<script lang="ts" setup>
import type {PurchaseShipmentItemDto} from "@/application/model/dto/PurchaseShipmentItemDto.ts";
import utils from "@/framework/util/Utils.ts";
import PurchaseShipmentItemStatLine from "./PurchaseShipmentItemStatLine.vue";

const props = withDefaults(defineProps<{
  items?: PurchaseShipmentItemDto[];
  disabled?: boolean;
  isSaving?: boolean;
}>(), {
  disabled: false,
  isSaving: false
});

const emits = defineEmits<{
  change: [];
}>();

const formatSupplierMaterial = (sm?: any): string => {
  if (!sm) return '';
  const parts: string[] = [];
  if (sm.name) parts.push(sm.name);
  if (sm.supplierProductNo) parts.push(`[${sm.supplierProductNo}]`);
  return parts.join(' ') || '';
};

const handleChange = () => {
  emits('change');
};

</script>

