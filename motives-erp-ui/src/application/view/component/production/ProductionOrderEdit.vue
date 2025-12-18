<template>
  <app-page :is-loading="orderDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="orderDetail.isReady">
      <app-panel title="加工单信息" :icon="FileText" :is-loading="orderDetail.isLoading">
        <template #title>
          <span v-if="orderDetail.data!.no" class="ml-2">{{ orderDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.ProductionOrderStatus" :value="orderDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="primary" :icon="Check" @click="handleSaveOrder()" v-if="orderDetail.isEditing" :loading="orderDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="orderDetail.startEdit()" v-if="!orderDetail.isEditing && productionOrderUtils.canEdit(orderDetail.data!)" :loading="orderDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="orderDetail.cancelEdit()" v-if="orderDetail.isEditing" :loading="orderDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="productionOrderUtils.canSubmit(orderDetail.data!)" :loading="orderDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="productionOrderUtils.canRevoke(orderDetail.data!)" :loading="orderDetail.isWriting">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="productionOrderUtils.canDelete(orderDetail.data!)" :loading="orderDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="orderDetail.isReady">
          <el-form ref="orderForm" :model="orderDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="加工单编号" prop="no">
                <span>{{ orderDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="加工厂" prop="factoryId" :rules="[{required:true,message:'加工厂必填'}]">
                <span>{{ orderDetail.data.factory?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'客户必填'}]">
                <span>{{ orderDetail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo" :rules="[{required:true,message:'款号必填'}]">
                <span>{{ orderDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="交期" prop="deliveryDate">
                <el-date-picker v-if="orderDetail.isEditing" v-model="orderDetail.data.deliveryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.deliveryDate || '-' }}</span>
              </el-form-item>

              <el-form-item label="总件数" prop="totalQuantity">
                <span>{{ utils.formatter.number(orderDetail.data.totalQuantity!) || '-' }}</span>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable/>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>

          <app-field-set title="合同信息" CLASS="bg-blue-50 p-4 rounded">
            <div v-if="orderDetail.data.contract && orderDetail.data.contract.status === 'EFFECTIVE'" class="grid grid-cols-4 gap-4 text-sm">
              <div>
                <span class="text-gray-500">合同编号：</span>
                <span>{{ orderDetail.data.contract.no || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同状态：</span>
                <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="orderDetail.data.contract.status"/>
              </div>
              <div>
                <span class="text-gray-500">我方公司抬头：</span>
                <span>{{ orderDetail.data.contract.companyProfile?.name || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同条款：</span>
                <span>{{ orderDetail.data.contract.clause?.name || '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同单价：</span>
                <span>{{ orderDetail.data.contract.unitPrice ? utils.formatter.money(orderDetail.data.contract.unitPrice) : '-' }}</span>
              </div>
              <div>
                <span class="text-gray-500">合同总价：</span>
                <span>{{ orderDetail.data.contract.totalAmount ? utils.formatter.money(orderDetail.data.contract.totalAmount) : '-' }}</span>
              </div>
            </div>
            <div class="text-sm text-gray-500" v-else>
              未做合同
            </div>
          </app-field-set>

        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="加工项目">
          <production-order-items v-if="orderDetail.data" :items="orderDetail.data.items || []" :order-id="orderDetail.data.id" :order-status="orderDetail.data.status" @saved="loadOrder"/>
        </el-tab-pane>
        <el-tab-pane label="加工合同">
          <production-order-contract v-if="orderDetail.data"
                                     :contract="orderDetail.data.contract!"
                                     :order-id="orderDetail.data.id!"
                                     :order-no="orderDetail.data.no" :order-status="orderDetail.data.status"
                                     @saved="loadOrder"
                                     @submitted="loadOrder"
                                     @revoked="loadOrder"/>
        </el-tab-pane>
      </el-tabs>


    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import productionOrderApi from '@/application/api/productionOrderApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import productionOrderUtils from "@/application/service/ProductionOrderService.ts";
import ProductionOrderItems from "@/application/view/component/production/ProductionOrderItems.vue";
import ProductionOrderContract from "@/application/view/component/production/ProductionOrderContract.vue";
import utils from "@/framework/util/Utils.ts";
import AppFieldSet from "@/framework/component/AppFieldSet.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const orderDetail = useDataDetail<ProductionOrderDto>()
const orderForm = useTemplateRef<FormInstance>('orderForm')

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const order = await productionOrderApi.getById(props.id);
    orderDetail.load(order)
  } catch (error) {
    console.error('加载加工单失败:', error);
    notifier.messageError('加载加工单失败');
  } finally {
    orderDetail.finishLoading();
  }
};

const handleSaveOrder = async () => {
  try {
    await get(orderForm)?.validate();
    orderDetail.startWriting();
    const savedOrder = await productionOrderApi.save(orderDetail.data);
    orderDetail.merge(savedOrder);
    orderDetail.endEdit()
    notifier.messageSuccess("加工单信息已保存");
    emits('saved');
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存加工单失败:', e);
      notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    orderDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该加工单吗？');
    orderDetail.startWriting();
    const resp = await productionOrderApi.submit(orderDetail.data!.id!);
    orderDetail.merge(resp);
    orderDetail.endEdit()
    notifier.messageSuccess('加工单提交成功');
    emits('submit');
    await loadOrder()
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该加工单吗？');
    orderDetail.startWriting();
    const resp = await productionOrderApi.revoke(orderDetail.data!.id!);
    orderDetail.merge(resp);
    orderDetail.endEdit();
    notifier.messageSuccess('加工单撤销成功');
    emits('saved');
    await loadOrder();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该加工单吗？');
    orderDetail.startWriting();
    await productionOrderApi.delete(orderDetail.data!.id!);
    notifier.messageSuccess('加工单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除加工单失败:', error);
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder()
</script>
