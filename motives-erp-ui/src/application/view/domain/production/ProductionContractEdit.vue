<template>
  <app-page :is-loading="contractDetail.isLoading" :is-ready="contractDetail.isReady">
    <!--  顶部放单据头信息，左边是核心编号和关联方信息  -->
    <hero-header :title="contractDetail.data!.no ?? '加工合同'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ contractDetail.data!.productionFactory?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ contractDetail.data!.customer?.shortName ?? '-' }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ProductionContractStatus" :value="contractDetail.data!.status" text />
        </hero-stat>
        <hero-stat label="客户">{{ contractDetail.data!.customer?.shortName ?? '-' }}</hero-stat>
        <hero-stat label="总加工数量">{{ contractDetail.data!.totalQuantity != null ? utils.formatter.number(contractDetail.data!.totalQuantity) : '-' }}</hero-stat>
        <hero-stat label="总金额">{{ formatTotalAmount(contractDetail.data!) }}</hero-stat>
        <hero-stat label="币种">{{ bizDictionary.Currency.findLabel(contractDetail.data!.paymentCurrency ?? '') ?? '-' }}</hero-stat>
      </template>
    </hero-header>

    <!--   页面顶部按钮组用来控制单据的生命周期，比如提交，删除，撤销   -->
    <template #buttons>
      <el-button-group>
        <el-button v-if="contractDetail.data!.$action?.submit" :icon="Check" :loading="contractDetail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="contractDetail.data!.$action?.revoke" :icon="Close" :loading="contractDetail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button v-if="contractDetail.data!.$action?.delete" :icon="Delete" :loading="contractDetail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel title="基本信息" :icon="Document">
        <!--   对基本信息控制按钮     -->
        <template #buttons>
          <el-button v-if="contractDetail.isEditing" :icon="Check" :loading="contractDetail.isWriting" type="success" @click="handleSaveContract">保存</el-button>
          <el-button v-if="!contractDetail.isEditing && contractDetail.data!.$action?.edit" :icon="Edit" :loading="contractDetail.isWriting" type="primary" @click="contractDetail.startEdit()">修改</el-button>
          <el-button v-if="contractDetail.isEditing" :icon="Back" :loading="contractDetail.isWriting" type="primary" @click="handleCancelEdit">取消</el-button>
        </template>
        <el-form ref="contractForm" :model="contractDetail.data" :disabled="formDisabled" class="pr-6 pt-3 grid grid-cols-4" label-width="7em">
          <el-form-item :rules="[{ required: true, message: '往来帐户必填' }]" label="往来帐户" prop="companyId">
            <company-select v-model="contractDetail.data.companyId" clearable placeholder="请选择往来帐户" @change="handleCompanyChange" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '签约地点必填' }]" label="签约地点" prop="signingPlace">
            <el-input v-model.trim="contractDetail.data.signingPlace" clearable maxlength="50" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '签订日期必填' }]" label="签订日期" prop="signingDate">
            <el-date-picker v-model="contractDetail.data.signingDate" format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '税率必填' }]" label="税率" prop="taxRate">
            <el-input v-model="contractDetail.data.taxRate" :controls="false" :max="100" :min="0" :precision="2" type="number" align="left">
              <template #suffix>%</template>
            </el-input>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '付款方式必填' }]" label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="contractDetail.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择付款方式" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '收款工厂必填' }]" label="收款工厂" prop="paymentFactoryId">
            <factory-select-v2 v-model="contractDetail.data.paymentFactoryId" clearable placeholder="请选择收款工厂" @change="handlePaymentFactoryChange" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '生产工厂必填' }]" label="生产工厂" prop="productionFactoryId">
            <factory-select-v2 v-model="contractDetail.data.productionFactoryId" clearable placeholder="请选择生产工厂" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '付款币种必填' }]" label="付款币种" prop="paymentCurrency">
            <app-dict-select v-model="contractDetail.data.paymentCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择付款币种" />
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '付款账期必填' }]" label="付款账期" prop="paymentTerm">
            <el-input v-model.trim="contractDetail.data.paymentTerm" clearable maxlength="100" />
          </el-form-item>
        </el-form>
      </app-panel>

      <production-contract-schedules v-if="contractDetail.data" :contract="contractDetail.data" :contract-id="contractDetail.data.id" :contract-status="contractDetail.data.status" :items="scheduleItems" :payment-currency="contractDetail.data.paymentCurrency" @saved="handleItemsSaved" />
      <production-contract-file v-if="contractDetail.data" :contract="contractDetail.data" @saved="loadContract" />
    </div>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef, watch } from 'vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import type { ProductionContractDto } from '@/application/model/dto/ProductionContractDto';
