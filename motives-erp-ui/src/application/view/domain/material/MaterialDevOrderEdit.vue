<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="MaterialDevOrderService.canSubmit(orderDetail.data!)" :icon="CircleCheck" :loading="orderDetail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="MaterialDevOrderService.canWithdraw(orderDetail.data!)" :icon="RefreshLeft" :loading="orderDetail.isWriting" type="warning" @click="handleWithdraw">撤回</el-button>
        <el-button v-if="MaterialDevOrderService.canStart(orderDetail.data!)" :icon="VideoPlay" :loading="orderDetail.isWriting" type="primary" @click="handleStartProcess">开始办理</el-button>
        <el-button v-if="MaterialDevOrderService.canComplete(orderDetail.data!)" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleCompleteProcess">完成办理</el-button>
        <el-button v-if="MaterialDevOrderService.canDelete(orderDetail.data!)" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>
    <div class="space-y-1">
      <app-panel :icon="Document" :is-loading="orderDetail.isLoading" title="开发单信息">
        <template #title>
          <span>物料开发单</span>
          <span v-if="orderDetail.data!.no" class="ml-2">{{ orderDetail.data!.no }}</span>
        </template>
        <template #buttons>
          <el-button v-if="orderDetail.isEditing" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveOrder">保存</el-button>
          <el-button v-if="!orderDetail.isEditing && MaterialDevOrderService.canEdit(orderDetail.data!)" :icon="Edit" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.startEdit()">编辑</el-button>
          <el-button v-if="orderDetail.isEditing" :icon="Back" :loading="orderDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <div v-if="orderDetail.isReady">
          <el-form ref="orderForm" :model="orderDetail.data" class="pr-24" label-width="8em">
            <div class="grid grid-cols-4">
              <el-form-item label="开发单号" prop="no">
                <span>{{ orderDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="款式" prop="styleId">
                <div v-if="orderDetail.isEditing" class="w-full">
                  <style-select-v2 v-model="orderDetail.data.styleId" clearable placeholder="请选择款式" />
                </div>
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.style?.styleName || '-' }}</span>
              </el-form-item>
              <el-form-item label="款季" prop="season">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.season" clearable maxlength="50" placeholder="请输入款季" />
                <span v-if="!orderDetail.isEditing">{{ orderDetail.data.season || '-' }}</span>
              </el-form-item>
              <el-form-item label="物料类别" prop="category">
                <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="orderDetail.data.category" />
              </el-form-item>
              <el-form-item label="客户" prop="customerId">
                <span>{{ orderDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.MaterialDevOrderStatus" :value="orderDetail.data.status" />
              </el-form-item>
              <el-form-item label="受理时间" prop="acceptedAt">
                <span>{{ orderDetail.data.acceptedAt ? Utils.formatter.date(orderDetail.data.acceptedAt, SystemConsts.format_datetime) : '-' }}</span>
              </el-form-item>
              <el-form-item label="办结时间" prop="completedAt">
                <span>{{ orderDetail.data.completedAt ? Utils.formatter.date(orderDetail.data.completedAt, SystemConsts.format_datetime) : '-' }}</span>
              </el-form-item>
              <el-form-item class="col-span-4" label="备注" prop="remark">
                <el-input v-if="orderDetail.isEditing" v-model.trim="orderDetail.data.remark" :rows="3" maxlength="1000" placeholder="请输入备注" show-word-limit type="textarea" />
                <pre v-if="!orderDetail.isEditing" class="whitespace-pre-wrap">{{ orderDetail.data.remark || '-' }}</pre>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>
      <material-dev-requirements :order="orderDetail.data!" @saved="loadOrder" />
      <material-dev-details ref="detailsRef" :order="orderDetail.data!" @saved="loadOrder" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import type { MaterialDevOrderDto } from '@/application/model/dto/MaterialDevOrderDto';
import materialDevOrderApi from '@/application/api/materialDevOrderApi.ts';
import Notifier from '@/framework/util/Notifier.ts';
import { Back, Check, CircleCheck, Delete, Document, Edit, RefreshLeft, VideoPlay } from '@element-plus/icons-vue';
import MaterialDevOrderService from '@/application/service/MaterialDevOrderService.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import MaterialDevRequirements from '@/application/view/domain/material/MaterialDevRequirements.vue';
import MaterialDevDetails from '@/application/view/domain/material/MaterialDevDetails.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import Utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import StyleSelectV2 from '@/application/view/support/select/StyleSelectV2.vue';

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'deleted']);

const orderDetail = useDataDetail<MaterialDevOrderDto>();
const orderForm = useTemplateRef<FormInstance>('orderForm');
const detailsRef = useTemplateRef<InstanceType<typeof MaterialDevDetails>>('detailsRef');

const loadOrder = async () => {
  try {
    orderDetail.startLoading();
    const data = await materialDevOrderApi.getById(props.id);
    orderDetail.load(data);
  } finally {
    orderDetail.finishLoading();
  }
};

const handleCancelEdit = () => {
  orderDetail.cancelEdit();
  get(orderForm)?.clearValidate();
};

const handleSaveOrder = async () => {
  try {
    await get(orderForm)?.validate();
    orderDetail.startWriting();
    const saved = await materialDevOrderApi.save(orderDetail.data!);
    orderDetail.merge(saved);
    orderDetail.endEdit();
    get(orderForm)?.clearValidate();
    Notifier.messageSuccess('表头已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await Notifier.messageConfirm('确认提交该物料开发单吗？');
    orderDetail.startWriting();
    const resp = await materialDevOrderApi.submit(orderDetail.data!.id!);
    orderDetail.merge(resp);
    Notifier.messageSuccess('已提交');
    emits('saved');
    await detailsRef.value?.load();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleStartProcess = async () => {
  try {
    await Notifier.messageConfirm('确认开始办理吗？');
    orderDetail.startWriting();
    const resp = await materialDevOrderApi.start(orderDetail.data!.id!);
    orderDetail.merge(resp);
    Notifier.messageSuccess('已开始办理');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleCompleteProcess = async () => {
  try {
    await Notifier.messageConfirm('确认完成办理吗？');
    orderDetail.startWriting();
    const resp = await materialDevOrderApi.complete(orderDetail.data!.id!);
    orderDetail.merge(resp);
    Notifier.messageSuccess('已完成办理');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleWithdraw = async () => {
  const targetStatus = orderDetail.data!.status === 'PENDING' ? '草稿' : '开发中';
  try {
    await Notifier.messageConfirm(`撤回将退回到${targetStatus}状态，确认撤回吗？`);
    orderDetail.startWriting();
    const resp = await materialDevOrderApi.withdraw(orderDetail.data!.id!);
    orderDetail.merge(resp);
    Notifier.messageSuccess('已撤回');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await Notifier.messageConfirm('确认删除该物料开发单吗？');
    orderDetail.startWriting();
    await materialDevOrderApi.delete(orderDetail.data!.id!);
    Notifier.messageSuccess('已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder();
</script>
