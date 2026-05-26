<template>
  <div class="px-4 py-2">
    <el-table v-if="goods.length" :data="goods" border empty-text="暂无货物明细" row-key="id" show-overflow-tooltip size="small">
      <el-table-column label="供应商" width="150">
        <template #default="{ row }">
          <span>{{ row.supplierVo?.shortName ?? row.supplierVo?.name ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
      <el-table-column label="包装单位" prop="packingUnit" width="90" align="center">
        <template #default="{ row }">
          <span>{{ row.packingUnit || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="预计件数" prop="estimatedQty" width="90" align="right" />
      <el-table-column label="预计重量" prop="estimatedWeight" width="100" align="right">
        <template #default="{ row }">
          <span>{{ row.estimatedWeight ?? '-' }} KG</span>
        </template>
      </el-table-column>
      <el-table-column label="预计体积" prop="estimatedVolume" width="100" align="right">
        <template #default="{ row }">
          <span>{{ row.estimatedVolume ?? '-' }} CBM</span>
        </template>
      </el-table-column>
      <el-table-column label="实际件数" prop="actualQty" width="90" align="right" />
      <el-table-column label="实际重量" prop="actualWeight" width="100" align="right">
        <template #default="{ row }">
          <span>{{ row.actualWeight ?? '-' }} KG</span>
        </template>
      </el-table-column>
      <el-table-column label="实际体积" prop="actualVolume" width="100" align="right">
        <template #default="{ row }">
          <span>{{ row.actualVolume ?? '-' }} CBM</span>
        </template>
      </el-table-column>
      <el-table-column label="到仓状态" width="90" align="center">
        <template #default="{ row }">
          <app-tag v-if="row.isStocked" type="success" text>已到仓</app-tag>
          <app-tag v-else type="warning" text>未到仓</app-tag>
        </template>
      </el-table-column>
    </el-table>
    <div v-else class="text-gray-400 text-center py-4">暂无货物明细</div>
  </div>
</template>

<script lang="ts" setup>
import { onMounted, ref, watch } from 'vue';
import appGridFormatter from '@/framework/component/AppGridFormatter';
import AppTag from '@/framework/component/AppTag.vue';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import shipmentOrderApi from '@/application/api/shipmentOrderApi';
import type { ShipmentOrderGoodDto } from '@/application/model/dto/ShipmentOrderGoodDto';

const props = defineProps<{
  orderId: number;
}>();

const goods = ref<ShipmentOrderGoodDto[]>([]);

const loadGoods = async () => {
  if (!props.orderId) return;
  try {
    const order = await shipmentOrderApi.getById(props.orderId);
    goods.value = order.goods ?? [];
  } catch (error) {
    goods.value = [];
  }
};

watch(() => props.orderId, loadGoods, { immediate: true });
onMounted(loadGoods);
</script>
