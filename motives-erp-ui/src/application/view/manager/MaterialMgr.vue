<template>
  <app-page class="material-mgr">

    <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
      <template #form>
        <app-grid-params-field class="w-[40em]" label="物料类型">
          <el-cascader v-model="materialGridParams.query.type"
                       :options="materialTypeCascaderOptions"
                       :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                       class="w-full"
                       clearable
                       filterable
                       placeholder="请选择物料分类"/>
        </app-grid-params-field>
        <br>

        <app-grid-params-field label="品号">
          <el-input v-model="materialGridParams.query.supplierProductNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="我司品号">
          <el-input v-model="materialGridParams.query.internalMaterialNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select-v2 v-model="materialGridParams.query.supplierId" clearable/>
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
          <el-table-column label="ID" prop="id" width="90"/>
          <el-table-column label="分类" min-width="120" prop="path"/>
          <el-table-column :formatter="appGridFormatter.link(handleEditMaterial)" label="供应商品号" min-width="130" prop="supplierMaterialNo"/>
          <el-table-column label="我司品号" min-width="130" prop="internalMaterialNo"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialSource)" label="开发类型" prop="source" width="90"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column v-slot="{row}" label="单位" prop="purchaseUnit" width="140">
            <div class="justify-center items-center space-x-1">
              <span>1</span>
              <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.purchaseUnit" plain/>
              <span>=</span>
              <span>{{ row.conversionRate }}</span>
              <app-dict-render :dictionary="bizDictionary.MaterialUnit" :value="row.baseUnit" plain/>
            </div>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="价格" width="80">
            <span>{{ utils.formatter.number(row.purchasePrice, {digits: 2}) }}</span>
            <span>{{ bizDictionary.Currency.findLabel(row.purchaseCurrency) }}</span>
          </el-table-column>
          <el-table-column label="规格" prop="specification" width="100"/>
          <el-table-column label="成分" prop="composition"/>
          <el-table-column label="颜色" prop="color" width="140"/>
          <el-table-column v-slot="{row}" align="center" label="特价" width="80">
            <app-tag v-if="row.specialPrice" type="warning">特价</app-tag>
          </el-table-column>
          <el-table-column label="物料编码" min-width="200" prop="code"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)" align="center" fixed="right" label="状态" prop="status" width="80"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="100">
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
                  <el-form-item :rules="[{required:true,message:'供应商必填'}]" class="grow" label="供应商" prop="supplierId">
                    <supplier-select-v2 v-model="materialEditor.data.supplierId"/>
                  </el-form-item>

                  <el-form-item label="特价" label-width="4em" prop="specialPrice">
                    <el-checkbox v-model="materialEditor.data.specialPrice"/>
                  </el-form-item>
                </div>
                <el-form-item :rules="[{required:true,message:'品号必填'}]" label="品号" prop="supplierMaterialNo">
                  <el-input v-model.trim="materialEditor.data.supplierMaterialNo" clearable maxlength="100"/>
                </el-form-item>

                <el-form-item label="开票品名" prop="invoiceName">
                  <el-input v-model.trim="materialEditor.data.invoiceName" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item label="报关品名" prop="customsName">
                  <el-input v-model.trim="materialEditor.data.customsName" clearable maxlength="200"/>
                </el-form-item>

                <el-form-item :rules="[{required: true, message: '物料分类必须选择'}]" label="物料分类" prop="type">
                  <el-cascader v-model="materialEditor.data.type"
                               :options="materialTypeCascaderOptions"
                               :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                               class="w-full"
                               clearable
                               filterable
                               placeholder="请选择物料分类"/>
                </el-form-item>
                <el-form-item label="开发类型" prop="source">
                  <app-dict-select v-model="materialEditor.data.source" :dictionary="SysDictionary.MaterialSource" placeholder="请选择物料来源"/>
                </el-form-item>
                <el-form-item label="我司品号" prop="internalMaterialNo">
                  <el-input v-model.trim="materialEditor.data.internalMaterialNo" clearable maxlength="100"/>
                </el-form-item>
                <div class="grid grid-cols-2">
                  <el-form-item label="采购单位" prop="purchaseUnit">
                    <app-dict-select v-model="materialEditor.data.purchaseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="请选择采购单位"/>
                  </el-form-item>
                  <el-form-item label="采购币种" prop="purchaseCurrency">
                    <app-dict-select v-model="materialEditor.data.purchaseCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择采购币种"/>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <el-form-item label="使用单位" prop="baseUnit">
                    <app-dict-select v-model="materialEditor.data.baseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="请选择使用单位"/>
                  </el-form-item>
                  <el-form-item label="转换比率" prop="conversionRate">
                    <el-input v-model="materialEditor.data.conversionRate" clearable type="number"/>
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
                  <el-input v-model.trim="materialEditor.data.width" clearable maxlength="50" type="number"/>
                </el-form-item>
                <el-form-item label="克重" prop="weight">
                  <el-input v-model="materialEditor.data.weight" clearable type="number"/>
                </el-form-item>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="materialEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
                </el-form-item>
              </el-form>
            </div>
            <div class="flex-2  border-gray-200 ">
              <app-panel :icon="Money" class="h-full" title="英文属性">

              </app-panel>
            </div>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>


  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef} from "vue";
import {Add, CheckOne, CloseOne, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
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
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import XEUtils from "xe-utils/ctor";
import MaterialService from "@/application/service/MaterialService.ts";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import MaterialStatus from "@/application/model/enums/MaterialStatus.ts";
import MaterialSource from "@/application/model/enums/MaterialSource.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import utils from "@/framework/util/Utils.ts";
import AppTag from "@/framework/component/AppTag.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Money} from "@element-plus/icons-vue";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type MaterialTypeDto from "@/application/model/dto/MaterialTypeDto";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";


const materialForm = useTemplateRef<FormInstance>("materialForm");
const materialEditor = useDataEditor<MaterialDto>();
const materialGrid = useDataGrid<MaterialDto>();
const materialGridParams = useDataGridParams<MaterialQuery>({});
const materialTypeCascaderOptions = ref<any[]>([])

const loadMaterialTypes = async () => {
  try {
    const result = await materialTypeApi.listAll();

    const fabricTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.FABRIC.name), {
      parentKey: 'parentId',
      key: 'id',
    });
    const accessoryTree = XEUtils.toArrayTree(result.filter(item => item.category === MaterialCategory.ACCESSORY.name), {
      parentKey: 'parentId',
      key: 'id',
    });

    materialTypeCascaderOptions.value = [
      {
        id: -1,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.FABRIC.name),
        category: MaterialCategory.FABRIC.name,
        children: fabricTree
      } as MaterialTypeDto,
      {
        id: -2,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.ACCESSORY.name),
        category: MaterialCategory.ACCESSORY.name,
        children: accessoryTree
      } as MaterialTypeDto
    ]

  } catch (e) {
    console.error('加载物料分类失败:', e);
  }
}

const queryMaterial = async (reset: boolean = false) => {
  try {
    reset && materialGridParams.reset();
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

const handleEditMaterial = async (material: MaterialDto) => {
  try {
    materialEditor.edit(material);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleCreateMaterial = () => {
  materialEditor.edit({
    status: MaterialStatus.DRAFT.name,
    nature: MaterialSource.SELF.name,
    path: []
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

onMounted(() => {
  loadMaterialTypes();
  queryMaterial()
});
</script>

