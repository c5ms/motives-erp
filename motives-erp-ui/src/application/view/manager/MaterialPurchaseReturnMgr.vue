<template>
  <app-page v-show="!id">
    <app-grid-view :grid="returnGrid" pagination query-form-label-width="6em" show-query-form @query="queryReturn">

      <template #form>
        <app-grid-param label="退料单编号">
          <el-input v-model.trim="returnGridParams.query.no" clearable placeholder="请输入退料单编号"/>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="returnGridParams.query.supplierId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="returnGridParams.query.styleId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="大货订单号">
          <el-input v-model.trim="returnGridParams.query.bulkOrderNo" clearable placeholder="请输入大货订单号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="returnGridParams.query.status" :dictionary="SysDictionary.MaterialPurchaseReturnStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="退料日期">
          <el-date-picker v-model="returnGridParams.query.returnDateStart" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="开始日期"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="returnGridParams.query.returnDateEnd" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="结束日期"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateReturn()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryReturn()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryReturn(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="returnGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="退料单编号" prop="no" width="140" :formatter="appGridFormatter.link(handleOpenReturn)"/>
          <el-table-column label="收料单" prop="receipt.no" width="140"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="150"/>
          <el-table-column label="物料类型" prop="materialCategory" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="退料日期" prop="returnDate" align="center" width="100" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="退料原因" prop="reason" min-width="200"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseReturnStatus)"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="180">
            <el-button-group>
              <el-button :disabled="!canRevoke(row)" type="warning" @click="handleRevokeReturn(row)">撤销</el-button>
              <el-button :disabled="!canDelete(row)" :icon="Delete" type="danger" @click="handleDeleteReturn(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="returnCreator" height="500px" title="创建采购退料单" width="600px">
    <app-editor-view :editor="returnCreator" show-logs @save="saveReturn">
      <el-form ref="ReturnCreateForm" :model="returnCreator.data" label-width="8em" @submit.prevent class="p-4 pr-8">
        <el-form-item :rules="[{required:true,message:'收料单必选'}]" label="收料单" prop="receiptId">
          <material-purchase-receipt-select v-model="returnCreator.data.receiptId" :disabled="returnCreator.isEdit" effective-only @select="onReceiptChange"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'退料日期必填'}]" label="退料日期" prop="returnDate">
          <el-date-picker v-model="returnCreator.data.returnDate" :disabled="returnCreator.isEdit" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="请选择退料日期" style="width:100%"/>
        </el-form-item>
        <el-form-item :rules="[{required:true,message:'退料原因必填'}]" label="退料原因" prop="reason">
          <el-input v-model.trim="returnCreator.data.reason" :disabled="returnCreator.isEdit" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入退料原因"/>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model.trim="returnCreator.data.remark" :disabled="returnCreator.isEdit" type="textarea" :rows="2" maxlength="500" clearable placeholder="请输入备注"/>
        </el-form-item>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="returnCreator.isLoading" size="default" type="primary" @click="saveReturn">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-purchase-return-edit v-if="!!id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Check, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import materialPurchaseReturnApi from '@/application/api/materialPurchaseReturnApi.ts';
import type {MaterialPurchaseReturnDto} from '@/application/model/dto/MaterialPurchaseReturnDto';
import type {MaterialPurchaseReturnQuery} from '@/application/model/query/MaterialPurchaseReturnQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import MaterialPurchaseReturnEdit from "@/application/view/domain/material/MaterialPurchaseReturnEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {SystemFormats} from "@/application/common/const.ts";
import {get} from "@vueuse/core";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import MaterialPurchaseReturnService from "@/application/service/MaterialPurchaseReturnService.ts";
import utils from "@/framework/util/Utils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import MaterialPurchaseReceiptSelect from "@/application/view/support/select/MaterialPurchaseReceiptSelect.vue";

const returnGrid = useDataGrid<MaterialPurchaseReturnDto>();
const returnGridParams = useDataGridParams<MaterialPurchaseReturnQuery>({});
const returnCreator = useDataEditor<MaterialPurchaseReturnDto>();
const returnCreateForm = useTemplateRef<FormInstance>('ReturnCreateForm');

const {id, backToList, openById, onBackToList} = useOpenById();

const queryReturn = async (reset = false) => {
  try {
    reset && returnGridParams.reset();
    returnGrid.startLoading();
    const result = await materialPurchaseReturnApi.query(returnGridParams.query, returnGrid.pagination);
    returnGrid.updatePage(result);
  } finally {
    returnGrid.finishLoading();
  }
};

const canDelete = (row: MaterialPurchaseReturnDto) => {
  return !!row?.id && MaterialPurchaseReturnService.canDelete(row);
};

const canRevoke = (row: MaterialPurchaseReturnDto) => {
  return !!row?.id && MaterialPurchaseReturnService.canRevoke(row);
};

const handleRevokeReturn = async (row: MaterialPurchaseReturnDto) => {
  if (!canRevoke(row)) {
    Notifier.messageWarning('只有已生效的退料单可撤销');
    return;
  }
  await Notifier.messageConfirm('确认撤销该退料单吗？撤销后将回滚库存。');
  try {
    returnGrid.startLoading();
    await materialPurchaseReturnApi.revoke(row.id!);
    Notifier.messageSuccess('退料单已撤销');
    await queryReturn();
  } catch (e) {
    Notifier.messageError((e as Error).message || '撤销失败');
  } finally {
    returnGrid.finishLoading();
  }
};

const handleDeleteReturn = async (row: MaterialPurchaseReturnDto) => {
  if (!canDelete(row)) {
    Notifier.messageWarning('无法删除该退料单');
    return;
  }
  await Notifier.messageConfirm('确认删除该退料单吗？');
  try {
    returnGrid.startLoading();
    await materialPurchaseReturnApi.delete(row.id!);
    Notifier.messageSuccess('退料单已删除');
    await queryReturn();
  } finally {
    returnGrid.finishLoading();
  }
};

const onReceiptChange = () => {
};

const handleCreateReturn = async () => {
  returnCreator.edit({
    returnDate: utils.formatter.date(new Date(), SystemFormats.date),
  });
};

const saveReturn = async () => {
  await get(returnCreateForm)?.validate();
  try {
    const saveData = {...returnCreator.data} as MaterialPurchaseReturnDto;
    returnCreator.startWriting();
    const newReturn = await materialPurchaseReturnApi.save(saveData);
    Notifier.messageSuccess('退料单已创建');
    returnCreator.close();
    handleOpenReturn(newReturn);
  } catch (e) {
    returnCreator.addError(e as Error);
  } finally {
    returnCreator.finishWriting();
  }
};

const handleOpenReturn = (row: MaterialPurchaseReturnDto) => {
  openById(row.id);
};

onBackToList(() => queryReturn());
onMounted(() => queryReturn());
</script>
