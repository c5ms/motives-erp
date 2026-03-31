<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="申请编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入申请编号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.PaymentRequestStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="业务类型">
          <app-dict-select v-model="params.query.biz" :dictionary="SysDictionary.PaymentRequestBiz" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="付款方">
          <company-select v-model="params.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column fixed label="申请编号" min-width="130" prop="no" :formatter="appGridFormatter.link(handleOpen)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.PaymentRequestStatus)"/>
          <el-table-column label="业务类型" prop="biz" align="center" width="110" :formatter="appGridFormatter.dict(SysDictionary.PaymentRequestBiz)"/>
          <el-table-column label="收款方" min-width="120">
            <template #default="{ row }">
              {{ row.supplier?.shortName ?? row.factory?.shortName ?? '' }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="总金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)"/>
          <el-table-column label="付款方" prop="company.name" min-width="100"/>
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="付款方式" prop="paymentMethod" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)"/>
          <el-table-column label="提交时间" prop="submittedAt" align="center" width="150" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="付款时间" prop="paidAt" align="center" width="150" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" min-width="140" prop="remark"/>
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="createEditor" title="创建付款申请" width="500px" height="400px">
    <app-editor-view :editor="createEditor" @save="saveCreate">
      <el-form ref="createForm" :model="createEditor.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{required:true,message:'请选择业务类型'}]" label="业务类型" prop="biz">
          <app-dict-select v-model="createEditor.data.biz" :dictionary="SysDictionary.PaymentRequestBiz" placeholder="请选择业务类型" @change="handleBizChange"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择付款方'}]" label="付款方" prop="companyId">
          <company-select v-model="createEditor.data.companyId" placeholder="请选择付款方"/>
        </el-form-item>
        <el-form-item v-if="createEditor.data.biz === 'PURCHASE_SETTLEMENT'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="supplierId">
          <supplier-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择供应商" @select="handlePayeeSelect"/>
        </el-form-item>
        <el-form-item v-if="createEditor.data.biz === 'PRODUCTION_SETTLEMENT'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="factoryId">
          <factory-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择工厂" @select="handlePayeeSelect"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择币种'}]" label="币种" prop="currency">
          <app-dict-select v-model="createEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'请选择付款方式'}]" label="付款方式" prop="paymentMethod">
          <app-dict-select v-model="createEditor.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" placeholder="请选择付款方式"/>
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="createEditor.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <PaymentRequestEdit v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted"/>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from "vue";
import type { FormInstance } from "element-plus";
import { Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import useDataGrid from "@/framework/util/useDataGrid";
import useDataGridParams from "@/framework/util/useDataGridParams";
import useDataEditor from "@/framework/util/useDataEditor";
import { useOpenById } from "@/framework/util/useOpenById";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemFormats } from "@/application/common/const";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { PaymentRequestQuery } from "@/application/model/query/PaymentRequestQuery";
import PaymentRequestEdit from "@/application/view/domain/payment/PaymentRequestEdit.vue";
import Notifier from "@/framework/util/Notifier";

interface CreateFormData {
  biz: string;
  companyId: number | null;
  payeeId: number | null;
  currency: string;
  paymentMethod: string;
}

const { id, backToList, openById } = useOpenById();
const grid = useDataGrid<PaymentRequestDto>();
const params = useDataGridParams<PaymentRequestQuery>({});

const createEditor = useDataEditor<CreateFormData>();
const createForm = useTemplateRef<FormInstance>('createForm');

const handleOpen = (row: PaymentRequestDto) => openById(row.id);

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await paymentRequestApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSaved = () => {
  query();
};

const handleDeleted = () => {
  backToList();
  query();
};

const handleCreate = () => {
  createEditor.edit({
    biz: '',
    companyId: null,
    payeeId: null,
    currency: '',
    paymentMethod: '',
  });
};

const handleBizChange = () => {
  createEditor.data.payeeId = null;
};

const handlePayeeSelect = () => {
};

const saveCreate = async () => {
  await createForm.value?.validate();
  if (!createEditor.data.companyId) {
    Notifier.messageWarning('请选择付款方');
    return;
  }
  if (!createEditor.data.payeeId) {
    Notifier.messageWarning('请选择收款方');
    return;
  }
  try {
    createEditor.startWriting();
    const paymentRequest = await paymentRequestApi.create(
      createEditor.data.biz,
      createEditor.data.companyId!,
      createEditor.data.payeeId!,
      createEditor.data.currency,
      createEditor.data.paymentMethod
    );
    createEditor.close();
    openById(paymentRequest.id);
  } finally {
    createEditor.finishWriting();
  }
};

query();
</script>