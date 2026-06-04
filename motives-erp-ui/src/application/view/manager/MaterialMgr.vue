<template>
  <app-page class="material-mgr">
    <app-grid-view :grid="materialGrid" pagination query-form-label-width="5em" show-query-form @query="queryMaterial">
      <template #form>
        <app-grid-param label="分类">
          <el-cascader v-model="materialGridParams.query.typeId" :options="materialTypeCascaderOptions" :props="{ value: 'code', label: 'name', children: 'children', checkStrictly: false, emitPath: false }" class="w-full" clearable filterable placeholder="请选择物料分类" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="materialGridParams.query.status" :dictionary="SysDictionary.MaterialStatus" placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商品号">
          <el-input v-model="materialGridParams.query.supplierArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="我司品号">
          <el-input v-model="materialGridParams.query.internalArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="客户品号">
          <el-input v-model="materialGridParams.query.customerArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="关键字">
          <el-input v-model="materialGridParams.query.keyword" clearable placeholder="搜索供应商品号和我司品号">
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="materialGridParams.query.supplierId" clearable />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="materialGridParams.query.customerId" clearable />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateMaterial">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryMaterial()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryMaterial(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="materialGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="90" />
          <el-table-column label="分类" prop="type.path" min-width="130" />
          <el-table-column label="供应商" prop="supplier.shortName" width="130" />
          <el-table-column label="供应商品号" prop="supplierArticle" :formatter="appGridFormatter.link(handleEditMaterial)" min-width="100" />
          <el-table-column label="客户品号" prop="customerArticle" />
          <el-table-column label="我司品号" prop="internalArticle" />
          <el-table-column label="开票品名" prop="invoiceName" min-width="100" />
          <el-table-column label="开票品名-英" prop="invoiceNameEn" min-width="100" />
          <el-table-column label="登记客户" prop="customer.shortName" width="130" />
          <el-table-column label="客户指定" prop="isCustomerSpecified" width="80" align="center" :formatter="appGridFormatter.boolean('客户指定', '自主开发')" />
          <el-table-column label="单位/转换率" prop="purchaseUnit" width="120" v-slot="{ row }">
            <span>1 {{ bizDictionary.MaterialUnit.findLabel(row.purchaseUnit) }}</span>
            <span v-if="row.conversionRate != null && row.conversionRate !== 1">= {{ row.conversionRate }} {{ bizDictionary.MaterialUnit.findLabel(row.baseUnit) }}</span>
          </el-table-column>
          <el-table-column label="规格" prop="specification" width="90" />
          <el-table-column label="颜色" prop="color" width="100" />
          <el-table-column label="颜色-英" prop="colorEn" width="100" />
          <el-table-column label="成分" prop="composition" min-width="100" />
          <el-table-column label="成分-英" prop="compositionEn" min-width="100" />
          <el-table-column label="纱织" prop="construction" width="90" />
          <el-table-column label="密度" prop="density" width="90" />
          <el-table-column label="克重" prop="weight" width="80" align="right" />
          <el-table-column label="起订量" prop="minimumOrderQuantity" width="80" align="right" />
          <el-table-column label="生产周期-天" prop="productionCycleDays" align="right" />
          <el-table-column label="加工方式" prop="technique" min-width="100" />
          <!--          <el-table-column label="编码" prop="code" min-width="180"/>-->
          <el-table-column label="备注" prop="remark" min-width="130" />
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="80" :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button-group>
              <el-button v-if="MaterialService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="MaterialService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="MaterialService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyMaterial(row)"></el-button>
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
            <el-button :disabled="!MaterialService.canEdit(materialEditor.data)" :icon="Check" :loading="materialEditor.isLoading" @click="saveMaterial(materialEditor.data)">保存</el-button>
            <el-button :disabled="!MaterialService.canSubmit(materialEditor.data)" :icon="CircleCheck" :loading="materialEditor.isLoading" @click="handleSubmit(materialEditor.data)">提交</el-button>
            <el-button :disabled="!MaterialService.canEnable(materialEditor.data)" :icon="CircleCheck" :loading="materialEditor.isLoading" @click="handleEnable(materialEditor.data)">启用</el-button>
            <el-button :disabled="!MaterialService.canDisable(materialEditor.data)" :icon="CircleClose" :loading="materialEditor.isLoading" @click="handleDisable(materialEditor.data)">禁用</el-button>
            <el-button :disabled="!MaterialService.canDelete(materialEditor.data)" :icon="Delete" :loading="materialEditor.isLoading" @click="deleteMaterial(materialEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <el-form ref="materialForm" :model="materialEditor.data" class="px-4" label-width="7em" @submit.prevent>
            <div class="grid grid-cols-2">
              <el-form-item :rules="[{ required: true, message: '物料分类必须选择' }]" label="物料分类" prop="typeId">
                <el-cascader v-model="materialEditor.data.typeId" :options="materialTypeCascaderOptions" :props="{ value: 'id', label: 'name', children: 'children', checkStrictly: false, emitPath: false }" class="w-full" clearable filterable placeholder="请选择物料分类" />
              </el-form-item>
              <el-form-item label="客户指定" prop="isCustomerSpecified">
                <el-checkbox v-model="materialEditor.data.isCustomerSpecified">客户指定物料</el-checkbox>
              </el-form-item>
            </div>
            <div class="grid grid-cols-2">
              <el-form-item :rules="[{ required: true, message: '供应商必填' }]" label="供应商" prop="supplierId">
                <supplier-select-v2 v-model="materialEditor.data.supplierId" />
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '供应商品号必填' }]" label="供应商品号" prop="supplierArticle">
                <el-input v-model.trim="materialEditor.data.supplierArticle" clearable maxlength="100" />
              </el-form-item>
            </div>
            <div class="grid grid-cols-2">
              <el-form-item label="客户" prop="customerId">
                <customer-select-v2 v-model="materialEditor.data.customerId" clearable placeholder="请选择客户" />
              </el-form-item>
              <el-form-item label="客户品号" prop="customerArticle">
                <el-input v-model.trim="materialEditor.data.customerArticle" clearable maxlength="100" />
              </el-form-item>
            </div>
            <div class="grid grid-cols-2">
              <el-form-item label="我司品号" prop="internalArticle">
                <el-input v-model.trim="materialEditor.data.internalArticle" clearable maxlength="100">
                  <template #append>
                    <el-button type="success" :icon="Refresh" class="internal-article-gen-btn" @click="handleGenerateInternalArticle">生成</el-button>
                  </template>
                </el-input>
              </el-form-item>
            </div>
            <el-form-item label="备注" prop="remark">
              <el-input v-model.trim="materialEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea" />
            </el-form-item>
            <el-divider content-position="left">报关信息</el-divider>
            <div class="grid grid-cols-2">
              <el-form-item label="HS编码" prop="hsCode">
                <el-input v-model.trim="materialEditor.data.hsCode" clearable maxlength="20" placeholder="海关编码" />
              </el-form-item>
              <el-form-item label="报关单位" prop="customsUnit">
                <el-input v-model.trim="materialEditor.data.customsUnit" clearable maxlength="20" placeholder="报关单位" />
              </el-form-item>
            </div>
            <el-form-item label="申报要素" prop="gdsModelDesc">
              <el-input v-model.trim="materialEditor.data.gdsModelDesc" :rows="3" clearable maxlength="1000" show-word-limit type="textarea" placeholder="规格型号描述/申报要素" />
            </el-form-item>
            <el-divider />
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
                <app-dict-select v-model="materialEditor.data.purchaseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="采购单位" clearable />
              </el-form-item>
              <el-form-item label="使用单位" prop="baseUnit">
                <app-dict-select v-model="materialEditor.data.baseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="使用单位" clearable />
              </el-form-item>
              <el-form-item label="转换比率" prop="conversionRate">
                <el-input v-model="materialEditor.data.conversionRate" clearable type="number" />
              </el-form-item>
            </div>
            <div class="grid grid-cols-4">
              <el-form-item label="加工方式" prop="technique">
                <el-input v-model.trim="materialEditor.data.technique" clearable maxlength="200" />
              </el-form-item>
              <el-form-item label="起订量" prop="minimumOrderQuantity">
                <el-input v-model="materialEditor.data.minimumOrderQuantity" clearable type="number" placeholder="起订量" />
              </el-form-item>
              <el-form-item label="生产周期" prop="productionCycleDays">
                <el-input v-model="materialEditor.data.productionCycleDays" clearable type="number" placeholder="天">
                  <template #suffix>天</template>
                </el-input>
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
                <el-input v-model.trim="materialEditor.data.construction" clearable maxlength="100" />
              </el-form-item>
              <el-form-item label="密度" prop="density">
                <el-input v-model.trim="materialEditor.data.density" clearable maxlength="100" />
              </el-form-item>
              <el-form-item label="规格" prop="specification">
                <el-input v-model.trim="materialEditor.data.specification" clearable maxlength="50" />
              </el-form-item>
              <el-form-item label="克重" prop="weight">
                <el-input v-model="materialEditor.data.weight" clearable type="number" />
              </el-form-item>
            </div>
          </el-form>

          <el-divider content-position="left">物料价格列表</el-divider>
          <el-table :data="materialPrices" :loading="loadingPrices" border empty-text="暂无生效价格" max-height="200" show-overflow-tooltip>
            <el-table-column label="编号" prop="no" width="150" />
            <el-table-column label="价格类型" width="100" align="center" v-slot="{ row }">
              <app-tag v-if="row.priceType === MaterialPriceType.STANDARD" type="primary">标准价</app-tag>
              <app-tag v-if="row.priceType === MaterialPriceType.SPECIAL" type="warning">特价</app-tag>
              <app-tag v-if="row.priceType === MaterialPriceType.EXCLUSIVE" type="danger">独占价</app-tag>
            </el-table-column>
            <el-table-column label="客户" prop="customer.shortName" width="120" />
            <el-table-column label="含税单价" prop="price" width="100" align="right" :formatter="appGridFormatter.number(2)" />
            <el-table-column :formatter="appGridFormatter.dict(BizDictionary.Currency)" label="币种" prop="currency" width="80" align="center" />
            <el-table-column :formatter="appGridFormatter.dict(SysDictionary.MaterialPriceStatus)" label="状态" prop="status" width="100" align="center" />
            <el-table-column label="是否禁用" width="90" align="center" v-slot="{ row }">
              <el-tag v-if="row.disabled" type="danger">禁用</el-tag>
              <el-tag v-else type="success">启用</el-tag>
            </el-table-column>
            <el-table-column label="备注" prop="remark" min-width="150" />
          </el-table>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef, watch } from 'vue';
import { Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search, Refresh } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from '@/framework/component/AppGridView.vue';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import materialApi from '@/application/api/materialApi.ts';
import materialPriceApi from '@/application/api/materialPriceApi.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import type { MaterialPriceDto } from '@/application/model/dto/MaterialPriceDto';
import type { MaterialQuery } from '@/application/model/query/MaterialQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import XEUtils from 'xe-utils/ctor';
import MaterialService from '@/application/service/MaterialService.ts';
import MaterialCategory from '@/application/model/enums/MaterialCategory.ts';
import materialTypeApi from '@/application/api/materialTypeApi.ts';
import type { MaterialTypeDto } from '@/application/model/dto/MaterialTypeDto';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import AppTag from '@/framework/component/AppTag.vue';
import { MaterialPriceType } from '@/application/model/enums/MaterialPriceType';

const materialForm = useTemplateRef<FormInstance>('materialForm');
const materialEditor = useDataEditor<MaterialDto>();
const materialGrid = useDataGrid<MaterialDto>();
const materialGridParams = useDataGridParams<MaterialQuery>({});
const materialTypeCascaderOptions = ref<any[]>([]);
const materialPrices = ref<MaterialPriceDto[]>([]);
const loadingPrices = ref(false);

const loadMaterialTypes = async () => {
  try {
    const result = await materialTypeApi.listAll();

    const fabricTree = XEUtils.toArrayTree(
      result.filter(item => item.category === MaterialCategory.FABRIC.name),
      {
        parentKey: 'parentId',
        key: 'id',
      },
    );
    const accessoryTree = XEUtils.toArrayTree(
      result.filter(item => item.category === MaterialCategory.ACCESSORY.name),
      {
        parentKey: 'parentId',
        key: 'id',
      },
    );

    materialTypeCascaderOptions.value = [
      {
        id: -1,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.FABRIC.name),
        category: MaterialCategory.FABRIC.name,
        children: fabricTree,
      } as MaterialTypeDto,
      {
        id: -2,
        name: SysDictionary.MaterialCategory.findLabel(MaterialCategory.ACCESSORY.name),
        category: MaterialCategory.ACCESSORY.name,
        children: accessoryTree,
      } as MaterialTypeDto,
    ];
  } catch (e) {
    console.error('加载物料分类失败:', e);
  }
};

