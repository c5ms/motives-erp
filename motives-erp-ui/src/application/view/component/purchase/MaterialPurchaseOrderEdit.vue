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
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="materialPurchaseOrderUtils.canRevoke(orderDetail.data!)" :loading="orderDetail.isWriting">撤销</el-button>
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
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" v-if="orderDetail.data?.id">
                <div class="flex flex-wrap gap-1">
                  <el-tag v-for="(styleNo, index) in getStyleNos()" :key="index" size="small" :type="getMaterialCategoryTagType()">{{ styleNo }}</el-tag>
                  <span v-if="getStyleNos().length === 0" class="text-gray-400">-</span>
                </div>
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
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>

          <app-field-set title="合同信息" CLASS="p-4 rounded">
            <div v-if="orderDetail.data.materialPurchaseContract && orderDetail.data.materialPurchaseContract.status !== 'PENDING'" class="grid grid-cols-4 gap-4 text-sm">
              <div>
                <span class="text-gray-500">合同编号：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.no || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同状态：</span>
                <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="orderDetail.data.materialPurchaseContract.status"/>
              </div>
              <div>
                <span class="text-gray-500">我方公司抬头：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.companyProfile?.name || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同条款：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.clause?.name || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">付款方式：</span>
                <app-dict-render :dictionary="bizDictionary.PaymentMethod" :value="orderDetail.data.materialPurchaseContract.paymentMethod"/>
              </div>
              <div>
                <span class="text-gray-500">含税总金额：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.totalAmountWithTax ? utils.formatter.money(orderDetail.data.materialPurchaseContract.totalAmountWithTax, {currency: orderDetail.data.currency}) : '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">不含税总金额：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.totalAmount ? utils.formatter.money(orderDetail.data.materialPurchaseContract.totalAmount, {currency: orderDetail.data.currency}) : '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">税额：</span>
                <span>{{ orderDetail.data.materialPurchaseContract.taxAmount ? utils.formatter.money(orderDetail.data.materialPurchaseContract.taxAmount, {currency: orderDetail.data.currency}) : '-' }}</span>
              </div>
            </div>
            <div class="text-sm text-gray-500" v-else>
              未做合同
            </div>
          </app-field-set>

        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="采购项目">
          <material-purchase-order-items v-if="orderDetail.data" :order="orderDetail.data" @saved="handleItemsSaved"/>
        </el-tab-pane>
        <el-tab-pane label="其他费用">
          <material-purchase-order-other-fees v-if="orderDetail.data" :order="orderDetail.data" @saved="handleItemsSaved"/>
        </el-tab-pane>
        <el-tab-pane label="采购合同">
          <material-purchase-order-contract v-if="orderDetail.data"
                                            :contract="orderDetail.data.materialPurchaseContract!"
                                            :order-id="orderDetail.data.id!"
                                            :order-status="orderDetail.data.status"
                                            :currency="orderDetail.data.currency"
                                            @saved="loadOrder"
                                            @submitted="loadOrder"
                                            @revoked="loadOrder"/>
        </el-tab-pane>
        <el-tab-pane label="送货通知">
          <material-delivery-notes v-if="orderDetail.data" :order="orderDetail.data" @saved="handleItemsSaved"/>
        </el-tab-pane>
      </el-tabs>

    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
// @ts-ignore
import MaterialPurchaseOrderItems from "@/application/view/component/purchase/MaterialPurchaseOrderItems.vue";
// @ts-ignore
import MaterialPurchaseOrderOtherFees from "@/application/view/component/purchase/MaterialPurchaseOrderOtherFees.vue";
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
import utils from "@/framework/util/Utils.ts";
import AppFieldSet from "@/framework/component/AppFieldSet.vue";
import MaterialPurchaseOrderContract from "@/application/view/component/purchase/MaterialPurchaseOrderContract.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const orderDetail = useDataDetail<MaterialPurchaseOrderDto>()
const orderForm = useTemplateRef<FormInstance>('orderForm')
const purchaseItems = ref<MaterialPurchaseItemDto[]>([])

const totalQuantity = computed(() => {
  if (!purchaseItems.value || purchaseItems.value.length === 0) {
    return 0;
  }
  return purchaseItems.value
    .reduce((sum, item) => sum + (item.quantity || 0), 0);
})

const getStyleNos = (): string[] => {
  if (!purchaseItems.value || purchaseItems.value.length === 0) {
    return [];
  }
  const styleNos = new Set<string>();
  purchaseItems.value.forEach(item => {
    if (item.salesOrderStyleNo) {
      styleNos.add(item.salesOrderStyleNo);
    }
  });
  return Array.from(styleNos).sort();
}

const getMaterialCategoryTagType = (): string => {
  const category = orderDetail.data?.materialCategory;
  if (!category) return 'info';
  const categoryEntry = SysDictionary.MaterialCategory.findEntry(category);
  return categoryEntry?.type || 'info';
}

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await materialPurchaseOrderApi.getById(props.id);
    orderDetail.load(order)
    // 加载采购项目列表以计算采购数量
    if (order.id) {
      purchaseItems.value = await materialPurchaseOrderApi.listItems(order.id);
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
      purchaseItems.value = await materialPurchaseOrderApi.listItems(orderDetail.data.id);
      // 更新订单的采购数量
      orderDetail.data.quantity = totalQuantity.value;
    } catch (error) {
      console.error('加载采购项目失败:', error);
    }
  }
  await loadOrder();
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

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该采购订单吗？');
    orderDetail.startWriting();
    const resp = await materialPurchaseOrderApi.revoke(orderDetail.data!.id!);
    orderDetail.merge(resp);
    orderDetail.endEdit();
    notifier.messageSuccess('采购订单撤销成功');
    emits('saved');
    await loadOrder();
  } catch (error) {
    console.error('撤销采购订单失败:', error);
    notifier.messageError('撤销失败: ' + (error as Error).message);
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

