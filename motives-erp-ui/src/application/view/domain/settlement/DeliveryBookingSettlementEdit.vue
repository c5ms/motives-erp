<script setup lang="ts">
import { onMounted, useTemplateRef, watch, ref, computed } from 'vue';
import dayjs from 'dayjs';
import { Check, Back, Delete, Upload, Close, Plus, EditPen, Money } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import { useRouter } from 'vue-router';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import useDataDetail from '@/framework/util/useDataDetail';
import Notifier from '@/framework/util/Notifier';
import SysDictionary from '@/application/dictionary/SysDictionary';
import BizDictionary from '@/application/dictionary/BizDictionary';
import deliveryBookingSettlementApi from '@/application/api/deliveryBookingSettlementApi';
import paymentRequestApi from '@/application/api/paymentRequestApi';
import type { DeliveryBookingSettlementDto } from '@/application/model/dto/DeliveryBookingSettlementDto';
import type { DeliveryBookingSettlementFeeDto } from '@/application/model/dto/DeliveryBookingSettlementFeeDto';
import DeliveryBookingFeeSelectWindow from '@/application/view/support/select/DeliveryBookingFeeSelectWindow.vue';
import XEUtils from 'xe-utils/ctor';
import utils from '@/framework/util/Utils';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import AppTag from '@/framework/component/AppTag.vue';

const router = useRouter();

const props = defineProps<{
  id: number;
}>();

const emit = defineEmits<{
  deleted: [];
  saved: [];
}>();

const formRef = useTemplateRef<FormInstance>('formRef');
const detail = useDataDetail<DeliveryBookingSettlementDto>();

type PendingCustomFeeRow = DeliveryBookingSettlementFeeDto & { _pendingKey: string };

const pendingCustomFeeRows = ref<PendingCustomFeeRow[]>([]);
/** 费用明细独立编辑态，与基本信息 detail.isEditing 无关 */
const feeDetailEditing = ref(false);

const feeTableRows = computed(() => [...(detail.data?.settlementFees ?? []), ...pendingCustomFeeRows.value]);

const isPendingFeeRow = (row: DeliveryBookingSettlementFeeDto) => '_pendingKey' in row && !!(row as PendingCustomFeeRow)._pendingKey;

const pendingRowKey = (row: DeliveryBookingSettlementFeeDto) => (row as PendingCustomFeeRow)._pendingKey;

const feeRowKey = (row: DeliveryBookingSettlementFeeDto) => (row.id != null ? String(row.id) : (row as PendingCustomFeeRow)._pendingKey);

const formatSettlementDate = (v: unknown): string => {
  if (v == null || v === '') return '-';
  if (typeof v === 'string') {
    const s = v.trim();
    return s ? utils.formatter.date(s) : '-';
  }
  if (Array.isArray(v) && v.length >= 3) {
    const y = v[0] as number;
    const m = v[1] as number;
    const d = v[2] as number;
    return utils.formatter.date(`${y}-${String(m).padStart(2, '0')}-${String(d).padStart(2, '0')}`);
  }
  return String(v);
};

const settlementDateDisplay = computed(() => formatSettlementDate(detail.data?.settlementDate as unknown));

const startBasicEdit = () => {
  const d = detail.data;
  if (d && !d.settlementDate?.toString().trim()) {
    d.settlementDate = dayjs().format('YYYY-MM-DD');
  }
  detail.startEdit();
};

