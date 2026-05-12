<template>
  <app-page v-show="!id">
    <app-grid-view :grid="receiptGrid" pagination query-form-label-width="6em" show-query-form @query="queryReceipt">
      <template #form>
        <app-grid-param label="编号/供应商">
          <el-input v-model.trim="receiptGridParams.query.keyword" clearable placeholder="请输入收料单号或供应商名称" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="receiptGridParams.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="大货订单号">
          <el-input v-model.trim="receiptGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="receiptGridParams.query.status" :dictionary="SysDictionary.MaterialReceiptStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收货状态">
          <app-dict-select v-model="receiptGridParams.query.receiveStatus" :dictionary="SysDictionary.MaterialReceiptReceiveStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="结算状态">
          <el-select v-model="receiptGridParams.query.isSettled" clearable placeholder="全部">
            <el-option label="已结算" :value="true" />
            <el-option label="未结算" :value="false" />
          </el-select>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateReceipt">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReceipt()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryReceipt(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="receiptGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="收料单号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenReceipt)" />
          <el-table-column label="采购单号" prop="purchaseOrder.no" width="140" />
          <el-table-column label="合同金额" prop="purchaseOrder.totalAmountWithTax" width="100" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
          <el-table-column label="供应商" prop="supplier.shortName" width="100" />
          <el-table-column label="客户" prop="customer.shortName" width="100" />
          <el-table-column label="往来账户" prop="company.shortName" width="100" />
          <el-table-column label="币种" prop="purchaseOrder.currency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="采购目的" prop="purchaseOrder.purpose" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.PurchasePurpose)" />
          <el-table-column label="物料类型" prop="materialCategory" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)" />
          <el-table-column label="批次" prop="batchDate" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="单据状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptStatus)" />
          <el-table-column label="运输责任" prop="isOwnTransport" align="center" width="90" :formatter="appGridFormatter.boolean('我司运输', '供应商送')" />
          <el-table-column label="出运状态" prop="shipmentStatus" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.CompleteStatus)" />
          <el-table-column label="入库状态" prop="receiveStatus" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptReceiveStatus)" />
          <el-table-column label="结算状态" align="center" width="80" :formatter="appGridFormatter.yesOrNo('已结算', '未结算')" />
          <el-table-column label="开票状态" prop="invoiceStatus" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.MaterialReceiptInvoiceStatus)" />
          <el-table-column label="已开票金额" prop="invoicedAmount" width="110" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
          <el-table-column label="创建日期" prop="createAt" width="100" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="收料人" prop="receiver" width="100" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :icon="CopyDocument" title="复制" type="primary" @click="handleCopyReceipt(row)" />
              <el-button :disabled="!row.$action?.revoke" :icon="Close" title="撤销" type="warning" @click="handleRevokeReceipt(row)" />
              <el-button :disabled="!row.$action?.delete" :icon="Delete" type="danger" @click="handleDeleteReceipt(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="receiptCreator" title="创建采购收料单" width="500px" height="600px">
    <app-editor-view :editor="receiptCreator" @save="saveReceipt">
      <el-form ref="receiptCreateForm" :model="receiptCreator.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{ required: true, message: '请选择合同' }]" label="采购单" prop="orderNo">
          <purchase-order-select v-model="receiptCreator.data.orderNo" effective-only @select="handleSelectContract" />
        </el-form-item>
        <el-form-item v-if="selectedContract" label="合同信息">
          <div class="text-sm text-gray-600 space-y-0.5">
            <div>供应商：{{ selectedContract.supplier?.shortName }}</div>
            <div>客户：{{ selectedContract.customer?.shortName }}</div>
            <div>物料类型：{{ SysDictionary.MaterialCategory.findLabel(selectedContract.materialCategory) }}</div>
          </div>
        </el-form-item>
        <el-form-item label="收料人" prop="receiver">
          <el-input v-model.trim="receiptCreator.data.receiver" clearable maxlength="30" placeholder="请输入收料人" />
        </el-form-item>
        <el-form-item label="批次" prop="batchDate">
          <el-date-picker v-model="receiptCreator.data.batchDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择批次日期" />
        </el-form-item>
        <el-form-item label="运输责任" prop="isOwnTransport">
          <el-checkbox v-model="receiptCreator.data.isOwnTransport">我司运输</el-checkbox>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model.trim="receiptCreator.data.remark" clearable maxlength="500" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="receiptCreator.isLoading" type="primary" @click="saveReceipt">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-receipt-edit v-if="!!id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Close, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import materialReceiptApi from '@/application/api/materialReceiptApi.ts';
