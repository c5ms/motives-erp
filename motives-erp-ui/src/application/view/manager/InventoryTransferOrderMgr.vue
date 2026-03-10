<template>
  <app-page v-show="!id">
    <app-grid-view :grid="transferGrid" pagination show-query-form @query="queryTransfer">

      <template #form>
        <app-grid-param label="调拨单号">
          <el-input v-model.trim="transferGridParams.query.no" clearable placeholder="请输入调拨单号"/>
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="transferGridParams.query.styleId" clearable placeholder="请选择款式"/>
        </app-grid-param>
        <app-grid-param label="业务类型">
          <app-dict-select v-model="transferGridParams.query.type" :dictionary="SysDictionary.InventoryTransferOrderType" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="调出工厂">
          <factory-select-v2 v-model="transferGridParams.query.sourceFactoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="调入工厂">
          <factory-select-v2 v-model="transferGridParams.query.targetFactoryId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="transferGridParams.query.status" :dictionary="SysDictionary.InventoryTransferOrderStatus" clearable placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateTransfer">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryTransfer()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryTransfer(true)">重置</el-button>
      </template>

      <template #data>
        <el-table
          :data="transferGrid.rows"
          height="100%"
          highlight-current-row
          row-key="id"
          @current-change="(selection:InventoryTransferOrderDto)=>current=selection"
        >
          <el-table-column label="ID" prop="id" align="center" width="60"/>
          <el-table-column :formatter="appGridFormatter.link(handleOpen)" label="调拨单号" prop="no" width="140"/>
          <el-table-column label="款名" prop="style.styleName" width="150"/>
          <el-table-column label="款号" prop="style.styleNo" width="130" show-overflow-tooltip/>
          <el-table-column label="业务类型" v-slot="{row}" width="130" align="center">
            <app-dict-render :dictionary="SysDictionary.InventoryTransferOrderType" :value="row.type"/>
          </el-table-column>
          <el-table-column label="调出位置" v-slot="{row}" min-width="150">
            <div v-if="row.sourceFactory">
              <factory-cell :factory="row.sourceFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="调入位置" v-slot="{row}" min-width="150">
            <div v-if="row.targetFactory">
              <factory-cell :factory="row.targetFactory" show-biz-type border/>
            </div>
            <span v-else class="text-gray-400">-</span>
          </el-table-column>
          <el-table-column label="状态" v-slot="{row}" width="100" align="center">
            <app-dict-render :dictionary="SysDictionary.InventoryTransferOrderStatus" :value="row.status"/>
          </el-table-column>
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="备注" prop="remark" show-overflow-tooltip class-name="rich-cell"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="InventoryTransferOrderService.shouldShowCompleted(row)" :icon="CircleCheck" type="success" @click="handleCompleted(row)">完成</el-button>
              <el-button :disabled="!InventoryTransferOrderService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="editor" height="500px" title="创建调拨单" width="700px">
    <app-editor-view :editor="editor">
      <el-form ref="createFormRef" :model="editor.data" label-width="6em" @submit.prevent>
        <div class="grid grid-cols-2 gap-4 p-4">
          <el-form-item :rules="[{required:true,message:'请选择业务类型'}]" label="业务类型" prop="type">
            <app-dict-select v-model="editor.data.type" :dictionary="SysDictionary.InventoryTransferOrderType" placeholder="请选择业务类型"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'款号不能为空'}]" label="款号" prop="styleId">
            <style-select-v2 v-model.trim="editor.data.styleId" clearable placeholder="请选择款号"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择调出位置'}]" label="调出位置" prop="sourceLocationType">
            <app-dict-select v-model="editor.data.sourceLocationType" :dictionary="SysDictionary.InventoryLocationType" placeholder="请选择调出位置"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择调出工厂'}]" label="调出工厂" prop="sourceFactoryId">
            <factory-select-v2 v-model="editor.data.sourceFactoryId" placeholder="请选择调出工厂"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择调入工厂'}]" label="调入工厂" prop="targetFactoryId">
            <factory-select-v2 v-model="editor.data.targetFactoryId" placeholder="请选择调入工厂"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="editor.data.remark" :rows="3" clearable maxlength="500" type="textarea" placeholder="请输入备注"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="editor.isLoading" size="default" type="primary" @click="handleSaveCreate">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <inventory-transfer-order-edit v-if="id" :id="id" @deleted="backToList"/>
