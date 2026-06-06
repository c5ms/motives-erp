<template>
  <app-page-v2 v-show="!id">
    <app-grid-view :grid="grid" pagination show-query-form @query="query">
      <template #form>
        <app-grid-param label="清单编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入清单编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="params.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="params.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.VasBomStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="清单编号" prop="no" width="150" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.VasBomStatus)" />
          <el-table-column label="物料需求" align="center" width="110" :formatter="appGridFormatter.yesOrNo('需重新计算', '已计算', true)" />
          <el-table-column label="计算时间" prop="mrpCalculatedAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" />
          <el-table-column label="款名" prop="style.styleName" width="180" />
          <el-table-column label="订单数" prop="orderCount" align="center" width="80" />
          <el-table-column label="备注" prop="remark" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button-group>
              <el-button :disabled="!VasBomService.canDelete(row)" :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page-v2>

  <app-editor-window :editor="creator" height="400px" title="创建随单物料清单" width="600px">
    <app-editor-view :editor="creator" show-logs @save="save">
      <el-form ref="createForm" :model="creator.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="creator.data.customerId" :disabled="creator.isEdit" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择款式' }]" label="款式" prop="styleId">
            <style-select-v2 v-model="creator.data.styleId" :disabled="creator.isEdit" @select="handleStyleSelect" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="creator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="creator.isLoading" size="default" type="primary" @click="save">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <vas-bom-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import vasBomApi from '@/application/api/vasBomApi.ts';
import type { VasBomDto } from '@/application/model/dto/VasBomDto';
import type { VasBomQuery } from '@/application/model/query/VasBomQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import VasBomEdit from '@/application/view/domain/vas/VasBomEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { get } from '@vueuse/core';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import VasBomService from '@/application/service/VasBomService.ts';
import AppPageV2 from '@/framework/layout/AppPage.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import { onQuickAction } from '@/framework/util/QuickActions.ts';
import { SystemConsts } from '@/application/common/SystemConsts';

const grid = useDataGrid<VasBomDto>();
const params = useDataGridParams<VasBomQuery>();
const creator = useDataEditor<VasBomDto>();

const createForm = useTemplateRef<FormInstance>('createForm');
const { id, backToList, openById, onBackToList } = useOpenById();

// 监听批量订单相关的快速创建请求
onQuickAction(SystemConsts.quick_action_create_vas_bom, data => {
  creator.edit({
    customerId: data.customerId,
    styleId: data.styleId,
  });
});

const query = async (reset: boolean = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await vasBomApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = async () => {
  creator.edit({});
};

const handleStyleSelect = (style: StyleDto | null) => {
  if (!style) {
    creator.data!.style = undefined;
    return;
  }
  creator.data!.style = { ...style };
};

const save = async () => {
  await get(createForm)?.validate();
  try {
    creator.startWriting();
    const newData = await vasBomApi.create(creator.data!);
    Notifier.messageSuccess('随单物料清单已创建');
    creator.close();
    handleOpen(newData);
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

const handleOpen = (data: VasBomDto) => {
  openById(data.id);
};

const handleDelete = async (row: VasBomDto) => {
  await Notifier.messageConfirm('确定删除该随单物料清单吗？');
  try {
    creator.startWriting();
    await vasBomApi.delete(row.id!);
    creator.addWarning('已删除');
    creator.close();
    await query();
  } catch (e) {
    creator.addError(e as Error);
  } finally {
    creator.finishWriting();
  }
};

onBackToList(() => query());
</script>
