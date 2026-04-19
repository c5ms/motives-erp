<template>
  <app-page>
    <app-grid-view :grid="summaryGrid" pagination query-form-label-width="5em" show-query-form @query="querySummaries">
      <template #form>
        <app-grid-param label="年">
          <el-input-number v-model="summaryGridParams.query.year" :controls="false" :min="2000" :max="2100" class="w-full" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="月">
          <el-input-number v-model="summaryGridParams.query.month" :controls="false" :max="12" :min="1" class="w-full" clearable placeholder="全部"/>
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="openEditor()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySummaries()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySummaries(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="summaryGrid.rows" border height="100%" highlight-current-row :row-key="rowKey" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(openEditFromRow)" align="center" label="年" prop="year" width="90"/>
          <el-table-column :formatter="appGridFormatter.link(openEditFromRow)" align="center" label="月" prop="month" width="80"/>
          <el-table-column align="center" label="币种数" prop="currencyCount" width="100"/>
          <el-table-column label="维护人" prop="maintainedBy" min-width="120"/>
          <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_datetime)" label="维护时间" prop="maintainedAt" width="170"/>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="editorVisible" destroy-on-close title="月度汇率" width="640px" @closed="resetEditor">
      <div class="space-y-3">
        <div class="flex flex-wrap items-center gap-2">
          <span class="text-gray-600">年份</span>
          <el-input-number v-model="editYear" :controls="false" :disabled="lockYearMonth" :max="2100" :min="2000" class="w-32"/>
          <span class="text-gray-600">月份</span>
          <el-input-number v-model="editMonth" :controls="false" :disabled="lockYearMonth" :max="12" :min="1" class="w-28"/>
          <el-button :loading="editorLoading" type="primary" @click="handleCopyFromLastMonth">复制上月</el-button>
        </div>
        <el-table :data="rateRows" border size="small">
          <el-table-column label="币种" prop="currency" width="100"/>
          <el-table-column label="名称" min-width="120" prop="label"/>
          <el-table-column align="right" label="对美元汇率" min-width="160">
            <template #default="{ row }">
              <el-input-number
                v-model="row.rate"
                :controls="false"
                :disabled="row.currency === SystemConsts.currency_usd"
                :min="0"
                :precision="6"
                class="w-full"
                placeholder="必填"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="editorVisible = false">取消</el-button>
        <el-button :loading="editorLoading" type="primary" @click="submitEditor">保存</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { ref } from 'vue'
import { Plus, RefreshLeft, Search } from '@element-plus/icons-vue'
import AppPage from '@/framework/layout/AppPage.vue'
import AppGridView from '@/framework/component/AppGridView.vue'
import AppGridParam from '@/framework/component/AppGridParam.vue'
import useDataGrid from '@/framework/util/useDataGrid.ts'
import useDataGridParams from '@/framework/util/useDataGridParams.ts'
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx'
import exchangeRateApi from '@/application/api/exchangeRateApi.ts'
import type { MonthlyExchangeRateSummaryDto } from '@/application/model/dto/MonthlyExchangeRateSummaryDto'
import type { ExchangeRateMonthSummaryQuery } from '@/application/api/exchangeRateApi'
import Notifier from '@/framework/util/Notifier.ts'
import { SystemConsts } from '@/application/common/SystemConsts'

interface RateRow {
  currency: string
  label?: string
  rate?: number
}

const summaryGrid = useDataGrid<MonthlyExchangeRateSummaryDto>()
const summaryGridParams = useDataGridParams<ExchangeRateMonthSummaryQuery>({})

const editorVisible = ref(false)
const editorLoading = ref(false)
const lockYearMonth = ref(false)
const editYear = ref<number>()
const editMonth = ref<number>()
const rateRows = ref<RateRow[]>([])

const rowKey = (row: MonthlyExchangeRateSummaryDto) => `${row.year ?? ''}-${row.month ?? ''}`

const querySummaries = async (reset = false) => {
  try {
    reset && summaryGridParams.reset()
    summaryGrid.startLoading()
    const result = await exchangeRateApi.listMonthSummaries(summaryGridParams.query, summaryGrid.pagination)
    summaryGrid.updatePage(result)
  } finally {
    summaryGrid.finishLoading()
  }
}

const resetEditor = () => {
  rateRows.value = []
  lockYearMonth.value = false
}

const loadEditorRows = async (year: number, month: number) => {
  const [currencies, bundle] = await Promise.all([
    exchangeRateApi.listEnabledCurrencies(),
    exchangeRateApi.getByYearMonth(year, month).catch(() => ({ year, month, rates: [] })),
  ])
  const byCode = new Map((bundle.rates ?? []).filter(r => r.currency).map(r => [r.currency!, r.rate]))
  rateRows.value = currencies.map(c => {
    const code = c.code ?? ''
    const isUsd = code === SystemConsts.currency_usd
    return {
      currency: code,
      label: c.label,
      rate: isUsd ? 1 : (byCode.get(code) ?? undefined),
    }
  })
}

const openEditor = async () => {
  const now = new Date()
  editYear.value = now.getFullYear()
  editMonth.value = now.getMonth() + 1
  lockYearMonth.value = false
  editorVisible.value = true
  editorLoading.value = true
  try {
    await loadEditorRows(editYear.value!, editMonth.value!)
  } finally {
    editorLoading.value = false
  }
}

const openEditFromRow = async (row: MonthlyExchangeRateSummaryDto) => {
  if (row.year == null || row.month == null) {
    return
  }
  editYear.value = row.year
  editMonth.value = row.month
  lockYearMonth.value = true
  editorVisible.value = true
  editorLoading.value = true
  try {
    await loadEditorRows(row.year, row.month)
  } finally {
    editorLoading.value = false
  }
}

const handleCopyFromLastMonth = async () => {
  if (editYear.value == null || editMonth.value == null) {
    return
  }
  editorLoading.value = true
  try {
    await exchangeRateApi.copyFromLastMonth(editYear.value, editMonth.value)
    await loadEditorRows(editYear.value, editMonth.value)
    Notifier.messageSuccess('已复制最近有数据的月份')
    await querySummaries()
  } finally {
    editorLoading.value = false
  }
}

const submitEditor = async () => {
  if (editYear.value == null || editMonth.value == null) {
    return
  }
  for (const r of rateRows.value) {
    if (r.currency === SystemConsts.currency_usd) {
      continue
    }
    if (r.rate == null || r.rate <= 0) {
      Notifier.messageWarning(`请填写币种 ${r.currency} 的汇率`)
      return
    }
  }
  editorLoading.value = true
  try {
    await exchangeRateApi.maintain({
      year: editYear.value,
      month: editMonth.value,
      rates: rateRows.value.map(r => ({ currency: r.currency, rate: r.currency === SystemConsts.currency_usd ? 1 : r.rate! })),
    })
    Notifier.messageSuccess('保存成功')
    editorVisible.value = false
    await querySummaries()
  } finally {
    editorLoading.value = false
  }
}

querySummaries()
</script>
