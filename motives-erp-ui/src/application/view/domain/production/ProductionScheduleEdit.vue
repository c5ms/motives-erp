<template>
  <app-page :is-loading="scheduleDetail.isLoading" :is-ready="scheduleDetail.isReady">
    <hero-header :title="scheduleDetail.data?.id ? `排产 #${scheduleDetail.data.id}` : '排产详情'">
      <template #meta>
        <span>{{ scheduleDetail.data?.factory?.shortName || '-' }}</span>
        <span>·</span>
        <span>{{ scheduleDetail.data?.style?.styleNo || '-' }}</span>
        <span>·</span>
        <span>{{ utils.formatter.number(scheduleDetail.data?.scheduleQty || 0) }} 件</span>
      </template>
      <template #stats>
        <hero-stat label="排产状态">
          <app-dict-render :dictionary="SysDictionary.ProductionScheduleStatus" :value="scheduleDetail.data?.status" text/>
        </hero-stat>
        <hero-stat label="已生产">{{ utils.formatter.number(scheduleDetail.data?.producedQty || 0) }}</hero-stat>
        <hero-stat label="进度">{{ progressPercent }}%</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
    </template>

    <div class="space-y-1">
      <app-panel :icon="InfoFilled" title="排产信息">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="排产 ID">{{ scheduleDetail.data?.id }}</el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ scheduleDetail.data?.factory?.shortName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="订单编号">
            <bulk-order-link v-if="scheduleDetail.data?.bulkOrder?.no" :no="scheduleDetail.data.bulkOrder.no"/>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="客户订单号">
            {{ scheduleDetail.data?.bulkOrder?.po || '-' }}{{ scheduleDetail.data?.bulkOrder?.poItem ? '-' + scheduleDetail.data.bulkOrder.poItem : '' }}
          </el-descriptions-item>
          <el-descriptions-item label="工厂交期">
            {{ scheduleDetail.data?.deliveryDate ? utils.formatter.date(scheduleDetail.data.deliveryDate, SystemFormats.date) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="加工数量">{{ utils.formatter.number(scheduleDetail.data?.scheduleQty || 0) }}</el-descriptions-item>
          <el-descriptions-item label="加工费单价">
            {{ scheduleDetail.data?.unitPrice && scheduleDetail.data?.currency ? utils.formatter.money(scheduleDetail.data.unitPrice, {currency: scheduleDetail.data.currency}) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="加工费合计">
            {{ scheduleDetail.data?.productionAmount && scheduleDetail.data?.currency ? utils.formatter.money(scheduleDetail.data.productionAmount, {currency: scheduleDetail.data.currency}) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="电子手册编号">
            <span v-if="scheduleDetail.data?.emlHead?.emlNo" class="font-medium">{{ scheduleDetail.data.emlHead.emlNo }}</span>
            <span v-else class="text-gray-400">未选择</span>
          </el-descriptions-item>
          <el-descriptions-item label="合同状态">
            <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="scheduleDetail.data?.contract?.status" text/>
          </el-descriptions-item>
          <el-descriptions-item v-if="scheduleDetail.data?.contract?.no" label="合同编号">
            <production-contract-link v-if="scheduleDetail.data?.contract?.id" :contract-id="scheduleDetail.data.contract.id" :contract-no="scheduleDetail.data.contract.no">
              {{ scheduleDetail.data.contract.no }}
            </production-contract-link>
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel :icon="Edit" title="生产信息">
        <template #buttons>
          <el-button v-if="!scheduleDetail.isEditing" :disabled="!scheduleDetail.data?.id" :icon="Edit" type="primary" @click="scheduleDetail.startEdit()">编辑</el-button>
          <el-button v-if="scheduleDetail.isEditing" :icon="Check" :loading="scheduleDetail.isWriting" type="success" @click="saveProductionInfo()">保存</el-button>
          <el-button v-if="scheduleDetail.isEditing" :icon="Close" type="primary" @click="scheduleDetail.cancelEdit()">取消</el-button>
        </template>
        <el-form ref="productionInfoFormRef" :disabled="!scheduleDetail.isEditing" :model="scheduleDetail.data" class="grid grid-cols-6" label-width="7em">
          <el-form-item label="手册编号" prop="emlHeadId">
            <sas-npts-eml-selector v-model="scheduleDetail.data.emlHeadId" placeholder="请选择手册编号"/>
          </el-form-item>
          <el-form-item label="齐料日" prop="materialReadyDate">
            <el-date-picker v-model="scheduleDetail.data.materialReadyDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择齐料日" style="width: 100%;" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="放料日" prop="materialReleaseDate">
            <el-date-picker v-model="scheduleDetail.data.materialReleaseDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择放料日" style="width: 100%;" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="开裁日" prop="actualCuttingDate">
            <el-date-picker v-model="scheduleDetail.data.actualCuttingDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择实际裁剪日" style="width: 100%;" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="投产日" prop="productionStartDate">
            <el-date-picker v-model="scheduleDetail.data.productionStartDate" :disabled="!scheduleDetail.isEditing" format="YYYY-MM-DD" placeholder="选择投产日" style="width: 100%;" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item label="第一周产能" prop="firstWeekCapacity">
            <el-input v-model.number="scheduleDetail.data.firstWeekCapacity" :disabled="!scheduleDetail.isEditing" placeholder="请输入日产量" type="number"/>
          </el-form-item>
          <el-form-item label="第二周产能" prop="secondWeekCapacity">
            <el-input v-model.number="scheduleDetail.data.secondWeekCapacity" :disabled="!scheduleDetail.isEditing" placeholder="请输入日产量" type="number"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="生产日报">
        <template #buttons>
          <el-button :icon="Plus" type="primary" @click="openReportDialog()">新建日报</el-button>
          <el-button :icon="Refresh" :loading="reportLoading.isLoading" @click="loadReports()">刷新</el-button>
        </template>

        <production-report-chart :reports="reports" class="mb-2"/>

        <el-table :data="reports" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="日期" prop="reportDate" width="110" align="center"/>
          <el-table-column label="班组" prop="productionTeam" width="100"/>
          <el-table-column label="在册" prop="registeredCount" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="出勤" prop="attendanceCount" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="裁剪" prop="cuttingQuantity" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="上线" prop="onlineQuantity" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="下线" prop="offlineQuantity" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="整熨" prop="ironingQuantity" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="包装" prop="packagingQuantity" width="70" align="right" :formatter="appGridFormatter.number()"/>
          <el-table-column label="备注" prop="remark" min-width="150">
            <template #default="{row}">
              <span class="text-gray-600">{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" prop="" width="120" align="center" fixed="right">
            <template #default="{row}">
              <el-button link type="primary" @click="editReport(row)">编辑</el-button>
              <el-button link type="danger" @click="deleteReport(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <app-editor-window :editor="reportEditor" :title="reportEditor.isCreate ? '新建日报' : '编辑日报'" height="650px" width="800px">
      <app-editor-view :editor="reportEditor" @save="saveReport">
        <template #buttons>
          <el-button v-if="reportEditor.isEdit" :icon="Delete" type="danger" @click="deleteReportFromDialog">删除</el-button>
          <el-button :disabled="!reportEditor.data?.reportDate" :icon="Check" :loading="reportEditor.isWriting" type="primary" @click="saveReport">{{ reportEditor.isCreate ? '保存' : '更新' }}</el-button>
        </template>
        <el-form ref="reportFormRef" :model="reportEditor.data" class="p-4" label-width="7em" @submit.prevent>
          <el-descriptions :column="2" border class="mb-4">
            <el-descriptions-item label="工厂">
              <div>
                <span class="font-medium">{{ scheduleDetail.data?.factory?.shortName || '-' }}</span>
                <span v-if="scheduleDetail.data?.factory?.name" class="text-gray-500 ml-2">({{ scheduleDetail.data.factory.name }})</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="款号">
              <div>
                <span class="font-medium">{{ scheduleDetail.data?.style?.styleNo || '-' }}</span>
                <span v-if="scheduleDetail.data?.style?.styleName" class="text-gray-500 ml-2">{{ scheduleDetail.data.style.styleName }}</span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="颜色">
              <span class="font-medium">{{ scheduleDetail.data?.bulkOrder?.color || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户">
              <span class="font-medium">{{ scheduleDetail.data?.customer?.shortName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单编号" :span="2">
              <div class="space-x-4">
                <span v-if="scheduleDetail.data?.bulkOrder?.no" class="font-medium">
                  <bulk-order-link :no="scheduleDetail.data.bulkOrder.no"/>
                </span>
                <span v-if="scheduleDetail.data?.bulkOrder?.po" class="text-gray-600">
                  PO: {{ scheduleDetail.data.bulkOrder.po }}{{ scheduleDetail.data?.bulkOrder?.poItem ? '-' + scheduleDetail.data.bulkOrder.poItem : '' }}
                </span>
              </div>
            </el-descriptions-item>
            <el-descriptions-item label="订单数量">
              <span class="font-medium">{{ utils.formatter.number(scheduleDetail.data?.bulkOrder?.totalOrderQuantity || 0) }} 件</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单交期">
              <span class="font-medium">{{ scheduleDetail.data?.bulkOrder?.deliveryDate ? utils.formatter.date(scheduleDetail.data.bulkOrder.deliveryDate, SystemFormats.date) : '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>

          <div class="grid grid-cols-2">
            <el-form-item :rules="[{required: true, message: '请选择日期', trigger: 'change'}]" label="日期" prop="reportDate">
              <el-date-picker v-model="reportEditor.data.reportDate" :disabled="reportEditor.isEdit" format="YYYY-MM-DD" placeholder="选择日报日期" style="width: 100%;" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item>
            <el-form-item label="颜色" prop="color">
              <el-input v-model="reportEditor.data.color" class="w-full" disabled maxlength="50"/>
            </el-form-item>
            <el-form-item label="生产班组" prop="productionTeam">
              <el-input v-model="reportEditor.data.productionTeam" class="w-full" maxlength="50" placeholder="请输入班组"/>
            </el-form-item>
            <el-form-item label="在册人数" prop="registeredCount">
              <el-input v-model.number="reportEditor.data.registeredCount" class="w-full" placeholder="请输入在册人数" type="number"/>
            </el-form-item>
            <el-form-item label="出勤人数" prop="attendanceCount">
              <el-input v-model.number="reportEditor.data.attendanceCount" class="w-full" placeholder="请输入出勤人数" type="number"/>
            </el-form-item>
            <el-form-item label="裁剪数量" prop="cuttingQuantity">
              <el-input v-model.number="reportEditor.data.cuttingQuantity" class="w-full" placeholder="请输入裁剪数量" type="number"/>
            </el-form-item>
            <el-form-item label="上线数量" prop="onlineQuantity">
              <el-input v-model.number="reportEditor.data.onlineQuantity" class="w-full" placeholder="请输入上线数量" type="number"/>
            </el-form-item>
            <el-form-item label="下线数量" prop="offlineQuantity">
              <el-input v-model.number="reportEditor.data.offlineQuantity" class="w-full" placeholder="请输入下线数量" type="number"/>
            </el-form-item>
            <el-form-item label="整熨数量" prop="ironingQuantity">
              <el-input v-model.number="reportEditor.data.ironingQuantity" class="w-full" placeholder="请输入整熨数量" type="number"/>
            </el-form-item>
            <el-form-item label="包装数量" prop="packagingQuantity">
              <el-input v-model.number="reportEditor.data.packagingQuantity" class="w-full" placeholder="请输入包装数量" type="number"/>
            </el-form-item>
            <el-form-item class="col-span-2" label="备注" prop="remark">
              <el-input v-model="reportEditor.data.remark" :rows="2" class="w-full" maxlength="500" placeholder="请输入备注" show-word-limit type="textarea"/>
            </el-form-item>
          </div>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, onMounted, ref} from "vue";
import {Check, Close, Delete, Document, Edit, InfoFilled, Plus, Refresh} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import utils from "@/framework/util/Utils.ts";
import {SystemFormats} from "@/application/common/const.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";
import type {FormInstance} from "element-plus";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import productionScheduleApi from "@/application/api/productionScheduleApi.ts";
import productionReportApi from "@/application/api/productionReportApi.ts";
import type {ProductionScheduleDto} from "@/application/model/dto/ProductionScheduleDto";
import type {ProductionReportDto} from "@/application/model/dto/ProductionReportDto";
import ProductionReportChart from "./ProductionReportChart.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import ProductionContractLink from "@/application/view/support/link/ProductionContractLink.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import dayjs from "dayjs";

const emits = defineEmits<{
  changed: [];
  deleted: [];
}>();
const props = defineProps<{ id: number }>()
const scheduleDetail = useDataDetail<ProductionScheduleDto>();
const reportLoading = useLoading();
const reports = ref<ProductionReportDto[]>([]);
const productionInfoFormRef = ref<FormInstance | null>(null);
const reportFormRef = ref<FormInstance | null>(null);
const reportEditor = useDataEditor<ProductionReportDto>();

const progressPercent = computed(() => {
  const quantity = scheduleDetail.data?.scheduleQty || 0;
  const producedQty = scheduleDetail.data?.producedQty || 0;
  return quantity > 0 ? Math.round((producedQty / quantity) * 100) : 0;
});

const loadSchedule = async () => {
  if (!props.id) {
    scheduleDetail.isReady = false;
    return;
  }
  try {
    scheduleDetail.startLoading();
    const data = await productionScheduleApi.getById(props.id);
    scheduleDetail.load(data);
  } finally {
    scheduleDetail.finishLoading();
  }
};

const loadReports = async () => {
  if (!props.id) return;
  try {
    reportLoading.startLoading();
    reports.value = await productionReportApi.listByScheduleId(props.id);
  } finally {
    reportLoading.finishLoading();
  }
};

const saveProductionInfo = async () => {
  if (!props.id) return;
  try {
    await productionInfoFormRef.value?.validate();
    scheduleDetail.startWriting();

    const updated = await productionScheduleApi.updateScheduleProductionInfo(
      props.id,
      {
        actualCuttingDate: scheduleDetail.data?.actualCuttingDate || undefined,
        materialReadyDate: scheduleDetail.data?.materialReadyDate || undefined,
        materialReleaseDate: scheduleDetail.data?.materialReleaseDate || undefined,
        productionStartDate: scheduleDetail.data?.productionStartDate || undefined,
        firstWeekCapacity: scheduleDetail.data?.firstWeekCapacity,
        secondWeekCapacity: scheduleDetail.data?.secondWeekCapacity
      }
    );

    if (updated) {
      scheduleDetail.merge(updated);
      scheduleDetail.endEdit();
      Notifier.messageSuccess('生产信息已保存');
      emits('changed');
    }
  } catch (error) {
    console.error('保存生产信息失败:', error);
  } finally {
    scheduleDetail.finishWriting();
  }
};

const openReportDialog = () => {
  reportEditor.edit({
    reportDate: dayjs().format('YYYY-MM-DD'),
    bulkOrderId: scheduleDetail.data?.bulkOrderId,
    scheduleId: props.id,
    factoryId: scheduleDetail.data?.factoryId,
    color: scheduleDetail.data?.bulkOrder?.color || undefined,
    productionTeam: undefined,
    registeredCount: 0,
    attendanceCount: 0,
    cuttingQuantity: 0,
    onlineQuantity: 0,
    offlineQuantity: 0,
    ironingQuantity: 0,
    packagingQuantity: 0,
    remark: ''
  } as ProductionReportDto);
};

const editReport = (report: ProductionReportDto) => {
  reportEditor.edit(report);
};

const saveReport = async () => {
  if (!reportFormRef.value) return;
  try {
    await reportFormRef.value.validate();
    reportEditor.startWriting();
    const saveData = {...reportEditor.data} as ProductionReportDto;
    const saved = await productionReportApi.save(saveData);
    Notifier.messageSuccess(reportEditor.isCreate ? '日报已创建' : '日报已更新');
    reportEditor.close();
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error: any) {
    console.error('保存日报失败:', error);
    if (error?.isClientError && error?.httpResponse?.message) {
      return;
    }
    const errorMessage = error?.httpResponse?.message || error?.response?.data?.message || error?.message || '保存日报失败';
    if (errorMessage !== '保存日报失败') {
      Notifier.messageError(errorMessage);
    }
  } finally {
    reportEditor.finishWriting();
  }
};

const deleteReportFromDialog = async () => {
  if (!reportEditor.data?.id) return;
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    await productionReportApi.delete(reportEditor.data.id);
    Notifier.messageSuccess('删除成功');
    reportEditor.close();
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error) {
    console.error('删除日报失败:', error);
  }
};

const deleteReport = async (report: ProductionReportDto) => {
  try {
    await Notifier.messageConfirm('确认删除该日报吗？');
    await productionReportApi.delete(report.id!);
    Notifier.messageSuccess('删除成功');
    await Promise.all([loadSchedule(), loadReports()]);
    emits('changed');
  } catch (error) {
    console.error('删除日报失败:', error);
  }
};

onMounted(() => {
  loadSchedule();
  loadReports();
});
</script>