const loadMaterialPrices = async () => {
  if (!materialEditor.data.id) {
    materialPrices.value = [];
    return;
  }
  loadingPrices.value = true;
  try {
    materialPrices.value = await materialPriceApi.listEnabledByMaterial(materialEditor.data.id);
  } catch (e) {
    console.error('加载物料价格失败:', e);
    materialPrices.value = [];
  } finally {
    loadingPrices.value = false;
  }
};

watch(() => materialEditor.data.id, loadMaterialPrices);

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
  await Notifier.messageConfirm('您确定要删除该物料吗？');
  try {
    materialEditor.startWriting();
    await materialApi.delete(material.id);
    await queryMaterial();
    materialEditor.addWarning('物料已删除');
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
    delete copy.internalArticle;
    materialEditor.edit(copy);
  } catch (e) {
    materialEditor.addError(e as Error);
  }
};

const handleSubmit = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该物料吗？');
  try {
    materialEditor.startWriting();
    const resp = await materialApi.submit(material.id!);
    materialEditor.addSuccess('已提交');
    materialEditor.merge(resp);
    Notifier.messageSuccess('已提交');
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
  await Notifier.messageConfirm('您确定要启用该物料吗？');
  try {
    materialEditor.startWriting();
    const resp = await materialApi.enable(material.id!);
    materialEditor.addSuccess('已启用');
    materialEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryMaterial();
  } finally {
    materialEditor.finishWriting();
  }
};

const handleDisable = async (material: MaterialDto) => {
  if (!material?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该物料吗？');
  try {
    materialEditor.startWriting();
    const resp = await materialApi.disable(material.id!);
    materialEditor.addSuccess('已禁用');
    materialEditor.merge(resp);
    Notifier.messageSuccess('已禁用');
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
    materialEditor.addSuccess('物料已保存');
    await queryMaterial();
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

const handleGenerateInternalArticle = async () => {
  try {
    materialEditor.startWriting();
    const generatedNo = await materialApi.generateInternalArticle();
    materialEditor.data.internalArticle = generatedNo;
  } catch (e) {
    materialEditor.addError(e as Error);
  } finally {
    materialEditor.finishWriting();
  }
};

onMounted(() => {
  loadMaterialTypes();
  queryMaterial();
});
</script>

<style scoped>
.internal-article-gen-btn {
  background-color: #67c23a;
  border-color: #67c23a;
  color: #fff;
}
.internal-article-gen-btn:hover {
  background-color: #85ce61;
  border-color: #85ce61;
}
</style>
