<template>
  <div class="p-4">
    <el-table :data="items" border stripe size="small" empty-text="暂无采购项目">
      <el-table-column label="订单项目" min-width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ formatOrderItem(row.salesOrderItem) }}</span>
      </el-table-column>
      <el-table-column label="物料颜色" width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialColor || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料尺码" width="80" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialSize || '-' }}</span>
      </el-table-column>
      <el-table-column label="单用量" width="60" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialConsumption || '-' }}</span>
      </el-table-column>
      <el-table-column label="损耗率" width="60" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialLossRate || '-' }}%</span>
      </el-table-column>
      <el-table-column label="供应商物料" min-width="160" align="left" v-slot="{row}">
        <el-select v-if="!disabled && itemLevel" v-model="row.supplierMaterialId" placeholder="请选择供应商物料" default-first-option clearable filterable @change="handleSupplierMaterialChange(row)" style="width: 100%">
          <el-option v-for="sm in getSupplierMaterials(row)" :key="sm.id" :label="formatSupplierMaterial(sm)" :value="sm.id"/>
        </el-select>
        <span v-else class="text-gray-600">{{ formatSupplierMaterialFromVo(row.supplierMaterial) || '-' }}</span>
      </el-table-column>
      <el-table-column label="需求数量" prop="planItem.demandQty" width="160" align="right"  v-slot="{row}">
        <progress-line :value="row.planItem.acquiredQty || 0" :total="row.planItem.demandQty || 0" warning-if-overflow/>
      </el-table-column>
      <el-table-column label="待采数量" width="80" align="right" v-slot="{row}" class-name="text-orange-600 font-semibold">
        {{ (row.planItem?.demandQty || 0) - (row.planItem?.acquiredQty || 0) }}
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
          <span v-else class="text-orange-600 font-semibold">{{ formatUnitPrice(row) }}</span>
        </template>
      </el-table-column>
    </el-table>
    <material-schedule-item-stat-line :items="items" :currency="currency"/>
  </div>
</template>

<script setup lang="ts">
import {UpSquare} from "@icon-park/vue-next";
import type MaterialScheduleItemDto from "@/application/model/dto/MaterialScheduleItemDto.ts";
import type SupplierMaterialDto from "@/application/model/dto/SupplierMaterialDto.ts";
import {ref, watch} from "vue";
import Notifier from "@/framework/util/Notifier.ts";
import supplierMaterialApi from "@/application/api/supplierMaterialApi.ts";
import utils from "@/framework/util/Utils.ts";
import MaterialScheduleItemStatLine from "./MaterialScheduleItemStatLine.vue";
import ProgressLine from "@/application/view/component/common/ProgressLine.vue";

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

const supplierMaterials = ref<SupplierMaterialDto[]>([]);
const loadingSupplierMaterials = ref(false);

const formatOrderItem = (salesOrderItem?: any) => {
  if (!salesOrderItem) return '-';
  const color = salesOrderItem.color || '';
  const size = salesOrderItem.size || '';
  const quantity = salesOrderItem.totalQuantity || 0;
  return `${color} - ${size} - ${quantity} `;
};

const getSupplierMaterials = (row: MaterialScheduleItemDto): SupplierMaterialDto[] => {
  return supplierMaterials.value;
};

const formatSupplierMaterial = (sm: SupplierMaterialDto): string => {
  const parts: string[] = [];
  if (sm.name) parts.push(sm.name);
  if (sm.supplierProductNo) parts.push(`[${sm.supplierProductNo}]`);
  return parts.join(' ') || '-';
};

const formatSupplierMaterialFromVo = (sm?: any): string => {
  if (!sm) return '';
  const parts: string[] = [];
  if (sm.name) parts.push(sm.name);
  if (sm.supplierProductNo) parts.push(`[${sm.supplierProductNo}]`);
  return parts.join(' ') || '';
};

const loadSupplierMaterials = async () => {
  if (!props.supplierId || !props.materialId) {
    supplierMaterials.value = [];
    return;
  }
  if (loadingSupplierMaterials.value) {
    return;
  }
  try {
    loadingSupplierMaterials.value = true;
    const materials = await supplierMaterialApi.list({
      supplierId: props.supplierId,
      materialId: props.materialId,
      status: 'ENABLED'
    });
    supplierMaterials.value = materials || [];
  } catch (e) {
    console.error('加载供应商物料失败:', e);
    supplierMaterials.value = [];
  } finally {
    loadingSupplierMaterials.value = false;
  }
};

watch([() => props.supplierId, () => props.materialId], () => {
  loadSupplierMaterials();
}, {immediate: true});

const handleMaxSchedule = () => {
  props.items?.forEach((item: MaterialScheduleItemDto) => {
    item.quantity = (item.planItem?.pendingQty || 0) + (item.quantity || 0);
  });
  emits('change');
  Notifier.messageSuccess('已自动填充待采购数量');
};

const handleQuantityChange = () => {
  emits('change');
};

const handleSupplierMaterialChange = (row: MaterialScheduleItemDto) => {
  if (row.supplierMaterialId) {
    const selected = supplierMaterials.value.find(sm => sm.id === row.supplierMaterialId);
    if (selected) {
      row.supplierMaterial = {
        id: selected.id,
        name: selected.name,
        supplierProductNo: selected.supplierProductNo,
        unit: selected.unit,
        specification: selected.specification,
        composition: selected.composition,
        width: selected.width,
        gramWeight: selected.gramWeight,
        conversionRate: selected.conversionRate
      } as any;
    }
  } else {
    row.supplierMaterial = undefined;
  }
  emits('change');
};

const handleUnitPriceChange = () => {
  emits('change');
};

const handleFillAllUnitPrice = () => {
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
