<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? detail.data?.companyVo?.name ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ShipmentBookingStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="预估数量">{{ detail.data?.totalEstimatedQty ?? 0 }}</hero-stat>
        <hero-stat label="预估重量">{{ detail.data?.totalEstimatedWeight ?? 0 }} kg</hero-stat>
        <hero-stat label="预估体积">{{ detail.data?.totalEstimatedVolume ?? 0 }} m³</hero-stat>
        <hero-stat label="实际数量">{{ detail.data?.totalActualQty ?? 0 }}</hero-stat>
        <hero-stat label="实际重量">{{ detail.data?.totalActualWeight ?? 0 }} kg</hero-stat>
        <hero-stat label="实际体积">{{ detail.data?.totalActualVolume ?? 0 }} m³</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canArrangeWarehouse" :icon="Location" :loading="isArrangingWarehouse" type="primary" @click="handleArrangeWarehouse">安排进仓</el-button>
        <el-button :disabled="!canConfirmWarehoused" :icon="Check" :loading="isConfirmingWarehoused" type="primary" @click="handleConfirmWarehoused">已进仓</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!canCancel" :icon="Close" :loading="isCancelling" type="danger" @click="handleCancel">退单</el-button>
        <el-button :icon="Printer" @click="handlePrint">打印</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
