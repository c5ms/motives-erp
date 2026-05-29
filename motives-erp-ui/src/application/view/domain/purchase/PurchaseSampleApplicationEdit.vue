<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="detail.data?.$action?.purchaseConfirm" :icon="CircleCheck" :loading="detail.isWriting" type="primary" @click="handlePurchaseConfirm">采购确认</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="RefreshLeft" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤回</el-button>
        <el-button v-if="detail.data?.$action?.approve" :icon="Stamp" :loading="detail.isWriting" type="primary" @click="handleApprove">审批通过</el-button>
        <el-button v-if="detail.data?.$action?.reject" :icon="Close" :loading="detail.isWriting" type="danger" @click="handleReject">审批拒绝</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <hero-header :title="detail.data?.no ?? '调放样申请'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.customer?.shortName ?? detail.data?.customerShortName ?? '-' }}</span>
          <span v-if="detail.data?.supplier?.shortName">·</span>
          <span v-if="detail.data?.supplier?.shortName">{{ detail.data?.supplier?.shortName }}</span>
          <span>·</span>
          <span>{{ detail.data?.sampleCategory ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.PurchaseSampleApplicationStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="申请总金额">
          {{ utils.formatter.money(detail.data?.totalAmount ?? 0, { currency: detail.data?.currency }) }}
        </hero-stat>
        <hero-stat label="申请数量">
          {{ detail.data?.totalQuantity ?? 0 }}
        </hero-stat>
        <hero-stat label="采购担当">
          {{ detail.data?.purchaseManager ?? '-' }}
        </hero-stat>
        <hero-stat v-if="detail.data?.expectedDeliveryDate" label="期望交期">
          {{ utils.formatter.date(detail.data?.expectedDeliveryDate) }}
        </hero-stat>
        <hero-stat v-if="detail.data?.creator" label="创建人">
          {{ detail.data?.creator }}
        </hero-stat>
        <hero-stat v-if="detail.data?.createAt" label="创建时间">
          {{ utils.formatter.date(detail.data?.createAt) }}
        </hero-stat>
        <hero-stat label="付款状态">
          <el-tag v-if="detail.data?.status === 'PAID'" type="success" size="small">已付款</el-tag>
          <el-tag v-else type="info" size="small">未付款</el-tag>
        </hero-stat>
        <hero-stat v-if="detail.data?.paymentRequestId" label="付款单号">
          <router-link :to="{ path: '/PaymentRequestMgr', query: { id: detail.data?.paymentRequestId } }" class="text-blue-600 hover:underline">{{ detail.data?.paymentRequestNo }}</router-link>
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
          <el-form-item label="申请单号" prop="no">
            <span>{{ detail.data?.no ?? '-' }}</span>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择样品类别' }]" label="样品类别" prop="sampleCategory">
            <app-dict-select v-if="detail.isEditing" v-model="detail.data.sampleCategory" :dictionary="SysDictionary.SampleCategory" placeholder="请选择样品类别" />
            <app-dict-render v-else :dictionary="SysDictionary.SampleCategory" :value="detail.data?.sampleCategory" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择申请类别' }]" label="申请类别" prop="applicationCategory">
            <app-dict-select v-if="detail.isEditing" v-model="detail.data.applicationCategory" :dictionary="SysDictionary.ApplicationCategory" placeholder="请选择申请类别" />
            <app-dict-render v-else :dictionary="SysDictionary.ApplicationCategory" :value="detail.data?.applicationCategory" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择采购担当' }]" label="采购担当" prop="purchaseManagerId">
            <ding-user-select-v2 v-if="detail.isEditing" v-model="detail.data.purchaseManagerId" placeholder="请选择采购担当" @select="handleUserSelect" />
            <span v-else>{{ detail.data?.purchaseManager ?? '-' }}</span>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择客户' }]" label="客户" prop="customerId">
            <customer-select-v2 v-if="detail.isEditing" v-model="detail.data.customerId" placeholder="请选择客户" />
            <span v-else>{{ detail.data?.customer?.shortName ?? detail.data?.customerShortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择是否客户指定' }]" label="客户指定" prop="customerDesignated">
            <el-radio-group v-if="detail.isEditing" v-model="detail.data.customerDesignated">
              <el-radio :value="true">是</el-radio>
              <el-radio :value="false">否</el-radio>
            </el-radio-group>
            <span v-else>{{ detail.data?.customerDesignated ? '是' : '否' }}</span>
          </el-form-item>
          <el-form-item label="供应商" prop="supplierId">
            <supplier-select-v2 v-if="detail.isEditing" v-model="detail.data.supplierId" placeholder="请选择供应商" />
            <span v-else>{{ detail.data?.supplier?.shortName ?? '-' }}</span>
          </el-form-item>
          <el-form-item label="申请部门">
            <span>{{ detail.data?.department ?? '-' }}</span>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择币种' }]" label="币种" prop="currency">
            <app-dict-render v-if="!detail.isEditing" :dictionary="BizDictionary.Currency" :value="detail.data?.currency" />
            <app-dict-select v-else v-model="detail.data.currency" :dictionary="BizDictionary.Currency" />
          </el-form-item>
          <el-form-item label="期望交期" prop="expectedDeliveryDate">
            <el-date-picker v-if="detail.isEditing" v-model="detail.data.expectedDeliveryDate" placeholder="请选择期望交期" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            <span v-else>{{ detail.data?.expectedDeliveryDate ?? '-' }}</span>
          </el-form-item>
          <el-form-item class="col-span-4" label="业务备注" prop="bizRemark">
            <el-input v-model="detail.data.bizRemark" :rows="2" type="textarea" />
          </el-form-item>
          <el-form-item class="col-span-4" label="采购担当备注" prop="purchaseRemark">
            <el-input v-model="detail.data.purchaseRemark" :rows="2" type="textarea" />
          </el-form-item>
        </el-form>
      </app-panel>

      <purchase-sample-details v-if="detail.data" :application="detail.data" @saved="load" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { ref, useTemplateRef } from "vue";
import { Check, Delete, Edit, Back, RefreshLeft, InfoFilled, Stamp, Close, CircleCheck } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import DingUserSelectV2 from "@/application/view/support/select/DingUserSelectV2.vue";
import PurchaseSampleDetails from "@/application/view/domain/purchase/PurchaseSampleDetails.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import purchaseSampleApplicationApi from "@/application/api/purchaseSampleApplicationApi";
import type { PurchaseSampleApplicationDto } from "@/application/model/dto/PurchaseSampleApplicationDto";
import type { DingUserDto } from "@/application/model/dto/DingUserDto";

const props = defineProps<{ id: number }>();
const emits = defineEmits(['deleted', 'saved']);

const detail = useDataDetail<PurchaseSampleApplicationDto>();
const formRef = useTemplateRef<FormInstance>('formRef');

const load = async () => {
  try {
    detail.startLoading();
    const data = await purchaseSampleApplicationApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    formRef.value?.clearValidate();
    Notifier.messageSuccess('已保存');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  formRef.value?.clearValidate();
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交该申请吗？');
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.submit(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已提交');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤回该申请吗？撤回后可重新编辑和提交。');
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.revoke(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已撤回');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handlePurchaseConfirm = async () => {
  await Notifier.messageConfirm('确定采购确认吗？确认后将进入审批环节。');
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.purchaseConfirm(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已采购确认');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleApprove = async () => {
  await Notifier.messageConfirm('确定审批通过吗？');
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.approve(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已审批通过');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleReject = async () => {
  await Notifier.messageConfirm('确定审批拒绝吗？');
  try {
    detail.startWriting();
    const saved = await purchaseSampleApplicationApi.reject(props.id);
    detail.merge(saved);
    Notifier.messageSuccess('已拒绝');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除该申请吗？删除后不可恢复。');
  try {
    detail.startWriting();
    await purchaseSampleApplicationApi.delete(props.id);
    Notifier.messageSuccess('已删除');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

const handleUserSelect = (user: DingUserDto | null) => {
  if (user && detail.data) {
    detail.data.purchaseManager = user.name;
  }
};

load();
</script>
