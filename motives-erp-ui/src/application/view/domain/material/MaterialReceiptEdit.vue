<template>
  <app-page :is-loading="receiptDetail.isLoading" >
    <div class="space-y-1" v-if="receiptDetail.isReady">
      <app-panel title="收料单信息" :icon="FileText" :is-loading="receiptDetail.isLoading">
        <template #title>
          <span v-if="receiptDetail.data!.no" class="ml-2">{{ receiptDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialReceiptStatus" :value="receiptDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="primary" :icon="Check" @click="handleSaveReceipt()" v-if="receiptDetail.isEditing" :loading="receiptDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="receiptDetail.startEdit()" v-if="permissions.canStartEdit()" :loading="receiptDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="receiptDetail.cancelEdit()" v-if="receiptDetail.isEditing" :loading="receiptDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="permissions.submit()" :loading="receiptDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="permissions.revoke()" :loading="receiptDetail.isWriting">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="permissions.delete()" :loading="receiptDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="receiptDetail.isReady">
          <el-form ref="receiptForm" :model="receiptDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="收料单编号" prop="no">
                <span>{{ receiptDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="收料类型" prop="type">
                <app-dict-render :dictionary="SysDictionary.MaterialReceiptType" :value="receiptDetail.data.type"/>
              </el-form-item>
              <el-form-item v-if="receiptDetail.data.type === 'FACTORY'" label="工厂" prop="factoryId" :rules="[{required:true,message:'工厂必填'}]">
                <factory-select-v2 v-if="receiptDetail.isEditing" v-model="receiptDetail.data.factoryId" placeholder="请选择工厂" :disabled="true"/>
                <span v-else>{{ receiptDetail.data.factory?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item v-if="receiptDetail.data.type === 'WAREHOUSE'" label="收料地址" prop="receiveAddress">
                <el-input v-if="receiptDetail.isEditing" v-model.trim="receiptDetail.data.receiveAddress" maxlength="500" clearable/>
                <span v-else>{{ receiptDetail.data.receiveAddress || '-' }}</span>
              </el-form-item>
              <el-form-item label="收料日期" prop="receiveDate" :rules="[{required:true,message:'收料日期必填'}]">
                <el-date-picker v-if="receiptDetail.isEditing" v-model="receiptDetail.data.receiveDate" type="date" value-format="YYYY-MM-DD" />
                <span v-else>{{ receiptDetail.data.receiveDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="收料人" prop="receiver">
                <el-input v-if="receiptDetail.isEditing" v-model.trim="receiptDetail.data.receiver" maxlength="100" clearable/>
                <span v-else>{{ receiptDetail.data.receiver || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.MaterialReceiptStatus" :value="receiptDetail.data.status"/>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="receiptDetail.isEditing" v-model.trim="receiptDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable/>
                <span v-else>{{ receiptDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <material-receipt-items v-if="receiptDetail.data" :items="receiptDetail.data.items || []" :receipt-id="receiptDetail.data.id" :receipt="receiptDetail.data" @saved="loadReceipt"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type MaterialReceiptDto from "@/application/model/dto/MaterialReceiptDto.ts";
import materialReceiptApi from '@/application/api/materialReceiptApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import MaterialReceiptItems from "@/application/view/domain/material/MaterialReceiptItems.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import MaterialReceiptService from "@/application/service/MaterialReceiptService.ts";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted'])

const receiptDetail = useDataDetail<MaterialReceiptDto>()
const receiptForm = useTemplateRef<FormInstance>('receiptForm')

const permissions = {
  canStartEdit() {
    return !receiptDetail.isEditing && !!receiptDetail.data?.id && MaterialReceiptService.canEdit(receiptDetail.data);
  },
  delete() {
    return !!receiptDetail.data?.id && MaterialReceiptService.canDelete(receiptDetail.data);
  },
  submit() {
    return !!receiptDetail.data?.id && MaterialReceiptService.canSubmit(receiptDetail.data);
  },
  revoke() {
    return !!receiptDetail.data?.id && MaterialReceiptService.canRevoke(receiptDetail.data);
  }
}

const loadReceipt = async () => {
  try {
    receiptDetail.startLoading();
    const receipt = await materialReceiptApi.getById(props.id);
    receiptDetail.load(receipt)
  } finally {
    receiptDetail.finishLoading();
  }
};

const handleSaveReceipt = async () => {
  try {
    await get(receiptForm)?.validate();
    receiptDetail.startWriting();
    const savedReceipt = await materialReceiptApi.save(receiptDetail.data);
    receiptDetail.merge(savedReceipt);
    receiptDetail.endEdit()
    notifier.messageSuccess("收料单信息已保存");
    emits('saved');
  }  finally {
    receiptDetail.finishWriting();
  }
}

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该收料单吗？');
    receiptDetail.startWriting();
    await materialReceiptApi.delete(receiptDetail.data!.id!);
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
    const saved = await materialReceiptApi.submit(receiptDetail.data!.id!);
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
    const saved = await materialReceiptApi.revoke(receiptDetail.data!.id!);
    receiptDetail.merge(saved);
    notifier.messageSuccess('收料单已撤销');
    emits('saved');
  } finally {
    receiptDetail.finishWriting();
  }
};

loadReceipt()
</script>
