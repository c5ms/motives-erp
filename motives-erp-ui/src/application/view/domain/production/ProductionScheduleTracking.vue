<template>
  <div class="p-1 h-full flex flex-col space-y-1">
    <app-panel title="生产详情" :isLoading="scheduleLoading.isLoading" class="flex-shrink-0">
      <template #buttons>
        <el-button type="success" :icon="Check" @click="handleSaveSchedule" v-if="canEdit" :loading="scheduleEditor.isWriting">保存</el-button>
      </template>
      <div v-if="schedule" class="space-y-4">
        <div>
          <div class="text-sm font-medium text-gray-700 mb-2">基本信息</div>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="排产ID">{{ schedule.id }}</el-descriptions-item>
            <el-descriptions-item label="加工厂">{{ schedule.factory?.shortName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="订单编号">
              <bulk-order-link v-if="schedule.bulkOrder?.no" :no="schedule.bulkOrder.no"/>
              <span v-else>-</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户订单号">
              {{ schedule.bulkOrder?.customerOrderNo }}{{ schedule.bulkOrder?.customerOrderItemNo ? '-' + schedule.bulkOrder.customerOrderItemNo : '' }}
            </el-descriptions-item>
            <el-descriptions-item label="款号">{{ schedule.bulkOrder?.styleNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="工厂交期">
              {{ schedule.deliveryDate ? utils.formatter.date(schedule.deliveryDate, SystemFormats.date) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="主面料到场日">
              {{ schedule.fabricArrivalDate ? utils.formatter.date(schedule.fabricArrivalDate, SystemFormats.date) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="加工数量">{{ utils.formatter.number(schedule.quantity || 0) }}</el-descriptions-item>
            <el-descriptions-item label="加工费单价">
              {{ schedule.unitPrice && schedule.currency ? utils.formatter.money(schedule.unitPrice, {currency: schedule.currency}) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="加工费合计">
              {{ schedule.totalAmount && schedule.currency ? utils.formatter.money(schedule.totalAmount, {currency: schedule.currency}) : '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="合同状态">
              <app-dict-render :dictionary="SysDictionary.ProductionScheduleContractStatus" :value="schedule.contractStatus"/>
            </el-descriptions-item>
            <el-descriptions-item label="合同编号" v-if="schedule.contractNo">
              <production-contract-detail-link v-if="schedule.contractId" :contract-id="schedule.contractId" :contract-no="schedule.contractNo">
                {{ schedule.contractNo }}
              </production-contract-detail-link>
              <span v-else>{{ schedule.contractNo }}</span>
            </el-descriptions-item>
            <el-descriptions-item v-if="!schedule.contractNo"></el-descriptions-item>
          </el-descriptions>
        </div>
        <div>
          <div class="text-sm font-medium text-gray-700 mb-2">生产信息</div>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="齐料日">
              <div class="schedule-date-picker-wrapper">
                <el-date-picker v-model="scheduleEditor.data.materialReadyDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择齐料日" :disabled="!canEdit" class="schedule-date-picker" style="width: 200px;"/>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="放料日">
              <div class="schedule-date-picker-wrapper">
                <el-date-picker v-model="scheduleEditor.data.materialReleaseDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择放料日" :disabled="!canEdit" class="schedule-date-picker" style="width: 200px;"/>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="开裁日">
              <div class="schedule-date-picker-wrapper">
                <el-date-picker v-model="scheduleEditor.data.actualCuttingDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择实际裁剪日" :disabled="!canEdit" class="schedule-date-picker" style="width: 200px;"/>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="投产日">
              <div class="schedule-date-picker-wrapper">
                <el-date-picker v-model="scheduleEditor.data.productionStartDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择投产日" :disabled="!canEdit" class="schedule-date-picker" style="width: 200px;"/>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="日产量（第一周）">
              <div class="schedule-input-wrapper">
                <el-input-number v-model="scheduleEditor.data.firstWeekCapacity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入日产量" class="schedule-input-number" :formatter="(value: number | string) => utils.formatter.number(Number(value) || 0)" :parser="(value: string) => value.replace(/,/g, '')"/>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="日产量（第二周）">
              <div class="schedule-input-wrapper">
                <el-input-number v-model="scheduleEditor.data.secondWeekCapacity" :step="1" :min="0" :disabled="!canEdit" placeholder="请输入日产量" class="schedule-input-number" :formatter="(value: number | string) => utils.formatter.number(Number(value) || 0)" :parser="(value: string) => value.replace(/,/g, '')"/>
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>
    </app-panel>

    <app-panel title="日报列表" :isLoading="reportLoading.isLoading">
      <template #buttons>
        <el-button type="primary" :icon="AddOne" size="small" @click="handleNew" :disabled="!canEdit">新建日报</el-button>
        <el-button v-if="isDev" type="warning" :icon="MagicStick" size="small" :loading="isRandomFilling" @click="handleRandomFill">随机填写</el-button>
        <el-button type="primary" :icon="Refresh" size="small" :loading="reportLoading.isLoading" @click="queryReports()">刷新</el-button>
      </template>
      <div class="space-y-2">
        <production-report-chart :reports="reports"/>
        <el-table row-key="id" border :data="reports" highlight-current-row show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="60" align="center"/>
          <el-table-column label="日期" prop="reportDate" width="110" align="center" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="工厂" prop="factory.shortName" width="100"/>
          <el-table-column label="生产数量" width="60" align="right" fixed="right" v-slot="{row}">
            <span class="font-semibold text-blue-600">{{ utils.formatter.number(row.quantity || 0) }}</span>
          </el-table-column>
          <el-table-column label="B品数量" width="60" align="right" fixed="right" v-slot="{row}">
            <span class="font-semibold text-red-600">{{ utils.formatter.number(row.defectiveQuantity || 0) }}</span>
          </el-table-column>
          <el-table-column label="生产班组" prop="productionTeam" width="100" show-overflow-tooltip/>
          <el-table-column label="在册人数" prop="registeredCount" width="90" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.registeredCount || 0) }}
          </el-table-column>
          <el-table-column label="出勤人数" prop="attendanceCount" width="90" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.attendanceCount || 0) }}
          </el-table-column>
          <el-table-column label="裁剪数量" prop="cuttingQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.cuttingQuantity || 0) }}
          </el-table-column>
          <el-table-column label="上线数量" prop="onlineQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.onlineQuantity || 0) }}
          </el-table-column>
          <el-table-column label="下线数量" prop="offlineQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.offlineQuantity || 0) }}
          </el-table-column>
          <el-table-column label="成品数量" prop="finishedQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.finishedQuantity || 0) }}
          </el-table-column>
          <el-table-column label="整熨数量" prop="ironingQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.ironingQuantity || 0) }}
          </el-table-column>
          <el-table-column label="包装数量" prop="packagingQuantity" width="100" align="right" v-slot="{row}">
            {{ utils.formatter.number(row.packagingQuantity || 0) }}
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip>
            <template #default="{row}">
              <span class="text-gray-600">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{row}">
              <el-button type="primary" link size="small" @click="handleEdit(row)" :disabled="!canEdit">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)" :disabled="!canEdit">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </app-panel>
    <production-report-edit-dialog
      v-if="plan"
      v-model="reportDialogVisible"
      :plan="plan"
      :available-factories="availableFactories"
      @saved="handleDialogSaved"
      @deleted="handleDialogDeleted"
      ref="reportDialogRef"
    />
  </div>
</template>

<script setup lang="ts">
import {ref, onMounted, watch, computed, useTemplateRef} from "vue";
import {Check, Refresh, AddOne} from "@icon-park/vue-next";
import {MagicStick} from "@element-plus/icons-vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import type ProductionScheduleDto from "@/application/model/dto/ProductionScheduleDto.ts";
import productionPlanApi from "@/application/api/productionPlanApi.ts";
import type ProductionPlanDto from "@/application/model/dto/ProductionPlanDto.ts";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionReportApi from "@/application/api/productionReportApi.ts";
import type ProductionReportDto from "@/application/model/dto/ProductionReportDto.ts";
import type FactoryDto from "@/application/model/dto/FactoryDto.ts";
import ProductionReportChart from "./ProductionReportChart.vue";
import ProductionReportEditDialog from "./ProductionReportEditDialog.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";

const props = defineProps<{
  scheduleId: number;
}>();

const schedule = ref<ProductionScheduleDto | null>(null);
const plan = ref<ProductionPlanDto | null>(null);
const scheduleLoading = useLoading();
const scheduleEditor = useDataEditor<ProductionScheduleDto & {actualCuttingDate?: string; materialReadyDate?: string; materialReleaseDate?: string; productionStartDate?: string; firstWeekCapacity?: number; secondWeekCapacity?: number}>();
const reportLoading = useLoading();
const reports = ref<ProductionReportDto[]>([]);
const isRandomFilling = ref(false);
const availableFactories = ref<FactoryDto[]>([]);
const reportDialogVisible = ref(false);
const reportDialogRef = useTemplateRef<InstanceType<typeof ProductionReportEditDialog>>('reportDialogRef');

const isDev = !import.meta.env.PROD;

const canEdit = computed(() => {
  return plan.value && !plan.value.productionCompleted;
});

const loadSchedule = async () => {
  try {
    scheduleLoading.startLoading();
    const scheduleData = await productionScheduleApi.getById(props.scheduleId);
    if (scheduleData) {
      schedule.value = scheduleData;
      scheduleEditor.edit({
        ...scheduleData,
        actualCuttingDate: scheduleData.actualCuttingDate,
        materialReadyDate: scheduleData.materialReadyDate,
        materialReleaseDate: scheduleData.materialReleaseDate,
        productionStartDate: scheduleData.productionStartDate,
        firstWeekCapacity: scheduleData.firstWeekCapacity,
        secondWeekCapacity: scheduleData.secondWeekCapacity
      });
      if (scheduleData.planId) {
        const planData = await productionPlanApi.getById(scheduleData.planId);
        if (planData) {
          plan.value = planData;
        }
      }
    }
  } catch (e) {
    console.error('加载排产详情失败:', e);
    Notifier.messageError('加载排产详情失败');
  } finally {
    scheduleLoading.finishLoading();
  }
};

const handleSaveSchedule = async () => {
  if (!schedule.value) return;
  try {
    scheduleEditor.startWriting();
    const updated = await productionScheduleApi.updateScheduleProductionInfo(
      props.scheduleId,
      {
        actualCuttingDate: scheduleEditor.data.actualCuttingDate || undefined,
        materialReadyDate: scheduleEditor.data.materialReadyDate || undefined,
        materialReleaseDate: scheduleEditor.data.materialReleaseDate || undefined,
        productionStartDate: scheduleEditor.data.productionStartDate || undefined,
        firstWeekCapacity: scheduleEditor.data.firstWeekCapacity,
        secondWeekCapacity: scheduleEditor.data.secondWeekCapacity
      }
    );
    if (updated) {
      schedule.value = updated;
      scheduleEditor.merge(updated);
      Notifier.messageSuccess('保存成功');
    }
  } catch (e) {
    console.error('保存失败:', e);
    Notifier.messageError('保存失败');
  } finally {
    scheduleEditor.finishWriting();
  }
};

const queryReports = async () => {
  if (!plan.value?.id) {
    console.warn('生产计划不存在，无法查询日报列表');
    return;
  }
  try {
    reportLoading.startLoading();
    const result = await productionReportApi.listByPlanId(plan.value.id);
    reports.value = result || [];
  } catch (error) {
    console.error('查询日报列表失败:', error);
    Notifier.messageError('查询日报列表失败');
  } finally {
    reportLoading.finishLoading();
  }
};

const loadAvailableFactories = async () => {
  if (!plan.value?.id) return;
  try {
    availableFactories.value = await productionReportApi.getAvailableFactories(plan.value.id);
  } catch (e) {
    console.error('加载可报工工厂列表失败:', e);
    Notifier.messageError('加载可报工工厂列表失败');
  }
};

const handleNew = () => {
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许新建日报');
    return;
  }
  if (!plan.value) {
    return;
  }
  reportDialogRef.value?.openNew();
};

const handleEdit = (report: ProductionReportDto) => {
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许编辑日报');
    return;
  }
  reportDialogRef.value?.openEdit(report);
};

const handleDelete = async (report: ProductionReportDto) => {
  if (!report.id) {
    return;
  }
  if (!canEdit.value) {
    Notifier.messageWarning('生产计划已完成，不允许删除日报');
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    reportLoading.startLoading();
    await productionReportApi.delete(report.id);
    Notifier.messageSuccess('删除成功');
    await queryReports();
  } finally {
    reportLoading.finishLoading();
  }
};

const handleDialogSaved = async () => {
  if (!plan.value?.id) {
    console.warn('生产计划不存在，无法刷新日报列表');
    return;
  }
  try {
    await queryReports();
  } catch (error) {
    console.error('刷新日报列表失败:', error);
    Notifier.messageError('刷新日报列表失败');
  }
};

const handleDialogDeleted = async () => {
  if (!plan.value?.id) {
    console.warn('生产计划不存在，无法刷新日报列表');
    return;
  }
  try {
    await queryReports();
  } catch (error) {
    console.error('刷新日报列表失败:', error);
    Notifier.messageError('刷新日报列表失败');
  }
};

const handleRandomFill = async () => {
  if (!plan.value?.id) return;
  try {
    await Notifier.messageConfirm('确认随机填写日报吗？将生成最近7天的随机日报数据。');
    isRandomFilling.value = true;
    await productionReportApi.randomFill(plan.value.id);
    Notifier.messageSuccess('随机填写完成');
    await queryReports();
  } finally {
    isRandomFilling.value = false;
  }
};

watch(() => props.scheduleId, () => {
  if (props.scheduleId) {
    loadSchedule();
  }
}, {immediate: true});

onMounted(async () => {
  if (props.scheduleId) {
    await loadSchedule();
    if (plan.value) {
      await queryReports();
      await loadAvailableFactories();
    }
  }
});
</script>

<style scoped>

.schedule-date-picker-wrapper,
.schedule-input-wrapper {
  width: 200px;
  display: inline-block;
  box-sizing: border-box;
  vertical-align: top;
  position: relative;
  flex-shrink: 0;
}

.schedule-date-picker,
.schedule-input-number {
  width: 200px;
  box-sizing: border-box;
  flex-shrink: 0;
}


</style>
