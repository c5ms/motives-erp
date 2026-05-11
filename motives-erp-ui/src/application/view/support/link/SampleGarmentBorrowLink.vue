<template>
  <el-link type="primary" @click="showDialog = true">
    <slot>{{ no }}</slot>
  </el-link>
  <app-window v-model="showDialog" :title="dialogTitle" height="90%" width="1200px" @close="showDialog = false">
    <div v-if="borrowDetail.isLoading" class="text-center py-8">加载中...</div>
    <div v-else-if="borrowDetail.isReady && borrowDetail.data" class="space-y-4 p-4 overflow-auto">
      <div class="space-y-4">
        <el-descriptions :column="2" border>
          <el-descriptions-item :span="2" label="借样单号">{{ borrowDetail.data.no || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowStatus" :value="borrowDetail.data.status" />
          </el-descriptions-item>
          <el-descriptions-item label="借样人">{{ borrowDetail.data.borrower || '-' }}</el-descriptions-item>
          <el-descriptions-item label="借样日期">{{ borrowDetail.data.borrowDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="借样对象">
            <app-dict-render :dictionary="SysDictionary.BorrowObjectType" :value="borrowDetail.data.borrowObject" />
          </el-descriptions-item>
          <el-descriptions-item label="归还日期">{{ borrowDetail.data.returnDueDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="客户" v-if="borrowDetail.data.customer">{{ borrowDetail.data.customer?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="工厂" v-if="borrowDetail.data.factory">{{ borrowDetail.data.factory?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="供应商" v-if="borrowDetail.data.supplier">{{ borrowDetail.data.supplier?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="原因" :span="2">{{ borrowDetail.data.reason || '-' }}</el-descriptions-item>
        </el-descriptions>

        <el-descriptions :column="4" border title="数量统计" v-if="borrowDetail.data.status !== 'DRAFT'">
          <el-descriptions-item label="借出数量">{{ borrowDetail.data.borrowQty || 0 }}</el-descriptions-item>
          <el-descriptions-item label="已归还">{{ borrowDetail.data.returnedQty || 0 }}</el-descriptions-item>
          <el-descriptions-item label="已丢失">{{ borrowDetail.data.lostQty || 0 }}</el-descriptions-item>
          <el-descriptions-item label="剩余待归还">{{ (borrowDetail.data.borrowQty || 0) - (borrowDetail.data.returnedQty || 0) - (borrowDetail.data.lostQty || 0) }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="borrowDetail.data.items?.length">
          <div class="text-lg font-semibold mb-2 border-b border-b-gray-300 pb-1">借样明细</div>
          <el-table :data="borrowDetail.data.items" border>
            <el-table-column label="款号" width="120">
              <template #default="{ row }">
                <span>{{ row.stock?.style?.styleNo || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="颜色" width="100">
              <template #default="{ row }">
                <span>{{ row.stock?.color || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="尺码" width="80">
              <template #default="{ row }">
                <span>{{ row.stock?.size || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="借出数量" prop="borrowQty" width="100" align="center" />
            <el-table-column label="已归还" prop="returnedQty" width="100" align="center" />
            <el-table-column label="已丢失" prop="lostQty" width="100" align="center" />
            <el-table-column label="剩余归还" width="100" align="center">
              <template #default="{ row }">
                <span>{{ (row.borrowQty || 0) - (row.returnedQty || 0) - (row.lostQty || 0) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="物流单号" prop="trackingNumber" min-width="150" />
          </el-table>
        </div>
      </div>
    </div>
    <div v-else-if="!borrowDetail.isLoading" class="text-center py-8 text-gray-500">借样单不存在</div>
  </app-window>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentDto';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentApi';
import SysDictionary from '@/application/dictionary/SysDictionary';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import AppWindow from '@/framework/component/AppWindow.vue';

const props = defineProps<{
  id?: number;
  no?: string;
}>();

const showDialog = ref(false);
const borrowDetail = useDataDetail<SampleGarmentBorrowDto>();

const dialogTitle = computed(() => (borrowDetail.data?.no ? `借样单详情 - ${borrowDetail.data.no}` : '借样单详情'));

const loadBorrowDetail = async () => {
  if (!props.id) return;
  try {
    borrowDetail.startLoading();
    const borrow = await sampleGarmentBorrowApi.getById(props.id);
    borrowDetail.load(borrow);
  } finally {
    borrowDetail.finishLoading();
  }
};

watch(showDialog, newVal => {
  if (newVal) loadBorrowDetail();
});
</script>