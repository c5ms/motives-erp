<template>
  <div class="flex space-x-2" v-if="contractDetail.isReady">
    <app-panel title="合同信息" class="flex-1">
      <template #title>
        <span>合同信息</span>
        <span v-if="contractDetail.data!.no" class="ml-2">{{ contractDetail.data!.no }}</span>
        <app-dict-render class="ml-2" :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="contractDetail.data!.status"/>
      </template>
      <template #buttons>
        <el-button-group>
          <el-button type="primary" :icon="Save" @click="handleSaveContract()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">保存</el-button>
          <el-button type="primary" :icon="Edit" @click="contractDetail.startEdit()" v-if="!contractDetail.isEditing && materialPurchaseContractUtils.canEdit(contractDetail.data!)" :loading="contractDetail.isWriting">修改</el-button>
          <el-button type="primary" :icon="Back" @click="contractDetail.cancelEdit()" v-if="contractDetail.isEditing" :loading="contractDetail.isWriting">取消</el-button>
          <el-button type="success" :icon="Check" @click="handleSubmit()" v-if="canSubmitContract" :loading="contractDetail.isWriting">提交</el-button>
          <el-button type="warning" :icon="Back" @click="handleRevoke()" v-if="materialPurchaseContractUtils.canRevoke(contractDetail.data!)" :loading="contractDetail.isWriting">撤销</el-button>
        </el-button-group>
      </template>
      <el-form ref="contractForm" :model="contractDetail.data" label-width="8em" class="pr-4">
        <el-form-item label="公司抬头" prop="companyProfileId">
          <company-profile-select v-if="contractDetail.isEditing" v-model="contractDetail.data.companyProfileId" clearable placeholder="请选择公司抬头" @select="handleCompanyProfileChange"/>
          <span v-else>{{ contractDetail.data.companyProfile?.name || '-' }}</span>
        </el-form-item>
        <el-form-item label="签约地点" prop="signingPlace">
          <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.signingPlace" maxlength="50" clearable/>
          <span v-else>{{ contractDetail.data.signingPlace || '-' }}</span>
        </el-form-item>
        <el-form-item label="自定义合同号" prop="customContractNo">
          <el-input v-if="contractDetail.isEditing" v-model.trim="contractDetail.data.customContractNo" maxlength="50" clearable/>
          <span v-else>{{ contractDetail.data.customContractNo || '-' }}</span>
        </el-form-item>
        <el-form-item label="付款方式" prop="paymentMethod">
          <app-dict-select v-if="contractDetail.isEditing" v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="请选择付款方式" clearable/>
          <app-dict-render v-else :dictionary="bizDictionary.PaymentMethod" :value="contractDetail.data.paymentMethod"/>
        </el-form-item>
        <el-form-item label="含税总金额" prop="totalAmountWithTax">
          <span>{{ contractDetail.data.totalAmountWithTax != null ? utils.formatter.money(contractDetail.data.totalAmountWithTax, {currency: currency}) : '-' }}</span>
        </el-form-item>
        <el-form-item label="不含税总金额" prop="totalAmount">
          <span>{{ contractDetail.data.totalAmount != null ? utils.formatter.money(contractDetail.data.totalAmount, {currency: currency}) : '-' }}</span>
        </el-form-item>
        <el-form-item label="税额" prop="taxAmount">
          <span>{{ contractDetail.data.taxAmount != null ? utils.formatter.money(contractDetail.data.taxAmount, {currency: currency}) : '-' }}</span>
        </el-form-item>
        <el-form-item label="其他费用合计" prop="otherFeeTotal">
          <span>{{ otherFeeTotal != null ? utils.formatter.money(otherFeeTotal, {currency: currency}) : '-' }}</span>
        </el-form-item>
        <el-form-item label="合同状态" prop="status">
          <app-dict-render :dictionary="SysDictionary.MaterialPurchaseContractStatus" :value="contractDetail.data.status"/>
        </el-form-item>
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
    <app-panel title="合同文件" class="flex-2 ">
      <template #buttons>
        <el-button-group>
          <el-button type="primary" :loading="regenerating" @click="handleRegenerateContract" :disabled="!orderId || !canRegenerateContract">生成</el-button>
<!--          <el-button type="primary" @click="handleDownload" :disabled="!hasContract">下载</el-button>-->
          <el-button type="primary" @click="handlePrint" :disabled="!hasContract">打印</el-button>
        </el-button-group>
      </template>
      <div v-if="hasContract">
        <img :src="assets.biz.order_status_completed" class="absolute right-8 w-32 png-red" alt="" >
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

<script setup lang="ts">
import {computed, ref, useTemplateRef, watch} from "vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import {Back, Check, Edit, Save} from "@icon-park/vue-next";
import type {MaterialPurchaseContractDto} from "@/application/model/dto/MaterialPurchaseContractDto";
import type ClauseDto from "@/application/model/dto/ClauseDto";
import Notifier from "@/framework/util/Notifier.ts";
import materialPurchaseOrderApi from "@/application/api/materialPurchaseOrderApi.ts";
import sysFileApi from "@/application/api/sysFileApi.ts";
import {printHtml} from "@/framework/util/UseHtmlPrint.ts";
import ClauseSelect from "@/application/view/component/select/ClauseSelect.vue";
import RichTextEditor from "@/application/view/component/common/RichTextEditor.vue";
import CompanyProfileSelect from "@/application/view/component/select/CompanyProfileSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppHtmlRender from "@/framework/component/AppHtmlRender.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import materialPurchaseContractUtils from "@/application/service/MaterialPurchaseContractService.ts";
import type {FormInstance} from "element-plus";
import type CompanyProfileDto from "@/application/model/dto/CompanyProfileDto.ts";
import utils from "@/framework/util/Utils.ts";
import type {MaterialPurchaseOrderDto} from "@/application/model/dto/MaterialPurchaseOrderDto";
import type ClauseVo from "@/application/model/vo/ClauseVo.ts";
import assets from '@/application/assets/index.ts'
import type {MaterialPurchaseOtherFeeDto} from "@/application/model/dto/MaterialPurchaseOtherFeeDto.ts";

