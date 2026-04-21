<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <template #buttons>
      <el-button-group>
        <el-button :disabled="detail.isEditing || !canSubmit" :icon="Upload" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
        <el-button :disabled="detail.isEditing || !canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="canDelete" :disabled="detail.isEditing" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no ?? '调厂申请'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.fromFactory?.shortName ?? detail.data?.fromFactory?.code ?? '–' }}</span>
          <span class="text-orange-500">→</span>
          <span>{{ detail.data?.toFactory?.shortName ?? detail.data?.toFactory?.code ?? '–' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionTransferStatus" :value="detail.data?.status" text />
        </hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel title="排产信息">
        <el-descriptions :column="3" border label-width="8em">
          <el-descriptions-item label="原排产 ID">{{ fromSchedule?.id ?? '–' }}</el-descriptions-item>
          <el-descriptions-item label="加工厂">{{ fromSchedule?.factory?.shortName ?? fromSchedule?.factory?.name ?? '–' }}</el-descriptions-item>
          <el-descriptions-item label="订单编号">{{ fromSchedule?.bulkOrder?.no ?? '–' }}</el-descriptions-item>
          <el-descriptions-item label="客户订单号">{{ [fromSchedule?.bulkOrder?.po, fromSchedule?.bulkOrder?.poItem].filter(Boolean).join('-') || '–' }}</el-descriptions-item>
          <el-descriptions-item label="原工厂交期">{{ fromSchedule?.deliveryDate ? utils.formatter.date(fromSchedule.deliveryDate, SystemConsts.format_date) : '–' }}</el-descriptions-item>
          <el-descriptions-item label="原加工数量">{{ fromSchedule?.scheduleQty != null ? utils.formatter.number(fromSchedule.scheduleQty) : '–' }}</el-descriptions-item>
          <el-descriptions-item label="原加工费单价">{{ fromSchedule?.unitPrice != null && fromSchedule?.currency ? utils.formatter.money(fromSchedule.unitPrice, { currency: fromSchedule.currency }) : '–' }}</el-descriptions-item>
          <el-descriptions-item label="原加工手册">
            <span v-if="fromSchedule?.emlHead?.emlNo">{{ fromSchedule?.emlHead?.emlNo }}</span>
            <span v-else class="text-gray-400">未选择</span>
          </el-descriptions-item>
          <el-descriptions-item label="原合同状态">
            <app-dict-render v-if="fromSchedule?.contract?.status" :dictionary="SysDictionary.ProductionContractStatus" :value="fromSchedule.contract.status" text />
            <span v-else>–</span>
          </el-descriptions-item>
          <el-descriptions-item label="原合同编号">{{ fromSchedule?.contract?.no ?? '–' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel :icon="InfoFilled" title="调厂信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!canEdit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4 pr-24" label-width="8em">
          <el-form-item :rules="[{ required: true, message: '请选择原排产' }]" label="原排产" prop="fromScheduleId">
            <production-schedule-select v-model="detail.data!.fromScheduleId" :disabled="!detail.isEditing || !!detail.data?.id" @select="() => {}" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择目标工厂' }]" label="目标工厂" prop="toFactoryId">
            <factory-select-v2 v-model="detail.data!.toFactoryId" :disabled="!detail.isEditing" clearable placeholder="请选择目标工厂" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择调厂模式' }]" label="调厂模式" prop="transferMode">
            <app-dict-select v-model="detail.data!.transferMode" :dictionary="SysDictionary.ProductionTransferMode" :disabled="!detail.isEditing" placeholder="请选择全部/部分" class="w-full" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请填写新工厂交期' }]" label="新工厂交期" prop="deliveryDate">
            <el-date-picker v-model="detail.data!.deliveryDate" :disabled="!detail.isEditing" format="YYYY-MM-DD" type="date" value-format="YYYY-MM-DD" placeholder="交期" class="w-full" />
          </el-form-item>
          <el-form-item label="新加工单价" prop="unitPrice">
            <el-input v-model="detail.data!.unitPrice" :disabled="!detail.isEditing" type="number" :min="0" class="w-full" />
          </el-form-item>
          <el-form-item label="币种" prop="currency">
            <app-dict-select v-model="detail.data!.currency" :dictionary="bizDictionary.Currency" :disabled="!detail.isEditing" clearable placeholder="请选择币种" class="w-full" />
          </el-form-item>
          <el-form-item label="额外调厂费用" prop="extraTransferAmount">
            <el-input v-model="detail.data!.extraTransferAmount" :disabled="!detail.isEditing" type="number" :min="0" class="w-full" />
          </el-form-item>

          <el-form-item label="调厂原因" :rules="[{ required: true, message: '请填写调厂原因' }]" prop="transferReason" class="col-span-4">
            <el-input v-model="detail.data!.transferReason" :disabled="!detail.isEditing" maxlength="200" placeholder="请填写调厂原因" show-word-limit type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef, watch } from 'vue';
import { Back, Check, Delete, Edit, InfoFilled, RefreshLeft, Upload } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import productionTransferApi from '@/application/api/productionTransferApi.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import ProductionTransferService from '@/application/service/ProductionTransferService.ts';
import type { ProductionTransferDto } from '@/application/model/dto/ProductionTransferDto';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import ProductionScheduleSelect from '@/application/view/support/select/ProductionScheduleSelect.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ deleted: [] }>();
const detail = useDataDetail<ProductionTransferDto>();
const formRef = useTemplateRef<FormInstance>('formRef');
const isSubmitting = ref(false);
const isRevoking = ref(false);
const isDeleting = ref(false);
const fromSchedule = ref<ProductionScheduleDto>();

const canEdit = computed(() => ProductionTransferService.canEdit(detail.data));
const canSubmit = computed(() => ProductionTransferService.canSubmit(detail.data));
const canRevoke = computed(() => ProductionTransferService.canRevoke(detail.data));
const canDelete = computed(() => ProductionTransferService.canDelete(detail.data));

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await productionTransferApi.getById(props.id);
    detail.load(data);
    await loadFromSchedule();
  } finally {
    detail.finishLoading();
  }
}

async function loadFromSchedule() {
  const scheduleId = detail.data?.fromScheduleId;
  if (!scheduleId) {
    fromSchedule.value = undefined;
    return;
  }
  try {
    fromSchedule.value = await productionScheduleApi.getById(scheduleId);
  } catch (e) {
    fromSchedule.value = undefined;
  }
}

watch(() => detail.data?.fromScheduleId, loadFromSchedule);

function handleCancelEdit() {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
}

async function handleSave() {
  await get(formRef)?.validate();
  try {
    detail.startWriting();
    const saved = await productionTransferApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(formRef)?.clearValidate();
    notifier.messageSuccess('已保存');
  } finally {
    detail.finishWriting();
  }
}

async function handleSubmit() {
  if (!props.id || !canSubmit.value) return;
  await notifier.messageConfirm('确认提交该调厂申请？提交后需填写完整目标信息方可提交。');
  try {
    isSubmitting.value = true;
    const saved = await productionTransferApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } finally {
    isSubmitting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !canRevoke.value) return;
  await notifier.messageConfirm('确认撤销该调厂申请？');
  try {
    isRevoking.value = true;
    const saved = await productionTransferApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } finally {
    isRevoking.value = false;
  }
}

async function handleDelete() {
  if (!props.id || !canDelete.value) return;
  await notifier.messageConfirm('确认删除该调厂申请吗？');
  try {
    isDeleting.value = true;
    await productionTransferApi.delete(props.id);
    emits('deleted');
    notifier.messageSuccess('已删除');
  } finally {
    isDeleting.value = false;
  }
}

onMounted(load);
</script>