</template>

<script lang="ts" setup>
import {Check, CircleCheck, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import {ref, useTemplateRef, watch} from "vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import FactoryCell from "@/application/view/support/cell/FactoryCell.vue";
import inventoryTransferOrderApi from "@/application/api/inventoryTransferOrderApi.ts";
import type {InventoryTransferOrderDto} from "@/application/model/dto/InventoryTransferOrderDto";
import type {InventoryTransferOrderQuery} from "@/application/model/query/InventoryTransferOrderQuery";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import InventoryTransferOrderService from "@/application/service/InventoryTransferOrderService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import InventoryTransferOrderEdit from "@/application/view/domain/inventory/InventoryTransferOrderEdit.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import {onQuickAction} from "@/framework/util/QuickActions.ts";
import InventoryLocationType from "@/application/model/enums/InventoryLocationType.ts";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";

const transferGrid = useDataGrid<InventoryTransferOrderDto>();
const transferGridParams = useDataGridParams<InventoryTransferOrderQuery>({});
const current = ref<InventoryTransferOrderDto>();
const {id, openById, backToList} = useOpenById();
const editor = useDataEditor<InventoryTransferOrderDto>();
const createFormRef = useTemplateRef<FormInstance>('createFormRef');

// 监听 id 变化，当从编辑页面返回列表时刷新数据
watch(id, (newId, oldId) => {
  // 当 id 从有值变为 undefined 时（返回列表），刷新数据
  if (oldId && !newId) {
    queryTransfer();
  }
});

const handleOpen = (row: InventoryTransferOrderDto) => {
  if (row.id) {
    openById(row.id);
  }
};


const queryTransfer = async (reset: boolean = false) => {
  try {
    reset && transferGridParams.reset();
    transferGrid.startLoading();
    const result = await inventoryTransferOrderApi.query(transferGridParams.query, transferGrid.pagination);
    transferGrid.updatePage(result);
  } finally {
    transferGrid.finishLoading();
  }
};

const handleCreateTransfer = async () => {
  editor.edit({
    sourceLocationType: InventoryLocationType.FACTORY.name
  });
};

const handleSaveCreate = async () => {
  try {
    await get(createFormRef)?.validate();
    editor.startWriting();
    // 构建位置信息
    const dataToSave = {
      ...editor.data
    };
    const saved = await inventoryTransferOrderApi.save(dataToSave);
    editor.close();
    // 刷新列表数据
    await queryTransfer();
    // 跳转到编辑页面
    openById(saved.id);
    Notifier.messageSuccess("调拨单创建成功");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('创建调拨单失败:', e);
      Notifier.messageError("创建失败: " + (e as Error).message);
    }
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row: InventoryTransferOrderDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认删除该调拨单吗？');
    transferGrid.startLoading();
    await inventoryTransferOrderApi.delete(row.id);
    Notifier.messageSuccess('删除成功');
    await queryTransfer();
  } catch (error: any) {
    if (error.message !== '操作被取消') {
      Notifier.messageError(error.message || '删除失败');
    }
  } finally {
    transferGrid.finishLoading();
  }
};

const handleCompleted = async (row: InventoryTransferOrderDto) => {
  if (!row.id) {
    return;
  }
  try {
    await Notifier.messageConfirm('确认完成调拨单吗？');
    transferGrid.startLoading();
    await inventoryTransferOrderApi.completed(row.id);
    Notifier.messageSuccess('调拨单完成成功');
    await queryTransfer();
  } catch (error: any) {
    if (error.message !== '操作被取消') {
      Notifier.messageError(error.message || '完成调拨单失败');
    }
  } finally {
    transferGrid.finishLoading();
  }
};

// 监听 QuickAction，
onQuickAction(SystemDefaults.QUICK_ACTION_CREATE_INVENTORY_TRANSFER_ORDER, async (transferData: any) => {
  const editData: any = {
    sourceLocationType: InventoryLocationType.FACTORY.name,
    sourceFactoryId: transferData.sourceFactoryId,
    targetFactoryId: transferData.targetFactoryId
  };
  editor.edit(editData);
});

queryTransfer();
</script>
