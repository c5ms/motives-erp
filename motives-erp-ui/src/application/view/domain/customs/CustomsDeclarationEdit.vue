<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">

    <hero-header :title="detail.data?.no ?? '报关受理'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data.goodType) }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryTradeMode.findLabel(detail.data.tradeMode) }}</span>
          <span>·</span>
          <span>{{ detail.data?.customer?.shortName }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态"> {{ SysDictionary.CustomsDeclarationStatus.findLabel(detail.data.status) }}</hero-stat>
        <hero-stat label="总毛重">{{ detail.data?.totalGrossWeight ?? 0 }}</hero-stat>
        <hero-stat label="总净重">{{ detail.data?.totalNetWeight ?? 0 }}</hero-stat>
        <hero-stat label="总纸箱">{{ detail.data?.totalCarton ?? 0 }}</hero-stat>
        <hero-stat label="总体积">{{ detail.data?.totalVolume ?? 0 }}</hero-stat>
        <hero-stat label="总价值">{{ utils.formatter.money(detail.data?.totalValue, {currency: 'USD'}) || '0' }}</hero-stat>
        <hero-stat label="总集装箱数">{{ detail.data?.totalContainerQuantity ?? 0 }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="detail.data?.status !== 'DRAFT'" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit()">提交</el-button>
        <el-button :disabled="detail.data?.status !== 'DRAFT'" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="报关受理基本信息">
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
          <el-form-item label="报关模式" prop="tradeMode">
            <app-dict-select v-model="detail.data!.tradeMode" :dictionary="SysDictionary.DeliveryTradeMode" clearable placeholder="请选择"/>
          </el-form-item>
          <el-form-item label="起运港" prop="portOfLoading">
            <el-input v-if="detail.isEditing" v-model.trim="detail.data!.portOfLoading" clearable />
            <span v-else>{{ detail.data?.portOfLoading ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="目的港" prop="portOfDestination">
            <el-input v-if="detail.isEditing" v-model.trim="detail.data!.portOfDestination" clearable />
            <span v-else>{{ detail.data?.portOfDestination ?? '-' }}</span>
          </el-form-item>

          <el-form-item class="col-span-4" label="备注" prop="remark">
            <el-input v-model="detail.data!.remark" :rows="2" clearable maxlength="1000" type="textarea"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <customs-declaration-requests :declaration="detail.data!" @requests-changed="loadDetail"/>
      <customs-declaration-shipments :declaration="detail.data" @saved="loadDetail"/>
      <customs-declaration-documents :declaration-id="detail.data?.id" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, useTemplateRef} from "vue";
import {Back, Check, Delete, Document, Edit} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import {get} from "@vueuse/core";
import HeroStat from "@/application/view/common/HeroStat.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import type {CustomsDeclarationDto} from "@/application/model/dto/CustomsDeclarationDto"
import customsDeclarationApi from "@/application/api/customsDeclarationApi.ts";
import Notifier from "@/framework/util/Notifier.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import CustomsDeclarationRequests from "@/application/view/domain/customs/CustomsDeclarationRequests.vue";
import CustomsDeclarationShipments from "@/application/view/domain/customs/CustomsDeclarationShipments.vue";
import CustomsDeclarationDocuments from "@/application/view/domain/customs/CustomsDeclarationDocuments.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import utils from "@/framework/util/Utils.ts";
import AppPage from "@/framework/layout/AppPage.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";

const props = defineProps<{ id: number }>();
const emits = defineEmits<{ (e: "deleted"): void }>();

const detail = useDataDetail<CustomsDeclarationDto>();
const form = useTemplateRef<FormInstance>("form");
const formDisabled = computed(() => !detail.isEditing);

const loadDetail = async () => {
    detail.startLoading();
    try {
        const data = await customsDeclarationApi.getById(props.id);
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
    const saved = await customsDeclarationApi.save(detail.data!);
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
  await Notifier.messageConfirm("提交后报关受理将生效，确定提交吗？");
  try {
    detail.startWriting();
    await customsDeclarationApi.submit(props.id);
    Notifier.messageSuccess("已提交");
    await loadDetail();
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm("确定要删除该报关受理吗？");
  try {
    detail.startWriting();
    await customsDeclarationApi.delete(props.id);
    Notifier.messageSuccess("已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};

loadDetail();
</script>
