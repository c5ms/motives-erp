<template>
  <app-page>
    <app-grid-view :grid="supplierMaterialGrid" @query="querySupplierMaterial" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="供应商品名">
          <el-input v-model="supplierMaterialGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="物料类型">
          <app-dict-select v-model="supplierMaterialGridParams.query.category" :dictionary="SysDictionary.MaterialCategory" placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="物料分类" v-if="supplierMaterialGridParams.query.category">
          <app-dict-select v-if="supplierMaterialGridParams.query.category === MaterialCategory.FABRIC.name" v-model="supplierMaterialGridParams.query.type" :dictionary="bizDictionary.FabricType" placeholder="全部" clearable/>
          <app-dict-select v-else-if="supplierMaterialGridParams.query.category === MaterialCategory.ACCESSORY.name" v-model="supplierMaterialGridParams.query.type" :dictionary="bizDictionary.AccessoryType" placeholder="全部" clearable/>
        </app-grid-params-field>
        <app-grid-params-field label="物料名称">
          <el-input v-model="supplierMaterialGridParams.query.materialName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select v-model="supplierMaterialGridParams.query.supplierId" clearable/>
        </app-grid-params-field>
        <app-grid-params-field label="供应商品号">
          <el-input v-model="supplierMaterialGridParams.query.supplierProductNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="supplierMaterialGridParams.query.status" :dictionary="SysDictionary.SupplierMaterialStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateSupplierMaterial()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySupplierMaterial()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySupplierMaterial(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="supplierMaterialGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="供应商品名" min-width="200" prop="name" v-slot="{row}" :formatter="appGridFormatter.link(handleEditSupplierMaterial)"/>
          <el-table-column label="供应商品号" prop="supplierProductNo" width="120"/>
          <el-table-column label="内部品号" prop="internalProductNo" width="120"/>
          <el-table-column label="物料" prop="type" min-width="100" v-slot="{row}">
            <div class="space-x-1">
              <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.category" plain/>
              <span>/</span>
              <app-dict-render v-if="row.category===MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="row.type" plain/>
              <app-dict-render v-if="row.category===MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="row.type" plain/>
            </div>
            <div>
              <span>{{ row.material?.name }}</span>
            </div>
          </el-table-column>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="采购单位" prop="unit" width="120" v-slot="{row}" >
            <div class="justify-center items-center space-x-1">
              <span>1</span>
              <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.unit" plain/>
              <span>=</span>
              <span>{{row.conversionRate}}</span>
              <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.material.unit" plain/>
            </div>
          </el-table-column>
          <el-table-column label="物料颜色" prop="color" width="100"/>
          <el-table-column label="纱织" prop="yarnCount" width="90"/>
          <el-table-column label="密度" prop="density" width="90"/>
          <el-table-column label="最新价格" width="150" v-slot="{row}">
            <div v-if="row.latestPrice" class="flex flex-col">
              <div class="flex justify-between items-center">
                <span>{{ utils.formatter.money(row.latestPrice.unitPrice, row.latestPrice.currency) }} </span>
                <app-dict-render :dictionary="bizDictionary.Currency" :value="row.latestPrice.currency" plain/>
              </div>
              <div class="text-xs text-gray-500 w-full flex justify-between">
                <div>
                  {{ row.latestPrice.date }}
                </div>
                <div>
                  ({{ utils.formatter.timeAge(row.latestPrice.date) }})
                </div>
              </div>
            </div>
          </el-table-column>
          <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.SupplierMaterialStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopySupplierMaterial(row)"/>
              <el-button :icon="Delete" @click="deleteSupplierMaterial(row)" :disabled="!supplierMaterialUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1400px" height="900px" :editor="supplierMaterialEditor" title="供应商物料">
      <app-editor-view :editor="supplierMaterialEditor" @save="saveSupplierMaterial" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="supplierMaterialEditor.isLoading" @click="saveSupplierMaterial" :icon="Save" :disabled="!supplierMaterialUtils.canEdit(supplierMaterialEditor.data)">保存</el-button>
            <el-button :loading="supplierMaterialEditor.isLoading" @click="handleSubmit(supplierMaterialEditor.data)" :icon="Check" :disabled="!supplierMaterialUtils.canSubmit(supplierMaterialEditor.data)">提交</el-button>
            <el-button :loading="supplierMaterialEditor.isLoading" @click="handleEnable(supplierMaterialEditor.data)" :icon="CheckOne" :disabled="!supplierMaterialUtils.canEnable(supplierMaterialEditor.data)">启用</el-button>
            <el-button :loading="supplierMaterialEditor.isLoading" @click="handleDisable(supplierMaterialEditor.data)" :icon="Close" :disabled="!supplierMaterialUtils.canDisable(supplierMaterialEditor.data)">禁用</el-button>
            <el-button :loading="supplierMaterialEditor.isLoading" @click="deleteSupplierMaterial(supplierMaterialEditor.data)" :icon="Delete" :disabled="!supplierMaterialUtils.canDelete(supplierMaterialEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 h-full flex gap-4">
            <div class="flex-1 overflow-auto">
              <el-form ref="supplierMaterialForm" :model="supplierMaterialEditor.data" @submit.prevent label-width="10em" class="px-4">
                <el-form-item label="名称" prop="name" :rules="[{required:true,message:'名称必填'}]">
                  <el-input v-model.trim="supplierMaterialEditor.data.name" maxlength="200" clearable/>
                </el-form-item>
                <el-form-item label="类型" prop="category" :rules="[{required:true,message:'物料类型必填'}]">
                  <app-dict-select v-model="supplierMaterialEditor.data.category" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型" :disabled="!!supplierMaterialEditor.data.id"/>
                </el-form-item>
                <el-form-item label="物料" prop="materialId">
                  <material-select v-model="supplierMaterialEditor.data.materialId" :category="supplierMaterialEditor.data.category" :disabled="!!supplierMaterialEditor.data.id" @select="handleMaterialChange"/>
                </el-form-item>
                <el-form-item label="供应商" prop="supplierId" :rules="[{required:true,message:'供应商必填'}]">
                  <supplier-select v-model="supplierMaterialEditor.data.supplierId"/>
                </el-form-item>
                <el-form-item label="供应商品号" prop="supplierProductNo" :rules="[{required:true,message:'供应商品号必填'}]">
                  <el-input v-model.trim="supplierMaterialEditor.data.supplierProductNo" maxlength="100" clearable/>
                </el-form-item>
                <el-form-item label="公司内部品号" prop="internalProductNo">
                  <el-input v-model.trim="supplierMaterialEditor.data.internalProductNo" maxlength="100" clearable/>
                </el-form-item>
                <el-form-item label="采购单位" prop="unit">
                  <app-dict-select v-model="supplierMaterialEditor.data.unit" :dictionary="bizDictionary.MaterialUnit" placeholder="请选择采购单位"/>
                </el-form-item>
                <el-form-item label="开票品名" prop="invoiceName">
                  <el-input v-model.trim="supplierMaterialEditor.data.invoiceName" maxlength="200" clearable/>
                </el-form-item>
                <el-form-item label="报关品名" prop="customsName">
                  <el-input v-model.trim="supplierMaterialEditor.data.customsName" maxlength="200" clearable/>
                </el-form-item>
                <el-form-item label="规格说明" prop="specification">
                  <el-input v-model.trim="supplierMaterialEditor.data.specification" maxlength="200" clearable/>
                </el-form-item>
                <el-form-item label="成分" prop="composition">
                  <el-input v-model.trim="supplierMaterialEditor.data.composition" maxlength="100" clearable/>
                </el-form-item>
                <el-form-item label="颜色" prop="color">
                  <el-input v-model.trim="supplierMaterialEditor.data.color" maxlength="50" clearable/>
                </el-form-item>
                <el-form-item label="幅宽(m)" prop="width">
                  <el-input v-model.trim="supplierMaterialEditor.data.width" maxlength="50" clearable/>
                </el-form-item>
                <el-form-item label="克重g/m²" prop="gramWeight">
                  <el-input-number v-model="supplierMaterialEditor.data.gramWeight" :precision="2" :step="0.01" :controls="false" align="left" clearable/>
                </el-form-item>
                <el-form-item label="纱织" prop="yarnCount">
                  <el-input v-model.trim="supplierMaterialEditor.data.yarnCount" maxlength="50" clearable/>
                </el-form-item>
                <el-form-item label="密度" prop="density">
                  <el-input v-model.trim="supplierMaterialEditor.data.density" maxlength="50" clearable/>
                </el-form-item>
                <el-form-item label="采购转换比率" prop="conversionRate">
                  <el-input-number v-model="supplierMaterialEditor.data.conversionRate" :precision="2" :step="0.01" :controls="false" align="left" clearable/>
                </el-form-item>
                <el-form-item label="默认价格" prop="defaultPrice">
                  <div class="flex gap-2 items-center">
                    <el-input-number v-model="supplierMaterialEditor.data.defaultPrice!.unitPrice" :precision="2" :step="0.01" :controls="false" align="left" clearable placeholder="单价" style="flex: 1"/>
                    <app-dict-select v-model="supplierMaterialEditor.data.defaultPrice!.currency" :dictionary="bizDictionary.Currency" placeholder="币种" style="width: 120px"/>
                    <el-date-picker v-model="supplierMaterialEditor.data.defaultPrice!.date" type="date" placeholder="日期" style="width: 150px" value-format="YYYY-MM-DD" clearable/>
                  </div>
                </el-form-item>
              </el-form>
            </div>
            <div class="flex-1 border-l border-gray-200 pl-4">
              <material-purchase-history :supplier-material-id="supplierMaterialEditor.data.id"/>
            </div>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, CheckOne, Close, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import supplierMaterialApi from '@/application/api/supplierMaterialApi.ts';
import type SupplierMaterialDto from '@/application/model/dto/SupplierMaterialDto';
import type SupplierMaterialQuery from '@/application/model/query/SupplierMaterialQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import supplierMaterialUtils from "@/application/service/SupplierMaterialService.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import SupplierMaterialStatus from "@/application/model/enums/SupplierMaterialStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import MaterialSelect from "@/application/view/component/select/MaterialSelect.vue";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialPurchaseHistory from "@/application/view/component/material/MaterialPurchaseHistory.vue";
import utils from "@/framework/util/Utils.ts";

const supplierMaterialForm = useTemplateRef<FormInstance>('supplierMaterialForm')
const supplierMaterialEditor = useDataEditor<SupplierMaterialDto>();
const supplierMaterialGrid = useDataGrid<SupplierMaterialDto>();
const supplierMaterialGridParams = useDataGridParams<SupplierMaterialQuery>({})

const querySupplierMaterial = async (reset: boolean = false) => {
  try {
    reset && supplierMaterialGridParams.reset();
    supplierMaterialGrid.startLoading();
    const result = await supplierMaterialApi.query(supplierMaterialGridParams.query, supplierMaterialGrid.pagination);
    supplierMaterialGrid.updatePage(result)
  } finally {
    supplierMaterialGrid.finishLoading();
  }
};

const deleteSupplierMaterial = async (supplierMaterial: SupplierMaterialDto) => {
  await Notifier.messageConfirm('您确定要删除该供应商物料吗？')
  try {
    supplierMaterialEditor.startWriting();
    await supplierMaterialApi.delete(supplierMaterial.id!);
    await querySupplierMaterial();
    supplierMaterialEditor.addWarning("供应商物料已删除");
    supplierMaterialEditor.close();
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  } finally {
    supplierMaterialEditor.finishWriting();
  }
};

const handleCreateSupplierMaterial = async () => {
  supplierMaterialEditor.edit({
    status: SupplierMaterialStatus.DRAFT.name,
    defaultPrice: {}
  });
};

const handleEditSupplierMaterial = async (supplierMaterial: SupplierMaterialDto) => {
  try {
    supplierMaterial.defaultPrice=supplierMaterial.defaultPrice||{}
    supplierMaterialEditor.edit(supplierMaterial)
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  }
};

const handleSubmit = async (supplierMaterial: SupplierMaterialDto) => {
  await Notifier.messageConfirm('您确定要提交该供应商物料吗？')
  try {
    supplierMaterialEditor.startWriting();
    const resp = await supplierMaterialApi.submit(supplierMaterial.id!);
    supplierMaterialEditor.addSuccess("已提交");
    supplierMaterialEditor.merge(resp);
    await querySupplierMaterial();
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  } finally {
    supplierMaterialEditor.finishWriting();
  }
};

const handleEnable = async (supplierMaterial: SupplierMaterialDto) => {
  await Notifier.messageConfirm('您确定要启用该供应商物料吗？')
  try {
    supplierMaterialEditor.startWriting();
    const resp = await supplierMaterialApi.enable(supplierMaterial.id!);
    supplierMaterialEditor.addSuccess("已启用");
    supplierMaterialEditor.merge(resp);
    await querySupplierMaterial();
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  } finally {
    supplierMaterialEditor.finishWriting();
  }
};

const handleDisable = async (supplierMaterial: SupplierMaterialDto) => {
  await Notifier.messageConfirm('您确定要禁用该供应商物料吗？')
  try {
    supplierMaterialEditor.startWriting();
    const resp = await supplierMaterialApi.disable(supplierMaterial.id!);
    supplierMaterialEditor.addSuccess("已禁用");
    supplierMaterialEditor.merge(resp);
    await querySupplierMaterial();
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  } finally {
    supplierMaterialEditor.finishWriting();
  }
};

const handleCopySupplierMaterial = async (supplierMaterial: SupplierMaterialDto) => {
  try {
    supplierMaterial = XEUtils.clone(supplierMaterial, true);
    delete supplierMaterial.id;
    delete supplierMaterial.status;
    delete supplierMaterial.name;
    delete supplierMaterial.supplierProductNo;
    supplierMaterial.status = SupplierMaterialStatus.DRAFT.name;
    supplierMaterialEditor.edit(supplierMaterial)
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  }
};

const handleMaterialChange = (material: any) => {
  if (material && material.type) {
    supplierMaterialEditor.data.type = material.type
  }
}

const saveSupplierMaterial = async () => {
  await supplierMaterialForm.value?.validate();
  try {
    supplierMaterialEditor.startWriting();
    // 如果默认价格的所有字段都为空，则设置为 null
    const data = {...supplierMaterialEditor.data};
    const response = await supplierMaterialApi.save(data);
    supplierMaterialEditor.merge(response);
    supplierMaterialEditor.addSuccess("供应商物料已保存");
    await querySupplierMaterial();
  } catch (e) {
    supplierMaterialEditor.addError(e as Error);
  } finally {
    supplierMaterialEditor.finishWriting();
  }
};

onMounted(() => querySupplierMaterial())
</script>