import type { MaterialReceiptDto } from '@/application/model/dto/MaterialReceiptDto';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto';
import type { MaterialReceiptQuery } from '@/application/model/query/MaterialReceiptQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import PurchaseOrderSelect from '@/application/view/support/select/PurchaseOrderSelect.vue';
import MaterialReceiptEdit from '@/application/view/domain/material/MaterialReceiptEdit.vue';
import type { MaterialReceiptSaveCommand } from '@/application/model/command/MaterialReceiptSaveCommand.ts';

const receiptGrid = useDataGrid<MaterialReceiptDto>();
const receiptGridParams = useDataGridParams<MaterialReceiptQuery>({});
const receiptCreator = useDataEditor<MaterialReceiptSaveCommand>();
const receiptCreateForm = useTemplateRef<FormInstance>('receiptCreateForm');

const { id, backToList, openById, onBackToList } = useOpenById();

const selectedContract = ref<PurchaseOrderDto | null>(null);

const getToday = () => {
  const now = new Date();
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`;
};

const queryReceipt = async (reset = false) => {
  try {
    reset && receiptGridParams.reset();
    receiptGrid.startLoading();
    const result = await materialReceiptApi.query(receiptGridParams.query, receiptGrid.pagination);
    receiptGrid.updatePage(result);
  } finally {
    receiptGrid.finishLoading();
  }
};

const handleRevokeReceipt = async (receipt: MaterialReceiptDto) => {
  if (!receipt.$action?.revoke) {
    Notifier.messageWarning('只有已生效的收料单可撤销');
    return;
  }
  await Notifier.messageConfirm('确认撤销该收料单吗？撤销后将回滚库存。');
  try {
    receiptGrid.startLoading();
    await materialReceiptApi.revoke(receipt.id!);
    Notifier.messageSuccess('收料单已撤销');
    await queryReceipt();
  } finally {
    receiptGrid.finishLoading();
  }
};

const handleCopyReceipt = (receipt: MaterialReceiptDto) => {
  selectedContract.value = receipt.purchaseOrder || null;
  receiptCreator.edit({
    orderNo: receipt.orderNo,
    receiver: receipt.receiver,
    batchDate: receipt.batchDate || getToday(),
    isOwnTransport: receipt.isOwnTransport || false,
    remark: receipt.remark
  });
};

const handleDeleteReceipt = async (receipt: MaterialReceiptDto) => {
  if (!receipt.$action?.delete) {
    Notifier.messageWarning('无法删除该收料单');
    return;
  }
  await Notifier.messageConfirm('请注意，该操作不可逆，确认删除该收料单吗？');
  try {
    receiptGrid.startLoading();
    await materialReceiptApi.delete(receipt.id!);
    Notifier.messageSuccess('收料单已删除');
    await queryReceipt();
  } finally {
    receiptGrid.finishLoading();
  }
};

const handleCreateReceipt = () => {
  selectedContract.value = null;
  receiptCreator.edit({
    orderNo: '',
    receiver: '',
    batchDate: getToday(),
    isOwnTransport: false,
    remark: ''
  });
};

const handleSelectContract = (contract: PurchaseOrderDto | null) => {
  selectedContract.value = contract;
};

const saveReceipt = async () => {
  await receiptCreateForm.value?.validate();
  if (!selectedContract.value) {
    Notifier.messageWarning('请选择采购单');
    return;
  }
  try {
    receiptCreator.startWriting();
    const newReceipt = await materialReceiptApi.save(receiptCreator.data);
    Notifier.messageSuccess('收料单已保存');
    receiptCreator.close();
    handleOpenReceipt(newReceipt);
  } finally {
    receiptCreator.finishWriting();
  }
};

const handleOpenReceipt = (receipt: MaterialReceiptDto) => {
  openById(receipt.id);
};

onBackToList(() => queryReceipt());
</script>
