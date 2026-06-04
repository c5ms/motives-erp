<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.GoodType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">{{ SysDictionary.ImportOrderStatus.findLabel(detail.data?.status) }}</hero-stat>
        <hero-stat label="总金额">{{ detail.data?.totalAmount ?? 0 }} USD</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }} KG</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }} KG</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }} M³</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canSubmit" :icon="Position" :loading="isSubmitting" type="primary" @click="handleSubmit">提交</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <el-form class="pr-24" label-width="8em">
          <div class="grid grid-cols-4">
            <el-form-item label="进口单号">
              <span>{{ detail.data?.no ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="往来账户">
              <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="货物类型">
              <app-dict-render :dictionary="SysDictionary.GoodType" :value="detail.data?.goodType" text />
            </el-form-item>
            <el-form-item label="状态">
              <app-dict-render :dictionary="SysDictionary.ImportOrderStatus" :value="detail.data?.status" text />
            </el-form-item>
          </div>
          <div class="grid grid-cols-4">
            <el-form-item class="col-span-4" label="备注">
              <span>{{ detail.data?.remark ?? '-' }}</span>
            </el-form-item>
          </div>
        </el-form>
</app-panel>

      <material-import-items 
        :importOrder="detail.data"
        @saved="load"
      />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Delete, Document, Edit, List, Plus, Position, RefreshLeft } from '@element-plus/icons-vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import importOrderApi from '@/application/api/importOrderApi.ts';
import type { ImportOrderDto, MaterialImportDto, MaterialBondedDto } from '@/application/model/dto/ImportOrderDto';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import MaterialImportItems from '@/application/view/domain/shipment/MaterialImportItems.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: 'deleted'): void; (e: 'back'): void }>();

const detail = useDataDetail<ImportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isSubmitting = ref(false);

const canDelete = computed(() => !!detail.data?.$action?.delete);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canSubmit = computed(() => !!detail.data?.$action?.submit);

async function load() {
  if (!props.id) return;
  try {
    detail.startLoading();
    const data = await importOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
}

function handleBack() {
  emits('back');
}

async function handleDelete() {
  if (!props.id || !canDelete.value) return;
  try {
    await notifier.messageConfirm('确认删除该进口单？删除后不可恢复。');
    isDeleting.value = true;
    await importOrderApi.delete(props.id);
    notifier.messageSuccess('已删除');
    emits('deleted');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '删除失败');
  } finally {
    isDeleting.value = false;
  }
}

async function handleComplete() {
  if (!props.id || !canComplete.value) return;
  try {
    await notifier.messageConfirm('确认完成该进口单？完成后将不可编辑。');
    isCompleting.value = true;
    const saved = await importOrderApi.complete(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已完成');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '完成失败');
  } finally {
    isCompleting.value = false;
  }
}

async function handleRevoke() {
  if (!props.id || !canRevoke.value) return;
  try {
    await notifier.messageConfirm('确认撤销该进口单？撤销后将回退到待处理状态。');
    isRevoking.value = true;
    const saved = await importOrderApi.revoke(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已撤销');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '撤销失败');
  } finally {
    isRevoking.value = false;
  }
}

async function handleSubmit() {
  if (!props.id || !canSubmit.value) return;
  try {
    await notifier.messageConfirm('确认提交该进口单？');
    isSubmitting.value = true;
    const saved = await importOrderApi.submit(props.id);
    detail.merge(saved);
    notifier.messageSuccess('已提交');
  } catch (e) {
    notifier.messageError((e as Error)?.message || '提交失败');
  } finally {
    isSubmitting.value = false;
  }
}

onMounted(load);
</script>