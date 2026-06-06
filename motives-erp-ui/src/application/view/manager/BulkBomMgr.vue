<template>
  <app-page-v2 v-show="!id">
    <app-grid-view :grid="planGrid" pagination show-query-form @query="queryPlan">
      <template #form>
        <app-grid-param label="清单编号">
          <el-input v-model="planGridQuery.query.no" clearable placeholder="请输入清单编号" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="planGridQuery.query.customerId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="款式">
          <style-select-v2 v-model="planGridQuery.query.styleId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="PO">
          <el-input v-model="planGridQuery.query.po" clearable placeholder="请输入PO" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="planGridQuery.query.status" :dictionary="SysDictionary.BulkBomStatus" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreatePlan()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPlan()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryPlan(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="planGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="清单编号" prop="no" width="130" :formatter="appGridFormatter.link(handleOpenPlan)" />
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.BulkBomStatus)" />
          <el-table-column label="物料需求" align="center" width="110" :formatter="appGridFormatter.yesOrNo('需重新计算', '已计算', true)" />
          <el-table-column label="计算时间" prop="mrpCalculatedAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="客户" prop="customer.shortName" width="100" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="100" />
          <el-table-column label="款名" prop="style.styleName" width="150" />
          <el-table-column label="PO" prop="pos" v-slot="{ row }">
            <div class="flex flex-wrap gap-1">
              <app-tag v-for="no in row.pos" :key="no.po">{{ no.po }}</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="颜色" prop="color" v-slot="{ row }">
            <div class="flex gap-1">
              <app-tag v-for="color in row.colors" :key="color.color">{{ color.color }}</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="采购进度2" v-slot="{ row }" width="100">
            <progress-line :total="row.demandQty ?? 0" :value="row.completedQty ?? 0" />
          </el-table-column>
          <el-table-column label="备注" prop="remark" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopyPlan(row)" />
              <el-button :disabled="!BulkPlanService.canDelete(row)" :icon="Delete" @click="deletePlan(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page-v2>

  <app-editor-window :editor="planCreator" height="500px" title="创建大货用料表" width="600px">
    <app-editor-view :editor="planCreator" show-logs @save="savePlan">
      <el-form ref="PlanCreateForm" :model="planCreator.data" label-width="8em" @submit.prevent>
        <div class="p-4 pr-8">
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="planCreator.data.customerId" :disabled="planCreator.isEdit" placeholder="请选择客户" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择款式' }]" label="订单款式" prop="styleId">
            <style-select-v2 v-model="planCreator.data.styleId" :disabled="planCreator.isEdit" @select="handleStyleSelect" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="planCreator.data.remark" :rows="3" clearable maxlength="500" placeholder="请输入备注信息" type="textarea" />
          </el-form-item>
        </div>
      </el-form>
      <div class="text-center">
        <el-button :icon="Check" :loading="planCreator.isLoading" size="default" type="primary" @click="savePlan">保存</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <bulk-bom-edit v-if="id" :id="id" @deleted="backToList" />
</template>

<script lang="ts" setup>
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Check, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import XEUtils from 'xe-utils/ctor';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import bulkBomApi from '@/application/api/bulkBomApi.ts';
import type { BulkBomDto } from '@/application/model/dto/BulkBomDto';
import type { BulkBomQuery } from '@/application/model/query/BulkBomQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import BulkBomEdit from '@/application/view/domain/bulk/BulkBomEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import { get } from '@vueuse/core';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BulkPlanService from '@/application/service/BulkBomService.ts';
import BulkPlanStatus from '@/application/model/enums/BulkBomStatus.ts';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import AppTag from '@/framework/component/AppTag.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';
import type { StyleDto } from '@/application/model/dto/StyleDto.ts';
import AppPageV2 from '@/framework/layout/AppPage.vue';
import { SystemConsts } from '@/application/common/SystemConsts';
import { onQuickAction } from '@/framework/util/QuickActions.ts';

const planGrid = useDataGrid<BulkBomDto>();
const planGridQuery = useDataGridParams<BulkBomQuery>();
const planCreator = useDataEditor<BulkBomDto>();

const planCreateForm = useTemplateRef<FormInstance>('PlanCreateForm');
const { id, backToList, openById, onBackToList } = useOpenById();

const queryPlan = async (reset: boolean = false) => {
  try {
    reset && planGridQuery.reset();
    planGrid.startLoading();
    const result = await bulkBomApi.query(planGridQuery.query, planGrid.pagination);
    planGrid.updatePage(result);
  } finally {
    planGrid.finishLoading();
  }
};

const deletePlan = async (plan: BulkBomDto) => {
  await Notifier.messageConfirm('请注意，该操作不可逆,您确定要删除该大货用料表么? ');
  try {
    planCreator.startWriting();
    await bulkBomApi.delete(plan.id!);
    planCreator.addWarning('大货用料表已删除');
    planCreator.close();
    await queryPlan();
  } catch (e) {
    planCreator.addError(e as Error);
  } finally {
    planCreator.finishWriting();
  }
};

const handleCreatePlan = async () => {
  planCreator.edit({});
};

const savePlan = async () => {
  await get(planCreateForm)?.validate();
  try {
    const saveData = { ...planCreator.data } as BulkBomDto;
    planCreator.startWriting();
    const newPlan = await bulkBomApi.save(saveData);
    Notifier.messageSuccess('大货用料表已保存');
    planCreator.close();
    handleOpenPlan(newPlan);
  } catch (e) {
    planCreator.addError(e as Error);
  } finally {
    planCreator.finishWriting();
  }
};

const handleOpenPlan = (plan: BulkBomDto) => {
  openById(plan.id);
};

const handleCopyPlan = (plan: BulkBomDto) => {
  try {
    const copy = XEUtils.clone(plan, true) as BulkBomDto;
    delete copy.id;
    delete copy.version;
    copy.status = BulkPlanStatus.DRAFT.name;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    planCreator.edit(copy);
  } catch (e) {
    planCreator.addError(e as Error);
  }
};

const handleStyleSelect = (style: StyleDto | null) => {
  if (!style) {
    planCreator.data!.style = undefined;

    return;
  }
  planCreator.data!.style = { ...style };
};

onQuickAction(SystemConsts.quick_action_create_bulk_bom, data => {
  planCreator.edit({
    customerId: data.customerId,
    styleId: data.styleId,
  });
});

onBackToList(() => queryPlan());
</script>
