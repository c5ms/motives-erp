<template>
  <app-page class="material-price-mgr">
    <app-grid-view :grid="priceGrid" pagination query-form-label-width="5em" show-query-form @query="queryPrice">
      <template #form>
        <app-grid-param label="物料">
          <material-select-v2 v-model="priceGridParams.query.materialId" clearable placeholder="选择物料" />
        </app-grid-param>
        <app-grid-param label="价格类型">
          <app-dict-select v-model="priceGridParams.query.priceType" :dictionary="SysDictionary.MaterialPriceType" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="priceGridParams.query.status" :dictionary="SysDictionary.MaterialPriceStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="priceGridParams.query.customerId" clearable />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPrice()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryPrice(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="priceGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="编号" prop="no" :formatter="appGridFormatter.link(handleEdit)" width="150" />
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialPriceStatus)" label="状态" prop="status" width="100" align="center" />
          <el-table-column label="是否禁用" width="90" align="center" v-slot="{ row }">
            <el-tag v-if="row.disabled" type="danger">禁用</el-tag>
            <el-tag v-else type="success">启用</el-tag>
          </el-table-column>
          <el-table-column label="价格类型" width="100" align="center" v-slot="{ row }">
            <app-tag v-if="row.priceType === MaterialPriceType.STANDARD" type="primary">标准价</app-tag>
            <app-tag v-if="row.priceType === MaterialPriceType.SPECIAL" type="warning">特价</app-tag>
            <app-tag v-if="row.priceType === MaterialPriceType.EXCLUSIVE" type="danger">独占价</app-tag>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="含税单价" prop="price" width="100" align="right" :formatter="appGridFormatter.number(2)" />
          <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" label="币种" prop="currency" width="80" align="center" />
          <el-table-column label="物料ID" prop="material.id" min-width="130" />
          <el-table-column label="物料分类" prop="material.typePath" min-width="130" />
          <el-table-column label="供应商" prop="material.supplierShortName" width="130" />
          <el-table-column label="供应商品号" prop="material.supplierArticle" min-width="100" />
          <el-table-column label="客户品号" prop="material.customerArticle" />
          <el-table-column label="我司品号" prop="material.internalArticle" min-width="100" />
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="100" />
          <el-table-column label="开票品名-英" prop="material.invoiceNameEn" min-width="100" />
          <el-table-column label="登记客户" prop="material.customerShortName" width="130" />
          <el-table-column label="客户指定" prop="material.isCustomerSpecified" width="80" align="center" :formatter="appGridFormatter.boolean('客户指定', '自主开发')" />
          <el-table-column label="单位/转换率" prop="material.purchaseUnit" width="120" v-slot="{ row }">
            <span>1 {{ BizDictionary.MaterialUnit.findLabel(row.material?.purchaseUnit) }}</span>
            <span v-if="row.material?.conversionRate != null && row.material?.conversionRate !== 1">= {{ row.material?.conversionRate }} {{ BizDictionary.MaterialUnit.findLabel(row.material?.baseUnit) }}</span>
          </el-table-column>
          <el-table-column label="规格" prop="material.specification" width="90" />
          <el-table-column label="颜色" prop="material.color" width="100" />
          <el-table-column label="颜色-英" prop="material.colorEn" width="100" />
          <el-table-column label="成分" prop="material.composition" min-width="100" />
          <el-table-column label="成分-英" prop="material.compositionEn" min-width="100" />
          <el-table-column label="纱织" prop="material.construction" width="90" />
          <el-table-column label="密度" prop="material.density" width="90" />
          <el-table-column label="克重" prop="material.weight" width="80" align="right" />
          <el-table-column label="起订量" prop="material.minimumOrderQuantity" width="80" align="right" />
          <el-table-column label="生产周期-天" prop="material.productionCycleDays" align="right" />
          <el-table-column label="加工方式" prop="material.technique" min-width="100" />
          <el-table-column label="备注" prop="remark" min-width="150" />
          <el-table-column label="操作" width="160" align="center" fixed="right" v-slot="{ row }">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)" />
              <el-button v-if="MaterialPriceService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)" />
              <el-button v-if="MaterialPriceService.canApprove(row)" :icon="Check" type="success" @click="handleApprove(row)" />
              <el-button v-if="MaterialPriceService.canReject(row)" :icon="CircleClose" type="warning" @click="handleReject(row)" />
              <el-button v-if="MaterialPriceService.canResubmit(row)" :icon="RefreshLeft" type="primary" @click="handleResubmit(row)" />
              <el-button v-if="MaterialPriceService.canEnable(row)" :icon="CircleCheck" type="success" @click="handleEnable(row)" />
              <el-button v-if="MaterialPriceService.canDisable(row)" :icon="CircleClose" type="warning" @click="handleDisable(row)" />
              <el-button v-if="MaterialPriceService.canDelete(row)" :icon="Delete" @click="handleDelete(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="priceEditor" title="物料价格" width="600px">
      <app-editor-view :editor="priceEditor" @save="handleSave">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!MaterialPriceService.canEdit(priceEditor.data)" :icon="Check" :loading="priceEditor.isLoading" type="primary" @click="handleSave">保存</el-button>
            <el-button v-if="MaterialPriceService.canSubmit(priceEditor.data)" :icon="CircleCheck" :loading="priceEditor.isLoading" type="success" @click="handleSubmit(priceEditor.data)">提交</el-button>
            <el-button v-if="MaterialPriceService.canApprove(priceEditor.data)" :icon="Check" :loading="priceEditor.isLoading" type="success" @click="handleApprove(priceEditor.data)">审批同意</el-button>
            <el-button v-if="MaterialPriceService.canReject(priceEditor.data)" :icon="CircleClose" :loading="priceEditor.isLoading" type="warning" @click="handleReject(priceEditor.data)">审批拒绝</el-button>
            <el-button v-if="MaterialPriceService.canResubmit(priceEditor.data)" :icon="RefreshLeft" :loading="priceEditor.isLoading" type="primary" @click="handleResubmit(priceEditor.data)">重新提交</el-button>
            <el-button v-if="MaterialPriceService.canEnable(priceEditor.data)" :icon="CircleCheck" :loading="priceEditor.isLoading" type="success" @click="handleEnable(priceEditor.data)">启用</el-button>
            <el-button v-if="MaterialPriceService.canDisable(priceEditor.data)" :icon="CircleClose" :loading="priceEditor.isLoading" type="warning" @click="handleDisable(priceEditor.data)">禁用</el-button>
            <el-button v-if="MaterialPriceService.canDelete(priceEditor.data)" :icon="Delete" :loading="priceEditor.isLoading" type="danger" @click="handleDelete(priceEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <el-form ref="priceForm" :model="priceEditor.data" :disabled="!MaterialPriceService.canEdit(priceEditor.data)" label-width="7em" class="p-4">
          <el-form-item :rules="[{ required: true, message: '物料必填' }]" label="物料" prop="materialId">
            <material-select-v2 v-model="priceEditor.data.materialId" @select="(material: MaterialDto | null) => priceEditor.data.material = material as MaterialVo" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '价格类型必填' }]" label="价格类型" prop="priceType">
            <app-dict-select v-model="priceEditor.data.priceType" :dictionary="SysDictionary.MaterialPriceType" placeholder="请选择价格类型" @change="handlePriceTypeChange" />
          </el-form-item>
          <el-form-item v-if="priceEditor.data.priceType === MaterialPriceType.EXCLUSIVE" :rules="[{ required: true, message: '独占价必须关联客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-model="priceEditor.data.customerId" @select="(customer: CustomerDto | null) => priceEditor.data.customer = customer as CustomerVo" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '含税单价必填' }]" label="含税单价" prop="price">
            <el-input-number v-model="priceEditor.data.price" :min="0" :precision="4" :step="1" class="w-full" controls-position="right" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '币种必填' }]" label="币种" prop="currency">
            <app-dict-select v-model="priceEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种" />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input v-model.trim="priceEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea" />
          </el-form-item>
        </el-form>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { Plus, Search, RefreshLeft, CircleCheck, CircleClose, Delete, Check, Edit, CopyDocument } from '@element-plus/icons-vue';
