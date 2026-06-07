<template>
  <app-page class="material-register-order-mgr">
    <app-grid-view :grid="orderGrid" pagination query-form-label-width="5em" show-query-form @query="queryOrder">
      <template #form>
        <app-grid-param label="&nbsp;&nbsp;&nbsp;分类">
          <material-type-select v-model="orderGridParams.query.type" clearable />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="orderGridParams.query.status" :dictionary="SysDictionary.MaterialRegisterOrderStatus" placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="供应商品号">
          <el-input v-model="orderGridParams.query.supplierArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="我司品号">
          <el-input v-model="orderGridParams.query.internalArticle" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="供应商">
          <supplier-select-v2 v-model="orderGridParams.query.supplierId" clearable />
        </app-grid-param>
        <app-grid-param label="客户">
          <customer-select-v2 v-model="orderGridParams.query.customerId" clearable />
        </app-grid-param>
        <app-grid-param label="物料类型">
          <app-dict-select v-model="orderGridParams.query.category" :dictionary="SysDictionary.MaterialCategory" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryOrder()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="orderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="ID" prop="id" width="90" />
          <el-table-column label="登记单号" prop="no" min-width="130" :formatter="appGridFormatter.link(handleEdit)" />
          <el-table-column label="状态" prop="status" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialRegisterOrderStatus)" />
          <el-table-column label="分类" prop="path" min-width="130" />
          <el-table-column label="供应商品号" prop="supplierArticle" min-width="130" />
          <el-table-column label="客户品号" prop="customerArticle" min-width="130" />
          <el-table-column label="客户指定" prop="isCustomerSpecified" width="90" align="center" :formatter="appGridFormatter.boolean('客户指定', '自主开发')" />
          <el-table-column label="供应商" prop="supplier.shortName" width="130" />
          <el-table-column label="客户" prop="customer.shortName" width="130" />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="100">
            <el-button-group>
              <el-button v-if="MaterialRegisterOrderService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)" />
              <el-button :icon="CopyDocument" @click="handleCopyOrder(row)" />
              <el-button :disabled="!MaterialRegisterOrderService.canDelete(row)" :icon="Delete" @click="deleteOrder(row)" />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="orderEditor" height="80%" title="物料登记单" width="1360px">
      <app-editor-view :editor="orderEditor" show-logs @save="saveOrder(orderEditor.data)">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!MaterialRegisterOrderService.canEdit(orderEditor.data)" :icon="Check" :loading="orderEditor.isLoading" @click="saveOrder(orderEditor.data)">保存</el-button>
            <el-button :disabled="!MaterialRegisterOrderService.canSubmit(orderEditor.data)" :icon="CircleCheck" :loading="orderEditor.isLoading" @click="handleSubmit(orderEditor.data)">提交</el-button>
            <el-button :disabled="!MaterialRegisterOrderService.canDelete(orderEditor.data)" :icon="Delete" :loading="orderEditor.isLoading" @click="deleteOrder(orderEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="flex h-full items-stretch justify-items-stretch gap-1 px-1 overflow-auto">
            <el-form class="flex-4 space-y-1 overflow-auto" ref="orderForm" :model="orderEditor.data" label-width="7em" @submit.prevent :disabled="!MaterialRegisterOrderService.canEdit(orderEditor.data)">
              <app-panel title="登记信息" :icon="Edit">
                <el-form-item label="登记单号">
                  <el-input v-model="orderEditor.data.no" disabled />
                </el-form-item>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '物料分类必须选择' }]" label="物料分类" prop="type">
                    <material-type-select v-model="orderEditor.data.type" placeholder="请选择物料分类" />
                  </el-form-item>
                  <el-form-item label="客户指定" prop="isCustomerSpecified">
                    <el-checkbox v-model="orderEditor.data.isCustomerSpecified">客户指定物料</el-checkbox>
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '供应商必填' }]" label="供应商" prop="supplierId">
                    <supplier-select-v2 v-model="orderEditor.data.supplierId" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '供应商品号必填' }]" label="供应商品号" prop="supplierArticle">
                    <el-input v-model.trim="orderEditor.data.supplierArticle" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <div class="grid grid-cols-2">
                  <el-form-item label="客户" prop="customerId">
                    <customer-select-v2 v-model="orderEditor.data.customerId" clearable placeholder="请选择客户" />
                  </el-form-item>
                  <el-form-item label="客户品号" prop="customerArticle">
                    <el-input v-model.trim="orderEditor.data.customerArticle" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="orderEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea" />
                </el-form-item>
              </app-panel>
              <app-panel title="物料属性" :icon="Setting">
                <div class="grid grid-cols-3">
                  <el-form-item label="开票品名" prop="invoiceName">
                    <el-input v-model.trim="orderEditor.data.invoiceName" clearable maxlength="200">
                      <template #prepend>中</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="开票品名" prop="invoiceNameEn">
                    <el-input v-model.trim="orderEditor.data.invoiceNameEn" clearable maxlength="300">
                      <template #prepend>英</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="采购币种" prop="purchaseCurrency">
                    <app-dict-select v-model="orderEditor.data.purchaseCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="币种" />
                  </el-form-item>
                </div>
                <div class="grid grid-cols-3">
                  <el-form-item label="采购单位" prop="purchaseUnit">
                    <app-dict-select v-model="orderEditor.data.purchaseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="采购单位" clearable />
                  </el-form-item>
                  <el-form-item label="使用单位" prop="baseUnit">
                    <app-dict-select v-model="orderEditor.data.baseUnit" :dictionary="bizDictionary.MaterialUnit" placeholder="使用单位" clearable />
                  </el-form-item>
                  <el-form-item label="转换比率" prop="conversionRate">
                    <el-input v-model="orderEditor.data.conversionRate" clearable type="number" />
                  </el-form-item>

                  <el-form-item label="加工方式" prop="technique">
                    <el-input v-model.trim="orderEditor.data.technique" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="起订量" prop="minimumOrderQuantity">
                    <el-input v-model="orderEditor.data.minimumOrderQuantity" clearable type="number" placeholder="起订量" />
                  </el-form-item>
                  <el-form-item label="生产周期" prop="productionCycleDays">
                    <el-input v-model="orderEditor.data.productionCycleDays" clearable type="number" placeholder="天">
                      <template #suffix>天</template>
                    </el-input>
                  </el-form-item>

                  <el-form-item label="纱织" prop="construction">
                    <el-input v-model.trim="orderEditor.data.construction" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="密度" prop="density">
                    <el-input v-model.trim="orderEditor.data.density" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="克重" prop="weight">
                    <el-input v-model="orderEditor.data.weight" clearable type="number" />
                  </el-form-item>

                  <el-form-item label="成分" prop="composition" class="col-span-3">
                    <el-input v-model.trim="orderEditor.data.composition" clearable maxlength="100">
                      <template #prepend>中</template>
                    </el-input>
                  </el-form-item>
                  <el-form-item label="成分" prop="compositionEn" class="col-span-3">
                    <el-input v-model.trim="orderEditor.data.compositionEn" clearable maxlength="200">
                      <template #prepend>英</template>
                    </el-input>
                  </el-form-item>
                </div>
              </app-panel>
              <app-panel title="规格明细" :icon="Document">
                <template #buttons>
                  <el-button :icon="Plus" @click="addItem">新增明细</el-button>
                </template>
                <el-table :data="orderEditor.data.items ?? []" border>
                  <el-table-column label="规格" min-width="90">
                    <template #default="{ row }">
                      <el-input v-model.trim="row.specification" clearable maxlength="50" />
                    </template>
                  </el-table-column>
                  <el-table-column label="颜色" min-width="90">
                    <template #default="{ row }">
                      <el-input v-model.trim="row.color" clearable maxlength="100">
                        <template #prepend>中</template>
                      </el-input>
                    </template>
                  </el-table-column>
                  <el-table-column label="颜色" min-width="90">
                    <template #default="{ row }">
                      <el-input v-model.trim="row.colorEn" clearable maxlength="100">
                        <template #prepend>英</template>
                      </el-input>
                    </template>
                  </el-table-column>
                  <el-table-column label="单价" min-width="100">
                    <template #default="{ row }">
                      <el-input v-model="row.price" clearable type="number" />
                    </template>
                  </el-table-column>
                  <el-table-column label="特价" width="70" align="center">
                    <template #default="{ row }">
                      <el-checkbox v-model="row.specialPrice">特价</el-checkbox>
                    </template>
                  </el-table-column>
                  <el-table-column label="客户独享" width="70" align="center">
                    <template #default="{ row }">
                      <el-checkbox v-model="row.exclusivePrice">独享</el-checkbox>
                    </template>
                  </el-table-column>
                  <el-table-column label="公司品号" min-width="130">
                    <template #default="{ row }">
                      <el-input v-model.trim="row.internalArticle" clearable maxlength="100" />
                    </template>
                  </el-table-column>
                  <el-table-column v-if="orderEditor.data.status === 'EFFECTIVE'" label="物料ID" prop="materialId" width="90" align="center" />
                  <el-table-column label="" width="56" align="center" fixed="right">
                    <template #default="{ $index }">
                      <el-button :icon="Delete" type="danger" @click="removeItem($index)" />
                    </template>
                  </el-table-column>
                </el-table>
              </app-panel>
            </el-form>
            <app-panel class="flex-2 sticky top-0 min-w-0" title="可能重复的物料" :icon="Warning">
              <el-table :data="similarMaterials" border row-key="id" show-overflow-tooltip v-loading="similarLoading">
                <el-table-column label="规格" prop="specification" min-width="90" />
                <el-table-column label="颜色" prop="color" width="90" />
                <el-table-column label="单价" prop="price" align="right" width="90" />
                <el-table-column label="币种" prop="purchaseCurrency" width="70" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
                <el-table-column label="状态" prop="status" width="90" align="center" :formatter="appGridFormatter.dict(SysDictionary.MaterialStatus)" />
              </el-table>
              <div v-if="similarMaterials.length === 0 && !similarLoading" class="text-sm text-gray-400 py-4 text-center">暂无相似物料</div>
            </app-panel>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Check, CircleCheck, CopyDocument, Delete, Document, Edit, Plus, RefreshLeft, Search, Setting, Warning } from '@element-plus/icons-vue';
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
import materialRegisterOrderApi from '@/application/api/materialRegisterOrderApi.ts';
import type { MaterialRegisterOrderDto } from '@/application/model/dto/MaterialRegisterOrderDto';
import type { MaterialRegisterOrderQuery } from '@/application/model/query/MaterialRegisterOrderQuery';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import MaterialRegisterOrderService from '@/application/service/MaterialRegisterOrderService.ts';
import XEUtils from 'xe-utils/ctor';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import MaterialTypeSelect from '@/application/view/domain/material/select/MaterialTypeSelect.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import materialApi from '@/application/api/materialApi.ts';
import type { MaterialDto } from '@/application/model/dto/MaterialDto';
import { watchDebounced } from '@vueuse/core';