import productionContractApi from '@/application/api/productionContractApi.ts';
import notifier from '@/framework/util/Notifier.ts';
import { Back, Check, Close, Delete, Document, Edit } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';
import type { FormInstance } from 'element-plus';
import { get } from '@vueuse/core';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import utils from '@/framework/util/Utils.ts';
import type { CompanyDto } from '@/application/model/dto/CompanyDto';
import type { FactoryDto } from '@/application/model/dto/FactoryDto';
import ProductionContractSchedules from '@/application/view/domain/production/ProductionContractSchedules.vue';
import ProductionContractFile from '@/application/view/domain/production/ProductionContractFile.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import { useLoading } from '@/framework/util/UseLoading.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';

const props = defineProps<{ id: number }>();
const emits = defineEmits(['saved', 'deleted', 'submitted', 'revoked']);

const contractDetail = useDataDetail<ProductionContractDto>();
const contractForm = useTemplateRef<FormInstance>('contractForm');
const formDisabled = computed(() => !contractDetail.isEditing);
const loading = useLoading();

const scheduleItems = ref<ProductionScheduleDto[]>([]);

const formatTotalAmount = (d: ProductionContractDto) => {
  const amount = d.totalAmountWithTax ?? d.totalAmount;
  return amount != null ? utils.formatter.money(amount, { currency: d.paymentCurrency }) : '-';
};

const loadContract = async () => {
  try {
    contractDetail.startLoading();
    const contract = await productionContractApi.getById(props.id);
    contractDetail.load(contract);
    await loadSchedules();
  } finally {
    contractDetail.finishLoading();
  }
};

const loadSchedules = async () => {
  try {
    loading.startLoading();
    const schedules = await productionContractApi.listSchedules(props.id);
    scheduleItems.value = schedules || [];
  } finally {
    loading.finishLoading();
  }
};

watch(
  () => contractDetail.data?.version,
  () => {
    if (contractDetail.data?.id) {
      loadSchedules();
    }
  },
);

const handleCompanyChange = (profile: CompanyDto) => {
  contractDetail.data.companyId = profile.id;
  contractDetail.data.company = profile;
};

const handlePaymentFactoryChange = (factory: FactoryDto) => {
  contractDetail.data.paymentFactoryId = factory.id;
  contractDetail.data.paymentFactory = factory as any;
  if (!contractDetail.data.productionFactoryId) {
    contractDetail.data.productionFactoryId = factory.id;
    contractDetail.data.productionFactory = factory as any;
  }
};

const handleCancelEdit = () => {
  contractDetail.cancelEdit();
  get(contractForm)?.clearValidate();
};

const handleSaveContract = async () => {
  try {
    await get(contractForm)?.validate();
    contractDetail.startWriting();
    const savedContract = await productionContractApi.save(contractDetail.data);
    contractDetail.merge(savedContract);
    contractDetail.endEdit();
    get(contractForm)?.clearValidate();
    notifier.messageSuccess('加工合同信息已保存');
    emits('saved');
  } finally {
    contractDetail.finishWriting();
  }
};

const handleSubmit = async () => {
  try {
    await notifier.messageConfirm('确认提交该加工合同吗？');
    contractDetail.startWriting();
    const submittedContract = await productionContractApi.submit(contractDetail.data!.id!);
    contractDetail.merge(submittedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('加工合同提交成功');
    emits('submitted', submittedContract);
    emits('saved', submittedContract);
    await loadContract();
  } finally {
    contractDetail.finishWriting();
  }
};

const handleRevoke = async () => {
  try {
    await notifier.messageConfirm('确认撤销该加工合同吗？');
    contractDetail.startWriting();
    const revokedContract = await productionContractApi.revoke(contractDetail.data!.id!);
    contractDetail.merge(revokedContract);
    contractDetail.endEdit();
    notifier.messageSuccess('加工合同撤销成功');
    emits('revoked', revokedContract);
    emits('saved', revokedContract);
    await loadContract();
  } finally {
    contractDetail.finishWriting();
  }
};

const handleDelete = async () => {
  try {
    await notifier.messageConfirm('确认删除该加工合同吗？');
    contractDetail.startWriting();
    await productionContractApi.delete(contractDetail.data!.id!);
    notifier.messageSuccess('加工合同删除成功');
    emits('deleted');
  } finally {
    contractDetail.finishWriting();
  }
};

const handleItemsSaved = () => {
  loadContract();
};

loadContract();
</script>