import { ref, onMounted, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppTag from '@/framework/component/AppTag.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import materialPriceApi from '@/application/api/materialPriceApi.ts';
import materialSelectV2 from '@/application/view/domain/material/select/MaterialSelectV2.vue';
import customerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import MaterialPriceService from '@/application/service/MaterialPriceService.ts';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import type { MaterialPriceQuery } from '@/application/model/query/MaterialPriceQuery';
import type { CustomerDto } from '@/application/model/dto/CustomerDto';
import type { CustomerVo } from '@/application/model/vo/CustomerVo';
import type { MaterialVo } from '@/application/model/vo/MaterialVo';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import { MaterialPriceType } from '@/application/model/enums/MaterialPriceType';
import XEUtils from 'xe-utils/ctor';

const priceForm = useTemplateRef<FormInstance>('priceForm');
const priceGrid = useDataGrid<MaterialPriceDto>();
const priceEditor = useDataEditor<MaterialPriceDto>();
const priceGridParams = useDataGridParams<MaterialPriceQuery>({});

const queryPrice = async (reset = false) => {
  if (reset) {
    priceGridParams.reset();
  }
  priceGrid.startLoading();
  try {
    const result = await materialPriceApi.query(priceGridParams.query, priceGrid.pagination);
    priceGrid.updatePage(result);
  } finally {
    priceGrid.finishLoading();
  }
};

const handleCreate = () => {
  priceEditor.edit({
    materialId: undefined,
    priceType: MaterialPriceType.STANDARD,
    customerId: undefined,
    price: undefined,
    currency: 'CNY',
    remark: undefined,
  });
};

const handleEdit = (row: MaterialPriceDto) => {
  priceEditor.edit(row);
};

const handleCopy = (row: MaterialPriceDto) => {
  const copy = XEUtils.clone(row, true) as MaterialPriceDto;
  delete copy.id;
  delete copy.status;
  priceEditor.edit(copy);
};

const handleSave = async () => {
  await priceForm.value?.validate();
  priceEditor.startWriting();
  try {
    const result = await materialPriceApi.save(priceEditor.data);
    priceEditor.merge(result);
    priceEditor.addSuccess('保存成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleSubmit = async (row: MaterialPriceDto) => {
  if (!row.id) {
    Notifier.messageWarning('请先保存草稿');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交审批吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.submit(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('已提交审批');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleApprove = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认审批同意吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.approve(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('审批同意成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleReject = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认审批拒绝吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.reject(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('审批拒绝成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleResubmit = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认重新提交审批吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.resubmit(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('已重新提交审批');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleEnable = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认启用吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.enable(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('启用成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleDisable = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认禁用吗？');
    priceEditor.startWriting();
    const result = await materialPriceApi.disable(row.id);
    priceEditor.merge(result);
    priceEditor.addSuccess('禁用成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleDelete = async (row: MaterialPriceDto) => {
  if (!row.id) return;
  try {
    await Notifier.messageConfirm('确认删除该价格吗？');
    priceEditor.startWriting();
    await materialPriceApi.delete(row.id);
    priceEditor.close();
    priceEditor.addSuccess('删除成功');
    await queryPrice();
  } catch (error) {
    priceEditor.addError(error as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handlePriceTypeChange = () => {
  if (priceEditor.data.priceType !== MaterialPriceType.EXCLUSIVE) {
    priceEditor.data.customerId = undefined;
    priceEditor.data.customer = undefined;
  }
};

onMounted(() => {
  queryPrice();
});
</script>
