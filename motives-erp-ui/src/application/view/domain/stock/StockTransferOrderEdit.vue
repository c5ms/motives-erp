<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady" use-scrollbar>
    <hero-header :title="orderDetail.data?.no ?? '新建调拨单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data?.originalFactory?.shortName ?? orderDetail.data?.originalFactory?.code ?? '-' }}</span>
          <span class="text-orange-500">→</span>
          <span>{{ orderDetail.data?.receiveFactory?.shortName ?? orderDetail.data?.receiveFactory?.code ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.StockTransferOrderStatus" :value="orderDetail.data?.status" text />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="permissions.confirm()" :icon="CircleCheck" :loading="orderDetail.isWriting" type="success" @click="handleConfirm">提交</el-button>
        <el-button v-if="permissions.revoke()" :icon="RefreshLeft" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="permissions.delete()" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel title="调拨单信息" :icon="Document" :is-loading="orderDetail.isLoading">
        <template #buttons>
          <el-button v-if="orderDetail.isEditing" :icon="Check" :loading="orderDetail.isWriting" type="primary" @click="handleSaveOrder">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.startEdit()">修改</el-button>
          <el-button v-if="orderDetail.isEditing" :icon="Back" :loading="orderDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <div v-if="orderDetail.isReady">
          <el-form ref="orderForm" :model="orderDetail.data" :disabled="formDisabled" label-width="7em" class="grid grid-cols-4 pr-24">
            <el-form-item label="备注" prop="remark" class="col-span-2">
              <el-input v-model.trim="orderDetail.data.remark" type="textarea" :rows="3" maxlength="500" clearable show-word-limit />
            </el-form-item>
          </el-form>
        </div>
      </app-panel>
      <stock-transfer-order-schedules v-if="orderDetail.data?.id" :order-id="orderDetail.data.id" :order-status="orderDetail.data.status" @saved="loadOrder" />
    </div>
  </app-page>
</template>

<script setup lang="ts">
import { computed, ref, useTemplateRef } from 'vue';
import type { FormInstance } from 'element-plus';
import { Back, Check, CircleCheck, Delete, Document, Edit, RefreshLeft } from '@element-plus/icons-vue';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import stockTransferOrderApi from '@/application/api/stockTransferOrderApi.ts';
import type { StockTransferOrderDto } from '@/application/model/dto/StockTransferOrderDto.ts';
import type { MaterialTransferScheduleDto } from '@/application/model/dto/MaterialTransferScheduleDto.ts';
import StockTransferOrderSchedules from '@/application/view/domain/stock/StockTransferOrderSchedules.vue';
import StockTransferOrderService from '@/application/service/StockTransferOrderService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ saved: []; deleted: []; revoked: [StockTransferOrderDto] }>();

const orderDetail = useDataDetail<StockTransferOrderDto>();
const orderForm = useTemplateRef<FormInstance>('orderForm');

const formDisabled = computed(() => !orderDetail.isEditing);

const permissions = {
  canStartEdit() {
    return !orderDetail.isEditing && !!orderDetail.data?.id && StockTransferOrderService.canEdit(orderDetail.data);
  },
  confirm() {
    return !!orderDetail.data?.id && StockTransferOrderService.canConfirm(orderDetail.data);
  },
  revoke() {
    return !!orderDetail.data?.id && StockTransferOrderService.canRevoke(orderDetail.data);
  },
  delete() {
    return !!orderDetail.data?.id && StockTransferOrderService.canDelete(orderDetail.data);
  },
};

const loadOrder = async () => {
  if (!props.id) return;
  try {
    orderDetail.startLoading();
    const data = await stockTransferOrderApi.getById(props.id);
    if (data) orderDetail.load(data);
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
    const saved = await stockTransferOrderApi.save(orderDetail.data);
    orderDetail.merge(saved);
    orderDetail.endEdit();
    get(orderForm)?.clearValidate();
    notifier.messageSuccess('调拨单信息已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleConfirm = async () => {
  if (!permissions.confirm()) return;

  const schedules = await stockTransferOrderApi.listSchedules(props.id);
  if (!schedules || schedules.length === 0) {
    notifier.messageError('请先添加调拨明细');
    return;
  }

  const unallocated = schedules.filter(s => !s.productionMaterialRequest);
  if (unallocated.length > 0) {
    notifier.messageError(`存在未分配产线的调拨明细（${unallocated.length}条），请先在明细列表中分配产线物料需求`);
    return;
  }

  await notifier.messageConfirm('确认提交调拨单？提交后将执行库存出入库操作。');

  try {
    orderDetail.startWriting();
    await stockTransferOrderApi.confirm(props.id);
    notifier.messageSuccess('调拨单已提交');
    emits('saved');
    await loadOrder();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!permissions.revoke()) return;
  await notifier.messageConfirm('撤销后将回滚源库存与目标端库存，调拨计划恢复待入单，是否继续？');
  try {
    orderDetail.startWriting();
    const updated = await stockTransferOrderApi.revoke(props.id);
    orderDetail.merge(updated);
    notifier.messageSuccess('调拨单已撤销');
    emits('revoked', updated);
    emits('saved');
    await loadOrder();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  if (!permissions.delete()) return;
  await notifier.messageConfirm('确认删除该调拨单吗？');
  try {
    orderDetail.startWriting();
    await stockTransferOrderApi.delete(props.id);
    notifier.messageSuccess('调拨单已删除');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

loadOrder();
</script>