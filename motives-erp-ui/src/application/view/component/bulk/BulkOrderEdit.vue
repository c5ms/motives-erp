<template>
  <app-page :is-loading="bulkOrderDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="bulkOrderDetail.isReady">
      <app-panel title="订单信息" :icon="FileText" :is-loading="bulkOrderDetail.isLoading">
        <template #title>
          <span>订单</span>
          <span v-if="bulkOrderDetail.data!.no" class="ml-2">{{ bulkOrderDetail.data!.no }}</span>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveOrder()" v-if="bulkOrderDetail.isEditing" :loading="bulkOrderDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="bulkOrderDetail.startEdit()" v-if="!bulkOrderDetail.isEditing && BulkOrderService.canEdit(bulkOrderDetail.data!)" :loading="bulkOrderDetail.isWriting">编辑</el-button>
            <el-button type="primary" :icon="Back" @click="bulkOrderDetail.cancelEdit()" v-if="bulkOrderDetail.isEditing" :loading="bulkOrderDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!BulkOrderService.canSubmit(bulkOrderDetail.data!)" :loading="bulkOrderDetail.isWriting">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!BulkOrderService.canDelete(bulkOrderDetail.data!)" :loading="bulkOrderDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="bulkOrderDetail.isReady">
          <el-form ref="bulkOrderForm" :model="bulkOrderDetail.data" label-width="10em" class="pr-24">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="客户" prop="customerId" :rules="[{required: true, message: '客户名称必填'}]">
                {{ bulkOrderDetail.data.customer?.shortName || bulkOrderDetail.data.customer?.name }}
              </el-form-item>
              <el-form-item label="报价" prop="quotationItemId">
                <div class="flex gap-2 items-center">
                  <div v-if="bulkOrderDetail.data.quotation">
                    {{ utils.formatter.money(bulkOrderDetail.data.quotation?.unitPrice || 0, {currency: bulkOrderDetail.data.quotation?.currency}) }}
                  </div>
                  <div v-else>
                    未选择
                  </div>
                  <bulk-quotation-selector v-if="bulkOrderDetail.isEditing" :customer-id="bulkOrderDetail.data.customerId!" :style-no="bulkOrderDetail.data.styleNo" @confirm="handleQuotationItemConfirm"/>
                </div>
              </el-form-item>
              <el-form-item label="计划" prop="bulkPlanId">
                <bulk-plan-detail-link v-if="bulkOrderDetail.data.bulkPlan?.id && bulkOrderDetail.data.bulkPlan?.no" :id="bulkOrderDetail.data.bulkPlan.id" :no="bulkOrderDetail.data.bulkPlan.no"/>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item label="订单款号" prop="styleNo" :rules="[{required: true, message: '订单款号必填'}]">
                <el-input v-model.trim="bulkOrderDetail.data.styleNo" maxlength="50" clearable v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="来单日期" prop="orderDate" :rules="[{required: true, message: '来单日期必填'}]">
                <el-date-picker v-model="bulkOrderDetail.data.orderDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.orderDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="订单类型" prop="orderType" :rules="[{required: true, message: '订单类型必填'}]">
                <app-dict-select v-model="bulkOrderDetail.data.orderType" :dictionary="SysDictionary.BulkOrderType" placeholder="请选择" clearable v-if="bulkOrderDetail.isEditing"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="SysDictionary.BulkOrderType" :value="bulkOrderDetail.data.orderType"/>
              </el-form-item>
              <el-form-item label="客户单号" prop="customerOrderNo" :rules="[{required: true, message: '客户单号必填'}]">
                <div v-if="bulkOrderDetail.isEditing" class="flex gap-2">
                  <el-input v-model.trim="bulkOrderDetail.data.customerOrderNo" maxlength="50" clearable style="flex: 1"/>
                  <el-input v-model.trim="bulkOrderDetail.data.customerOrderItemNo" maxlength="50" clearable placeholder="子单号" style="flex: 1"/>
                </div>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.customerOrderNo }}{{ bulkOrderDetail.data.customerOrderItemNo ? '-' + bulkOrderDetail.data.customerOrderItemNo : '' }}</span>
              </el-form-item>
              <el-form-item label="产品品名" prop="productName">
                <el-input v-model.trim="bulkOrderDetail.data.productName" maxlength="50" clearable v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.productName || '-' }}</span>
              </el-form-item>
              <el-form-item label="产品款季" prop="season">
                <el-input v-model.trim="bulkOrderDetail.data.season" maxlength="50" clearable v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.season || '-' }}</span>
              </el-form-item>
              <el-form-item label="成衣单位" prop="unit">
                <app-dict-select v-model="bulkOrderDetail.data.unit" :dictionary="bizDictionary.GarmentUnit" placeholder="全部" clearable v-if="bulkOrderDetail.isEditing"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.GarmentUnit" :value="bulkOrderDetail.data.unit"/>
              </el-form-item>

              <el-form-item label="大货交期" prop="deliveryDate" :rules="[{required: true, message: '大货交期必填'}]">
                <el-date-picker v-model="bulkOrderDetail.data.deliveryDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable style="width: 100%" v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.deliveryDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="成衣单价" prop="unitPrice" :rules="[{required: true, message: '成衣单价必填'}]">
                <el-input-number align="left" v-model="bulkOrderDetail.data.unitPrice" :precision="2" :step="1" :controls="false" :min="0" placeholder="单价" style="width: 100%" v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ utils.formatter.money(bulkOrderDetail.data.unitPrice!, {currency: bulkOrderDetail.data.currency}) || '-' }}</span>
              </el-form-item>
              <el-form-item label="结算币种" prop="currency" :rules="[{required: true, message: '结算币种必填'}]">
                <app-dict-select v-model="bulkOrderDetail.data.currency" :dictionary="bizDictionary.Currency" placeholder="全部" clearable v-if="bulkOrderDetail.isEditing"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.Currency" :value="bulkOrderDetail.data.currency"/>
              </el-form-item>
              <el-form-item label="支付方式" prop="paymentMethod">
                <app-dict-select v-model="bulkOrderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable v-if="bulkOrderDetail.isEditing" show-detail/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.PaymentMethod" :value="bulkOrderDetail.data.paymentMethod" show-value/>
              </el-form-item>
              <el-form-item label="价格条款" prop="incoterms">
                <app-dict-select v-model="bulkOrderDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" placeholder="请选择" clearable v-if="bulkOrderDetail.isEditing" />
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.Incoterms" :value="bulkOrderDetail.data.incoterms"/>
              </el-form-item>
              <el-form-item label="交货地址" prop="deliveryAddress" class="col-span-2">
                <el-input v-model.trim="bulkOrderDetail.data.deliveryAddress" maxlength="500" clearable v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.deliveryAddress || '-' }}</span>
              </el-form-item>
              <el-form-item label="成衣尺码" class="col-span-4">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in bulkOrderDetail.data!.sizes" :key="index">{{ size }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item label="成衣颜色" class="col-span-4">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in bulkOrderDetail.data!.colors" :key="index">{{ color }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item label="款式描述" prop="styleDescription" class="col-span-4">
                <el-input v-model.trim="bulkOrderDetail.data.styleDescription" maxlength="500" type="textarea" :rows="3" show-word-limit v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.styleDescription || '-' }}</span>
              </el-form-item>
              <el-form-item label="订单备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="bulkOrderDetail.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit v-if="bulkOrderDetail.isEditing"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.remark || '-' }}</span>
              </el-form-item>


              <el-form-item label="订单状态" class="col-span-4">
                <div class="flex gap-3 items-center ">
                  <div class="flex items-center gap-1.5">
                    <span class="text-gray-500 text-sm">单据</span>
                    <app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="bulkOrderDetail.data!.status"/>
                  </div>
                  <span class="text-gray-300">|</span>
                  <div class="flex items-center gap-1.5">
                    <span class="text-gray-500 text-sm">报价</span>
                    <app-dict-render :dictionary="SysDictionary.BulkOrderQuotationStatus" :value="bulkOrderDetail.data!.quotationStatus"/>
                  </div>
                  <span class="text-gray-300">|</span>
                  <div class="flex items-center gap-1.5">
                    <span class="text-gray-500 text-sm">预算</span>
                    <app-dict-render :dictionary="SysDictionary.BulkOrderBudgetStatus" :value="bulkOrderDetail.data!.budgetStatus"/>
                  </div>
                  <span class="text-gray-300">|</span>
                  <div class="flex items-center gap-1.5">
                    <span class="text-gray-500 text-sm">生产</span>
                    <app-dict-render :dictionary="SysDictionary.BulkOrderScheduleStatus" :value="bulkOrderDetail.data!.scheduleStatus"/>
                  </div>
                </div>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <bulk-order-items :key="bulkOrderDetail.data!.id + '-' + bulkOrderDetail.data!.version" :bulk-order="bulkOrderDetail.data!" @saved="loadBulkOrder()"/>
      <bulk-order-samples :bulk-order="bulkOrderDetail.data!" @saved="loadBulkOrder()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type BulkOrderDto from "@/application/model/dto/BulkOrderDto.ts";
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import BulkOrderService from "@/application/service/BulkOrderService.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkOrderItems from "@/application/view/component/bulk/BulkOrderItems.vue";
import BulkOrderSamples from "@/application/view/component/bulk/BulkOrderSamples.vue";
import BulkQuotationSelector from "@/application/view/component/bulk/BulkQuotationSelector.vue";
import BulkPlanDetailLink from "@/application/view/component/bulk/BulkPlanDetailLink.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import AppTag from "@/framework/component/AppTag.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import utils from "@/framework/util/Utils.ts";
import type BulkQuotationItemDto from "@/application/model/dto/BulkQuotationItemDto.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const bulkOrderDetail = useDataDetail<BulkOrderDto>()
const bulkOrderForm = useTemplateRef<FormInstance>('bulkOrderForm')

