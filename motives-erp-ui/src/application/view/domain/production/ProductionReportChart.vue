<template>
  <div class="bg-orange-50 p-2 border border-gray-200">
    <div ref="chartRef" style="width: 100%; height: 200px"></div>
  </div>
</template>

<script lang="ts" setup>
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue';
import * as echarts from 'echarts';
import type { ProductionReportDto } from '@/application/model/dto/ProductionReportDto';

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
  const dateMap = new Map<string, { online: number; offline: number; packaging: number }>();
  props.reports.forEach(report => {
    if (report.reportDate) {
      const date = report.reportDate;
      const online = report.onlineQuantity || 0;
      const offline = report.offlineQuantity || 0;
      const packaging = report.packagingQuantity || 0;
      const existing = dateMap.get(date) || { online: 0, offline: 0, packaging: 0 };
      dateMap.set(date, {
        online: existing.online + online,
        offline: existing.offline + offline,
        packaging: existing.packaging + packaging,
      });
    }
  });
  const dates = Array.from(dateMap.keys()).sort();
  const onlineQuantities = dates.map(date => dateMap.get(date)?.online || 0);
  const offlineQuantities = dates.map(date => dateMap.get(date)?.offline || 0);
  const packagingQuantities = dates.map(date => dateMap.get(date)?.packaging || 0);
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
      },
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true,
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLabel: {
        formatter: (value: string) => {
          return value.substring(5);
        },
      },
    },
    yAxis: {
      type: 'value',
      name: '数量 (件)',
      axisLabel: {
        formatter: '{value}',
      },
    },
    series: [
      {
        name: '下线数量',
        type: 'line',
        smooth: true,
        data: offlineQuantities,
        itemStyle: {
          color: '#67C23A',
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
              { offset: 1, color: 'rgba(103, 194, 58, 0.1)' },
            ],
          },
        },
      },
      {
        name: '上线数量',
        type: 'line',
        smooth: true,
        data: onlineQuantities,
        itemStyle: {
          color: '#409EFF',
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.1)' },
            ],
          },
        },
      },
      {
        name: '包装数量',
        type: 'line',
        smooth: true,
        data: packagingQuantities,
        itemStyle: {
          color: '#E6A23C',
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(230, 162, 60, 0.3)' },
              { offset: 1, color: 'rgba(230, 162, 60, 0.1)' },
            ],
          },
        },
      },
    ],
  };
  chartInstance.setOption(option);
};

const handleChartResize = () => {
  if (chartInstance) {
    chartInstance.resize();
  }
};

watch(
  () => props.reports,
  () => {
    nextTick(() => {
      updateChart();
      handleChartResize();
    });
  },
  { deep: true },
);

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
