<template>
  <app-page class="material-mgr">

    <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
      <template #form>
        <app-grid-params-field  label="分类">
          <el-cascader v-model="materialGridParams.query.type"
                       :options="materialTypeCascaderOptions"
                       :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                       class="w-full"
                       clearable
                       filterable
                       placeholder="请选择物料分类"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="materialGridParams.query.status" :dictionary="SysDictionary.MaterialStatus" placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="供应商品号">
          <el-input v-model="materialGridParams.query.supplierArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="我司品号">
          <el-input v-model="materialGridParams.query.internalArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商">
          <supplier-select-v2 v-model="materialGridParams.query.supplierId" clearable/>
        </app-grid-params-field>
        <app-grid-params-field label="客户">
          <customer-select-v2 v-model="materialGridParams.query.customerId" clearable/>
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
          <el-table-column label="分类" prop="path" min-width="120"/>
          <el-table-column label="供应商" prop="supplier.shortName" width="120"/>
          <el-table-column label="供应商品号" prop="supplierArticle"  :formatter="appGridFormatter.link(handleEditMaterial)"/>
          <el-table-column label="客户品号" prop="customerArticle" />
          <el-table-column label="我司品号" prop="internalArticle" />
          <el-table-column label="开票品名" prop="invoiceName"/>
          <el-table-column label="开票品名-英" prop="invoiceNameEn"/>
          <el-table-column label="登记客户" prop="customer.shortName" width="120"/>
          <el-table-column label="登记来源" prop="source" width="70" :formatter="appGridFormatter.dict(SysDictionary.MaterialSource)"/>
          <el-table-column label="单位/转换率" prop="purchaseUnit" width="140" v-slot="{row}">
            <span>1 {{ bizDictionary.MaterialUnit.findLabel(row.purchaseUnit) }}</span>
            <span v-if="row.conversionRate != null && row.conversionRate !== 1"> = {{ row.conversionRate }} {{ bizDictionary.MaterialUnit.findLabel(row.baseUnit) }}</span>
          </el-table-column>
          <el-table-column label="价格" prop="price" width="60" align="right"/>
          <el-table-column label="币种" prop="purchaseCurrency" width="60"  :formatter="appGridFormatter.dict(BizDictionary.Currency)"/>
          <el-table-column label="特价" prop="specialPrice" width="50" align="center" :formatter="appGridFormatter.onTrue('是','warning')"/>
          <el-table-column label="独享" prop="exclusivePrice" width="50" align="center"  :formatter="appGridFormatter.onTrue('是','warning')"/>
          <el-table-column label="纱织" prop="construction" width="90"/>
          <el-table-column label="密度" prop="density" width="90"/>
          <el-table-column label="规格" prop="specification" width="90"/>
          <el-table-column label="克重" prop="weight" width="80" align="right"/>
          <el-table-column label="成分" prop="composition" min-width="100"/>
          <el-table-column label="成分-英）" prop="compositionEn" min-width="100"/>
          <el-table-column label="颜色" prop="color" width="100"/>
          <el-table-column label="颜色-英）" prop="colorEn" width="100"/>
          <el-table-column label="起订量" prop="minimumOrderQuantity" width="80" align="right"/>
          <el-table-column label="生产周期-天" prop="productionCycleDays"  align="center"/>
          <el-table-column label="加工方式" prop="technique" min-width="100"/>
          <el-table-column label="物料编码" prop="code" min-width="180"/>
          <el-table-column label="备注" prop="remark" min-width="120"/>
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="100">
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
      <app-editor-view :editor="materialEditor" show-logs @save="saveMaterial(materialEditor.data)">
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
          <el-descriptions :column="2" border label-align="right" title="物料信息">
            <el-descriptions-item label="物料分类">
              <span>{{ materialEditor.data.path || materialEditor.data.type || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="登记来源">
              <app-dict-render :dictionary="SysDictionary.MaterialSource" :value="materialEditor.data.source"/>
            </el-descriptions-item>
            <el-descriptions-item label="供应商">
              <span>{{ materialEditor.data.supplier?.shortName || materialEditor.data.supplier?.name || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="供应商品号">
              <span>{{ materialEditor.data.supplierArticle || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户">
              <span>{{ materialEditor.data.customer?.shortName || materialEditor.data.customer?.name || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户品号">
              <span>{{ materialEditor.data.customerArticle || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="我司品号">
              <span>{{ materialEditor.data.internalArticle || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="开票品名(中)">
              <span>{{ materialEditor.data.invoiceName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="开票品名(英)">
              <span>{{ materialEditor.data.invoiceNameEn || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="采购单位">
              <span>{{ bizDictionary.MaterialUnit.findLabel(materialEditor.data.purchaseUnit) || materialEditor.data.purchaseUnit || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="使用单位">
              <span>{{ bizDictionary.MaterialUnit.findLabel(materialEditor.data.baseUnit) || materialEditor.data.baseUnit || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="采购币种">
              <app-dict-render :dictionary="bizDictionary.Currency" :value="materialEditor.data.purchaseCurrency"/>
            </el-descriptions-item>
            <el-descriptions-item label="转换比率">
              <span>{{ materialEditor.data.conversionRate ?? '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="价格">
              <span>{{ materialEditor.data.price != null ? Utils.formatter.money(materialEditor.data.price, { currency: materialEditor.data.purchaseCurrency }) : '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="特价/独享">
              <span>{{ (materialEditor.data.specialPrice ? '特价 ' : '') + (materialEditor.data.exclusivePrice ? '独享' : '') || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="加工方式">
              <span>{{ materialEditor.data.technique || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="起订量">
              <span>{{ materialEditor.data.minimumOrderQuantity ?? '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="生产周期(天)">
              <span>{{ materialEditor.data.productionCycleDays ?? '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="颜色(中)">
              <span>{{ materialEditor.data.color || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="颜色(英)">
              <span>{{ materialEditor.data.colorEn || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="成分(中)">
              <span>{{ materialEditor.data.composition || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="成分(英)">
              <span>{{ materialEditor.data.compositionEn || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="纱织">
              <span>{{ materialEditor.data.construction || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="密度">
              <span>{{ materialEditor.data.density || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="规格">
              <span>{{ materialEditor.data.specification || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="克重">
              <span>{{ materialEditor.data.weight ?? '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item :span="2" label="备注">
              <span class="whitespace-pre-wrap">{{ materialEditor.data.remark || '-' }}</span>
            </el-descriptions-item>
          </el-descriptions>
          <el-form ref="materialForm" v-if="false"  :model="materialEditor.data" class="px-4" label-width="7em" @submit.prevent disabled>
              <div class="grid grid-cols-2">
                <el-form-item :rules="[{required: true, message: '物料分类必须选择'}]" label="物料分类" prop="type">
                  <el-cascader v-model="materialEditor.data.type"
                               :options="materialTypeCascaderOptions"
                               :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false,emitPath:false }"
                               class="w-full"
                               clearable
                               filterable
                               placeholder="请选择物料分类"/>
                </el-form-item>
                <el-form-item label="登记来源" prop="source">
                  <app-dict-select v-model="materialEditor.data.source" :dictionary="SysDictionary.MaterialSource" placeholder="请选择物料来源"/>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId">
                  <supplier-select-v2 v-model="materialEditor.data.supplierId"/>
                </el-form-item>
                <el-form-item :rules="[{required:true,message:'供应商品号必填'}]" label="供应商品号" prop="supplierArticle">
                  <el-input v-model.trim="materialEditor.data.supplierArticle" clearable maxlength="100"/>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item label="客户" prop="customerId">
                  <customer-select-v2 v-model="materialEditor.data.customerId" clearable placeholder="请选择客户"/>
                </el-form-item>
                <el-form-item label="客户品号" prop="customerArticle">
                  <el-input v-model.trim="materialEditor.data.customerArticle" clearable maxlength="100"/>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item label="我司品号" prop="internalArticle">
                  <el-input v-model.trim="materialEditor.data.internalArticle" clearable maxlength="100"/>
                </el-form-item>
              </div>
              <el-form-item label="备注" prop="remark">
                <el-input v-model.trim="materialEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
              </el-form-item>
              <div class="grid grid-cols-2">
                <el-form-item label="开票品名" prop="invoiceName">
                  <el-input v-model.trim="materialEditor.data.invoiceName" clearable maxlength="200">
                    <template #prepend>中</template>
                  </el-input>
                </el-form-item>
                <el-form-item label="开票品名" prop="invoiceNameEn">
                  <el-input v-model.trim="materialEditor.data.invoiceNameEn" clearable maxlength="300">
                    <template #prepend>英</template>
                  </el-input>
                </el-form-item>
              </div>
              <div class="grid grid-cols-4">
                <el-form-item label="采购单位" prop="purchaseUnit">
                  <app-dict-select v-model="materialEditor.data.purchaseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="采购单位" clearable/>
                </el-form-item>
                <el-form-item label="使用单位" prop="baseUnit">
                  <app-dict-select v-model="materialEditor.data.baseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="使用单位" clearable/>
                </el-form-item>
                <el-form-item label="采购币种" prop="purchaseCurrency">
                  <app-dict-select v-model="materialEditor.data.purchaseCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="币种"/>
                </el-form-item>
                <el-form-item label="转换比率" prop="conversionRate">
                  <el-input v-model="materialEditor.data.conversionRate" clearable type="number"/>
                </el-form-item>
              </div>
              <div class="grid grid-cols-4">
                <el-form-item label="加工方式" prop="technique">
                  <el-input v-model.trim="materialEditor.data.technique" clearable maxlength="200"/>
                </el-form-item>
                <el-form-item label="起订量" prop="minimumOrderQuantity">
                  <el-input v-model="materialEditor.data.minimumOrderQuantity" clearable type="number" placeholder="起订量"/>
                </el-form-item>
                <el-form-item label="生产周期" prop="productionCycleDays">
                  <el-input v-model="materialEditor.data.productionCycleDays" clearable type="number" placeholder="天">
                    <template #suffix>天</template>
                  </el-input>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item label="价格" prop="price">
                  <div class="flex space-x-2 w-full">
                    <el-input v-model="materialEditor.data.price" clearable type="number"/>
                    <el-checkbox v-model="materialEditor.data.specialPrice">特价</el-checkbox>
                    <el-checkbox v-model="materialEditor.data.exclusivePrice">独享</el-checkbox>
                  </div>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item label="颜色" prop="color">
                  <el-input v-model.trim="materialEditor.data.color" clearable maxlength="100">
                    <template #prepend>中</template>
                  </el-input>
                </el-form-item>
                <el-form-item label="颜色" prop="colorEn">
                  <el-input v-model.trim="materialEditor.data.colorEn" clearable maxlength="100">
                    <template #prepend>英</template>
                  </el-input>
                </el-form-item>
              </div>
              <div class="grid grid-cols-2">
                <el-form-item label="成分" prop="composition">
                  <el-input v-model.trim="materialEditor.data.composition" clearable maxlength="100">
                    <template #prepend>中</template>
                  </el-input>
                </el-form-item>
                <el-form-item label="成分" prop="compositionEn">
                  <el-input v-model.trim="materialEditor.data.compositionEn" clearable maxlength="200">
                    <template #prepend>英</template>
                  </el-input>
                </el-form-item>
              </div>
              <div class="grid grid-cols-4">
                <el-form-item label="纱织" prop="construction">
                  <el-input v-model.trim="materialEditor.data.construction" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="密度" prop="density">
                  <el-input v-model.trim="materialEditor.data.density" clearable maxlength="100"/>
                </el-form-item>
                <el-form-item label="规格" prop="specification">
                  <el-input v-model.trim="materialEditor.data.specification" clearable maxlength="50"/>
                </el-form-item>
                <el-form-item label="克重" prop="weight">
                  <el-input v-model="materialEditor.data.weight" clearable type="number"/>
                </el-form-item>
              </div>
          </el-form>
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
import materialTypeApi from "@/application/api/materialTypeApi.ts";
import type MaterialTypeDto from "@/application/model/dto/MaterialTypeDto";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import AppFieldSet from "@/framework/component/AppFieldSet.vue";
import BizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import Utils from "@/framework/util/Utils.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";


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
  materialEditor.edit({});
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

