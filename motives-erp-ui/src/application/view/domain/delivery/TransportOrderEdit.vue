<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <!-- HeroHeader（头部展示）-->
    <hero-header :title="detail.data?.no ?? '运输委托单详情'">
      <!-- meta: 重要识别信息（用 · 分隔）-->
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? detail.data?.companyVo?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.TransportMode.findLabel(detail.data?.transportMode) }}</span>
        </div>
      </template>

      <!-- stats: 关键状态/汇总（用 hero-stat）-->
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.TransportOrderStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="起运地">{{ detail.data?.pickupAddress ?? '-' }}</hero-stat>
        <hero-stat label="目的地">{{ detail.data?.deliveryAddress ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <!-- 工具栏按钮：状态操作按钮 -->
    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.complete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <!-- 内容组织 -->
    <div class="space-y-2">
      <!-- 基本信息 Panel -->
      <app-panel title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Edit" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em" :disabled="!detail.isEditing">
          <div class="grid grid-cols-4">
            <el-form-item label="出货账户" prop="companyId" :rules="[{ required: true, message: '出货账户必填' }]">
              <company-select v-model="detail.data!.companyId" clearable placeholder="请选择出货账户" />
            </el-form-item>
            <el-form-item label="客户" prop="customerId" :rules="[{ required: true, message: '客户必填' }]">
              <customer-select-v2 v-model="detail.data!.customerId" clearable placeholder="请选择客户" />
            </el-form-item>
            <el-form-item label="运输方式" prop="transportMode" :rules="[{ required: true, message: '运输方式必填' }]">
              <app-dict-select v-model="detail.data!.transportMode" :dictionary="SysDictionary.TransportMode" clearable placeholder="请选择运输方式" />
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <app-dict-render :dictionary="SysDictionary.TransportOrderStatus" :value="detail.data?.status" text />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <!-- 起运地信息 Panel -->
      <app-panel title="起运地信息">
        <el-form :model="detail.data" class="pr-24" label-width="8em" :disabled="!detail.isEditing">
          <div class="grid grid-cols-4">
            <el-form-item label="起运地地址" prop="pickupAddress" class="col-span-2">
              <el-input v-model="detail.data!.pickupAddress" clearable placeholder="请输入起运地地址" />
            </el-form-item>
            <el-form-item label="装货联系人" prop="pickupContact">
              <el-input v-model="detail.data!.pickupContact" clearable placeholder="请输入装货联系人" />
            </el-form-item>
            <el-form-item label="装货联系电话" prop="pickupContactPhone">
              <el-input v-model="detail.data!.pickupContactPhone" clearable placeholder="请输入装货联系电话" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <!-- 目的地信息 Panel -->
      <app-panel title="目的地信息">
        <el-form :model="detail.data" class="pr-24" label-width="8em" :disabled="!detail.isEditing">
          <div class="grid grid-cols-4">
            <el-form-item label="目的地地址" prop="deliveryAddress" class="col-span-2">
              <el-input v-model="detail.data!.deliveryAddress" clearable placeholder="请输入目的地地址" />
            </el-form-item>
            <el-form-item label="到货联系人" prop="deliveryContact">
              <el-input v-model="detail.data!.deliveryContact" clearable placeholder="请输入到货联系人" />
            </el-form-item>
            <el-form-item label="到货联系电话" prop="deliveryContactPhone">
              <el-input v-model="detail.data!.deliveryContactPhone" clearable placeholder="请输入到货联系电话" />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="通知人" prop="notifier">
              <el-input v-model="detail.data!.notifier" clearable placeholder="请输入通知人" />
            </el-form-item>
            <el-form-item label="要求完成日期" prop="requiredCompletionDate">
              <el-date-picker v-model="detail.data!.requiredCompletionDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择要求完成日期" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <!-- 费用明细 -->
      <transport-order-fees v-if="detail.data?.id" :order="detail.data" @updated="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import TransportOrderFees from '@/application/view/domain/delivery/TransportOrderFees.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import transportOrderApi from '@/application/api/transportOrderApi.ts';
import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<TransportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);

const load = async () => {
  try {
    detail.startLoading();
    const data = await transportOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await transportOrderApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
};

const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？');
  try {
    isDeleting.value = true;
    await transportOrderApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleComplete = async () => {
  await notifier.messageConfirm('确定完成运输委托单？');
  try {
    isCompleting.value = true;
    const result = await transportOrderApi.complete(props.id);
    detail.merge(result);
    notifier.messageSuccess('运输委托单已完成');
  } finally {
    isCompleting.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await transportOrderApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

onMounted(load);
</script>