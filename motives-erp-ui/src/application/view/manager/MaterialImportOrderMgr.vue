<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="进口单号">
          <el-input v-model="params.query.no" clearable placeholder="进口单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.MaterialImportOrderStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="货物类型">
          <app-dict-select v-model="params.query.goodType" :dictionary="SysDictionary.GoodType" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
        <el-button :icon="Plus" type="success" @click="handleCreate">新建进口单</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="进口单号" prop="no" width="140" fixed="left" :formatter="appGridFormatter.link(handleOpenDetail)" />
          <el-table-column label="状态" prop="status" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialImportOrderStatus)" />
          <el-table-column label="货物类型" prop="goodType" width="85" align="center" :formatter="appGridFormatter.dict(SysDictionary.GoodType)" />
          <el-table-column label="往来账户" prop="companyVo.shortName" width="120" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="供应商" prop="supplierVo.shortName" width="120" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="币种" prop="currency" width="80" align="center" />
          <el-table-column label="物料明细数" prop="materialCount" width="85" align="right" :formatter="appGridFormatter.onEmpty('-')" />
          <el-table-column label="总数量" prop="totalImportQty" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="总货值" prop="totalAmount" width="110" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_date)" />
          <el-table-column label="备注" prop="remark" min-width="90" show-overflow-tooltip />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <material-import-order-edit v-if="!!id" :id="id" @deleted="backToList()" />

  <app-editor-window :editor="importOrderCreator"   title="新建进口单"   width="500px"  height="400px"  destroy-on-close  >
    <app-editor-view :editor="importOrderCreator" @save="saveImportOrder">
      <el-form  ref="createForm"  :model="importOrderCreator.data" label-width="8em" class="pr-12 pt-6"  @submit.prevent  >
        <el-form-item label="往来账户" required>
          <company-select  v-model="importOrderCreator.data.companyId"  placeholder="请选择往来账户（必填）" />
          <div class="text-xs text-red-500 mt-1">* 往来账户为必填项，创建后不可修改</div>
        </el-form-item>

        <el-form-item label="供应商" required>
          <supplier-select-v2
            v-model="importOrderCreator.data.supplierId"
            placeholder="请选择供应商（必填）"
          />
          <div class="text-xs text-red-500 mt-1">* 供应商为必填项，创建后不可修改</div>
        </el-form-item>

        <el-form-item label="币种" required>
          <el-select
            v-model="importOrderCreator.data.currency"
            placeholder="请选择币种（必填）"
          >
            <el-option label="USD（美元）" value="USD" />
            <el-option label="EUR（欧元）" value="EUR" />
            <el-option label="GBP（英镑）" value="GBP" />
            <el-option label="JPY（日元）" value="JPY" />
            <el-option label="CNY（人民币）" value="CNY" />
          </el-select>
          <div class="text-xs text-red-500 mt-1">* 币种为必填项，创建后不可修改</div>
        </el-form-item>

        <el-form-item label="货物类型">
          <app-tag type="primary" size="small">物料</app-tag>
          <div class="text-xs text-gray-500 mt-1">进口单仅支持物料类型</div>
        </el-form-item>

        <el-form-item label="备注">
          <el-input
            v-model.trim="importOrderCreator.data.remark"
            maxlength="200"
            placeholder="备注信息（可选）"
            show-word-limit
          />
        </el-form-item>

        <div class="flex justify-end gap-2 mt-4">
          <el-button @click="importOrderCreator.close()">取消</el-button>
          <el-button
            :disabled="!importOrderCreator.data.companyId || !importOrderCreator.data.supplierId || !importOrderCreator.data.currency"
            :loading="importOrderCreator.isLoading"
            :icon="Check"
            type="primary"
            @click="saveImportOrder"
          >
            创建
          </el-button>
        </div>
      </el-form>
    </app-editor-view>
  </app-editor-window>
</template>

<script lang="ts" setup>
import { onMounted } from 'vue';
import { Check, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import materialImportOrderApi from '@/application/api/materialImportOrderApi.ts';
import type { MaterialImportOrderDto } from '@/application/model/dto/MaterialImportOrderDto';
import type { MaterialImportOrderQuery } from '@/application/model/query/MaterialImportOrderQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import MaterialImportOrderEdit from '@/application/view/domain/delivery/MaterialImportOrderEdit.vue';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import notifier from '@/framework/util/Notifier.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppTag from '@/framework/component/AppTag.vue';

const grid = useDataGrid<MaterialImportOrderDto>();
const params = useDataGridParams<MaterialImportOrderQuery>({});
const { id, backToList, openById, onBackToList } = useOpenById();
const importOrderCreator = useDataEditor<MaterialImportOrderDto>();

const query = async (reset: boolean = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await materialImportOrderApi.query(params.query, grid.page);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

function handleOpenDetail(row: MaterialImportOrderDto) {
  if (row?.id) openById(row.id);
}

function handleCreate() {
  importOrderCreator.edit({ goodType: 'MATERIAL' });
}

async function saveImportOrder() {
  try {
    importOrderCreator.startWriting();
    const result = await materialImportOrderApi.create(importOrderCreator.data);
    importOrderCreator.close();
    notifier.messageSuccess('创建成功');
    if (result?.id) openById(result.id);
  } catch (e) {
    importOrderCreator.addError(e as Error);
  } finally {
    importOrderCreator.finishWriting();
  }
}

onBackToList(() => query());
onMounted(query);
</script>
