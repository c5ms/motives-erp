<template>
  <app-page :is-loading="returnDetail.isLoading" :is-ready="returnDetail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.submit()" :icon="Check" :loading="returnDetail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="Close" :loading="returnDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="returnDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel title="采购退料单信息" :icon="FileText" :is-loading="returnDetail.isLoading">
        <template #title>
          <div class="space-x-1 flex">
            <span>退料单</span>
            <span>{{ returnDetail.data!.no }}</span>
            <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialPurchaseReturnStatus" :value="returnDetail.data!.status"/>
            <template v-if="returnDetail.data!.receipt">
              <span class="ml-4 text-gray-500">关联收料单</span>
              <el-link class="ml-2" type="primary" @click="navigateToReceipt(returnDetail.data!.receipt!.id!)">
                {{ returnDetail.data!.receipt!.no }} ({{ returnDetail.data!.receipt!.receiveDate }})
              </el-link>
              <app-dict-render class="ml-1" :dictionary="SysDictionary.MaterialPurchaseReceiptStatus" :value="returnDetail.data!.receipt!.status"/>
            </template>
          </div>
        </template>
        <template #buttons>
          <el-button v-if="returnDetail.isEditing" :icon="Check" :loading="returnDetail.isWriting" type="primary" @click="handleSaveReturn()">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="returnDetail.isWriting" type="primary" @click="returnDetail.startEdit()">修改</el-button>
          <el-button v-if="returnDetail.isEditing" :icon="Back" :loading="returnDetail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
        </template>
        <div v-if="returnDetail.isReady">
          <el-form ref="returnForm" :model="returnDetail.data" :disabled="formDisabled" label-width="7em" class="pr-24">
            <div v-if="returnDetail.data.receipt" class="mb-4 p-4 bg-gray-50 rounded">
              <div class="grid grid-cols-4">
                <div class="col-span-4 text-sm font-medium text-gray-600 mb-2">关联收料单</div>
                <el-form-item label="收料单编号" prop="receipt.no">
                  <el-link v-if="returnDetail.data.receipt.id" type="primary" @click="navigateToReceipt(returnDetail.data.receipt!.id!)">{{ returnDetail.data.receipt.no }}</el-link>
                  <span v-else>{{ returnDetail.data.receipt.no }}</span>
                </el-form-item>
                <el-form-item label="合同编号" prop="receipt.contractNo">
                  {{ returnDetail.data.receipt.contractNo }}
                </el-form-item>
                <el-form-item label="收料日期" prop="receipt.receiveDate">
                  {{ returnDetail.data.receipt.receiveDate }}
                </el-form-item>
                <el-form-item label="状态" prop="receipt.status">
                  <app-dict-render :dictionary="SysDictionary.MaterialPurchaseReceiptStatus" :value="returnDetail.data.receipt.status"/>
                </el-form-item>
              </div>
            </div>
            <div class="grid grid-cols-4">
              <el-form-item label="退料单编号" prop="no">
                {{ returnDetail.data.no || '-' }}
              </el-form-item>
              <el-form-item label="供应商" prop="supplierId">
                {{ returnDetail.data.supplier?.shortName || '-' }}
              </el-form-item>
              <el-form-item label="物料类型" prop="materialCategory">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="returnDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item label="退料日期" prop="returnDate" :rules="[{required:true,message:'退料日期必填'}]">
                <el-date-picker v-model="returnDetail.data.returnDate" type="date" value-format="YYYY-MM-DD" clearable format="YYYY-MM-DD" placeholder="选择日期" style="width:100%"/>
              </el-form-item>
              <el-form-item label="退料原因" prop="reason" class="col-span-4" :rules="[{required:true,message:'退料原因必填'}]">
                <el-input v-model.trim="returnDetail.data.reason" type="textarea" :rows="3" maxlength="500" clearable show-word-limit/>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-model.trim="returnDetail.data.remark" type="textarea" :rows="2" maxlength="500" clearable show-word-limit/>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <material-purchase-return-items v-if="returnDetail.data" :items="returnDetail.data.items || []" :return-id="returnDetail.data.id" :return-data="returnDetail.data" :receipt-id="returnDetail.data.receiptId" @saved="loadReturn"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useRouter} from "vue-router";
import {computed, useTemplateRef} from "vue";
import AppPage from "@/framework/layout/AppPage.vue";
import type {MaterialPurchaseReturnDto} from "@/application/model/dto/MaterialPurchaseReturnDto"
import materialPurchaseReturnApi from '@/application/api/materialPurchaseReturnApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import MaterialPurchaseReturnItems from "@/application/view/domain/material/MaterialPurchaseReturnItems.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialPurchaseReturnService from "@/application/service/MaterialPurchaseReturnService.ts";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'deleted']);

const router = useRouter();
const returnDetail = useDataDetail<MaterialPurchaseReturnDto>();
const returnForm = useTemplateRef<FormInstance>('returnForm');

const formDisabled = computed(() => !returnDetail.isEditing)

const handleCancelEdit = () => {
  returnDetail.cancelEdit();
  get(returnForm)?.clearValidate();
}

const navigateToReceipt = (receiptId: number) => {
  router.push({path: '/MaterialPurchaseReceiptMgr', query: {id: String(receiptId)}});
};

const permissions = {
  canStartEdit() {
    return !returnDetail.isEditing && !!returnDetail.data?.id && MaterialPurchaseReturnService.canEdit(returnDetail.data);
  },
  delete() {
    return !!returnDetail.data?.id && MaterialPurchaseReturnService.canDelete(returnDetail.data);
  },
  submit() {
    return !!returnDetail.data?.id && MaterialPurchaseReturnService.canSubmit(returnDetail.data);
  },
  revoke() {
    return !!returnDetail.data?.id && MaterialPurchaseReturnService.canRevoke(returnDetail.data);
  }
};

const loadReturn = async () => {
  try {
    returnDetail.startLoading();
    const data = await materialPurchaseReturnApi.getById(props.id);
    returnDetail.load(data);
  } finally {
    returnDetail.finishLoading();
  }
};

const handleSaveReturn = async () => {
  try {
    await get(returnForm)?.validate();
    returnDetail.startWriting();
    const saved = await materialPurchaseReturnApi.save(returnDetail.data!);
    returnDetail.merge(saved);
    returnDetail.endEdit();
    get(returnForm)?.clearValidate();
    notifier.messageSuccess('退料单信息已保存');
    emits('saved');
  } finally {
    returnDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该退料单吗？');
    returnDetail.startWriting();
    await materialPurchaseReturnApi.delete(returnDetail.data!.id!);
    notifier.messageSuccess('退料单删除成功');
    emits('deleted');
  } finally {
    returnDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该退料单吗？');
    returnDetail.startWriting();
    const saved = await materialPurchaseReturnApi.submit(returnDetail.data!.id!);
    returnDetail.merge(saved);
    notifier.messageSuccess('退料单已提交');
    emits('saved');
  } finally {
    returnDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该退料单吗？');
    returnDetail.startWriting();
    const saved = await materialPurchaseReturnApi.revoke(returnDetail.data!.id!);
    returnDetail.merge(saved);
    notifier.messageSuccess('退料单已撤销');
    emits('saved');
  } finally {
    returnDetail.finishWriting();
  }
};

loadReturn();
</script>
