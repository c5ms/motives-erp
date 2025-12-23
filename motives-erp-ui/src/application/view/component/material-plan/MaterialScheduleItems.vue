<template>
  <div class="p-4">
    <el-table :data="items" border stripe size="small" empty-text="暂无采购项目">
      <el-table-column label="订单项目" min-width="140" align="left" v-slot="{row}">
        <span class="font-semibold">{{ formatOrderItem(row.salesOrderItem) }}</span>
      </el-table-column>
      <el-table-column label="物料颜色" width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialColor || '-' }}</span>
      </el-table-column>
      <el-table-column label="物料尺码" width="100" align="left" v-slot="{row}">
        <span class="font-semibold">{{ row.planItem?.materialSize || '-' }}</span>
      </el-table-column>
      <el-table-column label="供应商物料" min-width="200" align="left" v-slot="{row}">
        <el-select v-if="!disabled" v-model="row.supplierMaterialId" placeholder="请选择供应商物料" default-first-option clearable filterable @change="handleSupplierMaterialChange(row)" style="width: 100%">
          <el-option v-for="sm in getSupplierMaterials(row)" :key="sm.id" :label="formatSupplierMaterial(sm)" :value="sm.id"/>
        </el-select>
        <span v-else class="text-gray-600">{{ getSelectedSupplierMaterialName(row) || '-' }}</span>
      </el-table-column>
      <el-table-column label="已采数量" prop="planItem.acquiredQty" width="90" align="right" class-name="text-blue-500"/>
      <el-table-column label="待采数量" width="90" align="right" v-slot="{row}" class-name="text-orange-600 font-semibold">
        {{ (row.planItem?.demandQty || 0) - (row.planItem?.acquiredQty || 0) }}
      </el-table-column>
      <el-table-column label="采购数量" prop="quantity" min-width="120" align="left">
        <template #header>
          <div class="flex justify-between items-center">
            <span>采购数量</span>
            <el-button text :loading="isSaving" @click="handleMaxSchedule" :icon="UpSquare" size="small" :disabled="disabled">全量采购</el-button>
          </div>
        </template>
        <template #default="{row}">
          <el-input-number v-model="row.quantity" :precision="2" :min="0" :controls="false" :disabled="disabled" @change="handleQuantityChange"/>
        </template>
      </el-table-column>
      <el-table-column label="采购单价" width="120" align="right" v-slot="{row}">
        <span class="text-orange-600 font-semibold">{{ formatUnitPrice() }}</span>
      </el-table-column>
    </el-table>
    <div v-if="items && items.length > 0" class="bg-gray-50 px-3 py-2 border border-gray-200 mt-2">
      <div class="flex items-center justify-between text-sm">
        <span class="text-gray-600">采购数量合计：</span>
        <span class="font-bold text-blue-600 text-lg">{{ getTotalQuantity() }}</span>
      </div>
    </div>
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

const props = withDefaults(defineProps<{
  items?: MaterialScheduleItemDto[];
  disabled?: boolean;
  isSaving?: boolean;
  supplierId?: number;
  materialId?: number;
  unitPrice?: number;
  currency?: string;
}>(), {
  disabled: false,
  isSaving: false
});

const emits = defineEmits<{
  change: [];
}>();

const supplierMaterialsCache = ref<Map<number, SupplierMaterialDto[]>>(new Map());
const loadingSupplierMaterials = ref<Set<number>>(new Set());

const formatOrderItem = (salesOrderItem?: any) => {
  if (!salesOrderItem) return '-';
  const color = salesOrderItem.color || '';
  const size = salesOrderItem.size || '';
  const quantity = salesOrderItem.totalQuantity || 0;
  return `${color}-${size}-${quantity}`;
};

const getSupplierMaterials = (row: MaterialScheduleItemDto): SupplierMaterialDto[] => {
  if (!props.supplierId || !props.materialId) {
    return [];
  }
  const cacheKey = props.supplierId * 1000000 + props.materialId;
  return supplierMaterialsCache.value.get(cacheKey) || [];
};

const formatSupplierMaterial = (sm: SupplierMaterialDto): string => {
  const parts: string[] = [];
  if (sm.name) parts.push(sm.name);
  if (sm.supplierProductNo) parts.push(`[${sm.supplierProductNo}]`);
  return parts.join(' ') || '-';
};

const getSelectedSupplierMaterialName = (row: MaterialScheduleItemDto): string => {
  if (!row.supplierMaterialId) return '';
  const materials = getSupplierMaterials(row);
  const selected = materials.find(sm => sm.id === row.supplierMaterialId);
  return selected ? formatSupplierMaterial(selected) : '';
};

const loadSupplierMaterials = async () => {
  if (!props.supplierId || !props.materialId) {
    supplierMaterialsCache.value.clear();
    return;
  }
  const cacheKey = props.supplierId * 1000000 + props.materialId;
  if (supplierMaterialsCache.value.has(cacheKey)) {
    return;
  }
  if (loadingSupplierMaterials.value.has(cacheKey)) {
    return;
  }
  try {
    loadingSupplierMaterials.value.add(cacheKey);
    const materials = await supplierMaterialApi.list({
      supplierId: props.supplierId,
      materialId: props.materialId,
      status: 'ENABLED'
    });
    supplierMaterialsCache.value.set(cacheKey, materials);
  } catch (e) {
    console.error('加载供应商物料失败:', e);
    supplierMaterialsCache.value.set(cacheKey, []);
  } finally {
    loadingSupplierMaterials.value.delete(cacheKey);
  }
};

watch([() => props.supplierId, () => props.materialId], () => {
  loadSupplierMaterials();
}, {immediate: true});

const getTotalQuantity = () => {
  if (!props.items) return 0;
  return props.items.reduce((sum: number, item: MaterialScheduleItemDto) => sum + (Number(item.quantity) || 0), 0);
};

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

const handleSupplierMaterialChange = () => {
  emits('change');
};

const formatUnitPrice = () => {
  if (!props.unitPrice) return '-';
  return utils.formatter.money(props.unitPrice, {currency: props.currency || 'CNY'});
};

</script>
