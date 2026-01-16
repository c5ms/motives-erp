<template>
  <app-page :is-loading="returnSlipDetail.isLoading" >
    <div class="space-y-1" v-if="returnSlipDetail.isReady">
      <app-panel title="工厂核料单信息" :icon="FileText" :is-loading="returnSlipDetail.isLoading">
        <template #title>
          <span v-if="returnSlipDetail.data!.no" class="ml-2">{{ returnSlipDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.FactoryMaterialReturnStatus" :value="returnSlipDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="primary" :icon="Check" @click="handleSaveReturnSlip()" v-if="returnSlipDetail.isEditing" :loading="returnSlipDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="returnSlipDetail.startEdit()" v-if="permissions.canStartEdit()" :loading="returnSlipDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="returnSlipDetail.cancelEdit()" v-if="returnSlipDetail.isEditing" :loading="returnSlipDetail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="permissions.submit()" :loading="returnSlipDetail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="permissions.revoke()" :loading="returnSlipDetail.isWriting">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="permissions.delete()" :loading="returnSlipDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="returnSlipDetail.isReady">
          <el-form ref="returnSlipForm" :model="returnSlipDetail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4">
              <el-form-item label="核料单编号" prop="no">
                <span>{{ returnSlipDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="工厂" prop="factoryId" :rules="[{required:true,message:'工厂必填'}]">
                <factory-select v-if="returnSlipDetail.isEditing" v-model="returnSlipDetail.data.factoryId" placeholder="请选择工厂" :disabled="true"/>
                <span v-else>{{ returnSlipDetail.data.factory?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="核料日期" prop="verifyDate" :rules="[{required:true,message:'核料日期必填'}]">
                <el-date-picker v-if="returnSlipDetail.isEditing" v-model="returnSlipDetail.data.verifyDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
                <span v-else>{{ returnSlipDetail.data.verifyDate || '-' }}</span>
              </el-form-item>
              <el-form-item label="核料人" prop="verifier">
                <el-input v-if="returnSlipDetail.isEditing" v-model.trim="returnSlipDetail.data.verifier" maxlength="100" clearable/>
                <span v-else>{{ returnSlipDetail.data.verifier || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.FactoryMaterialReturnStatus" :value="returnSlipDetail.data.status"/>
              </el-form-item>
              <el-form-item label="备注" prop="remark" class="col-span-4">
                <el-input v-if="returnSlipDetail.isEditing" v-model.trim="returnSlipDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable/>
                <span v-else>{{ returnSlipDetail.data.remark || '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="核料单条目">
          <factory-material-return-items v-if="returnSlipDetail.data" :items="returnSlipDetail.data.items || []" :return-slip-id="returnSlipDetail.data.id" :return-slip="returnSlipDetail.data" @saved="loadReturnSlip"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type FactoryMaterialReturnDto from "@/application/model/dto/FactoryMaterialReturnDto.ts";
import factoryMaterialReturnApi from '@/application/api/factoryMaterialReturnApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import FactorySelect from "@/application/view/support/select/FactorySelect.vue";
import FactoryMaterialReturnItems from "@/application/view/domain/production/FactoryMaterialReturnItems.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import FactoryMaterialReturnService from "@/application/service/FactoryMaterialReturnService.ts";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted'])

const returnSlipDetail = useDataDetail<FactoryMaterialReturnDto>()
const returnSlipForm = useTemplateRef<FormInstance>('returnSlipForm')

const permissions = {
  canStartEdit() {
    return !returnSlipDetail.isEditing && !!returnSlipDetail.data?.id && FactoryMaterialReturnService.canEdit(returnSlipDetail.data);
  },
  delete() {
    return !!returnSlipDetail.data?.id && FactoryMaterialReturnService.canDelete(returnSlipDetail.data);
  },
  submit() {
    return !!returnSlipDetail.data?.id && FactoryMaterialReturnService.canSubmit(returnSlipDetail.data);
  },
  revoke() {
    return !!returnSlipDetail.data?.id && FactoryMaterialReturnService.canRevoke(returnSlipDetail.data);
  }
}

const loadReturnSlip = async () => {
  try {
    returnSlipDetail.startLoading();
    const returnSlip = await factoryMaterialReturnApi.getById(props.id);
    returnSlipDetail.load(returnSlip)
  } finally {
    returnSlipDetail.finishLoading();
  }
};

const handleSaveReturnSlip = async () => {
  try {
    await get(returnSlipForm)?.validate();
    returnSlipDetail.startWriting();
    const savedReturnSlip = await factoryMaterialReturnApi.save(returnSlipDetail.data);
    returnSlipDetail.merge(savedReturnSlip);
    returnSlipDetail.endEdit()
    notifier.messageSuccess("工厂核料单信息已保存");
    emits('saved');
  }  finally {
    returnSlipDetail.finishWriting();
  }
}

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该工厂核料单吗？');
    returnSlipDetail.startWriting();
    await factoryMaterialReturnApi.delete(returnSlipDetail.data!.id!);
    notifier.messageSuccess('工厂核料单删除成功');
    emits('deleted');
  } finally {
    returnSlipDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该工厂核料单吗？');
    returnSlipDetail.startWriting();
    const saved = await factoryMaterialReturnApi.submit(returnSlipDetail.data!.id!);
    returnSlipDetail.merge(saved);
    notifier.messageSuccess('工厂核料单已提交');
    emits('saved');
  } finally {
    returnSlipDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该工厂核料单吗？');
    returnSlipDetail.startWriting();
    const saved = await factoryMaterialReturnApi.revoke(returnSlipDetail.data!.id!);
    returnSlipDetail.merge(saved);
    notifier.messageSuccess('工厂核料单已撤销');
    emits('saved');
  } finally {
    returnSlipDetail.finishWriting();
  }
};

loadReturnSlip()
</script>