const orderForm = useTemplateRef<FormInstance>('orderForm');
const orderEditor = useDataEditor<MaterialRegisterOrderDto>();
const orderGrid = useDataGrid<MaterialRegisterOrderDto>();
const orderGridParams = useDataGridParams<MaterialRegisterOrderQuery>({});

const similarMaterials = ref<MaterialDto[]>([]);
const similarLoading = ref(false);

const loadSimilarMaterial = async () => {
  const data = orderEditor.data;
  if (!data) return;
  if (!data.supplierId || !data.supplierArticle?.trim()) {
    similarMaterials.value = [];
    return;
  }
  try {
    similarLoading.value = true;
    const result = await materialApi.listSimilar({
      supplierId: data.supplierId ?? undefined,
      supplierArticle: data.supplierArticle?.trim() || undefined,
    });
    similarMaterials.value = Array.isArray(result) ? result : [];
  } finally {
    similarLoading.value = false;
  }
};

const queryOrder = async (reset = false) => {
  try {
    reset && orderGridParams.reset();
    orderGrid.startLoading();
    const result = await materialRegisterOrderApi.query(orderGridParams.query, orderGrid.pagination);
    orderGrid.updatePage(result);
  } finally {
    orderGrid.finishLoading();
  }
};

const deleteOrder = async (order: MaterialRegisterOrderDto) => {
  if (!order?.id) return;
  await Notifier.messageConfirm('您确定要删除该物料登记单吗？');
  try {
    orderEditor.startWriting();
    await materialRegisterOrderApi.delete(order.id);
    await queryOrder();
    orderEditor.addWarning('登记单已删除');
    orderEditor.close();
  } catch (e) {
    orderEditor.addError(e as Error);
  } finally {
    orderEditor.finishWriting();
  }
};

