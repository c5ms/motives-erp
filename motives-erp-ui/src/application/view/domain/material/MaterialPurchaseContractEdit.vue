<template>
  <app-page :is-loading="contractDetail.isLoading" use-scroll>
    <div v-if="contractDetail.isReady" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="contractDetail.isLoading" title="采购合同信息">
        <template #title>
          <span v-if="contractDetail.data!.no" class="ml-2">{{ contractDetail.data!.no }}</span>
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="contractDetail.data!.status" class="ml-2"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="contractDetail.isEditing" :icon="Check" :loading="contractDetail.isWriting" type="primary" @click="handleSaveContract()">保存</el-button>
            <el-button v-if="permissions.canStartEdit()" :icon="Edit" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.startEdit()">修改</el-button>
            <el-button v-if="contractDetail.isEditing" :icon="Back" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.cancelEdit()">取消</el-button>
            <el-button v-if="permissions.review()" :icon="CheckOne" :loading="contractDetail.isWriting" type="warning" @click="handleReview()">审核</el-button>
            <el-button v-if="permissions.revoke()" :icon="Close" :loading="contractDetail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
            <el-button v-if="permissions.delete()" :icon="Delete" :loading="contractDetail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="contractDetail.isReady">
          <el-form ref="contractForm" :model="contractDetail.data" class="pr-8" label-width="7em">
            <div class="grid grid-cols-4 space-x-12">
              <el-form-item label="合同编号" prop="no">
                <span>{{ contractDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'供应商必填'}]" label="供应商" prop="supplierId">
                <supplier-select-v2 v-if="contractDetail.isEditing" v-model="contractDetail.data.supplierId" :disabled="true || permissions.isReviewStatus()" placeholder="请选择供应商"/>
                <span v-else>{{ contractDetail.data.supplier?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'客户必填'}]" label="客户" prop="customerId">
                <customer-select-v2 v-if="contractDetail.isEditing" v-model="contractDetail.data.customerId" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" placeholder="请选择客户"/>
                <span v-else>{{ contractDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="contractDetail.data.status"/>
              </el-form-item>
              <el-form-item label="结算状态" prop="settlementStatus">
                <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractSettlementStatus" :value="contractDetail.data.settlementStatus"/>
              </el-form-item>
              <el-form-item label="公司抬头" prop="companyProfileId">
                <company-profile-select v-if="contractDetail.isEditing" v-model="contractDetail.data.companyProfileId" :disabled="permissions.isReviewStatus()" clearable placeholder="请选择公司抬头" @change="handleCompanyProfileChange"/>
                <span v-else>{{ contractDetail.data.companyProfile?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="签约地点" prop="signingPlace">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.signingPlace" :disabled="permissions.isReviewStatus()" clearable maxlength="50"/>
                <span v-else>{{ contractDetail.data.signingPlace || '-' }}</span>
              </el-form-item>
              <el-form-item label="税率" prop="taxRate">
                <el-input  type="number" v-if="contractDetail.isEditing" v-model="contractDetail.data.taxRate" :controls="false" :disabled="permissions.isReviewStatus()" :max="100" :min="0" :precision="2" align="left"/>
                <span v-else>{{ contractDetail.data.taxRate != null ? utils.formatter.number(contractDetail.data.taxRate, {digits: 2}) + '%' : '-' }}</span>
              </el-form-item>
              <el-form-item label="币种" prop="currency">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.currency" :dictionary="bizDictionary.Currency" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable placeholder="请选择币种"/>
                <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="contractDetail.data.currency"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'物料大类必填'}]" label="物料类别" prop="materialCategory">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable placeholder="请选择物料大类"/>
                <app-dict-render v-else :dictionary="SysDictionary.MaterialCategory" :value="contractDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'物料类型必填'}]" label="物料类型" prop="materialSource">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.materialSource" :dictionary="SysDictionary.PurchaseType" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable placeholder="请选择物料类型"/>
                <app-dict-render v-else :dictionary="SysDictionary.MaterialSource" :value="contractDetail.data.materialSource"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'采购原因必填'}]" label="采购原因" prop="purpose">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.purpose" :dictionary="SysDictionary.PurchasePurpose" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable placeholder="请选择采购原因"/>
                <app-dict-render v-else :dictionary="SysDictionary.MaterialRequestPurpose" :value="contractDetail.data.purpose"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'合同账期必填'}]" label="合同账期" prop="contractTerm">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.contractTerm" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable maxlength="50"/>
                <span v-else>{{ contractDetail.data.contractTerm || '-' }}</span>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'价格条款必填'}]" label="价格条款" prop="incoterms">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()" clearable placeholder="请选择价格条款"/>
                <app-dict-render v-else :dictionary="bizDictionary.Incoterms" :value="contractDetail.data.incoterms"/>
              </el-form-item>
              <el-form-item label="对色光源" prop="lightSource">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.lightSource" :disabled="permissions.isReviewStatus()" clearable maxlength="50"/>
                <span v-else>{{ contractDetail.data.lightSource || '-' }}</span>
              </el-form-item>
              <el-form-item label="付款方式" prop="paymentMethod">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" :disabled="permissions.isReviewStatus()" clearable placeholder="请选择付款方式"/>
                <app-dict-render v-else :dictionary="bizDictionary.PaymentMethod" :value="contractDetail.data.paymentMethod"/>
              </el-form-item>
              <el-form-item label="含税总额" prop="totalAmountWithTax">
                <span>{{ contractDetail.data.totalAmountWithTax ? utils.formatter.money(contractDetail.data.totalAmountWithTax, {currency: contractDetail.data.currency}) : '-' }}</span>
              </el-form-item>
            </div>
          </el-form>
        </div>
      </app-panel>

      <el-tabs type="border-card">
        <el-tab-pane label="合同明细">
            <purchase-contract-items v-if="contractDetail.data" :contract="contractDetail.data" :contract-id="contractDetail.data.id" :contract-status="contractDetail.data.status" :currency="contractDetail.data.currency" :items="contractDetail.data.items || []" :supplier-name="contractDetail.data.supplier?.shortName" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="采购项目">
          <purchase-contract-summaries v-if="contractDetail.data" :currency="contractDetail.data.currency" :summary-list="contractDetail.data.summaries || []"/>
        </el-tab-pane>
        <el-tab-pane label="合同汇总">
          <purchase-contract-entries v-if="contractDetail.data" :can-edit="permissions.edit()" :contract-id="contractDetail.data.id" :currency="contractDetail.data.currency" :entry-list="contractDetail.data.entries || []" :receive-factory-list="contractDetail.data.receiveFactories || []" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="合同条款">
          <purchase-contract-clause v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="合同文件">
          <purchase-contract-file v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto.ts";
