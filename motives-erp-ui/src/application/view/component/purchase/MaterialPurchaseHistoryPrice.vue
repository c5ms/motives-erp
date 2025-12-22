<template>
  <div class=" flex flex-col space-y-1">
    <div class="bg-white rounded border border-gray-200 p-2">
      <div ref="chartRef" style="width: 100%; height: 200px;"></div>
    </div>
    <div class="">
      <el-table height="450px" row-key="id" border :data="historyList" highlight-current-row show-overflow-tooltip size="small">
        <el-table-column label="采购日期" prop="purchaseDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)" fixed="left"/>
        <el-table-column label="采购单" prop="materialPurchaseOrder.no" width="120" v-slot="{row}">
          <span v-if="row.materialPurchaseOrder?.no">{{ row.materialPurchaseOrder.no }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="合同编号" prop="contractNo" width="150" v-slot="{row}">
          <span v-if="row.contractNo">{{ row.contractNo }}</span>
          <span v-else-if="row.customContractNo" class="text-gray-500">{{ row.customContractNo }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="供应商" prop="supplier.name" width="150" v-slot="{row}">
          <div v-if="row.supplier">
            <div>{{ row.supplier.name }}</div>
            <div v-if="row.supplier.shortName" class="text-xs text-gray-500">{{ row.supplier.shortName }}</div>
          </div>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
        <el-table-column label="采购数量" prop="quantity" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="单价" prop="unitPrice" width="100" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="币种" prop="currency" width="80" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
        <el-table-column label="总金额" width="120" align="right" v-slot="{row}">
          <span v-if="row.quantity && row.unitPrice">{{ (row.quantity * row.unitPrice).toFixed(2) }}</span>
          <span v-else class="text-gray-400">-</span>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref, watch, onMounted, onUnmounted, nextTick} from "vue";
import * as echarts from "echarts";
import materialPurchaseHistoryApi from "@/application/api/materialPurchaseHistoryApi.ts";
import type MaterialPurchaseHistoryDto from "@/application/model/dto/MaterialPurchaseHistoryDto";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import {SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  supplierMaterialId?: number
}>()

const chartRef = ref<HTMLDivElement | null>(null);
let chartInstance: echarts.ECharts | null = null;
const historyList = ref<MaterialPurchaseHistoryDto[]>([]);
const loading = ref(false);

const loadHistory = async () => {
  if (!props.supplierMaterialId) {
    historyList.value = [];
    updateChart();
    return;
  }
  try {
    loading.value = true;
    const result = await materialPurchaseHistoryApi.queryBySupplierMaterial(props.supplierMaterialId);
    historyList.value = result || [];
    updateChart();
  } catch (e) {
    console.error('加载采购历史失败', e);
    historyList.value = [];
    updateChart();
  } finally {
    loading.value = false;
  }
};

const updateChart = () => {
  if (!chartRef.value) return;
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }
  
  const sortedHistory = [...historyList.value].sort((a, b) => {
    if (!a.purchaseDate || !b.purchaseDate) return 0;
    return a.purchaseDate.localeCompare(b.purchaseDate);
  });
  
  const dates = sortedHistory.map(item => item.purchaseDate || '').filter(Boolean);
  const prices = sortedHistory.map(item => item.unitPrice || 0);
  
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const param = params[0];
        const data = sortedHistory[param.dataIndex];
        let result = `${param.axisValue}<br/>`;
        result += `单价: ${param.value} ${data?.currency || ''}<br/>`;
        if (data?.quantity) {
          result += `数量: ${data.quantity}<br/>`;
        }
        if (data?.quantity && data?.unitPrice) {
          result += `总金额: ${(data.quantity * data.unitPrice).toFixed(2)}`;
        }
        return result;
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        formatter: (value: string) => {
          return value ? value.substring(5) : '';
        }
      }
    },
    yAxis: {
      type: 'value',
      name: '单价',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [
      {
        name: '单价',
        type: 'line',
        smooth: true,
        data: prices,
        itemStyle: {
          color: '#409EFF'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              {offset: 0, color: 'rgba(64, 158, 255, 0.3)'},
              {offset: 1, color: 'rgba(64, 158, 255, 0.1)'}
            ]
          }
        }
      }
    ]
  };
  chartInstance.setOption(option);
};

const handleChartResize = () => {
  if (chartInstance) {
    chartInstance.resize();
  }
};

watch(() => props.supplierMaterialId, () => {
  loadHistory();
}, {immediate: true});

onMounted(() => {
  nextTick(() => {
    if (chartRef.value && !chartInstance) {
      chartInstance = echarts.init(chartRef.value);
      updateChart();
      window.addEventListener('resize', handleChartResize);
    }
  });
});

onUnmounted(() => {
  if (chartInstance) {
    window.removeEventListener('resize', handleChartResize);
    chartInstance.dispose();
    chartInstance = null;
  }
});
</script>
