<template>
  <app-panel title="加工合同" :icon="FileText">
    <template #buttons>
      <el-button type="primary" :loading="generating" @click="handleGenerateContract" :disabled="!order.id">生成合同</el-button>
      <el-button type="primary" @click="handleDownload" :disabled="!hasContract">下载合同</el-button>
      <el-button type="primary" @click="handlePrint" :disabled="!hasContract">打印合同</el-button>
    </template>
    <div class="p-4 pr-8">
      <div class="grid grid-cols-2 gap-4">
        <div>
          <el-form :model="order" label-width="6em" class="pr-4">
            <el-form-item label="合同条款" prop="clauseId">
              <el-select v-if="editable"
                         v-model="order.clauseId"
                         placeholder="请选择条款"
                         clearable
                         :loading="loading"
                         @change="handleClauseChange">
                <el-option v-for="clause in clauses"
                           :key="clause.id"
                           :label="clause.name"
                           :value="clause.id"/>
              </el-select>
              <span v-else>{{ selectedClauseName || '-' }}</span>
            </el-form-item>

            <el-form-item label="条款内容" prop="clauseContent">
              <el-input v-if="editable"
                        v-model="order.clauseContent"
                        type="textarea"
                        :rows="10"
                        maxlength="5000"
                        show-word-limit
                        clearable
                        placeholder="请输入或编辑合同条款内容"
              />
              <div v-else class="whitespace-pre-line min-h-10">
                {{ order.clauseContent || '-' }}
              </div>
            </el-form-item>
          </el-form>
        </div>

        <div class="overflow-auto">
          <div v-if="hasContract" class="h-screen overflow-hidden">
            <iframe :src="previewUrl" class="w-full h-full" frameborder="0"></iframe>
          </div>
          <div v-else class="text-sm leading-6 space-y-1 text-gray-400">
            <div class="mb-1">当前尚未生成正式加工合同文件。</div>
            <div>请先填写合同条款并点击「生成合同」，即可在此查看服务器生成的正式合同预览。</div>
          </div>
        </div>
      </div>
    </div>
  </app-panel>
</template>

<script setup lang="ts">
import {computed, onMounted, ref} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {FileText} from "@icon-park/vue-next";
import type {ProductionOrderDto} from "@/application/model/dto/ProductionOrderDto";
import type ClauseDto from "@/application/model/dto/ClauseDto";
import clauseApi from "@/application/api/clauseApi.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import ClauseStatus from "@/application/model/enums/ClauseStatus.ts";
import type {PageResult} from "@/framework/util/useApiClient.ts";
import Notifier from "@/framework/util/Notifier.ts";
import productionOrderApi from "@/application/api/productionOrderApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printElement} from "@/framework/util/UseHtmlPrint.ts";

const props = defineProps<{
  order: ProductionOrderDto;
  editable: boolean;
}>();

const emits = defineEmits(['generated']);

const order = props.order;

const loading = ref(false);
const clauses = ref<ClauseDto[]>([]);
const generating = ref(false);

const selectedClauseName = computed(() => {
  if (!order.clauseId) {
    return "";
  }
  const clause = clauses.value.find(c => c.id === order.clauseId);
  return clause?.name || "";
});

const hasContract = computed(() => !!order.contractFile?.id);

const previewUrl = computed(() => {
  const fileId = order.contractFile?.id;
  return fileId ? sysFileApi.getPreviewUrl(fileId) : "";
});

const loadClauses = async () => {
  try {
    loading.value = true;
    const result = await clauseApi.query(
      {
        type: ClauseType.PRODUCTION_CONTRACT.name,
        status: ClauseStatus.ENABLED.name,
      } as any,
      {
        page: 0,
        size: 100,
      }
    ) as PageResult<ClauseDto>;
    clauses.value = result.items || [];
  } catch (e) {
    Notifier.messageError((e as Error).message);
  } finally {
    loading.value = false;
  }
};

const handleClauseChange = (clauseId?: number) => {
  const clause = clauses.value.find(c => c.id === clauseId);
  if (clause && clause.content) {
    order.clauseContent = clause.content;
  }
};

const handleGenerateContract = async () => {
  if (!order.id) {
    Notifier.messageWarning('请先保存加工单');
    return;
  }
  await Notifier.messageConfirm('确认生成加工合同吗？');
  try {
    generating.value = true;
    order.contractFile=await productionOrderApi.generateContract(order.id);
    Notifier.messageSuccess('加工合同已生成');
    emits('generated');
  } catch (e) {
    Notifier.messageError('生成加工合同失败');
  } finally {
    generating.value = false;
  }
};

const handleDownload = async () => {
  const fileId = order.contractFile?.id;
  if (!fileId) {
    Notifier.messageWarning('当前没有可下载的合同，请先生成合同');
    return;
  }
  try {
    await sysFileApi.download(fileId);
  } catch {
    Notifier.messageError('合同下载失败');
  }
};

const handlePrint = async () => {
  const fileId = order.contractFile?.id;
  if (!fileId) {
    Notifier.messageWarning('当前没有可打印的合同，请先生成合同');
    return;
  }
  try {
    const url = sysFileApi.getPreviewUrl(fileId);
    const result = await printElement({
      src: url,
      title: `生产加工合同 - ${order.no ?? ''}`,
      autoPrint: true,
      autoClose: true,
      margin: '10mm',
      orientation: 'portrait'
    });
    if (!result.success && result.message) {
      Notifier.messageError(result.message);
    }
  } catch {
    Notifier.messageError('打印合同失败');
  }
};

onMounted(loadClauses);
</script>

