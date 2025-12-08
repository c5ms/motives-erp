<template>
  <app-page :is-loading="purchaseOrderDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="purchaseOrderDetail.isReady">
      <app-panel title="采购单信息" :icon="FileText" :is-loading="purchaseOrderDetail.isLoading">
        <template #title>
          <span v-if="purchaseOrderDetail.data!.no" class="ml-2">{{ purchaseOrderDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.PurchaseOrderStatus" :value="purchaseOrderDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSavePurchaseOrder()" v-if="purchaseOrderDetail.isEditing" :loading="purchaseOrderDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="purchaseOrderDetail.startEdit()" v-if="!purchaseOrderDetail.isEditing && purchaseOrderUtils.canEdit(purchaseOrderDetail.data!)" :loading="purchaseOrderDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="purchaseOrderDetail.cancelEdit()" v-if="purchaseOrderDetail.isEditing" :loading="purchaseOrderDetail.isWriting">取消</el-button>
          </el-button-group>
          &nbsp;
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="purchaseOrderUtils.canSubmit(purchaseOrderDetail.data!)" :loading="purchaseOrderDetail.isWriting">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="purchaseOrderUtils.canDelete(purchaseOrderDetail.data!)" :loading="purchaseOrderDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="purchaseOrderDetail.isReady">
          <el-form ref="purchaseOrderForm" :model="purchaseOrderDetail.data" label-width="8em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="采购单编号" prop="no">
                <span>{{ purchaseOrderDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="物料类型" prop="materialCategory" :rules="[{required:true,message:'物料类型不能为空'}]">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="purchaseOrderDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item label="采购类型" prop="type">
                <app-dict-render :dictionary="SysDictionary.PurchaseOrderItemType" :value="purchaseOrderDetail.data.type"/>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.PurchaseOrderStatus" :value="purchaseOrderDetail.data.status"/>
              </el-form-item>
              <el-form-item label="客户" prop="customer">
                <span>{{ purchaseOrderDetail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo">
                <span>{{ purchaseOrderDetail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="purchaseOrderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable v-if="purchaseOrderDetail.isEditing"/>
                <span v-if="!purchaseOrderDetail.isEditing">{{ purchaseOrderDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <purchase-order-items :purchase-order="purchaseOrderDetail.data" @items-changed="loadPurchaseOrder()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {PurchaseOrderDto} from "@/application/model/dto/PurchaseOrderDto.ts";
import purchaseOrderApi from "@/application/api/purchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import purchaseOrderUtils from "@/application/service/PurchaseOrderService.ts";
import PurchaseOrderItems from "@/application/view/component/purchase/PurchaseOrderItems.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])

const purchaseOrderDetail = useDataDetail<PurchaseOrderDto>()
const purchaseOrderForm = useTemplateRef<FormInstance>('purchaseOrderForm')

const loadPurchaseOrder = async () => {
  try {
    purchaseOrderDetail.startLoading();
    const purchaseOrder = await purchaseOrderApi.getById(props.id);
    purchaseOrderDetail.load(purchaseOrder)
  } catch (error) {
    console.error('加载采购单失败:', error);
    Notifier.messageError('加载采购单失败');
  } finally {
    purchaseOrderDetail.finishLoading();
  }
};

const handleSavePurchaseOrder = async () => {
  try {
    await get(purchaseOrderForm)?.validate();
    purchaseOrderDetail.startWriting();
    const saveData = {...purchaseOrderDetail.data} as PurchaseOrderDto;
    if (saveData.customer?.id) {
      saveData.customerId = saveData.customer.id;
    }
    const savedPurchaseOrder = await purchaseOrderApi.save(saveData);
    purchaseOrderDetail.merge(savedPurchaseOrder);
    purchaseOrderDetail.endEdit()
    Notifier.messageSuccess("采购单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存采购单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    purchaseOrderDetail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该采购单吗？');
    purchaseOrderDetail.startWriting();
    const resp = await purchaseOrderApi.submit(purchaseOrderDetail.data!.id!);
    purchaseOrderDetail.merge(resp);
    purchaseOrderDetail.endEdit()
    Notifier.messageSuccess('采购单提交成功');
    emits('submit');
    await loadPurchaseOrder()
  } finally {
    purchaseOrderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该采购单吗？');
    purchaseOrderDetail.startWriting();
    await purchaseOrderApi.delete(purchaseOrderDetail.data!.id!);
    Notifier.messageSuccess('采购单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除采购单失败:', error);
  } finally {
    purchaseOrderDetail.finishWriting();
  }
};

loadPurchaseOrder()
</script>
