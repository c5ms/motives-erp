<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="国家">
          <el-input v-model="params.query.country" clearable placeholder="国家编码" />
        </app-grid-param>
        <app-grid-param label="生效日期起">
          <el-date-picker v-model="params.query.effectiveDateFrom" clearable type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
        <app-grid-param label="生效日期止">
          <el-date-picker v-model="params.query.effectiveDateTo" clearable type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="rowKey" show-overflow-tooltip>
          <el-table-column label="国家" prop="country" width="100" />
          <el-table-column label="生效日期" prop="effectiveDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="失效日期" prop="expiryDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column align="center" label="税率数" prop="rateCount" width="80" />
          <el-table-column align="right" label="总税率(%)" width="100">
            <template #default="{ row }">
              <span>{{ row.totalRate != null ? (row.totalRate * 100).toFixed(2) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="150" />
          <el-table-column align="center" fixed="right" label="操作" width="130" v-slot="{ row }">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)" />
              <el-button :icon="Edit" @click="handleEdit(row)" />
              <el-button :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="税率配置" width="700px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
            <el-button :disabled="editor.data?.id" :loading="editor.isLoading" :icon="CopyDocument" @click="handleCopy(editor.data)">复制</el-button>
            <el-button :disabled="!editor.data?.id" :loading="editor.isLoading" type="danger" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="8em" @submit.prevent>
            <div class="space-y-2 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <el-form-item :rules="[{ required: true, message: '国家必填' }]" label="国家编码" prop="country">
                <el-input v-model="editor.data.country" clearable placeholder="如 USA、CHN" maxlength="20" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '生效日期必填' }]" label="生效日期" prop="effectiveDate">
                <el-date-picker v-model="editor.data.effectiveDate" clearable type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '失效日期必填' }]" label="失效日期" prop="expiryDate">
                <el-date-picker v-model="editor.data.expiryDate" clearable type="date" value-format="YYYY-MM-DD" />
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="editor.data.remark" clearable maxlength="500" type="textarea" :rows="2" />
              </el-form-item>
              <el-divider content-position="left">税率明细</el-divider>
              <el-table :data="editor.data.rates" border size="small">
                <el-table-column label="税种类型" width="100">
                  <template #default="{ row }">
                    <el-select v-model="row.taxCategory" class="w-full">
                      <el-option label="基础税率" value="BASE" />
                      <el-option label="附加税率" value="ADDITIONAL" />
                    </el-select>
                  </template>
                </el-table-column>
                <el-table-column label="税种名称" min-width="120">
                  <template #default="{ row }">
                    <el-input v-model="row.taxType" placeholder="如：关税" />
                  </template>
                </el-table-column>
                <el-table-column align="right" label="税率(%)" width="120">
                  <template #default="{ row }">
                    <el-input-number v-model="row.ratePercent" :controls="false" :min="0" :precision="2" class="w-full" />
                  </template>
                </el-table-column>
                <el-table-column width="60">
                  <template #default="{ $index }">
                    <el-button :icon="Delete" circle size="small" @click="removeRateRow($index)" />
                  </template>
                </el-table-column>
              </el-table>
              <el-button :icon="Plus" size="small" @click="addRateRow()">添加税率</el-button>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Plus, Search, RefreshLeft, Edit, Delete, CopyDocument } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import XEUtils from 'xe-utils/ctor';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { SystemConsts } from '@/application/common/SystemConsts.ts';
import monthlyTaxRateApi from '@/application/api/monthlyTaxRateApi.ts';
import type { TaxRateSummaryQuery } from '@/application/api/monthlyTaxRateApi.ts';
import type { MonthlyTaxRateSummaryDto } from '@/application/model/dto/TaxRateDto';

interface EditorData {
  id?: string;
  country: string;
  effectiveDate: string;
  expiryDate: string;
  remark?: string;
  rates: RateRow[];
}

interface RateRow {
  taxCategory: string;
  taxType: string;
  ratePercent: number;
}

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<MonthlyTaxRateSummaryDto>();
const editor = useDataEditor<EditorData>();
const params = useDataGridParams<TaxRateSummaryQuery>({});

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await monthlyTaxRateApi.listSummaries(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const addRateRow = () => {
  if (!editor.data.rates) editor.data.rates = [];
  editor.data.rates.push({ taxCategory: 'BASE', taxType: '', ratePercent: 0 });
};

const removeRateRow = (index: number) => {
  editor.data.rates?.splice(index, 1);
};

const handleCreate = () => {
  editor.edit({ country: '', effectiveDate: '', expiryDate: '', rates: [{ taxCategory: 'BASE', taxType: '', ratePercent: 0 }] });
};

const handleEdit = async (row: MonthlyTaxRateSummaryDto) => {
  editor.open();
  try {
    const detail = await monthlyTaxRateApi.getByCountryAndDateRange(row.country!, row.effectiveDate!, row.expiryDate!);
    editor.edit({
      id: `${row.country}-${row.effectiveDate}-${row.expiryDate}`,
      country: detail.country ?? '',
      effectiveDate: detail.effectiveDate ?? '',
      expiryDate: detail.expiryDate ?? '',
      remark: detail.remark ?? '',
      rates: (detail.rates ?? []).map(r => ({
        taxCategory: r.taxCategory ?? 'BASE',
        taxType: r.taxType ?? '',
        ratePercent: r.rate != null ? r.rate * 100 : 0,
      })),
    });
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleCopy = (row?: MonthlyTaxRateSummaryDto | EditorData) => {
  if (!row) return;
  const cloned = XEUtils.clone(row, true) as EditorData;
  delete cloned.id;
  editor.edit(cloned);
};

const save = async () => {
  await formRef.value?.validate();
  if (!editor.data.rates || editor.data.rates.length === 0) {
    Notifier.messageWarning('请至少添加一条税率');
    return;
  }
  const baseCount = editor.data.rates.filter(r => r.taxCategory === 'BASE').length;
  if (baseCount > 1) {
    Notifier.messageWarning('基础税率只能有一个');
    return;
  }
  for (const r of editor.data.rates) {
    if (!r.taxType) {
      Notifier.messageWarning('请填写税种名称');
      return;
    }
  }
  try {
    editor.startWriting();
    await monthlyTaxRateApi.maintain({
      country: editor.data.country,
      effectiveDate: editor.data.effectiveDate,
      expiryDate: editor.data.expiryDate,
      remark: editor.data.remark,
      rates: editor.data.rates.map(r => ({
        taxCategory: r.taxCategory,
        taxType: r.taxType,
        rate: r.ratePercent / 100,
      })),
    });
    editor.addSuccess('已保存');
    await query();
    editor.close();
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row?: MonthlyTaxRateSummaryDto | EditorData) => {
  await Notifier.messageConfirm('确定删除该税率配置？');
  try {
    editor.startWriting();
    const country = row?.country;
    const effectiveDate = row?.effectiveDate;
    const expiryDate = row?.expiryDate;
    if (country && effectiveDate && expiryDate) {
      await monthlyTaxRateApi.deleteByCountryAndDateRange(country, effectiveDate, expiryDate);
    }
    await query();
    editor.addWarning('已删除');
    editor.close();
  } finally {
    editor.finishWriting();
  }
};

onMounted(query);
</script>