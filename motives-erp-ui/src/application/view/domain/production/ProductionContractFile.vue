<template>
  <div v-if="contractDetail.isReady" class="flex space-x-2">
    <app-panel class="flex-2" title="合同条款">
      <template #buttons>
        <el-button-group>
          <el-button v-if="contractDetail.isEditing" :icon="Save" :loading="contractDetail.isWriting" type="primary" @click="handleSaveContract()">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.startEdit()">修改</el-button>
          <el-button v-if="contractDetail.isEditing" :icon="Back" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.cancelEdit()">取消</el-button>
        </el-button-group>
      </template>
      <el-form ref="contractForm" :model="contractDetail.data" class="pr-4" label-width="6em">
        <el-form-item label="合同条款" prop="clauseId">
          <clause-select v-if="contractDetail.isEditing"
                         v-model="contractDetail.data.clauseId"
                         :type="ClauseType.PRODUCTION_CONTRACT.name"
                         @change="handleClauseChange"/>
          <span v-else>{{ contractDetail.data.clause?.name || '-' }}</span>
        </el-form-item>
        <el-form-item label="" prop="clauseContent">
          <div v-if="contractDetail.isEditing" class="h-156 w-full">
            <rich-text-editor v-model="contractDetail.data.clauseContent"/>
          </div>
          <div v-else class="h-auto border border-gray-200 w-full rounded bg-gray-50 overflow-auto p-2">
            <app-html-render :content="contractDetail.data.clauseContent" container-class="overflow-auto"/>
          </div>
        </el-form-item>
      </el-form>
    </app-panel>
    <app-panel class="flex-3" title="合同文件">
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
        <el-empty description="当前尚未生成正式加工合同文件">
          <div>请先填写合同条款并保存合同，系统将自动生成正式合同文件。</div>
        </el-empty>
      </div>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import {computed, ref, useTemplateRef, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Back, Edit, Save} from "@icon-park/vue-next";
import type ProductionContractDto from "@/application/model/dto/ProductionContractDto.ts";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import productionContractApi from "@/application/api/productionContractApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import RichTextEditor from "@/application/view/common/RichTextEditor.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import ProductionContractService from "@/application/service/ProductionContractService.ts";
import type {FormInstance} from "element-plus";
import type ClauseVo from "@/application/model/vo/ClauseVo.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";

const props = defineProps<{
  contract: ProductionContractDto;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<ProductionContractDto>(props.contract);
const contractForm = useTemplateRef<FormInstance>('contractForm');
const regenerating = ref(false);
const contractContent = ref<string>('');
const hasContract = computed<boolean>(() => !!props.contract.contractFile?.id);

const permissions = {
  canStartEdit() {
    return !contractDetail.isEditing && ProductionContractService.canEdit(contractDetail.data!);
  },
  edit() {
    return ProductionContractService.canEdit(contractDetail.data!);
  },
  regenerate() {
    return ProductionContractService.canRegenerateContract(contractDetail.data!);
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

const handleClauseChange = (clause?: ClauseDto) => {
  contractDetail.data.clauseId = clause?.id;
  contractDetail.data.clause = clause as ClauseVo;
  contractDetail.data.clauseContent = clause?.content;
};

const handleSaveContract = async () => {
  if (!props.contract.id) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  try {
    contractDetail.startWriting();
    const dataToSave = {
      ...props.contract,
      clauseId: contractDetail.data.clauseId,
      clauseContent: contractDetail.data.clauseContent
    };
    const savedContract = await productionContractApi.save(dataToSave);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('加工合同已保存');
    emits('saved', savedContract);
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRegenerateContract = async () => {
  if (!props.contract.id) {
    Notifier.messageWarning('合同ID不存在');
    return;
  }
  await Notifier.messageConfirm('确认重新生成加工合同文件吗？');
  try {
    regenerating.value = true;
    const regeneratedContract = await productionContractApi.regenerateContract(props.contract.id);
    contractDetail.merge(regeneratedContract);
    Notifier.messageSuccess('加工合同文件已重新生成');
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
      title: `生产加工合同 - ${props.contract.no ?? ''}`,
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

watch(() => props.contract, (newContract) => {
  if (newContract && !contractDetail.isEditing) {
    contractDetail.load(newContract);
  }
}, {deep: true});

</script>