const load = async () => {
  detail.startLoading();
  try {
    const data = await deliveryBookingSettlementApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    Notifier.messageSuccess('已保存');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const basicFieldsDirty = () => {
  const d = detail.data;
  const o = detail.original;
  if (!d || !o) return false;
  return d.remark !== o.remark || d.invoiceRemark !== o.invoiceRemark || d.settler !== o.settler || d.settlementDate !== o.settlementDate;
};

const handleCancelBasicEdit = async () => {
  if (basicFieldsDirty()) {
    await Notifier.messageConfirm('有未保存的更改，确定取消？');
  }
  if (detail.data && detail.original) {
    detail.data.remark = detail.original.remark;
    detail.data.invoiceRemark = detail.original.invoiceRemark;
    detail.data.settler = detail.original.settler;
    detail.data.settlementDate = detail.original.settlementDate;
  }
  detail.endEdit();
};

const refreshFeePartFromServer = async () => {
  if (!detail.data?.id) return;
  const fresh = await deliveryBookingSettlementApi.getById(detail.data.id);
  const d = detail.data;
  const o = detail.original;
  if (!d || !o) return;
  d.settlementFees = fresh.settlementFees;
  d.totalAmount = fresh.totalAmount;
  d.version = fresh.version;
  o.settlementFees = XEUtils.clone(fresh.settlementFees, true);
  o.totalAmount = fresh.totalAmount;
  o.version = fresh.version;
};

const handleSaveFeeSection = async () => {
  if (pendingCustomFeeRows.value.length > 0) {
    Notifier.messageWarning('请先处理表格中的自定义费用草稿行（保存或取消）');
    return;
  }
  await refreshFeePartFromServer();
  feeDetailEditing.value = false;
};

const handleCancelFeeEdit = async () => {
  if (pendingCustomFeeRows.value.length > 0) {
    await Notifier.messageConfirm('有未保存的自定义费用草稿行，确定放弃？');
  }
  pendingCustomFeeRows.value = [];
  await refreshFeePartFromServer();
  feeDetailEditing.value = false;
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确定提交？');
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.submit(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('已提交');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确定撤销？');
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.revoke(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('已撤销');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确定删除？');
  try {
    detail.startWriting();
    await deliveryBookingSettlementApi.delete(detail.data!.id!);
    Notifier.messageSuccess('已删除');
    emit('deleted');
  } finally {
    detail.finishWriting();
  }
};

const handleAddFees = async (feeIds: number[]) => {
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.addFees(detail.data!.id!, feeIds);
    detail.merge(saved);
    Notifier.messageSuccess('已保存到费用明细');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleAddCustomFeeRow = () => {
  if (!feeDetailEditing.value) {
    feeDetailEditing.value = true;
  }
  pendingCustomFeeRows.value.push({
    _pendingKey: `p-${Date.now()}-${Math.random().toString(36).slice(2)}`,
    isCustom: true,
    feeType: '',
    currency: detail.data?.currency,
    expectedAmount: undefined,
    actualAmount: undefined,
    remark: '',
  });
};

const handleRemovePendingCustomFeeRow = (key: string) => {
  const i = pendingCustomFeeRows.value.findIndex(r => r._pendingKey === key);
  if (i >= 0) pendingCustomFeeRows.value.splice(i, 1);
};

const handleSavePendingCustomFee = async (row: DeliveryBookingSettlementFeeDto) => {
  const p = row as PendingCustomFeeRow;
  if (!p.feeType) {
    Notifier.messageWarning('请选择费用类型');
    return;
  }
  if (p.actualAmount == null || p.actualAmount === undefined) {
    Notifier.messageWarning('请填写实际金额');
    return;
  }
  if (Number(p.actualAmount) <= 0) {
    Notifier.messageWarning('实际金额须大于0');
    return;
  }
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.addCustomFee(detail.data!.id!, {
      feeType: p.feeType,
      expectedAmount: p.expectedAmount,
      actualAmount: p.actualAmount,
      remark: p.remark,
    });
    detail.merge(saved);
    handleRemovePendingCustomFeeRow(p._pendingKey);
    Notifier.messageSuccess('已添加自定义费用');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRemoveFee = async (feeId: number) => {
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.removeFee(detail.data!.id!, feeId);
    detail.merge(saved);
    Notifier.messageSuccess('已移除费用');
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleUpdateFee = async (fee: DeliveryBookingSettlementFeeDto) => {
  try {
    detail.startWriting();
    const saved = await deliveryBookingSettlementApi.updateFee(detail.data!.id!, fee.id!, fee);
    detail.merge(saved);
    emit('saved');
  } finally {
    detail.finishWriting();
  }
};

onMounted(load);
watch(
  () => props.id,
  () => {
    feeDetailEditing.value = false;
    load();
  },
);

const handleCreatePaymentRequest = async () => {
  if (!detail.data?.id || !detail.data?.payer?.id || !detail.data?.payee?.id || !detail.data?.currency) {
    Notifier.messageWarning('数据不完整，无法创建付款申请');
    return;
  }
  await Notifier.messageConfirm('确定创建付款申请吗？');
  try {
    detail.startWriting();
    const paymentRequest = await paymentRequestApi.create('DELIVERY_BOOKING_SETTLEMENT', detail.data.payer.id, detail.data.payee.id, detail.data.currency, detail.data.deliveryBooking?.paymentMethod ?? '');
    await paymentRequestApi.addDeliveryBookingSettlement(paymentRequest.id!, detail.data.id);
    Notifier.messageSuccess('已创建付款申请');
    router.push(`/payment-request/${paymentRequest.id}`);
  } finally {
    detail.finishWriting();
  }
};
</script>

<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no ?? '船务费结算单详情'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data!.payee?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ detail.data!.payer?.name ?? '-' }}</span>
        </div>
      </template>

      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.DeliveryBookingSettlementStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="付款">
          <app-tag v-if="detail.data?.isPaid" type="success" text>已付款</app-tag>
          <app-tag v-else type="warning" text>未付款</app-tag>
        </hero-stat>
        <hero-stat label="结算日期">{{ settlementDateDisplay }}</hero-stat>
        <hero-stat label="结算人">{{ detail.data?.settler || '-' }}</hero-stat>
        <hero-stat label="总金额">{{ utils.formatter.money(detail.data?.totalAmount, { currency: detail.data?.currency }) }}</hero-stat>
        <hero-stat label="币种">{{ BizDictionary.Currency.findLabel(detail.data?.currency!) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="detail.data?.$action?.submit" :icon="Upload" :loading="detail.isWriting" type="primary" @click="handleSubmit()">提交</el-button>
        <el-button v-if="detail.data?.$action?.revoke" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke()">撤销</el-button>
        <el-button v-if="detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete()">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1 pb-8">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button-group>
            <el-button v-if="!detail.isEditing" :disabled="!detail.data?.$action?.edit" :icon="Check" type="primary" @click="startBasicEdit">编辑</el-button>
            <el-button v-if="detail.isEditing" :icon="Check" type="primary" @click="handleSave">保存</el-button>
            <el-button v-if="detail.isEditing" @click="handleCancelBasicEdit">取消</el-button>
          </el-button-group>
        </template>

        <el-form ref="formRef" :disabled="!detail.isEditing" :model="detail.data" label-width="100px">
          <div class="grid grid-cols-2 gap-x-4">
            <el-form-item label="付款方">
              <el-input :value="detail.data?.payer?.name" disabled />
            </el-form-item>
            <el-form-item label="收款方">
              <el-input :value="detail.data?.payee?.shortName" disabled />
            </el-form-item>
            <el-form-item label="币种">
              <app-dict-render :dictionary="BizDictionary.Currency" :value="detail.data?.currency" />
            </el-form-item>
            <el-form-item label="总金额">
              <el-input :value="utils.formatter.money(detail.data?.totalAmount, { currency: detail.data?.currency })" disabled />
            </el-form-item>
            <el-form-item label="结算日期" prop="settlementDate">
              <el-date-picker v-model="detail.data!.settlementDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="请选择结算日期" style="width: 100%" clearable />
            </el-form-item>
            <el-form-item label="结算人" prop="settler">
              <el-input v-model.trim="detail.data!.settler" clearable maxlength="50" placeholder="请输入结算人" />
            </el-form-item>
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="备注" prop="remark">
                <el-input v-model="detail.data!.remark" type="textarea" :rows="2" placeholder="请输入备注" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="开票备注" prop="invoiceRemark">
                <el-input v-model="detail.data!.invoiceRemark" type="textarea" :rows="2" placeholder="请输入开票备注" />
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </app-panel>

      <app-panel title="出运订舱信息">
        <div class="grid grid-cols-4 gap-4">
          <div class="space-y-2">
            <div class="text-gray-500 text-sm">基本信息</div>
            <div class="text-sm">
              <span class="text-gray-400">订舱编号：</span>
              {{ detail.data?.deliveryBooking?.no ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">货物类型：</span>
              {{ detail.data?.deliveryBooking?.goodType === 'BULK' ? '大货' : detail.data?.deliveryBooking?.goodType === 'MATERIAL' ? '物料' : '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">报关模式：</span>
              <app-dict-render :dictionary="SysDictionary.DeliveryTradeMode" :value="detail.data?.deliveryBooking?.tradeMode" text />
            </div>
            <div class="text-sm">
              <span class="text-gray-400">状态：</span>
              <app-dict-render :dictionary="SysDictionary.DeliveryBookingStatus" :value="detail.data?.deliveryBooking?.status" text />
            </div>
          </div>
          <div class="space-y-2">
            <div class="text-gray-500 text-sm">业务方信息</div>
            <div class="text-sm">
              <span class="text-gray-400">买方：</span>
              {{ detail.data?.deliveryBooking?.buyer?.name ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">卖方：</span>
              {{ detail.data?.deliveryBooking?.seller?.name ?? '-' }}
            </div>
          </div>
          <div class="space-y-2">
            <div class="text-gray-500 text-sm">货物汇总</div>
            <div class="text-sm">
              <span class="text-gray-400">总毛重：</span>
              {{ detail.data?.deliveryBooking?.totalGrossWeight ? detail.data.deliveryBooking.totalGrossWeight + ' KG' : '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">总净重：</span>
              {{ detail.data?.deliveryBooking?.totalNetWeight ? detail.data.deliveryBooking.totalNetWeight + ' KG' : '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">总箱数：</span>
              {{ detail.data?.deliveryBooking?.totalCarton ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">总体积：</span>
              {{ detail.data?.deliveryBooking?.totalVolume ? detail.data.deliveryBooking.totalVolume + ' CBM' : '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">总价值：</span>
              {{ utils.formatter.money(detail.data?.deliveryBooking?.totalValue) }}
            </div>
          </div>
          <div class="space-y-2">
            <div class="text-gray-500 text-sm">运输信息</div>
            <div class="text-sm">
              <span class="text-gray-400">订舱号：</span>
              {{ detail.data?.deliveryBooking?.bookingNo ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">订舱日期：</span>
              {{ detail.data?.deliveryBooking?.bookedAt ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">开船日期：</span>
              {{ detail.data?.deliveryBooking?.shippedAt ?? '-' }}
            </div>
            <div class="text-sm">
              <span class="text-gray-400">送达日期：</span>
              {{ detail.data?.deliveryBooking?.deliveredAt ?? '-' }}
            </div>
          </div>
        </div>
      </app-panel>

      <app-panel title="费用明细">
        <template #buttons>
          <div v-if="detail.data?.$action?.edit" class="space-x-2">
            <el-button v-if="!feeDetailEditing" :icon="EditPen" type="primary" @click="feeDetailEditing = true">编辑</el-button>
            <el-button v-if="feeDetailEditing" :icon="Check" type="primary" @click="handleSaveFeeSection">保存</el-button>
            <el-button v-if="feeDetailEditing" @click="handleCancelFeeEdit">取消</el-button>
            <delivery-booking-fee-select-window :settlement-id="detail.data?.id" :settlement-currency="detail.data?.currency" @selected="handleAddFees" />
            <el-button :icon="Plus" type="success" @click="handleAddCustomFeeRow">自定义费用</el-button>
          </div>
        </template>

        <el-table :data="feeTableRows" :row-key="feeRowKey" border>
          <el-table-column label="来源" prop="isCustom" width="80" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isCustom" type="success" size="small">自定义</el-tag>
              <el-tag v-else type="info" size="small">订舱</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="订舱费用ID" prop="deliveryBookingFeeId" width="100" align="center">
            <template #default="{ row }">
              {{ row.isCustom ? '-' : (row.deliveryBookingFeeId ?? '-') }}
            </template>
          </el-table-column>
          <el-table-column label="是否结算" prop="bookingFeeSettled" width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.bookingFeeSettled" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="是否付款" prop="settlementPaid" width="90" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.settlementPaid" type="success" size="small">是</el-tag>
              <el-tag v-else type="info" size="small">否</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="币种" prop="currency" width="90" align="center">
            <template #default="{ row }">
              {{ BizDictionary.Currency.findLabel(row.currency) || row.currency || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="费用类型" prop="feeType" width="180">
            <template #default="{ row }">
              <el-select v-if="feeDetailEditing && row.isCustom" v-model="row.feeType" clearable filterable placeholder="请选择" style="width: 100%" @change="isPendingFeeRow(row) ? undefined : handleUpdateFee(row)">
                <el-option v-for="item in BizDictionary.FeeType.entries" :key="item.code" :label="item.label" :value="item.code" />
              </el-select>
              <span v-else>{{ BizDictionary.FeeType.findLabel(row.feeType) || row.feeType }}</span>
            </template>
          </el-table-column>
          <el-table-column label="预计金额" prop="expectedAmount" align="right" width="140">
            <template #default="{ row }">
              <el-input-number v-if="feeDetailEditing && row.isCustom" v-model="row.expectedAmount" :precision="2" :min="0" style="width: 100%" @change="isPendingFeeRow(row) ? undefined : handleUpdateFee(row)" />
              <span v-else>{{ utils.formatter.money(row.expectedAmount, { currency: row.currency ?? detail.data?.currency }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际金额" prop="actualAmount" align="right" width="140">
            <template #default="{ row }">
              <el-input-number v-if="feeDetailEditing && !isPendingFeeRow(row)" v-model="row.actualAmount" :precision="2" :min="row.isCustom ? 0.01 : 0" :step="0.01" :placeholder="row.isCustom ? '必填' : undefined" style="width: 100%" @change="handleUpdateFee(row)" />
              <el-input-number v-else-if="feeDetailEditing && isPendingFeeRow(row)" v-model="row.actualAmount" :precision="2" :min="0.01" :step="0.01" placeholder="必填" style="width: 100%" />
              <span v-else>{{ utils.formatter.money(row.actualAmount, { currency: row.currency ?? detail.data?.currency }) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="备注" prop="remark" min-width="150">
            <template #default="{ row }">
              <el-input v-if="feeDetailEditing && !isPendingFeeRow(row)" v-model="row.remark" @change="handleUpdateFee(row)" />
              <el-input v-else-if="feeDetailEditing && isPendingFeeRow(row)" v-model="row.remark" />
              <span v-else>{{ row.remark || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column v-if="feeDetailEditing" label="操作" align="center" width="140" fixed="right">
            <template #default="{ row }">
              <template v-if="isPendingFeeRow(row)">
                <el-button link type="primary" @click="handleSavePendingCustomFee(row)">保存</el-button>
                <el-button link @click="handleRemovePendingCustomFeeRow(pendingRowKey(row))">取消</el-button>
              </template>
              <el-button v-else :icon="Delete" link type="danger" @click="handleRemoveFee(row.id!)" />
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>
  </app-page>
</template>
