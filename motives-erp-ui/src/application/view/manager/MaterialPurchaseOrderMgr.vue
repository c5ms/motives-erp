<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="采购单号">
          <el-input v-model="params.query.no" clearable placeholder="请输入采购单号"/>
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="params.query.styleId" clearable placeholder="请选择款式"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.MaterialPurchaseOrderStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="采购目的">
          <app-dict-select v-model="params.query.purpose" :dictionary="SysDictionary.MaterialPurchaseOrderPurpose" clearable placeholder="全部"/>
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
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="采购单号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpen)"/>
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOrderStatus)"/>
          <el-table-column label="客户" prop="customer.shortName" width="130"/>
          <el-table-column label="款名" prop="style.styleName" width="150"/>
          <el-table-column label="款号" prop="style.styleNo" width="130"/>
          <el-table-column label="物料类型" prop="category" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialCategory)"/>
          <el-table-column label="采购目的" prop="purpose" align="center" width="130" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOrderPurpose)"/>
          <el-table-column label="计划排产工厂" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">{{ row.planFactory?.shortName ?? row.planFactory?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="计划加贸手册" width="140" show-overflow-tooltip>
            <template #default="{ row }">{{ row.planEmlHead?.emlNo ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <comment-link as="button" :order-no="row.no" :title="`采购单评论 - ${row.no}`"/>
              <el-button :disabled="!row.$action?.delete" :icon="Delete" @click="handleDelete(row)"/>
              <el-button :disabled="!row.$action?.revoke" :icon="Close" @click="handleRevoke(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="creator" title="创建备料采购单" width="520px">
    <app-editor-view :editor="creator" @save="saveCreate">
      <el-form ref="createFormRef" :model="creator.data" class="p-4 pr-6" label-width="7em">
        <el-form-item :rules="[{required: true, message: '请选择客户'}]" label="客户" prop="customerId">
          <customer-select-v2
            v-model="creator.data.customerId"
            clearable
            placeholder="请选择客户"
            @select="customer => { creator.data.customer = customer ?? undefined; }"
          />
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请选择款式'}]" label="款式" prop="styleId">
          <style-select-v2
            v-model="creator.data.styleId"
            clearable
            placeholder="请选择款式"
            @select="style => { creator.data.style = style ?? undefined; }"
          />
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请选择物料类型'}]" label="物料类型" prop="category">
          <app-dict-select
            v-model="creator.data.category"
            :dictionary="SysDictionary.MaterialCategory"
            clearable
            placeholder="请选择物料类型"
          />
        </el-form-item>
        <el-form-item :rules="[{required: true, message: '请选择采购目的'}]" label="采购目的" prop="purpose">
          <app-dict-select
            v-model="creator.data.purpose"
            :dictionary="SysDictionary.MaterialPurchaseOrderPurpose"
            clearable
            placeholder="请选择采购目的"
          />
        </el-form-item>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="creator.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-purchase-order-edit v-if="id" :id="id" @deleted="handleDeleted"/>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Close, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGrid from "@/framework/util/useDataGrid";
import useDataGridParams from "@/framework/util/useDataGridParams";
import useDataEditor from "@/framework/util/useDataEditor";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import {useOpenById} from "@/framework/util/useOpenById";
import Notifier from "@/framework/util/Notifier";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto";
import type {MaterialPurchaseOrderQuery} from "@/application/model/query/MaterialPurchaseOrderQuery";
import MaterialPurchaseOrderEdit from "@/application/view/domain/material/MaterialPurchaseOrderEdit.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CommentLink from "@/application/view/support/link/CommentLink.vue";
import {SystemFormats} from "@/application/common/const";
import MaterialPurchaseOrderStatus from "@/application/model/enums/MaterialPurchaseOrderStatus";
import MaterialPurchaseOrderPurpose from "@/application/model/enums/MaterialPurchaseOrderPurpose";

const {id, backToList, openById} = useOpenById();
const grid = useDataGrid<MaterialPurchaseOrderDto>();
const params = useDataGridParams<MaterialPurchaseOrderQuery>({});
const creator = useDataEditor<MaterialPurchaseOrderDto>();
const createFormRef = useTemplateRef<FormInstance>("createFormRef");

const query = async (reset: boolean = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await materialPurchaseOrderApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    status: MaterialPurchaseOrderStatus.DRAFT.name,
    purpose: MaterialPurchaseOrderPurpose.PREPARE_FOR_CUSTOMER.name,
    items: [],
  });
};

const handleOpen = (row: MaterialPurchaseOrderDto) => {
  openById(row.id);
};

const saveCreate = async () => {
  await get(createFormRef)?.validate();
  try {
    creator.startWriting();
    const newOrder = await materialPurchaseOrderApi.save(creator.data);
    Notifier.messageSuccess("备料采购单已创建");
    creator.close();
    openById(newOrder.id);
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

const handleDelete = async (row: MaterialPurchaseOrderDto) => {
  await Notifier.messageConfirm("删除后不可恢复，确定删除？");
  try {
    grid.startLoading();
    await materialPurchaseOrderApi.delete(row.id!);
    Notifier.messageSuccess("已删除");
    await query();
  } finally {
    grid.finishLoading();
  }
};

const handleRevoke = async (row: MaterialPurchaseOrderDto) => {
  await Notifier.messageConfirm("确定撤销该采购单吗？");
  try {
    grid.startLoading();
    await materialPurchaseOrderApi.revoke(row.id!);
    Notifier.messageSuccess("已撤销");
    await query();
  } finally {
    grid.finishLoading();
  }
};

const handleDeleted = async () => {
  backToList();
  await query();
};

onMounted(query);
</script>
