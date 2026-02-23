<template>
  <hero-page :is-loading="contractDetail.isLoading" :is-ready="contractDetail.isReady"  :title="contractDetail.data!.no ?? '采购合同'">
    <template #meta>
      <div class="space-x-1">
        <span>{{contractDetail.data!.supplier?.shortName}}</span>
        <span>·</span>
        <span>{{SysDictionary.MaterialCategory.findLabel(contractDetail.data!.materialCategory)}}</span>
        <span>·</span>
        <span>{{bizDictionary.Currency.findLabel(contractDetail.data!.currency ?? '')}}</span>
      </div>
    </template>
    <template #stats>
      <hero-stat label="服务客户">{{contractDetail.data!.customer?.shortName}}</hero-stat>
      <hero-stat label="采购类型">{{ SysDictionary.MaterialSource.findLabel(contractDetail.data!.materialSource ?? '') ?? '-' }}</hero-stat>
      <hero-stat label="采购原因">{{ SysDictionary.MaterialRequestPurpose.findLabel(contractDetail.data!.purpose ?? '') ?? '-' }}</hero-stat>
      <hero-stat label="状态">{{ SysDictionary.MaterialPurchaseContractStatus.findLabel(contractDetail.data!.status ?? '') ?? '-' }}</hero-stat>
      <hero-stat label="结算">{{ SysDictionary.SettlementStatus.findLabel(contractDetail.data!.settlementStatus ?? '') ?? '-' }}</hero-stat>
      <hero-stat label="含税总额">{{ utils.formatter.money(contractDetail.data!.totalAmountWithTax, {currency: contractDetail.data!.currency}) || '-' }}</hero-stat>
    </template>

    <div class="space-y-1">
      <app-panel title="基本信息" :icon="DocDetail">
        <template #buttons>
          <el-button v-if="contractDetail.isEditing" :icon="Check" :loading="contractDetail.isWriting" type="success" @click="handleSaveContract">保存</el-button>
          <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.startEdit()">修改</el-button>
          <el-button v-if="contractDetail.isEditing" :icon="Back" :loading="contractDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          <el-button v-if="permissions.review()" :icon="CheckOne" :loading="contractDetail.isWriting" type="warning" @click="handleReview">审核</el-button>
          <el-button v-if="permissions.revoke()" :icon="Close" :loading="contractDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
          <el-button v-if="permissions.delete()" :icon="Delete" :loading="contractDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
        </template>
        <el-form ref="contractForm" :model="contractDetail.data" :disabled="formDisabled" class="pr-6 pt-3 grid grid-cols-4" label-width="7em">
            <el-form-item label="往来帐户" prop="companyId">
              <company-select  v-model="contractDetail.data.companyId"  clearable placeholder="请选择往来帐户" @change="handleCompanyChange"/>
            </el-form-item>
            <el-form-item label="签约地点" prop="signingPlace">
              <el-input v-model.trim="contractDetail.data.signingPlace"  clearable maxlength="50"/>
            </el-form-item>
            <el-form-item label="税率" prop="taxRate">
              <el-input v-model="contractDetail.data.taxRate" :controls="false"  :max="100" :min="0" :precision="2" type="number" >
                <template #suffix>%</template>
              </el-input>
            </el-form-item>
            <el-form-item :rules="[{required:true,message:'合同账期必填'}]" label="合同账期" prop="contractTerm">
              <el-input v-model.trim="contractDetail.data.contractTerm"  clearable maxlength="50"/>
            </el-form-item>
            <el-form-item :rules="[{required:true,message:'价格条款必填'}]" label="价格条款" prop="incoterms">
              <app-dict-select v-model="contractDetail.data.incoterms" :dictionary="bizDictionary.Incoterms"  clearable placeholder="请选择价格条款"/>
            </el-form-item>
            <el-form-item label="对色光源" prop="lightSource">
              <el-input v-model.trim="contractDetail.data.lightSource"  clearable maxlength="50"/>
            </el-form-item>
            <el-form-item label="付款方式" prop="paymentMethod">
              <app-dict-select v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod"  clearable placeholder="请选择付款方式"/>
            </el-form-item>
        </el-form>
      </app-panel>
      <el-tabs type="border-card" class="min-h-100">
        <el-tab-pane label="采购明细">
          <purchase-contract-items v-if="contractDetail.data" :contract="contractDetail.data" :contract-id="contractDetail.data.id" :contract-status="contractDetail.data.status" :currency="contractDetail.data.currency" :items="contractDetail.data.items || []" :supplier-name="contractDetail.data.supplier?.shortName" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="采购项目">
          <purchase-contract-summaries v-if="contractDetail.data" :currency="contractDetail.data.currency" :summary-list="contractDetail.data.summaries || []"/>
        </el-tab-pane>
        <el-tab-pane label="合同汇总">
          <purchase-contract-entries v-if="contractDetail.data" :can-edit="permissions.edit()" :contract-id="contractDetail.data.id" :currency="contractDetail.data.currency" :entry-list="contractDetail.data.entries || []" :receiver-list="contractDetail.data.receivers || []" @saved="loadContract"/>
        </el-tab-pane>
      </el-tabs>
      <purchase-contract-file v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
    </div>
  </hero-page>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import HeroPage from "@/application/view/common/HeroPage.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, CheckOne, Close, Delete, DocDetail, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/MaterialPurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import utils from "@/framework/util/Utils.ts";
