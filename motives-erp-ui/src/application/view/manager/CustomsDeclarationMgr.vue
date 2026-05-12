<template>
  <app-grid-view v-show="!id" :grid="grid" pagination show-query-form @query="query">
    <template #form>
      <app-grid-param label="客户">
        <customer-select-v2 v-model="gridQuery.query.customerId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="货物类型">
        <app-dict-select v-model="gridQuery.query.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="报关模式">
        <app-dict-select v-model="gridQuery.query.tradeMode" :dictionary="SysDictionary.DeliveryTradeMode" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="状态">
        <app-dict-select v-model="gridQuery.query.status" :dictionary="SysDictionary.CustomsDeclarationStatus" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="起运港">
        <el-input v-model.trim="gridQuery.query.portOfLoading" clearable placeholder="请输入起运港" />
      </app-grid-param>
      <app-grid-param label="目的港">
        <el-input v-model.trim="gridQuery.query.portOfDestination" clearable placeholder="请输入目的港" />
      </app-grid-param>
    </template>

    <template #title>
      <el-button :icon="Plus" type="primary" @click="handleCreate()">新建报关受理</el-button>
    </template>

    <template #buttons>
      <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
      <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
    </template>

    <template #data>
      <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
        <el-table-column label="报关受理编号" prop="no" width="150" :formatter="appGridFormatter.link(handleOpen)" />
        <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')" />
        <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.CustomsDeclarationStatus)" />
        <el-table-column label="客户" prop="customer.shortName" width="120" />
        <el-table-column label="货物类型" prop="goodType" width="90" :formatter="appGridFormatter.dict(SysDictionary.DeliveryType)" />
        <el-table-column label="报关模式" prop="tradeMode" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.DeliveryTradeMode)" />
        <el-table-column label="起运港" prop="portOfLoading" width="100" />
        <el-table-column label="目的港" prop="portOfDestination" width="100" />
        <el-table-column label="总毛重" prop="totalGrossWeight" width="95" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总净重" prop="totalNetWeight" width="95" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总纸箱" prop="totalCarton" width="85" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="总体积" prop="totalVolume" width="90" align="right" :formatter="appGridFormatter.number(3)" />
        <el-table-column label="总价值" prop="totalValue" width="95" align="right" :formatter="appGridFormatter.number(2)" />
        <el-table-column label="总集装箱数" prop="totalContainerQuantity" width="100" align="right" :formatter="appGridFormatter.number(0)" />
        <el-table-column label="备注" prop="remark" min-width="120" />
        <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
        <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="140">
          <el-button :disabled="row.status !== 'DRAFT'" :icon="Delete" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="creator" height="420px" title="创建报关受理" width="520px">
    <app-editor-view :editor="creator" show-logs @save="saveCreate">
      <el-form ref="CreateFormRef" :model="creator.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-1 p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item label="货物类型" prop="goodType">
            <app-dict-select v-model="creator.data.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="默认大货" />
          </el-form-item>
          <el-form-item label="报关模式" prop="tradeMode">
            <app-dict-select v-model="creator.data.tradeMode" :dictionary="SysDictionary.DeliveryTradeMode" clearable placeholder="默认出口" />
          </el-form-item>
          <el-form-item label="买方" prop="buyerId">
            <company-select v-model="creator.data.buyerId" placeholder="请选择买方" />
          </el-form-item>
          <el-form-item label="卖方" prop="sellerId">
            <company-select v-model="creator.data.sellerId" placeholder="请选择卖方" />
          </el-form-item>
          <el-form-item label="起运港" prop="portOfLoading">
            <el-input v-model.trim="creator.data.portOfLoading" clearable placeholder="请输入起运港" />
          </el-form-item>
          <el-form-item label="目的港" prop="portOfDestination">
            <el-input v-model.trim="creator.data.portOfDestination" clearable placeholder="请输入目的港" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="saveCreate">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <customs-declaration-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, ref } from 'vue';
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import customsDeclarationApi from '@/application/api/customsDeclarationApi.ts';
import type { CustomsDeclarationDto } from '@/application/model/dto/CustomsDeclarationDto';
import type { CustomsDeclarationQuery } from '@/application/model/query/CustomsDeclarationQuery';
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
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomsDeclarationEdit from '@/application/view/domain/customs/CustomsDeclarationEdit.vue';

const grid = useDataGrid<CustomsDeclarationDto>();
const gridQuery = useDataGridParams<CustomsDeclarationQuery>({});
const creator = useDataEditor<CustomsDeclarationDto>();

const CreateFormRef = useTemplateRef<FormInstance>('CreateFormRef');
const { id, backToList, openById, onBackToList } = useOpenById();

const query = async (reset = false) => {
  if (reset) gridQuery.reset();
  grid.startLoading();
  try {
    const result = await customsDeclarationApi.query(gridQuery.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    customerId: undefined as unknown as number,
    goodType: 'BULK',
    tradeMode: 'EXPORT',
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
    const result = await customsDeclarationApi.create(creator.data);
    creator.close();
    openById(result.id);
    Notifier.messageSuccess('创建成功');
  } finally {
    creator.finishWriting();
  }
};

const handleOpen = (row: CustomsDeclarationDto) => {
  openById(row.id!);
};

const handleDelete = async (row: CustomsDeclarationDto) => {
  await Notifier.messageConfirm('确认删除该报关受理？');
  try {
    await customsDeclarationApi.delete(row.id!);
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
