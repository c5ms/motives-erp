<template>
  <app-page :is-loading="bulkOrderDetail.isLoading" :is-ready="bulkOrderDetail.isReady">

    <hero-header :title="bulkOrderDetail.data!.no ?? '大货订单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ bulkOrderDetail.data!.customer?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ bulkOrderDetail.data!.style?.styleNo ?? '-' }}</span>
          <span>·</span>
          <span>{{ bulkOrderDetail.data!.totalQuantity ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.BulkOrderStatus" :value="bulkOrderDetail.data.status" text/>
        </hero-stat>
        <hero-stat label="总金额">{{ utils.formatter.money(bulkOrderDetail.data.totalAmount, {currency: bulkOrderDetail.data!.currency!}) }}</hero-stat>
        <hero-stat label="币种">{{ bizDictionary.Currency.findLabel(bulkOrderDetail.data!.currency ?? '') ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!bulkOrderDetail.data?.permission?.submit" :icon="Upload" :loading="bulkOrderDetail.isWriting" type="primary" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!bulkOrderDetail.data?.permission?.delete" :icon="Delete" :loading="bulkOrderDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <div class="flex gap-1 mt-1">
        <app-panel :icon="Info" title="款式" class="w-55">
          <template #buttons>
            <el-button-group>
              <el-button :disabled="!bulkOrderDetail.data?.permission?.edit" :icon="Refresh" :loading="bulkOrderDetail.isWriting" link @click="showChangeStyleDialog = true">变更</el-button>
            </el-button-group>
          </template>

          <div class="size-full space-y-2 rounded  flex flex-col justify-between">
            <div class="flex-1 min-w-0 space-y-1 text-sm ">
              <div class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">客户：</span>
                <span class="font-medium text-gray-800 truncate">{{ bulkOrderDetail.data?.customer?.shortName || bulkOrderDetail.data?.customer?.name || '-' }}</span>
              </div>
              <div class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">款号：</span>
                <span class="font-medium text-gray-800 truncate">{{ bulkOrderDetail.data?.style?.styleNo || '-' }}</span>
              </div>
              <div class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">款名：</span>
                <span class="font-medium text-gray-800 truncate">{{ bulkOrderDetail.data?.style?.styleName || '-' }}</span>
              </div>
              <div class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">季节：</span>
                <span class="font-medium text-gray-800 truncate">{{ bulkOrderDetail.data?.style?.styleSeason || '-' }} </span>
              </div>
              <div class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">年份：</span>
                <span class="font-medium text-gray-800 truncate">{{ bulkOrderDetail.data?.style?.styleYear || '-' }}</span>
              </div>
              <div v-if="bulkOrderDetail.data?.style?.garmentUnit" class="flex items-center ">
                <span class="text-gray-500 w-18 shrink-0">成衣单位：</span>
                <span class="font-medium text-gray-800 truncate">{{ bizDictionary.GarmentUnit.findLabel(bulkOrderDetail.data?.style?.garmentUnit) }}</span>
              </div>
              <div v-if="bulkOrderDetail.data?.style?.styleDescription" class="flex items-start ">
                <span class="text-gray-500 w-18 shrink-0">款式描述：</span>
                <span class="text-gray-800 line-clamp-2">{{ bulkOrderDetail.data?.style?.styleDescription }}</span>
              </div>
            </div>
            <div class="w-50 text-center border border-gray-200 bg-gray-100 flex items-center justify-center overflow-hidden rounded">
              <el-image fit="cover" src="https://pica.zhimg.com/v2-65f40967151b99f8e303b6a91b026104_r.jpg" />
            </div>
          </div>
        </app-panel>
        <app-panel :icon="FileText" title="订单信息" class="grow">
          <template #buttons>
            <el-button-group>
              <el-button v-if="!bulkOrderDetail.isEditing" :disabled="!bulkOrderDetail.data?.permission?.edit" :icon="Edit" :loading="bulkOrderDetail.isWriting" type="primary" @click="bulkOrderDetail.startEdit()">编辑</el-button>
              <el-button v-if="bulkOrderDetail.isEditing" :disabled="!bulkOrderDetail.data?.permission?.edit" :icon="Check" :loading="bulkOrderDetail.isWriting" type="success" @click="handleSaveOrder()">保存</el-button>
              <el-button v-if="bulkOrderDetail.isEditing" :disabled="!bulkOrderDetail.data?.permission?.edit" :icon="Back" :loading="bulkOrderDetail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
            </el-button-group>
          </template>
          <el-form ref="bulkOrderForm" :disabled="!bulkOrderDetail.isEditing" :model="bulkOrderDetail.data" class=" grid grid-cols-4" label-width="7em">
            <el-form-item :rules="[{required: true, message: '客户订单号必填'}]" label="客户订单号" prop="po">
              <div class="grid grid-cols-2 gap-1 w-full">
                <el-input v-model.trim="bulkOrderDetail.data.po" clearable maxlength="50"/>
                <el-input v-model.trim="bulkOrderDetail.data.poItem" clearable maxlength="50" placeholder="子单号"/>
              </div>
            </el-form-item>
            <el-form-item label="报价单" prop="quotationId">
              <bulk-quotation-selector v-model="bulkOrderDetail.data.quotationId" :customer-id="bulkOrderDetail.data.customerId" @select="handleQuotationSelect"/>
            </el-form-item>
            <el-form-item class="col-span-1" label="接单工厂">
              <factory-select-v2 v-model="bulkOrderDetail.data.takingFactoryId" clearable placeholder="请选择加工厂"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '来单日期必填'}]" label="来单日期" prop="orderDate">
              <el-date-picker v-model="bulkOrderDetail.data.orderDate" clearable format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '大货交期必填'}]" label="大货交期" prop="deliveryDate">
              <el-date-picker v-model="bulkOrderDetail.data.deliveryDate" clearable format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '成衣单价必填'}]" label="成衣单价" prop="unitPrice">
              <el-input v-model="bulkOrderDetail.data.unitPrice" :controls="false" :min="0" :precision="2" :step="1" align="left" placeholder="单价" type="number"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '结算币种必填'}]" label="结算币种" prop="currency">
              <app-dict-select v-model="bulkOrderDetail.data.currency" :dictionary="bizDictionary.Currency" clearable placeholder="全部"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '支付方式必填'}]" label="支付方式" prop="paymentMethod">
              <app-dict-select v-model="bulkOrderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="全部"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '价格条款必填'}]" label="价格条款" prop="incoterms">
              <app-dict-select v-model="bulkOrderDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" clearable placeholder="请选择"/>
            </el-form-item>
            <el-form-item label="主面料" prop="mainFabric">
              <el-input v-model.trim="bulkOrderDetail.data.mainFabric" clearable maxlength="200"/>
            </el-form-item>
            <el-form-item label="主面料成分" prop="mainComposition">
              <el-input v-model.trim="bulkOrderDetail.data.mainComposition" clearable maxlength="200"/>
            </el-form-item>
            <el-form-item :rules="[{required: true, message: '成衣颜色必填'}]" label="成衣颜色" prop="color">
              <el-input v-model.trim="bulkOrderDetail.data.color" clearable maxlength="100" placeholder="请输入颜色"/>
            </el-form-item>
            <el-form-item class="col-span-2" label="成衣尺码" prop="sizes">
              <el-input :value="bulkOrderDetail.data.sizes?.join(', ') ?? ''" disabled/>
            </el-form-item>
            <div class="col-span-4 grid grid-cols-2">
              <el-form-item class="col-span-4" label="交货地址" prop="deliveryAddress">
                <el-input v-model.trim="bulkOrderDetail.data.deliveryAddress" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="款式描述" prop="styleDescription">
                <el-input v-model.trim="bulkOrderDetail.data.styleDescription" :rows="3" maxlength="500" resize="none" show-word-limit type="textarea"/>
              </el-form-item>
              <el-form-item label="订单备注" prop="remark">
                <el-input v-model.trim="bulkOrderDetail.data.remark" :rows="3" maxlength="500" resize="none" show-word-limit type="textarea"/>
              </el-form-item>
            </div>
            <el-form-item label="物料清单" prop="bulkPlanId">
              <bulk-bom-link v-if="bulkOrderDetail.data.bom?.id && bulkOrderDetail.data.bom?.no" :id="bulkOrderDetail.data.bom.id" :no="bulkOrderDetail.data.bom.no"/>
            </el-form-item>
          </el-form>
        </app-panel>
      </div>
      <bulk-order-items :key="bulkOrderDetail.data!.id + '-' + bulkOrderDetail.data!.version" :bulk-order="bulkOrderDetail.data!" @saved="loadBulkOrder()"/>
    </div>

    <style-select-window v-model="showChangeStyleDialog" @change="handleStyleChange"/>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef} from "vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import type {BulkOrderDto} from "@/application/model/dto/BulkOrderDto"
