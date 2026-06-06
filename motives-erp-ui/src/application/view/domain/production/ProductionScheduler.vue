<template>
  <div v-if="editor.isReading" class="flex h-48 items-center justify-center text-gray-500">
    <el-icon class="is-loading" :size="24"><Loading /></el-icon>
    <span class="ml-2">加载排产数据...</span>
  </div>
  <div v-else-if="formData" class="h-full flex flex-col p-4">
    <el-descriptions :column="2" border class="mb-4" label-width="8em">
      <el-descriptions-item>
        <template #label><b>订单编号</b></template>
        {{ bulkOrder?.no || '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>客户</b></template>
        {{ bulkOrder?.customer?.shortName ?? '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>PO</b></template>
        {{ bulkOrder?.po ?? '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>物料清单</b></template>
        {{ bulkOrder?.bom?.no ?? '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>款号</b></template>
        {{ bulkOrder?.style?.bulkStyleNo ?? '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>款名</b></template>
        {{ bulkOrder?.style?.styleName ?? '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>下单日期</b></template>
        {{ bulkOrder?.orderDate ? utils.formatter.date(bulkOrder.orderDate, SystemConsts.format_date) : '-' }}
      </el-descriptions-item>
      <el-descriptions-item>
        <template #label><b>交期</b></template>
        {{ bulkOrder?.deliveryDate ? utils.formatter.date(bulkOrder.deliveryDate, SystemConsts.format_date) : '-' }}
      </el-descriptions-item>
    </el-descriptions>
    <el-table v-if="bulkOrder?.items?.length" :data="bulkOrder.items" border class="mb-4" empty-text="暂无SKU明细" show-overflow-tooltip size="small">
      <el-table-column label="颜色" prop="color" width="100" />
      <el-table-column label="尺码" prop="size" width="100" />
      <el-table-column align="right" label="下单数量" prop="originalQuantity" width="100" :formatter="appGridFormatter.number(0)" />
      <el-table-column align="right" label="加裁数量" prop="additionalQuantity" width="100" :formatter="appGridFormatter.number(0)" />
      <el-table-column align="right" label="总数量" prop="totalQuantity" width="100" :formatter="appGridFormatter.number(0)" />
      <el-table-column align="center" label="样品" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.isSample" type="warning" size="small">样品</el-tag>
          <span v-else class="text-gray-400">-</span>
        </template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" min-width="120" />
    </el-table>
    <el-form ref="formRef" :model="formData" class="flex-1 overflow-y-auto space-y-4" label-width="7em" @submit.prevent>
      <el-form-item :rules="[{ required: true, message: '请选择工厂', trigger: 'change' }]" label="生产工厂" prop="factoryId">
        <factory-select-v2 v-model="formData.factoryId" placeholder="请选择工厂" @select="handleFactorySelect" />
      </el-form-item>
      <el-form-item :rules="[{ required: true, message: '请选择工厂交期', trigger: 'change' }]" label="工厂交期" prop="deliveryDate">
        <el-date-picker v-model="formData.deliveryDate" format="YYYY-MM-DD" placeholder="选择交期" type="date" value-format="YYYY-MM-DD" />
      </el-form-item>
      <el-form-item label="加工费币种" prop="currency">
        <app-dict-select v-model="formData.currency" :dictionary="BizDictionary.Currency" clearable placeholder="请选择币种" />
      </el-form-item>
      <el-form-item label="加工费单价" prop="unitPrice">
        <el-input v-model="formData.unitPrice" :controls="false" :min="0" :precision="2" placeholder="请输入单价" type="number" />
      </el-form-item>
      <el-form-item label="排产数量">
        <div class="flex items-center gap-2">
          <span class="text-lg font-semibold text-orange-600">{{ bulkOrder?.totalOrderQuantity ?? 0 }}</span>
          <span class="text-gray-500">件（全额排产）</span>
        </div>
      </el-form-item>
      <el-form-item label="手册编号">
        <sas-npts-eml-selector v-model="formData.emlHeadId" placeholder="请选择手册编号" />
      </el-form-item>
      <el-form-item label="班组人数">
        <el-input v-model.number="formData.teamSize" :min="0" placeholder="请输入" type="number" />
      </el-form-item>
      <el-form-item label="班组产量">
        <el-input v-model.number="formData.teamOutput" :min="0" placeholder="请输入" type="number" />
      </el-form-item>
      <el-form-item label="人均产量">
        <el-input v-model.number="formData.perCapitaOutput" :min="0" placeholder="请输入" type="number" />
      </el-form-item>
      <el-form-item label="预估金额">
        <el-tag type="warning" disable-transitions size="large" class="w-full text-center py-2">
          {{ calculatedAmount }}
        </el-tag>
      </el-form-item>
    </el-form>
    <div class="flex justify-end space-x-2">
      <el-button :icon="RefreshLeft" :loading="isWriting" type="warning" @click="emit('cancel')">取消排产</el-button>
      <el-button :icon="Check" :loading="isWriting" type="primary" @click="handleSave">确认排产</el-button>
      <el-button v-if="canSubmit" :icon="Promotion" :loading="isSubmitting" type="success" @click="handleSubmit">提交</el-button>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref } from 'vue';
import { Check, Loading, Promotion, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import Notifier from '@/framework/util/Notifier.ts';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import productionScheduleApi from '@/application/api/productionScheduleApi.ts';
import bulkOrderApi from '@/application/api/bulkOrderApi.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import type { BulkOrderItemDto } from '@/application/model/dto/BulkOrderItemDto.ts';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import SasNptsEmlSelector from '@/application/view/support/select/SasNptsEmlSelector.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';

import { SystemConsts } from '@/application/common/SystemConsts';
import utils from '@/framework/util/Utils.ts';
import type { BulkOrderDto } from '@/application/model/dto/BulkOrderDto.ts';

const props = defineProps<{
  schedule: ProductionScheduleDto | null;
}>();

const emit = defineEmits<{
  saved: [];
  cancel: [];
  submitted: [];
}>();

const editor = useDataEditor<ProductionScheduleDto>();
const formRef = ref<FormInstance>();
const formData = computed(() => editor.data);
const isWriting = computed(() => editor.isWriting);
const isSubmitting = ref(false);
const bulkOrder = ref<Partial<BulkOrderDto> | null>(null);

const calculatedAmount = computed(() => {
  const totalQty = bulkOrder.value?.totalOrderQuantity ?? 0;
  if (formData.value?.unitPrice == null || totalQty <= 0) {
    return '金额待定';
  }
  const amount = Number(formData.value.unitPrice) * totalQty;
  return utils.formatter.money(amount, { currency: formData.value.currency || 'CNY', digits: 2 });
});

const canSubmit = computed(() => formData.value?.$action?.submit === true);

function handleFactorySelect(factory: { settlementCurrency?: string } | null) {
  if (factory?.settlementCurrency && editor.data) {
    editor.data.currency = factory.settlementCurrency;
  }
}

onMounted(async () => {
  const schedule = props.schedule;
  if (!schedule?.id) return;
  try {
    editor.isReading = true;
    const fullSchedule = await productionScheduleApi.getById(schedule.id);
    editor.edit(fullSchedule);
    if (fullSchedule?.bulkOrderId) {
      const bulkOrderData = await bulkOrderApi.getById(fullSchedule.bulkOrderId);
      bulkOrder.value = bulkOrderData;
    }
  } finally {
    editor.isReading = false;
  }
});

async function handleSave() {
  if (!formRef.value || !editor.data || !props.schedule?.id) return;
  try {
    await formRef.value.validate();
    if (!editor.data.factoryId) {
      Notifier.messageError('请选择工厂');
      return;
    }
    if (!editor.data.deliveryDate) {
      Notifier.messageError('请选择工厂交期');
      return;
    }
    editor.startWriting();
    await productionScheduleApi.saveSchedule(editor.data);
    const fullSchedule = await productionScheduleApi.getById(props.schedule.id);
    editor.edit(fullSchedule);
    Notifier.messageSuccess('排产已确认');
    emit('saved');
  } catch (e: unknown) {
    console.error('确认排产失败:', e);
    Notifier.messageError((e as Error)?.message ?? '确认排产失败');
  } finally {
    editor.finishWriting();
  }
}

async function handleSubmit() {
  if (!props.schedule?.id) return;
  try {
    await Notifier.messageConfirm('确认提交排产？提交后禁止拆分。');
    isSubmitting.value = true;
    await productionScheduleApi.submit(props.schedule.id);
    Notifier.messageSuccess('排产已提交');
    emit('submitted');
  } finally {
    isSubmitting.value = false;
  }
}
</script>
