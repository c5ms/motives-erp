<template>
  <app-grid-view v-show="!id" :grid="grid" pagination show-query-form @query="query">
    <template #form>
      <app-grid-param label="客户">
        <customer-select-v2 v-model="gridQuery.query.customerId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="发票号">
        <el-input v-model.trim="gridQuery.query.invoiceNo" clearable placeholder="请输入发票号" />
      </app-grid-param>
      <app-grid-param label="货物类型">
        <app-dict-select v-model="gridQuery.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="报关模式">
        <app-dict-select v-model="gridQuery.query.customsType" :dictionary="SysDictionary.CustomsType" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="状态">
        <app-dict-select v-model="gridQuery.query.status" :dictionary="SysDictionary.CustomsAcceptanceStatus" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="创建日期">
        <el-date-picker v-model="gridQuery.query.createAtRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" clearable />
      </app-grid-param>
      <app-grid-param label="起运港">
        <el-input v-model.trim="gridQuery.query.portOfLoading" clearable placeholder="请输入起运港" />
      </app-grid-param>
      <app-grid-param label="目的港">
        <el-input v-model.trim="gridQuery.query.portOfDestination" clearable placeholder="请输入目的港" />
      </app-grid-param>
    </template>

    <template #title>
      <el-button :icon="Plus" type="primary" @click="handleCreate()">新建关务受理</el-button>
    </template>

    <template #buttons>
      <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
      <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
    </template>

    <template #data>
      <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip :cell-class-name="cellClassName">
        <el-table-column label="关务受理编号" prop="no" width="150" :formatter="appGridFormatter.link(handleOpen)" />
        <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.CustomsAcceptanceStatus)" />
        <el-table-column label="客户" prop="customer.shortName" width="120" />
        <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')" />
        <el-table-column label="货物类型" prop="goodType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
        <el-table-column label="报关模式" prop="customsType" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.CustomsType)" />
        <el-table-column label="起运港" prop="portOfLoading" width="100" />
        <el-table-column label="目的港" prop="portOfDestination" width="100" />
        <el-table-column label="总价值" prop="totalValue" width="100" align="right" :formatter="appGridFormatter.money('USD', 2)" class-name="col-total-value" />
        <el-table-column label="总毛重" prop="totalGrossWeight" width="85" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总净重" prop="totalNetWeight" width="85" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总纸箱" prop="totalCarton" width="80" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="总体积" prop="totalVolume" width="80" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总集装箱数" prop="totalContainerQuantity" width="95" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="备注" prop="remark" min-width="120" />
        <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
        <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="140">
          <el-button :disabled="row.status !== 'DRAFT'" :icon="Delete" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="creator" height="420px" title="创建关务受理" width="680px">
    <app-editor-view :editor="creator" show-logs @save="saveCreate">
      <el-form ref="CreateFormRef" :model="creator.data" label-width="6em" @submit.prevent>
        <div class="p-4 pr-8 space-y-4">
          <div class="grid grid-cols-2 gap-x-6">
            <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId" class="col-span-2">
              <customer-select-v2 v-model="creator.data.customerId" placeholder="请选择客户" />
            </el-form-item>
            <el-form-item label="货物类型" prop="goodType">
              <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" placeholder="大货(BULK)" />
            </el-form-item>
            <el-form-item label="报关模式" prop="customsType">
              <app-dict-select v-model="creator.data.customsType" :dictionary="SysDictionary.CustomsType" placeholder="出口(EXPORT)" />
            </el-form-item>
          </div>
          <el-divider content-position="left">交易信息</el-divider>
          <div class="grid grid-cols-2 gap-x-6">
            <el-form-item label="买方" prop="buyerId">
              <company-select v-model="creator.data.buyerId" placeholder="请选择买方" />
            </el-form-item>
            <el-form-item label="卖方" prop="sellerId">
              <company-select v-model="creator.data.sellerId" placeholder="请选择卖方" />
            </el-form-item>
          </div>
          <el-divider content-position="left">物流信息</el-divider>
          <div class="grid grid-cols-2 gap-x-6">
            <el-form-item label="起运港" prop="portOfLoading">
              <app-dict-select v-model="creator.data.portOfLoading" :dictionary="BizDictionary.Port" clearable placeholder="请选择起运港" />
            </el-form-item>
            <el-form-item label="目的港" prop="portOfDestination">
              <app-dict-select v-model="creator.data.portOfDestination" :dictionary="BizDictionary.Port" clearable placeholder="请选择目的港" />
            </el-form-item>
          </div>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="saveCreate">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <customs-acceptance-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import customsAcceptanceApi from '@/application/api/customsAcceptanceApi.ts';
import type { CustomsAcceptanceDto } from '@/application/model/dto/CustomsAcceptanceDto';
import type { CustomsAcceptanceQuery } from '@/application/model/query/CustomsAcceptanceQuery';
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
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomsAcceptanceEdit from '@/application/view/domain/customs/CustomsAcceptanceEdit.vue';

const grid = useDataGrid<CustomsAcceptanceDto>();
const gridQuery = useDataGridParams<CustomsAcceptanceQuery>({});
const creator = useDataEditor<CustomsAcceptanceDto>();

const CreateFormRef = useTemplateRef<FormInstance>('CreateFormRef');
const { id, backToList, openById, onBackToList } = useOpenById();

const cellClassName = ({ column }: { column: any }) => {
  if (column?.property === 'totalValue') {
    return 'cell-total-value';
  }
  return '';
};

const query = async (reset = false) => {
  if (reset) gridQuery.reset();
  grid.startLoading();
  try {
    const params: any = { ...gridQuery.query };
    if (params.createAtRange && params.createAtRange.length === 2) {
      params.createAtStart = params.createAtRange[0];
      params.createAtEnd = params.createAtRange[1];
      delete params.createAtRange;
    }
    const result = await customsAcceptanceApi.query(params, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    customerId: undefined as unknown as number,
    goodType: 'BULK',
    customsType: 'EXPORT',
    buyerId: undefined as unknown as number,
    sellerId: undefined as unknown as number,
    portOfLoading: '',
    portOfDestination: '',
  });
};

const saveCreate = async () => {
  const valid = await CreateFormRef.value?.validate();
  if (!valid) return;

  creator.startWriting();
  try {
    const result = await customsAcceptanceApi.create(creator.data);
    creator.close();
    openById(result.id);
    Notifier.messageSuccess('创建成功');
  } finally {
    creator.finishWriting();
  }
};

const handleOpen = (row: CustomsAcceptanceDto) => {
  openById(row.id!);
};

const handleDelete = async (row: CustomsAcceptanceDto) => {
  await Notifier.messageConfirm('确认删除？已关联的出运委托将被解除绑定');
  try {
    await customsAcceptanceApi.delete(row.id!);
    Notifier.messageSuccess('删除成功');
    query();
  } catch (error) {
    Notifier.messageError('删除失败');
  }
};

onMounted(() => {
  query();
});
</script>

<style scoped>
.cell-total-value {
  font-weight: 600;
  background-color: #f0f9eb;
}
</style>
