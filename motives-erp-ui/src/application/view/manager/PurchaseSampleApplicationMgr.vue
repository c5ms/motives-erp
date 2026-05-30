<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="申请单号">
          <el-input v-model="params.query.no" clearable placeholder="请输入申请单号" />
        </app-grid-param>
        <app-grid-param label="样品类别">
          <app-dict-select v-model="params.query.sampleCategory" :dictionary="SysDictionary.SampleCategory" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="申请类别">
          <app-dict-select v-model="params.query.applicationCategory" :dictionary="SysDictionary.ApplicationCategory" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.PurchaseSampleApplicationStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="params.query.supplierId" clearable placeholder="全部" />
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
          <el-table-column fixed label="申请单号" min-width="130" prop="no" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.PurchaseSampleApplicationStatus)" />
          <el-table-column label="样品类别" prop="sampleCategory" min-width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.SampleCategory)" />
          <el-table-column label="申请类别" prop="applicationCategory" min-width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.ApplicationCategory)" />
          <el-table-column label="采购担当" prop="purchaseManager" min-width="100" />
          <el-table-column label="申请部门" prop="department" min-width="100" />
          <el-table-column label="客户名称" min-width="120">
            <template #default="{ row }">
              {{ row.customer?.shortName ?? row.customerShortName ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="供应商" min-width="120">
            <template #default="{ row }">
              {{ row.supplier?.shortName ?? '' }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="申请金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
          <el-table-column align="right" label="申请数量" min-width="100" prop="totalQuantity" />
          <el-table-column label="付款状态" align="center" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'PAID'" type="success" size="small">已付款</el-tag>
              <el-tag v-else type="info" size="small">未付款</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="付款单号" min-width="130">
            <template #default="{ row }">
              <router-link v-if="row.paymentRequestId" :to="{ path: '/PaymentRequestMgr', query: { id: row.paymentRequestId } }" class="text-blue-600 hover:underline">{{ row.paymentRequestNo }}</router-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="创建人" prop="creator" min-width="100" />
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column fixed="right" label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button v-if="row.$action?.delete" :icon="Delete" link type="danger" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="creator" title="创建调放样申请" width="600px">
    <app-editor-view :editor="creator" show-logs @save="saveNewApplication">
      <el-form ref="createFormRef" :model="creator.data" label-width="7em" @submit.prevent>
        <div class="gap-x-4 p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择样品类型' }]" label="样品类型" prop="sampleCategory">
            <app-dict-select v-model="creator.data.sampleCategory" :dictionary="SysDictionary.SampleCategory" placeholder="请选择样品类型" class="w-full" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择申请类别' }]" label="申请类别" prop="applicationCategory">
            <app-dict-select v-model="creator.data.applicationCategory" :dictionary="SysDictionary.ApplicationCategory" placeholder="请选择申请类别" class="w-full" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择采购担当' }]" label="采购担当" prop="purchaseManagerId">
            <ding-user-select-v2 v-model="creator.data.purchaseManagerId" placeholder="请选择采购担当" @select="handleUserSelect" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户名称" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择是否客户指定' }]" label="客户指定" prop="customerDesignated">
            <el-radio-group v-model="creator.data.customerDesignated">
              <el-radio :value="true">是</el-radio>
              <el-radio :value="false">否</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item v-if="creator.data.customerDesignated === true" :rules="[{ required: true, message: '请选择供应商' }]" label="供应商" prop="supplierId">
            <supplier-select-v2 v-model="creator.data.supplierId" placeholder="请选择供应商" class="w-full" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择币种' }]" label="币种" prop="currency">
            <app-dict-select v-model="creator.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种" class="w-full" />
          </el-form-item>
          <el-form-item label="期望交期" prop="expectedDeliveryDate">
            <el-date-picker v-model="creator.data.expectedDeliveryDate" placeholder="请选择期望交期" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
          <el-form-item label="业务备注" prop="bizRemark">
            <el-input v-model="creator.data.bizRemark" :rows="2" type="textarea" placeholder="请输入业务备注" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="creator.isWriting" type="primary" @click="saveNewApplication">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <PurchaseSampleApplicationEdit v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted" />
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from "vue";
import { Plus, RefreshLeft, Search, Edit, Delete, Check } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGrid from "@/framework/util/useDataGrid";
import useDataGridParams from "@/framework/util/useDataGridParams";
import useDataEditor from "@/framework/util/useDataEditor";
import { useOpenById } from "@/framework/util/useOpenById";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import purchaseSampleApplicationApi from "@/application/api/purchaseSampleApplicationApi";
import dingUserApi from "@/application/api/dingUserApi";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import DingUserSelectV2 from "@/application/view/support/select/DingUserSelectV2.vue";
import PurchaseSampleApplicationEdit from "@/application/view/domain/purchase/PurchaseSampleApplicationEdit.vue";
import Notifier from "@/framework/util/Notifier";
import type { PurchaseSampleApplicationDto } from "@/application/model/dto/PurchaseSampleApplicationDto";
import type { PurchaseSampleApplicationQuery } from "@/application/model/query/PurchaseSampleApplicationQuery";
import type { DingUserDto } from "@/application/model/dto/DingUserDto";
import { useAuthentication } from "@/application/store/AuthStore.ts";

const { id, backToList, openById } = useOpenById();
const grid = useDataGrid<PurchaseSampleApplicationDto>();
const params = useDataGridParams<PurchaseSampleApplicationQuery>({});
const creator = useDataEditor<PurchaseSampleApplicationDto>();
const createFormRef = useTemplateRef<FormInstance>('createFormRef');

const handleOpen = (row: PurchaseSampleApplicationDto) => openById(row.id);

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await purchaseSampleApplicationApi.query(params.query, grid.pagination);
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
  const auth = useAuthentication();
  creator.edit({
    sampleCategory: undefined,
    applicationCategory: undefined,
    purchaseManagerId: undefined,
    purchaseManager: undefined,
    customerId: undefined,
    customerDesignated: undefined,
    supplierId: undefined,
    department: auth.displaySystemGroupName,
    currency: undefined,
    expectedDeliveryDate: undefined,
    bizRemark: undefined,
  });
};

const handleUserSelect = (user: DingUserDto | null) => {
  if (user) {
    creator.data.purchaseManager = user.name;
  } else {
    creator.data.purchaseManager = undefined;
  }
};

const saveNewApplication = async () => {
  await createFormRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await purchaseSampleApplicationApi.create(creator.data);
    creator.close();
    Notifier.messageSuccess('创建成功');
    openById(saved.id);
  } finally {
    creator.finishWriting();
  }
};

const handleDelete = async (row: PurchaseSampleApplicationDto) => {
  await Notifier.messageConfirm('确定删除该申请吗？删除后不可恢复。');
  try {
    await purchaseSampleApplicationApi.delete(row.id!);
    Notifier.messageSuccess('已删除');
    query();
  } catch (error) {
    console.error('Failed to delete', error);
  }
};

query();
</script>
