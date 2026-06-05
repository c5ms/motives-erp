<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="编号">
          <el-input v-model="params.query.no" clearable placeholder="编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="params.query.styleId" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.BulkQuotationStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" @click="query(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id">
          <el-table-column label="编号" prop="no" width="130" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="状态" prop="status" width="90" :formatter="appGridFormatter.dict(SysDictionary.BulkQuotationStatus)" />
          <el-table-column label="部门" prop="deptName" width="100" />
          <el-table-column label="客户" prop="customer.shortName" />
          <el-table-column label="款号" prop="style.styleNo" width="110" />
          <el-table-column label="款名" prop="style.styleName" width="150" />
          <el-table-column label="报价轮次" prop="quotationRound" />
          <el-table-column label="款季" prop="season" width="80" />
          <el-table-column label="颜色" prop="color" width="80" />
          <el-table-column label="数量" prop="qty" align="right" width="80" :formatter="appGridFormatter.number()" />
          <el-table-column label="单件报价" prop="unitPrice" align="right" width="100" :formatter="appGridFormatter.money()" />
          <el-table-column label="GP%" prop="gp" align="right" width="80" :formatter="appGridFormatter.number()" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="180">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)" />
              <el-button v-if="BulkQuotationService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)" />
              <el-button v-if="BulkQuotationService.canRevoke(row)" :icon="RefreshLeft" @click="handleRevoke(row)" />
              <el-button :disabled="!BulkQuotationService.canDelete(row)" :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="editor" title="大货报价单" width="900px" height="800px">
      <app-editor-view :editor="editor" show-logs @save="save">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!BulkQuotationService.canEdit(editor.data)" :icon="Check" :loading="editor.isLoading" @click="save">保存</el-button>
            <el-button :disabled="!BulkQuotationService.canSubmit(editor.data)" :icon="CircleCheck" @click="handleSubmit(editor.data)">提交</el-button>
            <el-button :disabled="!BulkQuotationService.canRevoke(editor.data)" :icon="RefreshLeft" @click="handleRevoke(editor.data)">撤销</el-button>
            <el-button :disabled="!BulkQuotationService.canDelete(editor.data)" :icon="Delete" @click="handleDelete(editor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <el-form ref="formRef" :model="editor.data" :disabled="!BulkQuotationService.canEdit(editor.data)" label-width="9em" class="grid grid-cols-2 p-6">
            <el-form-item :rules="[{ required: true, message: '客户必选' }]" label="客户" prop="customerId">
              <customer-select-v2 v-model="editor.data!.customerId" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '款式必填' }]" label="订单款式" prop="styleId">
              <style-select-v2 v-model="editor.data!.styleId" @select="handleStyleSelect" />
            </el-form-item>
            <el-form-item label="款季" prop="season">
              <el-input v-model.trim="editor.data!.season" clearable maxlength="50" />
            </el-form-item>
            <el-form-item label="品名" prop="productName">
              <el-input v-model.trim="editor.data!.productName" clearable maxlength="100" />
            </el-form-item>
            <el-form-item label="颜色" prop="color">
              <el-input v-model.trim="editor.data!.color" clearable maxlength="100" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '数量必填' }]" label="数量" prop="qty">
              <el-input type="number" v-model="editor.data!.qty" :controls="false" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '单件成本必填' }]" label="单件成本" prop="unitCost">
              <el-input type="number" v-model="editor.data!.unitCost" :controls="false" :precision="2" @change="calculateGp" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '单件报价必填' }]" label="单件报价" prop="unitPrice">
              <el-input type="number" v-model="editor.data!.unitPrice" :controls="false" :precision="2" @change="calculateGp" />
            </el-form-item>
            <el-form-item label="GP%" prop="gp">
              <el-input :model-value="editor.data!.gp" disabled />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '币种必填' }]" label="币种" prop="currency">
              <app-dict-select v-model="editor.data!.currency" :dictionary="bizDictionary.Currency" clearable />
            </el-form-item>
            <el-form-item label="返单" prop="isReturn">
              <el-checkbox v-model="editor.data!.isReturn" />
            </el-form-item>
            <el-form-item label="价格条款" prop="incoterms">
              <app-dict-select v-model="editor.data!.incoterms" :dictionary="SysDictionary.Incoterms" clearable />
            </el-form-item>
            <el-form-item label="报价轮次" prop="quotationRound">
              <el-input type="number" v-model="editor.data!.quotationRound" :controls="false" :min="1" />
            </el-form-item>
            <el-form-item label="备注" prop="remark" class="col-span-2">
              <el-input v-model.trim="editor.data!.remark" :rows="3" clearable maxlength="500" type="textarea" />
            </el-form-item>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CircleCheck, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import bulkQuotationApi from '@/application/api/bulkQuotationApi.ts';
