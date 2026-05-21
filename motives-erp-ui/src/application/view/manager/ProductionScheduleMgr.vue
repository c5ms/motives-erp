<template>
  <app-page v-if="!scheduleEditId">
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedules">
      <template #form>
        <app-grid-param label="订单编号">
          <el-input v-model="scheduleGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号" />
        </app-grid-param>
        <app-grid-param label="PO 号">
          <el-input v-model="scheduleGridParams.query.po" clearable placeholder="请输入 PO 号" />
        </app-grid-param>
        <app-grid-param label="排产状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.ProductionScheduleStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="生产地域">
          <app-dict-select v-model="scheduleGridParams.query.region" :dictionary="SysDictionary.Region" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="scheduleGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="scheduleGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Calendar" />
          <span>生产管理</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedules()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedules(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="大货订单" v-slot="{ row }" min-width="200">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" border />
          </el-table-column>
          <el-table-column label="客户" v-slot="{ row }" width="200">
            <customer-cell :customer="row.customer" border />
          </el-table-column>
          <el-table-column label="款式" v-slot="{ row }" width="200">
            <style-cell :style="row.style" border />
          </el-table-column>
          <el-table-column label="排产工厂" v-slot="{ row }" width="220">
            <factory-cell v-if="row.factory" :factory="row.factory" border show-region />
            <div v-else class="rich-cell-box">
              <span class="text-gray-500">尚未排产</span>
            </div>
          </el-table-column>
          <el-table-column label="状态" v-slot="{ row }" width="280">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <production-contract-cell v-if="row.contract" :contract="row.contract" />
                <div v-if="!row.contract" class="items-center justify-center flex">
                  <span class="text-gray-500">未签合同</span>
                  <el-button v-if="row.$action?.createContract" :icon="Document" link type="primary" @click="handleCreateContract(row)">去签合同</el-button>
                </div>
                <app-dict-render v-if="row.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.status" />
              </div>
              <div class="text-xs flex justify-between">
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">单价:</span>
                  <span class="text-orange-600">{{ row.unitPrice != null ? formatScheduleMoney(row.unitPrice, row.currency) : '待定' }}</span>
                </div>
                <div class="flex items-center space-x-1">
                  <span class="text-gray-500">总价:</span>
                  <span class="font-bold text-orange-600">{{ row.productionAmount != null ? formatScheduleMoney(row.productionAmount, row.currency) : '-' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>

          <el-table-column label="生产情况" v-slot="{ row }" min-width="200">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <progress-line :total="row.scheduleQty || 0" :value="row.producedQty || 0" warning-if-overflow />
              </div>
              <div class="text-xs flex justify-between">
                <div class="space-x-1">
                  <span class="text-gray-500">手册</span>
                  <span>{{ row.emlHead?.emlNo || '无' }}</span>
                </div>
                <div class="space-x-1">
                  <span class="text-gray-500">交期</span>
                  <span>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemConsts.format_date) : '-' }}</span>
                </div>
                <div class="space-x-1">
                  <span class="text-gray-500">数量</span>
                  <span class="text-gray-800 font-semibold">{{ utils.formatter.number(row.scheduleQty || 0) }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="走货" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isShipped" size="small" type="success">已完成</app-tag>
              <app-tag v-else size="small" type="info">未完成</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="走货情况" v-slot="{ row }" min-width="180">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <div class="grow">
                  <progress-line :total="row.scheduleQty || 0" :value="row.deliveredQty || 0" warning-if-overflow />
                </div>
              </div>
              <div class="text-xs flex justify-between items-center">
                <div class="space-x-1">
                  <span class="text-gray-500">出运</span>
                  <app-tag v-if="row.isShipped" size="small" type="success">已完成</app-tag>
                  <app-tag v-else size="small" type="info">未完成</app-tag>
                </div>
                <div class="space-x-1 flex items-center">
                  <span class="text-gray-500">核料</span>
                  <app-dict-render :dictionary="SysDictionary.MaterialCheckProgress" :value="row.materialCheckProgress" />
                  <el-button :disabled="!row.$action?.createMaterialReturn" :icon="Cpu" type="primary" @click="handleCreateMaterialReturn(row)" link>去核料</el-button>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="操作" v-slot="{ row }" width="120">
            <div class="grid grid-cols-2">
              <el-button :disabled="!row.$action?.edit" :icon="Edit" type="primary" @click="handleOpenSchedule(row)" link>排产</el-button>
              <el-button :disabled="!row.$action?.split" :icon="CopyDocument" type="primary" @click="handleSplit(row)" link>拆分</el-button>
              <el-button :disabled="!row.$action?.delete" :icon="Delete" type="danger" @click="handleDelete(row)" link>删除</el-button>
              <el-button :icon="List" type="primary" @click="handleTrack(row)" link>报工</el-button>
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
  <el-drawer v-model="scheduleDialogVisible" title="排产安排" append-to-body size="700px" @close="handleScheduleClose">
    <production-scheduler v-if="scheduleDialogVisible && currentSchedule" :schedule="currentSchedule" @cancel="handleCancelSchedule" @saved="handleScheduleSaved" @submitted="handleScheduleSaved" />
  </el-drawer>
  <production-schedule-edit v-if="scheduleEditId" :id="scheduleEditId" @deleted="backToScheduleList" @changed="querySchedules()" />
</template>

<script lang="ts" setup>
import { ref } from 'vue';
import { Calendar, CopyDocument, Cpu, Delete, Document, Edit, List, RefreshLeft, Search } from '@element-plus/icons-vue';
import Notifier from '@/framework/util/Notifier.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import type { ProductionScheduleQuery } from '@/application/model/query/ProductionScheduleQuery';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import AppIcon from '@/framework/component/AppIcon.vue';
import BulkOrderCell from '@/application/view/support/cell/BulkOrderCell.vue';
import CustomerCell from '@/application/view/support/cell/CustomerCell.vue';
import FactoryCell from '@/application/view/support/cell/FactoryCell.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { SystemPages } from '@/application/common/SystemPages';
import utils from '@/framework/util/Utils.ts';
import productionMaterialReturnApi from '@/application/api/productionMaterialReturnApi.ts';
import StyleCell from '@/application/view/support/cell/StyleCell.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { putQuickActions } from '@/framework/util/QuickActions.ts';
import ProductionContractCell from '@/application/view/support/cell/ProductionContractCell.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import ProductionScheduleEdit from '@/application/view/domain/production/ProductionScheduleEdit.vue';
import ProductionScheduler from '@/application/view/domain/production/ProductionScheduler.vue';
import { useRouter } from 'vue-router';

const formatScheduleMoney = (amount: number, currency?: string) => utils.formatter.money(amount, { currency: currency || 'CNY', digits: 2 });

const router = useRouter();
const scheduleGrid = useDataGrid<ProductionScheduleDto>();
const scheduleGridParams = useDataGridParams<ProductionScheduleQuery>({});
const scheduleDialogVisible = ref(false);
const currentSchedule = ref<ProductionScheduleDto | null>(null);
const { id: scheduleEditId, backToList: backToScheduleList, openById: openScheduleEdit } = useOpenById();

const querySchedules = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await productionScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result);
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleOpenSchedule = (row: ProductionScheduleDto) => {
  currentSchedule.value = row;
  scheduleDialogVisible.value = true;
};

