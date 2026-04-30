<template>
  <app-grid-view v-show="!id" :grid="bookingGrid" pagination show-query-form @query="queryBooking">
    <template #form>
      <app-grid-param label="客户">
        <customer-select-v2 v-model="bookingGridQuery.query.customerId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="货物类型">
        <app-dict-select v-model="bookingGridQuery.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="报关模式">
        <app-dict-select v-model="bookingGridQuery.query.tradeMode" :dictionary="SysDictionary.DeliveryTradeMode" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="订舱编号">
        <el-input v-model.trim="bookingGridQuery.query.no" clearable placeholder="请输入订舱编号" />
      </app-grid-param>
      <app-grid-param label="大货订单号">
        <el-input v-model.trim="bookingGridQuery.query.bulkOrderNo" clearable placeholder="请输入大货订单号" />
      </app-grid-param>
      <app-grid-param label="发票号">
        <el-input v-model.trim="bookingGridQuery.query.invoiceNo" clearable placeholder="请输入发票号" />
      </app-grid-param>
    </template>

    <template #title>
      <el-button :icon="Plus" type="primary" @click="handleCreate()">新建订舱</el-button>
    </template>

    <template #buttons>
      <el-button :icon="Search" type="primary" @click="queryBooking()">查询</el-button>
      <el-button :icon="RefreshLeft" type="primary" @click="queryBooking(true)">重置</el-button>
    </template>

    <template #data>
      <el-table :data="bookingGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
        <el-table-column label="订舱编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)" />
        <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')" />
        <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.DeliveryBookingStatus)" />
        <el-table-column label="客户" prop="customer.shortName" width="120" />
        <el-table-column label="货物类型" prop="goodType" width="90" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
        <el-table-column label="报关模式" prop="tradeMode" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryTradeMode)" />
        <el-table-column label="费用分摊方式" prop="feeAllocationMethod" width="100" :formatter="appGridFormatter.dict(SysDictionary.FeeAllocationMethod)" />
        <el-table-column label="总毛重" prop="totalGrossWeight" width="95" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总净重" prop="totalNetWeight" width="95" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总纸箱" prop="totalCarton" width="85" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="总体积" prop="totalVolume" width="90" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总价值" prop="totalValue" width="95" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="总集装箱数" prop="totalContainerQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="备注" prop="remark" min-width="120" />
        <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
        <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="140">
          <el-button :icon="Printer" size="small" @click="handlePrint(row)">打印</el-button>
          <el-button :disabled="!DeliveryBookingService.canDelete(row)" :icon="Delete" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="bookingCreator" height="420px" title="创建订舱" width="520px">
    <app-editor-view :editor="bookingCreator" show-logs @save="saveCreate">
      <el-form ref="CreateFormRef" :model="bookingCreator.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-1  p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="bookingCreator.data.customerId" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item label="货物类型" prop="goodType">
            <app-dict-select v-model="bookingCreator.data.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="默认大货" />
          </el-form-item>
          <el-form-item label="报关模式" prop="tradeMode">
            <app-dict-select v-model="bookingCreator.data.tradeMode" :dictionary="SysDictionary.DeliveryTradeMode" clearable placeholder="默认出口" />
          </el-form-item>
          <el-form-item :rules="buyerIdRules" label="买方" prop="buyerId">
            <company-select v-model="bookingCreator.data.buyerId" placeholder="请选择买方（物料出口必填）" />
          </el-form-item>
          <el-form-item :rules="sellerIdRules" label="卖方" prop="sellerId">
            <company-select v-model="bookingCreator.data.sellerId" placeholder="请选择卖方（物料出口必填）" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="bookingCreator.isLoading" type="primary" @click="saveCreate">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <delivery-booking-edit v-if="id" :id="id" @deleted="backToList" />

  <DeliveryBookingPrintContent ref="printContentRef" :booking="printBooking" :requests="printRequests" />
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue';
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, Delete, Plus, Printer, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import deliveryBookingApi from '@/application/api/deliveryBookingApi.ts';
import type { DeliveryBookingDto } from '@/application/model/dto/DeliveryBookingDto';
import type { DeliveryRequestDto } from '@/application/model/dto/DeliveryRequestDto';
import type { DeliveryBookingQuery } from '@/application/model/query/DeliveryBookingQuery';
import type { DeliveryBookingCreateCommand } from '@/application/model/command/DeliveryBookingCreateCommand';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import DeliveryBookingService from '@/application/service/DeliveryBookingService.ts';
import DeliveryBookingEdit from '@/application/view/domain/delivery/DeliveryBookingEdit.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import DeliveryBookingPrintContent from '@/application/view/domain/delivery/DeliveryBookingPrintContent.vue';

