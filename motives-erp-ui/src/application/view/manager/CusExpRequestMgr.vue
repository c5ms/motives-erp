<template>
  <app-page v-show="!id">
    <app-grid-view :grid="requestGrid" pagination query-form-label-width="6em" show-query-form @query="queryRequest">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>
      <template #form>
        <app-grid-param label="申请编号">
          <el-input v-model="requestGridParams.query.no" clearable placeholder="申请编号"/>
        </app-grid-param>
        <app-grid-param label="往来帐户">
          <company-select v-model="requestGridParams.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="requestGridParams.query.status" :dictionary="SysDictionary.CusExpRequestStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRequest()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryRequest(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="requestGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="申请编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpenDetail)"/>
          <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.CusExpRequestStatus)"/>
          <el-table-column label="往来帐户" prop="companyVo.name" width="140"/>
          <el-table-column label="币种" prop="currency" width="90" align="center" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
          <el-table-column label="汇率" prop="exchangeRate" width="90" align="right" :formatter="appGridFormatter.number(6)"/>
          <el-table-column label="发票号" prop="invoiceNos" min-width="120" :formatter="appGridFormatter.array('/')"/>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="requestCreator" height="360px" title="新建出口报关申请" width="520px">
    <app-editor-view :editor="requestCreator" show-logs @save="saveNewRequest">
      <el-form ref="CreateFormRef" :model="requestCreator.data" label-width="7em" @submit.prevent>
        <div class="grid grid-cols-2 gap-x-4 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'请选择往来帐户'}]" label="往来帐户" prop="companyId">
            <company-select v-model="requestCreator.data.companyId" placeholder="请选择往来帐户" class="w-full"/>
          </el-form-item>
          <el-form-item label="币种" prop="currency">
            <app-dict-select v-model="requestCreator.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择币种" class="w-full"/>
          </el-form-item>
          <el-form-item label="汇率" prop="exchangeRate">
            <el-input-number v-model="requestCreator.data.exchangeRate" :controls="false" :min="0" :precision="6" placeholder="汇率" class="w-full"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="requestCreator.isWriting" type="primary" @click="saveNewRequest">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <cus-exp-request-edit v-if="!!id" :id="id" @back="backToList()" @deleted="backToList()"/>
</template>

<script lang="ts" setup>
import {onMounted, ref} from "vue";
import {Check, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import cusExpRequestApi from '@/application/api/cusExpRequestApi.ts';
import type {CusExpRequestDto} from '@/application/model/dto/CusExpRequestDto'
import type {CusExpRequestQuery} from '@/application/model/query/CusExpRequestQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/dictionary/BizDictionary.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {SystemFormats} from "@/application/common/const.ts";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import CusExpRequestEdit from "@/application/view/domain/customs/CusExpRequestEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import notifier from "@/framework/util/Notifier.ts";
import {get} from "@vueuse/core";
import type {FormInstance} from "element-plus";

const requestGrid = useDataGrid<CusExpRequestDto>();
const requestGridParams = useDataGridParams<CusExpRequestQuery>({});
const {id, backToList, openById, onBackToList} = useOpenById();
const requestCreator = useDataEditor<CusExpRequestDto>();
const CreateFormRef = ref<FormInstance>();

const queryRequest = async (reset: boolean = false) => {
  try {
    reset && requestGridParams.reset();
    requestGrid.startLoading();
    const result = await cusExpRequestApi.query(requestGridParams.query, requestGrid.page);
    requestGrid.updatePage(result);
  } finally {
    requestGrid.finishLoading();
  }
};

function handleOpenDetail(row: CusExpRequestDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  requestCreator.edit({
    companyId: undefined as unknown as number,
    currency: undefined,
    exchangeRate: undefined,
    goods: [],
  });
}

async function saveNewRequest() {
  await get(CreateFormRef)?.validate();
  try {
    requestCreator.startWriting();
    const saved = await cusExpRequestApi.save({
      companyId: requestCreator.data.companyId!,
      currency: requestCreator.data.currency,
      exchangeRate: requestCreator.data.exchangeRate,
      goods: requestCreator.data.goods ?? [],
    });
    requestCreator.close();
    notifier.messageSuccess('出口报关申请已保存');
    openById(saved.id!);
    await queryRequest();
  } finally {
    requestCreator.finishWriting();
  }
}

onBackToList(() => queryRequest());
onMounted(queryRequest);
</script>
