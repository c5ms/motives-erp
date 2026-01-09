<template>
  <app-page :is-loading="detail.isLoading" use-scroll>
    <div class="space-y-1" v-if="detail.isReady">
      <app-panel title="备料单信息" :icon="Odometer" :is-loading="detail.isLoading">
        <template #title>
          <span v-if="detail.data!.no" class="ml-2">{{ detail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialPreparationStatus" :value="detail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Document" @click="handleSave()" v-if="detail.isEditing" :loading="detail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="detail.startEdit()" v-if="!detail.isEditing && MaterialPreparationService.canEdit(detail.data!)" :loading="detail.isWriting">修改</el-button>
            <el-button type="primary" :icon="CircleClose" @click="detail.cancelEdit()" v-if="detail.isEditing" :loading="detail.isWriting">取消</el-button>
            <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="MaterialPreparationService.canSubmit(detail.data!)" :loading="detail.isWriting">提交</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="MaterialPreparationService.canRevoke(detail.data!)" :loading="detail.isWriting">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="MaterialPreparationService.canDelete(detail.data!)" :loading="detail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="detail.isReady">
          <el-form ref="formRef" :model="detail.data" label-width="6em" class="pr-8">
            <div class="grid grid-cols-4 gap-x-12">
              <el-form-item label="备料单号" prop="no">
                <span>{{ detail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId">
                <span>{{ detail.data.customer?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="款号" prop="styleNo">
                <span>{{ detail.data.styleNo || '-' }}</span>
              </el-form-item>
              <el-form-item label="物料类型" prop="category">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="detail.data.category"/>
              </el-form-item>
              <el-form-item label="备料目的" prop="purpose">
                <app-dict-render :dictionary="SysDictionary.MaterialPreparationPurpose" :value="detail.data.purpose"/>
              </el-form-item>
              <el-form-item label="季节" prop="season">
                <el-input v-model.trim="detail.data.season" maxlength="50" clearable v-if="detail.isEditing"/>
                <span v-if="!detail.isEditing">{{ detail.data.season || '-' }}</span>
              </el-form-item>
            </div>
            <el-form-item label="备注" prop="remark" class="col-span-4">
              <el-input v-model.trim="detail.data.remark" type="textarea" :rows="3" maxlength="500" clearable v-if="detail.isEditing"/>
              <span v-if="!detail.isEditing">{{ detail.data.remark || '-' }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <material-preparation-items :preparation="detail.data!" @saved="loadDetail()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import {Check, CircleClose, Close, Delete, Document, Edit, Odometer} from "@element-plus/icons-vue";
import AppPage from "@/framework/component/AppPage.vue";
import type MaterialPreparationDto from "@/application/model/dto/MaterialPreparationDto.ts";
import materialPreparationApi from "@/application/api/materialPreparationApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import MaterialPreparationService from "@/application/service/MaterialPreparationService.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import MaterialPreparationItems from "@/application/view/domain/order/MaterialPreparationItems.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['deleted'])

const detail = useDataDetail<MaterialPreparationDto>()
const formRef = useTemplateRef<FormInstance>('formRef')

const loadDetail = async () => {
  try {
    detail.startLoading();
    const data = await materialPreparationApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  try {
    await get(formRef)?.validate();
    detail.startWriting();
    const saved = await materialPreparationApi.save(detail.data);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess("备料单信息已保存");
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存备料单失败:', e);
      Notifier.messageError("保存失败: " + (e as Error).message);
    }
  } finally {
    detail.finishWriting();
  }
}

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该备料单吗？');
    detail.startWriting();
    const resp = await materialPreparationApi.submit(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('备料单提交成功');
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await Notifier.messageConfirm('确认撤销该备料单吗？');
    detail.startWriting();
    const resp = await materialPreparationApi.revoke(detail.data!.id!);
    detail.merge(resp);
    detail.endEdit();
    Notifier.messageSuccess('备料单已撤销');
    await loadDetail();
  } catch (error) {
    console.error('撤销备料单失败:', error);
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该备料单吗？');
    detail.startWriting();
    await materialPreparationApi.delete(detail.data!.id!);
    Notifier.messageSuccess('备料单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除备料单失败:', error);
  } finally {
    detail.finishWriting();
  }
};


loadDetail()
</script>
