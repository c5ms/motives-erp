<template>
  <app-grid-view v-show="!id" :grid="decGrid" pagination show-query-form @query="queryDec">
    <template #form>
      <app-grid-param label="往来帐户">
        <company-select v-model="decGridQuery.query.companyId" clearable placeholder="全部"/>
      </app-grid-param>
      <app-grid-param label="报关受理编号">
        <el-input v-model.trim="decGridQuery.query.no" clearable placeholder="请输入报关受理编号"/>
      </app-grid-param>
      <app-grid-param label="状态">
        <app-dict-select v-model="decGridQuery.query.status" :dictionary="SysDictionary.CusExpDecStatus" clearable placeholder="全部"/>
      </app-grid-param>
    </template>

    <template #title>
      <el-button :icon="Plus" type="primary" @click="handleCreate()">新建报关受理</el-button>
    </template>

    <template #buttons>
      <el-button :icon="Search" type="primary" @click="queryDec()">查询</el-button>
      <el-button :icon="RefreshLeft" type="primary" @click="queryDec(true)">重置</el-button>
    </template>

    <template #data>
      <el-table :data="decGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
        <el-table-column label="报关受理编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)"/>
        <el-table-column label="发票号" prop="invoiceNos" min-width="140" :formatter="appGridFormatter.array('/')"/>
        <el-table-column label="状态" prop="status" align="center" width="90" :formatter="appGridFormatter.dict(SysDictionary.CusExpDecStatus)"/>
        <el-table-column label="往来帐户" prop="companyVo.name" width="120"/>
        <el-table-column label="总数量" prop="totalQuantity" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
        <el-table-column label="总毛重" prop="totalGrossWeight" width="95" align="right" :formatter="appGridFormatter.number(3)"/>
        <el-table-column label="总净重" prop="totalNetWeight" width="95" align="right" :formatter="appGridFormatter.number(3)"/>
        <el-table-column label="总箱数" prop="totalBoxes" width="85" align="right" :formatter="appGridFormatter.number(0)"/>
        <el-table-column label="总货值" prop="totalValue" width="95" align="right" :formatter="appGridFormatter.number(2)"/>
        <el-table-column label="备注" prop="remark" min-width="120"/>
        <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
        <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="100">
          <el-button :disabled="!CusExpDecService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)">删除</el-button>
        </el-table-column>
      </el-table>
    </template>
  </app-grid-view>

  <app-editor-window :editor="decCreator" height="380px" title="创建报关受理" width="480px">
    <app-editor-view :editor="decCreator" show-logs @save="saveCreate">
      <el-form ref="CreateFormRef" :model="decCreator.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-1 gap-4 p-4 pr-8">
          <el-form-item label="往来帐户" prop="companyId">
            <company-select v-model="decCreator.data.companyId" clearable placeholder="可选"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="decCreator.isLoading" type="primary" @click="saveCreate">保存并进入编辑</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <cus-exp-dec-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import {Check, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import cusExpDecApi from "@/application/api/cusExpDecApi.ts";
import type {CusExpDecDto} from "@/application/model/dto/CusExpDecDto.ts"
import type {CusExpDecQuery} from "@/application/model/query/CusExpDecQuery.ts"
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import CusExpDecService from "@/application/service/CusExpDecService.ts";
import CusExpDecEdit from "@/application/view/domain/customs/CusExpDecEdit.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const decGrid = useDataGrid<CusExpDecDto>();
const decGridQuery = useDataGridParams<CusExpDecQuery>({});
const decCreator = useDataEditor<{ companyId?: number }>();

const CreateFormRef = useTemplateRef<FormInstance>("CreateFormRef");
const {id, backToList, openById, onBackToList} = useOpenById();

const queryDec = async (reset = false) => {
  if (reset) decGridQuery.reset();
  decGrid.startLoading();
  try {
    const result = await cusExpDecApi.query(decGridQuery.query, decGrid.pagination);
    decGrid.updatePage(result);
  } finally {
    decGrid.finishLoading();
  }
};

const handleCreate = () => {
  decCreator.edit({companyId: undefined});
};

const saveCreate = async () => {
  try {
    decCreator.startWriting();
    const created = await cusExpDecApi.create(decCreator.data?.companyId);
    Notifier.messageSuccess("报关受理已创建");
    decCreator.close();
    handleOpen(created);
  } catch (e) {
    decCreator.addError(e as Error);
  } finally {
    decCreator.finishWriting();
  }
};

const handleOpen = (row: CusExpDecDto) => {
  openById(row.id!);
};

const handleDelete = async (row: CusExpDecDto) => {
  await Notifier.messageConfirm("确定要删除该报关受理吗？");
  await cusExpDecApi.delete(row.id!);
  Notifier.messageSuccess("已删除");
  await queryDec();
};

onBackToList(() => queryDec());
</script>
