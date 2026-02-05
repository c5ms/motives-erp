<template>
  <app-page class="material-price-mgr">
    <app-grid-view :grid="priceGrid" pagination query-form-label-width="5em" show-query-form @query="queryPrice">
      <template #form>
        <app-grid-params-field class="w-[40em]" label="物料类型" newLine>
          <el-cascader v-model="priceGridParams.query.type"
                       :options="materialTypeCascaderOptions"
                       :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                       class="w-full"
                       clearable
                       filterable
                       placeholder="请选择物料分类"/>
        </app-grid-params-field>
        <app-grid-params-field label="品号">
          <el-input v-model="priceGridParams.query.supplierProductNo" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="我司品号">
          <el-input v-model="priceGridParams.query.internalArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select-v2 v-model="priceGridParams.query.supplierId" clearable/>
        </app-grid-params-field>
        <app-grid-params-field label="品名">
          <el-input v-model="priceGridParams.query.invoiceName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="币种">
          <app-dict-select v-model="priceGridParams.query.purchaseCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="特价">
          <el-select v-model="priceGridParams.query.specialPrice" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-params-field>
        <app-grid-params-field label="专享">
          <el-select v-model="priceGridParams.query.exclusive" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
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
          <el-table-column label="品号" prop="material.supplierArticle" min-width="130"/>
          <el-table-column label="开票品名" prop="material.invoiceName" min-width="150"/>
          <el-table-column label="纱织" prop="material.construction"/>
          <el-table-column label="密度" prop="material.density"/>
          <el-table-column label="颜色" prop="material.color" />
<!--          <el-table-column label="成分" prop="material.composition" min-width="150"/>-->
          <el-table-column label="供应商" prop="supplier.shortName" />
          <el-table-column label="客户" prop="customer.name" />
          <el-table-column label="价格" prop="price" v-slot="{row}" align="right" width="90">
            <span class="font-semibold">{{ row.price }}</span>
          </el-table-column>
          <el-table-column label="币种" prop="material.purchaseCurrency" align="center" width="60" :formatter="appGridFormatter.dict(bizDictionary.Currency)"/>
          <el-table-column label="特价" prop="specialPrice" align="center" width="60" :formatter="appGridFormatter.onTrue('特价','warning')"/>
          <el-table-column label="专享" prop="exclusive" align="center" width="60" :formatter="appGridFormatter.onTrue('专享','warning')"/>
          <el-table-column label="状态" prop="status" align="center" width="60" :formatter="appGridFormatter.dict(SysDictionary.MaterialPriceStatus)"/>
          <el-table-column label="生效日期" prop="enabledDate" align="center" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="120">
            <el-button-group>
              <el-button :disabled="!MaterialPriceService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button :disabled="!MaterialPriceService.canDelete(row)" :icon="Delete" @click="handleDelete(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyPrice(row)" title="复制价格"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="priceEditor" :title="priceEditor.data.id ? '编辑价格' : '新建价格'" height="550px" width="500px">
      <app-editor-view :editor="priceEditor" show-logs @save="savePrice">
        <template #buttons>
          <el-button :icon="Save" :loading="priceEditor.isLoading" @click="savePrice(priceEditor.data)">保存</el-button>
        </template>

        <template #default>
          <el-form ref="priceForm" :model="priceEditor.data" class="px-4" label-width="7em" @submit.prevent>
            <el-form-item :rules="[{required:true,message:'物料必填'}]" label="物料" prop="materialId">
<!--              <material-select-v2 v-model="priceEditor.data.materialId" clearable @select="handleMaterialSelect"/>-->
              <material-cell v-model:material="selectedMaterial"
                             v-model:materialId="priceEditor.data.materialId"
                             class="w-full mt-1"
                             editable
                             border
                             :columns="2"
                             show-main
                             show-others
                             @select="handleMaterialSelect"/>
            </el-form-item>
            <el-form-item :rules="[{required:true,message:'价格必填'}]" label="价格" prop="price">
              <el-input type="number" v-model="priceEditor.data.price" :controls="false" :min="0" :precision="2" />
            </el-form-item>
            <el-form-item label="特价" prop="specialPrice">
              <el-checkbox v-model="priceEditor.data.specialPrice"/>
            </el-form-item>
            <el-form-item label="客户独享" prop="exclusive">
              <el-checkbox v-model="priceEditor.data.exclusive" @change="handleExclusiveChange"/>
            </el-form-item>
            <el-form-item
              :rules="priceEditor.data.exclusive ? [{required:true,message:'客户独享时必须选择客户'}] : []"
              label="客户"
              prop="customerId">
              <customer-select-v2 v-model="priceEditor.data.customerId" :disabled="!priceEditor.data.exclusive"/>
            </el-form-item>
          </el-form>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, ref, useTemplateRef} from "vue";
import {Add, CheckOne, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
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
import MaterialPriceService from "@/application/service/MaterialPriceService.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type MaterialTypeDto from "@/application/model/dto/MaterialTypeDto";
import MaterialCategory from "@/application/model/enums/MaterialCategory.ts";
import XEUtils from "xe-utils/ctor";
import MaterialSelectV2 from "@/application/view/support/select/MaterialSelectV2.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import AppTag from "@/framework/component/AppTag.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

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
    price: undefined,
    specialPrice: false,
    exclusive: false,
    customerId: undefined
  });
  selectedMaterial.value = null;
};

const handleExclusiveChange = (value: boolean) => {
  if (!value) {
    priceEditor.data.customerId = undefined;
  }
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

const handleDelete = async (price: MaterialPriceDto) => {
  if (!price?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要删除该价格吗？');
  try {
    await materialPriceApi.delete(price.id!);
    Notifier.messageSuccess("价格已删除");
    await queryPrice();
  } catch (e) {
    Notifier.messageError((e as Error).message);
  }
};

const handleCopyPrice = async (price: MaterialPriceDto) => {
  if (!price?.id) {
    return;
  }
  try {
    // 获取完整的价格数据
    const fullPrice = await materialPriceApi.getById(price.id!);

    // 复制价格记录，清除id和状态相关字段
    const cloned: MaterialPriceSaveCommand = {
      materialId: fullPrice.materialId,
      price: fullPrice.price,
      specialPrice: fullPrice.specialPrice,
      exclusive: fullPrice.exclusive,
      customerId: fullPrice.customerId
    };

    priceEditor.edit(cloned);
    if (fullPrice.material) {
      selectedMaterial.value = fullPrice.material as MaterialVo;
    }
  } catch (e) {
    console.error('复制价格失败:', e);
    priceEditor.addError(e as Error);
  }
};

onMounted(() => {
  queryPrice();
  loadMaterialTypes();
});


</script>
