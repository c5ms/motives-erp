<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.BusinessMode.findLabel(detail.data?.businessMode) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.BulkShipmentOrderStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="订舱进展">
          <app-dict-render :dictionary="SysDictionary.BookingProgress" :value="detail.data?.bookingProgress" />
        </hero-stat>
        <hero-stat label="出口进展">
          <app-dict-render :dictionary="SysDictionary.ExportProgress" :value="detail.data?.exportProgress" />
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!canDelete" :icon="Delete" :loading="isDeleting" type="danger" @click="handleDelete">删除</el-button>
        <el-button :disabled="!canComplete" :icon="Check" :loading="isCompleting" type="success" @click="handleComplete">完成</el-button>
        <el-button :disabled="!canRevoke" :icon="RefreshLeft" :loading="isRevoking" type="warning" @click="handleRevoke">撤销</el-button>
      </el-button-group>
      <el-button-group>
        <el-button :disabled="!canApplyForBooking" :icon="DocumentAdd" type="primary" @click="handleApplyForBooking">申请订舱</el-button>
        <el-button :disabled="!canApplyForCustoms" :icon="DocumentAdd" type="primary" @click="handleApplyForCustoms">申请报关</el-button>
      </el-button-group>
    </template>

    <div class="space-y-2">
      <app-panel title="基本信息">
        <template #buttons>
          <el-button v-if="!detail.isEditing && detail.data?.$action?.edit" :icon="Edit" @click="detail.startEdit()">编辑</el-button>
          <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="primary" @click="handleSave">保存</el-button>
          <el-button v-if="detail.isEditing" :icon="Close" @click="handleCancelEdit">取消</el-button>
        </template>

          <el-form ref="formRef" :model="detail.data" class="pr-24" label-width="8em">
            <div class="grid grid-cols-4 ">
              <el-form-item label="出货账户" prop="companyId">
                <company-select v-model="detail.data!.companyId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="国外买方" prop="overseasBuyerCompanyId">
                <company-select v-model="detail.data!.overseasBuyerCompanyId" :disabled="!detail.isEditing || !canEdit" clearable />
              </el-form-item>
              <el-form-item label="客户" prop="customerId">
                <customer-select-v2 v-model="detail.data!.customerId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="贸易条款" prop="incoterms">
                <app-dict-select v-model="detail.data!.incoterms" :dictionary="SysDictionary.Incoterms" clearable :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="付款方式" prop="paymentMethod">
                <app-dict-select v-model="detail.data!.paymentMethod" :dictionary="BizDictionary.PaymentMethod" clearable :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="出货日期" prop="shipmentDate">
                <el-date-picker v-model="detail.data!.shipmentDate" type="date" value-format="YYYY-MM-DD" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="运输方式" prop="transportType">
                <app-dict-select v-model="detail.data!.transportType" :dictionary="SysDictionary.TransportType" clearable :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>

            </div>
              <div class="grid grid-cols-4 ">
                <el-form-item label="走货发票号" prop="invoiceNo" class="col-span-3">
                  <el-input v-model="detail.data!.invoiceNo" :disabled="!detail.isEditing || !canEdit" />
                </el-form-item>

                <el-form-item label="备注" prop="remark" class="col-span-3">
                  <el-input v-model="detail.data!.remark" type="textarea" :rows="2" :disabled="!detail.isEditing || !canEdit" />
                </el-form-item>
              </div>
        </el-form>
      </app-panel>

      <app-panel v-if="detail.data?.bookingVo" title="关联订舱单信息">
        <template #buttons>
          <el-button :disabled="!canActivateBooking" :icon="RefreshLeft" :loading="isActivatingBooking" size="small" type="warning" @click="handleActivateBooking">恢复出运委托</el-button>
        </template>
        <el-descriptions :column="8" border label-width="8em" direction="vertical">
          <el-descriptions-item label="订舱委托号">
            {{ detail.data.bookingVo.no }}
          </el-descriptions-item>
          <el-descriptions-item label="订舱状态">
            <app-dict-render :dictionary="SysDictionary.ShipmentBookingStatus" :value="detail.data.bookingVo.status" />
          </el-descriptions-item>
          <el-descriptions-item label="启运港">
            <app-dict-render v-if="detail.data.bookingVo.portOfLoading" :dictionary="BizDictionary.Port" :value="detail.data.bookingVo.portOfLoading" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="目的港">
            <app-dict-render v-if="detail.data.bookingVo.portOfDestination" :dictionary="BizDictionary.Port" :value="detail.data.bookingVo.portOfDestination" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="运输方式">
            <app-dict-render v-if="detail.data.bookingVo.transportType" :dictionary="SysDictionary.TransportType" :value="detail.data.bookingVo.transportType" />
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="箱型/箱量">
            {{ [detail.data.bookingVo.containerType, detail.data.bookingVo.containerQuantity].filter(Boolean).join(' × ') || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel v-if="detail.data?.exportOrderVo" title="关联出口单信息">
        <template #buttons>
          <el-button :disabled="!canActivateExport" :icon="RefreshLeft" :loading="isActivatingExport" size="small" type="warning" @click="handleActivateExport">恢复报关委托</el-button>
        </template>
        <el-descriptions :column="8" border label-width="8em" direction="vertical">
          <el-descriptions-item label="委托编号">
            {{ detail.data.exportOrderVo.no ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="出口状态">
            <app-dict-render :dictionary="SysDictionary.ExportOrderStatus" :value="detail.data.exportOrderVo.status" />
          </el-descriptions-item>
          <el-descriptions-item label="船期">
            {{ detail.data.exportOrderVo.shipDate ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总毛重">
            {{ detail.data.exportOrderVo.totalGrossWeight ? utils.formatter.number(detail.data.exportOrderVo.totalGrossWeight, {digits: 3}) + ' KG' : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总体积">
            {{ detail.data.exportOrderVo.totalVolume ? utils.formatter.number(detail.data.exportOrderVo.totalVolume, {digits: 3}) + ' M³' : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <bulk-shipment-order-bulks v-if="detail.data?.id" :order-id="detail.data.id" :order="detail.data" :can-edit="canEditBulks" @updated="(dto: BulkShipmentOrderDto) => detail.merge(dto)" />
    
    </div>

    <create-booking-dialog ref="createBookingDialogRef" :bulk-shipment-order-id="detail.data?.id" :shipment-order="detail.data" @success="handleApplyForBookingSuccess" />
    <create-export-order-dialog ref="createExportOrderDialogRef" :bulk-shipment-order-id="detail.data?.id" :shipment-order="detail.data" @success="handleApplyForCustomsSuccess" />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, DocumentAdd, Edit, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import BulkShipmentOrderBulks from '@/application/view/domain/delivery/BulkShipmentOrderBulks.vue';
import CreateBookingDialog from '@/application/view/domain/delivery/CreateBookingDialog.vue';
import CreateExportOrderDialog from '@/application/view/domain/delivery/CreateExportOrderDialog.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import utils from '@/framework/util/Utils.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import bulkShipmentOrderApi from '@/application/api/bulkShipmentOrderApi.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { BulkShipmentOrderDto } from '@/application/model/dto/BulkShipmentOrderDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const createBookingDialogRef = useTemplateRef<InstanceType<typeof CreateBookingDialog>>('createBookingDialogRef');
const createExportOrderDialogRef = useTemplateRef<InstanceType<typeof CreateExportOrderDialog>>('createExportOrderDialogRef');
const detail = useDataDetail<BulkShipmentOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canEditBulks = computed(() => !!detail.data?.$action?.editBulks);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canApplyForBooking = computed(() => !!detail.data?.$action?.applyForBooking);
const canApplyForCustoms = computed(() => !!detail.data?.$action?.applyForCustoms);
const canActivateBooking = computed(() => !!detail.data?.$action?.activateBooking);
const canActivateExport = computed(() => !!detail.data?.$action?.activateExport);
const isActivatingBooking = ref(false);
const isActivatingExport = ref(false);

const load = async () => {
  try {
    detail.startLoading();
    const data = await bulkShipmentOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await bulkShipmentOrderApi.save(detail.data!);
    detail.merge(saved);
    detail.endEdit();
    notifier.messageSuccess('保存成功');
  } finally {
    detail.finishWriting();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
};

const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？');
  try {
    isDeleting.value = true;
    await bulkShipmentOrderApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};

const handleComplete = async () => {
  await notifier.messageConfirm('确定完成？');
  try {
    isCompleting.value = true;
    const result = await bulkShipmentOrderApi.complete(props.id);
    detail.merge(result);
    notifier.messageSuccess('完成成功');
  } finally {
    isCompleting.value = false;
  }
};

const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    const result = await bulkShipmentOrderApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const handleApplyForBooking = () => {
  createBookingDialogRef.value?.open();
};

const handleApplyForBookingSuccess = async () => {
  await load();
};

const handleApplyForCustoms = () => {
  createExportOrderDialogRef.value?.open();
};

const handleApplyForCustomsSuccess = async () => {
  await load();
};

const handleActivateBooking = async () => {
  if (!detail.data?.bookingId) return;
  try {
    isActivatingBooking.value = true;
    await shipmentBookingApi.activate(detail.data.bookingId);
    notifier.messageSuccess('订舱已重新激活');
    await load();
  } finally {
    isActivatingBooking.value = false;
  }
};

const handleActivateExport = async () => {
  if (!detail.data?.exportOrderVo?.id) return;
  try {
    isActivatingExport.value = true;
    await exportOrderApi.activate(detail.data.exportOrderVo.id);
    notifier.messageSuccess('报关已重新激活');
    await load();
  } finally {
    isActivatingExport.value = false;
  }
};

onMounted(load);
</script>
