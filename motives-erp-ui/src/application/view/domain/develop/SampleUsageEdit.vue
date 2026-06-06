<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no ?? '样衣领用单'">
      <template #meta>{{ detail.data?.customer?.shortName ?? '-' }} · {{ detail.data?.style?.bulkStyleNo ?? '-' }}</template>
      <template #stats>
        <hero-stat label="数量">{{ detail.data?.quantity ?? 0 }}</hero-stat>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.SampleUsageStatus" :value="detail.data?.status" />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!SampleUsageService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!SampleUsageService.canRevoke(detail.data!)" :icon="Back" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!SampleUsageService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2 p-2">
      <app-panel title="主信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveMain">保存</el-button>
          <el-button v-if="!detail.isEditing && SampleUsageService.canEdit(detail.data!)" :icon="Edit" type="primary" @click="detail.startEdit()">修改</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-form v-if="detail.isReady" ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-2 pr-24" label-width="7em">
          <el-form-item label="客户">
            <span>{{ detail.data!.customer?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="款式">
            <span>{{ detail.data!.style?.styleName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="用途" prop="purpose">
            <app-dict-select v-model="detail.data!.purpose" :dictionary="SysDictionary.SampleUsagePurpose" clearable placeholder="请选择" />
          </el-form-item>
          <el-form-item label="领用日期" prop="issueDate">
            <el-date-picker v-model="detail.data!.issueDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" clearable placeholder="选择日期" style="width: 100%" type="date" />
          </el-form-item>
          <el-form-item label="数量" prop="quantity">
            <el-input v-model="detail.data!.quantity" type="number" />
          </el-form-item>
          <el-form-item class="col-span-2" label="去向" prop="destination">
            <el-input v-model="detail.data!.destination" clearable placeholder="请输入去向" />
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" clearable type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Back, Check, Delete, Edit } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import Notifier from '@/framework/util/Notifier.ts';
import sampleUsageApi from '@/application/api/sampleUsageApi.ts';
import type { SampleUsageDto } from '@/application/model/dto/SampleUsageDto';
import SampleUsageService from '@/application/service/SampleUsageService.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import { get } from '@vueuse/core';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<SampleUsageDto>();

const load = async () => {
  try {
    detail.startLoading();
    const data = await sampleUsageApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSaveMain = async () => {
  await get(formRef)?.validate();
  try {
    detail.startWriting();
    const saved = await sampleUsageApi.save(detail.data!);
    detail.merge(saved);
    get(formRef)?.clearValidate();
    Notifier.messageSuccess('主信息已保存');
    await load();
  } catch (e) {
    detail.addError(e as Error);
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
  load();
};

const handleSubmit = async () => {
  if (!detail.data?.quantity || detail.data.quantity <= 0) {
    Notifier.messageWarning('请填写领用数量');
    return;
  }
  await Notifier.messageConfirm('提交后将扣减库存，确定提交？');
  try {
    detail.startWriting();
    await sampleUsageApi.submit(props.id);
    Notifier.messageSuccess('已提交');
    await load();
  } catch (e) {
    detail.addError(e as Error);
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤销？将回滚库存。');
  try {
    detail.startWriting();
    await sampleUsageApi.revoke(props.id);
    Notifier.messageSuccess('已撤销');
    await load();
  } catch (e) {
    detail.addError(e as Error);
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除该样衣领用单？');
  try {
    detail.startWriting();
    await sampleUsageApi.delete(props.id);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } catch (e) {
    detail.addError(e as Error);
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
</script>
