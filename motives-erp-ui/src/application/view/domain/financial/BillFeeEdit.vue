<template>
  <div class="flex h-full items-stretch justify-items-stretch gap-1 px-2 py-2 overflow-auto">
    <!-- 左侧：费用登记表单 -->
    <div class="flex-4 space-y-2 pr-1 overflow-auto">
      <el-form
        ref="formRef"
        :model="editor.data"
        label-width="8em"
        @submit.prevent
        class="grid grid-cols-2 gap-x-4 gap-y-2 pr-8"
      >
      <el-form-item label="单据日期" prop="billDate" :rules="[{ required: true, message: '单据日期必填' }]">
        <el-date-picker
          v-model="editor.data.billDate"
          :format="SystemFormats.date"
          :value-format="SystemFormats.date"
          type="date"
          clearable
          placeholder="选择日期"
          class="w-full"
        />
      </el-form-item>
      <el-form-item label="费用类型" prop="feeType" :rules="[{ required: true, message: '费用类型必填' }]">
        <app-dict-select
          v-model="editor.data.feeType"
          :dictionary="BizDictionary.FeeType"
          clearable
          placeholder="请选择费用类型"
          class="w-full"
        />
      </el-form-item>
      <el-form-item
        label="金额"
        prop="amount"
        :rules="[
          { required: true, message: '金额必填' }
        ]"
      >
        <el-input v-model.number="editor.data.amount" type="number" clearable placeholder="请输入金额" />
      </el-form-item>
      <el-form-item label="币种" prop="currency" :rules="[{ required: true, message: '币种必选' }]">
        <app-dict-select
          v-model="editor.data.currency"
          :dictionary="BizDictionary.Currency"
          clearable
          placeholder="请选择币种"
          class="w-full"
        />
      </el-form-item>
      <el-form-item label="大货订单" prop="bulkOrderId">
        <bulk-order-select v-model="editor.data.bulkOrderId" @select="() => void loadOtherFees()"/>
      </el-form-item>
      <el-form-item label="业务人员" prop="userId" :rules="[{ required: true, message: '业务人员必选' }]">
        <el-select
          v-model="editor.data.userId"
          filterable
          clearable
          placeholder="请选择业务人员"
          class="w-full"
          :loading="userLoading"
          @focus="loadUsers"
        >
          <el-option
            v-for="user in userOptions"
            :key="user.id"
            :label="user.name"
            :value="user.id"
          >
            <div class="flex items-center justify-between">
              <span>{{ user.name }}</span>
              <span v-if="user.departmentName" class="text-xs text-gray-400 ml-2">{{ user.departmentName }}</span>
            </div>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="付款方类型" prop="payerType" :rules="[{ required: true, message: '付款方类型必选' }]">
        <el-select v-model="editor.data.payerType" clearable placeholder="请选择付款方类型" class="w-full">
          <el-option label="本公司" value="SELF_COMPANY" />
        </el-select>
      </el-form-item>
      <el-form-item
        label="付款方"
        prop="companyId"
        required
        :rules="[{ required: true, message: '付款方必选' }]"
      >
        <company-select v-model="editor.data.companyId" />
      </el-form-item>
      <el-form-item label="收款方类型" prop="payeeType" :rules="[{ required: true, message: '收款方类型必选' }]">
        <el-select v-model="editor.data.payeeType" clearable placeholder="请选择收款方类型" class="w-full">
          <el-option label="供应商" value="SUPPLIER" />
        </el-select>
      </el-form-item>

      <el-form-item
        label="收款方"
        prop="supplierId"
        required
        :rules="[{ required: true, message: '收款方必选' }]"
      >
        <supplier-select-v2 v-model="editor.data.supplierId" />
      </el-form-item>
        <el-form-item class="col-span-2" label="备注" prop="remark">
          <el-input
            v-model.trim="editor.data.remark"
            :rows="3"
            clearable
            maxlength="500"
            type="textarea"
            placeholder="请输入备注"
          />
        </el-form-item>
      </el-form>
      <div class="mt-4 text-center pb-2">
        <el-button :icon="Check" :loading="editor.isWriting" type="primary" @click="onSave">
          保存
        </el-button>
      </div>
    </div>

    <!-- 右侧：关联采购其他费用，固定在可视区域 -->
    <div class="flex-3 sticky top-0 min-w-0 min-w-120">
      <app-panel :icon="Tickets" title="大货订单已登记费用统计">
        <div v-if="!editor.data.bulkOrderId" class="text-sm text-gray-400 py-4 text-center">
          暂无费用
        </div>
        <div v-else class="relative inline-block">
          <el-table
            :data="otherFees"
            :loading="otherFeeLoading"
            :summary-method="otherFeeSummaryMethod"
            height="520"
            border
            empty-text="暂无相关其他费用"
            header-align="center"
            show-summary
          >
            <el-table-column
              label="合同号"
              prop="purchaseContractNo"
              width="160"
              header-align="center"
              show-overflow-tooltip
            />
            <el-table-column
              label="币种"
              prop="currency"
              width="90"
              align="center"
              header-align="center"
              :formatter="appGridFormatter.dict(BizDictionary.Currency)"
            />
            <el-table-column
              label="费用类型"
              prop="feeType"
              width="160"
              header-align="center"
              :formatter="appGridFormatter.dict(BizDictionary.FeeType)"
            />
            <el-table-column
              label="金额"
              prop="amount"
              width="140"
              align="right"
              header-align="center"
            >
              <template #default="{ row }">
                <span>{{ formatOtherFeeMoney(row.amount, row.currency) }}</span>
              </template>
            </el-table-column>
            <el-table-column
              label="备注"
              prop="remark"
              min-width="200"
              header-align="center"
              show-overflow-tooltip
            />
          </el-table>
        </div>
      </app-panel>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { Check, Tickets } from "@element-plus/icons-vue";
