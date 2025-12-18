<template>
  <div class="flex space-x-2" v-if="contractDetail.isReady">
    <app-panel title="合同条款" class="flex-1">
      <template #buttons>
        <el-button-group>
          <el-button type="primary" :icon="Save" @click="handleSaveContract()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">保存</el-button>
          <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="!contractDetail.isEditing && productionContractUtils.canEdit(contractDetail.data!)" :loading="contractDetail.isWriting">修改</el-button>
          <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
        </el-button-group>
      </template>
      <el-form ref="contractForm" :model="contractDetail.data" label-width="6em" class="pr-4">
        <el-form-item label="合同条款" prop="clauseId">
          <clause-select v-if="contractDetail.isEditing"
                         v-model="contractDetail.data.clauseId"
                         @change="handleClauseChange"/>
          <span v-else>{{ contractDetail.data.clause?.name || '-' }}</span>
        </el-form-item>
        <el-form-item label="条款内容" prop="clauseContent">
          <rich-text-editor v-if="contractDetail.isEditing" v-model="contractDetail.data.clauseContent"/>
          <div v-else class="whitespace-pre-line min-h-10" v-html="contractDetail.data.clauseContent"></div>
        </el-form-item>
      </el-form>
    </app-panel>
    <app-panel title="合同文件" class="flex-2">
      <template #buttons>
        <el-button-group>
          <el-button type="primary" :loading="regenerating" @click="handleRegenerateContract" :disabled="!contractId || !canRegenerateContract">生成</el-button>
          <el-button type="primary" @click="handleDownload" :disabled="!hasContract">下载</el-button>
          <el-button type="primary" @click="handlePrint" :disabled="!hasContract">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasContract">
        <img :src="assets.biz.order_status_completed" class="absolute right-8 w-32 png-red" alt="">
        <app-shadow-dom :content="contractContent" container-class="overflow-auto"/>
      </div>
      <div v-else class="text-sm leading-6 space-y-1 text-gray-400">
        <el-empty description="当前尚未生成正式加工合同文件">
          <div>请先填写合同条款并保存合同，系统将自动生成正式合同文件。</div>
        </el-empty>
      </div>
    </app-panel>
  </div>
</template>

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Back, Edit, Save} from "@icon-park/vue-next";
import type {ProductionContractDto} from "@/application/model/dto/ProductionContractDto";
import type ClauseDto from "@/application/model/dto/ClauseDto";
import Notifier from "@/framework/util/Notifier.ts";
import productionContractApi from "@/application/api/productionContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printElement} from "@/framework/util/UseHtmlPrint.ts";
import ClauseSelect from "@/application/view/component/select/ClauseSelect.vue";
import RichTextEditor from "@/application/view/component/common/RichTextEditor.vue";
import AppShadowDom from "@/framework/component/AppShadowDom.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import productionContractUtils from "@/application/service/ProductionContractService.ts";
import type {FormInstance} from "element-plus";
import type ClauseVo from "@/application/model/vo/ClauseVo.ts";
import assets from '@/application/assets/index.ts'

const props = defineProps<{
  contract: ProductionContractDto | null;
  contractId: number;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<ProductionContractDto>(props.contract);
const contractForm = useTemplateRef<FormInstance>('contractForm');
const regenerating = ref(false);
const hasContract = computed(() => !!contractDetail.data?.contractFile?.id);
const canRegenerateContract = computed(() => {
  return productionContractUtils.canRegenerateContract(contractDetail.data!);
});

const contractContent = ref<string>('');

const loadContractContent = async () => {
  const fileId = contractDetail.data?.contractFile?.id;
  if (!fileId) {
    contractContent.value = '';
    return;
  }
  try {
    contractContent.value = await sysFileApi.getContent(fileId);
  } catch (error) {
    console.error('加载合同内容失败:', error);
    Notifier.messageError('加载合同内容失败');
    contractContent.value = '';
  }
};

watch([hasContract, () => contractDetail.data?.contractFile?.id], () => {
  if (hasContract.value) {
    loadContractContent();
  } else {
    contractContent.value = '';
  }
}, {immediate: true});

const handleClauseChange = (clause?: ClauseDto) => {
  contractDetail.data.clauseId = clause?.id;
  contractDetail.data.clause = clause as ClauseVo;
  contractDetail.data.clauseContent = clause?.content;
};

const handleSaveContract = async () => {
  if (!props.contractId) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  try {
    contractDetail.startWriting();
    const savedContract = await productionContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('加工合同已保存');
    emits('saved', savedContract);
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存加工合同失败:', e);
      Notifier.messageError('保存失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRegenerateContract = async () => {
  if (!props.contractId) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  await Notifier.messageConfirm('确认重新生成加工合同文件吗？');
  try {
    regenerating.value = true;
    const regeneratedContract = await productionContractApi.regenerateContract(props.contractId);
    contractDetail.merge(regeneratedContract);
    Notifier.messageSuccess('加工合同文件已重新生成');
    emits('saved', regeneratedContract);
  } catch (e) {
    console.error('重新生成加工合同文件失败:', e);
    Notifier.messageError('重新生成加工合同文件失败: ' + (e as Error).message);
  } finally {
    regenerating.value = false;
  }
};

const handleDownload = async () => {
  const fileId = contractDetail.data?.contractFile?.id;
  if (!fileId) {
    Notifier.messageWarning('当前没有可下载的合同，请先保存合同');
    return;
  }
  try {
    await sysFileApi.download(fileId);
  } catch {
    Notifier.messageError('合同下载失败');
  }
};

const handlePrint = async () => {
  const fileId = contractDetail.data?.contractFile?.id;
  if (!fileId) {
    Notifier.messageWarning('当前没有可打印的合同，请先保存合同');
    return;
  }
  try {
    const url = sysFileApi.getPreviewUrl(fileId);
    const result = await printElement({
      src: url,
      title: `生产加工合同 - ${props.contract?.no ?? ''}`,
      autoPrint: false,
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

watch(() => props.contract, (newContract) => {
  if (newContract) {
    contractDetail.load(newContract);
  }
}, {immediate: true});

</script>
<style>
.png-red {
  filter: invert(20%) sepia(100%) saturate(7000%) hue-rotate(350deg) brightness(90%) contrast(100%);
}
</style>
