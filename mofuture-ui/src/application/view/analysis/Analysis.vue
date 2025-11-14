<template>
  <div class="min-h-screen bg-gray-50">
    <!-- 顶部导航 -->
    <nav class="bg-white shadow-sm">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex">
            <div class="flex-shrink-0 flex items-center">
              <h1 class="text-xl font-bold text-gray-900">外贸经营分析中心</h1>
            </div>
          </div>
          <div class="flex items-center space-x-4">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="onDateRangeChange"
            ></el-date-picker>
            <button class="bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary/90 transition-colors flex items-center">
              <i class="fa fa-download mr-2"></i>
              <span>导出报告</span>
            </button>
          </div>
        </div>
      </div>
    </nav>

    <!-- 主要内容区 -->
    <main class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
      <!-- 业务概览卡片 -->
      <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
        <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-medium text-gray-500">出口总额</h3>
            <span class="text-green-500 text-sm">+12.5%</span>
          </div>
          <div class="flex items-baseline">
            <p class="text-2xl font-semibold text-gray-900">$2.8M</p>
            <p class="ml-2 text-sm text-gray-500">较上季度</p>
          </div>
          <div class="mt-4">
            <div class="h-1 bg-gray-100 rounded-full">
              <div class="h-1 bg-primary rounded-full" style="width: 75%"></div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-medium text-gray-500">订单数量</h3>
            <span class="text-green-500 text-sm">+8.2%</span>
          </div>
          <div class="flex items-baseline">
            <p class="text-2xl font-semibold text-gray-900">1,285</p>
            <p class="ml-2 text-sm text-gray-500">较上季度</p>
          </div>
          <div class="mt-4">
            <div class="h-1 bg-gray-100 rounded-full">
              <div class="h-1 bg-primary rounded-full" style="width: 65%"></div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-medium text-gray-500">客户数量</h3>
            <span class="text-green-500 text-sm">+5.1%</span>
          </div>
          <div class="flex items-baseline">
            <p class="text-2xl font-semibold text-gray-900">285</p>
            <p class="ml-2 text-sm text-gray-500">较上季度</p>
          </div>
          <div class="mt-4">
            <div class="h-1 bg-gray-100 rounded-full">
              <div class="h-1 bg-primary rounded-full" style="width: 55%"></div>
            </div>
          </div>
        </div>

        <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-medium text-gray-500">平均订单金额</h3>
            <span class="text-green-500 text-sm">+3.8%</span>
          </div>
          <div class="flex items-baseline">
            <p class="text-2xl font-semibold text-gray-900">$2,223</p>
            <p class="ml-2 text-sm text-gray-500">较上季度</p>
          </div>
          <div class="mt-4">
            <div class="h-1 bg-gray-100 rounded-full">
              <div class="h-1 bg-primary rounded-full" style="width: 45%"></div>
            </div>
          </div>
        </div>
      </div>

      <!-- 主要分析区域 -->
      <div class="grid grid-cols-12 gap-6">
        <!-- 左侧面板 -->
        <div class="col-span-8 space-y-6">
          <!-- 出口趋势分析 -->
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-semibold text-gray-900">出口趋势分析</h2>
              <div class="flex space-x-2">
                <button class="px-3 py-1 text-xs rounded-full bg-primary/10 text-primary">季度</button>
                <button class="px-3 py-1 text-xs rounded-full bg-gray-100 text-gray-600">年度</button>
              </div>
            </div>
            <div class="h-80">
              <canvas ref="salesTrendChart"></canvas>
            </div>
          </div>

          <!-- 产品分析 -->
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-semibold text-gray-900">产品分析</h2>
              <div class="flex items-center space-x-4">
                <el-select v-model="selectedProductCategory" placeholder="选择产品类别" size="small">
                  <el-option label="全部类别" value="all"/>
                  <el-option label="上衣" value="tops"/>
                  <el-option label="裤装" value="pants"/>
                  <el-option label="外套" value="outerwear"/>
                  <el-option label="裙装" value="dresses"/>
                </el-select>
                <button class="text-primary text-sm hover:text-primary/80">
                  查看详情 <i class="fa fa-angle-right ml-1"></i>
                </button>
              </div>
            </div>
            <div class="grid grid-cols-2 gap-6">
              <div class="h-64">
                <canvas ref="productCategoryChart"></canvas>
              </div>
              <div class="space-y-4">
                <div v-for="(item, index) in topProducts" :key="index" class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                  <div class="flex items-center">
                    <div class="w-2 h-2 rounded-full" :class="getCategoryColor(item.category)"></div>
                    <span class="ml-2 text-sm text-gray-600">{{ item.name }}</span>
                  </div>
                  <div class="text-sm font-medium text-gray-900">${{ item.revenue }}</div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧面板 -->
        <div class="col-span-4 space-y-6">
          <!-- 市场分布 -->
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <h2 class="text-lg font-semibold text-gray-900 mb-6">市场分布</h2>
            <div class="h-80">
              <div ref="marketDistributionChart" style="width: 100%; height: 100%;"></div>
            </div>
          </div>

          <!-- 客户分析 -->
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-semibold text-gray-900">客户分析</h2>
              <button class="text-primary text-sm hover:text-primary/80">
                查看全部 <i class="fa fa-angle-right ml-1"></i>
              </button>
            </div>
            <div class="space-y-4">
              <div v-for="(customer, index) in topCustomers" :key="index" class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                <div class="flex items-center">
                  <img :src="customer.avatar" alt="客户头像" class="w-8 h-8 rounded-full">
                  <div class="ml-3">
                    <p class="text-sm font-medium text-gray-900">{{ customer.name }}</p>
                    <p class="text-xs text-gray-500">{{ customer.country }}</p>
                  </div>
                </div>
                <div class="text-sm font-medium text-gray-900">${{ customer.total }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 底部分析区域 -->
      <div class="grid grid-cols-12 gap-6 mt-6">
        <!-- 订单分析 -->
        <div class="col-span-8">
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <div class="flex items-center justify-between mb-6">
              <h2 class="text-lg font-semibold text-gray-900">订单分析</h2>
              <div class="flex items-center space-x-4">
                <el-select v-model="selectedOrderStatus" placeholder="订单状态" size="small">
                  <el-option label="全部状态" value="all"/>
                  <el-option label="待付款" value="pending"/>
                  <el-option label="生产中" value="processing"/>
                  <el-option label="已发货" value="shipped"/>
                  <el-option label="已完成" value="completed"/>
                </el-select>
                <button class="text-primary text-sm hover:text-primary/80">
                  查看详情 <i class="fa fa-angle-right ml-1"></i>
                </button>
              </div>
            </div>
            <div class="overflow-x-auto">
              <table class="min-w-full divide-y divide-gray-200">
                <thead class="bg-gray-50">
                <tr>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">订单编号</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">客户</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">日期</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">金额</th>
                  <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                </tr>
                </thead>
                <tbody class="bg-white divide-y divide-gray-200">
                <tr v-for="(order, index) in recentOrders" :key="index">
                  <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ order.orderNumber }}</td>
                  <td class="px-6 py-4 whitespace-nowrap">
                    <div class="flex items-center">
                      <img :src="order.customer.avatar" alt="客户头像" class="w-8 h-8 rounded-full">
                      <div class="ml-3">
                        <p class="text-sm font-medium text-gray-900">{{ order.customer.name }}</p>
                        <p class="text-xs text-gray-500">{{ order.customer.country }}</p>
                      </div>
                    </div>
                  </td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.date }}</td>
                  <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">${{ order.amount }}</td>
                  <td class="px-6 py-4 whitespace-nowrap">
                      <span :class="getStatusClass(order.status)" class="px-2 py-1 text-xs font-medium rounded-full">
                        {{ order.status }}
                      </span>
                  </td>
                </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- 业务洞察 -->
        <div class="col-span-4">
          <div class="bg-white rounded-xl shadow-sm p-6 border border-gray-100">
            <h2 class="text-lg font-semibold text-gray-900 mb-6">业务洞察</h2>
            <div class="space-y-4">
              <div v-for="(insight, index) in businessInsights" :key="index" class="p-4 bg-gray-50 rounded-lg">
                <div class="flex items-start">
                  <div class="flex-shrink-0">
                    <i :class="insight.icon" class="text-primary"></i>
                  </div>
                  <div class="ml-3">
                    <h3 class="text-sm font-medium text-gray-900">{{ insight.title }}</h3>
                    <p class="mt-1 text-sm text-gray-500">{{ insight.description }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import {onMounted, ref} from 'vue';
import * as echarts from 'echarts';
import Chart from 'chart.js/auto';

// 状态变量
const dateRange = ref([new Date('2023-01-01'), new Date('2023-12-31')]);
const selectedProductCategory = ref('all');
const selectedOrderStatus = ref('all');

// 图表引用
const salesTrendChart = ref(null);
const productCategoryChart = ref(null);
const marketDistributionChart = ref(null);

// 数据
const topProducts = ref([
  {name: '棉质T恤', category: '上衣', revenue: '254,000'},
  {name: '牛仔裤', category: '裤装', revenue: '421,875'},
  {name: '运动外套', category: '外套', revenue: '273,000'},
  {name: '连衣裙', category: '裙装', revenue: '124,500'},
  {name: '休闲衬衫', category: '上衣', revenue: '343,000'}
]);

const topCustomers = ref([
  {name: 'Fashion Retail Co.', country: '美国', total: '1,245,000', avatar: 'https://picsum.photos/id/1/100/100'},
  {name: 'Global Textiles Ltd.', country: '英国', total: '985,000', avatar: 'https://picsum.photos/id/2/100/100'},
  {name: 'StyleModel Wholesale Inc.', country: '德国', total: '876,000', avatar: 'https://picsum.photos/id/3/100/100'},
  {name: 'Trendy Fashion Co.', country: '法国', total: '654,000', avatar: 'https://picsum.photos/id/4/100/100'}
]);

const recentOrders = ref([
  {
    orderNumber: '#ORD-2023-1058',
    customer: {name: 'Fashion Retail Co.', country: '美国', avatar: 'https://picsum.photos/id/1/100/100'},
    date: '2023-05-20',
    amount: '24,500.00',
    status: '已发货'
  },
  {
    orderNumber: '#ORD-2023-1057',
    customer: {name: 'Global Textiles Ltd.', country: '英国', avatar: 'https://picsum.photos/id/2/100/100'},
    date: '2023-05-20',
    amount: '18,900.00',
    status: '生产中'
  },
  {
    orderNumber: '#ORD-2023-1056',
    customer: {name: 'StyleModel Wholesale Inc.', country: '德国', avatar: 'https://picsum.photos/id/3/100/100'},
    date: '2023-05-19',
    amount: '36,200.00',
    status: '已完成'
  }
]);

const businessInsights = ref([
  {
    icon: 'fa fa-arrow-trend-up text-green-500',
    title: '市场增长机会',
    description: '北美市场对运动休闲服装的需求增长显著，建议增加相关产品线。'
  },
  {
    icon: 'fa fa-chart-line text-blue-500',
    title: '产品趋势',
    description: '环保面料产品订单量同比增长35%，建议扩大可持续产品系列。'
  },
  {
    icon: 'fa fa-lightbulb text-yellow-500',
    title: '运营优化',
    description: '通过优化供应链，可以将订单交付时间缩短20%。'
  }
]);

// 方法
const onDateRangeChange = (val) => {
  console.log('日期范围已更改:', val);
  updateCharts();
};

const updateCharts = () => {
  // 更新图表数据
};

const getCategoryColor = (category) => {
  const colors = {
    '上衣': 'bg-blue-500',
    '裤装': 'bg-green-500',
    '外套': 'bg-yellow-500',
    '裙装': 'bg-purple-500'
  };
  return colors[category] || 'bg-gray-500';
};

const getStatusClass = (status) => {
  const classes = {
    '已完成': 'bg-green-100 text-green-800',
    '生产中': 'bg-yellow-100 text-yellow-800',
    '已发货': 'bg-blue-100 text-blue-800',
    '待付款': 'bg-purple-100 text-purple-800'
  };
  return classes[status] || 'bg-gray-100 text-gray-800';
};

// 生命周期钩子
onMounted(() => {
  // 初始化销售趋势图表
  const salesCtx = salesTrendChart.value.getContext('2d');
  new Chart(salesCtx, {
    type: 'line',
    data: {
      labels: ['Q1', 'Q2', 'Q3', 'Q4'],
      datasets: [
        {
          label: '2023年出口额',
          data: [1850000, 2100000, 1950000, 2400000],
          borderColor: '#165DFF',
          backgroundColor: 'rgba(22, 93, 255, 0.1)',
          tension: 0.3,
          fill: true
        },
        {
          label: '2022年出口额',
          data: [1500000, 1750000, 1600000, 2000000],
          borderColor: '#86909C',
          backgroundColor: 'rgba(134, 144, 156, 0.1)',
          tension: 0.3,
          fill: true
        }
      ]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'top',
          labels: {
            usePointStyle: true,
            boxWidth: 6
          }
        },
        tooltip: {
          mode: 'index',
          intersect: false,
          backgroundColor: 'rgba(255, 255, 255, 0.9)',
          titleColor: '#1D2129',
          bodyColor: '#4E5969',
          borderColor: '#E5E6EB',
          borderWidth: 1,
          padding: 10,
          boxPadding: 5,
          usePointStyle: true,
          callbacks: {
            label: function (context) {
              let label = context.dataset.label || '';
              if (label) {
                label += ': ';
              }
              if (context.parsed.y !== null) {
                label += new Intl.NumberFormat('en-US', {style: 'currency', currency: 'USD'}).format(context.parsed.y);
              }
              return label;
            }
          }
        }
      },
      scales: {
        x: {
          grid: {
            display: false
          }
        },
        y: {
          beginAtZero: true,
          ticks: {
            callback: function (value) {
              return value >= 1000000 ? value / 1000000 + 'M' : value / 1000 + 'K';
            }
          }
        }
      }
    }
  });

  // 初始化产品类别图表
  const categoryCtx = productCategoryChart.value.getContext('2d');
  new Chart(categoryCtx, {
    type: 'doughnut',
    data: {
      labels: ['上衣', '裤装', '外套', '裙装', '其他'],
      datasets: [{
        data: [35, 25, 20, 15, 5],
        backgroundColor: [
          '#165DFF',
          '#0FC6C2',
          '#722ED1',
          '#FF7D00',
          '#86909C'
        ],
        borderWidth: 0,
        hoverOffset: 4
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'bottom',
          labels: {
            usePointStyle: true,
            boxWidth: 6,
            padding: 15
          }
        },
        tooltip: {
          backgroundColor: 'rgba(255, 255, 255, 0.9)',
          titleColor: '#1D2129',
          bodyColor: '#4E5969',
          borderColor: '#E5E6EB',
          borderWidth: 1,
          padding: 10,
          boxPadding: 5,
          usePointStyle: true,
          callbacks: {
            label: function (context) {
              const label = context.label || '';
              const value = context.parsed || 0;
              const total = context.dataset.data.reduce((a, b) => a + b, 0);
              const percentage = Math.round((value / total) * 100);
              return `${label}: ${percentage}%`;
            }
          }
        }
      },
      cutout: '70%'
    }
  });

  // 初始化市场分布图表
  const marketEchart = echarts.init(marketDistributionChart.value);
  const marketOption = {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    series: [
      {
        name: '市场分布',
        type: 'pie',
        radius: ['40%', '75%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 5,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '20',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          {value: 35, name: '北美'},
          {value: 25, name: '欧洲'},
          {value: 20, name: '东南亚'},
          {value: 15, name: '中东'},
          {value: 5, name: '其他'}
        ]
      }
    ]
  };
  marketEchart.setOption(marketOption);

  // 监听窗口大小变化
  const handleResize = () => {
    if (marketEchart) marketEchart.resize();
  };

  window.addEventListener('resize', handleResize);
});
</script>

<style scoped>
@import "tailwindcss";

:root {
  --primary: #165DFF;
  --secondary: #0FC6C2;
  --warning: #FF7D00;
  --danger: #F53F3F;
  --success: #00B42A;
  --info: #86909C;
  --light: #F2F3F5;
  --dark: #1D2129;
}
</style>
