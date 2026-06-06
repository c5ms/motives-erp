<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" pagination query-form-label-width="5em" show-query-form @query="queryOrder">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="orderGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="orderGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款季">
          <el-input v-model.trim="orderGridParams.query.season" clearable placeholder="请输入款季" />
        </app-grid-param>
        <app-grid-param label="物料类别">
          <app-dict-select v-model="orderGridParams.query.category" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.MaterialDevOrderStatus" clearable placeholder="全部" />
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
          <el-table-column :formatter="appGridFormatter.link(handleOpenOrder)" label="单号" prop="no" width="130" />
          <el-table-column label="款名" prop="style.styleName" width="150" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
          <el-table-column label="款季" prop="season" width="80" />
          <el-table-column label="客户" prop="customer.shortName" width="130" />
          <el-table-column label="物料类别" prop="category" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
          <el-table-column label="受理时间" prop="acceptedAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="办结时间" prop="completedAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialDevOrderStatus)" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="280">
            <el-button-group>
              <el-button :disabled="!MaterialDevOrderService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)">提交</el-button>
              <el-button :disabled="!MaterialDevOrderService.canStart(row)" :icon="VideoPlay" @click="handleStart(row)">开始</el-button>
              <el-button :disabled="!MaterialDevOrderService.canComplete(row)" :icon="Check" @click="handleComplete(row)">完成</el-button>
              <el-button :disabled="!MaterialDevOrderService.canDelete(row)" :icon="Delete" @click="deleteOrder(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="orderCreator" height="420px" title="新建物料开发单" width="560px">
    <app-editor-view :editor="orderCreator" show-logs @save="saveCreate">
      <template #buttons>
        <el-button :icon="Check" :loading="orderCreator.isLoading" type="primary" @click="saveCreate">保存</el-button>
      </template>
      <template #default>
        <div class="px-1">
          <el-form ref="orderCreateFormRef" :model="orderCreator.data" label-width="8em" @submit.prevent>
            <el-form-item :rules="[{ required: true, message: '请选择物料类别' }]" label="物料类别" prop="category">
              <app-dict-select v-model="orderCreator.data.category" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类别" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
              <customer-select-v2 v-model="orderCreator.data.customerId" placeholder="请选择客户" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择款式' }]" label="款式" prop="styleId">
              <style-select-v2 v-model="orderCreator.data.styleId" clearable placeholder="请选择款号" />
            </el-form-item>
            <el-form-item label="款季" prop="season">
              <el-input v-model.trim="orderCreator.data.season" clearable maxlength="50" placeholder="请输入款季" />
            </el-form-item>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="orderCreator.data.remark" :rows="2" maxlength="1000" show-word-limit type="textarea" placeholder="请输入备注" />
            </el-form-item>
          </el-form>
        </div>
      </template>
    </app-editor-view>
  </app-editor-window>

  <material-dev-order-edit v-if="id" :id="id!" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CircleCheck, Delete, Plus, RefreshLeft, Search, VideoPlay } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import type { MaterialDevOrderQuery } from '@/application/model/query/MaterialDevOrderQuery';
import materialDevOrderApi from '@/application/api/materialDevOrderApi.ts';
import MaterialDevOrderService from '@/application/service/MaterialDevOrderService.ts';
import MaterialDevOrderStatus from '@/application/model/enums/MaterialDevOrderStatus.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import MaterialDevOrderEdit from '@/application/view/domain/material/MaterialDevOrderEdit.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import AppPage from '@/framework/layout/AppPage.vue';

const orderCreateFormRef = useTemplateRef<FormInstance>('orderCreateFormRef');
const orderCreator = useDataEditor<MaterialDevOrderDto>();
const orderGrid = useDataGrid<MaterialDevOrderDto>();
const orderGridParams = useDataGridParams<MaterialDevOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const queryOrder = async (reset = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await materialDevOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleCreate = () => {
  orderCreator.edit({
    status: MaterialDevOrderStatus.DRAFT.name,
    requirements: [],
    details: [],
  });
};

const handleOpenOrder = (row: MaterialDevOrderDto) => {
  openById(row.id!);
};

const saveCreate = async () => {
  await orderCreateFormRef.value?.validate();
  try {
    orderCreator.startWriting();
    const response = await materialDevOrderApi.save(orderCreator.data);
    Notifier.messageSuccess('已创建，请填写开发需求与调放样明细');
    orderCreator.close();
    handleOpenOrder(response);
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const deleteOrder = async (row: MaterialDevOrderDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定要删除该物料开发单吗？');
  try {
    orderCreator.startWriting();
    await materialDevOrderApi.delete(row.id);
    await queryOrder();
    orderCreator.addWarning('已删除');
    orderCreator.close();
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleSubmit = async (row: MaterialDevOrderDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定要提交该物料开发单吗？');
  try {
    orderCreator.startWriting();
    await materialDevOrderApi.submit(row.id);
    orderCreator.addSuccess('已提交');
    await queryOrder();
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleStart = async (row: MaterialDevOrderDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定要开始办理吗？');
  try {
    orderCreator.startWriting();
    await materialDevOrderApi.start(row.id);
    orderCreator.addSuccess('已开始办理');
    await queryOrder();
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleComplete = async (row: MaterialDevOrderDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定要完成办理吗？');
  try {
    orderCreator.startWriting();
    await materialDevOrderApi.complete(row.id);
    orderCreator.addSuccess('已完成办理');
    await queryOrder();
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

onBackToList(() => queryOrder());
onMounted(queryOrder);
</script>
