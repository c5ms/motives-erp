<template>
  <app-page :is-loading="contractDetail.isLoading" use-scroll>
    <div class="space-y-1" v-if="contractDetail.isReady">
      <app-panel title="采购合同信息" :icon="FileText" :is-loading="contractDetail.isLoading">
        <template #title>
          <span v-if="contractDetail.data!.no" class="ml-2">{{ contractDetail.data!.no }}</span>
          <app-dict-render class="ml-2" :dictionary="SysDictionary.PurchaseContractStatus" :value="contractDetail.data!.status"/>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button type="primary" :icon="Check" @click="handleSaveContract()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">保存</el-button>
            <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="permissions.canStartEdit()" :loading="contractDetail.isWriting">修改</el-button>
            <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
            <el-button type="warning" :icon="CheckOne" @click="handleReview()" v-if="permissions.review()" :loading="contractDetail.isWriting">审核</el-button>
            <el-button type="warning" :icon="Close" @click="handleRevoke()" v-if="permissions.revoke()" :loading="contractDetail.isWriting">撤销</el-button>
            <el-button type="danger" :icon="Delete" @click="handleDelete()" v-if="permissions.delete()" :loading="contractDetail.isWriting">删除</el-button>
          </el-button-group>
        </template>
        <div v-if="contractDetail.isReady">
          <el-form ref="contractForm" :model="contractDetail.data" label-width="7em" class="pr-8">
            <div class="grid grid-cols-4 space-x-12">
              <el-form-item label="合同编号" prop="no">
                <span>{{ contractDetail.data.no || '-' }}</span>
              </el-form-item>
              <el-form-item label="供应商" prop="supplierId" :rules="[{required:true,message:'供应商必填'}]">
                <supplier-select v-if="contractDetail.isEditing" v-model="contractDetail.data.supplierId" placeholder="请选择供应商" :disabled="true || permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.supplier?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="客户" prop="customerId" :rules="[{required:true,message:'客户必填'}]">
                <customer-select v-if="contractDetail.isEditing" v-model="contractDetail.data.customerId" placeholder="请选择客户" :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.customer?.shortName || '-' }}</span>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <app-dict-render :dictionary="SysDictionary.PurchaseContractStatus" :value="contractDetail.data.status"/>
              </el-form-item>
              <el-form-item label="结算状态" prop="settlementStatus">
                <app-dict-render :dictionary="SysDictionary.PurchaseContractSettlementStatus" :value="contractDetail.data.settlementStatus"/>
              </el-form-item>
              <el-form-item label="公司抬头" prop="companyProfileId">
                <company-profile-select v-if="contractDetail.isEditing" v-model="contractDetail.data.companyProfileId" clearable placeholder="请选择公司抬头" :disabled="permissions.isReviewStatus()" @change="handleCompanyProfileChange"/>
                <span v-else>{{ contractDetail.data.companyProfile?.name || '-' }}</span>
              </el-form-item>
              <el-form-item label="签约地点" prop="signingPlace">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.signingPlace" maxlength="50" clearable :disabled="permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.signingPlace || '-' }}</span>
              </el-form-item>
              <el-form-item label="税率" prop="taxRate">
                <el-input-number v-if="contractDetail.isEditing" v-model="contractDetail.data.taxRate" :min="0" :max="100" :controls="false" align="left" :precision="2" :disabled="permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.taxRate != null ? utils.formatter.number(contractDetail.data.taxRate, {digits:2}) + '%' : '-' }}</span>
              </el-form-item>
              <el-form-item label="币种" prop="currency">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.currency" :dictionary="bizDictionary.Currency" placeholder="请选择币种" clearable :disabled="permissions.isReviewStatus()"/>
                <app-dict-render v-else :dictionary="bizDictionary.Currency" :value="contractDetail.data.currency"/>
              </el-form-item>
              <el-form-item label="物料类别" prop="materialCategory" :rules="[{required:true,message:'物料类别必填'}]">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.materialCategory" :dictionary="SysDictionary.MaterialCategory" placeholder="请选择物料类别" clearable :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <app-dict-render v-else :dictionary="SysDictionary.MaterialCategory" :value="contractDetail.data.materialCategory"/>
              </el-form-item>
              <el-form-item label="采购方式" prop="purchaseType" :rules="[{required:true,message:'采购方式必填'}]">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.purchaseType" :dictionary="SysDictionary.PurchaseType" placeholder="请选择采购方式" clearable :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <app-dict-render v-else :dictionary="SysDictionary.PurchaseType" :value="contractDetail.data.purchaseType"/>
              </el-form-item>
              <el-form-item label="采购目的" prop="purpose" :rules="[{required:true,message:'采购目的必填'}]">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.purpose" :dictionary="SysDictionary.PurchasePurpose" placeholder="请选择采购目的" clearable :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <app-dict-render v-else :dictionary="SysDictionary.PurchasePurpose" :value="contractDetail.data.purpose"/>
              </el-form-item>
              <el-form-item label="合同账期" prop="contractTerm" :rules="[{required:true,message:'合同账期必填'}]">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.contractTerm" maxlength="50" clearable :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.contractTerm || '-' }}</span>
              </el-form-item>
              <el-form-item label="价格条款" prop="incoterms" :rules="[{required:true,message:'价格条款必填'}]">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.incoterms" :dictionary="bizDictionary.Incoterms" placeholder="请选择价格条款" clearable :disabled="!!contractDetail.data?.id || permissions.isReviewStatus()"/>
                <app-dict-render v-else :dictionary="bizDictionary.Incoterms" :value="contractDetail.data.incoterms"/>
              </el-form-item>
              <el-form-item label="对色光源" prop="lightSource">
                <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.lightSource" maxlength="50" clearable :disabled="permissions.isReviewStatus()"/>
                <span v-else>{{ contractDetail.data.lightSource || '-' }}</span>
              </el-form-item>
              <el-form-item label="付款方式" prop="paymentMethod">
                <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="请选择付款方式" clearable :disabled="permissions.isReviewStatus()"/>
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
        <el-tab-pane label="采购计划">
          <div class="space-y-1">
            <purchase-contract-items v-if="contractDetail.data" :items="contractDetail.data.items || []" :contract-id="contractDetail.data.id" :contract-status="contractDetail.data.status" :currency="contractDetail.data.currency" :supplier-name="contractDetail.data.supplier?.shortName" :contract="contractDetail.data" @saved="loadContract"/>
          </div>
        </el-tab-pane>
        <el-tab-pane label="合同汇总">
          <purchase-contract-entries v-if="contractDetail.data" :entry-list="contractDetail.data.entries || []"  :currency="contractDetail.data.currency"/>
        </el-tab-pane>
        <el-tab-pane label="合同条款">
          <purchase-contract-clause v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="合同文件">
          <purchase-contract-file v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract"/>
        </el-tab-pane>
        <el-tab-pane label="送货单">
