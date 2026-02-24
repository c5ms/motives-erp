<template>
  <app-page v-show="!id">
    <app-grid-view :grid="orderGrid" pagination show-query-form @query="queryOrder">

      <template #form>
        <app-grid-param label="盘点单号">
          <el-input v-model.trim="orderGridParams.query.no" clearable placeholder="请输入盘点单号"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.InventoryCollateOrderStatus" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="计划开始日期">
          <el-date-picker v-model="orderGridParams.query.planStartDateFrom" type="date" value-format="YYYY-MM-DD" clearable placeholder="起"/>
        </app-grid-param>
        <app-grid-param label="至">
          <el-date-picker v-model="orderGridParams.query.planStartDateTo" type="date" value-format="YYYY-MM-DD" clearable placeholder="止"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryOrder()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="orderGrid.rows"
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="(selection:InventoryCollateOrderDto)=>current=selection"
        >
          <el-table-column label="ID" prop="id" align="center" width="80"/>
          <el-table-column :formatter="appGridFormatter.link(handleOpen)" label="盘点单号" prop="no" width="160"/>
          <el-table-column label="计划开始" prop="planStartDate" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="计划结束" prop="planEndDate" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="状态" v-slot="{row}" width="120" align="center">
            <app-dict-render :dictionary="SysDictionary.InventoryCollateOrderStatus" :value="row.status"/>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="180" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="修改时间" prop="updateAt" width="180" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="InventoryCollateOrderService.shouldShowCompleted(row)" :icon="CheckOne" type="success" @click="handleCompleted(row)">完成</el-button>
              <el-button :disabled="!InventoryCollateOrderService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="editor" height="420px" title="创建盘点单" width="600px">
    <app-editor-view :editor="editor">
      <el-form ref="createFormRef" :model="editor.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-2 gap-4 p-4">
          <el-form-item :rules="[{required:true,message:'请选择计划开始日期'}]" label="计划开始" prop="planStartDate">
            <el-date-picker v-model="editor.data.planStartDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择计划开始日期" style="width:100%"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择计划结束日期'}]" label="计划结束" prop="planEndDate">
            <el-date-picker v-model="editor.data.planEndDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择计划结束日期" style="width:100%"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="editor.data.remark" :rows="3" clearable maxlength="500" type="textarea" placeholder="请输入备注"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Save" :loading="editor.isLoading" size="default" type="primary" @click="handleSaveCreate">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <inventory-collate-order-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {Add, CheckOne, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import {ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import inventoryCollateOrderApi from "@/application/api/inventoryCollateOrderApi.ts";
import type {InventoryCollateOrderDto} from "@/application/model/dto/InventoryCollateOrderDto";
import type {InventoryCollateOrderQuery} from "@/application/model/query/InventoryCollateOrderQuery";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import InventoryCollateOrderService from "@/application/service/InventoryCollateOrderService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import InventoryCollateOrderEdit from "@/application/view/domain/inventory/InventoryCollateOrderEdit.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import {watch} from "vue";
import {SystemFormats} from "@/application/common/const.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";

const orderGrid = useDataGrid<InventoryCollateOrderDto>();
const orderGridParams = useDataGridParams<InventoryCollateOrderQuery>({});
const current = ref<InventoryCollateOrderDto>();
const {id, openById, backToList} = useOpenById();
const editor = useDataEditor<InventoryCollateOrderDto>();
const createFormRef = useTemplateRef<FormInstance>('createFormRef');

watch(id, (newId, oldId) => {
  if (oldId && !newId) {
    queryOrder();
  }
});

const handleOpen = (row: InventoryCollateOrderDto) => {
  if (row.id) {
    openById(row.id);
  }
};

const queryOrder = async (reset: boolean = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await inventoryCollateOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const handleCreateOrder = () => {
  editor.edit({});
};

const handleSaveCreate = async () => {
  try {
    await get(createFormRef)?.validate();
    editor.startWriting();
    const saved = await inventoryCollateOrderApi.save(editor.data!);
    editor.close();
    await queryOrder();
    openById(saved.id!);
    Notifier.messageSuccess("盘点单创建成功");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('创建盘点单失败:', e);
      Notifier.messageError("创建失败: " + (e as Error).message);
    }
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row: InventoryCollateOrderDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认删除该盘点单吗？');
    orderGrid.startLoading();
    await inventoryCollateOrderApi.delete(row.id);
    Notifier.messageSuccess('删除成功');
    await queryOrder();
  } catch (error: unknown) {
    if ((error as Error).message !== '操作被取消') {
      Notifier.messageError((error as Error).message || '删除失败');
    }
  } finally {
    orderGrid.finishLoading();
  }
};

const handleCompleted = async (row: InventoryCollateOrderDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认完成盘点单吗？完成后将按盘点数量调整库存。');
    orderGrid.startLoading();
    await inventoryCollateOrderApi.completed(row.id);
    Notifier.messageSuccess('盘点单完成成功');
    await queryOrder();
  } catch (error: unknown) {
    if ((error as Error).message !== '操作被取消') {
      Notifier.messageError((error as Error).message || '完成盘点单失败');
    }
  } finally {
    orderGrid.finishLoading();
  }
};

queryOrder();
</script>