const props = defineProps<{
  contract: MaterialPurchaseContractDto | null;
  orderId: number;
  orderStatus?: string;
  currency?: string;
}>();

const emits = defineEmits(['saved', 'submitted', 'revoked']);

const contractDetail = useDataDetail<MaterialPurchaseContractDto>(props.contract);
const contractForm = useTemplateRef<FormInstance>('contractForm');
const regenerating = ref(false);
const hasContract = computed(() => !!contractDetail.data?.contractFile?.id);
const canSubmitContract = computed(() => {
  if (!contractDetail.data?.id || !props.orderStatus) {
    return false;
  }
  const order: MaterialPurchaseOrderDto = {status: props.orderStatus} as MaterialPurchaseOrderDto;
  return materialPurchaseContractUtils.canSubmit(contractDetail.data, order);
});

const canRegenerateContract = computed(() => {
  return materialPurchaseContractUtils.canRegenerateContract(contractDetail.data!);
});

const contractContent = ref<string>('');
const otherFees = ref<MaterialPurchaseOtherFeeDto[]>([]);
const otherFeeTotal = computed(() => {
  return otherFees.value
    .filter(fee => fee.status === 'EFFECTIVE')
    .reduce((sum, fee) => sum + (fee.otherFee || 0), 0);
});

const loadOtherFees = async () => {
  if (!props.orderId) {
    otherFees.value = [];
    return;
  }
  try {
    otherFees.value = await materialPurchaseOrderApi.listOtherFees(props.orderId);
  } catch (error) {
    console.error('加载其他费用失败:', error);
    otherFees.value = [];
  }
};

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

watch(() => props.orderId, (newOrderId) => {
  if (newOrderId) {
    loadOtherFees();
  }
}, {immediate: true});

watch([hasContract, () => contractDetail.data?.contractFile?.id], () => {
  if (hasContract.value) {
    loadContractContent();
  } else {
    contractContent.value = '';
  }
}, {immediate: true});

const handleCompanyProfileChange = (profile: CompanyProfileDto) => {
  contractDetail.data.companyProfileId = profile.id;
  contractDetail.data.companyProfile = profile;
};

const handleClauseChange = (clause?: ClauseDto) => {
  contractDetail.data.clauseId = clause?.id;
  contractDetail.data.clause = clause as ClauseVo;
  contractDetail.data.clauseContent = clause?.content
};

const handleSaveContract = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('采购单ID不存在');
    return;
  }
  try {
    contractDetail.startWriting();
    const savedContract = await materialPurchaseOrderApi.saveContract(props.orderId, contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('采购合同已保存');
    emits('saved', savedContract);
  } catch (e) {
    if (e !== 'cancel') {
      console.error('保存采购合同失败:', e);
      Notifier.messageError('保存失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('采购单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认提交该采购合同吗？');
    contractDetail.startWriting();
    const submittedContract = await materialPurchaseOrderApi.submitContract(props.orderId);
    contractDetail.merge(submittedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('采购合同提交成功');
    emits('submitted', submittedContract);
    emits('saved', submittedContract);
  } catch (e) {
    if (e !== 'cancel') {
      console.error('提交采购合同失败:', e);
      Notifier.messageError('提交失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('采购单ID不存在');
    return;
  }
  try {
    await Notifier.messageConfirm('确认撤销该采购合同吗？');
    contractDetail.startWriting();
    const revokedContract = await materialPurchaseOrderApi.revokeContract(props.orderId);
    contractDetail.merge(revokedContract);
    contractDetail.endEdit();
    Notifier.messageSuccess('采购合同撤销成功');
    emits('revoked', revokedContract);
    emits('saved', revokedContract);
  } catch (e) {
    if (e !== 'cancel') {
      console.error('撤销采购合同失败:', e);
      Notifier.messageError('撤销失败: ' + (e as Error).message);
    }
  } finally {
    contractDetail.finishWriting();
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

const handleRegenerateContract = async () => {
  if (!props.orderId) {
    Notifier.messageWarning('采购单ID不存在');
    return;
  }
  await Notifier.messageConfirm('确认重新生成采购合同文件吗？');
  try {
    regenerating.value = true;
    const regeneratedContract = await materialPurchaseOrderApi.regenerateContract(props.orderId);
    contractDetail.merge(regeneratedContract);
    Notifier.messageSuccess('采购合同文件已重新生成');
    emits('saved', regeneratedContract);
  } catch (e) {
    console.error('重新生成采购合同文件失败:', e);
    Notifier.messageError('重新生成采购合同文件失败');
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
    const url = sysFileApi.getPreviewUrl(fileId);
    const result = await printHtml({
      src: url,
      title: `物料采购合同 - ${props.contract?.no ?? ''}`,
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

</script>
<style>
/* 原 PNG 为黑色，改成红色 */
.png-red {
  filter: invert(20%) sepia(100%) saturate(7000%) hue-rotate(350deg) brightness(90%) contrast(100%);
}

/* 改成蓝色 */
</style>