const handleEdit = async (order: MaterialRegisterOrderDto) => {
  try {
    if (order.id) {
      orderEditor.open();
      const detail = await materialRegisterOrderApi.getById(order.id);
      orderEditor.edit(detail ?? order);
    } else {
      orderEditor.edit(order);
    }
    await loadSimilarMaterial();
  } catch (e) {
    orderEditor.addError(e as Error);
  }
};

const handleCreate = () => {
  orderEditor.edit({ items: [] });
};

function addItem() {
  const data = orderEditor.data;
  if (!data) return;
  if (!data.items) data.items = [];
  data.items.push({});
}

function removeItem(index: number) {
  const items = orderEditor.data?.items;
  XEUtils.remove(items, index);
}

const handleCopyOrder = (order: MaterialRegisterOrderDto) => {
  try {
    const copy = XEUtils.clone(order, true) as MaterialRegisterOrderDto;
    delete copy.id;
    delete copy.version;
    delete copy.no;
    delete copy.status;
    copy.items = (copy.items ?? []).map(it => {
      const { id, materialId, ...rest } = it;
      return rest;
    });
    orderEditor.edit(copy);
  } catch (e) {
    orderEditor.addError(e as Error);
  }
};

const handleSubmit = async (order: MaterialRegisterOrderDto) => {
  if (!order?.id) return;
  await Notifier.messageConfirm('提交后将生成新物料，确定提交吗？');
  try {
    orderEditor.startWriting();
    const resp = await materialRegisterOrderApi.submit(order.id);
    orderEditor.addSuccess('已提交，已生成物料');
    orderEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryOrder();
  } catch (e) {
    orderEditor.addError(e as Error);
  } finally {
    orderEditor.finishWriting();
  }
};

const saveOrder = async (order: MaterialRegisterOrderDto) => {
  await orderForm.value?.validate();
  try {
    orderEditor.startWriting();
    const response = await materialRegisterOrderApi.save(order);
    orderEditor.merge(response);
    orderEditor.addSuccess('登记单已保存');
    await queryOrder();
  } catch (e) {
    orderEditor.addError(e as Error);
  } finally {
    orderEditor.finishWriting();
  }
};

watchDebounced(
  () => [orderEditor.data?.supplierId, orderEditor.data?.supplierArticle],
  () => loadSimilarMaterial(),
  { deep: true, immediate: true, debounce: 500, maxWait: 1000 },
);

onMounted(() => {
  queryOrder();
});
</script>
