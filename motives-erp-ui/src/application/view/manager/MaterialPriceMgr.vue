<template>
  <app-page class="material-price-mgr">
    <app-grid-view :grid="priceGrid" pagination query-form-label-width="5em" show-query-form @query="queryPrice">
      <template #form>
        <app-grid-params-field class="w-[40em]" label="物料类型">
          <el-cascader v-model="priceGridParams.query.type"
                       :options="materialTypeCascaderOptions"
                       :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                       class="w-full"
                       clearable
                       filterable
                       placeholder="请选择物料分类"/>
        </app-grid-params-field>
        <br>

        <app-grid-params-field label="品号">
          <el-input v-model="priceGridParams.query.supplierProductNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="我司品号">
          <el-input v-model="priceGridParams.query.internalMaterialNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select-v2 v-model="priceGridParams.query.supplierId" clearable/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="priceGridParams.query.status" :dictionary="SysDictionary.MaterialPriceStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreatePrice">新建价格</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryPrice()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryPrice(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="priceGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="80"/>
          <el-table-column v-slot="{row}" label="物料" min-width="300">
            <material-cell :columns="4" :material="row.material" show-main/>
          </el-table-column>
          <el-table-column v-slot="{row}" label="供应商" min-width="150">
            <supplier-cell v-if="row.supplier" :supplier="row.supplier"/>
            <span v-else-if="row.material?.supplierId" class="text-gray-400">供应商 #{{ row.material.supplierId }}</span>
          </el-table-column>
          <el-table-column v-slot="{row}" align="right" label="价格" prop="price" width="120">
            <div class="space-y-1">
              <span class="font-semibold text-lg">{{ utils.formatter.money(row.price) }}</span>
              <div v-if="row.material?.purchaseCurrency" class="text-xs text-gray-500">
                {{ bizDictionary.Currency.findLabel(row.material.purchaseCurrency) }}
              </div>
            </div>
          </el-table-column>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialPriceStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="登记日期" prop="registerDate" width="120"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" align="center" label="启用日期" prop="enabledDate" width="120"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="120">
            <el-button-group>
              <el-button v-if="MaterialPriceService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="priceEditor" :title="priceEditor.data.id ? '编辑价格' : '新建价格'" height="400px" width="500px">
      <app-editor-view :editor="priceEditor" show-logs @save="savePrice">
        <template #buttons>
          <el-button :icon="Save" :loading="priceEditor.isLoading" @click="savePrice(priceEditor.data)">保存</el-button>
        </template>

        <template #default>
          <el-form ref="priceForm" :model="priceEditor.data" class="px-4" label-width="7em" @submit.prevent>
            <el-form-item :rules="[{required:true,message:'物料必填'}]" label="物料" prop="materialId">
              <material-select-v2 v-model="priceEditor.data.materialId" clearable @select="handleMaterialSelect"/>
              <material-cell :material="selectedMaterial"
                             :materialId="priceEditor.data.materialId"
                             class="w-full"
                             border
                             show-main
                             show-others/>
            </el-form-item>
            <el-form-item :rules="[{required:true,message:'价格必填'}]" label="价格" prop="price">
              <el-input-number v-model="priceEditor.data.price" :controls="false" :min="0" :precision="2" style="width: 100%"/>
            </el-form-item>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef} from "vue";
import {Add, CheckOne, Save, Search, Undo} from "@icon-park/vue-next";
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
import materialPriceApi from "@/application/api/materialPriceApi.ts";
import type MaterialPriceDto from "@/application/model/dto/MaterialPriceDto";
import type MaterialPriceQuery from "@/application/model/query/MaterialPriceQuery";
import type MaterialPriceSaveCommand from "@/application/model/command/MaterialPriceSaveCommand";
import {SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import type MaterialDto from "@/application/model/dto/MaterialDto.ts";
import type MaterialVo from "@/application/model/vo/MaterialVo.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import MaterialCell from "@/application/view/support/cell/MaterialCell.vue";
import SupplierCell from "@/application/view/support/cell/SupplierCell.vue";
import MaterialPriceService from "@/application/service/MaterialPriceService.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type MaterialTypeDto from "@/application/model/dto/MaterialTypeDto";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import XEUtils from "xe-utils/ctor";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";

const priceForm = useTemplateRef<FormInstance>("priceForm");
const priceEditor = useDataEditor<MaterialPriceSaveCommand>();
const priceGrid = useDataGrid<MaterialPriceDto>();
const priceGridParams = useDataGridParams<MaterialPriceQuery>({});
const selectedMaterial = ref<MaterialVo | null>(null);
const materialTypeCascaderOptions = ref<any[]>([]);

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

const queryPrice = async (reset: boolean = false) => {
  try {
    reset && priceGridParams.reset();
    priceGrid.startLoading();
    const result = await materialPriceApi.query(priceGridParams.query, priceGrid.pagination);
    priceGrid.updatePage(result);
  } finally {
    priceGrid.finishLoading();
  }
};

const handleCreatePrice = () => {
  priceEditor.edit({
    materialId: undefined,
    price: undefined
  });
  selectedMaterial.value = null;
};

const handleMaterialSelect = (material: MaterialDto | null) => {
  selectedMaterial.value = material as MaterialVo;
};


const savePrice = async (command: MaterialPriceSaveCommand) => {
  await priceForm.value?.validate();
  try {
    priceEditor.startWriting();
    await materialPriceApi.save(command);
    priceEditor.addSuccess("价格已保存");
    priceEditor.close();
    await queryPrice();
  } catch (e) {
    priceEditor.addError(e as Error);
  } finally {
    priceEditor.finishWriting();
  }
};

const handleSubmit = async (price: MaterialPriceDto) => {
  if (!price?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该价格吗？提交后将更新物料的当前价格');
  try {
    await materialPriceApi.submit(price.id!);
    Notifier.messageSuccess("价格已提交");
    await queryPrice();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

onMounted(() => {
  queryPrice();
  loadMaterialTypes();
});


</script>
