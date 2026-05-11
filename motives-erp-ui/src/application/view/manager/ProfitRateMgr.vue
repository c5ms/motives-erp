<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId"/>
        </app-grid-param>
        <app-grid-param label="部门">
          <ding-dept-select v-model="params.query.departmentId"/>
        </app-grid-param>
        <app-grid-param label="业务类型">
          <el-select v-model="params.query.bizType" clearable placeholder="请选择">
            <el-option v-for="item in bizTypeOptions" :key="item.value" :label="item.label" :value="item.value"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="生效日期起">
          <el-date-picker v-model="params.query.effectiveDateFrom" clearable type="date" value-format="YYYY-MM-DD"/>
        </app-grid-param>
        <app-grid-param label="生效日期止">
          <el-date-picker v-model="params.query.effectiveDateTo" clearable type="date" value-format="YYYY-MM-DD"/>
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
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="80"/>
          <el-table-column label="客户" prop="customer.shortName" width="150"/>
          <el-table-column label="部门" prop="department.name" width="120"/>
          <el-table-column label="业务类型" width="100" align="center">
            <template #default="{ row }">
              <span>{{ bizTypeLabels[row.bizType] || row.bizType }}</span>
            </template>
          </el-table-column>
          <el-table-column label="利润率" width="120" align="right">
            <template #default="{ row }">
              {{ row.profitRate != null ? utils.formatter.number(row.profitRate * 100, { digits: 2 }) + '%' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="成本率" width="120" align="right">
            <template #default="{ row }">
              {{ row.costRate != null ? utils.formatter.number(row.costRate * 100, { digits: 2 }) + '%' : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="生效日期" prop="effectiveDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
          <el-table-column label="失效日期" prop="expiryDate" width="120" :formatter="appGridFormatter.date(SystemConsts.format_date)"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)"/>
              <el-button :icon="Edit" @click="handleEdit(row)"/>
              <el-button :icon="Delete" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="editor" title="利润率配置" width="600px" height="520px">
      <app-editor-view :editor="editor" @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :loading="editor.isLoading" type="primary" @click="save">保存</el-button>
            <el-button :disabled="editor.data?.id" :loading="editor.isLoading" :icon="CopyDocument" @click="handleCopy(editor.data)">复制</el-button>
            <el-button :disabled="!editor.data?.id" :loading="editor.isLoading" type="danger" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <el-form ref="formRef" :model="editor.data" label-width="10em" @submit.prevent>
            <div class="space-y-1 pr-24">
              <el-divider content-position="left">基本信息</el-divider>
              <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户" prop="customerId">
                <customer-select-v2 v-model="editor.data.customerId" @select="editor.data.customer = $event ?? undefined"/>
              </el-form-item>
              <el-form-item label="部门" prop="departmentId">
                <ding-dept-select v-model="editor.data.departmentId" @select="editor.data.department = $event"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '业务类型必填' }]" label="业务类型" prop="bizType">
                <el-select v-model="editor.data.bizType" placeholder="请选择">
                  <el-option v-for="item in bizTypeOptions" :key="item.value" :label="item.label" :value="item.value"/>
                </el-select>
              </el-form-item>
              <el-form-item :rules="profitRateRules" label="利润率(%)" prop="profitRate">
                <el-input-number v-model="profitRatePercent" :min="0.01" :max="99.99" :precision="2" :step="1" controls-position="right" placeholder="请输入利润率（如15表示15%）"/>
              </el-form-item>
              <el-form-item label="成本率(%)">
                <el-input-number :model-value="costRatePercent" :precision="2" disabled controls-position="right" placeholder="自动计算"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '生效日期必填' }]" label="生效日期" prop="effectiveDate">
                <el-date-picker v-model="editor.data.effectiveDate" clearable type="date" value-format="YYYY-MM-DD"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '失效日期必填' }]" label="失效日期" prop="expiryDate">
                <el-date-picker v-model="editor.data.expiryDate" clearable type="date" value-format="YYYY-MM-DD"/>
              </el-form-item>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="editor.data.remark" clearable maxlength="500" type="textarea" :rows="2"/>
              </el-form-item>
            </div>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, useTemplateRef } from 'vue';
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
import utils from '@/framework/util/Utils.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import DingDeptSelect from '@/application/view/support/select/DingDeptSelect.vue';
import profitRateApi from '@/application/api/profitRateApi.ts';
import type { ProfitRateDto } from '@/application/model/dto/ProfitRateDto';
import type { ProfitRateQuery } from '@/application/model/query/ProfitRateQuery';
import { ProfitRateBizTypeLabels } from '@/application/model/enums/ProfitRateBizType.ts';
import {SystemConsts} from "@/application/common/SystemConsts.ts";

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<ProfitRateDto>();
const editor = useDataEditor<ProfitRateDto>();
const params = useDataGridParams<ProfitRateQuery>({});

const bizTypeLabels = ProfitRateBizTypeLabels;
const bizTypeOptions = Object.entries(ProfitRateBizTypeLabels).map(([value, label]) => ({ value, label }));

const profitRateRules = [
  { required: true, message: '利润率必填' },
  { type: 'number', min: 0.0001, max: 0.9999, message: '利润率必须在0.01%~99.99%之间' }
];

const profitRatePercent = computed({
  get: () => editor.data?.profitRate != null ? Number((editor.data.profitRate * 100).toFixed(2)) : undefined,
  set: (val: number | undefined) => {
    if (val != null) {
      editor.data.profitRate = val / 100;
      editor.data.costRate = 1 - val / 100;
    } else {
      editor.data.profitRate = undefined;
      editor.data.costRate = undefined;
    }
  }
});

const costRatePercent = computed(() => editor.data?.costRate != null ? Number((editor.data.costRate * 100).toFixed(2)) : undefined);

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await profitRateApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  editor.edit({});
};

const handleEdit = async (row: ProfitRateDto) => {
  editor.open();
  try {
    const detail = await profitRateApi.getById(row.id!);
    editor.edit(detail);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleCopy = (row?: ProfitRateDto) => {
  if (!row) return;
  const cloned = XEUtils.clone(row, true) as ProfitRateDto;
  delete cloned.id;
  delete cloned.version;
  delete cloned.createAt;
  delete cloned.updateAt;
  editor.edit(cloned);
};

const save = async () => {
  await formRef.value?.validate();
  try {
    editor.startWriting();
    const res = await profitRateApi.save(editor.data!);
    editor.merge(res);
    editor.addSuccess('已保存');
    await query();
    editor.close();
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row: ProfitRateDto) => {
  await Notifier.messageConfirm('确定删除？');
  try {
    editor.startWriting();
    await profitRateApi.delete(row.id!);
    await query();
    editor.addWarning('已删除');
    editor.close();
  } finally {
    editor.finishWriting();
  }
};

onMounted(query);
</script>
