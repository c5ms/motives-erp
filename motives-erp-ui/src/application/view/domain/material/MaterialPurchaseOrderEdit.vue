<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="MaterialPurchaseOrderService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="MaterialPurchaseOrderService.canRevoke(detail.data!)" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="MaterialPurchaseOrderService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="Odometer" :is-loading="detail.isLoading" title="物料采购单信息">
        <template #title>
          <span v-if="detail.data!.no" class="ml-2">{{ detail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderStatus" :value="detail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Document" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && MaterialPurchaseOrderService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="CircleClose" :loading="detail.isWriting" type="primary" @click="detail.cancelEdit()">取消</el-button>
        </template>
        <div v-if="detail.isReady">
          <el-form ref="formRef" :model="detail.data" class="pr-8" label-width="8em">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="采购单号" prop="no">
                <span>{{ detail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId">
                <span>{{ detail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="款名" prop="style.styleName">
                <span v-if="!detail.isEditing">{{ detail.data.style?.styleName || '-' }}</span>
                <style-select-v2 v-if="detail.isEditing" v-model="detail.data.styleId" class="w-full" clearable placeholder="请选择款式"/>
              </el-form-item>
              <el-form-item label="款号" prop="style.styleNo">
                <span>{{ detail.data.style.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="物料类型" prop="category">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="detail.data.category"/>
              </el-form-item>
              <el-form-item label="采购目的" prop="purpose">
                <app-dict-render :dictionary="SysDictionary.MaterialPurchaseOrderPurpose" :value="detail.data.purpose"/>
              </el-form-item>
              <el-form-item label="计划排产工厂" prop="planFactoryId">
                <factory-select-v2 v-if="detail.isEditing" v-model="detail.data.planFactoryId" clearable placeholder="请选择计划排产工厂"/>
                <span v-else>{{ detail.data.planFactory?.shortName ?? detail.data.planFactory?.name ?? '-' }}</span>
              </el-form-item>
              <el-form-item label="计划加贸手册" prop="planEmlHeadId">
                <sas-npts-eml-selector v-if="detail.isEditing" v-model="detail.data.planEmlHeadId" clearable placeholder="请选择计划加贸手册"/>
                <span v-else>{{ detail.data.planEmlHead?.emlNo ?? '-' }}</span>
              </el-form-item>
            </div>
            <el-form-item class="col-span-4" label="备注" prop="remark">
              <el-input v-if="detail.isEditing" v-model.trim="detail.data.remark" :rows="3" clearable maxlength="500" type="textarea"/>
              <span v-if="!detail.isEditing">{{ detail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <material-purchase-order-items :order="detail.data!" @saved="loadDetail()"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import {Check, CircleClose, Close, Delete, Document, Edit, Odometer} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import type {materialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto"
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import MaterialPurchaseOrderService from "@/application/service/MaterialPurchaseOrderService.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import MaterialPurchaseOrderItems from "@/application/view/domain/material/MaterialPurchaseOrderItems.vue";
import StyleSelectV2 from "@/application/view/support/select/StyleSelectV2.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['deleted'])

const detail = useDataDetail<materialPurchaseOrderDto>()
const formRef = useTemplateRef<FormInstance>('formRef')

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await materialPurchaseOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const saved = await materialPurchaseOrderApi.save(detail.data);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("物料采购单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存物料采购单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该物料采购单吗？');
    detail.startWriting();
    const resp = await materialPurchaseOrderApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('物料采购单提交成功');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await Notifier.messageConfirm('确认撤销该物料采购单吗？');
    detail.startWriting();
    const resp = await materialPurchaseOrderApi.revoke(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('物料采购单已撤销');
    await loadDetail();
  } catch (error) {
    console.error('撤销物料采购单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该物料采购单吗？');
    detail.startWriting();
    await materialPurchaseOrderApi.delete(detail.data!.id!);
    Notifier.messageSuccess('物料采购单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除物料采购单失败:', error);
  } finally {
    detail.finishWriting();
  }
};


loadDetail()
</script>