const loadBulkOrder = async () => {
  try {
    bulkOrderDetail.startLoading();
    const bulkOrder = await bulkOrderApi.getById(props.id);
    bulkOrderDetail.load(bulkOrder)
  } catch (error) {
    console.error('加载销售订单失败:', error);
    Notifier.messageError('加载销售订单失败');
  } finally {
    bulkOrderDetail.finishLoading();
  }
};


const handleSaveOrder = async () => {
  try {
    await get(bulkOrderForm)?.validate();
    bulkOrderDetail.startWriting();
    const saved = await bulkOrderApi.save(bulkOrderDetail.data);
    bulkOrderDetail.merge(saved);
    bulkOrderDetail.endEdit()
    Notifier.messageSuccess("订单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存订单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    bulkOrderDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该订单吗？');
    bulkOrderDetail.startWriting();
    const resp = await bulkOrderApi.submit(bulkOrderDetail.data!.id!);
    bulkOrderDetail.merge(resp)
    bulkOrderDetail.endEdit()
    Notifier.messageSuccess('订单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交订单失败:', error);
  } finally {
    bulkOrderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该订单吗？');
    bulkOrderDetail.startWriting();
    await bulkOrderApi.delete(bulkOrderDetail.data!.id!);
    Notifier.messageSuccess('订单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除订单失败:', error);
  } finally {
    bulkOrderDetail.finishWriting();
  }
};

const handleQuotationItemConfirm = (items: Array<BulkQuotationItemDto>) => {
  const item = items[0] ?? null
  if (!item) {
    return
  }
  bulkOrderDetail.data!.quotation = item
  bulkOrderDetail.data!.quotationItemId = item.id || null
  bulkOrderDetail.data!.quotationId = item.quotationId || null
}

loadBulkOrder()
</script>

