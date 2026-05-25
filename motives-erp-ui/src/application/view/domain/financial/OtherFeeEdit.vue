<template>
  <div class="flex h-full items-stretch gap-2 px-2 py-2 overflow-auto">
    <div class="flex-1 min-w-0 space-y-2 overflow-auto">
      <app-panel :icon="EditPen" title="费用登记信息">
        <el-form ref="formRef" :model="editor.data" label-width="8em" @submit.prevent class="grid grid-cols-2 gap-x-4 gap-y-2">
          <el-form-item label="费用类型" prop="feeType" :rules="[{ required: true, message: '费用类型必填' }]">
            <app-dict-select v-model="editor.data.feeType" :dictionary="SysDictionary.FeeType" clearable placeholder="请选择费用类型" class="w-full" />
          </el-form-item>
          <el-form-item label="单据日期" prop="billDate" :rules="[{ required: true, message: '单据日期必填' }]">
            <el-date-picker v-model="editor.data.billDate" :format="SystemConsts.format_date" :value-format="SystemConsts.format_date" type="date" clearable placeholder="选择日期" class="w-full" />
          </el-form-item>
          <el-form-item label="金额" prop="amount" :rules="[{ required: true, message: '金额必填' }]">
            <el-input v-model.number="editor.data.amount" type="number" clearable placeholder="请输入金额" class="w-full" />
          </el-form-item>
          <el-form-item label="币种" prop="currency" :rules="[{ required: true, message: '币种必选' }]">
            <app-dict-select v-model="editor.data.currency" :dictionary="BizDictionary.Currency" clearable placeholder="请选择币种" class="w-full" />
          </el-form-item>
          <el-form-item label="关联类型" prop="feeRelationType" :rules="[{ required: true, message: '关联类型必选' }]">
            <app-dict-select v-model="editor.data.feeRelationType" :dictionary="SysDictionary.FeeRelationType" clearable placeholder="请选择关联类型" class="w-full" @change="handleFeeRelationTypeChange" />
          </el-form-item>
          <el-form-item v-if="editor.data.feeRelationType === 'BULK_ORDER'" label="大货订单" prop="bulkOrderId" :rules="[{ required: true, message: '大货订单必选' }]">
            <bulk-order-select v-model="editor.data.bulkOrderId" clearable placeholder="关联大货订单" class="w-full" @select="handleBulkOrderSelect" @clear="handleBulkOrderClear" />
          </el-form-item>
          <el-form-item v-if="editor.data.feeRelationType === 'CUSTOMER'" label="归属客户" prop="ownedCustomerId" :rules="[{ required: true, message: '归属客户必选' }]">
            <customer-select-v2 v-model="editor.data.ownedCustomerId" clearable placeholder="请选择归属客户" class="w-full" />
          </el-form-item>
          <el-form-item label="付款方" prop="payerCompanyId" :rules="[{ required: true, message: '付款方必选' }]">
            <company-select v-model="editor.data.payerCompanyId" clearable placeholder="请选择付款方" class="w-full" />
          </el-form-item>
          <el-form-item label="收款方类型" prop="payeeType" :rules="[{ required: true, message: '收款方类型必选' }]">
            <app-dict-select v-model="editor.data.payeeType" :dictionary="SysDictionary.PayeeType" clearable placeholder="请选择收款方类型" class="w-full" @change="handlePayeeTypeChange" />
          </el-form-item>
          <el-form-item label="收款方" :prop="payeeProp" :rules="[{ required: true, message: '收款方必选' }]">
            <supplier-select-v2 v-if="editor.data.payeeType === PayeeType.SUPPLIER.name" v-model="editor.data.supplierId" clearable placeholder="请选择供应商" class="w-full" />
            <factory-select-v2 v-if="editor.data.payeeType === PayeeType.FACTORY.name" v-model="editor.data.factoryId" clearable placeholder="请选择加工厂" class="w-full" />
            <customer-select-v2 v-if="editor.data.payeeType === PayeeType.CUSTOMER.name" v-model="editor.data.customerId" clearable placeholder="请选择客户" class="w-full" />
            <forwarder-select-v2 v-if="editor.data.payeeType === PayeeType.FORWARDER.name" v-model="editor.data.forwarderId" clearable placeholder="请选择货代" class="w-full" />
            <third-company-select v-if="editor.data.payeeType === PayeeType.THIRD_COMPANY.name" v-model="editor.data.thirdPartyCompanyId" clearable placeholder="请选择第三方公司" class="w-full" />
          </el-form-item>
          <el-form-item label="业务人员" prop="userId" :rules="[{ required: true, message: '业务人员必选' }]">
            <el-select v-model="editor.data.userId" filterable clearable placeholder="请选择业务人员" class="w-full" :loading="userLoading" @focus="loadUsers">
              <el-option v-for="user in userOptions" :key="user.id" :label="user.name" :value="user.id">
                <div class="flex items-center justify-between">
                  <span>{{ user.name }}</span>
                  <span v-if="user.departmentName" class="text-xs text-gray-400 ml-2">{{ user.departmentName }}</span>
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item class="col-span-2" label="备注" prop="remark">
            <el-input v-model.trim="editor.data.remark" :rows="3" clearable maxlength="500" type="textarea" placeholder="请输入备注" />
          </el-form-item>
        </el-form>
      </app-panel>
      <div class="text-center pb-2">
        <el-button v-if="!editor.data?.id || editor.data?.status === OtherFeeStatus.DRAFT.name" :icon="Check" :loading="editor.isWriting" type="primary" @click="onSave">保存</el-button>
        <el-button v-if="canSubmit" :icon="CircleCheck" :loading="submitting" type="success" @click="onSubmit">提交</el-button>
        <el-button v-if="editor.data?.id" @click="onClose">关闭</el-button>
      </div>
    </div>

    <div class="flex-1 min-w-0 sticky top-0 space-y-2 h-full overflow-auto">
      <app-panel :icon="Wallet" title="费用摘要">
        <div class="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
          <div>
            <span class="text-gray-500">当前金额：</span>
            <b class="text-gray-700">{{ formatMoney(editor.data?.amount, editor.data?.currency) }}</b>
          </div>
          <div>
            <span class="text-gray-500">费用类型：</span>
            <b class="text-gray-700">{{ editor.data?.feeType ? SysDictionary.FeeType.findLabel(editor.data.feeType) : '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">付款方：</span>
            <b class="text-gray-700">{{ editor.data?.payerCompanyName || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">收款方：</span>
            <b class="text-gray-700">{{ getPayeeName(editor.data) || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">业务人员：</span>
            <b class="text-gray-700">{{ editor.data?.userName || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">状态：</span>
            <b class="text-gray-700">{{ editor.data?.status ? SysDictionary.OtherFeeStatus.findLabel(editor.data.status) : '-' }}</b>
          </div>
        </div>
      </app-panel>

      <app-panel v-if="editor.data?.bulkOrderId" :icon="Tickets" title="订单信息">
        <div v-if="bulkOrderLoading" class="py-4 text-center text-gray-400">
          <el-icon class="is-loading"><Loading /></el-icon>
          <span class="ml-2">加载中...</span>
        </div>
        <div v-else-if="bulkOrder" class="grid grid-cols-2 gap-x-4 gap-y-2 text-sm">
          <div>
            <span class="text-gray-500">订单号：</span>
            <b class="text-gray-700">{{ bulkOrder.no || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">客户：</span>
            <b class="text-gray-700">{{ bulkOrder.customer?.shortName || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">款式：</span>
            <b class="text-gray-700">{{ bulkOrder.style?.styleNo || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">PO：</span>
            <b class="text-gray-700">{{ bulkOrder.po || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">工厂：</span>
            <b class="text-gray-700">{{ bulkOrder.takingFactory?.shortName || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">状态：</span>
            <b class="text-gray-700">{{ formatStatus(bulkOrder.status) }}</b>
          </div>
          <div>
            <span class="text-gray-500">交期：</span>
            <b class="text-gray-700">{{ bulkOrder.deliveryDate || '-' }}</b>
          </div>
          <div>
            <span class="text-gray-500">下单数量：</span>
            <b class="text-gray-700">{{ bulkOrder.totalOrderQuantity || 0 }}</b>
          </div>
        </div>
        <div v-else class="py-4 text-center text-gray-400">订单信息加载失败</div>
      </app-panel>

      <app-panel v-if="editor.data?.bulkOrderId" :icon="Wallet" title="已登记费用">
        <template v-if="existingFees.length > 0 || existingFeeLoading">
          <el-table :data="existingFees" :loading="existingFeeLoading" :summary-method="feeSummaryMethod" height="300" border show-summary size="small">
            <el-table-column label="费用类型" prop="feeType" width="100" :formatter="appGridFormatter.dict(SysDictionary.FeeType)" />
            <el-table-column label="金额" prop="amount" width="120" align="right">
              <template #default="{ row }">{{ formatMoney(row.amount, row.currency) }}</template>
            </el-table-column>
            <el-table-column label="状态" prop="status" width="80" align="center" :formatter="appGridFormatter.dict(SysDictionary.OtherFeeStatus)" />
            <el-table-column label="备注" prop="remark" min-width="140" show-overflow-tooltip />
          </el-table>
        </template>
        <el-empty v-else description="暂无已登记费用" :image-size="80" />
      </app-panel>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { CircleCheck, Check, EditPen, Loading, Tickets, Wallet } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { computed, onMounted, ref, watch } from 'vue';
import { get } from '@vueuse/core';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import BulkOrderSelect from '@/application/view/support/select/BulkOrderSelect.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import SupplierSelectV2 from '@/application/view/support/select/SupplierSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import ForwarderSelectV2 from '@/application/view/support/select/ForwarderSelectV2.vue';
import ThirdCompanySelect from '@/application/view/support/select/ThirdCompanySelect.vue';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import OtherFeeStatus from '@/application/model/enums/OtherFeeStatus.ts';
import PayeeType from '@/application/model/enums/PayeeType.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import dingUserApi from '@/application/api/dingUserApi.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import otherFeeApi from '@/application/api/otherFeeApi.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';
import Notifier from '@/framework/util/Notifier.ts';
import type { DingUserDto } from '@/application/model/dto/DingUserDto.ts';
import type { UseDataEditor } from '@/framework/util/useDataEditor.ts';
import type { OtherFeeDto } from '@/application/model/dto/OtherFeeDto.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

const props = defineProps<{ editor: UseDataEditor<OtherFeeDto> }>();
const emits = defineEmits<{ (e: 'save'): void; (e: 'submitted'): void }>();

const formRef = ref<FormInstance>();
const userOptions = ref<DingUserDto[]>([]);
const userLoading = ref(false);
const bulkOrder = ref<BulkOrderDto | null>(null);
const bulkOrderLoading = ref(false);
const existingFees = ref<OtherFeeDto[]>([]);
const existingFeeLoading = ref(false);
const submitting = ref(false);

const canSubmit = computed(() => props.editor.data?.id && props.editor.data?.status === OtherFeeStatus.DRAFT.name);

const payeeProp = computed(() => {
  const payeeType = props.editor.data?.payeeType;
  if (payeeType === PayeeType.SUPPLIER.name) return 'supplierId';
  if (payeeType === PayeeType.FACTORY.name) return 'factoryId';
  if (payeeType === PayeeType.CUSTOMER.name) return 'customerId';
  if (payeeType === PayeeType.FORWARDER.name) return 'forwarderId';
  if (payeeType === PayeeType.THIRD_COMPANY.name) return 'thirdPartyCompanyId';
  return 'payeeId';
});

const getPayeeName = (data?: OtherFeeDto | null): string | undefined => {
  if (!data) return undefined;
  const payeeType = data.payeeType;
  if (payeeType === PayeeType.SUPPLIER.name) return data.supplierName;
  if (payeeType === PayeeType.FACTORY.name) return data.factoryName;
  if (payeeType === PayeeType.CUSTOMER.name) return data.customerName;
  if (payeeType === PayeeType.FORWARDER.name) return data.forwarderName;
  if (payeeType === PayeeType.THIRD_COMPANY.name) return data.thirdPartyCompanyName;
  return undefined;
};

const handlePayeeTypeChange = () => {
  props.editor.data.supplierId = undefined;
  props.editor.data.factoryId = undefined;
  props.editor.data.customerId = undefined;
  props.editor.data.forwarderId = undefined;
  props.editor.data.thirdPartyCompanyId = undefined;
};

const handleFeeRelationTypeChange = () => {
  if (props.editor.data.feeRelationType === 'CUSTOMER') {
    props.editor.data.bulkOrderId = undefined;
    bulkOrder.value = null;
    existingFees.value = [];
  } else if (props.editor.data.feeRelationType === 'BULK_ORDER') {
    props.editor.data.ownedCustomerId = undefined;
  }
};

const loadUsers = async () => {
  if (userOptions.value.length > 0 || userLoading.value) return;
  try {
    userLoading.value = true;
    userOptions.value = await dingUserApi.searchUser({} as any);
  } finally {
    userLoading.value = false;
  }
};

const loadBulkOrder = async (bulkOrderId: number) => {
  if (bulkOrderLoading.value) return;
  try {
    bulkOrderLoading.value = true;
    bulkOrder.value = await bulkOrderApi.getById(bulkOrderId);
  } catch {
    bulkOrder.value = null;
  } finally {
    bulkOrderLoading.value = false;
  }
};

const loadExistingFees = async (bulkOrderId: number) => {
  if (existingFeeLoading.value) return;
  try {
    existingFeeLoading.value = true;
    const result = await otherFeeApi.query({ bulkOrderId }, { page: 0, size: 100 });
    existingFees.value = result?.items ?? [];
  } catch {
    existingFees.value = [];
  } finally {
    existingFeeLoading.value = false;
  }
};

const handleBulkOrderSelect = () => {
  const bulkOrderId = props.editor.data?.bulkOrderId;
  if (bulkOrderId) {
    loadBulkOrder(bulkOrderId);
    loadExistingFees(bulkOrderId);
    if (props.editor.data.feeRelationType === 'BULK_ORDER') {
      props.editor.data.ownedCustomerId = bulkOrder.value?.customer?.id;
    }
  }
};

const handleBulkOrderClear = () => {
  bulkOrder.value = null;
  existingFees.value = [];
};

const onSave = async () => {
  await get(formRef)?.validate();
  emits('save');
};

const onSubmit = async () => {
  await Notifier.messageConfirm('确定提交该费用登记？');
  try {
    submitting.value = true;
    await otherFeeApi.submit(props.editor.data!.id!);
    Notifier.messageSuccess('费用登记已提交');
    emits('submitted');
  } finally {
    submitting.value = false;
  }
};

const onClose = () => {
  props.editor.close();
};

const formatMoney = (amount?: number, currency?: string) => utils.formatter.money(amount ?? 0, { currency: currency || SystemConsts.currency_usd });

const formatStatus = (status?: string) => SysDictionary.BulkOrderStatus.findLabel(status) || '-';

const feeSummaryMethod = ({ columns, data }: { columns: any[]; data: OtherFeeDto[] }) => {
  const sums: (string | number)[] = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = '合计';
      return;
    }
    const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

    if (column.property === 'amount') {
      const total = data.reduce((sum, row) => sum + roundMoney(row.amount || 0), 0);
      sums[index] = formatMoney(total, props.editor.data?.currency);
    } else {
      sums[index] = '';
    }
  });
  return sums;
};

onMounted(() => {
  loadUsers();
  if (props.editor.data?.bulkOrderId) {
    loadBulkOrder(props.editor.data.bulkOrderId);
    loadExistingFees(props.editor.data.bulkOrderId);
  }
});

watch(
  () => props.editor.data?.bulkOrderId,
  newId => {
    if (newId) {
      loadBulkOrder(newId);
      loadExistingFees(newId);
    } else {
      bulkOrder.value = null;
      existingFees.value = [];
    }
  },
);
</script>
