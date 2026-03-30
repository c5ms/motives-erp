<template>
  <div>
    <div class="mb-2 flex justify-between items-center">
      <span class="text-sm text-gray-500">合同附加费用在结算时可选择结算</span>
      <el-button v-if="canEdit" :icon="Plus" type="primary" size="small" @click="handleAdd">新增</el-button>
    </div>

    <el-table :data="fees" border show-overflow-tooltip>
      <el-table-column label="费用类型" prop="feeType" width="150">
        <template #default="{row}">
          <app-dict-select v-if="canEdit && !row.isSettled" v-model="row.feeType" :dictionary="BizDictionary.FeeType" placeholder="请选择" size="small"/>
          <app-dict-render v-else :dictionary="BizDictionary.FeeType" :value="row.feeType" text/>
        </template>
      </el-table-column>
      <el-table-column label="金额" prop="amount" align="right" width="150">
        <template #default="{row}">
          <el-input-number v-if="canEdit && !row.isSettled" v-model="row.amount" :controls="false" :precision="2" :min="0" size="small"/>
          <span v-else>{{ utils.formatter.money(row.amount, {currency}) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80" align="center">
        <template #default="{row}">
          <app-tag v-if="row.isSettled" type="success" size="small">已结算</app-tag>
          <app-tag v-else type="info" size="small">未结算</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark">
        <template #default="{row}">
          <el-input v-if="canEdit && !row.isSettled" v-model="row.remark" size="small" maxlength="200" placeholder="选填"/>
          <span v-else>{{ row.remark || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="canEdit" label="操作" width="100" align="center">
        <template #default="{row, $index}">
          <el-button-group size="small">
            <el-button v-if="!row.isSettled" :icon="Check" type="success" @click="handleSave(row)">保存</el-button>
            <el-button v-if="!row.isSettled" :icon="Delete" type="danger" @click="handleDelete(row.id, $index)">删除</el-button>
          </el-button-group>
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-2 p-2 bg-gray-50 border rounded text-sm">
      <span>费用合计：{{ utils.formatter.money(feeTotal, {currency}) }}</span>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, ref, onMounted } from "vue";
import { Check, Delete, Plus } from "@element-plus/icons-vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppTag from "@/framework/component/AppTag.vue";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import BizDictionary from "@/application/dictionary/BizDictionary";
import materialPurchaseContractFeeApi from "@/application/api/materialPurchaseContractFeeApi";
import type { MaterialPurchaseContractFeeDto } from "@/application/model/dto/MaterialPurchaseContractFeeDto";
import PurchaseContractStatus from "@/application/model/enums/MaterialPurchaseContractStatus";

const props = defineProps<{
  contractId: number;
  contractStatus: string;
  currency: string;
}>();

const emits = defineEmits(['saved']);

const fees = ref<MaterialPurchaseContractFeeDto[]>([]);

const canEdit = computed(() => {
  return props.contractStatus === PurchaseContractStatus.DRAFT 
    || props.contractStatus === PurchaseContractStatus.REVOKED;
});

const feeTotal = computed(() => {
  return fees.value.reduce((sum, fee) => sum + (fee.amount ?? 0), 0);
});

const load = async () => {
  const data = await materialPurchaseContractFeeApi.list(props.contractId);
  fees.value = data || [];
};

const handleAdd = () => {
  fees.value.push({ feeType: '', amount: 0, remark: '', isSettled: false });
};

const handleSave = async (fee: MaterialPurchaseContractFeeDto) => {
  if (!fee.feeType) {
    Notifier.messageWarning('请选择费用类型');
    return;
  }
  if (!fee.amount || fee.amount <= 0) {
    Notifier.messageWarning('请填写费用金额');
    return;
  }

  try {
    await materialPurchaseContractFeeApi.save(props.contractId, fee);
    Notifier.messageSuccess('保存成功');
    await load();
    emits('saved');
  } catch (e) {
    // error handled by api
  }
};

const handleDelete = async (feeId: number | undefined, index: number) => {
  if (feeId) {
    await Notifier.messageConfirm('确认删除该附加费用吗？');
    try {
      await materialPurchaseContractFeeApi.delete(props.contractId, feeId);
      Notifier.messageSuccess('删除成功');
      await load();
      emits('saved');
    } catch (e) {
      // error handled by api
    }
  } else {
    fees.value.splice(index, 1);
  }
};

onMounted(load);
</script>