<template>
  <el-dialog v-model="visible" destroy-on-close title="税率明细" width="500px">
    <div v-if="loading" class="text-center py-8">
      <el-icon class="is-loading"><Loading /></el-icon>
      <span class="ml-2">加载中...</span>
    </div>
    <div v-else-if="!country || !date" class="text-center py-8 text-gray-400">
      缺少国家或日期信息，无法查询税率
    </div>
    <div v-else-if="taxRates.length === 0" class="text-center py-8 text-gray-400">
      未找到该国家在 {{ date }} 的税率配置
    </div>
    <div v-else>
      <div class="mb-3 text-gray-600">
        国家：<strong>{{ country }}</strong>，
        日期：<strong>{{ date }}</strong>
      </div>
      <el-table :data="taxRates" border size="small">
        <el-table-column label="税种类型" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.taxCategory === 'BASE'" type="primary" size="small">基础税率</el-tag>
            <el-tag v-else type="info" size="small">附加税率</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="税种名称" prop="taxType" min-width="120" />
        <el-table-column align="right" label="税率(%)" width="100">
          <template #default="{ row }">{{ (row.rate * 100).toFixed(2) }}</template>
        </el-table-column>
      </el-table>
      <div class="mt-3 p-2 bg-gray-50 rounded">
        <span class="text-gray-600">总税率：</span>
        <strong class="text-primary">{{ (totalRate * 100).toFixed(2) }}%</strong>
      </div>
    </div>
    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { ref, computed, watch } from 'vue';
import { Loading } from '@element-plus/icons-vue';
import monthlyTaxRateApi from '@/application/api/monthlyTaxRateApi.ts';
import type { TaxRateDto } from '@/application/model/dto/TaxRateDto';

const visible = ref(false);
const loading = ref(false);
const country = ref<string>();
const date = ref<string>();
const taxRates = ref<TaxRateDto[]>([]);

const totalRate = computed(() => {
  return taxRates.value.reduce((sum, r) => sum + (r.rate ?? 0), 0);
});

const open = async (countryCode: string, shipDate: string) => {
  country.value = countryCode;
  date.value = shipDate;
  visible.value = true;
  loading.value = true;
  taxRates.value = [];
  try {
    if (countryCode && shipDate) {
      taxRates.value = await monthlyTaxRateApi.findByCountryAndDate(countryCode, shipDate);
    }
  } finally {
    loading.value = false;
  }
};

defineExpose({ open });
</script>