import materialPurchaseContractApi from '@/application/api/materialPurchaseContractApi.ts';
import notifier from "@/framework/util/Notifier.ts";
import {Back, Check, CheckOne, Close, Delete, Edit, FileText} from "@icon-park/vue-next";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import PurchaseContractService from "@/application/service/MaterialPurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus.ts";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import CompanyProfileSelect from "@/application/view/support/select/CompanyProfileSelect.vue";
import utils from "@/framework/util/Utils.ts";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import PurchaseContractItems from "@/application/view/domain/material/MaterialPurchaseContractItems.vue";
import PurchaseContractSummaries from "@/application/view/domain/material/MaterialPurchaseContractSummaries.vue";
import PurchaseContractFile from "@/application/view/domain/material/MaterialPurchaseContractFile.vue";
import PurchaseContractEntries from "@/application/view/domain/material/MaterialPurchaseContractEntries.vue";
import PurchaseContractClause from "@/application/view/domain/material/MaterialPurchaseContractClause.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'revoked'])

const contractDetail = useDataDetail<MaterialPurchaseContractDto>()
const contractForm = useTemplateRef<FormInstance>('contractForm')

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
    return  true;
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

const handleCompanyProfileChange = (profile: CompanyProfileDto) => {
  contractDetail.data.companyProfileId = profile.id;
  contractDetail.data.companyProfile = profile;
};

const handleSaveContract = async () => {
  try {
    await get(contractForm)?.validate();
    contractDetail.startWriting();
    const savedContract = await materialPurchaseContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit()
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

