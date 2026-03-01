<template>
  <hero-page :is-loading="bulkOrderDetail.isLoading" :is-ready="bulkOrderDetail.isReady" :title="bulkOrderDetail.data!.no ?? '大货订单'">
    <template #meta>
      <div class="space-x-1">
        <span>{{ bulkOrderDetail.data!.customer?.shortName ?? '-' }}</span>
        <span>·</span>
        <span>{{ bulkOrderDetail.data!.styleNo ?? '-' }}</span>
        <span>·</span>
        <span>{{ bulkOrderDetail.data!.totalQuantity ?? '-' }}</span>
      </div>
    </template>
    <template #stats>
      <hero-stat label="状态">
        <app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="bulkOrderDetail.data.status" text/>
      </hero-stat>
      <hero-stat label="总金额">{{ formatTotalAmount(bulkOrderDetail.data!) }}</hero-stat>
      <hero-stat label="币种">{{ bizDictionary.Currency.findLabel(bulkOrderDetail.data!.currency ?? '') ?? '-' }}</hero-stat>
    </template>


    <div class="space-y-1">
      <app-panel title="基本信息" :icon="FileText">
        <template #buttons>
          <el-button :disabled="!bulkOrderDetail.data?.permission?.edit" v-if="bulkOrderDetail.isEditing" :loading="bulkOrderDetail.isWriting" type="success" @click="handleSaveOrder()" :icon="Check">保存</el-button>
          <el-button :disabled="!bulkOrderDetail.data?.permission?.edit" v-if="!bulkOrderDetail.isEditing " :loading="bulkOrderDetail.isWriting" type="primary" @click="bulkOrderDetail.startEdit()" :icon="Edit">编辑</el-button>
          <el-button :disabled="!bulkOrderDetail.data?.permission?.edit" v-if="bulkOrderDetail.isEditing" :loading="bulkOrderDetail.isWriting" type="primary" @click="handleCancelEdit()" :icon="Back">取消</el-button>
          <el-button :disabled="!bulkOrderDetail.data?.permission?.submit" :loading="bulkOrderDetail.isWriting" type="success" @click="handleSubmit()" :icon="Check">提交</el-button>
          <el-button :disabled="!bulkOrderDetail.data?.permission?.delete" :loading="bulkOrderDetail.isWriting" type="danger" @click="handleDelete()" :icon="Delete">删除</el-button>
        </template>

        <el-form ref="bulkOrderForm" :model="bulkOrderDetail.data" :disabled="formDisabled" class="pr-6 pt-3 grid grid-cols-4" label-width="7em">
          <el-form-item :rules="[{required: true, message: '客户名称必填'}]" label="客户" prop="customerId">
            {{ bulkOrderDetail.data.customer?.shortName }}
          </el-form-item>
          <el-form-item label="报价单" prop="quotationId">
            <bulk-quotation-selector v-model="bulkOrderDetail.data.quotationId"
                                     :customer-id="bulkOrderDetail.data.customerId"
                                     @select="handleQuotationSelect"/>
          </el-form-item>
          <el-form-item class="col-span-1" label="接单工厂">
            <factory-select-v2 v-model="bulkOrderDetail.data.factoryId" clearable placeholder="请选择加工厂"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '订单款式必填'}]" label="订单款式" prop="styleId">
            <style-select-v2 v-model="bulkOrderDetail.data.styleId" :disabled="!bulkOrderDetail.isEditing || !bulkOrderDetail.data.id"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '来单日期必填'}]" label="来单日期" prop="orderDate">
            <el-date-picker v-model="bulkOrderDetail.data.orderDate" clearable format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '客户订单 号必填'}]" label="客户订单 号" prop="po">
            <div class="grid grid-cols-2 gap-1 w-full">
              <el-input v-model.trim="bulkOrderDetail.data.po" clearable maxlength="50"/>
              <el-input v-model.trim="bulkOrderDetail.data.poItem" clearable maxlength="50" placeholder="子单号"/>
            </div>
          </el-form-item>
          <el-form-item label="产品品名" prop="productName">
            <el-input v-model.trim="bulkOrderDetail.data.productName"  clearable maxlength="50"/>
          </el-form-item>
          <el-form-item label="成衣单位" prop="unit">
            <app-dict-select v-model="bulkOrderDetail.data.unit" :dictionary="bizDictionary.GarmentUnit" clearable placeholder="全部"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '大货交期必填'}]" label="大货交期" prop="deliveryDate">
            <el-date-picker v-model="bulkOrderDetail.data.deliveryDate" clearable format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '成衣单价必填'}]" label="成衣单价" prop="unitPrice">
            <el-input type="number" v-model="bulkOrderDetail.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" align="left" placeholder="单价"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '结算币种必填'}]" label="结算币种" prop="currency">
            <app-dict-select v-model="bulkOrderDetail.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="全部"/>
          </el-form-item>
          <el-form-item label="支付方式" prop="paymentMethod">
            <app-dict-select v-model="bulkOrderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="全部"/>
          </el-form-item>
          <el-form-item label="价格条款" prop="incoterms">
            <app-dict-select v-model="bulkOrderDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="主面料" prop="mainFabric">
            <el-input v-model.trim="bulkOrderDetail.data.mainFabric" clearable maxlength="200"/>
          </el-form-item>
          <el-form-item :rules="[{required: true, message: '成衣颜色必填'}]" label="成衣颜色" prop="color">
            <el-input v-model.trim="bulkOrderDetail.data.color" clearable maxlength="100" placeholder="请输入颜色"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="交货地址" prop="deliveryAddress">
            <el-input v-model.trim="bulkOrderDetail.data.deliveryAddress" clearable maxlength="500"/>
          </el-form-item>
          <el-form-item label="主面料成分" prop="mainComposition">
            <el-input v-model.trim="bulkOrderDetail.data.mainComposition" clearable maxlength="200"/>
          </el-form-item>
          <el-form-item class="col-span-1" label="成衣尺码" prop="sizes">
            <el-input disabled :value="bulkOrderDetail.data.sizes?.join(', ') ?? ''"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="款式描述" prop="styleDescription">
            <el-input v-model.trim="bulkOrderDetail.data.styleDescription" :rows="3" maxlength="500" show-word-limit type="textarea" resize="none"/>
          </el-form-item>
          <el-form-item class="col-span-2" label="订单备注" prop="remark">
            <el-input v-model.trim="bulkOrderDetail.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea" resize="none"/>
          </el-form-item>
          <el-form-item label="物料清单" prop="bulkPlanId">
            <bulk-bom-link v-if="bulkOrderDetail.data.bom?.id && bulkOrderDetail.data.bom?.no" :id="bulkOrderDetail.data.bom.id" :no="bulkOrderDetail.data.bom.no"/>
          </el-form-item>
        </el-form>
      </app-panel>
      <bulk-order-items :key="bulkOrderDetail.data!.id + '-' + bulkOrderDetail.data!.version" :bulk-order="bulkOrderDetail.data!" @saved="loadBulkOrder()"/>
    </div>
  </hero-page>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import HeroPage from "@/application/view/common/HeroPage.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto"
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import BulkOrderItems from "@/application/view/domain/bulk/BulkOrderItems.vue";
import BulkQuotationSelector from "@/application/view/support/select/BulkQuotationSelector.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import BulkBomLink from "@/application/view/support/link/BulkBomLink.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import type {BulkQuotationDto} from "@/application/model/dto/BulkQuotationDto";
import type {StyleDto} from "@/application/model/dto/StyleDto";
import utils from "@/framework/util/Utils.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const bulkOrderDetail = useDataDetail<BulkOrderDto>()
const bulkOrderForm = useTemplateRef<FormInstance>('bulkOrderForm')

const formDisabled = computed(() => !bulkOrderDetail.isEditing)

const formatTotalAmount = (d: BulkOrderDto) => {
  const amount = d.unitPrice && d.totalQuantity ? d.unitPrice * d.totalQuantity : undefined;
  return amount != null ? utils.formatter.money(amount, {currency: d.currency}) : '-';
}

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

const handleQuotationSelect = (quotation: BulkQuotationDto | null) => {
  if (!quotation) {
    bulkOrderDetail.data!.quotation = undefined
    return
  }
  bulkOrderDetail.data!.quotation = {...quotation}
  bulkOrderDetail.data!.unitPrice = quotation.unitPrice ?? bulkOrderDetail.data!.unitPrice
  bulkOrderDetail.data!.currency = quotation.currency ?? bulkOrderDetail.data!.currency
  bulkOrderDetail.data!.color = quotation.color ?? bulkOrderDetail.data!.color
}


loadBulkOrder()
</script>

