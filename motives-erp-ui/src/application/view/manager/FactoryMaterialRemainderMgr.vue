<template>
  <app-page v-show="!id">
    <app-grid-view :grid="remainGrid" pagination query-form-label-width="6em" show-query-form @query="queryRemain">

      <template #form>
        <app-grid-params-field label="工厂">
          <factory-select-v2 v-model="remainGridParams.query.factoryId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="remainGridParams.query.customerId" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model.trim="remainGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="remainGridParams.query.status" :dictionary="SysDictionary.FactoryMaterialRemainStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryRemain()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryRemain(true)">重置</el-button>
        <el-button :icon="Add" type="primary" @click="openCreator">新建</el-button>
      </template>

      <template #data>
        <el-table :data="remainGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="70"/>
          <el-table-column :formatter="appGridFormatter.link(handleOpenRemain)" label="款号" prop="styleNo" width="160"/>
          <el-table-column label="工厂" prop="factory.shortName" width="160"/>
          <el-table-column label="客户" prop="customer.shortName" width="160"/>
          <el-table-column label="备注" prop="remark" min-width="200"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.FactoryMaterialRemainStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="创建时间" prop="createAt" width="160"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.datetime)" label="更新时间" prop="updateAt" width="160"/>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="remainCreator" height="420px" title="创建生产核料单" width="600px">
    <app-editor-view :editor="remainCreator" show-logs>
      <el-form ref="remainCreatorFormRef" :model="remainCreator.data" label-width="8em" @submit.prevent>
        <div class="grid grid-cols-2 p-4 pr-8">
          <el-form-item :rules="[{required:true,message:'请选择工厂'}]" label="工厂" prop="factoryId">
            <factory-select-v2 v-model="remainCreator.data.factoryId" placeholder="请选择工厂"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请选择客户'}]" label="客户" prop="customerId">
            <customer-select-v2 v-model="remainCreator.data.customerId" placeholder="请选择客户"/>
          </el-form-item>
          <el-form-item :rules="[{required:true,message:'请输入款号'}]" class="col-span-2" label="款号" prop="styleNo">
            <el-input v-model.trim="remainCreator.data.styleNo" clearable maxlength="50" placeholder="请输入款号"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="remainCreator.data.remark" :rows="3" clearable maxlength="200" placeholder="请输入备注" type="textarea"/>
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center pb-4">
        <el-button :icon="Save" :loading="remainCreator.isLoading" type="primary" @click="saveRemain">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <factory-material-remain-edit v-if="id" :id="id" @back="handleBackFromEdit" @saved="queryRemain" @deleted="handleBackFromEdit"/>
</template>

<script lang="ts" setup>
import {onMounted, ref} from "vue";
import {Add, Save, Search, Undo} from "@icon-park/vue-next";
import factoryMaterialRemainApi from '@/application/api/factoryMaterialRemainApi.ts';
import type FactoryMaterialRemainDto from '@/application/model/dto/FactoryMaterialRemainDto.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppPage from "@/framework/component/AppPage.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import {SystemFormats} from "@/application/common/const.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import Notifier from "@/framework/util/Notifier.ts";
import type FactoryMaterialRemainQuery from "@/application/model/query/FactoryMaterialRemainQuery.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import FactoryMaterialRemainEdit from "@/application/view/domain/production/FactoryMaterialRemainEdit.vue";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import type {FormInstance} from "element-plus";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const remainGrid = useDataGrid<FactoryMaterialRemainDto>();
const remainGridParams = useDataGridParams<FactoryMaterialRemainQuery>({})
const remainCreator = useDataEditor<FactoryMaterialRemainDto>();
const {id, openById, backToList} = useOpenById();
const remainCreatorFormRef = ref<FormInstance>();

const queryRemain = async (reset: boolean = false) => {
  try {
    reset && remainGridParams.reset();
    remainGrid.startLoading();
    const result = await factoryMaterialRemainApi.query(remainGridParams.query, remainGrid.page);
    remainGrid.updatePage(result);
  } finally {
    remainGrid.finishLoading();
  }
};

const openCreator = () => {
  remainCreator.edit({remark: ''} as FactoryMaterialRemainDto)
}

const saveRemain = async () => {
  try {
    const ok = await remainCreatorFormRef.value?.validate().catch(() => false)
    if (!ok) {
      return
    }
    remainCreator.startWriting();
    const created = await factoryMaterialRemainApi.create(remainCreator.data);
    remainCreator.close();
    await queryRemain();
    Notifier.messageSuccess('创建成功');
    openById(created.id!);
  } catch (e) {
    Notifier.messageError((e as Error).message || '创建失败');
  } finally {
    remainCreator.finishWriting();
  }
}

const handleOpenRemain = (row: FactoryMaterialRemainDto) => {
  if (!row.id) {
    return;
  }
  openById(row.id);
}

const handleBackFromEdit = async () => {
  backToList()
  await queryRemain()
}

onMounted(() => queryRemain())
</script>
