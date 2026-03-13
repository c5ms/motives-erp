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
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="150">
          <el-table-column label="采购原因" prop="purpose" align="center" width="130" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOrderPurpose)"/>
          <el-table-column label="计划排产工厂" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">{{ row.planFactory?.shortName ?? row.planFactory?.name ?? '-' }}</template>
          </el-table-column>
          <el-table-column label="计划加贸手册" prop="planEmlHead.emlNo" width="140"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.MaterialPurchaseOrderStatus)"/>
          <el-table-column label="创建时间" prop="createAt" width="160"/>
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

  <app-editor-window :editor="editor" height="400px" title="创建物料采购单" width="600px">
    <app-editor-view :editor="editor" @save="save">
      <el-form ref="FormRef" :model="editor.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="editor.data.customerId" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择款式'}]" label="款式" prop="styleId">
            <style-select-v2 v-model="editor.data.styleId" clearable placeholder="请选择款号"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择物料类型'}]" label="物料类型" prop="category">
            <app-dict-select v-model="editor.data.category" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择采购原因'}]" label="采购原因" prop="purpose">
            <app-dict-select v-model="editor.data.purpose" :dictionary="SysDictionary.MaterialPurchaseOrderPurpose" placeholder="请选择采购目的"/>
          </el-form-item>
          <el-form-item label="计划排产工厂" prop="planFactoryId">
            <factory-select-v2 v-model="editor.data.planFactoryId" clearable placeholder="请选择计划排产工厂"/>
          </el-form-item>
          <el-form-item label="计划加贸手册" prop="planEmlHeadId">
            <sas-npts-eml-selector v-model="editor.data.planEmlHeadId" clearable placeholder="请选择计划加贸手册"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="editor.isLoading" size="default" type="primary" @click="save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <material-purchase-order-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {onMounted} from "vue";
import {Close, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import useDataGrid from "@/framework/util/useDataGrid";
import useDataGridParams from "@/framework/util/useDataGridParams";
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
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import CommentLink from "@/application/view/support/link/CommentLink.vue";
import {SystemFormats} from "@/application/common/const";

const {id, backToList, openById} = useOpenById();
const grid = useDataGrid<MaterialPurchaseOrderDto>();
const params = useDataGridParams<MaterialPurchaseOrderQuery>({});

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
  openById(-1);
};

const handleOpen = (row: MaterialPurchaseOrderDto) => {
  openById(row.id);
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

const handleRevoke = async (row: materialPurchaseOrderDto) => {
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

onMounted(query);
</script>
