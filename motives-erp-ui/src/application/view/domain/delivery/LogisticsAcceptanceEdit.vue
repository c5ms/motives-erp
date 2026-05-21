<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">

    <hero-header :title="detail.data?.no ?? '订舱'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data.goodType) }}</span>
          <span>·</span>
          <span>{{ SysDictionary.CustomsType.findLabel(detail.data.customsType) }}</span>
          <span>·</span>
          <span>{{ detail.data?.customer?.shortName }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态"> {{ SysDictionary.LogisticsAcceptanceStatus.findLabel(detail.data.status) }}</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }}</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }}</hero-stat>
        <hero-stat label="总纸箱">{{ detail.data?.totalCarton ?? 0 }}</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }}</hero-stat>
        <hero-stat label="总价值">{{ utils.formatter.money(detail.data?.adjustedTotalValue ?? detail.data?.totalValue, {currency: 'USD'}) || '0' }}</hero-stat>
        <hero-stat label="总集装箱数">{{ detail.data?.totalContainerQuantity ?? 0 }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!LogisticsAcceptanceService.canSubmit(detail.data!)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="!LogisticsAcceptanceService.canRevoke(detail.data!)" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button :disabled="!LogisticsAcceptanceService.canDelete(detail.data!)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="订舱基本信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && LogisticsAcceptanceService.canEdit(detail.data!)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
        </template>

        <el-form ref="bookingForm" :disabled="formDisabled" :model="detail.data" class="pr-24 grid grid-cols-4" label-width="7em">
          <el-form-item label="发票号汇总" prop="invoiceNos">
            {{ detail.data?.invoiceNos?.join('/') }}
          </el-form-item>
          <el-form-item label="买方" prop="buyerId">
            <company-select v-if="detail.isEditing" v-model="detail.data!.buyerId" :disabled="buyerDisabled" />
            <span v-else>{{ detail.data?.buyer?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="卖方" prop="sellerId">
            <company-select v-if="detail.isEditing" v-model="detail.data!.sellerId" :disabled="sellerDisabled" />
            <span v-else>{{ detail.data?.seller?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="货物类型" prop="goodType">
            <app-dict-select v-model="detail.data!.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="报关模式" prop="customsType">
            <app-dict-select v-model="detail.data!.customsType" :dictionary="SysDictionary.CustomsType" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="费用分摊方式" prop="feeAllocationMethod">
            <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable placeholder="请选择"/>
          </el-form-item>

          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" clearable maxlength="1000" type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <logistics-acceptance-requests :booking="detail.data!" @requests-changed="loadDetail"/>
      <logistics-acceptance-shipments ref="shipmentsRef" :booking="detail.data"/>
      <logistics-acceptance-fees :booking="detail.data" @fees-changed="handleFeesChanged"/>
      <logistics-acceptance-documents :booking-id="detail.data?.id"/>
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import {Back, Check, Close, Delete, Document, Edit} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import HeroStat from "@/application/view/common/HeroStat.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type {LogisticsAcceptanceDto} from "@/application/model/dto/LogisticsAcceptanceDto"
import logisticsAcceptanceApi from "@/application/api/logisticsAcceptanceApi.ts";
import LogisticsAcceptanceService from "@/application/service/LogisticsAcceptanceService.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import LogisticsAcceptanceRequests from "@/application/view/domain/delivery/LogisticsAcceptanceRequests.vue";
import LogisticsAcceptanceShipments from "@/application/view/domain/delivery/LogisticsAcceptanceShipments.vue";
import LogisticsAcceptanceFees from "@/application/view/domain/delivery/LogisticsAcceptanceFees.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import utils from "@/framework/util/Utils.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void }>();

const detail = useDataDetail<LogisticsAcceptanceDto>();
const bookingForm = useTemplateRef<FormInstance>("bookingForm");
const shipmentsRef = useTemplateRef<InstanceType<typeof LogisticsAcceptanceShipments>>("shipmentsRef");
const formDisabled = computed(() => !detail.isEditing);
const isMaterialExport = computed(() => detail.data?.goodType === 'MATERIAL' && (detail.data?.customsType === 'EXPORT' || !detail.data?.customsType));
const buyerLocked = computed(() => isMaterialExport.value && !!detail.data?.buyerId);
const sellerLocked = computed(() => isMaterialExport.value && !!detail.data?.sellerId);
const buyerDisabled = computed(() => formDisabled.value || buyerLocked.value);
const sellerDisabled = computed(() => formDisabled.value || sellerLocked.value);

const loadDetail = async () => {
    detail.startLoading();
    try {
        const data = await logisticsAcceptanceApi.getById(props.id);
        detail.load(data);
    } finally {
        detail.finishLoading();
    }
};

const handleFeesChanged = async (updated?: LogisticsAcceptanceDto) => {
    if (updated) {
        detail.merge(updated);
    } else {
        await loadDetail();
    }
    shipmentsRef.value?.loadShipments();
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(bookingForm)?.clearValidate();
};

const handleSave = async () => {
  try {
    await get(bookingForm)?.validate();
    detail.startWriting();
    const saved = await logisticsAcceptanceApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(bookingForm)?.clearValidate();
    Notifier.messageSuccess("已保存");
    await loadDetail();
  } catch (e) {
    if (e !== "cancel") Notifier.messageError((e as Error)?.message ?? "保存失败");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm("提交后订舱将生效，确定提交吗？");
  try {
    detail.startWriting();
    await logisticsAcceptanceApi.submit(props.id);
    Notifier.messageSuccess("已提交");
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm("确定要撤销该物流受理吗？");
  try {
    detail.startWriting();
    await logisticsAcceptanceApi.revoke(props.id);
    Notifier.messageSuccess("已撤销");
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定要删除该物流受理吗？");
  try {
    detail.startWriting();
    await logisticsAcceptanceApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};


loadDetail();
</script>
