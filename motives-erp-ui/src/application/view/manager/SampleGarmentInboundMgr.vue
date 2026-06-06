<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model.trim="params.query.noKeyword" clearable placeholder="请输入单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.SampleGarmentInboundStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="来源">
          <app-dict-select v-model="params.query.source" :dictionary="SysDictionary.SampleGarmentSource" clearable placeholder="全部" />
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
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="单号" width="150">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleOpen(row)">{{ row.no }}</el-button>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentInboundStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="来源" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentSource" :value="row.source" />
            </template>
          </el-table-column>
          <el-table-column label="款号" width="150">
            <template #default="{ row }">
              {{ row.style?.bulkStyleNo || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="客户" width="150">
            <template #default="{ row }">
              {{ row.customer?.shortName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="仓库" width="150">
            <template #default="{ row }">
              {{ row.warehouse?.shortName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="入库数量" width="100" align="right">
            <template #default="{ row }">
              {{ calculateTotalQty(row.lines) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button :disabled="!SampleGarmentInboundService.canDelete(row)" :icon="Delete" type="danger" link @click="handleDelete(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="创建样衣入库单" width="600px">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
          <div class="grid grid-cols-1 pt-4 pr-8">
            <el-form-item :rules="[{required:true}]" label="来源" prop="source">
              <app-dict-select v-model="creator.data.source" :dictionary="SysDictionary.SampleGarmentSource" placeholder="请选择来源" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="款式" prop="styleId">
              <style-select-v2 v-model="creator.data.styleId" @select="handleStyleSelect" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId" @select="handleCustomerSelect" />
            </el-form-item>
            <el-form-item :rules="[{required:true}]" label="仓库" prop="warehouseId">
              <warehouse-select-v2 v-model="creator.data.warehouseId" @select="handleWarehouseSelect" />
            </el-form-item>
          </div>
        </el-form>

        <div class="text-center">
          <el-button :loading="creator.isLoading" type="primary" @click="save">保存</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <sample-garment-inbound-edit v-if="id" :id="id" @deleted="backToList" @saved="handleSaved" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Plus, Search, RefreshLeft, Delete } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { sampleGarmentInboundApi } from '@/application/api/sampleGarmentInboundApi.ts';
import SampleGarmentInboundService from '@/application/service/SampleGarmentInboundService.ts';
import type { SampleGarmentInboundDto } from '@/application/model/dto/SampleGarmentInboundDto.ts';
import type { SampleGarmentInboundQuery } from '@/application/model/query/SampleGarmentInboundQuery.ts';
import type { SampleGarmentInboundCommand } from '@/application/model/command/SampleGarmentInboundCommand.ts';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import SampleGarmentInboundEdit from '@/application/view/domain/sample/SampleGarmentInboundEdit.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<SampleGarmentInboundDto>();
const params = useDataGridParams<SampleGarmentInboundQuery>({});
const creator = useDataEditor<SampleGarmentInboundCommand>();

const { id, backToList, openById, onBackToList } = useOpenById();

onBackToList(() => query());

const calculateTotalQty = (lines?: SampleGarmentInboundDto['lines']) => {
  if (!lines || lines.length === 0) return 0;
  return lines.reduce((sum, line) => sum + (line.qty || 0), 0);
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await sampleGarmentInboundApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({ source: 'CUSTOMER_PROVIDED', customerId: 0, styleId: 0, warehouseId: 0, items: [] });
};

const handleStyleSelect = (style: any) => {
  if (!creator.data?.id && style) {
    creator.data.styleId = style.id;
  }
};

const handleCustomerSelect = (customer: any) => {
  if (!creator.data?.id && customer) {
    creator.data.customerId = customer.id;
  }
};

const handleWarehouseSelect = (warehouse: any) => {
  if (!creator.data?.id && warehouse) {
    creator.data.warehouseId = warehouse.id;
  }
};

const handleOpen = (row: SampleGarmentInboundDto) => {
  openById(row.id!);
};

const save = async () => {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await sampleGarmentInboundApi.save(creator.data!);
    creator.close();
    openById(saved.id!);
    await query();
  } finally {
    creator.finishWriting();
  }
};

const handleDelete = async (row: SampleGarmentInboundDto) => {
  await Notifier.messageConfirm('确定删除？');
  try {
    await sampleGarmentInboundApi.delete(row.id!);
    await query();
    Notifier.messageSuccess('已删除');
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleSaved = () => {
  query();
};

onMounted(query);
</script>