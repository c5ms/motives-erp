<template>
  <div v-if="contractDetail.isReady">
    <app-panel title="合同条款">
      <template #buttons>
        <el-button-group>
          <el-button v-if="contractDetail.isEditing" :icon="Save" :loading="contractDetail.isWriting" type="primary" @click="handleSaveContract()">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.startEdit()">修改</el-button>
          <el-button v-if="contractDetail.isEditing" :icon="Back" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.cancelEdit()">取消</el-button>
        </el-button-group>
      </template>
      <el-form ref="contractForm" :model="contractDetail.data" class="pr-4">
        <el-form-item prop="clauseId">
          <clause-select v-model="contractDetail.data.clauseId"
                         :disabled="!contractDetail.isEditing || permissions.isReviewStatus()"
                         :type="ClauseType.PURCHASE_CONTRACT.name"
                         @change="handleClauseChange"/>
        </el-form-item>
        <el-form-item label="" prop="clauseContent">
          <div v-if="contractDetail.isEditing && !permissions.isReviewStatus()" class="h-156 w-full">
            <rich-text-editor-v2 v-model="contractDetail.data.clauseContent"/>
          </div>
          <div v-else class="h-auto border border-gray-200 w-full rounded bg-gray-50 overflow-auto p-2">
            <app-html-render :content="contractDetail.data.clauseContent" container-class="overflow-auto"/>
          </div>
        </el-form-item>
      </el-form>
    </app-panel>
  </div>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Back, Edit, Save} from "@icon-park/vue-next";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import materialPurchaseContractApi from "@/application/api/materialPurchaseContractApi.ts";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import RichTextEditor from "@/application/view/common/RichTextEditor.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/MaterialPurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import type {FormInstance} from "element-plus";
import type ClauseVo from "@/application/model/vo/ClauseVo.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";
import RichTextEditorV2 from "@/application/view/common/RichTextEditorV2.vue";

const props = defineProps<{
  contract: MaterialPurchaseContractDto;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<MaterialPurchaseContractDto>(props.contract);
const contractForm = useTemplateRef<FormInstance>('contractForm');

const permissions = {
  canStartEdit() {
    return !contractDetail.isEditing && PurchaseContractService.canEdit(contractDetail.data!);
  },
  edit() {
    return PurchaseContractService.canEdit(contractDetail.data!);
  },
  isReviewStatus() {
    return contractDetail.data?.status === PurchaseContractStatus.REVIEW.name;
  }
}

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
    const savedContract = await materialPurchaseContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('采购合同已保存');
    emits('saved', savedContract);
  } finally {
    contractDetail.finishWriting();
  }
};
</script>

