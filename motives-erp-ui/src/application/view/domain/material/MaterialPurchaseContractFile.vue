<template>
  <div v-if="contractDetail.isReady">
    <app-panel title="合同文件">
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!contract.id || !permissions.regenerate()" :loading="regenerating" type="primary" @click="handleRegenerateContract">生成</el-button>
          <el-button :disabled="!hasContract" type="primary" @click="handlePrint">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasContract">
        <app-html-render :content="contractContent" container-class="overflow-auto"/>
      </div>
      <div v-else class="text-sm leading-6 space-y-1 text-gray-400">
        <el-empty description="当前尚未生成正式采购合同文件">
          <div>请先填写合同条款并保存合同，系统将自动生成正式合同文件。</div>
        </el-empty>
      </div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/MaterialPurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";

const props = defineProps<{
  contract: MaterialPurchaseContractDto;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<MaterialPurchaseContractDto>(props.contract);
const regenerating = ref(false);
const contractContent = ref<string>('');
const hasContract = computed<boolean>(() => !!props.contract.contractFile?.id);

const permissions = {
  regenerate() {
    return PurchaseContractService.canRegenerateContract(contractDetail.data!)
      && contractDetail.data?.status !== PurchaseContractStatus.REVIEW.name;
  }
}

const loadContractContent = async () => {
  const fileId = props.contract?.contractFile?.id;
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

const handleRegenerateContract = async () => {
  if (!props.contract.id) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  await Notifier.messageConfirm('确认重新生成采购合同文件吗？');
  try {
    regenerating.value = true;
    const regeneratedContract = await materialPurchaseContractApi.regenerateContract(props.contract.id!);
    contractDetail.merge(regeneratedContract);
    Notifier.messageSuccess('采购合同文件已重新生成');
    emits('saved', regeneratedContract);
  } finally {
    regenerating.value = false;
  }
};

const handlePrint = async () => {
  const fileId = contractDetail.data?.contractFile?.id;
  if (!fileId) {
    Notifier.messageWarning('当前没有可打印的合同，请先保存合同');
    return;
  }
  try {
    const result = await printHtml({
      src: sysFileApi.getPreviewUrl(fileId),
      title: `采购合同 - ${props.contract.no ?? ''}`,
      autoPrint: false,
      autoClose: true,
      margin: '10mm',
      orientation: 'landscape'
    });
    if (!result.success && result.message) {
      Notifier.messageError(result.message);
    }
  } catch {
    Notifier.messageError('打印合同失败');
  }
};

watch(() => props.contract.contractFile?.id, (id) => loadContractContent(), {immediate: true});

</script>

