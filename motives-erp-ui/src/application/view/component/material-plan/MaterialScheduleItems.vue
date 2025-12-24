<template>
  <div class="p-4">
    <el-table :data="items" border stripe size="small" empty-text="暂无采购项目">
      <el-table-column label="订单项目" min-width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ formatOrderItem(row.salesOrderItem) }}</span>
      </el-table-column>
      <el-table-column label="需求颜色" width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialColor || '-' }}</span>
      </el-table-column>
      <el-table-column label="需求尺码" width="80" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialSize || '-' }}</span>
      </el-table-column>
      <el-table-column label="用量" width="50" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialConsumption || '-' }}</span>
      </el-table-column>
      <el-table-column label="损耗" width="50" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialLossRate || '-' }}%</span>
      </el-table-column>
      <el-table-column label="供应商物料" min-width="160" align="left" v-slot="{row}">
        <supplier-material-select v-if="!disabled && itemLevel" v-model="row.supplierMaterialId" :supplier-id="supplierId" :material-id="materialId" :disabled="disabled" @change="handleSupplierMaterialChange(row, $event)"/>
        <span v-else class="text-gray-600">{{ formatSupplierMaterialFromVo(row.supplierMaterial) || '-' }}</span>
      </el-table-column>
      <el-table-column label="供应商料色" width="120" align="left" v-slot="{row}">
        <el-input v-if="!disabled && itemLevel" v-model.trim="row.supplierMaterialColor" placeholder="请输入颜色" @change="handleSupplierMaterialColorChange" />
        <span v-else class="text-gray-600">{{ row.supplierMaterialColor || '-' }}</span>
      </el-table-column>
      <el-table-column label="需求数量" prop="planItem.demandQty" width="160" align="right"  v-slot="{row}">
        <progress-line :value="row.planItem.acquiredQty || 0" :total="row.planItem.demandQty || 0" warning-if-overflow/>
      </el-table-column>
      <el-table-column label="待采数量" width="80" align="right" v-slot="{row}" >
        {{ utils.formatter.number((row.planItem?.demandQty || 0) - (row.planItem?.acquiredQty || 0),{digits:2}) }}
      </el-table-column>
      <el-table-column label="采购数量" prop="quantity" width="140" align="left">
        <template #header>
          <div class="flex justify-between items-center">
            <span>采购数量</span>
            <el-button text :loading="isSaving" @click="handleMaxSchedule" :icon="UpSquare" size="small" :disabled="disabled">全量</el-button>
          </div>
        </template>
        <template #default="{row}">
          <el-input-number v-model="row.quantity" :precision="2" :min="0" :controls="false" align="left" :disabled="disabled" @change="handleQuantityChange"/>
        </template>
      </el-table-column>
      <el-table-column label="采购单价" width="140" align="right" >
        <template #header>
          <div class="flex justify-between items-center">
            <span>采购单价</span>
            <el-button v-if="itemLevel" text :loading="isSaving" @click="handleFillAllUnitPrice" :icon="UpSquare" size="small" :disabled="disabled">统一</el-button>
          </div>
        </template>
        <template #default="{row}">
          <el-input-number v-if="!disabled && itemLevel" v-model="row.unitPrice" :precision="2" :min="0" :controls="false" align="left" @change="handleUnitPriceChange" />
          <span v-else >{{ formatUnitPrice(row) }}</span>
        </template>
      </el-table-column>
    </el-table>
    <material-schedule-item-stat-line :items="items" :currency="currency"/>
  </div>
</template>

<script setup lang="ts">
import {UpSquare} from "@icon-park/vue-next";
import type MaterialScheduleItemDto from "@/application/model/dto/MaterialScheduleItemDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialScheduleItemStatLine from "./MaterialScheduleItemStatLine.vue";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";
import SupplierMaterialSelect from "../select/SupplierMaterialSelect.vue";

const props = withDefaults(defineProps<{
  items?: MaterialScheduleItemDto[];
  disabled?: boolean;
  isSaving?: boolean;
  supplierId?: number;
  materialId?: number;
  unitPrice?: number;
  currency?: string;
  itemLevel?: boolean;
}>(), {
  disabled: false,
  isSaving: false,
  itemLevel: false
});

const emits = defineEmits<{
  change: [];
}>();

const formatOrderItem = (salesOrderItem?: any) => {
  if (!salesOrderItem) return '-';
  const color = salesOrderItem.color || '';
  const size = salesOrderItem.size || '';
  const quantity = salesOrderItem.totalQuantity || 0;
  return `${color} - ${size} - ${quantity} `;
};

const formatSupplierMaterialFromVo = (sm?: any): string => {
  if (!sm) return '';
  const parts: string[] = [];
  if (sm.name) parts.push(sm.name);
  if (sm.supplierProductNo) parts.push(`[${sm.supplierProductNo}]`);
  return parts.join(' ') || '';
};

const handleMaxSchedule = () => {
  if (props.disabled) {
    return;
  }
  props.items?.forEach((item: MaterialScheduleItemDto) => {
    const pendingQty = item.planItem?.pendingQty || 0;
    if (!!item.id) {
      // 已保存的数据：当前排产数量 + 待排数量
      item.quantity = (item.quantity || 0) + Math.max(0, pendingQty);
    } else {
      // 新建数据：直接填充待排数量
      item.quantity = Math.max(0, pendingQty);
    }
  });
  emits('change');
  Notifier.messageSuccess('已自动填充待采购数量');
};

const handleQuantityChange = () => {
  emits('change');
};

const handleSupplierMaterialChange = (row: MaterialScheduleItemDto, supplierMaterial?: any) => {
  if (supplierMaterial) {
    row.supplierMaterial = {
      id: supplierMaterial.id,
      name: supplierMaterial.name,
      supplierProductNo: supplierMaterial.supplierProductNo,
      unit: supplierMaterial.unit,
      specification: supplierMaterial.specification,
      composition: supplierMaterial.composition,
      width: supplierMaterial.width,
      gramWeight: supplierMaterial.gramWeight,
      conversionRate: supplierMaterial.conversionRate
    } as any;
  } else {
    row.supplierMaterial = undefined;
  }
  emits('change');
};

const handleUnitPriceChange = () => {
  emits('change');
};

const handleSupplierMaterialColorChange = () => {
  emits('change');
};

const handleFillAllUnitPrice = () => {
  if (props.disabled) {
    return;
  }
  if (!props.items || props.items.length === 0) {
    return;
  }
  const firstItem = props.items[0];
  const firstUnitPrice = firstItem?.unitPrice;
  if (firstUnitPrice == null || firstUnitPrice <= 0) {
    Notifier.messageWarning('第一条记录没有有效的单价，无法统一填充');
    return;
  }
  props.items.forEach((item: MaterialScheduleItemDto) => {
    item.unitPrice = firstUnitPrice;
  });
  emits('change');
  Notifier.messageSuccess('已统一填充单价');
};

const formatUnitPrice = (row: MaterialScheduleItemDto) => {
  const price = row.unitPrice ?? props.unitPrice;
  if (!price) return '-';
  return utils.formatter.money(price, {currency: props.currency || 'CNY'});
};

</script>
