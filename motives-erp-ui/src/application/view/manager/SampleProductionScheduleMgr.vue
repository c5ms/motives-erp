<template>
  <app-page v-show="!id">
    <app-grid-view :grid="scheduleGrid" pagination show-query-form @query="querySchedule">
      <template #form>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="scheduleGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="scheduleGridParams.query.status" :dictionary="SysDictionary.SampleProductionScheduleStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="加工厂">
          <factory-select-v2 v-model="scheduleGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="打样单号">
          <el-input v-model.trim="scheduleGridParams.query.no" clearable placeholder="包含" />
        </app-grid-param>
      </template>

      <template #title>
        <div class="flex items-center space-x-2">
          <app-icon :icon="Calendar" />
          <span>打样排产</span>
        </div>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySchedule()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="querySchedule(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="scheduleGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="打样单号" prop="sampleOrder.no" width="130" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="客户" prop="sampleOrder.customer.shortName" width="120" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="大货款号" prop="sampleOrder.style.bulkStyleNo" width="120" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="款式名称" prop="sampleOrder.style.styleName" width="150" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="款式季节" prop="sampleOrder.style.styleSeason" width="90" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="款式年份" prop="sampleOrder.style.styleYear" align="center" width="90" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="加工厂" prop="factory.shortName" width="130" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="件数" prop="sampleOrder.totalQuantity" align="right" width="70" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="已生产数" prop="producedQuantity" align="right" width="90" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="收费" prop="sampleOrder.totalChargeAmount" align="right" width="100" v-slot="{ row }">
            <span>{{ utils.formatter.money(row.sampleOrder?.totalChargeAmount, { currency: row.sampleOrder?.chargeCurrency }) }}</span>
          </el-table-column>
          <el-table-column label="收费币种" prop="sampleOrder.chargeCurrency" align="center" width="90" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="打样单交期" prop="sampleOrder.deliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="要求交期" prop="requiredDeliveryDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="打样单类型" prop="sampleOrder.type" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.SampleOrderType)" />
          <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.SampleProductionScheduleStatus)" />
          <el-table-column label="备注" prop="sampleOrder.remark" width="200" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="操作" width="180" align="center" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button v-if="row.status === SampleProductionScheduleStatus.PENDING.name" type="success" size="small" @click="handleOpenScheduleDialog(row)">排产</el-button>
                <el-button type="primary" size="small" @click="handleOpen(row)">查看</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <el-dialog v-model="scheduleDialogVisible" title="快速排产" width="500px" destroy-on-close @close="handleCloseScheduleDialog">
      <el-form ref="scheduleFormRef" :model="scheduleForm" label-width="8em" @submit.prevent>
        <el-form-item :rules="[{ required: true, message: '请选择加工厂' }]" label="加工厂" prop="factoryId">
          <factory-select-v2 v-model="scheduleForm.factoryId" placeholder="请选择加工厂" />
        </el-form-item>
        <el-form-item :rules="[{ required: true, message: '请选择要求交期' }]" label="要求交期" prop="requiredDeliveryDate">
          <el-date-picker v-model="scheduleForm.requiredDeliveryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" placeholder="选择日期" style="width: 100%" type="date" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="scheduleDialogVisible = false">取消</el-button>
        <el-button :loading="scheduleSubmitting" type="primary" @click="handleQuickSchedule">确定排产</el-button>
      </template>
    </el-dialog>

    <sample-production-schedule-edit v-if="id" :id="id" @back="backToList" @deleted="backToList" @saved="handleSaved" />
  </app-page>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import { Calendar, Edit, RefreshLeft, Search } from '@element-plus/icons-vue';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import sampleProductionScheduleApi from '@/application/api/sampleProductionScheduleApi.ts';
import type { SampleProductionScheduleDto } from '@/application/model/dto/SampleProductionScheduleDto';
import type { SampleProductionScheduleQuery } from '@/application/model/query/SampleProductionScheduleQuery.ts';
import type { SampleProductionScheduleCommand } from '@/application/model/command/SampleProductionScheduleCommand';
import AppIcon from '@/framework/component/AppIcon.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import SampleProductionScheduleStatus from '@/application/model/enums/SampleProductionScheduleStatus.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import SampleProductionScheduleEdit from '@/application/view/domain/develop/SampleProductionScheduleEdit.vue';
import Notifier from '@/framework/util/Notifier.ts';
import type { FormInstance } from 'element-plus';

const scheduleGrid = useDataGrid<SampleProductionScheduleDto>();
const scheduleGridParams = useDataGridParams<SampleProductionScheduleQuery>({});
const { id, backToList, openById } = useOpenById();

const scheduleDialogVisible = ref(false);
const scheduleSubmitting = ref(false);
const scheduleFormRef = useTemplateRef<FormInstance>('scheduleFormRef');
const scheduleForm = ref<SampleProductionScheduleCommand>({});
const currentScheduleRow = ref<SampleProductionScheduleDto | null>(null);

const querySchedule = async (reset: boolean = false) => {
  try {
    reset && scheduleGridParams.reset();
    scheduleGrid.startLoading();
    const result = await sampleProductionScheduleApi.query(scheduleGridParams.query, scheduleGrid.pagination);
    scheduleGrid.updatePage(result);
  } finally {
    scheduleGrid.finishLoading();
  }
};

const handleOpen = (row: SampleProductionScheduleDto) => openById(row.id!);

const handleSaved = () => querySchedule();

const handleOpenScheduleDialog = (row: SampleProductionScheduleDto) => {
  currentScheduleRow.value = row;
  scheduleForm.value = {
    sampleOrderId: row.sampleOrderId,
    factoryId: undefined,
    requiredDeliveryDate: undefined,
  };
  scheduleDialogVisible.value = true;
};

const handleCloseScheduleDialog = () => {
  scheduleFormRef.value?.clearValidate();
  currentScheduleRow.value = null;
};

const handleQuickSchedule = async () => {
  await scheduleFormRef.value?.validate();
  try {
    scheduleSubmitting.value = true;
    await sampleProductionScheduleApi.schedule(scheduleForm.value);
    Notifier.messageSuccess('排产成功');
    scheduleDialogVisible.value = false;
    querySchedule();
  } finally {
    scheduleSubmitting.value = false;
  }
};

querySchedule();
</script>
