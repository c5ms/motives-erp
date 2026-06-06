<template>
  <app-grid-view v-show="!id" :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
    <template #form>
      <app-grid-param label="打样单号">
        <el-input v-model="gridParams.query.no" clearable placeholder="包含" />
      </app-grid-param>
      <app-grid-param label="打样轮次">
        <el-input v-model="gridParams.query.roundNo" clearable placeholder="包含" />
      </app-grid-param>
      <app-grid-param label="客户">
        <customer-select-v2 v-model="gridParams.query.customerId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="款式">
        <style-select-v2 v-model="gridParams.query.styleId" clearable placeholder="全部" />
      </app-grid-param>
      <app-grid-param label="状态">
        <app-dict-select v-model="gridParams.query.status" :dictionary="SysDictionary.SampleOrderStatus" clearable placeholder="全部" />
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
      <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip @row-dblclick="handleOpen">
        <el-table-column :formatter="appGridFormatter.link(handleOpen)" label="打样单号" prop="no" width="130" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="轮次" prop="roundNo" width="80" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.SampleOrderType)" align="center" label="类型" prop="type" width="90" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.SampleOrderStatus)" align="center" label="状态" prop="status" width="90" />
        <el-table-column :formatter="appGridFormatter.dict(SysDictionary.SampleOrderResult)" align="center" label="结果" prop="result" width="90" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="120" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="大货款号" prop="style.bulkStyleNo" width="120" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="款式名称" prop="style.styleName" width="150" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="款式季节" prop="style.styleSeason" width="90" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" align="center" label="款式年份" prop="style.styleYear" width="90" />
        <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="打样件数" prop="totalQuantity" width="70" />
        <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="签收件数" prop="receivedQuantity" width="80" />
        <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="交付件数" prop="deliveredQuantity" width="80" />
        <el-table-column v-slot="{ row }" align="right" label="收费" prop="totalChargeAmount" width="100">
          <span>{{ utils.formatter.money(row.totalChargeAmount, { currency: row.chargeCurrency }) }}</span>
        </el-table-column>
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" align="center" label="收费币种" prop="chargeCurrency" width="90" />
        <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="交期" prop="deliveryDate" width="100" />
        <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" prop="remark" width="200" />
        <el-table-column align="center" fixed="right" label="操作" width="130">
          <template #default="{ row }">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopySampleOrder(row)" />
              <el-button :disabled="!SampleOrderService.canDelete(row)" :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </template>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="creator" height="520px" title="新建打样单" width="900px">
    <app-editor-view :editor="creator" @save="saveNew">
      <el-form ref="createForm" :model="creator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4">
          <el-form-item :rules="[{ required: true, message: '客户必填' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" />
          </el-form-item>
          <el-form-item label="款式" prop="styleId">
            <style-select-v2 v-model="creator.data.styleId" clearable placeholder="请选择款式" />
          </el-form-item>
          <el-form-item label="打样轮次" prop="roundNo">
            <el-input v-model="creator.data.roundNo" clearable placeholder="请输入打样轮次" />
          </el-form-item>
          <el-form-item label="交期" prop="deliveryDate">
            <el-date-picker v-model="creator.data.deliveryDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" style="width: 100%" type="date" />
          </el-form-item>
          <el-form-item label="收费币种" prop="chargeCurrency">
            <app-dict-select v-model="creator.data.chargeCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="USD" />
          </el-form-item>
          <el-form-item class="col-span-2" label="客户要求" prop="requirement">
            <el-input v-model="creator.data.requirement" :rows="2" clearable type="textarea" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model="creator.data.remark" :rows="2" clearable type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center pb-4">
        <el-button :icon="Check" :loading="creator.isLoading" type="primary" @click="saveNew">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <sample-order-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import XEUtils from 'xe-utils/ctor';
import type { FormInstance } from 'element-plus';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import sampleOrderApi from '@/application/api/sampleOrderApi.ts';
import type { SampleOrderDto } from '@/application/model/dto/SampleOrderDto';
import type { SampleOrderQuery } from '@/application/model/query/SampleOrderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import SampleOrderService from '@/application/service/SampleOrderService.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import SampleOrderEdit from '@/application/view/domain/develop/SampleOrderEdit.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import { get } from '@vueuse/core';

const createForm = useTemplateRef<FormInstance>('createForm');
const creator = useDataEditor<SampleOrderDto>();
const grid = useDataGrid<SampleOrderDto>();
const gridParams = useDataGridParams<SampleOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();

const query = async (reset = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await sampleOrderApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    status: 'DRAFT',
    items: [],
    charges: [],
  });
};

const handleCopySampleOrder = (row: SampleOrderDto) => {
  try {
    const copy = XEUtils.clone(row, true) as SampleOrderDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.status = 'DRAFT';
    copy.items?.forEach(item => {
      delete item.id;
    });
    copy.charges?.forEach(charge => {
      delete charge.id;
    });
    creator.edit(copy);
  } catch (e) {
    creator.addError(e as Error);
  }
};

const handleOpen = (row: SampleOrderDto) => {
  openById(row.id!);
};

const handleDelete = async (row: SampleOrderDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确定删除该打样单吗？');
  await sampleOrderApi.delete(row.id);
  Notifier.messageSuccess('已删除');
  query();
};

const saveNew = async () => {
  await get(createForm)?.validate();
  try {
    creator.startWriting();
    const mainData = { ...creator.data, items: undefined, charges: undefined };
    const saved = await sampleOrderApi.save(mainData);
    Notifier.messageSuccess('打样单已创建');
    creator.close();
    handleOpen(saved);
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

onBackToList(() => query());
onMounted(query);
</script>
