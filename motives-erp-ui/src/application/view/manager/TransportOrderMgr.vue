<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable />
        </app-grid-param>
        <app-grid-param label="出货账户">
          <company-select v-model="params.query.companyId" clearable />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.TransportOrderStatus" clearable />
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
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @selection-change="(rows: TransportOrderDto[]) => grid.select(rows)">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" prop="no" width="130" fixed="left" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.TransportOrderStatus" :value="row.status" text />
            </template>
          </el-table-column>
          <el-table-column label="出货账户" prop="companyVo.shortName" width="120" />
          <el-table-column label="客户" prop="customerVo.shortName" width="150">
            <template #default="{ row }">
              <span>{{ row.customerVo?.shortName ?? row.customerVo?.name ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运输方式" prop="transportMode" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.TransportMode" :value="row.transportMode" text />
            </template>
          </el-table-column>
          <el-table-column label="起运地" prop="departurePlace" width="120">
            <template #default="{ row }">
              <span>{{ row.departurePlace ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="目的地" prop="destinationPlace" width="120">
            <template #default="{ row }">
              <span>{{ row.destinationPlace ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="起运日期" prop="departureDate" width="105" align="center">
            <template #default="{ row }">
              <span>{{ row.departureDate ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="到达日期" prop="arrivalDate" width="105" align="center">
            <template #default="{ row }">
              <span>{{ row.arrivalDate ?? '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="100" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <!-- 创建弹窗 -->
  <app-editor-window :editor="creator" title="创建运输委托单" width="600px">
    <app-editor-view :editor="creator" show-logs @save="save">
      <el-form ref="createForm" :model="creator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择出货账户' }]" label="出货账户" prop="companyId">
            <company-select v-model="creator.data.companyId" :disabled="creator.isEdit" clearable placeholder="请选择出货账户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" :disabled="creator.isEdit" clearable placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择运输方式' }]" label="运输方式" prop="transportMode">
            <app-dict-select v-model="creator.data.transportMode" :dictionary="SysDictionary.TransportMode" clearable placeholder="请选择运输方式" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model.trim="creator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="creator.isLoading" size="default" type="primary" @click="save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <transport-order-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, Plus, Search, RefreshLeft } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import transportOrderApi from '@/application/api/transportOrderApi.ts';
import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import type { TransportOrderQuery } from '@/application/model/query/TransportOrderQuery';
import TransportOrderEdit from '@/application/view/domain/delivery/TransportOrderEdit.vue';
import TransportOrderStatus from '@/application/model/enums/TransportOrderStatus.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { get } from '@vueuse/core';

const grid = useDataGrid<TransportOrderDto>();
const params = useDataGridParams<TransportOrderQuery>({});
const creator = useDataEditor<TransportOrderDto>();
const createForm = useTemplateRef<FormInstance>('createForm');
const { id, backToList, openById, onBackToList } = useOpenById();

const query = async (reset: boolean = false) => {
  try {
    if (reset) {
      params.reset();
    }
    grid.startLoading();
    const result = await transportOrderApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpen(row: TransportOrderDto) {
  if (row?.id) openById(row.id);
}

// 创建运输委托单
const handleCreate = () => {
  creator.edit({ status: TransportOrderStatus.DRAFT.name });
};

// 保存运输委托单
const save = async () => {
  await get(createForm)?.validate();
  try {
    creator.startWriting();
    const newOrder = await transportOrderApi.save(creator.data!);
    Notifier.messageSuccess('运输委托单已创建');
    creator.close();
    handleOpen(newOrder);
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

onBackToList(() => query());
onMounted(query);
</script>