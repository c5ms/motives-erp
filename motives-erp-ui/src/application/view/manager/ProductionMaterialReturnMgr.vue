<template>
  <app-page-v2 v-show="!id">
    <app-grid-view :grid="orderGrid" pagination show-query-form @query="queryOrder">
      <template #form>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="orderGridQuery.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridQuery.query.status" :dictionary="SysDictionary.ProductionMaterialReturnStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryOrder()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="orderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="核料单号" prop="no" min-width="130" :formatter="appGridFormatter.link(handleOpenOrder)" />
          <el-table-column label="加工厂" prop="factory.shortName" width="120" />
          <el-table-column label="走货数" width="80" align="center" v-slot="{ row }">
            <span>{{ row.shipmentCount ?? 0 }}</span>
          </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.ProductionMaterialReturnStatus)" />
          <el-table-column label="操作" width="100" align="center" fixed="right" v-slot="{ row }">
            <el-button type="primary" :icon="Document" link @click="handleOpenOrder(row)">详情</el-button>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page-v2>

  <app-editor-window :editor="planCreator" title="创建核料单" width="500px">
    <app-editor-view :editor="planCreator" @save="saveReturn">
      <el-form ref="createFormRef" :model="planCreator.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择加工厂' }]" label="加工厂" prop="factoryId">
            <factory-select-v2 v-model="planCreator.data.factoryId" placeholder="请选择加工厂" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="planCreator.isLoading" size="default" type="primary" @click="saveReturn">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <production-material-return-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { Document, Plus, RefreshLeft, Search, Check } from '@element-plus/icons-vue';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import type { ProductionMaterialReturnDto } from '@/application/model/dto/ProductionMaterialReturnDto';
import type { ProductionMaterialReturnQuery } from '@/application/model/query/ProductionMaterialReturnQuery.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPageV2 from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import Notifier from '@/framework/util/Notifier.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import ProductionMaterialReturnEdit from '@/application/view/domain/production/ProductionMaterialReturnEdit.vue';

const orderGrid = useDataGrid<ProductionMaterialReturnDto>();
const orderGridQuery = useDataGridParams<ProductionMaterialReturnQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const planCreator = useDataEditor<{ factoryId?: number }>();
const createFormRef = ref();

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridQuery.reset();
    orderGrid.startLoading();
    const result = await productionMaterialReturnApi.query(orderGridQuery.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleOpenOrder = (row: ProductionMaterialReturnDto) => {
  openById(row.id);
};

const handleCreate = () => {
  planCreator.edit({ factoryId: undefined });
};

const saveReturn = async () => {
  if (!planCreator.data.factoryId) {
    planCreator.addError('请选择加工厂');
    return;
  }
  try {
    planCreator.startWriting();
    const returnDoc = await productionMaterialReturnApi.create({ factoryId: planCreator.data.factoryId! });
    planCreator.close();
    await queryOrder();
    Notifier.messageSuccess('核料单已创建');
    openById(returnDoc.id);
  } catch (e: any) {
    planCreator.addError(e?.message || '创建失败');
  } finally {
    planCreator.finishWriting();
  }
};

onBackToList(() => queryOrder());
</script>
