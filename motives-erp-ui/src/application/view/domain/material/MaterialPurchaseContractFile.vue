<template>
  <div v-if="contractDetail.isReady">
    <app-panel :icon="DocDetail" title="合同文件" allow-collapse collapsed>
      <template #buttons>
        <el-button-group>
          <el-button :disabled="!contract.id || !permissions.editClause()" @click="clauseDialogVisible = true">修改条款</el-button>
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

    <el-dialog v-model="clauseDialogVisible" title="修改条款" width="800px" destroy-on-close @open="initClauseForm">
      <el-form :model="clauseForm" label-width="0">
        <el-form-item prop="clauseId">
          <clause-select v-model="clauseForm.clauseId" :type="ClauseType.PURCHASE_CONTRACT.name" placeholder="请选择合同条款" @change="handleClauseChange"/>
        </el-form-item>
        <el-form-item prop="clauseContent">
          <div class="h-80 w-full border rounded overflow-hidden">
            <rich-text-editor-v2 v-model="clauseForm.clauseContent"/>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="clauseDialogVisible = false">取消</el-button>
        <el-button :loading="clauseSaving" type="primary" @click="handleSaveClause">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import {computed, reactive, ref, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type { ClauseDto } from "@/application/model/dto/ClauseDto"
import Notifier from "@/framework/util/Notifier.ts";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/MaterialPurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import RichTextEditorV2 from "@/application/view/common/RichTextEditorV2.vue";
import {DocDetail} from "@icon-park/vue-next";

const props = defineProps<{
  contract: MaterialPurchaseContractDto;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<MaterialPurchaseContractDto>(props.contract);
const regenerating = ref(false);
const contractContent = ref<string>('');
const hasContract = computed<boolean>(() => !!props.contract.contractFile?.id);
const clauseDialogVisible = ref(false);
const clauseSaving = ref(false);
const clauseForm = reactive({clauseId: undefined as number | undefined, clauseContent: ''});

const permissions = {
  editClause() {
    return PurchaseContractService.canEdit(contractDetail.data!) && contractDetail.data?.status !== PurchaseContractStatus.REVIEW.name;
  },
  regenerate() {
    return PurchaseContractService.canRegenerateContract(contractDetail.data!)
      && contractDetail.data?.status !== PurchaseContractStatus.REVIEW.name;
  }
}

const initClauseForm = () => {
  const data = contractDetail.data;
  clauseForm.clauseId = data?.clauseId;
  clauseForm.clauseContent = data?.clauseContent ?? data?.clause?.content ?? '';
}

const handleClauseChange = (clause?: ClauseDto) => {
  clauseForm.clauseId = clause?.id;
  clauseForm.clauseContent = clause?.content ?? '';
}

const handleSaveClause = async () => {
  if (!props.contract.id) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  try {
    clauseSaving.value = true;
    const saved = await materialPurchaseContractApi.setClause(props.contract.id, {
      clauseId: clauseForm.clauseId,
      clauseContent: clauseForm.clauseContent
    });
    contractDetail.merge(saved);
    clauseDialogVisible.value = false;
    Notifier.messageSuccess('合同条款已保存');
    emits('saved', saved);
  } finally {
    clauseSaving.value = false;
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

