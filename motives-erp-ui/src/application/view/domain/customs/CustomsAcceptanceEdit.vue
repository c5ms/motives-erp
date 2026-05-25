<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">

    <hero-header :title="detail.data?.no ?? '关务受理'">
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
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.CustomsAcceptanceStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="总价值" class="text-green-600 font-semibold">{{ utils.formatter.money(detail.data?.totalValue, {currency: 'USD'}) || '$0' }}</hero-stat>
        <hero-stat label="总集装箱数">{{ detail.data?.totalContainerQuantity ?? 0 }}</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }}</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }}</hero-stat>
        <hero-stat label="总纸箱">{{ detail.data?.totalCarton ?? 0 }}</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="detail.data?.status !== 'DRAFT'" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button v-if="detail.data?.status === 'EFFECTIVE'" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button :disabled="detail.data?.status !== 'DRAFT'" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="关务受理基本信息">
        <template #buttons>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave()">保存</el-button>
          <el-button v-if="!detail.isEditing && detail.data?.status === 'DRAFT'" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit()">取消</el-button>
        </template>

        <el-form ref="form" :disabled="formDisabled" :model="detail.data" class="pr-24 grid grid-cols-4" label-width="7em">
          <el-form-item label="发票号汇总" prop="invoiceNos">
            {{ detail.data?.invoiceNos?.join('/') }}
          </el-form-item>
          <el-form-item label="买方" prop="buyerId">
            <company-select v-if="detail.isEditing" v-model="detail.data!.buyerId" />
            <span v-else>{{ detail.data?.buyer?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="卖方" prop="sellerId">
            <company-select v-if="detail.isEditing" v-model="detail.data!.sellerId" />
            <span v-else>{{ detail.data?.seller?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="货物类型" prop="goodType">
            <app-dict-select v-model="detail.data!.goodType" :dictionary="SysDictionary.DeliveryType" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="报关模式" prop="customsType">
            <app-dict-select v-model="detail.data!.customsType" :dictionary="SysDictionary.CustomsType" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="起运港" prop="portOfLoading">
            <app-dict-select v-if="detail.isEditing" v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable />
            <app-dict-render v-else :dictionary="BizDictionary.Port" :value="detail.data?.portOfLoading" />
          </el-form-item>
          <el-form-item label="目的港" prop="portOfDestination">
            <app-dict-select v-if="detail.isEditing" v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable />
            <app-dict-render v-else :dictionary="BizDictionary.Port" :value="detail.data?.portOfDestination" />
          </el-form-item>

          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" clearable maxlength="1000" type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <customs-acceptance-requests :acceptance="detail.data!" @requests-changed="loadDetail"/>
      <customs-acceptance-shipments :acceptance="detail.data" @saved="loadDetail"/>
      <customs-acceptance-material-elements v-if="detail.data?.goodType === 'MATERIAL'" :acceptance="detail.data" @saved="loadDetail"/>
      <customs-acceptance-documents :acceptance-id="detail.data?.id" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import {Back, Check, Delete, Document, Edit, RefreshLeft} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import HeroStat from "@/application/view/common/HeroStat.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type {CustomsAcceptanceDto} from "@/application/model/dto/CustomsAcceptanceDto"
import customsAcceptanceApi from "@/application/api/customsAcceptanceApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import CustomsAcceptanceRequests from "@/application/view/domain/customs/CustomsAcceptanceRequests.vue";
import CustomsAcceptanceShipments from "@/application/view/domain/customs/CustomsAcceptanceShipments.vue";
import CustomsAcceptanceMaterialElements from "@/application/view/domain/customs/CustomsAcceptanceMaterialElements.vue";
import CustomsAcceptanceDocuments from "@/application/view/domain/customs/CustomsAcceptanceDocuments.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import utils from "@/framework/util/Utils.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void }>();

const detail = useDataDetail<CustomsAcceptanceDto>();
const form = useTemplateRef<FormInstance>("form");
const formDisabled = computed(() => !detail.isEditing);

const loadDetail = async () => {
    detail.startLoading();
    try {
        const data = await customsAcceptanceApi.getById(props.id);
        detail.load(data);
    } finally {
        detail.finishLoading();
    }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(form)?.clearValidate();
};

const handleSave = async () => {
  try {
    await get(form)?.validate();
    detail.startWriting();
    const saved = await customsAcceptanceApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    get(form)?.clearValidate();
    Notifier.messageSuccess("已保存");
    await loadDetail();
  } catch (e) {
    if (e !== "cancel") Notifier.messageError((e as Error)?.message ?? "保存失败");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm("提交后关务受理将生效，确定提交吗？");
  try {
    detail.startWriting();
    await customsAcceptanceApi.submit(props.id);
    Notifier.messageSuccess("已提交");
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定要删除该关务受理吗？");
  try {
    detail.startWriting();
    await customsAcceptanceApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm("确认撤销该关务受理？撤销后可重新编辑和提交。");
  try {
    detail.startWriting();
    const saved = await customsAcceptanceApi.revoke(props.id);
    detail.merge(saved);
    Notifier.messageSuccess("已撤销");
  } finally {
    detail.finishWriting();
  }
};

loadDetail();
</script>
