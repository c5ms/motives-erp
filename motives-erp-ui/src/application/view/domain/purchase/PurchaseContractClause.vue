<template>
  <div v-if="contractDetail.isReady">
    <app-panel title="合同条款">
      <template #buttons>
        <el-button-group>
          <el-button type="primary" :icon="Save" @click="handleSaveContract()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">保存</el-button>
          <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="permissions.canStartEdit()" :loading="contractDetail.isWriting">修改</el-button>
          <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
        </el-button-group>
      </template>
      <el-form ref="contractForm" :model="contractDetail.data" class="pr-4">
        <el-form-item prop="clauseId">
          <clause-select :disabled="!contractDetail.isEditing || permissions.isReviewStatus()"
                         :type="ClauseType.PURCHASE_CONTRACT.name"
                         v-model="contractDetail.data.clauseId"
                         @change="handleClauseChange"/>
        </el-form-item>
        <el-form-item label="" prop="clauseContent">
          <div class="h-156 w-full" v-if="contractDetail.isEditing && !permissions.isReviewStatus()">
            <rich-text-editor v-model="contractDetail.data.clauseContent"/>
          </div>
          <div v-else class="h-auto border border-gray-200 w-full rounded bg-gray-50 overflow-auto p-2">
            <app-html-render :content="contractDetail.data.clauseContent" container-class="overflow-auto"/>
          </div>
        </el-form-item>
      </el-form>
    </app-panel>
  </div>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Back, Edit, Save} from "@icon-park/vue-next";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";
import type ClauseDto from "@/application/model/dto/ClauseDto.ts";
import Notifier from "@/framework/util/Notifier.ts";
import purchaseContractApi from "@/application/api/purchaseContractApi.ts";
import ClauseSelect from "@/application/view/support/select/ClauseSelect.vue";
import RichTextEditor from "@/application/view/common/RichTextEditor.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/PurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import type {FormInstance} from "element-plus";
import type ClauseVo from "@/application/model/vo/ClauseVo.ts";
import ClauseType from "@/application/model/enums/ClauseType.ts";

const props = defineProps<{
  contract: PurchaseContractDto;
}>();

const emits = defineEmits(['saved']);

const contractDetail = useDataDetail<PurchaseContractDto>(props.contract);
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
    const savedContract = await purchaseContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('采购合同已保存');
    emits('saved', savedContract);
  } finally {
    contractDetail.finishWriting();
  }
};
</script>

