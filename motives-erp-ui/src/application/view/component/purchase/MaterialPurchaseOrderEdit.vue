<template>
  <app-page :is-loading="orderDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="orderDetail.isReady">
      <app-panel title="采购订单信息" :icon="FileText" :is-loading="orderDetail.isLoading">
        <template #title>
          <span v-if="orderDetail.data!.no" class="ml-2">{{ orderDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialPurchaseOrderStatus" :value="orderDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSaveOrder()" v-if="orderDetail.isEditing" :loading="orderDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="orderDetail.startEdit()" v-if="!orderDetail.isEditing && materialPurchaseOrderUtils.canEdit(orderDetail.data!)" :loading="orderDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="orderDetail.cancelEdit()" v-if="orderDetail.isEditing" :loading="orderDetail.isWriting">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="materialPurchaseOrderUtils.canSubmit(orderDetail.data!)" :loading="orderDetail.isWriting">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="materialPurchaseOrderUtils.canDelete(orderDetail.data!)" :loading="orderDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="orderDetail.isReady">
          <el-form ref="orderForm" :model="orderDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="采购单编号" prop="no">
                <span>{{ orderDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="供应商" prop="supplierId" :rules="[{required:true,message:'供应商必填'}]">
                <supplier-select v-if="orderDetail.isEditing" v-model="orderDetail.data.supplierId" :disabled="!!orderDetail.data?.id"/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.supplier?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId">
                <customer-select v-if="orderDetail.isEditing" v-model="orderDetail.data.customerId" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="公司抬头" prop="companyProfileId">
                <el-select v-if="orderDetail.isEditing" v-model="orderDetail.data.companyProfileId" clearable placeholder="请选择公司抬头" style="width: 100%">
                  <el-option v-for="cp in companyProfiles" :key="cp.id" :label="cp.name" :value="cp.id"/>
                </el-select>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.companyProfile?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" :rules="[{required:true,message:'款号必填'}]">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.styleNo" :disabled="!!orderDetail.data?.id" maxlength="50" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="交期" prop="deliveryDate" :rules="[{required:true,message:'交期必填'}]">
                <el-date-picker v-if="orderDetail.isEditing" v-model="orderDetail.data.deliveryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.deliveryDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="采购类型" prop="purchaseType" :rules="[{required:true,message:'采购类型必填'}]">
                <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.purchaseType" :dictionary="SysDictionary.PurchaseType" placeholder="请选择采购类型"/>
                <app-dict-render v-else :dictionary="SysDictionary.PurchaseType" :value="orderDetail.data.purchaseType"/>
              </el-form-item>
              <el-form-item label="物料类型" prop="materialCategory" :rules="[{required:true,message:'物料类型必填'}]">
                <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类型"/>
                <app-dict-render v-if="!orderDetail.isEditing" :dictionary="SysDictionary.MaterialCategory" :value="orderDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item label="采购目的" prop="purpose" :rules="[{required:true,message:'采购目的必填'}]">
                <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.purpose" :dictionary="SysDictionary.PurchasePurpose" placeholder="请选择采购目的"/>
                <app-dict-render v-if="!orderDetail.isEditing" :dictionary="SysDictionary.PurchasePurpose" :value="orderDetail.data.purpose"/>
              </el-form-item>
              <el-form-item label="采购数量" prop="quantity" v-if="orderDetail.data?.id">
                <el-input-number v-if="orderDetail.isEditing" v-model="orderDetail.data.quantity" :precision="2" :min="0" :controls="false" :disabled="true" style="width: 100%"/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.quantity != null ? orderDetail.data.quantity.toFixed(2) : '-' }}</span>
              </el-form-item>
              <el-form-item label="税率" prop="taxRate" :rules="[{required:true,message:'税率必填'}]">
                <el-input-number v-if="orderDetail.isEditing" v-model="orderDetail.data.taxRate" :precision="2" :min="0" :max="100" :controls="false" style="width: 100%"/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.taxRate || '-' }}%</span>
              </el-form-item>
              <el-form-item label="币种" prop="currency" :rules="[{required:true,message:'币种必填'}]">
                <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种"/>
                <app-dict-render v-if="!orderDetail.isEditing" :dictionary="bizDictionary.Currency" :value="orderDetail.data.currency"/>
              </el-form-item>
              <el-form-item label="付款方式" prop="paymentMethod">
                <app-dict-select v-if="orderDetail.isEditing" v-model="orderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="请选择付款方式" clearable/>
                <app-dict-render v-if="!orderDetail.isEditing" :dictionary="bizDictionary.PaymentMethod" :value="orderDetail.data.paymentMethod"/>
              </el-form-item>
              <el-form-item label="自定义合同号" prop="customContractNo">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.customContractNo" maxlength="50" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.customContractNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="签约地点" prop="signingPlace">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.signingPlace" maxlength="50" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.signingPlace || '-' }}</span>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <material-purchase-order-items v-if="orderDetail.data" :order="orderDetail.data" @saved="handleItemsSaved"/>
      <material-delivery-notes v-if="orderDetail.data" :order="orderDetail.data" @saved="handleItemsSaved"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
