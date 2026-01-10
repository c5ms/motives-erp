<template>
  <app-page class="material-mgr">

    <div class="flex h-full space-x-2">
      <app-panel :icon="Book" class="w-72" title="物料分类">
        <el-tree :data="materialTypes" :expand-on-click-node="false" default-expand-all highlight-current @current-change="handleSelectMaterialType"/>
      </app-panel>

      <div class="grow">
        <el-empty v-if="!selectedType" description="请选择物料类型以管理"/>
        <app-grid-view v-if="selectedType" :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
          <template #form>
            <app-grid-params-field label="供应商品名">
              <el-input v-model="materialGridParams.query.name" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="供应商品号">
              <el-input v-model="materialGridParams.query.supplierProductNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="我司品号">
              <el-input v-model="materialGridParams.query.internalMaterialNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="客户品号">
              <el-input v-model="materialGridParams.query.customerMaterialNo" clearable>
                <template #prepend>包含</template>
              </el-input>
            </app-grid-params-field>
            <app-grid-params-field label="供应商">
              <supplier-select v-model="materialGridParams.query.supplierId" clearable/>
            </app-grid-params-field>
            <app-grid-params-field label="客户">
              <customer-select v-model="materialGridParams.query.customerId" clearable/>
            </app-grid-params-field>
            <app-grid-params-field label="状态">
              <app-dict-select v-model="materialGridParams.query.status" :dictionary="SysDictionary.MaterialStatus" placeholder="全部"/>
            </app-grid-params-field>
          </template>

          <template #title>
            <el-button :icon="Add" type="primary" @click="handleCreateMaterial">新建</el-button>
          </template>

          <template #buttons>
            <el-button :icon="Search" type="primary" @click="queryMaterial()">查询</el-button>
            <el-button :icon="Undo" type="primary" @click="queryMaterial(true)">重置</el-button>
          </template>

          <template #data>
            <el-table :data="materialGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
              <el-table-column v-slot="{row}" label="分类" width="130" prop="type">
                <div class="space-x-1">
                  <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="row.category" plain/>
                  <span>/</span>
                  <app-dict-render v-if="row.category===MaterialCategory.FABRIC.name" :dictionary="bizDictionary.FabricType" :value="row.type" plain/>
                  <app-dict-render v-if="row.category===MaterialCategory.ACCESSORY.name" :dictionary="bizDictionary.AccessoryType" :value="row.type" plain/>
                </div>
              </el-table-column>
              <el-table-column :formatter="appGridFormatter.link(handleEditMaterial)" label="供应商品名" min-width="200" prop="name"/>
              <el-table-column label="供应商品号" prop="supplierMaterialNo" width="120"/>
              <el-table-column label="我司品号" prop="internalMaterialNo" width="120"/>
              <el-table-column label="客户品号" prop="customerMaterialNo" width="120"/>
              <el-table-column label="开发类型" width="100" v-slot="{row}">
                <app-dict-render :dictionary="SysDictionary.MaterialSource" :value="row.source"/>
              </el-table-column>
              <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
              <el-table-column v-slot="{row}" label="采购单位" prop="purchaseUnit" width="120">
                <div class="justify-center items-center space-x-1">
                  <span>1</span>
                  <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.purchaseUnit" plain/>
                  <span>=</span>
                  <span>{{ row.conversionRate }}</span>
                  <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.baseUnit" plain/>
                </div>
              </el-table-column>
              <el-table-column label="规格" prop="specification"/>
              <el-table-column label="成分" prop="composition"/>
              <el-table-column label="颜色" prop="color" width="100"/>
              <el-table-column v-slot="{row}" label="采购价格" width="80" align="right">
                <span v-if="row.purchasePrice">{{ utils.formatter.number(row.purchasePrice, {digits: 2}) }}</span>
                <span v-else>-</span>
              </el-table-column>
              <el-table-column label="采购币种" prop="purchaseCurrency" width="100" align="center">
                <template #default="{row}">
                  <app-dict-render :dictionary="bizDictionary.Currency" :value="row.purchaseCurrency"/>
                </template>
              </el-table-column>
              <el-table-column v-slot="{row}" label="特价" width="80" align="center">
                <app-tag v-if="row.specialPrice" type="warning">特价</app-tag>
              </el-table-column>
              <el-table-column align="center" fixed="right" label="状态" prop="status" :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)"/>
              <el-table-column align="center" fixed="right" label="操作" width="100" v-slot="{row}">
                <el-button-group>
                  <el-button v-if="MaterialService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
                  <el-button v-if="MaterialService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
                  <el-button v-if="MaterialService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
                  <el-button :icon="Copy" @click="handleCopyMaterial(row)"></el-button>
                  <el-button :disabled="!MaterialService.canDelete(row)" :icon="Delete" @click="deleteMaterial(row)"></el-button>
                </el-button-group>
              </el-table-column>
            </el-table>
          </template>
        </app-grid-view>
      </div>

    </div>


    <app-editor-window :editor="materialEditor" height="890px" title="物料信息" width="1080px">
      <app-editor-view :editor="materialEditor" show-logs @save="saveMaterial">

        <template #buttons>
          <el-button-group>
            <el-button :disabled="!MaterialService.canEdit(materialEditor.data)" :icon="Save" :loading="materialEditor.isLoading" @click="saveMaterial(materialEditor.data)">保存</el-button>
            <el-button :disabled="!MaterialService.canSubmit(materialEditor.data)" :icon="CheckOne" :loading="materialEditor.isLoading" @click="handleSubmit(materialEditor.data)">提交</el-button>
            <el-button :disabled="!MaterialService.canEnable(materialEditor.data)" :icon="CheckOne" :loading="materialEditor.isLoading" @click="handleEnable(materialEditor.data)">启用</el-button>
            <el-button :disabled="!MaterialService.canDisable(materialEditor.data)" :icon="CloseOne" :loading="materialEditor.isLoading" @click="handleDisable(materialEditor.data)">禁用</el-button>
            <el-button :disabled="!MaterialService.canDelete(materialEditor.data)" :icon="Delete" :loading="materialEditor.isLoading" @click="deleteMaterial(materialEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 h-full flex gap-4 divide-x divide-gray-300">
            <div class="flex-3 overflow-auto">
              <el-form ref="materialForm" :model="materialEditor.data" class="px-4" label-width="7em" @submit.prevent>
                <div class="flex">
                  <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId" class="grow">
                    <supplier-select v-model="materialEditor.data.supplierId"/>
                  </el-form-item>

                  <el-form-item label="特价" prop="specialPrice" label-width="4em">
                    <el-checkbox v-model="materialEditor.data.specialPrice"/>
                  </el-form-item>
                </div>

                <el-form-item :rules="[{required:true,message:'名称必填'}]" label="供应商品名" prop="name">
                  <el-input v-model.trim="materialEditor.data.name" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item label="开票品名" prop="invoiceName">
                  <el-input v-model.trim="materialEditor.data.invoiceName" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item label="报关品名" prop="customsName">
                  <el-input v-model.trim="materialEditor.data.customsName" clearable maxlength="200"/>
                </el-form-item>

                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{required:true,message:'物料类型必填'}]" label="物料大类" prop="category">
                    <app-dict-select v-model="materialEditor.data.category" :dictionary="SysDictionary.MaterialCategory" :disabled="!!materialEditor.data.id" placeholder="请选择物料类型"/>
                  </el-form-item>
                  <el-form-item v-if="materialEditor.data.category===MaterialCategory.FABRIC.name" :rules="[{required: true, message: '面料分类必须选择'}]" label="面料分类" prop="type">
                    <app-dict-select v-model.trim="materialEditor.data.type" :dictionary="bizDictionary.FabricType" placeholder="请选择面料分类"/>
                  </el-form-item>
                  <el-form-item v-if="materialEditor.data.category===MaterialCategory.ACCESSORY.name" :rules="[{required: true, message: '辅料分类必须选择'}]" label="辅料分类" prop="type">
                    <app-dict-select v-model.trim="materialEditor.data.type" :dictionary="bizDictionary.AccessoryType" placeholder="请选择辅料分类"/>
                  </el-form-item>
                </div>
                <el-form-item label="开发类型" prop="source">
                  <app-dict-select v-model="materialEditor.data.source" :dictionary="SysDictionary.MaterialSource" placeholder="请选择物料来源"/>
                </el-form-item>

                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{required:materialEditor.data.source === MaterialSource.CUSTOMER.name,message:'客户指定物料必须选择客户'}]" label="客户" prop="customerId">
                    <customer-select v-model="materialEditor.data.customerId" :disabled="materialEditor.data.source !== MaterialSource.CUSTOMER.name"/>
                  </el-form-item>
                  <el-form-item label="客户品号" prop="customerMaterialNo" :rules= "[{required:materialEditor.data.source === MaterialSource.CUSTOMER.name,message:'客户指定物料必须填写客户品号'}]">
                    <el-input v-model.trim="materialEditor.data.customerMaterialNo" clearable maxlength="100" :disabled="materialEditor.data.source !== MaterialSource.CUSTOMER.name"/>
                  </el-form-item>
                </div>


                <el-form-item :rules="[{required:true,message:'供应商品号必填'}]" label="供应商品号" prop="supplierMaterialNo">
                  <el-input v-model.trim="materialEditor.data.supplierMaterialNo" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="我司品号" prop="internalMaterialNo">
                  <el-input v-model.trim="materialEditor.data.internalMaterialNo" clearable maxlength="100"/>
                </el-form-item>


                <div class="grid grid-cols-2">
                  <el-form-item label="采购单位" prop="purchaseUnit">
                    <app-dict-select v-model="materialEditor.data.purchaseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="请选择采购单位"/>
                  </el-form-item>
                  <el-form-item label="采购币种" prop="purchaseCurrency">
                    <app-dict-select v-model="materialEditor.data.purchaseCurrency" :dictionary="bizDictionary.Currency" placeholder="请选择采购币种" clearable/>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <el-form-item label="使用单位" prop="baseUnit">
                    <app-dict-select v-model="materialEditor.data.baseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="请选择使用单位"/>
                  </el-form-item>
                  <el-form-item label="转换比率" prop="conversionRate">
                    <el-input v-maska="{ eager: true, number: { fraction: 2 }}" v-model="materialEditor.data.conversionRate" clearable/>
                  </el-form-item>
                </div>

                <el-form-item label="颜色" prop="color">
                  <el-input v-model.trim="materialEditor.data.color" clearable maxlength="100"/>
                </el-form-item>


                <el-form-item label="规格" prop="specification">
                  <el-input v-model.trim="materialEditor.data.specification" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item label="成分" prop="composition">
                  <el-input v-model.trim="materialEditor.data.composition" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="幅宽" prop="width">
                  <el-input v-maska="{ eager: true, number: { fraction: 2 }}" v-model.trim="materialEditor.data.width" clearable maxlength="50"/>
                </el-form-item>
                <el-form-item label="克重" prop="weight">
                  <el-input v-maska="{ eager: true, number: { fraction: 2 }}" v-model="materialEditor.data.weight" clearable/>
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="materialEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
                </el-form-item>
              </el-form>
            </div>
            <div class="flex-2  border-gray-200 ">
              <material-prices :prices="materialEditor.data.prices" :material-id="materialEditor.data.id" @refresh="handleRefreshPrices"/>
            </div>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>


  </app-page>
