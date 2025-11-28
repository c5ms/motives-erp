<template>
  <app-page :is-loading="loading.isLoading" use-scroll>
    <div class="space-y-1" v-if="isReady">
      <app-panel title="报价单信息" :icon="FileText" :is-loading="loading.isLoading">
        <template #buttons>
          <el-button-group>
            <el-button type="success" :icon="Check" @click="handleSubmit()" :disabled="!quotationUtils.canSubmit(state.quotation!)" :loading="loading.isLoading">提交</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" :disabled="!quotationUtils.canDelete(state.quotation!)" :loading="loading.isLoading">删除</el-button>
          </el-button-group>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报价单编号">
            <span class="font-medium">{{ state.quotation!.no || '待生成' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <app-dict-render :dictionary="dictionary.QuotationStatus" :value="state.quotation!.status"/>
          </el-descriptions-item>
          <el-descriptions-item label="客户">
            <span class="font-medium">{{ state.quotation!.customerName || '未选择' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="报价轮数">
            <span class="font-medium">{{ state.quotation!.quotationRound || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="季节">
            <span class="font-medium">{{ state.quotation!.season || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="款号">
            <span class="font-medium">{{ state.quotation!.styleNo || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="品名">
            <span class="font-medium">{{ state.quotation!.productName || '-' }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">
            <span class="font-medium">{{ state.quotation!.remark || '无' }}</span>
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <quotation-items :key="state.quotation!.id + '-' + state.quotation!.version" :quotation="state.quotation!" @saved="loadQuotation()"/>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {computed, reactive} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {Quotation} from "@/application/api/quotationApi.ts";
import quotationApi from "@/application/api/quotationApi.ts";
import {useLoading} from "@/framework/util/UseLoading.ts";
import notifier from "@/framework/util/Notifier.ts";
import {Check, Close, Delete, FileText} from "@icon-park/vue-next";
import quotationUtils from "@/application/view/service/quotationUtils.ts";
import AppPanel from "@/framework/component/AppPanel.vue";
import XEUtils from "xe-utils/ctor";
import dictionary from "@/application/common/dictionary.ts";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import QuotationItems from "@/application/view/mgr/quotation/QuotationItems.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'submit', 'deleted'])
const loading = useLoading(false)

const state = reactive({
  quotation: null as Quotation | null,
})

const loadQuotation = async () => {
  try {
    loading.startLoading();
    state.quotation = await quotationApi.getById(props.id);
  } catch (error) {
    console.error('加载报价单失败:', error);
    notifier.messageError('加载报价单失败');
  } finally {
    loading.finishLoading();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该报价单吗？');
    loading.startLoading();
    const resp = await quotationApi.submit(state.quotation!.id!);
    XEUtils.merge(state.quotation, resp)
    notifier.messageSuccess('报价单提交成功');
    emits('submit');
  } catch (error) {
    console.error('提交报价单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该报价单吗？');
    loading.startLoading();
    await quotationApi.delete(state.quotation!.id!);
    notifier.messageSuccess('报价单删除成功');
    emits('deleted');
  } catch (error) {
    console.error('删除报价单失败:', error);
  } finally {
    loading.finishLoading();
  }
};

const isReady = computed(() => {
  return !!state.quotation
})

loadQuotation()
</script>