import type { CompanyDto } from "@/application/model/dto/CompanyDto"
import PurchaseContractItems from "@/application/view/domain/material/MaterialPurchaseContractItems.vue";
import PurchaseContractSummaries from "@/application/view/domain/material/MaterialPurchaseContractSummaries.vue";
import PurchaseContractFile from "@/application/view/domain/material/MaterialPurchaseContractFile.vue";
import PurchaseContractEntries from "@/application/view/domain/material/MaterialPurchaseContractEntries.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'revoked'])

const contractDetail = useDataDetail<MaterialPurchaseContractDto>()
const contractForm = useTemplateRef<FormInstance>('contractForm')
const formDisabled = computed(() => !contractDetail.isEditing)

const permissions = {
  canStartEdit() {
    return !contractDetail.isEditing && PurchaseContractService.canEdit(contractDetail.data!);
  },
  edit() {
    return PurchaseContractService.canEdit(contractDetail.data!);
  },
  delete() {
    return PurchaseContractService.canDelete(contractDetail.data!);
  },
  review() {
    return PurchaseContractService.canReview(contractDetail.data!);
  },
  revoke() {
    return true;
    return PurchaseContractService.canRevoke(contractDetail.data!);
  },
  isReviewStatus() {
    return contractDetail.data?.status === PurchaseContractStatus.REVIEW.name;
  }
}

const loadContract = async () => {
  try {
    contractDetail.startLoading();
    const contract = await materialPurchaseContractApi.getById(props.id);
    contractDetail.load(contract)
    if (contract.status === PurchaseContractStatus.REVIEW.name && contractDetail.isEditing) {
      contractDetail.endEdit();
    }
  } finally {
    contractDetail.finishLoading();
  }
};

const handleCompanyChange = (profile: CompanyDto) => {
  contractDetail.data.companyId = profile.id;
  contractDetail.data.company = profile;
};

const handleCancelEdit = () => {
  contractDetail.cancelEdit();
  get(contractForm)?.clearValidate();
}

const handleSaveContract = async () => {
  try {
    await get(contractForm)?.validate();
    contractDetail.startWriting();
    const savedContract = await materialPurchaseContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit()
    get(contractForm)?.clearValidate();
    notifier.messageSuccess("采购合同信息已保存");
    emits('saved');
  } finally {
    contractDetail.finishWriting();
  }
}

const handleReview = async () => {
  try {
    await notifier.messageConfirm('确认提交该采购合同进行审批吗？');
    contractDetail.startWriting();
    const reviewedContract = await materialPurchaseContractApi.review(contractDetail.data!.id!);
    contractDetail.merge(reviewedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('采购合同已提交审批');
    emits('saved', reviewedContract);
    await loadContract();
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该采购合同吗？');
    contractDetail.startWriting();
    const revokedContract = await materialPurchaseContractApi.revoke(contractDetail.data!.id!);
    contractDetail.merge(revokedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('采购合同撤销成功');
    emits('revoked', revokedContract);
    emits('saved', revokedContract);
    await loadContract();
  } finally {
    contractDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该采购合同吗？');
    contractDetail.startWriting();
    await materialPurchaseContractApi.delete(contractDetail.data!.id!);
    notifier.messageSuccess('采购合同删除成功');
    emits('deleted');
  } finally {
    contractDetail.finishWriting();
  }
};

loadContract()
</script>