<!--          <purchase-shipments v-if="contractDetail.data" :contract-id="contractDetail.data.id" :contract-items="contractDetail.data.items || []" @changed="loadContract"/>-->
        </el-tab-pane>
      </el-tabs>
    </div>
  </app-page>
</template>

<script setup lang="ts">
import {useTemplateRef} from "vue";
import AppPage from "@/framework/component/AppPage.vue";
import type {PurchaseContractDto} from "@/application/model/dto/PurchaseContractDto.ts";
import purchaseContractApi from '@/application/api/purchaseContractApi.ts';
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
import PurchaseContractService from "@/application/service/PurchaseContractService.ts";
import PurchaseContractStatus from "@/application/model/enums/PurchaseContractStatus.ts";
import SupplierSelect from "@/application/view/support/select/SupplierSelect.vue";
import CustomerSelect from "@/application/view/support/select/CustomerSelect.vue";
import CompanyProfileSelect from "@/application/view/support/select/CompanyProfileSelect.vue";
import utils from "@/framework/util/Utils.ts";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import PurchaseContractItems from "@/application/view/domain/purchase/PurchaseContractItems.vue";
import PurchaseContractFile from "@/application/view/domain/purchase/PurchaseContractFile.vue";
import PurchaseContractEntries from "@/application/view/domain/purchase/PurchaseContractEntries.vue";
import PurchaseContractClause from "@/application/view/domain/purchase/PurchaseContractClause.vue";

const props = defineProps<{
  id: number;
}>()

const emits = defineEmits(['saved', 'deleted', 'revoked'])

const contractDetail = useDataDetail<PurchaseContractDto>()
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
    return PurchaseContractService.canRevoke(contractDetail.data!);
  },
  isReviewStatus() {
    return contractDetail.data?.status === PurchaseContractStatus.REVIEW.name;
  }
}

const loadContract = async () => {
  try {
    contractDetail.startLoading();
    const contract = await purchaseContractApi.getById(props.id);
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
    const savedContract = await purchaseContractApi.save(contractDetail.data);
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
    const reviewedContract = await purchaseContractApi.review(contractDetail.data!.id!);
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
    const revokedContract = await purchaseContractApi.revoke(contractDetail.data!.id!);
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
    await purchaseContractApi.delete(contractDetail.data!.id!);
    notifier.messageSuccess('采购合同删除成功');
    emits('deleted');
  } finally {
    contractDetail.finishWriting();
  }
};

loadContract()
</script>

