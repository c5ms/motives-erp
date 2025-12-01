<template>
  <app-page :is-loading="loading.isLoading" use-scroll>
    <div class="space-y-1" v-if="isReady">
      <app-panel title="订单信息" :icon="FileText" :is-loading="loading.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveOrder()" v-if="isEditing" :loading="loading.isLoading">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="startEditOrder()" v-if="!isEditing && salesOrderUtils.canEdit(state.salesOrder!)" :loading="loading.isLoading">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="cancelEditOrder()" v-if="isEditing" :loading="loading.isLoading">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!salesOrderUtils.canSubmit(state.salesOrder!)" :loading="loading.isLoading">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!salesOrderUtils.canDelete(state.salesOrder!)" :loading="loading.isLoading">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="isReady">
          <el-form ref="salesOrderForm" :model="salesOrderData" label-width="10em" v-if="isEditing" class="px-4">
            <el-row :gutter="16">
              <el-col :span="6" v-if="state.salesOrder!.orderNo">
                <el-form-item label="订单编号">
                  <span class="font-medium">{{ state.salesOrder!.orderNo || '待生成' }}</span>
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="状态">
                  <app-dict-render :dictionary="SysDictionary.SalesOrderStatus" :value="state.salesOrder!.status"/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="客户名称" prop="customerId" :rules="[{required: true, message: '客户必填'}]">
                  <customer-select v-model="salesOrderData.customerId"/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '款号必填'}]">
                  <el-input v-model.trim="salesOrderData.styleNo" maxlength="50" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="订单日期" prop="orderDate" :rules="[{required: true, message: '订单日期必填'}]">
                  <el-date-picker v-model="salesOrderData.orderDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="订单类型" prop="orderType" :rules="[{required: true, message: '订单类型必填'}]">
                  <app-dict-select v-model="salesOrderData.orderType" :dictionary="SysDictionary.SalesOrderType" placeholder="请选择" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="客户单号" prop="customerOrderNo" :rules="[{required: true, message: '客户单号必填'}]">
                  <el-input v-model.trim="salesOrderData.customerOrderNo" maxlength="50" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="客户子单号" prop="customerOrderItemNo">
                  <el-input v-model.trim="salesOrderData.customerOrderItemNo" maxlength="50" clearable/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="品名" prop="productName">
                  <el-input v-model.trim="salesOrderData.productName" maxlength="50" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="季节" prop="season">
                  <el-input v-model.trim="salesOrderData.season" maxlength="50" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="单位" prop="unit">
                  <app-dict-select v-model="salesOrderData.unit" :dictionary="bizDictionary.GarmentUnit" placeholder="全部" clearable/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="交货地址" prop="deliveryAddress">
                  <el-input v-model.trim="salesOrderData.deliveryAddress" maxlength="500" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="大货交期" prop="deliveryDate" :rules="[{required: true, message: '大货交期必填'}]">
                  <el-date-picker v-model="salesOrderData.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="首件样交期" prop="firstSampleDeliveryDate">
                  <el-date-picker v-model="salesOrderData.firstSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="船样交期" prop="shipSampleDeliveryDate">
                  <el-date-picker v-model="salesOrderData.shipSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%"/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="船样数量" prop="shipSampleQuantity">
                  <el-input-number v-model="salesOrderData.shipSampleQuantity" :precision="0" :step="1" :controls="false" :min="0" placeholder="数量" style="width: 100%"/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="船样备注" prop="shipSampleRemark">
                  <el-input v-model.trim="salesOrderData.shipSampleRemark" maxlength="500" clearable/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="单价" prop="unitPrice">
                  <el-input-number v-model="salesOrderData.unitPrice" :precision="2" :step="1" :controls="false" :min="0" placeholder="单价" style="width: 100%"/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="币种" prop="currency" :rules="[{required: true, message: '币种必填'}]">
                  <app-dict-select v-model="salesOrderData.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable/>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="支付方式" prop="paymentMethod">
                  <app-dict-select v-model="salesOrderData.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable/>
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="价格条款" prop="incoterms">
              <el-input v-model.trim="salesOrderData.incoterms" maxlength="500" type="textarea" :rows="3" show-word-limit/>
            </el-form-item>
            <el-form-item label="订单备注" prop="remark">
              <el-input v-model.trim="salesOrderData.remark" maxlength="500" type="textarea" :rows="3" show-word-limit/>
            </el-form-item>
          </el-form>
          <el-descriptions :column="2" border v-else>
            <el-descriptions-item label="订单编号">
              <span class="font-medium">{{ state.salesOrder!.orderNo || '待生成' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <app-dict-render :dictionary="SysDictionary.SalesOrderStatus" :value="state.salesOrder!.status"/>
            </el-descriptions-item>
            <el-descriptions-item label="客户名称">
              <span class="font-medium">{{ state.salesOrder!.customerName || '未选择' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单款号">
              <span class="font-medium">{{ state.salesOrder!.styleNo || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单日期">
              <span class="font-medium">{{ state.salesOrder!.orderDate || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="订单类型">
              <app-dict-render :dictionary="SysDictionary.SalesOrderType" :value="state.salesOrder!.orderType"/>
            </el-descriptions-item>
            <el-descriptions-item label="客户单号">
              <span class="font-medium">{{ state.salesOrder!.customerOrderNo || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="客户子单号">
              <span class="font-medium">{{ state.salesOrder!.customerOrderItemNo || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="品名">
              <span class="font-medium">{{ state.salesOrder!.productName || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="季节">
              <span class="font-medium">{{ state.salesOrder!.season || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="大货交期">
              <span class="font-medium">{{ state.salesOrder!.deliveryDate || '-' }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="大货件数">
              <span class="font-medium">{{ state.salesOrder!.totalQuantity || 0 }}</span>
            </el-descriptions-item>
            <el-descriptions-item label="备注" :span="2">
              <span class="font-medium">{{ state.salesOrder!.remark || '无' }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </app-panel>

      <sales-order-items :key="state.salesOrder!.id + '-' + state.salesOrder!.version" :sales-order="state.salesOrder!" @saved="loadSalesOrder()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import salesOrderUtils from "@/application/service/SalesOrderService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import XEUtils from "xe-utils/ctor";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderItems from "@/application/view/component/order/SalesOrderItems.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])
const loading = useLoading(false)

const state = reactive({
  salesOrder: null as SalesOrderDto | null,
})

const isEditing = ref(false)
const salesOrderData = reactive<Partial<SalesOrderDto>>({})
const originalSalesOrderData = reactive<Partial<SalesOrderDto>>({})
const salesOrderForm = useTemplateRef<FormInstance>('salesOrderForm')

const loadSalesOrder = async () => {
  try {
    loading.startLoading();
    state.salesOrder = await salesOrderApi.getById(props.id);
    cancelEditOrder();
  } catch (error) {
    console.error('加载销售订单失败:', error);
    Notifier.messageError('加载销售订单失败');
  } finally {
    loading.finishLoading();
  }
};

const startEditOrder = () => {
  if (!state.salesOrder) return;
  originalSalesOrderData.customerId = state.salesOrder.customerId;
  originalSalesOrderData.styleNo = state.salesOrder.styleNo;
  originalSalesOrderData.orderDate = state.salesOrder.orderDate;
  originalSalesOrderData.orderType = state.salesOrder.orderType;
  originalSalesOrderData.customerOrderNo = state.salesOrder.customerOrderNo;
  originalSalesOrderData.customerOrderItemNo = state.salesOrder.customerOrderItemNo;
  originalSalesOrderData.productName = state.salesOrder.productName;
  originalSalesOrderData.season = state.salesOrder.season;
  originalSalesOrderData.unit = state.salesOrder.unit;
  originalSalesOrderData.deliveryAddress = state.salesOrder.deliveryAddress;
  originalSalesOrderData.deliveryDate = state.salesOrder.deliveryDate;
  originalSalesOrderData.firstSampleDeliveryDate = state.salesOrder.firstSampleDeliveryDate;
  originalSalesOrderData.shipSampleDeliveryDate = state.salesOrder.shipSampleDeliveryDate;
  originalSalesOrderData.shipSampleQuantity = state.salesOrder.shipSampleQuantity;
  originalSalesOrderData.shipSampleRemark = state.salesOrder.shipSampleRemark;
  originalSalesOrderData.unitPrice = state.salesOrder.unitPrice;
  originalSalesOrderData.currency = state.salesOrder.currency;
  originalSalesOrderData.paymentMethod = state.salesOrder.paymentMethod;
  originalSalesOrderData.incoterms = state.salesOrder.incoterms;
  originalSalesOrderData.remark = state.salesOrder.remark;
  
  salesOrderData.customerId = state.salesOrder.customerId;
  salesOrderData.styleNo = state.salesOrder.styleNo;
  salesOrderData.orderDate = state.salesOrder.orderDate;
  salesOrderData.orderType = state.salesOrder.orderType;
  salesOrderData.customerOrderNo = state.salesOrder.customerOrderNo;
  salesOrderData.customerOrderItemNo = state.salesOrder.customerOrderItemNo;
  salesOrderData.productName = state.salesOrder.productName;
  salesOrderData.season = state.salesOrder.season;
  salesOrderData.unit = state.salesOrder.unit;
  salesOrderData.deliveryAddress = state.salesOrder.deliveryAddress;
  salesOrderData.deliveryDate = state.salesOrder.deliveryDate;
  salesOrderData.firstSampleDeliveryDate = state.salesOrder.firstSampleDeliveryDate;
  salesOrderData.shipSampleDeliveryDate = state.salesOrder.shipSampleDeliveryDate;
  salesOrderData.shipSampleQuantity = state.salesOrder.shipSampleQuantity;
  salesOrderData.shipSampleRemark = state.salesOrder.shipSampleRemark;
  salesOrderData.unitPrice = state.salesOrder.unitPrice;
  salesOrderData.currency = state.salesOrder.currency;
  salesOrderData.paymentMethod = state.salesOrder.paymentMethod;
  salesOrderData.incoterms = state.salesOrder.incoterms;
  salesOrderData.remark = state.salesOrder.remark;
  
  isEditing.value = true;
}

const cancelEditOrder = () => {
  isEditing.value = false;
  Object.keys(salesOrderData).forEach(key => {
    delete salesOrderData[key as keyof SalesOrderDto];
  });
  Object.keys(originalSalesOrderData).forEach(key => {
    delete originalSalesOrderData[key as keyof SalesOrderDto];
  });
}

const handleSaveOrder = async () => {
  if (!state.salesOrder) return;
  
  try {
    await get(salesOrderForm)?.validate();
    loading.startLoading();
    
    const savedSalesOrder = await salesOrderApi.save({
      ...state.salesOrder,
      ...salesOrderData
    });
    
    XEUtils.merge(state.salesOrder, savedSalesOrder);
    Notifier.messageSuccess("订单信息已保存");
    cancelEditOrder();
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存订单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    loading.finishLoading();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该订单吗？');
    loading.startLoading();
    const resp = await salesOrderApi.submit(state.salesOrder!.id!);
    XEUtils.merge(state.salesOrder, resp)
    Notifier.messageSuccess('订单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交订单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该订单吗？');
    loading.startLoading();
    await salesOrderApi.delete(state.salesOrder!.id!);
    Notifier.messageSuccess('订单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除订单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const isReady = computed(() => {
  return !!state.salesOrder
})

loadSalesOrder()
</script>

