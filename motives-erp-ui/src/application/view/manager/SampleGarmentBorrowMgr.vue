<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="5em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="单号">
          <el-input v-model.trim="params.query.noKeyword" clearable placeholder="请输入单号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.SampleGarmentBorrowStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="借样对象">
          <app-dict-select v-model="params.query.borrowTarget" :dictionary="SysDictionary.SampleGarmentBorrowTarget" clearable placeholder="全部" />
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
          <el-table-column label="单号" width="150">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleOpen(row)">{{ row.no }}</el-button>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="借样对象" width="100" align="center">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.SampleGarmentBorrowTarget" :value="row.borrowTarget" />
            </template>
          </el-table-column>
          <el-table-column label="借用人" width="120">
            <template #default="{ row }">
              {{ row.borrower || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="仓库" width="150">
            <template #default="{ row }">
              {{ row.warehouse?.shortName || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="借出数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.borrowQty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="归还数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.returnedQty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="丢失数量" width="100" align="right">
            <template #default="{ row }">
              {{ row.lostQty || 0 }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" align="center" fixed="right">
            <template #default="{ row }">
              <el-button-group>
                <el-button :disabled="!SampleGarmentBorrowService.canDelete(row)" :icon="Delete" type="danger" link @click="handleDelete(row)">删除</el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="creator" title="创建样衣借出单" width="600px">
      <app-editor-view :editor="creator" show-logs @save="save">
        <el-form ref="formRef" :model="creator.data" label-width="8em" @submit.prevent>
          <div class="grid grid-cols-1 pt-4 pr-8">
            <el-form-item :rules="[{ required: true, message: '请选择仓库' }]" label="仓库" prop="warehouseId">
              <warehouse-select-v2 v-model="creator.data.warehouseId" @select="handleWarehouseSelect" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择借样对象' }]" label="借样对象" prop="borrowTarget">
              <app-dict-select v-model="creator.data.borrowTarget" :dictionary="SysDictionary.SampleGarmentBorrowTarget" placeholder="请选择借样对象" @change="handleBorrowTargetChange" />
            </el-form-item>
            <el-form-item v-if="creator.data.borrowTarget === 'CUSTOMER'" :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
              <customer-select-v2 v-model="creator.data.customerId" @select="handleCustomerSelect" />
            </el-form-item>
            <el-form-item v-if="creator.data.borrowTarget === 'FACTORY'" :rules="[{ required: true, message: '请选择工厂' }]" label="工厂" prop="factoryId">
              <factory-select-v2 v-model="creator.data.factoryId" @select="handleFactorySelect" />
            </el-form-item>
            <el-form-item v-if="creator.data.borrowTarget === 'SUPPLIER'" :rules="[{ required: true, message: '请选择供应商' }]" label="供应商" prop="supplierId">
              <supplier-select-v2 v-model="creator.data.supplierId" @select="handleSupplierSelect" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请输入借用人' }]" label="借用人" prop="borrower">
              <el-input v-model.trim="creator.data.borrower" clearable maxlength="100" placeholder="请输入借用人" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请输入借样原因' }]" label="借样原因" prop="reason">
              <el-input v-model.trim="creator.data.reason" clearable maxlength="500" placeholder="请输入借样原因" />
            </el-form-item>
            <el-form-item :rules="[{ required: true, message: '请选择归还期限' }]" label="归还期限" prop="returnDueDate">
              <el-date-picker v-model="creator.data.returnDueDate" placeholder="请选择归还期限" type="date" value-format="YYYY-MM-DD" />
            </el-form-item>
          </div>
        </el-form>

        <div class="text-center">
          <el-button :loading="creator.isLoading" type="primary" @click="save">保存</el-button>
        </div>
      </app-editor-view>
    </app-editor-window>
  </app-page>

  <sample-garment-borrow-edit v-if="id" :id="id" @deleted="backToList" @saved="handleSaved" />
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Plus, Search, RefreshLeft, Delete } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import { useOpenById } from '@/framework/util/useOpenById.ts';
import Notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { sampleGarmentBorrowApi } from '@/application/api/sampleGarmentBorrowApi.ts';
import SampleGarmentBorrowService from '@/application/service/SampleGarmentBorrowService.ts';
import type { SampleGarmentBorrowDto } from '@/application/model/dto/SampleGarmentBorrowDto.ts';
import type { SampleGarmentBorrowQuery } from '@/application/model/query/SampleGarmentBorrowQuery.ts';
import type { SampleGarmentBorrowCommand } from '@/application/model/command/SampleGarmentBorrowCommand.ts';
import WarehouseSelectV2 from '@/application/view/support/select/WarehouseSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import SampleGarmentBorrowEdit from '@/application/view/domain/sample/SampleGarmentBorrowEdit.vue';

const formRef = useTemplateRef<FormInstance>('formRef');
const grid = useDataGrid<SampleGarmentBorrowDto>();
const params = useDataGridParams<SampleGarmentBorrowQuery>({});
const creator = useDataEditor<SampleGarmentBorrowCommand>();

const { id, backToList, openById, onBackToList } = useOpenById();

onBackToList(() => query());

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await sampleGarmentBorrowApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  creator.edit({
    borrowTarget: 'CUSTOMER',
    warehouseId: undefined,
    customerId: undefined,
    factoryId: undefined,
    supplierId: undefined,
    borrower: '',
    borrowDate: new Date().toISOString().split('T')[0],
    reason: '',
    returnDueDate: '',
    items: [],
  });
};

const handleWarehouseSelect = (warehouse: any) => {
  if (!creator.data?.id && warehouse) {
    creator.data.warehouseId = warehouse.id;
  }
};

const handleCustomerSelect = (customer: any) => {
  if (!creator.data?.id && customer) {
    creator.data.customerId = customer.id;
  }
};

const handleFactorySelect = (factory: any) => {
  if (!creator.data?.id && factory) {
    creator.data.factoryId = factory.id;
  }
};

const handleSupplierSelect = (supplier: any) => {
  if (!creator.data?.id && supplier) {
    creator.data.supplierId = supplier.id;
  }
};

const handleBorrowTargetChange = () => {
  creator.data.customerId = undefined;
  creator.data.factoryId = undefined;
  creator.data.supplierId = undefined;
};

const handleOpen = (row: SampleGarmentBorrowDto) => {
  openById(row.id!);
};

const save = async () => {
  await formRef.value?.validate();
  try {
    creator.startWriting();
    const saved = await sampleGarmentBorrowApi.save(creator.data!);
    creator.close();
    openById(saved.id!);
    await query();
  } finally {
    creator.finishWriting();
  }
};

const handleDelete = async (row: SampleGarmentBorrowDto) => {
  await Notifier.messageConfirm('确定删除？');
  try {
    await sampleGarmentBorrowApi.delete(row.id!);
    await query();
    Notifier.messageSuccess('已删除');
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleSaved = () => {
  query();
};

onMounted(query);
</script>