const handleTrack = (row: ProductionScheduleDto) => {
  if (!row.id) {
    Notifier.messageError('排产 ID 不存在');
    return;
  }
  openScheduleEdit(row.id);
};

const handleScheduleClose = () => {
  scheduleDialogVisible.value = false;
  currentSchedule.value = null;
};

const handleScheduleSaved = async () => {
  scheduleDialogVisible.value = false;
  currentSchedule.value = null;
  await querySchedules();
};

const handleCancelSchedule = async () => {
  if (!currentSchedule.value?.id) return;
  try {
    await Notifier.messageConfirm('确认取消排产？');
    scheduleGrid.startLoading();
    await productionScheduleApi.cancelSchedule(currentSchedule.value.id);
    Notifier.messageSuccess('排产已取消');
    await querySchedules();
    scheduleDialogVisible.value = false;
    currentSchedule.value = null;
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleDelete = async (row: ProductionScheduleDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认删除排产？删除后无法恢复。');
    scheduleGrid.startLoading();
    await productionScheduleApi.deleteSchedule(row.id);
    Notifier.messageSuccess('排产已删除');
    await querySchedules();
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleCreateContract = (schedule: ProductionScheduleDto) => {
  putQuickActions(SystemConsts.quick_action_create_production_contract, {
    factoryId: schedule.factory?.id,
    customerId: schedule.customer?.id || schedule.bulkOrder?.customer?.id,
    currency: schedule.currency,
    scheduleId: schedule.id,
  });
  router.push({ name: SystemPages.production_contract_mgr });
};

const handleCreateMaterialReturn = async (row: ProductionScheduleDto) => {
  if (!row.id) return;
  try {
    scheduleGrid.startLoading();
    const returnDoc = await productionMaterialReturnApi.create({ productionScheduleId: row.id });
    await querySchedules();
    Notifier.messageSuccess('核料单已创建');
    await router.push({ name: SystemPages.production_material_return_mgr, query: { id: returnDoc.id } });
  } finally {
    scheduleGrid.finishLoading();
  }
};

/**
 * 拆分排产（创建空白排产）
 * 用户点击拆分按钮 → 确认提示 → 创建空白排产 → 刷新列表 → 用户通过编辑按钮填写排产信息
 */
const handleSplit = async (row: ProductionScheduleDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认拆分排产？将创建一个新的空白排产，您可以通过"编辑"按钮填写排产信息。');
    scheduleGrid.startLoading();
    const newSchedule = await productionScheduleApi.createEmptySchedule(row.id);
    Notifier.messageSuccess(`已创建新排产 #${newSchedule.id}，请点击编辑按钮填写排产信息`);
    await querySchedules();
  } finally {
    scheduleGrid.finishLoading();
  }
};

querySchedules();
</script>
