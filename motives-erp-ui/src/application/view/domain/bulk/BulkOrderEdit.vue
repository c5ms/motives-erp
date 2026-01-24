<template>
  <app-page :is-loading="bulkOrderDetail.isLoading" use-scroll>
    <div v-if="bulkOrderDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="bulkOrderDetail.isLoading" title="订单信息">
        <template #title>
          <span>订单</span>
          <span v-if="bulkOrderDetail.data!.no" class="ml-2">{{ bulkOrderDetail.data!.no }}</span>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="bulkOrderDetail.isEditing" :icon="Check" :loading="bulkOrderDetail.isWriting" type="success" @click="handleSaveOrder()">保存</el-button>
            <el-button v-if="!bulkOrderDetail.isEditing && BulkOrderService.canEdit(bulkOrderDetail.data!)" :icon="Edit" :loading="bulkOrderDetail.isWriting" type="primary" @click="bulkOrderDetail.startEdit()">编辑</el-button>
            <el-button v-if="bulkOrderDetail.isEditing" :icon="Back" :loading="bulkOrderDetail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
            <el-button :disabled="!BulkOrderService.canSubmit(bulkOrderDetail.data!)" :icon="Check" :loading="bulkOrderDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
            <el-button :disabled="!BulkOrderService.canDelete(bulkOrderDetail.data!)" :icon="Delete" :loading="bulkOrderDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="bulkOrderDetail.isReady" class="border-b border-b-gray-300 w-full">
          <el-form ref="bulkOrderForm" :model="bulkOrderDetail.data" class="pr-8" label-width="10em">
            <div class="grid grid-cols-4">
              <el-form-item :rules="[{required: true, message: '客户名称必填'}]" label="客户" prop="customerId" >
                <span>{{ bulkOrderDetail.data.customer?.shortName }}</span>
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
              <el-form-item label="物料清单" prop="bulkPlanId">
                <bulk-bom-link v-if="bulkOrderDetail.data.bulkPlan?.id && bulkOrderDetail.data.bulkPlan?.no" :id="bulkOrderDetail.data.bulkPlan.id" :no="bulkOrderDetail.data.bulkPlan.no"/>
                <span v-else>-</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '订单款号必填'}]" label="订单款号" prop="styleNo">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.styleNo" clearable maxlength="50"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '来单日期必填'}]" label="来单日期" prop="orderDate">
                <el-date-picker v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.orderDate" clearable format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.orderDate || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '客户单号必填'}]" label="客户单号" prop="customerOrderNo">
                <div v-if="bulkOrderDetail.isEditing" class="flex gap-2">
                  <el-input v-model.trim="bulkOrderDetail.data.customerOrderNo" clearable maxlength="50" style="flex: 1"/>
                  <el-input v-model.trim="bulkOrderDetail.data.customerOrderItemNo" clearable maxlength="50" placeholder="子单号" style="flex: 1"/>
                </div>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.customerOrderNo }}{{ bulkOrderDetail.data.customerOrderItemNo ? '-' + bulkOrderDetail.data.customerOrderItemNo : '' }}</span>
              </el-form-item>
              <el-form-item label="产品品名" prop="productName">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.productName" clearable maxlength="50"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.productName || '-' }}</span>
              </el-form-item>
              <el-form-item label="产品款季" prop="season">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.season" clearable maxlength="50"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.season || '-' }}</span>
              </el-form-item>
              <el-form-item label="成衣单位" prop="unit">
                <app-dict-select v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.unit" :dictionary="bizDictionary.GarmentUnit" clearable placeholder="全部"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.GarmentUnit" :value="bulkOrderDetail.data.unit"/>
              </el-form-item>

              <el-form-item :rules="[{required: true, message: '大货交期必填'}]" label="大货交期" prop="deliveryDate">
                <el-date-picker v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.deliveryDate" clearable format="YYYY-MM-DD" placeholder="选择日期" style="width: 100%" type="date" value-format="YYYY-MM-DD"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.deliveryDate || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '成衣单价必填'}]" label="成衣单价" prop="unitPrice">
                <el-input-number v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" align="left" placeholder="单价" style="width: 100%"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ utils.formatter.money(bulkOrderDetail.data.unitPrice!, {currency: bulkOrderDetail.data.currency}) || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required: true, message: '结算币种必填'}]" label="结算币种" prop="currency">
                <app-dict-select v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="全部"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.Currency" :value="bulkOrderDetail.data.currency"/>
              </el-form-item>
              <el-form-item label="支付方式" prop="paymentMethod">
                <app-dict-select v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="全部" show-detail/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.PaymentMethod" :value="bulkOrderDetail.data.paymentMethod" show-value/>
              </el-form-item>
              <el-form-item label="价格条款" prop="incoterms">
                <app-dict-select v-if="bulkOrderDetail.isEditing" v-model="bulkOrderDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" clearable placeholder="请选择"/>
                <app-dict-render v-if="!bulkOrderDetail.isEditing" :dictionary="bizDictionary.Incoterms" :value="bulkOrderDetail.data.incoterms"/>
              </el-form-item>
              <el-form-item label="主面料" prop="mainFabric">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.mainFabric" clearable maxlength="200"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.mainFabric || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-2" label="成衣颜色">
              <el-form-item class="col-span-2" label="交货地址" prop="deliveryAddress">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.deliveryAddress" clearable maxlength="500"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.deliveryAddress || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-1" label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(color, index) in bulkOrderDetail.data!.colors" :key="index">{{ color }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item class="col-span-1" :rules="[{required: true, message: '成衣颜色必填'}]" label="成衣颜色" prop="color">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.color" clearable maxlength="100" placeholder="请输入颜色"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.color || '-' }}</span>
              <el-form-item class="col-span-2" label="成衣尺码">
                <div class="flex flex-wrap gap-1">
                  <app-tag v-for="(size, index) in bulkOrderDetail.data!.sizes" :key="index">{{ size }}</app-tag>
                </div>
              </el-form-item>
              <el-form-item class="col-span-4" label="交货地址" prop="deliveryAddress">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.deliveryAddress" clearable maxlength="500"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.deliveryAddress || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-2" label="款式描述" prop="styleDescription">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.styleDescription" :rows="2" maxlength="500" show-word-limit type="textarea"/>
                <span v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.styleDescription || '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-2" label="订单备注" prop="remark">
                <el-input v-if="bulkOrderDetail.isEditing" v-model.trim="bulkOrderDetail.data.remark" :rows="2" maxlength="500" show-word-limit type="textarea"/>
                <span  v-if="!bulkOrderDetail.isEditing">{{ bulkOrderDetail.data.remark || '-' }}</span>
              </el-form-item>


              <el-form-item class="col-span-4" label="订单状态">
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

<script lang="ts" setup>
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
import BulkOrderItems from "@/application/view/domain/bulk/BulkOrderItems.vue";
import BulkOrderSamples from "@/application/view/domain/bulk/BulkOrderSamples.vue";
import BulkQuotationSelector from "@/application/view/domain/bulk/BulkQuotationSelector.vue";
import BulkBomLink from "@/application/view/support/link/BulkBomLink.vue";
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


const handleCancelEdit = () => {
  bulkOrderDetail.cancelEdit();
  // 清除表单验证状态
  get(bulkOrderForm)?.clearValidate();
}

const handleSaveOrder = async () => {
  try {
    await get(bulkOrderForm)?.validate();
    bulkOrderDetail.startWriting();
    const saved = await bulkOrderApi.save(bulkOrderDetail.data);
    bulkOrderDetail.merge(saved);
    bulkOrderDetail.endEdit()
    // 清除表单验证状态
    get(bulkOrderForm)?.clearValidate();
    Notifier.messageSuccess("订单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存订单失败:', e);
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
