<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="detail.data?.$action?.confirmPayment" :icon="Money" :loading="detail.isWriting" type="primary" @click="handleConfirmPayment">确认付款</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no ?? '付款申请'">
      <template #meta>
        <div class="space-x-1">
          <el-tooltip v-if="payeeContactInfo" placement="top">
            <template #content><pre class="whitespace-pre-wrap">{{ payeeContactInfo }}</pre></template>
            <span class="cursor-pointer">{{ payeeDisplayName }}</span>
          </el-tooltip>
          <span v-else>{{ payeeDisplayName }}</span>
          <span>·</span>
          <app-dict-render :dictionary="SysDictionary.PaymentRequestBiz" :value="detail.data?.biz" text/>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.PaymentRequestStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="总金额">
          {{ utils.formatter.money(detail.data?.totalAmount, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat label="结算单数">
          {{ settlementsCount }}
        </hero-stat>
        <hero-stat v-if="detail.data?.createAt" label="创建时间">
          {{ utils.formatter.date(detail.data?.createAt) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.submittedAt" label="提交时间">
          {{ utils.formatter.date(detail.data?.submittedAt) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.paidAt" label="付款时间">
          {{ utils.formatter.date(detail.data?.paidAt) }}
        </hero-stat>
      </template>
    </hero-header>

    <div class="space-y-1">
      <app-panel :icon="InfoFilled" title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" class="grid grid-cols-4" label-width="7em">
          <el-form-item label="付款方" prop="companyId">
            <app-dict-render v-if="!detail.isEditing" :value="detail.data?.company?.name"/>
            <company-select v-else v-model="detail.data.companyId" disabled/>
          </el-form-item>
          <el-form-item label="收款方" prop="payee">
            <span>{{ payeeDisplayName }}</span>
          </el-form-item>
          <el-form-item label="币种" prop="currency">
            <app-dict-render v-if="!detail.isEditing" :dictionary="BizDictionary.Currency" :value="detail.data?.currency"/>
            <app-dict-select v-else v-model="detail.data.currency" :dictionary="BizDictionary.Currency"/>
          </el-form-item>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-render v-if="!detail.isEditing" :dictionary="BizDictionary.PaymentMethod" :value="detail.data?.paymentMethod"/>
            <app-dict-select v-else v-model="detail.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod"/>
          </el-form-item>
          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data.remark" :rows="2" type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <PaymentRequestSettlements
        :can-edit="!!detail.data?.$action?.edit"
        :payment-request="detail.data!"
        @changed="load"
      />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, useTemplateRef } from "vue";
import { Check, Delete, Edit, Back, RefreshLeft, Money, InfoFilled } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import PaymentRequestSettlements from "./PaymentRequestSettlements.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits(["deleted", "saved"]);

const detail = useDataDetail<PaymentRequestDto>();
const formRef = useTemplateRef<FormInstance>("formRef");

const payeeDisplayName = computed(() => {
  const partner = detail.data?.supplier ?? detail.data?.factory;
  if (!partner) return "-";
  return partner.shortName 
    ? `${partner.shortName} (${partner.code ?? ''})` 
    : partner.name ?? "-";
});

const payeeContactInfo = computed(() => {
  const partner = detail.data?.supplier ?? detail.data?.factory;
  if (!partner) return "";
  const parts: string[] = [];
  if (partner.contactName) parts.push(`联系人: ${partner.contactName}`);
  if (partner.contactPhone) parts.push(`电话: ${partner.contactPhone}`);
  return parts.join("\n");
});

const settlementsCount = computed(() => {
  const material = detail.data?.materialSettlements?.length ?? 0;
  const production = detail.data?.productionSettlements?.length ?? 0;
  return material + production;
});

const load = async () => {
  try {
    detail.startLoading();
    const data = await paymentRequestApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    formRef.value?.clearValidate();
    Notifier.messageSuccess("已保存");
    emits("saved");
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  formRef.value?.clearValidate();
};

const handleSubmit = async () => {
  if (!settlementsCount.value) {
    Notifier.messageWarning("请添加结算单");
    return;
  }
  await Notifier.messageConfirm("确定提交该付款申请吗？");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.submit(props.id);
    detail.merge(saved);
    Notifier.messageSuccess("已提交");
    emits("saved");
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm("确定撤销该付款申请吗？撤销后可重新编辑和提交。");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.revoke(props.id);
    detail.merge(saved);
    Notifier.messageSuccess("已撤销");
    emits("saved");
  } finally {
    detail.finishWriting();
  }
};

const handleConfirmPayment = async () => {
  await Notifier.messageConfirm("确认付款吗？确认后将标记结算单为已付款。");
  try {
    detail.startWriting();
    const saved = await paymentRequestApi.confirmPayment(props.id);
    detail.merge(saved);
    Notifier.messageSuccess("已确认付款");
    emits("saved");
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定删除该付款申请吗？删除后不可恢复。");
  try {
    detail.startWriting();
    await paymentRequestApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};

load();
</script>


