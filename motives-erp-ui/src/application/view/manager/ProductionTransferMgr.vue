<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model="params.query.no" clearable placeholder="调厂申请单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.ProductionTransferStatus" clearable placeholder="全部" />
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
          <el-table-column label="单号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.ProductionTransferStatus)" />
          <el-table-column label="调厂模式" prop="transferMode" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.ProductionTransferMode)" />
          <el-table-column label="订单" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">{{ row.bulkOrder?.no ?? (row.fromScheduleId ? `排产#${row.fromScheduleId}` : '–') }}</template>
          </el-table-column>
          <el-table-column label="款式" min-width="140" show-overflow-tooltip>
            <template #default="{ row }">{{ [row.style?.styleNo, row.style?.styleName].filter(Boolean).join(' ') || '–' }}</template>
          </el-table-column>
          <el-table-column label="PO" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">{{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}</template>
          </el-table-column>
          <el-table-column label="原排产交期" width="110">
            <template #default="{ row }">{{ row.fromSchedule?.deliveryDate ? utils.formatter.date(row.fromSchedule.deliveryDate, SystemConsts.format_date) : '–' }}</template>
          </el-table-column>
          <el-table-column label="新排产交期" prop="deliveryDate" width="110" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="原工厂" width="100">
            <template #default="{ row }">{{ row.fromFactory?.shortName ?? row.fromFactory?.code ?? '–' }}</template>
          </el-table-column>
          <el-table-column label="新工厂" width="100">
            <template #default="{ row }">{{ row.toFactory?.shortName ?? row.toFactory?.code ?? '–' }}</template>
          </el-table-column>
          <el-table-column label="原因" prop="transferReason" min-width="120" show-overflow-tooltip />
          <el-table-column label="件数" align="right" width="90">
            <template #default="{ row }">{{ row.fromSchedule?.scheduleQty != null ? utils.formatter.number(row.fromSchedule.scheduleQty) : '–' }}</template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="creator" title="新建调厂申请" width="560px" height="600PX" @close="creator.close()">
    <app-editor-view :editor="creator" show-logs @save="saveNew">
      <el-form ref="createFormRef" :model="creator.data" label-width="8em" class="pr-12 pt-8">
        <el-form-item :rules="[{ required: true, message: '请选择原排产' }]" label="原排产" prop="fromScheduleId">
          <production-schedule-select v-model="creator.data.fromScheduleId" @select="onScheduleSelect" />
        </el-form-item>
        <el-form-item :rules="[{ required: true, message: '请选择目标工厂' }]" label="目标工厂" prop="toFactoryId">
          <factory-select-v2 v-model="creator.data.toFactoryId" placeholder="请选择目标工厂" />
        </el-form-item>
        <el-form-item :rules="[{ required: true, message: '请选择调厂模式' }]" label="调厂模式" prop="transferMode">
          <app-dict-select v-model="creator.data.transferMode" :dictionary="SysDictionary.ProductionTransferMode" placeholder="请选择全部/部分" class="w-full" />
        </el-form-item>
        <el-form-item :rules="[{ required: true, message: '请填写新工厂交期' }]" label="新工厂交期" prop="deliveryDate">
          <el-date-picker v-model="creator.data.deliveryDate" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" placeholder="交期" class="w-full" />
        </el-form-item>
        <el-form-item :rules="[{ required: true, message: '请填写调厂原因' }]" label="调厂原因" prop="transferReason">
          <el-input v-model="creator.data.transferReason" maxlength="200" placeholder="请填写调厂原因" show-word-limit type="textarea" />
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :icon="Check" :loading="creator.isWriting" type="primary" @click="saveNew">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-transfer-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { Check, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import productionTransferApi from '@/application/api/productionTransferApi.ts';
import type { ProductionTransferDto } from '@/application/model/dto/ProductionTransferDto';
import type { ProductionTransferQuery } from '@/application/model/query/ProductionTransferQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ProductionScheduleSelect from '@/application/view/support/select/ProductionScheduleSelect.vue';
import ProductionTransferEdit from '@/application/view/domain/production/ProductionTransferEdit.vue';

const { id, backToList, openById } = useOpenById();
const grid = useDataGrid<ProductionTransferDto>();
const params = useDataGridParams<ProductionTransferQuery>({});
const creator = useDataEditor<ProductionTransferDto>();
const createFormRef = ref<FormInstance>();

const handleOpen = (row: ProductionTransferDto) => row.id && openById(row.id);

function onScheduleSelect(_schedule: ProductionScheduleDto | null) {
  // 选排产后可从 schedule 带出信息，后端保存时会从排产带出
}

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await productionTransferApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleCreate() {
  creator.edit({
    fromScheduleId: undefined,
    toFactoryId: undefined,
    transferMode: undefined,
    deliveryDate: undefined,
    transferReason: undefined,
  });
}

async function saveNew() {
  await get(createFormRef)?.validate();
  try {
    creator.startWriting();
    const saved = await productionTransferApi.save(creator.data!);
    creator.close();
    notifier.messageSuccess('调厂申请已保存');
    openById(saved.id!);
    await query();
  } finally {
    creator.finishWriting();
  }
}

onMounted(query);
</script>
