<template>
  <app-page v-show="!id">
    <app-grid-view :grid="shipmentGrid" pagination query-form-label-width="5em" show-query-form @query="queryShipment">
      <template #form>
        <app-grid-param label="大货单号">
          <el-input v-model.trim="shipmentGridParams.query.bulkOrderNo" clearable placeholder="请输入大货单号" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="shipmentGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="shipmentGridParams.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="发票号">
          <el-input v-model.trim="shipmentGridParams.query.invoiceNo" clearable placeholder="请输入发票号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="shipmentGridParams.query.status" :dictionary="SysDictionary.BulkShipmentStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="成本状态">
          <el-select v-model="shipmentGridParams.query.isCost" clearable placeholder="全部">
            <el-option :value="false" label="未做成本" />
            <el-option :value="true" label="已做成本" />
          </el-select>
        </app-grid-param>
        <app-grid-param label="创建时间">
          <el-date-picker v-model="shipmentGridParams.query.createAtStart" clearable placeholder="开始日期" type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="shipmentGridParams.query.createAtEnd" clearable placeholder="结束日期" type="date" value-format="YYYY-MM-DD" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryShipment()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryShipment(true)">重置</el-button>
      </template>

      <template #data>
<el-table :data="shipmentGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <!-- 核心标识 -->
          <el-table-column :formatter="appGridFormatter.link(handleOpen)" label="发票号" prop="invoiceNo" width="140" fixed="left" />

          <!-- 状态区 -->
          <el-table-column label="单据状态" width="80" align="center" fixed="left">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.BulkShipmentStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="走货状态" prop="isShipped" align="center" width="85" fixed="left" :formatter="appGridFormatter.yesOrNo('已走货', '待走货')" />
          <el-table-column label="结算状态" prop="isSettled" align="center" width="85" fixed="left" :formatter="appGridFormatter.yesOrNo('已结算', '未结算')" />
          <el-table-column label="核料状态" width="85" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialReturnProgress" :value="row.materialReturnProgress" />
            </template>
          </el-table-column>
          <el-table-column label="关税结算" prop="isTariffSettled" align="center" width="85" :formatter="appGridFormatter.yesOrNo('已结算', '未结算')" />
          <el-table-column label="成本状态" width="85" align="center">
            <template #default="{ row }">
              <span v-if="row.isCost">{{ SysDictionary.BulkCostStatus.findLabel(row.bulkCost?.status) || '已做成本' }}</span>
              <span v-else class="text-gray-400">未做成本</span>
            </template>
          </el-table-column>
          <el-table-column label="最后一批" prop="isFinal" align="center" width="85" :formatter="appGridFormatter.yesOrNo('最后一批', '分批出货')" />

          <!-- 业务信息 -->
          <el-table-column label="客户" prop="customer.shortName" width="100" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
          <el-table-column label="款名" prop="style.styleName" width="120" />
          <el-table-column label="客户订单号" width="120" v-slot="{ row }">
            {{ [row.bulkOrder?.po, row.bulkOrder?.poItem].filter(Boolean).join('-') }}
          </el-table-column>
          <el-table-column label="大货单号" width="130" v-slot="{ row }">
            <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          </el-table-column>

          <!-- 计划信息 -->
          <el-table-column label="计划走货日期" prop="shipDate" width="110" align="center" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="计划走货数量" prop="shipQuantity" width="110" align="right" :formatter="appGridFormatter.number(0)" />
          <el-table-column label="出货工厂" prop="outboundFactory.shortName" width="100" />

          <!-- 辅助信息 -->
          <el-table-column label="付款方式" prop="paymentMethod" width="90" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" />
          <el-table-column label="运输方式" prop="transportType" width="90" :formatter="appGridFormatter.dict(SysDictionary.TransportType)" />

          <!-- 执行单据 -->
          <el-table-column label="成本单号" prop="bulkCost.no" width="130" />
          <el-table-column label="出口单号" width="130" v-slot="{ row }">
            <el-link v-if="row.exportOrder?.id" type="primary" @click="handleOpenExportOrder(row)">{{ row.exportOrder?.no }}</el-link>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="创建出货单" width="900px">
      <div class="flex flex-col size-full">
        <div class="p-4 grow overflow-auto">
          <el-form ref="createFormRef" :model="creator.data" label-width="7em">
            <div class="flex items-start gap-4 mb-4">
              <div class="flex-1">
                <el-form-item :rules="[{ required: true, message: '请选择排产计划' }]" label="排产计划" prop="productionScheduleId">
                  <production-schedule-select v-model="creator.data.productionScheduleId" :disabled="!!creator.data?.id" class="w-full" @select="onScheduleSelect" />
                </el-form-item>
              </div>
              <el-button :icon="Search" type="primary" @click="showScheduleWindow = true">选择</el-button>
            </div>
          </el-form>

          <template v-if="selectedSchedule">
            <div class="space-y-4">
              <div class="bg-blue-50 rounded-lg p-3">
                <div class="flex items-center gap-2 mb-2 text-blue-700 font-medium">
                  <el-icon><Document /></el-icon>
                  <span>订单信息</span>
                </div>
                <div class="grid grid-cols-3 gap-3 text-sm">
                  <div>
                    <span class="text-gray-500">订单编号：</span>
                    <span class="font-medium">{{ selectedSchedule?.bulkOrder?.no ?? '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">客户订单号：</span>
                    <span class="font-medium">{{ [selectedSchedule?.bulkOrder?.po, selectedSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">客户：</span>
                    <span class="font-medium">{{ selectedSchedule?.customer?.shortName }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">款式：</span>
                    <span class="font-medium">{{ selectedSchedule?.style?.bulkStyleNo ?? '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">款描：</span>
                    <span class="font-medium">{{ selectedSchedule?.bulkOrder?.styleDescription ?? '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">颜色：</span>
                    <span class="font-medium">{{ selectedSchedule?.bulkOrder?.color ?? '-' }}</span>
                  </div>
                </div>
              </div>

              <div class="bg-green-50 rounded-lg p-3">
                <div class="flex items-center gap-2 mb-2 text-green-700 font-medium">
                  <el-icon><Setting /></el-icon>
                  <span>排产信息</span>
                </div>
                <div class="grid grid-cols-3 gap-3 text-sm">
                  <div>
                    <span class="text-gray-500">排产工厂：</span>
                    <span class="font-medium">{{ selectedSchedule?.factory?.shortName }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">排产状态：</span>
                    <app-dict-render v-if="selectedSchedule?.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="selectedSchedule.status" />
                    <span v-else>-</span>
                  </div>
                  <div>
                    <span class="text-gray-500">加工合同号：</span>
                    <span class="font-medium">{{ selectedSchedule?.contract?.no ?? '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">手册工厂：</span>
                    <span class="font-medium">{{ selectedSchedule?.emlHead?.factory?.shortName }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">币种：</span>
                    <span class="font-medium">{{ selectedSchedule?.bulkOrder?.currency ?? selectedSchedule?.currency ?? '-' }}</span>
                  </div>
                  <div>
                    <span class="text-gray-500">付款方式：</span>
                    <app-dict-render v-if="selectedSchedule?.bulkOrder?.paymentMethod" :dictionary="BizDictionary.PaymentMethod" :value="selectedSchedule.bulkOrder.paymentMethod" />
                    <span v-else>-</span>
                  </div>
                </div>
              </div>

              <div class="border rounded p-3">
                <div class="text-sm text-gray-500 mb-2">出货统计</div>
                <div class="flex items-center justify-center gap-6">
                  <div class="text-center">
                    <div class="text-xl font-bold text-blue-600">{{ selectedSchedule?.scheduleQty != null ? utils.formatter.number(selectedSchedule.scheduleQty, { digits: 0 }) : '-' }}</div>
                    <div class="text-xs text-gray-500">排产数量</div>
                  </div>
                  <div class="text-center">
                    <div class="text-xl font-bold text-green-600">{{ selectedSchedule?.deliveredQty != null ? utils.formatter.number(selectedSchedule.deliveredQty, { digits: 0 }) : '-' }}</div>
                    <div class="text-xs text-gray-500">已出货</div>
                  </div>
                  <div class="text-center">
                    <div class="text-xl font-bold text-orange-600">{{ remainingQty }}</div>
                    <div class="text-xs text-gray-500">待出货</div>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <template v-else>
            <div class="text-center py-12 text-gray-400">
              <el-icon :size="48"><Box /></el-icon>
              <div class="mt-3">请选择排产计划以创建出货单</div>
            </div>
          </template>
        </div>
        <div class="flex justify-end gap-2 p-4 border-t bg-gray-50">
          <el-button @click="creator.close()">取消</el-button>
          <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="saveCreate" :disabled="!selectedSchedule">保存并进入编辑</el-button>
        </div>
      </div>
    </app-editor-window>

    <production-schedule-select-window v-model="showScheduleWindow" @change="onScheduleSelectFromWindow" />
  </app-page>

  <bulk-shipment-edit v-if="id" :id="id" @deleted="backToList" @saved="queryShipment" />
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Box, Check, Document, Plus, RefreshLeft, Search, Setting } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import { useRouter } from 'vue-router';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import bulkShipmentApi from '@/application/api/bulkShipmentApi.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import type { BulkShipmentQuery } from '@/application/model/query/BulkShipmentQuery';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import BulkShipmentStatus from '@/application/model/enums/BulkShipmentStatus.ts';
import BulkShipmentEdit from '@/application/view/domain/shipment/BulkShipmentEdit.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import ProductionScheduleSelect from '@/application/view/domain/production/select/ProductionScheduleSelect.vue';
import ProductionScheduleSelectWindow from '@/application/view/domain/production/select/ProductionScheduleSelectWindow.vue';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';

const router = useRouter();
const { id, backToList, openById } = useOpenById();

const shipmentGrid = useDataGrid<BulkShipmentDto>();
const shipmentGridParams = useDataGridParams<BulkShipmentQuery>({});
const creator = useDataEditor<BulkShipmentDto>();
const createFormRef = useTemplateRef<FormInstance>('createFormRef');
const selectedSchedule = ref<ProductionScheduleDto | null>(null);
const showScheduleWindow = ref(false);

const remainingQty = computed(() => {
  if (!selectedSchedule.value) return '-';
  const scheduleQty = selectedSchedule.value.scheduleQty ?? 0;
  const deliveredQty = selectedSchedule.value.deliveredQty ?? 0;
  return utils.formatter.number(scheduleQty - deliveredQty, { digits: 0 });
});

const queryShipment = async (reset: boolean = false) => {
  try {
    if (reset) shipmentGridParams.reset();
    shipmentGrid.startLoading();
    const result = await bulkShipmentApi.query(shipmentGridParams.query, shipmentGrid.pagination);
    shipmentGrid.updatePage(result);
  } finally {
    shipmentGrid.finishLoading();
  }
};

const handleCreate = () => {
  selectedSchedule.value = null;
  creator.edit({
    status: BulkShipmentStatus.DRAFT.name,
    isFinal: false,
    productionScheduleId: undefined,
  });
};

const onScheduleSelect = async (schedule: ProductionScheduleDto | null) => {
  if (!schedule?.id) {
    selectedSchedule.value = null;
    creator.data.productionScheduleId = undefined;
    return;
  }
  try {
    const full = await productionScheduleApi.getById(schedule.id);
    selectedSchedule.value = full;
    creator.data.productionScheduleId = full.id;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const onScheduleSelectFromWindow = async (schedule: ProductionScheduleDto | null) => {
  if (!schedule?.id) {
    selectedSchedule.value = null;
    creator.data.productionScheduleId = undefined;
    return;
  }
  try {
    const full = await productionScheduleApi.getById(schedule.id);
    selectedSchedule.value = full;
    creator.data.productionScheduleId = full.id;
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const saveCreate = async () => {
  await get(createFormRef)?.validate();
  if (!creator.data.productionScheduleId) {
    Notifier.messageWarning('请选择排产计划');
    return;
  }
  try {
    creator.startWriting();
    const saved = await bulkShipmentApi.save(creator.data);
    Notifier.messageSuccess('出货单已创建');
    creator.close();
    openById(saved.id!);
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    creator.finishWriting();
  }
};

const handleOpen = (row: BulkShipmentDto) => {
  openById(row.id!);
};

const handleOpenExportOrder = (row: BulkShipmentDto) => {
  if (row.exportOrder?.id) {
    router.push({ path: '/ExportOrderMgr', query: { id: String(row.exportOrder.id) } });
  }
};

onMounted(queryShipment);
</script>
