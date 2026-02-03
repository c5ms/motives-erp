<template>
  <app-page v-show="!id">
    <app-grid-view :grid="quotationGrid" pagination query-form-label-width="4em" show-query-form @query="queryQuotation">
      <template #form>
        <app-grid-params-field label="编号">
          <el-input v-model="quotationGridQuery.query.no" clearable placeholder="请输入编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="quotationGridQuery.query.customerId"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="quotationGridQuery.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="quotationGridQuery.query.status" :dictionary="SysDictionary.BulkQuotationStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateQuotation()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryQuotation()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryQuotation(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="quotationGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="报价单编号" prop="no" width="120" :formatter="appGridFormatter.link(handleOpenQuotation)"/>
          <el-table-column label="状态" prop="status" align="center" header-align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BulkQuotationStatus)"/>
          <el-table-column label="客户" prop="customerName" header-align="center" width="150"/>
          <el-table-column label="款季" prop="season" header-align="center" width="100"/>
          <el-table-column label="款号" prop="styleNo" header-align="center" width="120"/>
          <el-table-column label="品名" prop="productName" header-align="center" width="150"/>
          <el-table-column label="报价轮数" prop="quotationRound" align="right" header-align="center" width="100"/>
          <el-table-column label="备注" prop="remark" header-align="center" min-width="200"/>
          <el-table-column label="创建时间" prop="createAt" header-align="center" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" header-align="center" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" header-align="center" width="120">
            <el-button-group>
              <el-button :icon="Copy" type="primary" @click="handleCopyQuotation(row)"/>
              <el-button :disabled="!quotationUtils.canDelete(row)" :icon="Delete" type="warning" @click="deleteQuotation(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <!-- 报价单创建窗口 -->
  <app-editor-window :editor="quotationCreator" height="450px" title="创建报价单" width="800px">
    <app-editor-view :editor="quotationCreator" show-logs @save="saveQuotation">
      <el-form ref="quotationCreateForm" :model="quotationCreator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="quotationCreator.data.customerId" :disabled="quotationCreator.isEdit"/>
          </el-form-item>
          <el-form-item label="款季" prop="season">
            <el-input v-model.trim="quotationCreator.data.season" clearable maxlength="50" placeholder="请输入款季"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '款号必填'}]" label="款号" prop="styleNo">
            <el-input v-model.trim="quotationCreator.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="品名" prop="productName">
            <el-input v-model.trim="quotationCreator.data.productName" clearable maxlength="100" placeholder="请输入品名"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="quotationCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="quotationCreator.isLoading" size="default" type="primary" @click="saveQuotation">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <!-- 报价单编辑页面 -->
  <bulk-quotation-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import quotationApi from '@/application/api/quotationApi.ts';
import type BulkQuotationDto from '@/application/model/dto/BulkQuotationDto.ts';
import type BulkQuotationQuery from '@/application/model/query/BulkQuotationQuery.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import QuotationStatus from "@/application/model/enums/BulkQuotationStatus.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import quotationUtils from "@/application/service/BulkQuotationService.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import BulkQuotationEdit from "@/application/view/domain/bulk/BulkQuotationEdit.vue";
import XEUtils from "xe-utils/ctor";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import {SystemFormats} from "@/application/common/const.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const quotationGrid = useDataGrid<BulkQuotationDto>();
const quotationGridQuery = useDataGridParams<BulkQuotationQuery>()
const quotationCreator = useDataEditor<BulkQuotationDto>();

const quotationCreateForm = useTemplateRef<FormInstance>('quotationCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const queryQuotation = async (reset: boolean = false) => {
  try {
    reset && quotationGridQuery.reset();
    quotationGrid.startLoading();
    const result = await quotationApi.query(quotationGridQuery.query, quotationGrid.pagination);
    quotationGrid.updatePage(result)
  } finally {
    quotationGrid.finishLoading();
  }
};

const deleteQuotation = async (quotation: BulkQuotationDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆，您确定要删除该报价单吗？')
  try {
    quotationCreator.startWriting();
    await quotationApi.delete(quotation.id!);
    quotationCreator.addWarning("报价单已删除");
    quotationCreator.close();
    await queryQuotation();
  } catch (e) {
    quotationCreator.addError(e as Error);
  } finally {
    quotationCreator.finishWriting();
  }
};

const handleCopyQuotation = async (quotation: BulkQuotationDto) => {
  try {
    // 获取完整的报价单数据（包括报价明细）
    const fullQuotation = await quotationApi.getById(quotation.id!);

    // 复制报价明细，清除id和version
    const copiedItems = (fullQuotation.items || []).map(item => {
      const copied = XEUtils.clone(item, true) as typeof item;
      delete copied.id;
      delete copied.version;
      return copied;
    });

    quotationCreator.edit({
      customerId: fullQuotation.customerId,
      quotationRound: 1,
      season: fullQuotation.season,
      styleNo: fullQuotation.styleNo,
      productName: fullQuotation.productName,
      remark: fullQuotation.remark,
      items: copiedItems,
      status: QuotationStatus.DRAFT.name,
    });
  } catch (e) {
    console.error('复制报价单失败:', e);
    Notifier.messageError('复制报价单失败');
  }
};

const handleCreateQuotation = async () => {
  quotationCreator.edit({
    quotationRound: 1,
    status: QuotationStatus.DRAFT.name,
  })
};

const saveQuotation = async () => {
  await get(quotationCreateForm)?.validate();
  try {
    quotationCreator.startWriting();
    const newQuotation = await quotationApi.save(quotationCreator.data);
    Notifier.messageSuccess("报价单已创建")
    quotationCreator.close();
    handleOpenQuotation(newQuotation);
  } catch (e) {
    quotationCreator.addError(e as Error);
  } finally {
    quotationCreator.finishWriting();
  }
};

const handleOpenQuotation = (quotation: BulkQuotationDto) => {
  openById(quotation.id)
};

onMounted(() => {
  queryQuotation();
})

onBackToList(() => queryQuotation())
</script>