<app-panel title="订舱需求">
        <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em">
          <div class="grid grid-cols-6">
            <el-form-item label="出货类型" prop="businessMode">
              <app-dict-render :dictionary="SysDictionary.BusinessMode" :value="detail.data?.businessMode" text />
            </el-form-item>
            <el-form-item label="出货账户" prop="companyId">
              <span>{{ detail.data?.companyVo?.shortName ?? detail.data?.companyVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="货物类型" prop="goodType">
              <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="detail.data?.goodType" text />
            </el-form-item>
            <el-form-item label="价格条款" prop="incoterms">
              <app-dict-render :dictionary="SysDictionary.Incoterms" :value="detail.data?.incoterms" text />
            </el-form-item>
            <el-form-item label="付款方式" prop="paymentMethod">
              <span>{{ detail.data?.paymentMethod ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="运输方式" prop="transportType">
              <app-dict-render :dictionary="SysDictionary.TransportType" :value="detail.data?.transportType" text />
            </el-form-item>
          </div>

          <!-- 特例：起运港、目的港双方都能填写 - 业务申请时可预填，船务受理时可修改 -->
          <div class="grid grid-cols-6">
            <el-form-item label="发票号列表" prop="invoiceNos" class="col-span-2">
              <span>{{ invoiceNosDisplay }}</span>
            </el-form-item>
              <el-form-item label="最终客户" prop="finalCustomerId">
                <span>{{ detail.data?.finalCustomerVo?.shortName ?? detail.data?.finalCustomerVo?.name ?? '-' }}</span>
              </el-form-item>
            <el-form-item label="箱型" prop="containerType">
              <span>{{ detail.data?.containerType ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="箱量" prop="containerQuantity">
              <span>{{ detail.data?.containerQuantity ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="箱装" prop="containerMode">
              <app-dict-render :dictionary="SysDictionary.ContainerMode" :value="detail.data?.containerMode" text />
            </el-form-item>
          </div>

          <div class="grid grid-cols-6">
            <el-form-item label="收货方类型" prop="consigneeType">
              <app-dict-render :dictionary="SysDictionary.ConsigneeType" :value="detail.data?.consigneeType" text />
            </el-form-item>
            <el-form-item v-if="detail.data?.consigneeType === 'CUSTOMER'" label="收货客户" prop="consigneeCustomerId">
              <span>{{ detail.data?.consigneeCustomerVo?.shortName ?? detail.data?.consigneeCustomerVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item v-if="detail.data?.consigneeType === 'FACTORY'" label="收货工厂" prop="consigneeFactoryId">
              <span>{{ detail.data?.consigneeFactoryVo?.shortName ?? detail.data?.consigneeFactoryVo?.name ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="收货方" prop="consignee">
              <span>{{ detail.data?.consignee ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="收货方英文" prop="consigneeEn" class="col-span-3">
              <span>{{ detail.data?.consigneeEn ?? '-' }}</span>
            </el-form-item>
          </div>



          <div class="grid grid-cols-6">
            <el-form-item label="收货方地址" prop="consigneeAddress" class="col-span-2">
              <span>{{ detail.data?.consigneeAddress ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="通知方" prop="notifier" class="col-span-2">
              <span>{{ detail.data?.notifier ?? '-' }}</span>
            </el-form-item>
            <el-form-item label="订舱说明" prop="bookingInstruction" class="col-span-4">
              <span>{{ detail.data?.bookingInstruction ?? '-' }}</span>
            </el-form-item>
          </div>
        </el-form>
      </app-panel>

      <app-panel title="受理情况">
        <template #buttons>
          <el-button v-if="canEditWarehouseFields" :icon="Edit" @click="startEditWarehouseFields()">编辑</el-button>
          <el-button v-if="isEditingWarehouseFields" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSaveWarehouseFields">保存</el-button>
          <el-button v-if="isEditingWarehouseFields" :icon="Close" @click="cancelEditWarehouseFields()">取消</el-button>
        </template>
        <el-form :model="detail.data" class="pr-24" label-width="8em">
          <!-- 特例：起运港、目的港双方都能填写 - 业务申请时可预填，船务受理时可修改 -->
          <div class="grid grid-cols-4">
            <el-form-item label="起运港" prop="portOfLoading">
              <app-dict-select v-model="detail.data!.portOfLoading" :dictionary="BizDictionary.Port" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="目的港" prop="portOfDestination">
              <app-dict-select v-model="detail.data!.portOfDestination" :dictionary="BizDictionary.Port" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="费用分摊" prop="feeAllocationMethod">
              <app-dict-select v-model="detail.data!.feeAllocationMethod" :dictionary="SysDictionary.FeeAllocationMethod" clearable :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="提单号" prop="billOfLadingNo">
              <el-input v-model="detail.data!.billOfLadingNo" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
          </div>

          <div class="grid grid-cols-4">
            <el-form-item label="进仓编号" prop="warehouseNo">
              <el-input v-model="detail.data!.warehouseNo" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="装箱日期" prop="packingDate">
              <el-date-picker v-model="detail.data!.packingDate" type="date" value-format="YYYY-MM-DD" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="到仓日期" prop="warehouseDate">
              <el-date-picker v-model="detail.data!.warehouseDate" type="date" value-format="YYYY-MM-DD" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="离港时间" prop="departureDate">
              <el-date-picker v-model="detail.data!.departureDate" type="date" value-format="YYYY-MM-DD" :disabled="!isEditingWarehouseFields" />
            </el-form-item>

          </div>

          <div class="grid grid-cols-4">
            <el-form-item label="进仓地址" prop="warehouseAddress" class="col-span-4">
              <el-input v-model="detail.data!.warehouseAddress" type="textarea" :rows="2" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
            <el-form-item label="备注" prop="remark" class="col-span-4">
              <el-input v-model="detail.data!.remark" type="textarea" :rows="2" :disabled="!isEditingWarehouseFields" />
            </el-form-item>
          </div>
</el-form>
      </app-panel>

      <shipment-booking-orders v-if="detail.data?.id" :booking="detail.data" :can-edit="canLinkShipmentOrders" @changed="load" />

      <shipment-booking-material-packing v-if="detail.data?.id && detail.data?.goodType === 'MATERIAL'" :booking-id="detail.data.id" :editable="canEditMaterialPacking" @updated="load" />

      <shipment-booking-bulks v-if="detail.data?.id && detail.data?.goodType === 'BULK'" ref="bulksRef" :booking-id="detail.data.id" :booking="detail.data" />

      <shipment-booking-fees v-if="detail.data?.id" :booking="detail.data" @updated="load" />

      <shipment-booking-print-content ref="printContentRef" :booking="detail.data" />
    </div>

    <el-dialog v-model="arrangeWarehouseDialogVisible" title="安排进仓" width="500px" @close="handleArrangeWarehouseDialogClose">
      <el-form ref="arrangeWarehouseFormRef" :model="arrangeWarehouseForm" :rules="arrangeWarehouseRules" label-width="6em" @submit.prevent>
        <el-form-item label="进仓编号" prop="warehouseNo">
          <el-input v-model="arrangeWarehouseForm.warehouseNo" clearable placeholder="请输入进仓编号" />
        </el-form-item>
        <el-form-item label="进仓地址" prop="warehouseAddress">
          <el-input v-model="arrangeWarehouseForm.warehouseAddress" type="textarea" :rows="3" clearable placeholder="请输入进仓地址" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleArrangeWarehouseDialogClose">取消</el-button>
        <el-button :loading="isArrangingWarehouse" type="primary" @click="handleArrangeWarehouseSubmit">确认安排进仓</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, Edit, Location, Printer, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import ShipmentBookingFees from '@/application/view/domain/delivery/ShipmentBookingFees.vue';
import ShipmentBookingOrders from '@/application/view/domain/delivery/ShipmentBookingOrders.vue';
import ShipmentBookingMaterialPacking from '@/application/view/domain/delivery/ShipmentBookingMaterialPacking.vue';
import ShipmentBookingBulks from '@/application/view/domain/delivery/ShipmentBookingBulks.vue';
import ShipmentBookingPrintContent from '@/application/view/domain/delivery/ShipmentBookingPrintContent.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import type { ShipmentBookingDto } from '@/application/model/dto/ShipmentBookingDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const printContentRef = ref<InstanceType<typeof ShipmentBookingPrintContent> | null>(null);
const bulksRef = ref<InstanceType<typeof ShipmentBookingBulks> | null>(null);
const arrangeWarehouseFormRef = useTemplateRef<FormInstance>('arrangeWarehouseFormRef');
const detail = useDataDetail<ShipmentBookingDto>();
const isDeleting = ref(false);
const isConfirmingWarehoused = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isCancelling = ref(false);
const isArrangingWarehouse = ref(false);
const isEditingWarehouseFields = ref(false);
const arrangeWarehouseDialogVisible = ref(false);
const arrangeWarehouseForm = ref({
  warehouseNo: '',
  warehouseAddress: '',
});
const arrangeWarehouseRules: FormRules = {
  warehouseNo: [{ required: true, message: '请输入进仓编号', trigger: 'blur' }],
};

const canDelete = computed(() => !!detail.data?.$action?.delete);
const canConfirmWarehoused = computed(() => !!detail.data?.$action?.confirmWarehoused);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canArrangeWarehouse = computed(() => !!detail.data?.$action?.arrangeWarehouse);
const canLinkShipmentOrders = computed(() => !!detail.data?.$action?.linkShipmentOrders);
const canEditWarehouseFields = computed(() => !!detail.data?.$action?.editWarehouseFields);
const canCancel = computed(() => !!detail.data?.$action?.cancel);
const canEditMaterialPacking = computed(() => {
  const status = detail.data?.status;
  return status === 'WAREHOUSING' || status === 'WAREHOUSED' || status === 'COMPLETED';
});

const invoiceNosDisplay = computed({
  get: () => detail.data?.invoiceNos?.join(', ') ?? '',
  set: (val: string) => {
    if (detail.data) {
      detail.data.invoiceNos = val ? val.split(',').map(s => s.trim()).filter(s => s) : [];
    }
  },
});

const load = async () => {
  try {
    detail.startLoading();
    const data = await shipmentBookingApi.getById(props.id);
    detail.load(data);
    
    // 刷新成衣走货计划的分摊明细
    if (bulksRef.value) {
      await bulksRef.value.refreshFeeAllocations();
    }
  } finally {
    detail.finishLoading();
  }
};

const startEditWarehouseFields = () => {
  isEditingWarehouseFields.value = true;
};

const cancelEditWarehouseFields = () => {
  isEditingWarehouseFields.value = false;
  load();
};

const handleSaveWarehouseFields = async () => {
  try {
    detail.startWriting();
    const saved = await shipmentBookingApi.save(detail.data!);
    detail.merge(saved);
    isEditingWarehouseFields.value = false;
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？删除后将自动撤销关联的出运单');
  try {
    isDeleting.value = true;
    await shipmentBookingApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleConfirmWarehoused = async () => {
  await notifier.messageConfirm('确定确认已进仓？');
  try {
    isConfirmingWarehoused.value = true;
    const result = await shipmentBookingApi.confirmWarehoused(props.id);
    detail.merge(result);
    notifier.messageSuccess('确认进仓成功');
  } finally {
    isConfirmingWarehoused.value = false;
  }
};

const handleComplete = async () => {
  await notifier.messageConfirm('确定完成订舱？');
  try {
    isCompleting.value = true;
    const result = await shipmentBookingApi.complete(props.id);
    detail.merge(result);
    notifier.messageSuccess('订舱完成');
  } finally {
    isCompleting.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await shipmentBookingApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const handleCancel = async () => {
  await notifier.messageConfirm('确定退单？退单后出运单将可重新编辑。');
  try {
    isCancelling.value = true;
    await shipmentBookingApi.cancel(props.id);
    notifier.messageSuccess('已退单');
    await load();
  } catch (e) {
    notifier.messageError((e as Error)?.message || '退单失败');
  } finally {
    isCancelling.value = false;
  }
};

const handleArrangeWarehouse = () => {
  arrangeWarehouseForm.value = {
    warehouseNo: detail.data?.warehouseNo || '',
    warehouseAddress: detail.data?.warehouseAddress || '',
  };
  arrangeWarehouseDialogVisible.value = true;
};

const handleArrangeWarehouseDialogClose = () => {
  arrangeWarehouseDialogVisible.value = false;
};

const handleArrangeWarehouseSubmit = async () => {
  await arrangeWarehouseFormRef.value?.validate();
  try {
    isArrangingWarehouse.value = true;
    const result = await shipmentBookingApi.arrangeWarehouse(props.id, {
      warehouseNo: arrangeWarehouseForm.value.warehouseNo,
      warehouseAddress: arrangeWarehouseForm.value.warehouseAddress,
    });
    detail.merge(result);
    notifier.messageSuccess('安排进仓成功');
    handleArrangeWarehouseDialogClose();
  } finally {
    isArrangingWarehouse.value = false;
  }
};

const handlePrint = () => {
  printContentRef.value?.handlePrint();
};

onMounted(load);
</script>
