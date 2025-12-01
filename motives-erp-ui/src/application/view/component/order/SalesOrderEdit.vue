<template>
  <app-page :is-loading="salesOrderDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="salesOrderDetail.isReady">
      <app-panel title="订单信息" :icon="FileText" :is-loading="salesOrderDetail.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveOrder()" v-if="salesOrderDetail.isEditing" :loading="salesOrderDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="salesOrderDetail.startEdit()" v-if="!salesOrderDetail.isEditing && salesOrderUtils.canEdit(salesOrderDetail.data!)" :loading="salesOrderDetail.isWriting">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="salesOrderDetail.cancelEdit()" v-if="salesOrderDetail.isEditing" :loading="salesOrderDetail.isWriting">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!salesOrderUtils.canSubmit(salesOrderDetail.data!)" :loading="salesOrderDetail.isWriting">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!salesOrderUtils.canDelete(salesOrderDetail.data!)" :loading="salesOrderDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="salesOrderDetail.isReady">
          <el-form ref="salesOrderForm" :model="salesOrderDetail.data" label-width="10em" class="px-4">
            <div class="grid grid-cols-4">
              <el-form-item label="订单编号" v-if="salesOrderDetail.data!.orderNo">
                <span class="font-medium">{{ salesOrderDetail.data!.orderNo || '待生成' }}</span>
              </el-form-item>
              <el-form-item label="订单状态">
                <app-dict-render :dictionary="SysDictionary.SalesOrderStatus" :value="salesOrderDetail.data!.status"/>
              </el-form-item>
              <el-form-item label="客户名称" prop="customerId" :rules="[{required: true, message: '客户名称必填'}]">
                <customer-select v-model="salesOrderDetail.data.customerId" disabled/>
              </el-form-item>
              <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '订单款号必填'}]">
                <el-input v-model.trim="salesOrderDetail.data.styleNo" maxlength="50" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="来单日期" prop="orderDate" :rules="[{required: true, message: '来单日期必填'}]">
                <el-date-picker v-model="salesOrderDetail.data.orderDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="订单类型" prop="orderType" :rules="[{required: true, message: '订单类型必填'}]">
                <app-dict-select v-model="salesOrderDetail.data.orderType" :dictionary="SysDictionary.SalesOrderType" placeholder="请选择" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="客户单号" prop="customerOrderNo" :rules="[{required: true, message: '客户单号必填'}]">
                <el-input v-model.trim="salesOrderDetail.data.customerOrderNo" maxlength="50" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="客户子单号" prop="customerOrderItemNo">
                <el-input v-model.trim="salesOrderDetail.data.customerOrderItemNo" maxlength="50" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="产品品名" prop="productName">
                <el-input v-model.trim="salesOrderDetail.data.productName" maxlength="50" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="产品季节" prop="season">
                <el-input v-model.trim="salesOrderDetail.data.season" maxlength="50" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="成衣单位" prop="unit">
                <app-dict-select v-model="salesOrderDetail.data.unit" :dictionary="bizDictionary.GarmentUnit" placeholder="全部" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="交货地址" prop="deliveryAddress">
                <el-input v-model.trim="salesOrderDetail.data.deliveryAddress" maxlength="500" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="大货交期" prop="deliveryDate" :rules="[{required: true, message: '大货交期必填'}]">
                <el-date-picker v-model="salesOrderDetail.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="首样交期" prop="firstSampleDeliveryDate">
                <el-date-picker v-model="salesOrderDetail.data.firstSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="船样交期" prop="shipSampleDeliveryDate">
                <el-date-picker v-model="salesOrderDetail.data.shipSampleDeliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="船样数量" prop="shipSampleQuantity">
                <el-input-number align="left" v-model="salesOrderDetail.data.shipSampleQuantity" :precision="0" :step="1" :controls="false" :min="0" placeholder="数量" style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="船样备注" prop="shipSampleRemark">
                <el-input v-model.trim="salesOrderDetail.data.shipSampleRemark" maxlength="500" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="成衣单价" prop="unitPrice">
                <el-input-number align="left" v-model="salesOrderDetail.data.unitPrice" :precision="2" :step="1" :controls="false" :min="0" placeholder="单价" style="width: 100%" :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="结算币种" prop="currency" :rules="[{required: true, message: '结算币种必填'}]">
                <app-dict-select v-model="salesOrderDetail.data.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="支付方式" prop="paymentMethod">
                <app-dict-select v-model="salesOrderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="价格条款" prop="incoterms">
                <app-dict-select v-model="salesOrderDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" placeholder="请选择" clearable :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
              <el-form-item label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in salesOrderDetail.data!.sizes" :key="index">{{ size }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item label="成衣颜色">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in salesOrderDetail.data!.colors" :key="index">{{ color }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item label="订单备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="salesOrderDetail.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit :disabled="!salesOrderDetail.isEditing"/>
              </el-form-item>
            </div>

          </el-form>
        </div>
      </app-panel>

      <sales-order-items :key="salesOrderDetail.data!.id + '-' + salesOrderDetail.data!.version" :sales-order="salesOrderDetail.data!" @saved="loadSalesOrder()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {SalesOrderDto} from "@/application/model/dto/SalesOrderDto";
import salesOrderApi from "@/application/api/salesOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import salesOrderUtils from "@/application/service/SalesOrderService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SalesOrderItems from "@/application/view/component/order/SalesOrderItems.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const salesOrderDetail = useDataDetail<SalesOrderDto>()
const salesOrderForm = useTemplateRef<FormInstance>('salesOrderForm')

const loadSalesOrder = async () => {
  try {
    salesOrderDetail.startLoading();
    const salesOrder = await salesOrderApi.getById(props.id);
    salesOrderDetail.load(salesOrder)
  } catch (error) {
    console.error('加载销售订单失败:', error);
    Notifier.messageError('加载销售订单失败');
  } finally {
    salesOrderDetail.finishLoading();
  }
};


const handleSaveOrder = async () => {
  try {
    await get(salesOrderForm)?.validate();
    salesOrderDetail.startWriting();
    const savedSalesOrder = await salesOrderApi.save(salesOrderDetail.data);
    salesOrderDetail.merge(savedSalesOrder);
    salesOrderDetail.endEdit()
    Notifier.messageSuccess("订单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存订单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    salesOrderDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该订单吗？');
    salesOrderDetail.startWriting();
    const resp = await salesOrderApi.submit(salesOrderDetail.data!.id!);
    salesOrderDetail.merge(resp)
    salesOrderDetail.endEdit()
    Notifier.messageSuccess('订单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交订单失败:', error);
  } finally {
    salesOrderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该订单吗？');
    salesOrderDetail.startWriting();
    await salesOrderApi.delete(salesOrderDetail.data!.id!);
    Notifier.messageSuccess('订单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除订单失败:', error);
  } finally {
    salesOrderDetail.finishWriting();
  }
};


loadSalesOrder()
</script>