import type { FormInstance } from "element-plus";
import { onMounted, ref, watch } from "vue";
import { get } from "@vueuse/core";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import BulkOrderSelect from "@/application/view/support/select/BulkOrderSelect.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemFormats } from "@/application/common/const.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import type { DingUserDto } from "@/application/model/dto/DingUserDto.ts";
import type { UseDataEditor } from "@/framework/util/useDataEditor.ts";
import type { BillFeeDto } from "@/application/model/dto/BillFeeDto.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import utils from "@/framework/util/Utils.ts";
import type { MaterialPurchaseFeeDto } from "@/application/model/dto/MaterialPurchaseFeeDto.ts";
import billFeeApi from "@/application/api/billFeeApi.ts";

const props = defineProps<{
  editor: UseDataEditor<BillFeeDto>;
}>();

const emits = defineEmits<{
  (e: "save"): void;
}>();

const formRef = ref<FormInstance>();
const userOptions = ref<DingUserDto[]>([]);
const userLoading = ref(false);
const otherFees = ref<MaterialPurchaseFeeDto[]>([]);
const otherFeeLoading = ref(false);
const lastLoadedBulkOrderId = ref<number | null>(null);

const loadUsers = async () => {
  if (userOptions.value.length > 0 || userLoading.value) return;
  try {
    userLoading.value = true;
    userOptions.value = await dingUserApi.searchUser({} as any);
  } finally {
    userLoading.value = false;
  }
};

const onSave = async () => {
  await get(formRef)?.validate();
  emits("save");
};

const editor = props.editor;

const formatOtherFeeMoney = (amount?: number | null, currency?: string | null) => {
  const ccy = currency || editor.data?.currency || "CNY";
  return utils.formatter.money(amount || 0, { currency: ccy });
};

const loadOtherFees = async () => {
  const bulkOrderId = editor.data?.bulkOrderId;
  if (!bulkOrderId) {
    otherFees.value = [];
    lastLoadedBulkOrderId.value = null;
    return;
  }
  if (lastLoadedBulkOrderId.value === bulkOrderId || otherFeeLoading.value) {
    return;
  }
  try {
    otherFeeLoading.value = true;
    lastLoadedBulkOrderId.value = bulkOrderId;
    otherFees.value = await billFeeApi.listMaterialPurchaseFees(bulkOrderId);
  } finally {
    otherFeeLoading.value = false;
  }
};

const otherFeeSummaryMethod = ({
  columns,
  data,
}: {
  columns: any[];
  data: MaterialPurchaseFeeDto[];
}) => {
  const sums: (string | number)[] = [];
  columns.forEach((column, index) => {
    if (index === 0) {
      sums[index] = "合计";
      return;
    }
    if (column.property === "amount") {
      const total = data.reduce((sum, row) => {
        const val = Number(row.amount || 0);
        return sum + (Number.isNaN(val) ? 0 : val);
      }, 0);
      sums[index] = formatOtherFeeMoney(total);
    } else {
      sums[index] = "";
    }
  });
  return sums;
};

onMounted(() => {
  // 编辑已有记录时，预加载业务人员列表，保证能正常回显名称
  void loadUsers();
  void loadOtherFees();
});

watch(
  () => editor.data?.bulkOrderId,
  () => {
    void loadOtherFees();
  }
);
</script>