const bookingGrid = useDataGrid<DeliveryBookingDto>();
const bookingGridQuery = useDataGridParams<DeliveryBookingQuery>({});
const bookingCreator = useDataEditor<DeliveryBookingCreateCommand>();

const CreateFormRef = useTemplateRef<FormInstance>('CreateFormRef');
const { id, backToList, openById, onBackToList } = useOpenById();

const buyerIdRules = computed(() => {
  const goodType = bookingCreator.data?.goodType;
  const tradeMode = bookingCreator.data?.tradeMode;
  const isMaterialExport = goodType === 'MATERIAL' && (tradeMode === 'EXPORT' || !tradeMode);
  return isMaterialExport ? [{ required: true, message: '物料出口场景请选择买方' }] : [];
});

const sellerIdRules = computed(() => {
  const goodType = bookingCreator.data?.goodType;
  const tradeMode = bookingCreator.data?.tradeMode;
  const isMaterialExport = goodType === 'MATERIAL' && (tradeMode === 'EXPORT' || !tradeMode);
  return isMaterialExport ? [{ required: true, message: '物料出口场景请选择卖方' }] : [];
});

const printContentRef = ref<InstanceType<typeof DeliveryBookingPrintContent> | null>(null);
const printBooking = ref<DeliveryBookingDto | undefined>();
const printRequests = ref<DeliveryRequestDto[]>([]);

const queryBooking = async (reset = false) => {
  if (reset) bookingGridQuery.reset();
  bookingGrid.startLoading();
  try {
    const result = await deliveryBookingApi.query(bookingGridQuery.query, bookingGrid.pagination);
    bookingGrid.updatePage(result);
  } finally {
    bookingGrid.finishLoading();
  }
};

const handleCreate = () => {
  bookingCreator.edit({ customerId: undefined as unknown as number, goodType: 'BULK', buyerId: undefined as unknown as number, sellerId: undefined as unknown as number });
};

const saveCreate = async () => {
  await CreateFormRef.value?.validate();
  try {
    bookingCreator.startWriting();
    const cmd = { ...bookingCreator.data } as DeliveryBookingCreateCommand;
    if (!cmd.customerId) {
      Notifier.messageWarning('请选择客户');
      return;
    }
    const created = await deliveryBookingApi.create(cmd);
    Notifier.messageSuccess('订舱已创建');
    bookingCreator.close();
    handleOpen(created);
  } catch (e) {
    bookingCreator.addError(e as Error);
  } finally {
    bookingCreator.finishWriting();
  }
};

const handleOpen = (row: DeliveryBookingDto) => {
  openById(row.id!);
};

const handleDelete = async (row: DeliveryBookingDto) => {
  await Notifier.messageConfirm('确定要删除该订舱吗？');
  await deliveryBookingApi.delete(row.id!);
  Notifier.messageSuccess('已删除');
  await queryBooking();
};

const handlePrint = async (row: DeliveryBookingDto) => {
  try {
    const requests = await deliveryBookingApi.listBoundDeliveryRequests(row.id!);
    printBooking.value = row;
    printRequests.value = requests ?? [];
    await new Promise(resolve => setTimeout(resolve, 50));
    printContentRef.value?.handlePrint();
  } catch (e) {
    Notifier.messageError('打印失败');
  }
};

onBackToList(() => queryBooking());
</script>
