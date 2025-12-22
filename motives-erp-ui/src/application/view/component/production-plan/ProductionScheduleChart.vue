<template>
  <div class="bg-orange-50 p-2 border border-gray-200">
    <div ref="chartRef" style="width: 100%; height: 200px;"></div>
  </div>
</template>

<script setup lang="ts">
import {ref, watch, onMounted, onUnmounted, nextTick} from "vue";
import * as echarts from "echarts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";

const props = defineProps<{
  schedules: ProductionScheduleDto[];
}>();

const chartRef = ref<HTMLDivElement | null>(null);
let chartInstance: echarts.ECharts | null = null;

const updateChart = () => {
  if (!chartRef.value) return;
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value);
  }
  const factoryMap = new Map<string, number>();
  props.schedules.forEach(schedule => {
    if (schedule.factory?.shortName && schedule.quantity) {
      const factoryName = schedule.factory.shortName!;
      const existing = factoryMap.get(factoryName) || 0;
      factoryMap.set(factoryName, existing + (schedule.quantity || 0));
    }
  });
  const factories = Array.from(factoryMap.keys());
  const quantities = factories.map(factory => factoryMap.get(factory) || 0);
  const option = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      },
      formatter: (params: any) => {
        const param = params[0];
        return `${param.name}<br/>${param.seriesName}: ${param.value} 件`;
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
      data: factories,
      axisLabel: {
        rotate: factories.length > 4 ? 45 : 0,
        interval: 0
      }
    },
    yAxis: {
      type: 'value',
      name: '排产数量(件)',
      axisLabel: {
        formatter: '{value}'
      }
    },
    series: [
      {
        name: '排产数量',
        type: 'bar',
        data: quantities,
        itemStyle: {
          color: '#409EFF'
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

watch(() => props.schedules, () => {
  nextTick(() => {
    updateChart();
  });
}, {deep: true});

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