import bulkOrderApi from "@/application/api/bulkOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Comment, Delete, Edit, Exchange, FileText, Info, Refresh, Upload} from "@icon-park/vue-next";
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
import StyleSelectWindow from "@/application/view/support/select/StyleSelectWindow.vue";
import type {StyleDto} from "@/application/model/dto/StyleDto";
import type {BulkQuotationDto} from "@/application/model/dto/BulkQuotationDto";
import utils from "@/framework/util/Utils.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import CommentBusinessType from "@/application/model/dict/CommentBusinessType.ts";
import CommentDrawer from "@/application/view/support/comment/CommentDrawer.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const bulkOrderDetail = useDataDetail<BulkOrderDto>()
const bulkOrderForm = useTemplateRef<FormInstance>('bulkOrderForm')
const showChangeStyleDialog = ref(false)


const handleStyleChange = async (style: StyleDto | null) => {
  await Notifier.messageConfirm(`您确定要变更款式为${style?.styleNo}?`);
  if (!style?.id || !bulkOrderDetail.data?.id) return
  try {
    bulkOrderDetail.startWriting()
    const saved = await bulkOrderApi.changeStyle(bulkOrderDetail.data.id, style.id)
    bulkOrderDetail.merge(saved)
    Notifier.messageSuccess('款式变更成功')
  } catch (error) {
    console.error('变更款式失败:', error)
  } finally {
    bulkOrderDetail.finishWriting()
  }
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

