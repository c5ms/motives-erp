<template>
  <app-page :is-loading="orderDetail.isLoading" :is-ready="orderDetail.isReady">
    <hero-header :title="orderDetail.data!.no ?? '采购单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ orderDetail.data!.supplier?.shortName }}</span>
          <span>·</span>
          <span>{{ SysDictionary.MaterialCategory.findLabel(orderDetail.data!.materialCategory) }}</span>
          <span>·</span>
          <span>{{ bizDictionary.Currency.findLabel(orderDetail.data!.currency ?? '') }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="服务客户">{{ orderDetail.data!.customer?.shortName }}</hero-stat>
        <hero-stat label="客户指定">{{ orderDetail.data!.isCustomerSpecified ? '客户指定' : '否' }}</hero-stat>
        <hero-stat label="采购原因">{{ SysDictionary.PurchasePurpose.findLabel(orderDetail.data!.purpose ?? '') ?? '-' }}</hero-stat>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.PurchaseOrderStatus" :value="orderDetail.data!.status" />
        </hero-stat>
        <hero-stat label="含税总额">{{ utils.formatter.money(orderDetail.data!.totalAmountWithTax, {currency: orderDetail.data!.currency}) || '-' }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="orderDetail.data!.$action?.review" :icon="CircleCheck" :loading="orderDetail.isWriting" type="warning" @click="handleReview">提交</el-button>
        <el-button v-if="orderDetail.data!.$action?.revoke" :icon="Close" :loading="orderDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="orderDetail.data!.$action?.delete" :icon="Delete" :loading="orderDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="基本信息">
        <template #buttons>
          <el-button v-if="orderDetail.isEditing" :icon="Check" :loading="orderDetail.isWriting" type="success" @click="handleSaveContract">保存</el-button>
          <el-button v-if="!orderDetail.isEditing && orderDetail.data!.$action?.edit" :icon="Edit" :loading="orderDetail.isWriting" type="primary" @click="orderDetail.startEdit()">修改</el-button>
          <el-button v-if="orderDetail.isEditing" :icon="Back" :loading="orderDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-form ref="contractForm" :disabled="formDisabled" :model="orderDetail.data" class="pr-6 pt-3 grid grid-cols-6" label-width="7em">
          <el-form-item label="往来帐户" prop="companyId">
            <company-select v-model="orderDetail.data.companyId" clearable placeholder="请选择往来帐户" @change="handleCompanyChange" />
          </el-form-item>
          <el-form-item label="签约地点" prop="signingPlace">
            <el-input v-model.trim="orderDetail.data.signingPlace" clearable maxlength="50" />
          </el-form-item>
          <el-form-item :rules="signingDateRules" label="签订日期" prop="signingDate">
            <el-date-picker v-model="orderDetail.data.signingDate" clearable placeholder="请选择签订日期" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="税率" prop="taxRate">
            <el-input v-model="orderDetail.data.taxRate" :controls="false" :max="100" :min="0" :precision="2" type="number">
              <template #suffix>%</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '合同账期必填' }]" label="合同账期" prop="paymentTerm">
            <el-input v-model.trim="orderDetail.data.paymentTerm" clearable maxlength="50" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '价格条款必填' }]" label="价格条款" prop="incoterms">
            <app-dict-select v-model="orderDetail.data.incoterms" :dictionary="SysDictionary.Incoterms" clearable placeholder="请选择价格条款" />
          </el-form-item>
          <el-form-item label="对色光源" prop="lightSource">
            <el-input v-model.trim="orderDetail.data.lightSource" clearable maxlength="50" />
          </el-form-item>
          <el-form-item label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="orderDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择付款方式" />
          </el-form-item>
          <el-form-item v-if="supplierRequiresAdvancePayment" label="预付比例" prop="advancePaymentRatio">
            <el-input v-model="orderDetail.data.advancePaymentRatio" :disabled="formDisabled" placeholder="无">
              <template #suffix>%</template>
            </el-input>
          </el-form-item>
        </el-form>
      </app-panel>
      <el-tabs type="border-card">
        <el-tab-pane label="采购明细">
          <purchase-order-items v-if="orderDetail.data" :purchase-order="orderDetail.data" @saved="loadContract" />
        </el-tab-pane>
        <el-tab-pane label="采购汇总">
          <purchase-order-entries v-if="orderDetail.data" :purchase-order="orderDetail.data" />
        </el-tab-pane>
        <el-tab-pane label="附加费用">
          <purchase-order-fees v-if="orderDetail.data" :purchaseOrder="orderDetail.data" @saved="loadContract" />
        </el-tab-pane>
      </el-tabs>
      <purchase-order-file v-if="orderDetail.data" :purchaseOrder="orderDetail.data" @saved="loadContract" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, useTemplateRef } from 'vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import type { PurchaseOrderDto } from '@/application/model/dto/PurchaseOrderDto.ts';