import type { BulkQuotationDto } from '@/application/model/dto/BulkQuotationDto';
import type { BulkQuotationQuery } from '@/application/model/query/BulkQuotationQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import BulkQuotationService from '@/application/service/BulkQuotationService.ts';
import BulkQuotationStatus from '@/application/model/enums/BulkQuotationStatus.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import XEUtils from 'xe-utils/ctor';
import type {FactoryDto} from "@/application/model/dto/FactoryDto.ts";
import {useAuthentication} from '@/application/store/AuthStore.ts';

const auth = useAuthentication();
const formRef = useTemplateRef<FormInstance>('formRef');
const editor = useDataEditor<BulkQuotationDto>();
const grid = useDataGrid<BulkQuotationDto>();
const params = useDataGridParams<BulkQuotationQuery>({});

const calculateGp = () => {
  const d = editor.data;
  if (!d?.unitPrice || !d?.unitCost || d.unitPrice <= 0) return;
  d.gp = Number((((d.unitPrice - d.unitCost) / d.unitPrice) * 100).toFixed(2));
};

const handleStyleSelect = (style: StyleDto | null) => {
  if (!style) {
    editor.data!.style = undefined;

    return;
  }
  editor.data!.style = { ...style };
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await bulkQuotationApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => editor.edit({
  status: BulkQuotationStatus.DRAFT.name,
  quotationRound: 1,
  isReturn: false,
  deptCode: auth.deptCode ?? undefined,
});

const handleEdit = async (row: BulkQuotationDto) => {
  editor.open();
  try {
    const detail = await bulkQuotationApi.getById(row.id!);
    editor.edit(detail);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleCopy = async (row: BulkQuotationDto) => {
  try {
    const detail = await bulkQuotationApi.getById(row.id!);
    const cloned = XEUtils.clone(detail, true) as BulkQuotationDto;
    delete cloned.id;
    delete cloned.version;
    delete cloned.no;
    cloned.status = BulkQuotationStatus.DRAFT.name;
    // 复制时使用当前身份（而非原数据身份）
    cloned.deptCode = auth.deptCode ?? undefined;
    editor.edit(cloned);
  } catch (e) {
    editor.addError(e as Error);
  }
};

const save = async () => {
  await formRef.value?.validate();
  try {
    editor.startWriting();
    const res = await bulkQuotationApi.save(editor.data!);
    editor.merge(res);
    editor.addSuccess('已保存');
    await query();
  } catch (e) {
    // 捕获身份不一致错误，提示用户刷新
    if ((e as Error).message?.includes('身份已变更')) {
      Notifier.messageError('您的身份已变更，请刷新页面后重试');
    } else {
      editor.addError(e as Error);
    }
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row: BulkQuotationDto) => {
  await Notifier.messageConfirm('确定删除？');
  try {
    editor.startWriting();
    await bulkQuotationApi.delete(row.id!);
    await query();
    editor.addWarning('已删除');
    editor.close();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    editor.finishWriting();
  }
};

const handleSubmit = async (row: BulkQuotationDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确认提交该报价单吗？');
  try {
    editor.startWriting();
    const res = await bulkQuotationApi.submit(row.id!);
    editor.merge(res);
    Notifier.messageSuccess('报价单提交成功');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    editor.finishWriting();
  }
};

const handleRevoke = async (row: BulkQuotationDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm('确认撤销该报价单吗？');
  try {
    editor.startWriting();
    const res = await bulkQuotationApi.revoke(row.id!);
    editor.merge(res);
    Notifier.messageSuccess('报价单撤销成功');
    await query();
  } catch (e) {
    editor.addError(e as Error);
  } finally {
    editor.finishWriting();
  }
};

onMounted(query);
</script>
