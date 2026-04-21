<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ no }}</slot>
  </el-link>
  <app-window v-model="showDialog" :title="dialogTitle" height="90%" width="1200px" @close="showDialog = false">
    <div v-if="orderDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="orderDetail.isReady && orderDetail.data" class="space-y-4 p-4 overflow-auto">
      <el-descriptions :column="2" border>
        <el-descriptions-item :span="2" label="采购单号">{{ orderDetail.data.no || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderStatus" :value="orderDetail.data.status" />
        </el-descriptions-item>
        <el-descriptions-item label="客户">{{ orderDetail.data.customer?.shortName || orderDetail.data.customer?.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="款式">{{ orderDetail.data.style?.styleNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="物料类型">
          <app-dict-render :dictionary="bizDictionary.MaterialCategory" :value="orderDetail.data.category" />
        </el-descriptions-item>
        <el-descriptions-item label="计划工厂">{{ orderDetail.data.planFactory?.shortName || orderDetail.data.planFactory?.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="计划手册">{{ orderDetail.data.planEmlHead?.no || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ orderDetail.data.createAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ orderDetail.data.updateAt || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ orderDetail.data.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div v-if="orderDetail.data.items?.length" class="mt-4">
        <div class="text-lg font-semibold mb-2 border-b border-b-gray-300 pb-1">采购明细</div>
        <el-table :data="orderDetail.data.items" border>
          <el-table-column label="物料" prop="material.invoiceName" min-width="150" show-overflow-tooltip />
          <el-table-column label="供应商" prop="supplier.shortName" min-width="120" />
          <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="数量" prop="quantity" width="100" />
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
        </el-table>
      </div>
    </div>
    <div v-else-if="!orderDetail.isLoading" class="text-center py-8 text-gray-500">采购单不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import type { MaterialPurchaseOrderDto } from '@/application/model/dto/MaterialPurchaseOrderDto';
import materialPurchaseOrderApi from '@/application/api/materialPurchaseOrderApi.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppWindow from '@/framework/component/AppWindow.vue';

const props = defineProps<{
  no?: string;
}>();

const showDialog = ref(false);
const orderDetail = useDataDetail<MaterialPurchaseOrderDto>();

const dialogTitle = computed(() => (orderDetail.data?.no ? `采购单详情 - ${orderDetail.data.no}` : '采购单详情'));

const loadOrder = async () => {
  if (!props.no) return;
  try {
    orderDetail.startLoading();
    const order = await materialPurchaseOrderApi.getByNo(props.no);
    orderDetail.load(order);
  } finally {
    orderDetail.finishLoading();
  }
};

watch(showDialog, newVal => {
  if (newVal) loadOrder();
});
</script>
