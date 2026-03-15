<template>
  <app-page v-if="!scheduleEditId">
    <app-grid-view :grid="scheduleGrid" pagination query-form-label-width="5em" show-query-form @query="querySchedules">

      <template #form>
        <app-grid-param label="订单编号">
          <el-input v-model="scheduleGridParams.query.bulkOrderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-param>
        <app-grid-param label="PO 号">
          <el-input v-model="scheduleGridParams.query.po" clearable placeholder="请输入 PO 号"/>
        </app-grid-param>
        <app-grid-param label="排产状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.ProductionScheduleStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="scheduleGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="scheduleGridParams.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Calendar"/>
          <span>大货生产</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedules()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedules(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="大货订单" v-slot="{row}" min-width="200">
            <bulk-order-cell v-if="row.bulkOrder" :bulk-order="row.bulkOrder" border/>
          </el-table-column>
          <el-table-column label="客户" v-slot="{row}" width="200">
            <customer-cell :customer="row.customer" border/>
          </el-table-column>
          <el-table-column label="款式" v-slot="{row}" width="200">
            <style-cell :style="row.style" border/>
          </el-table-column>
          <el-table-column label="排产工厂" v-slot="{row}" width="200">
            <factory-cell v-if="row.factory" :factory="row.factory" border/>
            <div v-else class="rich-cell-box ">
              <span class="text-gray-500">尚未排产</span>
            </div>
          </el-table-column>
          <el-table-column label="合同" v-slot="{row}" width="240">
            <div class="rich-cell-box">
              <production-contract-cell v-if="row.contract" :contract="row.contract"/>
              <div v-else class="flex items-center space-x-1 justify-between">
                <span class="text-gray-500">未签合同</span>
                <el-button :icon="Document" link type="primary" @click="handleCreateContract(row)" v-if="row.factory">去签合同</el-button>
              </div>
              <div class="text-xs">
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
          <el-table-column label="排产情况" v-slot="{row}" width="240">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <app-dict-render v-if="row.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.status"/>
                <el-button v-if="row.$action?.schedule" :icon="Edit" type="primary" @click="handleOpenSchedule(row)" link>排产</el-button>
              </div>
              <div class="grid grid-cols-2">
                <div class="text-xs space-x-1 col-span-2">
                  <span class="text-gray-500">数量</span>
                  <span class="text-gray-800 font-semibold">{{ utils.formatter.number(row.quantity || 0) }}</span>
                </div>
                <div class="text-xs space-x-1">
                  <span class="text-gray-500">交期</span>
                  <span>{{ row.deliveryDate ? utils.formatter.date(row.deliveryDate, SystemFormats.date) : '-' }}</span>
                </div>
                <div class="text-xs space-x-1">
                  <span class="text-gray-500">手册</span>
                  <span>{{ row.emlHead?.emlNo || '无' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="生产情况" v-slot="{row}" min-width="200">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <div class="grow">
                  <progress-line :total="row.quantity || 0" :value="row.producedQty || 0" warning-if-overflow/>
                </div>
                <div>
                  <el-button :disabled="!row.$action?.report" :icon="List" type="primary" @click="handleTrack(row)" link>去报工</el-button>
                </div>
              </div>
              <div class="flex justify-between items-center  pt-1">
                <div class="space-x-1">
                  <span class="text-gray-500 ">核料</span>
                  <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="row.stockStatus" text/>
                </div>
                <el-button :disabled="!row.$action?.createMaterialReturn" :icon="Cpu" type="primary" @click="handleCreateMaterialReturn(row)" link>去核料</el-button>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="走货情况" v-slot="{row}" min-width="180">
            <div class="rich-cell-box space-y-1">
              <div class="flex items-center space-x-1 justify-between">
                <div class="grow">
                  <progress-line :total="row.quantity || 0" :value="row.deliveredQty || 0" warning-if-overflow/>
                </div>
              </div>
              <div class="flex justify-between items-center pt-1">
                <div class="space-x-1">
                  <span class="text-gray-500">出运</span>
                  <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="row.deliveryStatus" text/>
                </div>
                <div class="space-x-1">
                  <span class="text-gray-500">最后走货</span>
                  <span>{{ row.bulkOrder?.lastShipmentPlanDate ? utils.formatter.date(row.bulkOrder.lastShipmentPlanDate, SystemFormats.date) : '-' }}</span>
                </div>
              </div>
            </div>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>
  <el-drawer v-model="scheduleDialogVisible" title="排产安排" append-to-body size="700px" @close="handleScheduleClose">
    <div v-if="scheduleEditor.data" class="h-full flex flex-col p-4">
      <el-descriptions :column="1" border class="mb-4">
        <el-descriptions-item>
          <template #label><b>大货订单号</b></template>
          {{ currentSchedule?.bulkOrder?.no || '-' }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template #label><b>客户</b></template>
          {{ currentSchedule?.customer?.shortName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item>
          <template #label><b>款式</b></template>
          {{ currentSchedule?.style?.styleNo || '-' }}
        </el-descriptions-item>
      </el-descriptions>
      <el-form ref="scheduleFormRef" :model="scheduleEditor.data" class="flex-1 overflow-y-auto space-y-4" label-width="7em" @submit.prevent>
        <el-form-item :rules="[{required: true, message: '请选择工厂', trigger: 'change'}]" label="生产工厂" prop="factoryId">
          <factory-select-v2 v-model="scheduleEditor.data.factoryId" placeholder="请选择工厂" @select="handleFactorySelect"/>
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请选择工厂交期', trigger: 'change'}]" label="工厂交期" prop="deliveryDate">
          <el-date-picker v-model="scheduleEditor.data.deliveryDate" format="YYYY-MM-DD" placeholder="选择交期" type="date" value-format="YYYY-MM-DD"/>
        </el-form-item>
        <el-form-item label="加工费币种" prop="currency">
          <app-dict-select v-model="scheduleEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种" clearable/>
        </el-form-item>
        <el-form-item label="加工费单价" prop="unitPrice">
          <el-input type="number" v-model="scheduleEditor.data.unitPrice" :controls="false" :min="0" :precision="2" placeholder="请输入单价"/>
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请输入排产数量', trigger: 'blur'}]" label="排产数量" prop="quantity">
          <el-input type="number" v-model="scheduleEditor.data.quantity" :controls="false" :min="1" :precision="0" placeholder="请输入排产数量">
            <template #append>
              <div class="text-gray-400 text-sm mt-1">订单件数 {{ currentSchedule?.bulkOrder?.totalOrderQuantity || 0 }}</div>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="手册编号" class="flex-1">
          <sas-npts-eml-selector v-model="scheduleEditor.data.emlHeadId" placeholder="请选择手册编号"/>
        </el-form-item>
        <el-form-item label="预估金额" class="flex-1">
          <el-tag type="warning" size="large" class="w-full text-center py-2">
            {{ calculateEstimatedAmount }}
          </el-tag>
        </el-form-item>

      </el-form>
      <div class="flex justify-end space-x-2">
        <el-button :icon="RefreshLeft" :loading="scheduleEditor.isWriting" type="warning" @click="handleCancelSchedule">取消排产</el-button>
        <el-button :icon="Check" :loading="scheduleEditor.isWriting" type="primary" @click="handleScheduleSave">确认排产</el-button>
      </div>
    </div>
  </el-drawer>
  <production-schedule-edit v-if="scheduleEditId" :id="scheduleEditId" @deleted="backToScheduleList" @changed="querySchedules()"/>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef, watch} from "vue";
import {Calendar, Check, Cpu, Document, Edit, List, RefreshLeft, Search} from "@element-plus/icons-vue";
import Notifier from "@/framework/util/Notifier.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type {ProductionScheduleDto} from "@/application/model/dto/ProductionScheduleDto";
import type {ProductionScheduleQuery} from "@/application/model/query/ProductionScheduleQuery";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import AppIcon from "@/framework/component/AppIcon.vue";
import BulkOrderCell from "@/application/view/support/cell/BulkOrderCell.vue";
import CustomerCell from "@/application/view/support/cell/CustomerCell.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import {SystemDefaults, SystemFormats, SystemPages} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import productionMaterialReturnApi from "@/application/api/productionMaterialReturnApi.ts";
import StyleCell from "@/application/view/support/cell/StyleCell.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {putQuickActions} from "@/framework/util/QuickActions.ts";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import ProductionContractCell from "@/application/view/support/cell/ProductionContractCell.vue";
import type {FormInstance} from "element-plus";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import ProductionScheduleEdit from "@/application/view/domain/production/ProductionScheduleEdit.vue";
import {useRouter} from "vue-router";

const formatScheduleMoney = (amount: number, currency?: string) => utils.formatter.money(amount, {currency: currency || 'CNY', digits: 2});

const scheduleEditor = useDataEditor<ProductionScheduleDto>();
const router = useRouter()
const scheduleGrid = useDataGrid<ProductionScheduleDto>();
const scheduleGridParams = useDataGridParams<ProductionScheduleQuery>({});
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');
const scheduleDialogVisible = ref(false);
const currentSchedule = ref<ProductionScheduleDto | null>(null);
const {id: scheduleEditId, backToList: backToScheduleList, openById: openScheduleEdit} = useOpenById();

const calculateEstimatedAmount = computed(() => {
  if (!scheduleEditor.data?.unitPrice || !scheduleEditor.data?.quantity) {
    return '金额待定';
  }
  const amount = Number(scheduleEditor.data.unitPrice) * Number(scheduleEditor.data.quantity);
  return formatScheduleMoney(amount, scheduleEditor.data.currency);
});

const handleFactorySelect = (factory: any) => {
  if (factory?.settlementCurrency) {
    scheduleEditor.data.currency = factory.settlementCurrency;
  }
};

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

const handleOpenSchedule = async (row: ProductionScheduleDto) => {
  try {
    scheduleGrid.startLoading();
    currentSchedule.value = row;

    // 准备编辑数据
    const editData = {...row};

    // 如果没有排产数量，默认使用订单数量
    if (!editData.quantity && row.bulkOrder?.totalOrderQuantity) {
      editData.quantity = row.bulkOrder.totalOrderQuantity;
    }

    // 编辑现有排产信息
    scheduleEditor.edit(editData);
    scheduleDialogVisible.value = true;
  } finally {
    scheduleGrid.finishLoading();
  }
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
  scheduleEditor.close();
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
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('取消排产失败:', error);
      Notifier.messageError(error.message || '取消排产失败');
    }
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleScheduleSave = async () => {
  if (!scheduleFormRef.value) return;
  try {
    await scheduleFormRef.value.validate();

    if (!scheduleEditor.data!.factoryId) {
      Notifier.messageError('请选择工厂');
      return;
    }
    if (!scheduleEditor.data!.deliveryDate) {
      Notifier.messageError('请选择工厂交期');
      return;
    }
    if (!scheduleEditor.data!.quantity || scheduleEditor.data!.quantity <= 0) {
      Notifier.messageError('排产数量必须大于 0');
      return;
    }

    scheduleEditor.startWriting();

    if (currentSchedule.value?.id) {
      const saved = await productionScheduleApi.saveSchedule(
        currentSchedule.value.bulkOrderId!,
        scheduleEditor.data!
      );
      Object.assign(currentSchedule.value, saved);
    } else {
      Notifier.messageError('缺少排产 ID');
      scheduleEditor.finishWriting();
      return;
    }

    Notifier.messageSuccess('排产已确认');
    await querySchedules();
    scheduleDialogVisible.value = false;
  } catch (error: any) {
    console.error('确认排产失败:', error);
    Notifier.messageError(error.message || '确认排产失败');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const handleCreateContract = (schedule: ProductionScheduleDto) => {
  putQuickActions(SystemDefaults.QUICK_ACTION_CREATE_PRODUCTION_CONTRACT, {
    factoryId: schedule.factory?.id,
    customerId: schedule.customer?.id || schedule.bulkOrder?.customer?.id,
    currency: schedule.currency,
    scheduleId: schedule.id,
  });
  router.push({name: SystemPages.production_contract_mgr});
};

const handleCreateMaterialReturn = async (row: ProductionScheduleDto) => {
  if (!row.id) return;
  try {
    scheduleGrid.startLoading();
    const returnDoc = await productionMaterialReturnApi.create({productionScheduleId: row.id});
    await querySchedules();
    Notifier.messageSuccess('核料单已创建');
    await router.push({name: SystemPages.production_material_return_mgr, query: {id: returnDoc.id}});
  } finally {
    scheduleGrid.finishLoading();
  }
};

// 监听对话框关闭事件
watch(scheduleDialogVisible, (newVal) => {
  if (!newVal) {
    scheduleEditor.close();
  }
});

querySchedules();
</script>
