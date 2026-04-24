<template>
  <app-page>
    <app-grid-view :grid="warehouseGrid" pagination query-form-label-width="5em" show-query-form @query="queryWarehouse">
      <template #form>
        <app-grid-param label="名称">
          <el-input v-model="warehouseGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="简称">
          <el-input v-model="warehouseGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="类型">
          <app-dict-select v-model="warehouseGridParams.query.type" :dictionary="SysDictionary.WarehouseType" placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="工厂">
          <factory-select-v2 v-model="warehouseGridParams.query.factoryId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="货代">
          <forwarder-select-v2 v-model="warehouseGridParams.query.forwarderId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="warehouseGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateWarehouse()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryWarehouse()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryWarehouse(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="warehouseGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditWarehouse)" />
          <el-table-column label="简称" prop="shortName" width="120" />
          <el-table-column label="类型" prop="type" width="100" :formatter="appGridFormatter.dict(SysDictionary.WarehouseType)" />
          <el-table-column label="工厂" prop="factory.shortName" min-width="120" />
          <el-table-column label="货代" prop="forwarder.shortName" min-width="120" />
          <el-table-column label="地址" prop="address" min-width="180" show-overflow-tooltip />
          <el-table-column label="联系人" prop="contactName" width="100" />
          <el-table-column label="电话" prop="contactPhone" width="120" />
          <el-table-column label="备注" prop="remark" min-width="150" show-overflow-tooltip />
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="WarehouseService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)" />
              <el-button v-if="WarehouseService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)" />
              <el-button v-if="WarehouseService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)" />
              <el-button :icon="CopyDocument" @click="handleCopyWarehouse(row)" />
              <el-button :disabled="!WarehouseService.canDelete(row)" :icon="Delete" @click="deleteWarehouse(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="warehouseEditor" height="700px" title="仓库管理" width="900px">
      <app-editor-view :editor="warehouseEditor" show-logs @save="saveWarehouse">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!WarehouseService.canEdit(warehouseEditor.data)" :icon="Check" :loading="warehouseEditor.isLoading" @click="saveWarehouse">保存</el-button>
            <el-button :disabled="!WarehouseService.canSubmit(warehouseEditor.data)" :icon="CircleCheck" :loading="warehouseEditor.isLoading" @click="handleSubmit(warehouseEditor.data)">提交</el-button>
            <el-button :disabled="!WarehouseService.canEnable(warehouseEditor.data)" :icon="CircleCheck" :loading="warehouseEditor.isLoading" @click="handleEnable(warehouseEditor.data)">启用</el-button>
            <el-button :disabled="!WarehouseService.canDisable(warehouseEditor.data)" :icon="CircleClose" :loading="warehouseEditor.isLoading" @click="handleDisable(warehouseEditor.data)">停用</el-button>
            <el-button :disabled="!WarehouseService.canDelete(warehouseEditor.data)" :icon="Delete" :loading="warehouseEditor.isLoading" @click="deleteWarehouse(warehouseEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="warehouseForm" :model="warehouseEditor.data" label-width="10em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '仓库名称必填' }]" label="名称" prop="name">
                    <el-input v-model.trim="warehouseEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="英文名称" prop="nameEn">
                    <el-input v-model.trim="warehouseEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '仓库简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="warehouseEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '仓库类型必选' }]" label="类型" prop="type">
                    <app-dict-select v-model="warehouseEditor.data.type" :dictionary="SysDictionary.WarehouseType" placeholder="请选择" />
                  </el-form-item>
                </div>
                <div v-if="warehouseEditor.data.type === 'FACTORY'" class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '请选择关联工厂' }]" label="关联工厂" prop="factoryId">
                    <factory-select-v2 v-model="warehouseEditor.data.factoryId" clearable placeholder="请选择工厂" />
                  </el-form-item>
                </div>
                <div v-if="warehouseEditor.data.type === 'FORWARDER'" class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '请选择关联货代' }]" label="关联货代" prop="forwarderId">
                    <forwarder-select-v2 v-model="warehouseEditor.data.forwarderId" clearable placeholder="请选择货代" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="warehouseEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="warehouseEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <div class="grid grid-cols-2">
                  <el-form-item label="联系人" prop="contactName">
                    <el-input v-model.trim="warehouseEditor.data.contactName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model.trim="warehouseEditor.data.contactPhone" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="warehouseEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef, watch } from 'vue';
import { Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import warehouseApi from '@/application/api/warehouseApi.ts';
import type { WarehouseDto } from '@/application/model/dto/WarehouseDto';
import type { WarehouseQuery } from '@/application/model/query/WarehouseQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import WarehouseService from '@/application/service/WarehouseService.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue';

const warehouseForm = useTemplateRef<FormInstance>('warehouseForm');
const warehouseEditor = useDataEditor<WarehouseDto>();

watch(
  () => warehouseEditor.data.type,
  newType => {
    if (newType !== 'FACTORY') warehouseEditor.data.factoryId = undefined;
    if (newType !== 'FORWARDER') warehouseEditor.data.forwarderId = undefined;
  },
);
const warehouseGrid = useDataGrid<WarehouseDto>();
const warehouseGridParams = useDataGridParams<WarehouseQuery>({});

const queryWarehouse = async (reset: boolean = false) => {
  try {
    reset && warehouseGridParams.reset();
    warehouseGrid.startLoading();
    const result = await warehouseApi.query(warehouseGridParams.query, warehouseGrid.pagination);
    warehouseGrid.updatePage(result);
  } finally {
    warehouseGrid.finishLoading();
  }
};

const deleteWarehouse = async (warehouse: WarehouseDto) => {
  await Notifier.messageConfirm('您确定要删除该仓库吗？');
  try {
    warehouseEditor.startWriting();
    await warehouseApi.delete(warehouse.id!);
    await queryWarehouse();
    warehouseEditor.addWarning('仓库已删除');
    warehouseEditor.close();
  } catch (e) {
    warehouseEditor.addError(e as Error);
  } finally {
    warehouseEditor.finishWriting();
  }
};

const handleCreateWarehouse = async () => {
  warehouseEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditWarehouse = async (warehouse: WarehouseDto) => {
  warehouseEditor.open();
  try {
    const detail = await warehouseApi.getById(warehouse.id!);
    warehouseEditor.edit(detail);
  } catch (e) {
    warehouseEditor.addError(e as Error);
    warehouseEditor.close();
  }
};

const handleDisable = async (warehouse: WarehouseDto) => {
  if (!warehouse?.id) return;
  await Notifier.messageConfirm('您确定要停用该仓库吗？');
  try {
    warehouseEditor.startWriting();
    const resp = await warehouseApi.disable(warehouse.id!);
    warehouseEditor.addSuccess('已停用');
    warehouseEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await queryWarehouse();
  } finally {
    warehouseEditor.finishWriting();
  }
};

const handleSubmit = async (warehouse: WarehouseDto) => {
  if (!warehouse?.id) return;
  await Notifier.messageConfirm('您确定要提交该仓库吗？');
  try {
    warehouseEditor.startWriting();
    const resp = await warehouseApi.submit(warehouse.id!);
    warehouseEditor.addSuccess('已提交');
    warehouseEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryWarehouse();
  } catch (e) {
    warehouseEditor.addError(e as Error);
  } finally {
    warehouseEditor.finishWriting();
  }
};

const handleEnable = async (warehouse: WarehouseDto) => {
  if (!warehouse?.id) return;
  await Notifier.messageConfirm('您确定要启用该仓库吗？');
  try {
    warehouseEditor.startWriting();
    const resp = await warehouseApi.enable(warehouse.id!);
    warehouseEditor.addSuccess('已启用');
    warehouseEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryWarehouse();
  } finally {
    warehouseEditor.finishWriting();
  }
};

const handleCopyWarehouse = async (warehouse: WarehouseDto) => {
  try {
    const cloned = XEUtils.clone(warehouse, true) as WarehouseDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    cloned.factoryId = undefined;
    cloned.forwarderId = undefined;
    cloned.factory = undefined;
    cloned.forwarder = undefined;
    warehouseEditor.edit(cloned);
  } catch (e) {
    warehouseEditor.addError(e as Error);
  }
};

const saveWarehouse = async () => {
  await warehouseForm.value?.validate();
  if (!warehouseEditor.data.id && !warehouseEditor.data.status) {
    warehouseEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    warehouseEditor.startWriting();
    const response = await warehouseApi.save(warehouseEditor.data);
    warehouseEditor.merge(response);
    warehouseEditor.addSuccess('仓库已保存');
    await queryWarehouse();
  } catch (e) {
    warehouseEditor.addError(e as Error);
  } finally {
    warehouseEditor.finishWriting();
  }
};

onMounted(queryWarehouse);
</script>