</template>

<script lang="ts" setup>
import {ref, useTemplateRef} from "vue";
import {Add, Book, CheckOne, CloseOne, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {ElTree, FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import materialApi from "@/application/api/materialApi.ts";
import type MaterialDto from "@/application/model/dto/MaterialDto";
import type MaterialQuery from "@/application/model/query/MaterialQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import XEUtils from "xe-utils/ctor";
import MaterialService from "@/application/service/MaterialService.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import MaterialSource from "@/application/model/enums/MaterialSource.ts";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialPrices from "@/application/view/domain/material/MaterialPrices.vue";
import {vMaska} from "maska/vue"
import utils from "@/framework/util/Utils.ts";
import AppTag from "@/framework/component/AppTag.vue";

declare interface MaterialTypeNode {
  label: string;
  category: string;
  type: string | null;
  children: MaterialTypeNode[]
}

const materialForm = useTemplateRef<FormInstance>("materialForm");
const materialEditor = useDataEditor<MaterialDto>();
const materialGrid = useDataGrid<MaterialDto>();
const materialGridParams = useDataGridParams<MaterialQuery>({});
const selectedType = ref<MaterialTypeNode>()
const materialTypes = [
  {
    label: bizDictionary.FabricType.schema?.label,
    category: MaterialCategory.FABRIC.name,
    type: null,
    children: bizDictionary.FabricType.entries.map(dictionary => ({
      category: MaterialCategory.FABRIC.name,
      label: dictionary.label,
      type: dictionary.code,
    }))
  },
  {
    label: bizDictionary.AccessoryType.schema?.label,
    category: MaterialCategory.ACCESSORY.name,
    type: null,
    children: bizDictionary.AccessoryType.entries.map(dictionary => ({
      label: dictionary.label,
      category: MaterialCategory.ACCESSORY.name,
      type: dictionary.code,
    }))
  }
] as MaterialTypeNode[]

const handleSelectMaterialType = (node: MaterialTypeNode) => {
  selectedType.value = node;
  if (node) {
    materialGridParams.query.category = node.category;
    materialGridParams.query.type = node.type!;
  }
  queryMaterial();
}

const queryMaterial = async (reset: boolean = false) => {
  if (!selectedType.value) {
    return
  }
  try {
    reset && materialGridParams.reset();
    if (selectedType.value) {
      materialGridParams.query.category = selectedType.value.category;
      materialGridParams.query.type = selectedType.value.type!;
    }
    materialGrid.startLoading();
    const result = await materialApi.query(materialGridParams.query, materialGrid.pagination);
    materialGrid.updatePage(result);
  } finally {
    materialGrid.finishLoading();
  }
};

const deleteMaterial = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该物料吗？");
  try {
    materialEditor.startWriting();
    await materialApi.delete(material.id);
    await queryMaterial();
    materialEditor.addWarning("物料已删除");
    materialEditor.close();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleEditMaterial = (material: MaterialDto) => {
  try {
    materialEditor.edit(material);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleCreateMaterial = () => {
  materialEditor.edit({
    status: MaterialStatus.DRAFT.name,
    category: selectedType.value!.category,
    type: selectedType.value!.type!,
  });
};

const handleCopyMaterial = (material: MaterialDto) => {
  try {
    const copy = XEUtils.clone(material, true) as MaterialDto;
    delete copy.id;
    delete copy.status;
    delete copy.prices
    materialEditor.edit(copy);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleSubmit = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.submit(material.id!);
    materialEditor.addSuccess("已提交");
    materialEditor.merge(resp);
    Notifier.messageSuccess("已提交");
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleEnable = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.enable(material.id!);
    materialEditor.addSuccess("已启用");
    materialEditor.merge(resp);
    Notifier.messageSuccess("已启用");
    await queryMaterial();
  } finally {
    materialEditor.finishWriting();
  }
};

const handleDisable = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该物料吗？')
  try {
    materialEditor.startWriting();
    const resp = await materialApi.disable(material.id!);
    materialEditor.addSuccess("已禁用");
    materialEditor.merge(resp);
    Notifier.messageSuccess("已禁用");
    await queryMaterial();
  } finally {
    materialEditor.finishWriting();
  }
};

const handleRefreshPrices = async () => {
  if (materialEditor.data.id) {
    try {
      const data = await materialApi.getById(materialEditor.data.id);
      materialEditor.data.prices = data.prices;
    } catch (e) {
      materialEditor.addError(e as Error);
    }
  }
}

const saveMaterial = async (material: MaterialDto) => {
  await materialForm.value?.validate();
  try {
    materialEditor.startWriting();
    const response = await materialApi.save(material);
    materialEditor.merge(response);
    materialEditor.addSuccess("物料已保存");
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

</script>

