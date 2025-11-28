<template>
  <app-page>
    <app-grid-view :grid="salesOrderGrid" @query="querySalesOrder" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="订单编号">
          <el-input v-model="salesOrderGridParams.query.orderNo" clearable placeholder="请输入订单编号"/>
        </app-grid-params-field>
        <app-grid-params-field label="款号">
          <el-input v-model="salesOrderGridParams.query.styleNo" clearable placeholder="请输入款号"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户单号">
          <el-input v-model="salesOrderGridParams.query.customerOrderNo" clearable placeholder="请输入客户单号"/>
        </app-grid-params-field>
        <app-grid-params-field label="订单类型">
          <app-dict-select v-model="salesOrderGridParams.query.orderType" :dictionary="dictionary.SalesOrderType" clearable placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="salesOrderGridParams.query.status" :dictionary="dictionary.SalesOrderStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateSalesOrder">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySalesOrder()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySalesOrder(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="salesOrderGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="订单编号" prop="orderNo" width="140"/>
          <el-table-column label="订单日期" prop="orderDate" width="120" :formatter="appGridFormatter.date('YYYY-MM-DD')"/>
          <el-table-column label="款号" prop="styleNo" width="140" :formatter="appGridFormatter.link(handleEditSalesOrder)"/>
          <el-table-column label="客户" prop="customerName" width="180"/>
          <el-table-column label="订单类型" prop="orderType" width="100" :formatter="appGridFormatter.dict(dictionary.SalesOrderType)"/>
          <el-table-column label="客户单号" prop="customerOrderNo" width="140"/>
          <el-table-column label="客户子单号" prop="customerOrderItemNo" width="140"/>
          <el-table-column label="品名" prop="productName" width="140"/>
          <el-table-column label="尺码" prop="sizes" width="150" :formatter="formatArray"/>
          <el-table-column label="颜色" prop="colors" width="150" :formatter="formatArray"/>
          <el-table-column label="大货件数" prop="totalQuantity" width="100" align="right"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.SalesOrderStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopySalesOrder(row)"/>
              <el-button :icon="Delete" @click="deleteSalesOrder(row)" :disabled="!salesOrderUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1400px" height="900px" :editor="salesOrderEditor" title="销售订单">
      <app-editor-view :editor="salesOrderEditor" @save="saveSalesOrder" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="salesOrderEditor.isLoading" @click="saveSalesOrder" :icon="Save" :disabled="!salesOrderUtils.canEdit(salesOrderEditor.data)">保存</el-button>
            <el-button :loading="salesOrderEditor.isLoading" @click="handleSubmit(salesOrderEditor.data)" :icon="Check" :disabled="!salesOrderUtils.canSubmit(salesOrderEditor.data)">提交</el-button>
            <el-button :loading="salesOrderEditor.isLoading" @click="deleteSalesOrder(salesOrderEditor.data)" :icon="Delete" :disabled="!salesOrderUtils.canDelete(salesOrderEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-form ref="salesOrderForm" :model="salesOrderEditor.data" @submit.prevent label-width="10em" class="px-4">
            <div class="space-y-1">
              <app-panel title="订单信息">
                <el-col :span="6" v-if="salesOrderEditor.data.id">
                  <el-form-item label="订单编号" prop="orderNo">
                    <el-input v-model.trim="salesOrderEditor.data.orderNo" :disabled="!!salesOrderEditor.data.orderNo" class="no-border-input" />
                  </el-form-item>
                </el-col>
                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="客户名称" prop="customerId" :rules="[{required: true, message: '客户必填'}]">
                      <customer-selector v-model="salesOrderEditor.data.customerId"/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '款号必填'}]">
                      <el-input v-model.trim="salesOrderEditor.data.styleNo" maxlength="50" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="订单日期" prop="orderDate" :rules="[{required: true, message: '订单日期必填'}]">
                      <el-date-picker v-model="salesOrderEditor.data.orderDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="订单类型" prop="orderType" :rules="[{required: true, message: '订单类型必填'}]">
                      <app-dict-select v-model="salesOrderEditor.data.orderType" :dictionary="dictionary.SalesOrderType" placeholder="请选择" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="客户单号" prop="customerOrderNo" :rules="[{required: true, message: '客户单号必填'}]">
                      <el-input v-model.trim="salesOrderEditor.data.customerOrderNo" maxlength="50" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="客户子单号" prop="customerOrderItemNo">
                      <el-input v-model.trim="salesOrderEditor.data.customerOrderItemNo" maxlength="50" clearable/>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="品名" prop="productName">
                      <el-input v-model.trim="salesOrderEditor.data.productName" maxlength="50" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="季节" prop="season">
                      <el-input v-model.trim="salesOrderEditor.data.season" maxlength="50" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="单位" prop="unit">
                      <app-dict-select v-model="salesOrderEditor.data.unit" :dictionary="bizDictionary.GarmentUnit" placeholder="全部" clearable/>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="交货地址" prop="deliveryAddress">
                      <el-input v-model.trim="salesOrderEditor.data.deliveryAddress" maxlength="500" clearable/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="大货交期" prop="deliveryDate" :rules="[{required: true, message: '大货交期必填'}]">
                      <el-date-picker v-model="salesOrderEditor.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="首件样交期" prop="firstSampleDeliveryDate">
                      <el-date-picker v-model="salesOrderEditor.data.firstSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="船样交期" prop="shipSampleDeliveryDate">
                      <el-date-picker v-model="salesOrderEditor.data.shipSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="船样数量" prop="shipSampleQuantity">
                      <el-input-number v-model="salesOrderEditor.data.shipSampleQuantity" :precision="0" :step="1" :controls="false" :min="0" placeholder="数量" style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="船样备注" prop="shipSampleRemark">
                      <el-input v-model.trim="salesOrderEditor.data.shipSampleRemark" maxlength="500" clearable/>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="大货尺码" prop="sizes">
                      <el-input :model-value="salesOrderEditor.data.sizes?.join(';') || ''" readonly style="width: calc(100% - 40px);">
                        <template #suffix>
                          <el-button :icon="Add" circle size="small" @click="openSizeDialog"/>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="颜色" prop="colors">
                      <el-select v-model="salesOrderEditor.data.colors" multiple filterable allow-create default-first-option placeholder="请选择或输入颜色" clearable style="width: 100%">
                        <el-option v-for="color in colorsOptions" :key="color" :label="color" :value="color"/>
                      </el-select>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="大货件数" prop="totalQuantity">
                      <el-input-number v-model="salesOrderEditor.data.totalQuantity" :precision="0" :step="1" :controls="false" :min="0"  placeholder="自动计算,无需填写" readonly style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                </el-row>

                <el-row :gutter="16">
                  <el-col :span="8">
                    <el-form-item label="单价" prop="unitPrice">
                      <el-input-number v-model="salesOrderEditor.data.unitPrice" :precision="2" :step="1" :controls="false" :min="0" placeholder="单价" style="width: 100%"/>
                    </el-form-item>
                  </el-col>
                  <el-col :span="8">
                    <el-form-item label="币种" prop="currency" :rules="[{required: true, message: '币种必填'}]" >
                      <app-dict-select v-model="salesOrderEditor.data.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable/>
                    </el-form-item>
                  </el-col>
                    <el-col :span="8">
                      <el-form-item label="支付方式" prop="paymentMethod">
                        <app-dict-select v-model="salesOrderEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable/>
                      </el-form-item>
                    </el-col>
                </el-row>
                <el-form-item label="价格条款" prop="incoterms">
                  <el-input v-model.trim="salesOrderEditor.data.incoterms" maxlength="500" type="textarea" :rows="3" show-word-limit/>
                </el-form-item>
                <el-form-item label="订单备注" prop="remark">
                  <el-input v-model.trim="salesOrderEditor.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit/>
                </el-form-item>
              </app-panel>

              <app-panel title="SKU信息">
                <div v-if="!salesOrderEditor.data.sizes?.length" class="text-gray-400 text-center py-4">请先选择尺码</div>
                <div v-else class="overflow-x-auto">
                  <table class="w-full border-collapse border border-gray-300">
                    <thead>
                      <tr>
                        <th class="border border-gray-300 bg-gray-50 px-2 py-1 text-center font-semibold">颜色/尺码</th>
                        <th v-for="size in salesOrderEditor.data.sizes" :key="size" class="border border-gray-300 bg-gray-50 px-2 py-1 text-center font-semibold">{{ size }}</th>
                        <th class="border border-gray-300 bg-gray-50 px-2 py-1 text-center font-semibold text-blue-600">合计</th>
                      </tr>
                    </thead>
                    <tbody>
                      <tr v-for="color in salesOrderEditor.data.colors" :key="color">
                        <td class="border border-gray-300 bg-gray-50 px-2 py-1 text-center font-semibold">{{ color }}</td>
                        <td v-for="size in salesOrderEditor.data.sizes" :key="size" class="border border-gray-300 px-2 py-1">
                          <el-input-number :model-value="getItemQuantity(color, size)" :precision="0" :step="1" :controls="false" :min="0" placeholder="0" size="small" style="width: 100%" @change="(val: number | null) => updateItem(color, size, val)"/>
                        </td>
                        <td class="border border-gray-300 px-2 py-1 text-center text-blue-600 font-semibold">{{ getColorTotal(color) }}</td>
                      </tr>
                      <tr>
                        <td class="border border-gray-300 bg-gray-50 px-2 py-1 text-center font-semibold text-blue-600">合计</td>
                        <td v-for="size in salesOrderEditor.data.sizes" :key="size" class="border border-gray-300 px-2 py-1 text-center text-blue-600 font-semibold">{{ getSizeTotal(size) }}</td>
                        <td class="border border-gray-300 px-2 py-1 text-center text-blue-600 font-semibold">{{ getGrandTotal() }}</td>
                      </tr>
                    </tbody>
                  </table>
                </div>
              </app-panel>

            </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>

    <el-dialog v-model="sizeDialogVisible" title="添加大货尺码" width="500px" append-to-body :z-index="3000" @close="handleSizeDialogClose">
      <div class="mb-4">
        <el-button type="primary" :icon="Add" @click="handleAddSize">添加</el-button>
        <el-button type="danger" :icon="Delete" @click="handleDeleteSize" :disabled="selectedSizeIndex === null || selectedSizeIndex < 0">删除</el-button>
        <el-button type="success" :icon="Save" @click="handleSaveSizes">保存</el-button>
      </div>
      <el-table :data="tempSizes" border highlight-current-row @current-change="handleSizeRowChange" style="width: 100%">
        <el-table-column type="index" label="序号" width="60" align="center"/>
        <el-table-column label="尺码">
          <template #default="{row, $index}">
            <el-input v-model="row.size" placeholder="请输入尺码" @blur="handleSizeInputBlur($index)"/>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </app-page>
