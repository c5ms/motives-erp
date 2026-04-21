<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" pagination query-form-label-width="6em" show-query-form @query="queryOrders">
      <template #form>
        <app-grid-param label="调拨单号">
          <el-input v-model.trim="orderGridParams.query.no" clearable placeholder="调拨单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.StockTransferOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryOrders()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryOrders(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="orderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="调拨单号" width="140">
            <template #default="{ row }">
              <el-link type="primary" underline="always" @click="handleOpenOrder(row)">{{ row.no || `#${row.id}` }}</el-link>
            </template>
          </el-table-column>
          <el-table-column label="调出工厂" min-width="120">
            <template #default="{ row }">
              <factory-cell v-if="row.originalFactory" :factory="row.originalFactory" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="调入工厂" min-width="120">
            <template #default="{ row }">
              <factory-cell v-if="row.receiveFactory" :factory="row.receiveFactory" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.StockTransferOrderStatus)" />
          <el-table-column label="备注" prop="remark" min-width="180" />
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="180">
            <el-button-group>
              <el-button :disabled="!StockTransferOrderService.canConfirm(row)" :icon="CircleCheck" title="提交" type="success" @click="handleConfirmOrder(row)">提交</el-button>
              <el-button :disabled="!StockTransferOrderService.canRevoke(row)" :icon="RefreshLeft" title="撤销" type="warning" @click="handleRevokeOrder(row)">撤销</el-button>
              <el-button :disabled="!StockTransferOrderService.canDelete(row)" :icon="Delete" title="删除" type="danger" @click="handleDeleteOrder(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="orderCreator" height="420px" title="新建调拨单" width="560px">
      <app-editor-view :editor="orderCreator" show-logs @save="saveOrder">
        <el-form ref="OrderCreateForm" :model="orderCreator.data" :rules="orderCreateRules" label-width="8em" @submit.prevent class="p-4 pr-8">
          <el-form-item label="调出工厂" prop="originalFactoryId">
            <factory-select-v2 v-model="orderCreator.data.originalFactoryId" placeholder="请选择调出工厂" />
          </el-form-item>
          <el-form-item label="调入工厂" prop="receiveFactoryId">
            <factory-select-v2 v-model="orderCreator.data.receiveFactoryId" placeholder="请选择调入工厂" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model.trim="orderCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="备注" type="textarea" />
          </el-form-item>
        </el-form>
        <div class="text-center">
          <el-button :icon="Check" :loading="orderCreator.isLoading" type="primary" @click="saveOrder">创建</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <stock-transfer-order-edit v-if="!!id" :id="id" @deleted="backToList" @revoked="onRevoked" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import type { FormInstance, FormRules } from 'element-plus';
import { Check, CircleCheck, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppPage from '@/framework/layout/AppPage.vue';
import Notifier from '@/framework/util/Notifier.ts';
import { get } from '@vueuse/core';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import stockTransferOrderApi from '@/application/api/stockTransferOrderApi.ts';
import type { StockTransferOrderDto } from '@/application/model/dto/StockTransferOrderDto.ts';
import type { StockTransferOrderQuery } from '@/application/model/query/StockTransferOrderQuery.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import StockTransferOrderEdit from '@/application/view/domain/stock/StockTransferOrderEdit.vue';
import StockTransferOrderService from '@/application/service/StockTransferOrderService.ts';
import { getQuickAction, clearQuickAction } from '@/framework/util/QuickActions.ts';

const orderGrid = useDataGrid<StockTransferOrderDto>();
const orderGridParams = useDataGridParams<StockTransferOrderQuery>({});
const orderCreator = useDataEditor<StockTransferOrderDto>();
const orderCreateForm = useTemplateRef<FormInstance>('OrderCreateForm');
const { id, backToList, openById, onBackToList } = useOpenById();

onMounted(() => {
  const quickAction = getQuickAction(SystemConsts.quick_action_create_transfer_order);
  if (quickAction) {
    orderCreator.edit({
      originalFactoryId: quickAction.originalFactoryId,
      receiveFactoryId: quickAction.receiveFactoryId,
    });
    clearQuickAction(SystemConsts.quick_action_create_transfer_order);
  }
});

const orderCreateRules: FormRules = {
  originalFactoryId: [{ required: true, message: '请选择调出工厂', trigger: 'change' }],
  receiveFactoryId: [{ required: true, message: '请选择调入工厂', trigger: 'change' }],
};

const queryOrders = async (reset: boolean = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await stockTransferOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleOpenOrder = (order: StockTransferOrderDto) => {
  openById(order.id);
};

const handleCreateOrder = () => {
  orderCreator.edit({});
};

const saveOrder = async () => {
  await get(orderCreateForm)?.validate();
  try {
    orderCreator.startWriting();
    const saved = await stockTransferOrderApi.save({
      originalFactoryId: orderCreator.data.originalFactoryId,
      receiveFactoryId: orderCreator.data.receiveFactoryId,
      remark: orderCreator.data.remark,
    });
    Notifier.messageSuccess('调拨单已创建');
    orderCreator.close();
    handleOpenOrder(saved);
  } catch (e) {
    orderCreator.addError(e as Error);
  } finally {
    orderCreator.finishWriting();
  }
};

const handleConfirmOrder = async (order: StockTransferOrderDto) => {
  if (!StockTransferOrderService.canConfirm(order)) {
    Notifier.messageWarning('只有草稿或已撤销状态的调拨单可提交');
    return;
  }
  await Notifier.messageConfirm('提交后将扣减源库存并置为生效，是否继续？');
  try {
    orderGrid.startLoading();
    await stockTransferOrderApi.confirm(order.id!);
    Notifier.messageSuccess('调拨单已提交');
    await queryOrders();
  } catch (e) {
    Notifier.messageError((e as Error).message || '提交失败');
  } finally {
    orderGrid.finishLoading();
  }
};

const handleRevokeOrder = async (order: StockTransferOrderDto) => {
  if (!StockTransferOrderService.canRevoke(order)) {
    Notifier.messageWarning('只有生效状态的调拨单可撤销');
    return;
  }
  await Notifier.messageConfirm('撤销后将回滚源库存与目标端库存，调拨计划恢复待入单，是否继续？');
  try {
    orderGrid.startLoading();
    await stockTransferOrderApi.revoke(order.id!);
    Notifier.messageSuccess('调拨单已撤销');
    await queryOrders();
  } catch (e) {
    Notifier.messageError((e as Error).message || '撤销失败');
  } finally {
    orderGrid.finishLoading();
  }
};

const handleDeleteOrder = async (order: StockTransferOrderDto) => {
  if (!StockTransferOrderService.canDelete(order)) {
    Notifier.messageWarning('只有草稿状态的调拨单可删除');
    return;
  }
  await Notifier.messageConfirm('确认删除该调拨单吗？');
  try {
    orderGrid.startLoading();
    await stockTransferOrderApi.delete(order.id!);
    Notifier.messageSuccess('已删除');
    await queryOrders();
  } catch (e) {
    Notifier.messageError((e as Error).message || '删除失败');
  } finally {
    orderGrid.finishLoading();
  }
};

const onRevoked = () => queryOrders();

onBackToList(() => queryOrders());
</script>
