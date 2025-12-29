<template>
    <el-table :data="items" border stripe size="small" empty-text="暂无明细项">
      <el-table-column label="合同项ID" prop="purchaseContractItemId" width="80" align="center"/>
      <el-table-column label="订单编号" min-width="120" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.purchaseContractItem?.bulkOrder?.no || '-' }}</span>
      </el-table-column>
      <el-table-column label="订单款号" prop="purchaseContractItem.bulkOrder.styleNo" width="100"/>
      <el-table-column label="供应物料" min-width="250" v-slot="{row}">
        <span class="text-gray-600">{{ formatSupplierMaterial(row.supplierMaterial) || '-' }}</span>
      </el-table-column>
      <el-table-column label="颜色" width="100" align="left" v-slot="{row}">
        <span class="text-gray-600">{{ row.supplierMaterial?.color || '-' }}</span>
      </el-table-column>
      <el-table-column label="规格" width="120" v-slot="{row}">
        <span class="text-gray-600">{{ row.supplierMaterial?.specification || '-' }}</span>
      </el-table-column>
      <el-table-column label="成分" width="120" v-slot="{row}">
        <span class="text-gray-600">{{ row.supplierMaterial?.composition || '-' }}</span>
      </el-table-column>
      <el-table-column label="合同数量" width="100" align="right" v-slot="{row}">
        <span class="font-semibold">{{ row.purchaseContractItem?.quantity ? utils.formatter.number(row.purchaseContractItem.quantity, {digits: 2}) : '-' }}</span>
      </el-table-column>
      <el-table-column label="发货数量" prop="qty" width="140" align="right">
        <template #default="{row}">
          <el-input-number v-if="!disabled" v-model="row.qty" :precision="2" :min="0" :controls="false" align="left" @change="handleChange"/>
          <span v-else>{{ utils.formatter.number(row.qty, {digits: 2}) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="150" v-slot="{row}">
        <el-input v-if="!disabled" v-model.trim="row.remark" placeholder="备注" maxlength="500" @change="handleChange"/>
        <span v-else class="text-gray-600">{{ row.remark || '-' }}</span>
      </el-table-column>
    </el-table>
    <purchase-shipment-item-stat-line :items="items"/>
  </template>

<script setup lang="ts">
import type {PurchaseShipmentItemDto} from "@/application/model/dto/PurchaseShipmentItemDto";
import Notifier from "@/framework/util/Notifier.ts";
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