// @ts-ignore
import MaterialPurchaseOrderItems from "@/application/view/component/purchase/MaterialPurchaseOrderItems.vue";
// @ts-ignore
import MaterialDeliveryNotes from "@/application/view/component/purchase/MaterialDeliveryNotes.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import SupplierSelect from "@/application/view/component/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/component/select/CustomerSelect.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import materialPurchaseOrderUtils from "@/application/service/MaterialPurchaseOrderService.ts";
import type {MaterialPurchaseItemDto} from "@/application/model/dto/MaterialPurchaseItemDto.ts";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import companyProfileApi from "@/application/api/companyProfileApi.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const orderDetail = useDataDetail<MaterialPurchaseOrderDto>()
const orderForm = useTemplateRef<FormInstance>('orderForm')
const purchaseItems = ref<MaterialPurchaseItemDto[]>([])
const companyProfiles = ref<CompanyProfileDto[]>([])

const totalQuantity = computed(() => {
  if (!purchaseItems.value || purchaseItems.value.length === 0) {
    return 0;
  }
  return purchaseItems.value
    .reduce((sum, item) => sum + (item.quantity || 0), 0);
})

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    await loadCompanyProfiles();
    const order = await materialPurchaseOrderApi.getById(props.id);
    orderDetail.load(order)
    // 加载采购项目列表以计算采购数量
    if (order.id) {
      const items = await materialPurchaseOrderApi.listItems(order.id);
      purchaseItems.value = items;
      // 更新订单的采购数量
      orderDetail.data.quantity = totalQuantity.value;
    }
  } catch (error) {
    console.error('加载采购订单失败:', error);
    notifier.messageError('加载采购订单失败');
  } finally {
    orderDetail.finishLoading();
  }
};

const handleItemsSaved = async () => {
  // 重新加载采购项目列表以更新采购数量
  if (orderDetail.data?.id) {
    try {
      const items = await materialPurchaseOrderApi.listItems(orderDetail.data.id);
      purchaseItems.value = items;
      // 更新订单的采购数量
      orderDetail.data.quantity = totalQuantity.value;
    } catch (error) {
      console.error('加载采购项目失败:', error);
    }
  }
  await loadOrder();
};

const loadCompanyProfiles = async () => {
  try {
    const result = await companyProfileApi.query({} as any, {page: 0, size: 200});
    companyProfiles.value = result.items || [];
  } catch (error) {
    console.error('加载公司抬头失败:', error);
  }
};

const handleSaveOrder = async () => {
  try {
    await get(orderForm)?.validate();
    orderDetail.startWriting();
    const savedOrder = await materialPurchaseOrderApi.save(orderDetail.data);
    orderDetail.merge(savedOrder);
    orderDetail.endEdit()
    notifier.messageSuccess("采购订单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存采购订单失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    orderDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该采购订单吗？');
    orderDetail.startWriting();
    const resp = await materialPurchaseOrderApi.submit(orderDetail.data!.id!);
    orderDetail.merge(resp);
    orderDetail.endEdit()
    notifier.messageSuccess('采购订单提交成功');
    emits('submit');
    await loadOrder()
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该采购订单吗？');
    orderDetail.startWriting();
    await materialPurchaseOrderApi.delete(orderDetail.data!.id!);
    notifier.messageSuccess('采购订单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除采购订单失败:', error);
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder()
</script>

