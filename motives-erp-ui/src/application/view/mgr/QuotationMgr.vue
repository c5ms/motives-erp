<template>
  <app-page v-show="!id">
    <app-grid-view :grid="quotationGrid" @query="queryQuotation" query-form-label-width="4em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="编号">
          <el-input v-model="quotationGridQuery.query.no" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <el-select v-model="quotationGridQuery.query.customerId" clearable placeholder="全部" filterable>
            <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id"/>
          </el-select>
        </app-grid-params-field>
        <app-grid-params-field label="季节">
          <el-input v-model="quotationGridQuery.query.season" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="quotationGridQuery.query.styleNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select :dictionary="SysDictionary.QuotationStatus" v-model="quotationGridQuery.query.status" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateQuotation()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryQuotation()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryQuotation(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="quotationGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="报价单编号" prop="no" :formatter="appGridFormatter.link(handleOpenQuotation)" width="180" align="center" header-align="center"/>
          <el-table-column label="状态" prop="status" width="100" :formatter="appGridFormatter.dict(SysDictionary.QuotationStatus)" align="center" header-align="center"/>
          <el-table-column label="客户" prop="customerName" width="150" header-align="center"/>
          <el-table-column label="季节" prop="season" width="100" header-align="center"/>
          <el-table-column label="款号" prop="styleNo" width="120" header-align="center"/>
          <el-table-column label="品名" prop="productName" width="150" header-align="center"/>
          <el-table-column label="报价轮数" prop="quotationRound" width="100" align="right" header-align="center"/>
          <el-table-column label="备注" prop="remark" min-width="200" header-align="center"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}" header-align="center">
            <el-button-group>
              <el-button type="primary" :icon="Copy" @click="handleCopyQuotation(row)"/>
              <el-button type="warning" :icon="Delete" @click="deleteQuotation(row)" :disabled="!quotationUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <!-- 报价单创建窗口 -->
  <app-editor-window width="800px" height="450px" :editor="quotationCreator" title="创建报价单">
    <app-editor-view :editor="quotationCreator" @save="saveQuotation" show-logs>
      <el-form ref="quotationCreateForm" :model="quotationCreator.data" @submit.prevent label-width="8em">
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'请选择客户'}]">
            <el-select v-model="quotationCreator.data.customerId" placeholder="请选择客户" filterable :disabled="quotationCreator.isEdit" class="w-full">
              <el-option v-for="c in customers" :key="c.id" :label="c.name" :value="c.id"/>
            </el-select>
          </el-form-item>
          <el-form-item label="部门ID" prop="departmentId" :rules="[{required:true,message:'请输入部门ID'}]">
            <el-input-number v-model="quotationCreator.data.departmentId" :min="1" :controls="false" class="w-full"/>
          </el-form-item>
          <el-form-item label="季节" prop="season">
            <el-input v-model.trim="quotationCreator.data.season" maxlength="50" clearable placeholder="请输入季节"/>
          </el-form-item>
          <el-form-item label="款号" prop="styleNo">
            <el-input v-model.trim="quotationCreator.data.styleNo" maxlength="50" clearable placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item label="品名" prop="productName">
            <el-input v-model.trim="quotationCreator.data.productName" maxlength="100" clearable placeholder="请输入品名"/>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-2">
            <el-input v-model.trim="quotationCreator.data.remark" type="textarea" :rows="3" maxlength="500" clearable placeholder="请输入备注信息"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button type="primary" size="default" :loading="quotationCreator.isLoading" @click="saveQuotation" :icon="Save">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <!-- 报价单编辑页面 -->
  <app-page v-if="!!id" use-scroll animated>
    <quotation-edit :id="id" @deleted="backToList"/>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, ref, useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Add, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import quotationApi from '@/application/api/quotationApi.ts';
import customerApi from '@/application/api/customerApi.ts';
import type {QuotationDto} from '@/application/model/dto/QuotationDto';
import type {QuotationQuery} from '@/application/model/query/QuotationQuery';
import type {CustomerDto} from '@/application/model/dto/CustomerDto';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import QuotationStatus from "@/application/model/enums/QuotationStatus.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import {get} from "@vueuse/core";
import quotationUtils from "@/application/service/QuotationService.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import QuotationEdit from "@/application/view/component/quotation/QuotationEdit.vue";
import XEUtils from "xe-utils/ctor";

const quotationGrid = useDataGrid<QuotationDto>();
const quotationGridQuery = useDataGridParams<QuotationQuery>()
const quotationCreator = useDataEditor<QuotationDto>();
const customers = ref<CustomerDto[]>([])

const quotationCreateForm = useTemplateRef<FormInstance>('quotationCreateForm')
const {id, backToList, openById, onBackToList} = useOpenById()

const loadCustomers = async () => {
  try {
    const result = await customerApi.query({}, {page: 0, size: 1000});
    customers.value = result.items || [];
  } catch (e) {
    console.error('Failed to load customers:', e);
  }
}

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

const deleteQuotation = async (quotation: QuotationDto) => {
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

const handleCopyQuotation = async (quotation: QuotationDto) => {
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
      departmentId: fullQuotation.departmentId,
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
    departmentId: 1,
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

const handleOpenQuotation = (quotation: QuotationDto) => {
  openById(quotation.id)
};

onMounted(() => {
  loadCustomers();
  queryQuotation();
})

onBackToList(() => queryQuotation())
</script>

