<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? detail.data?.companyVo?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.TransportMode.findLabel(detail.data?.transportMode) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.TransportOrderStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="起运地">{{ detail.data?.departurePlace ?? '-' }}</hero-stat>
        <hero-stat label="目的地">{{ detail.data?.destinationPlace ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canEdit" :icon="Edit" :loading="isEditing" type="primary" @click="startEdit">编辑</el-button>
        <el-button v-if="isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
        <el-button v-if="isEditing" :icon="Close" @click="cancelEdit">取消</el-button>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em" :disabled="!isEditing">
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

      <app-panel title="运输信息">
        <el-form :model="detail.data" class="pr-24" label-width="8em" :disabled="!isEditing">
          <div class="grid grid-cols-4">
            <el-form-item label="起运地" prop="departurePlace" :rules="[{ required: true, message: '起运地必填' }]">
              <el-input v-model="detail.data!.departurePlace" clearable placeholder="请输入起运地" />
            </el-form-item>
            <el-form-item label="目的地" prop="destinationPlace" :rules="[{ required: true, message: '目的地必填' }]">
              <el-input v-model="detail.data!.destinationPlace" clearable placeholder="请输入目的地" />
            </el-form-item>
            <el-form-item label="起运日期" prop="departureDate">
              <el-date-picker v-model="detail.data!.departureDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择起运日期" />
            </el-form-item>
            <el-form-item label="到达日期" prop="arrivalDate">
              <el-date-picker v-model="detail.data!.arrivalDate" type="date" value-format="YYYY-MM-DD" placeholder="请选择到达日期" />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item label="备注" prop="remark" class="col-span-4">
              <el-input v-model="detail.data!.remark" type="textarea" :rows="2" placeholder="请输入备注" />
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <transport-order-fees v-if="detail.data?.id" :order="detail.data" @updated="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit } from '@element-plus/icons-vue';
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
import TransportOrderService from '@/application/service/TransportOrderService.ts';
import type { TransportOrderDto } from '@/application/model/dto/TransportOrderDto';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<TransportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isEditing = ref(false);

const canEdit = computed(() => TransportOrderService.canEdit(detail.data!));
const canDelete = computed(() => TransportOrderService.canDelete(detail.data!));
const canComplete = computed(() => TransportOrderService.canComplete(detail.data!));

const load = async () => {
  try {
    detail.startLoading();
    const data = await transportOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const startEdit = () => {
  isEditing.value = true;
};

const cancelEdit = () => {
  isEditing.value = false;
  load();
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await transportOrderApi.save(detail.data!);
    detail.merge(saved);
    isEditing.value = false;
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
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

onMounted(load);
</script>