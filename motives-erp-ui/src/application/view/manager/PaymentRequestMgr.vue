<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <template #form>
        <app-grid-param label="申请编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入申请编号" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.PaymentRequestStatus" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="业务类型">
          <app-dict-select v-model="params.query.biz" :dictionary="SysDictionary.PaymentRequestBiz" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="付款方">
          <company-select v-model="params.query.companyId" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" row-key="id" show-overflow-tooltip>
          <el-table-column fixed label="申请编号" min-width="130" prop="no" :formatter="appGridFormatter.link(handleOpen)" />
          <el-table-column label="状态" prop="status" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.PaymentRequestStatus)" />
          <el-table-column label="业务类型" prop="biz" align="center" width="110" :formatter="appGridFormatter.dict(SysDictionary.PaymentRequestBiz)" />
          <el-table-column label="申请人" prop="applicantName" min-width="100" />
          <el-table-column label="申请部门" prop="applicantDeptName" min-width="120" />
          <el-table-column label="合同编号" min-width="130">
            <template #default="{ row }">
              {{ row.purchaseOrder?.no ?? row.productionContract?.no ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="收款方" min-width="120">
            <template #default="{ row }">
              {{ row.supplier?.shortName ?? row.factory?.shortName ?? row.forwarder?.shortName ?? row.payeeName ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="收款银行" min-width="120">
            <template #default="{ row }">
              {{ row.supplier?.bank ?? row.factory?.bank ?? row.forwarder?.bank ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="银行账号" min-width="120">
            <template #default="{ row }">
              {{ row.supplier?.bankAccount ?? row.factory?.bankAccount ?? row.forwarder?.bankAccount ?? '' }}
            </template>
          </el-table-column>
          <el-table-column label="Swift Code" min-width="100">
            <template #default="{ row }">
              {{ row.supplier?.swiftCode ?? row.factory?.swiftCode ?? row.forwarder?.swiftCode ?? '' }}
            </template>
          </el-table-column>
          <el-table-column align="right" label="付款金额" min-width="120" prop="totalAmount" :formatter="appGridFormatter.moneyFromRow(r => r.currency)" />
          <el-table-column label="预付款比例" align="center" width="100">
            <template #default="{ row }">
              {{ row.advancePaymentRatio ? `${row.advancePaymentRatio}%` : '' }}
            </template>
          </el-table-column>
          <el-table-column label="付款方" prop="company.shortName" min-width="100" />
          <el-table-column label="币种" prop="currency" align="center" width="72" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
          <el-table-column label="付款方式" prop="paymentMethod" align="center" width="100" :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" />
          <el-table-column label="提交时间" prop="submittedAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="付款时间" prop="paidAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="备注" min-width="140" prop="remark" />
          <el-table-column label="创建时间" prop="createAt" align="center" width="150" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <app-editor-window :editor="createEditor" title="创建付款申请" width="640px" height="520px">
    <app-editor-view :editor="createEditor" @save="saveCreate">
      <el-form ref="createForm" :model="createEditor.data" label-width="7em" class="p-4 pr-6">
        <el-form-item :rules="[{ required: true, message: '请选择业务类型' }]" label="业务类型" prop="biz">
          <app-dict-select v-model="createEditor.data.biz" :dictionary="SysDictionary.PaymentRequestBiz" placeholder="请选择业务类型" @change="handleBizChange" />
        </el-form-item>

        <template v-if="isAdvancePayment">
          <el-form-item :rules="[{ required: true, message: '请选择合同' }]" label="合同" prop="contractId">
            <el-select v-model="createEditor.data.contractId" filterable placeholder="请选择合同" style="width: 100%">
              <el-option v-for="contract in availableContracts" :key="contract.id" :label="formatAdvanceContractNo(contract)" :value="contract.id!" />
            </el-select>
          </el-form-item>
          <el-form-item :rules="amountRules" label="预付款金额" prop="amount">
            <el-input-number v-model="createEditor.data.amount" :min="0" :precision="2" placeholder="请输入预付款金额" style="width: 100%" />
            <span v-if="selectedContract" class="ml-2 text-xs text-gray-500">
              合同总额：{{ selectedContract.totalAmountWithTax }}，预付比例：{{ selectedContract.advancePaymentRatio }}%，最大可预付：{{ maxAdvanceAmount }}
            </span>
          </el-form-item>
        </template>

        <template v-else>
          <el-form-item :rules="[{ required: true, message: '请选择付款方' }]" label="付款方" prop="companyId">
            <company-select v-model="createEditor.data.companyId" placeholder="请选择付款方" />
          </el-form-item>
          <el-form-item v-if="createEditor.data.biz === 'PURCHASE'" :rules="[{ required: true, message: '请选择收款方' }]" label="收款方" prop="payeeId">
            <supplier-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择供应商" />
          </el-form-item>
          <el-form-item v-if="createEditor.data.biz === 'PRODUCTION'" :rules="[{ required: true, message: '请选择收款方' }]" label="收款方" prop="payeeId">
            <factory-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择工厂" />
          </el-form-item>
          <el-form-item v-if="createEditor.data.biz === PaymentRequestBiz.SAMPLE_FEE.name" :rules="[{ required: true, message: '请选择收款方' }]" label="收款方" prop="payeeId">
            <supplier-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择供应商" />
          </el-form-item>
          <el-form-item v-if="createEditor.data.biz === PaymentRequestBiz.LOGISTICS.name || createEditor.data.biz === PaymentRequestBiz.LOGISTICS_ACCEPTANCE_SETTLEMENT.name || createEditor.data.biz === PaymentRequestBiz.TARIFF_SETTLEMENT.name" :rules="[{ required: true, message: '请选择收款方' }]" label="收款方" prop="payeeId">
            <forwarder-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择货代" />
          </el-form-item>
          
          <template v-if="createEditor.data.biz === PaymentRequestBiz.OTHER_FEE.name">
            <el-form-item :rules="[{required:true,message:'请选择收款方类型'}]" label="收款方类型" prop="payeeType">
              <app-dict-select v-model="createEditor.data.payeeType" :dictionary="SysDictionary.PayeeType" placeholder="请选择收款方类型" @change="handlePayeeTypeChange"/>
            </el-form-item>
            <el-form-item v-if="createEditor.data.payeeType === 'SUPPLIER'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
              <supplier-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择供应商"/>
            </el-form-item>
            <el-form-item v-if="createEditor.data.payeeType === 'FACTORY'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
              <factory-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择工厂"/>
            </el-form-item>
            <el-form-item v-if="createEditor.data.payeeType === 'CUSTOMER'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
              <customer-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择客户"/>
            </el-form-item>
            <el-form-item v-if="createEditor.data.payeeType === 'FORWARDER'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
              <forwarder-select-v2 v-model="createEditor.data.payeeId" placeholder="请选择货代"/>
            </el-form-item>
            <el-form-item v-if="createEditor.data.payeeType === 'THIRD_COMPANY'" :rules="[{required:true,message:'请选择收款方'}]" label="收款方" prop="payeeId">
              <third-company-select v-model="createEditor.data.payeeId" placeholder="请选择第三方公司"/>
            </el-form-item>
          </template>
          
          <el-form-item :rules="[{required:true,message:'请选择币种'}]" label="币种" prop="currency">
            <app-dict-select v-model="createEditor.data.currency" :dictionary="BizDictionary.Currency" placeholder="请选择币种"/>
          </el-form-item>
          <el-form-item :rules="[{ required: true, message: '请选择付款方式' }]" label="付款方式" prop="paymentMethod">
            <app-dict-select v-model="createEditor.data.paymentMethod" :dictionary="BizDictionary.PaymentMethod" placeholder="请选择付款方式" />
          </el-form-item>
        </template>
      </el-form>
      <div class="text-center pt-2">
        <el-button :loading="createEditor.isLoading" type="primary" @click="saveCreate">创建</el-button>
      </div>
    </app-editor-view>
  </app-editor-window>

  <PaymentRequestEdit v-if="id" :id="id!" @saved="handleSaved" @deleted="handleDeleted" />
</template>

<script lang="ts" setup>
import { ref, useTemplateRef, computed } from "vue";
import type { FormInstance } from "element-plus";
import { Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import ThirdCompanySelect from "@/application/view/support/select/ThirdCompanySelect.vue";
import useDataGrid from "@/framework/util/useDataGrid";
import useDataGridParams from "@/framework/util/useDataGridParams";
import useDataEditor from "@/framework/util/useDataEditor";
import { useOpenById } from "@/framework/util/useOpenById";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import { SystemConsts } from "@/application/common/SystemConsts";
import PaymentRequestBiz from "@/application/model/enums/PaymentRequestBiz";
import paymentRequestApi from "@/application/api/paymentRequestApi";
import type { PaymentRequestDto } from "@/application/model/dto/PaymentRequestDto";
import type { PaymentRequestQuery } from "@/application/model/query/PaymentRequestQuery";
import type { PurchaseOrderDto } from "@/application/model/dto/PurchaseOrderDto";
import type { ProductionContractDto } from "@/application/model/dto/ProductionContractDto";
import PaymentRequestEdit from "@/application/view/domain/payment/PaymentRequestEdit.vue";
import Notifier from "@/framework/util/Notifier";

interface CreateFormData {
  biz: string;
  companyId: number | null;
  payeeId: number | null;
  payeeType: string | null;
  currency: string;
  paymentMethod: string;
  contractId: number | null;
  amount: number | null;
}

const { id, backToList, openById } = useOpenById();
const grid = useDataGrid<PaymentRequestDto>();
const params = useDataGridParams<PaymentRequestQuery>({});

const createEditor = useDataEditor<CreateFormData>();
const createForm = useTemplateRef<FormInstance>('createForm');

const availableContracts = ref<(PurchaseOrderDto | ProductionContractDto)[]>([]);

const isAdvancePayment = computed(() => {
  return createEditor.data.biz === 'PURCHASE_ADVANCE' || createEditor.data.biz === 'PRODUCTION_ADVANCE';
});

function formatAdvanceContractNo(contract: PurchaseOrderDto | ProductionContractDto) {
  return contract.no ?? '';
}

const amountRules = computed(() => {
  const rules: any[] = [{ required: true, message: '请输入预付款金额' }];
  if (maxAdvanceAmount.value > 0) {
    rules.push({
      validator: (_rule: any, value: number | null, callback: (e?: Error) => void) => {
        if (value != null && value > maxAdvanceAmount.value) {
          callback(new Error(`预付款金额不能超过最大可预付金额 ${maxAdvanceAmount.value}`));
        } else {
          callback();
        }
      },
      trigger: 'change',
    });
  }
  return rules;
});

const selectedContract = computed(() => {
  if (!createEditor.data.contractId) return null;
  return (availableContracts.value.find(c => c.id === createEditor.data.contractId) as PurchaseOrderDto) ?? null;
});

const maxAdvanceAmount = computed(() => {
  const contract = selectedContract.value;
  if (!contract?.totalAmountWithTax || !contract?.advancePaymentRatio) return 0;
  return Number((contract.totalAmountWithTax * contract.advancePaymentRatio / 100).toFixed(2));
});

const handleOpen = (row: PaymentRequestDto) => openById(row.id);

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await paymentRequestApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleSaved = () => {
  query();
};

const handleDeleted = () => {
  backToList();
  query();
};

const handleCreate = () => {
  createEditor.edit({
    biz: '',
    companyId: null,
    payeeId: null,
    payeeType: null,
    currency: '',
    paymentMethod: '',
    contractId: null,
    amount: null,
  });
  availableContracts.value = [];
};

const handleBizChange = async () => {
  createEditor.data.payeeId = null;
  createEditor.data.payeeType = null;
  createEditor.data.contractId = null;
  createEditor.data.amount = null;
  availableContracts.value = [];

  if (createEditor.data.biz === PaymentRequestBiz.PURCHASE_ADVANCE.name) {
    try {
      availableContracts.value = await paymentRequestApi.listAvailableContractsForPurchaseAdvance();
    } catch (error) {
      console.error('Failed to load purchase contracts', error);
    }
  } else if (createEditor.data.biz === PaymentRequestBiz.PRODUCTION_ADVANCE.name) {
    try {
      availableContracts.value = await paymentRequestApi.listAvailableContractsForProductionAdvance();
    } catch (error) {
      console.error('Failed to load production contracts', error);
    }
  }
};

const handlePayeeTypeChange = () => {
  createEditor.data.payeeId = null;
};

const saveCreate = async () => {
  await createForm.value?.validate();

  if (isAdvancePayment.value) {
    if (!createEditor.data.contractId) {
      Notifier.messageWarning('请选择合同');
      return;
    }
    if (!createEditor.data.amount || createEditor.data.amount <= 0) {
      Notifier.messageWarning('请输入有效的预付款金额');
      return;
    }
    try {
      createEditor.startWriting();
      const paymentRequest = await paymentRequestApi.createAdvancePayment(createEditor.data.biz, createEditor.data.contractId!, createEditor.data.amount!);
      createEditor.close();
      openById(paymentRequest.id);
    } finally {
      createEditor.finishWriting();
    }
  } else {
    if (!createEditor.data.companyId) {
      Notifier.messageWarning('请选择付款方');
      return;
    }
    if (!createEditor.data.payeeId) {
      Notifier.messageWarning('请选择收款方');
      return;
    }
    try {
      createEditor.startWriting();
      const paymentRequest = await paymentRequestApi.create(
        createEditor.data.biz,
        createEditor.data.companyId!,
        createEditor.data.payeeId!,
        createEditor.data.currency,
        createEditor.data.paymentMethod,
        createEditor.data.biz === PaymentRequestBiz.OTHER_FEE.name ? createEditor.data.payeeType! : undefined
      );
      createEditor.close();
      openById(paymentRequest.id);
    } finally {
      createEditor.finishWriting();
    }
  }
};

query();
</script>