<template>
  <app-page v-show="!id">
    <app-grid-view :grid="bulkTechnicGrid" pagination query-form-label-width="5em" show-query-form @query="queryBulkTechnic">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="bulkTechnicGridParams.query.no" clearable placeholder="请输入编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="bulkTechnicGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="bulkTechnicGridParams.query.styleId" clearable placeholder="请选择款式" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="bulkTechnicGridParams.query.status" :dictionary="SysDictionary.BulkTechnicStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateBulkTechnic">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBulkTechnic()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryBulkTechnic(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="bulkTechnicGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpenBulkTechnic)" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.BulkTechnicStatus)" />
          <el-table-column label="客户" prop="customer.shortName" width="130" />
          <el-table-column label="款号" prop="style.styleNo" width="100" />
          <el-table-column label="款名" prop="style.styleName" width="150" />
          <el-table-column label="备注" prop="remark" min-width="200" />
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="操作" align="center" fixed="right" width="130" v-slot="{ row }">
            <el-button-group>
              <el-button :disabled="!BulkTechnicService.canDelete(row)" :icon="Delete" @click="deleteBulkTechnic(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="bulkTechnicCreator" height="600px" title="创建大货工艺书" width="1000px">
    <app-editor-view :editor="bulkTechnicCreator" show-logs @save="saveBulkTechnic">
      <el-form ref="bulkTechnicCreateForm" :model="bulkTechnicCreator.data" label-width="10em" @submit.prevent>
        <div class="grid grid-cols-2 p-8 pr-12">
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户名称" prop="customerId">
            <customer-select-v2 v-model="bulkTechnicCreator.data.customerId" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '款式必填' }]" label="订单款式" prop="styleId">
            <style-select-v2 v-model="bulkTechnicCreator.data.styleId" @select="handleStyleSelect" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="bulkTechnicCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="bulkTechnicCreator.isLoading" size="default" type="primary" @click="saveBulkTechnic">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-technic-edit v-if="id" :id="id!" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import technicManualApi from '@/application/api/technicManualApi.ts';
import type { BulkTechnicDto } from '@/application/model/dto/BulkTechnicDto';
import type { BulkTechnicQuery } from '@/application/model/query/BulkTechnicQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BulkTechnicService from '@/application/service/BulkTechnicService.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import BulkTechnicEdit from '@/application/view/domain/bulk/BulkTechnicEdit.vue';
import { get } from '@vueuse/core';
import BulkTechnicStatus from '@/application/model/enums/BulkTechnicStatus.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';

const bulkTechnicCreateForm = useTemplateRef<FormInstance>('bulkTechnicCreateForm');
const bulkTechnicCreator = useDataEditor<BulkTechnicDto>();
const bulkTechnicGrid = useDataGrid<BulkTechnicDto>();
const bulkTechnicGridParams = useDataGridParams<BulkTechnicQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const queryBulkTechnic = async (reset: boolean = false) => {
  try {
    reset && bulkTechnicGridParams.reset();
    bulkTechnicGrid.startLoading();
    const result = await technicManualApi.query(bulkTechnicGridParams.query, bulkTechnicGrid.pagination);
    bulkTechnicGrid.updatePage(result);
  } finally {
    bulkTechnicGrid.finishLoading();
  }
};

const deleteBulkTechnic = async (bulkTechnic: BulkTechnicDto) => {
  if (!bulkTechnic?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要删除该大货工艺书吗？');
  try {
    bulkTechnicCreator.startWriting();
    await technicManualApi.delete(bulkTechnic.id);
    bulkTechnicCreator.addWarning('大货工艺书已删除');
    bulkTechnicCreator.close();
    await queryBulkTechnic();
  } catch (e) {
    bulkTechnicCreator.addError(e as Error);
  } finally {
    bulkTechnicCreator.finishWriting();
  }
};

const handleCreateBulkTechnic = () => {
  bulkTechnicCreator.edit({
    status: BulkTechnicStatus.DRAFT.name,
  });
};

const handleOpenBulkTechnic = (bulkTechnic: BulkTechnicDto) => {
  openById(bulkTechnic.id);
};

const saveBulkTechnic = async () => {
  await get(bulkTechnicCreateForm)?.validate();
  try {
    const saveData = { ...bulkTechnicCreator.data } as BulkTechnicDto;
    bulkTechnicCreator.startWriting();
    const newBulkTechnic = await technicManualApi.save(saveData);
    Notifier.messageSuccess('大货工艺书已创建');
    bulkTechnicCreator.close();
    handleOpenBulkTechnic(newBulkTechnic);
  } catch (e) {
    bulkTechnicCreator.addError(e as Error);
  } finally {
    bulkTechnicCreator.finishWriting();
  }
};

const handleStyleSelect = (style: StyleDto | null) => {
  if (!style) {
    bulkTechnicCreator.data!.style = undefined;

    return;
  }
  bulkTechnicCreator.data!.style = { ...style };
};

onBackToList(() => queryBulkTechnic());
onMounted(queryBulkTechnic);
</script>
