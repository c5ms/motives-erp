<template>
  <div class="bg-orange-50 p-2 border border-gray-200">
    <div ref="chartRef" style="width: 100%; height: 200px;"></div>
  </div>
</template>

<script setup lang="ts">
import {ref, watch, onMounted, onUnmounted, nextTick} from "vue";
import * as echarts from "echarts";
import type ProductionReportDto from "@/application/model/dto/ProductionReportDto.ts";

const props = defineProps<{
  reports: ProductionReportDto[];
}>();

const chartRef = ref<HTMLDivElement | null>(null);
let chartInstance: echarts.ECharts | null = null;
let resizeObserver: ResizeObserver | null = null;

const updateChart = () => {
  if (!chartRef.value) return;
  if (!chartInstance) {
    const rect = chartRef.value.getBoundingClientRect();
    if (rect.width > 0 && rect.height > 0) {
      chartInstance = echarts.init(chartRef.value);
    } else {
      return;
    }
  }
  const dateMap = new Map<string, {quantity: number, defective: number}>();
  props.reports.forEach(report => {
    if (report.reportDate) {
      const date = report.reportDate;
      const total = report.quantity || 0;
      const defective = report.defectiveQuantity || 0;
      const existing = dateMap.get(date) || {quantity: 0, defective: 0};
      dateMap.set(date, {
        quantity: existing.quantity + total,
        defective: existing.defective + defective
      });
    }
  });
  const dates = Array.from(dateMap.keys()).sort();
  const quantities = dates.map(date => dateMap.get(date)?.quantity || 0);
  const defectives = dates.map(date => dateMap.get(date)?.defective || 0);
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        let result = `${params[0].axisValue}<br/>`;
        params.forEach((param: any) => {
          result += `${param.seriesName}: ${param.value} 件<br/>`;
        });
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
          return value.substring(5);
        }
      }
    },
    yAxis: {
      type: 'value',
      name: '生产数量(件)',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [
      {
        name: '生产数量',
        type: 'line',
        smooth: true,
        data: quantities,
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
      },
      {
        name: 'B品数量',
        type: 'line',
        smooth: true,
        data: defectives,
        itemStyle: {
          color: '#F56C6C'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              {offset: 0, color: 'rgba(245, 108, 108, 0.3)'},
              {offset: 1, color: 'rgba(245, 108, 108, 0.1)'}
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

watch(() => props.reports, () => {
  nextTick(() => {
    updateChart();
    handleChartResize();
  });
}, {deep: true});

onMounted(() => {
  nextTick(() => {
    if (chartRef.value && !chartInstance) {
      window.addEventListener('resize', handleChartResize);
      
      if (ResizeObserver && chartRef.value) {
        resizeObserver = new ResizeObserver(() => {
          if (!chartInstance && chartRef.value) {
            const rect = chartRef.value.getBoundingClientRect();
            if (rect.width > 0 && rect.height > 0) {
              updateChart();
            }
          } else {
            handleChartResize();
          }
        });
        resizeObserver.observe(chartRef.value);
      }
      
      updateChart();
    }
  });
});

onUnmounted(() => {
  if (resizeObserver) {
    resizeObserver.disconnect();
    resizeObserver = null;
  }
  if (chartInstance) {
    window.removeEventListener('resize', handleChartResize);
    chartInstance.dispose();
    chartInstance = null;
  }
});
</script>