import purchaseOrderApi from '@/application/api/purchaseOrderApi.ts';
import notifier from '@/framework/util/Notifier.ts';
import { Back, Check, CircleCheck, Close, Delete, Document, Edit } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import PurchaseOrderStatus from '@/application/model/enums/PurchaseOrderStatus.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import utils from '@/framework/util/Utils.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import PurchaseOrderItems from '@/application/view/domain/material/PurchaseOrderSchedules.vue';
import PurchaseOrderFile from '@/application/view/domain/material/PurchaseOrderFile.vue';
import PurchaseOrderEntries from '@/application/view/domain/material/PurchaseOrderEntries.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import PurchaseOrderFees from './PurchaseOrderFees.vue';

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits(['saved', 'deleted', 'revoked']);

const orderDetail = useDataDetail<PurchaseOrderDto>();
const contractForm = useTemplateRef<FormInstance>('contractForm');
const formDisabled = computed(() => !orderDetail.isEditing);
const signingDateRules = computed(() => [{ required: true, message: '签订日期必填' }]);
const supplierRequiresAdvancePayment = computed(() => {
  return orderDetail.data?.supplier?.requiresAdvancePayment || false;
});

const loadContract = async () => {
  try {
    orderDetail.startLoading();
    const contract = await purchaseOrderApi.getById(props.id);
    orderDetail.load(contract);
    if (contract.status === PurchaseOrderStatus.REVIEWING.name && orderDetail.isEditing) {
      orderDetail.endEdit();
    }
  } finally {
    orderDetail.finishLoading();
  }
};

const handleCompanyChange = (profile: CompanyDto) => {
  orderDetail.data.companyId = profile.id;
  orderDetail.data.company = profile;
};

const handleCancelEdit = () => {
  orderDetail.cancelEdit();
  get(contractForm)?.clearValidate();
};

const handleSaveContract = async () => {
  try {
    await get(contractForm)?.validate();
    orderDetail.startWriting();
    const savedContract = await purchaseOrderApi.save(orderDetail.data);
    orderDetail.merge(savedContract);
    orderDetail.endEdit();
    get(contractForm)?.clearValidate();
    notifier.messageSuccess('采购单信息已保存');
    emits('saved');
  } finally {
    orderDetail.finishWriting();
  }
};

const handleReview = async () => {
  try {
    await notifier.messageConfirm('确认提交该采购单吗？');
    orderDetail.startWriting();
    const reviewedContract = await purchaseOrderApi.review(orderDetail.data!.id!);
    orderDetail.merge(reviewedContract);
    orderDetail.endEdit();
    notifier.messageSuccess('采购单已提交');
    emits('saved', reviewedContract);
    await loadContract();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该采购单吗？');
    orderDetail.startWriting();
    const revokedContract = await purchaseOrderApi.revoke(orderDetail.data!.id!);
    orderDetail.merge(revokedContract);
    orderDetail.endEdit();
    notifier.messageSuccess('采购单撤销成功');
    emits('revoked', revokedContract);
    emits('saved', revokedContract);
    await loadContract();
  } finally {
    orderDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该采购单吗？');
    orderDetail.startWriting();
    await purchaseOrderApi.delete(orderDetail.data!.id!);
    notifier.messageSuccess('采购单删除成功');
    emits('deleted');
  } finally {
    orderDetail.finishWriting();
  }
};

loadContract();
</script>