</template>

<script setup lang="ts">
import {computed, onMounted, ref, useTemplateRef} from "vue";
import {Add, Check, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import CustomerSelector from "@/application/view/component/customer/CustomerSelector.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import salesOrderApi, {type SalesOrder, type SalesOrderItem, type SalesOrderQuery} from "@/application/api/salesOrderApi.ts";
import dictionary from "@/application/common/dictionary.ts";
import {SalesOrderStatus} from "@/application/common/enums.ts";
import salesOrderUtils from "@/application/view/service/salesOrderUtils.ts";
import bizDictionary from "@/application/common/BizDictionary.ts";

const salesOrderForm = useTemplateRef<FormInstance>("salesOrderForm");
const salesOrderEditor = useDataEditor<SalesOrder>();
const salesOrderGrid = useDataGrid<SalesOrder>();
const salesOrderGridParams = useDataGridParams<SalesOrderQuery>({});

const sizesOptions : string[] = [];
const colorsOptions: string[] = [];

const sizeDialogVisible = ref(false);
const tempSizes = ref<Array<{size: string}>>([]);
const selectedSizeIndex = ref<number | null>(null);

const openSizeDialog = () => {
  const currentSizes = salesOrderEditor.data.sizes || [];
  tempSizes.value = currentSizes.map(size => ({size}));
  if (tempSizes.value.length === 0) {
    tempSizes.value.push({size: ''});
  }
  sizeDialogVisible.value = true;
};

const handleSizeDialogClose = () => {
  tempSizes.value = [];
  selectedSizeIndex.value = null;
};

const handleAddSize = () => {
  tempSizes.value.push({size: ''});
};

const handleDeleteSize = () => {
  if (selectedSizeIndex.value !== null && selectedSizeIndex.value >= 0 && selectedSizeIndex.value < tempSizes.value.length) {
    tempSizes.value.splice(selectedSizeIndex.value, 1);
    selectedSizeIndex.value = null;
  }
};

const handleSaveSizes = () => {
  const sizes = tempSizes.value.map(item => item.size?.trim()).filter(size => size && size.length > 0);
  salesOrderEditor.data.sizes = sizes;
  sizeDialogVisible.value = false;
  handleSizeDialogClose();
};

const handleSizeRowChange = (currentRow: {size: string} | null, oldRow: {size: string} | null) => {
  if (currentRow) {
    selectedSizeIndex.value = tempSizes.value.indexOf(currentRow);
  } else {
    selectedSizeIndex.value = null;
  }
};

const handleSizeInputBlur = (index: number) => {
  if (index === tempSizes.value.length - 1 && tempSizes.value[index].size?.trim()) {
    handleAddSize();
  }
};

const formatArray = (row: any, column: any, cellValue: any) => {
  if (!cellValue || !Array.isArray(cellValue) || cellValue.length === 0) {
    return '-';
  }
  return cellValue.join(', ');
};

const ensureItems = () => {
  if (!salesOrderEditor.data.items) {
    salesOrderEditor.data.items = [] as SalesOrderItem[];
  }
};

const getItemQuantity = (color: string, size: string): number => {
  ensureItems();
  const item = salesOrderEditor.data.items!.find(i => i.color === color && i.size === size);
  return item?.quantity || 0;
};

const updateItem = (color: string, size: string, quantity: number | null) => {
  ensureItems();
  const qty = quantity || 0;
  let item = salesOrderEditor.data.items!.find(i => i.color === color && i.size === size);
  if (qty > 0) {
    if (!item) {
      item = {color, size, quantity: qty} as SalesOrderItem;
      salesOrderEditor.data.items!.push(item);
    } else {
      item.quantity = qty;
    }
  } else if (item) {
    const index = salesOrderEditor.data.items!.indexOf(item);
    salesOrderEditor.data.items!.splice(index, 1);
  }
};

const getColorTotal = (color: string): number => {
  if (!salesOrderEditor.data.sizes?.length) return 0;
  return salesOrderEditor.data.sizes.reduce((sum, size) => sum + getItemQuantity(color, size), 0);
};

const getSizeTotal = (size: string): number => {
  if (!salesOrderEditor.data.colors?.length) return 0;
  return salesOrderEditor.data.colors.reduce((sum, color) => sum + getItemQuantity(color, size), 0);
};

const getGrandTotal = (): number => {
  if (!salesOrderEditor.data.items?.length) return 0;
  return salesOrderEditor.data.items.reduce((sum, item) => sum + (item.quantity || 0), 0);
};

const querySalesOrder = async (reset: boolean = false) => {
  try {
    reset && salesOrderGridParams.reset();
    salesOrderGrid.startLoading();
    const result = await salesOrderApi.query(salesOrderGridParams.query, salesOrderGrid.pagination);
    salesOrderGrid.updatePage(result);
  } finally {
    salesOrderGrid.finishLoading();
  }
};

const deleteSalesOrder = async (salesOrder: SalesOrder) => {
  if (!salesOrder?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该订单吗？");
  try {
    salesOrderEditor.startWriting();
    await salesOrderApi.delete(salesOrder.id);
    await querySalesOrder();
    salesOrderEditor.addWarning("订单已删除");
    if (salesOrderEditor.isVisible && salesOrderEditor.data.id === salesOrder.id) {
      salesOrderEditor.close();
    }
  } catch (e) {
    salesOrderEditor.addError(e as Error);
  } finally {
    salesOrderEditor.finishWriting();
  }
};

const handleSubmit = async (salesOrder: SalesOrder) => {
  if (!salesOrder?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要提交该订单吗？");
  try {
    salesOrderEditor.startWriting();
    const resp = await salesOrderApi.submit(salesOrder.id);
    salesOrderEditor.addSuccess("已提交");
    salesOrderEditor.merge(resp);
    await querySalesOrder();
  } catch (e) {
    salesOrderEditor.addError(e as Error);
  } finally {
    salesOrderEditor.finishWriting();
  }
};

const handleCreateSalesOrder = () => {
  salesOrderEditor.edit({
    status: SalesOrderStatus.DRAFT,
    sizes: [],
    colors: [],
    items: [],
  });
};

const handleEditSalesOrder = (salesOrder: SalesOrder) => {
  try {
    if (!salesOrder.sizes) {
      salesOrder.sizes = [];
    }
    if (!salesOrder.colors) {
      salesOrder.colors = [];
    }
    if (!salesOrder.items) {
      salesOrder.items = [];
    }
    salesOrderEditor.edit(salesOrder);
  } catch (e) {
    salesOrderEditor.addError(e as Error);
  }
};

const handleCopySalesOrder = (salesOrder: SalesOrder) => {
  try {
    const copy = XEUtils.clone(salesOrder, true) as SalesOrder;
    delete copy.id;
    delete copy.version;
    copy.status = SalesOrderStatus.DRAFT;
    copy.orderNo = undefined;
    copy.items?.forEach((item: SalesOrderItem) => {
      delete item.id;
    });
    salesOrderEditor.edit(copy);
  } catch (e) {
    salesOrderEditor.addError(e as Error);
  }
};

const saveSalesOrder = async () => {
  await salesOrderForm.value?.validate();
  try {
    salesOrderEditor.startWriting();
    if (!salesOrderEditor.data.sizes) {
      salesOrderEditor.data.sizes = [];
    }
    if (!salesOrderEditor.data.colors) {
      salesOrderEditor.data.colors = [];
    }
    if (!salesOrderEditor.data.items) {
      salesOrderEditor.data.items = [];
    }
    const response = await salesOrderApi.save(salesOrderEditor.data);
    if (!response.sizes) {
      response.sizes = [];
    }
    if (!response.colors) {
      response.colors = [];
    }
    if (!response.items) {
      response.items = [];
    }
    salesOrderEditor.merge(response);
    salesOrderEditor.addSuccess("订单已保存");
    await querySalesOrder();
  } catch (e) {
    salesOrderEditor.addError(e as Error);
  } finally {
    salesOrderEditor.finishWriting();
  }
};

onMounted(querySalesOrder);
</script>

<style scoped>
:deep(.no-border-input .el-input__wrapper) {
  border: none;
  box-shadow: none;
}
:deep(.no-border-input .el-input__wrapper:hover) {
  border: none;
  box-shadow: none;
}
:deep(.no-border-input.is-disabled .el-input__wrapper) {
  border: none;
  box-shadow: none;
  background-color: transparent;
}
</style>

