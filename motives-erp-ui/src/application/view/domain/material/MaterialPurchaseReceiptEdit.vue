<template>
  <app-page :is-loading="receiptDetail.isLoading" :is-ready="receiptDetail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.submit()" :icon="Check" :loading="receiptDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="Close" :loading="receiptDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="receiptDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel title="采购收料单信息" :icon="FileText" :is-loading="receiptDetail.isLoading">
        <template #title>
          <div class="space-x-1 flex">
            <span>收料单</span>
            <span>{{ receiptDetail.data!.no }}</span>
            <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialPurchaseReceiptStatus" :value="receiptDetail.data!.status"/>
          </div>
        </template>
        <template #buttons>
          <el-button v-if="receiptDetail.isEditing" :icon="Check" :loading="receiptDetail.isWriting" type="primary" @click="handleSaveReceipt()">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="receiptDetail.isWriting" type="primary" @click="receiptDetail.startEdit()">修改</el-button>
          <el-button v-if="receiptDetail.isEditing" :icon="Back" :loading="receiptDetail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
        </template>
        <div v-if="receiptDetail.isReady">
          <el-form ref="receiptForm" :model="receiptDetail.data" :disabled="formDisabled" label-width="7em" class="pr-24">
            <div class="grid grid-cols-4">
              <el-form-item label="收料单编号" prop="no">
                {{ receiptDetail.data.no || '-' }}
              </el-form-item>
              <el-form-item label="合同编号" prop="contractNo">
                {{ receiptDetail.data.contract?.no || receiptDetail.data.contractNo || '-' }}
              </el-form-item>
              <el-form-item label="供应商" prop="supplierId">
                {{ receiptDetail.data.supplier?.shortName || '-' }}
              </el-form-item>
              <el-form-item label="物料类型" prop="materialCategory">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="receiptDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item label="收料日期" prop="receiveDate" :rules="[{required:true,message:'收料日期必填'}]">
                <el-date-picker v-model="receiptDetail.data.receiveDate" type="date" value-format="YYYY-MM-DD" clearable format="YYYY-MM-DD" placeholder="选择日期"/>
              </el-form-item>
              <el-form-item label="收料人" prop="receiver">
                <el-input v-model.trim="receiptDetail.data.receiver" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="receiptDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable show-word-limit/>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <material-purchase-receipt-items v-if="receiptDetail.data" :items="receiptDetail.data.items || []" :receipt-id="receiptDetail.data.id" :receipt="receiptDetail.data" @saved="loadReceipt"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, useTemplateRef} from "vue";
import AppPage from "@/framework/layout/AppPage.vue";
import type {MaterialPurchaseReceiptDto} from "@/application/model/dto/MaterialPurchaseReceiptDto"
import materialPurchaseReceiptApi from '@/application/api/materialPurchaseReceiptApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import MaterialPurchaseReceiptItems from "@/application/view/domain/material/MaterialPurchaseReceiptItems.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialPurchaseReceiptService from "@/application/service/MaterialPurchaseReceiptService.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted'])

const receiptDetail = useDataDetail<MaterialPurchaseReceiptDto>()
const receiptForm = useTemplateRef<FormInstance>('receiptForm')

const formDisabled = computed(() => !receiptDetail.isEditing)

const handleCancelEdit = () => {
  receiptDetail.cancelEdit();
  get(receiptForm)?.clearValidate();
}

const permissions = {
  canStartEdit() {
    return !receiptDetail.isEditing && !!receiptDetail.data?.id && MaterialPurchaseReceiptService.canEdit(receiptDetail.data);
  },
  delete() {
    return !!receiptDetail.data?.id && MaterialPurchaseReceiptService.canDelete(receiptDetail.data);
  },
  submit() {
    return !!receiptDetail.data?.id && MaterialPurchaseReceiptService.canSubmit(receiptDetail.data);
  },
  revoke() {
    return !!receiptDetail.data?.id && MaterialPurchaseReceiptService.canRevoke(receiptDetail.data);
  }
}

const loadReceipt = async () => {
  try {
    receiptDetail.startLoading();
    const receipt = await materialPurchaseReceiptApi.getById(props.id);
    receiptDetail.load(receipt)
  } finally {
    receiptDetail.finishLoading();
  }
};

const handleSaveReceipt = async () => {
  try {
    await get(receiptForm)?.validate();
    receiptDetail.startWriting();
    const savedReceipt = await materialPurchaseReceiptApi.save(receiptDetail.data);
    receiptDetail.merge(savedReceipt);
    receiptDetail.endEdit();
    get(receiptForm)?.clearValidate();
    notifier.messageSuccess("收料单信息已保存");
    emits('saved');
  } finally {
    receiptDetail.finishWriting();
  }
}

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该收料单吗？');
    receiptDetail.startWriting();
    await materialPurchaseReceiptApi.delete(receiptDetail.data!.id!);
    notifier.messageSuccess('收料单删除成功');
    emits('deleted');
  } finally {
    receiptDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该收料单吗？');
    receiptDetail.startWriting();
    const saved = await materialPurchaseReceiptApi.submit(receiptDetail.data!.id!);
    receiptDetail.merge(saved);
    notifier.messageSuccess('收料单已提交');
    emits('saved');
  } finally {
    receiptDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该收料单吗？');
    receiptDetail.startWriting();
    const saved = await materialPurchaseReceiptApi.revoke(receiptDetail.data!.id!);
    receiptDetail.merge(saved);
    notifier.messageSuccess('收料单已撤销');
    emits('saved');
  } finally {
    receiptDetail.finishWriting();
  }
};

loadReceipt()
</script>
