<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1">
          <span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.BusinessMode.findLabel(detail.data?.businessMode) }}</span>
          <span>·</span>
          <span>{{ SysDictionary.DeliveryType.findLabel(detail.data?.goodType) }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.ShipmentOrderStatus" :value="detail.data?.status" />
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
        <el-button :disabled="!canCreateBooking" :icon="DocumentAdd" type="primary" @click="handleCreateBooking">出运订舱</el-button>
        <el-button :disabled="!canCreateExportOrder" :icon="DocumentAdd" type="primary" @click="handleCreateExportOrder">出口报关</el-button>
        <el-button :disabled="!canCreateReceipt" :icon="DocumentAdd" :loading="isGeneratingReceipts" type="primary" @click="handleCreateReceipt">生成收料单</el-button>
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
              <el-form-item v-if="detail.data?.buyerType === 'CUSTOMER'" label="买方客户" prop="buyerCustomerId">
                <customer-select-v2 v-model="detail.data!.buyerCustomerId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item v-if="detail.data?.buyerType === 'COMPANY'" label="买方主体" prop="buyerCompanyId">
                <company-select v-model="detail.data!.buyerCompanyId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item v-if="detail.data?.buyerType === 'FACTORY'" label="买方工厂" prop="buyerFactoryId">
                <factory-select-v2 v-model="detail.data!.buyerFactoryId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item v-if="detail.data?.consigneeType === 'CUSTOMER'" label="收货客户" prop="consigneeCustomerId">
                <customer-select-v2 v-model="detail.data!.consigneeCustomerId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item v-if="detail.data?.consigneeType === 'FACTORY'" label="收货工厂" prop="consigneeFactoryId">
                <factory-select-v2 v-model="detail.data!.consigneeFactoryId" :disabled="!detail.isEditing || !canEdit" />
              </el-form-item>
              <el-form-item label="最终客户" prop="finalCustomerId">
                <customer-select-v2 v-model="detail.data!.finalCustomerId" :disabled="!detail.isEditing || !canEdit" />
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
        <el-descriptions :column="12" border label-width="8em" direction="vertical">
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
          <el-descriptions-item label="箱型">{{ detail.data.bookingVo.containerType ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="箱量">{{ detail.data.bookingVo.containerQuantity ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="到仓日期">{{ detail.data.bookingVo.warehouseDate ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="进仓编号">{{ detail.data.bookingVo.warehouseNo ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="进仓地址" :span="2">{{ detail.data.bookingVo.warehouseAddress ?? '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel v-if="detail.data?.exportOrderVo" title="关联出口单信息">
        <el-descriptions :column="12" border label-width="8em" direction="vertical">
          <el-descriptions-item label="委托编号">
            {{ detail.data.exportOrderVo.no ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="出口状态">
            <app-dict-render :dictionary="SysDictionary.ExportOrderStatus" :value="detail.data.exportOrderVo.status" />
          </el-descriptions-item>
          <el-descriptions-item label="货物类型">
            <app-dict-render :dictionary="SysDictionary.DeliveryType" :value="detail.data.exportOrderVo.goodType" />
          </el-descriptions-item>
          <el-descriptions-item label="船期">
            {{ detail.data.exportOrderVo.shipDate ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="相关发票" :span="2">
            {{ detail.data.exportOrderVo.invoiceNos?.join('/') ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总毛重">
            {{ detail.data.exportOrderVo.totalGrossWeight ? utils.formatter.number(detail.data.exportOrderVo.totalGrossWeight, {digits: 3}) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总净重">
            {{ detail.data.exportOrderVo.totalNetWeight ? utils.formatter.number(detail.data.exportOrderVo.totalNetWeight, {digits: 3}) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总箱数">
            {{ detail.data.exportOrderVo.totalCarton ?? '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总体积">
            {{ detail.data.exportOrderVo.totalVolume ? utils.formatter.number(detail.data.exportOrderVo.totalVolume, {digits: 3}) : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="总价值">
            {{ detail.data.exportOrderVo.totalValue ? utils.formatter.number(detail.data.exportOrderVo.totalValue, {digits: 2}) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <shipment-order-goods v-if="detail.data?.id && detail.data?.goodType === 'MATERIAL'" :can-edit-estimated="canEditGoods" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />

      <shipment-order-materials v-if="detail.data?.id && detail.data?.goodType === 'MATERIAL'" :order="detail.data" :order-id="detail.data.id" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />

      <shipment-order-bulks v-if="detail.data?.id && detail.data?.goodType === 'BULK'" :order-id="detail.data.id" :order="detail.data" :can-edit="canEditBulks" @updated="(dto: ShipmentOrderDto) => detail.merge(dto)" />
    </div>

    <create-booking-dialog ref="createBookingDialogRef" :shipment-order-id="detail.data?.id" :shipment-order="detail.data" @success="handleCreateBookingSuccess" />
    <create-export-order-dialog ref="createExportOrderDialogRef" :shipment-order-id="detail.data?.id" :shipment-order="detail.data" @success="handleCreateExportOrderSuccess" />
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
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import ShipmentOrderGoods from '@/application/view/domain/delivery/ShipmentOrderMaterialPacking.vue';
import ShipmentOrderMaterials from '@/application/view/domain/delivery/ShipmentOrderMaterials.vue';
import ShipmentOrderBulks from '@/application/view/domain/delivery/ShipmentOrderBulks.vue';
import CreateBookingDialog from '@/application/view/domain/delivery/CreateBookingDialog.vue';
import CreateExportOrderDialog from '@/application/view/domain/delivery/CreateExportOrderDialog.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import utils from '@/framework/util/Utils.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import shipmentOrderApi from '@/application/api/shipmentOrderApi.ts';
import type { ShipmentOrderDto } from '@/application/model/dto/ShipmentOrderDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = useTemplateRef<FormInstance>('formRef');
const createBookingDialogRef = useTemplateRef<InstanceType<typeof CreateBookingDialog>>('createBookingDialogRef');
const createExportOrderDialogRef = useTemplateRef<InstanceType<typeof CreateExportOrderDialog>>('createExportOrderDialogRef');
const detail = useDataDetail<ShipmentOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isGeneratingReceipts = ref(false);

const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canEditGoods = computed(() => !!detail.data?.$action?.editGoods);
const canEditBulks = computed(() => !!detail.data?.$action?.editBulks);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canCreateBooking = computed(() => !!detail.data?.$action?.createBooking);
const canCreateExportOrder = computed(() => !!detail.data?.$action?.createExportOrder);
const canCreateReceipt = computed(() => !!detail.data?.$action?.createReceipt);

const load = async () => {
  try {
    detail.startLoading();
    const data = await shipmentOrderApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const handleSave = async () => {
  await formRef.value?.validate();
  try {
    detail.startWriting();
    const saved = await shipmentOrderApi.save(detail.data!);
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
    await shipmentOrderApi.delete(props.id);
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
    const result = await shipmentOrderApi.complete(props.id);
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
    const result = await shipmentOrderApi.revoke(props.id);
    detail.merge(result);
    notifier.messageSuccess('撤销成功');
  } finally {
    isRevoking.value = false;
  }
};

const handleCreateReceipt = async () => {
  await notifier.messageConfirm('确定从当前出货单生成物料收料单？');
  try {
    isGeneratingReceipts.value = true;
    const result = await shipmentOrderApi.generateReceipts(props.id);
    notifier.messageSuccess(`已生成 ${result.length} 张收料单`);
  } finally {
    isGeneratingReceipts.value = false;
  }
};

const handleCreateBooking = () => {
  createBookingDialogRef.value?.open();
};

const handleCreateBookingSuccess = async () => {
  await load();
};

const handleCreateExportOrder = () => {
  createExportOrderDialogRef.value?.open();
};

const handleCreateExportOrderSuccess = async () => {
  await load();
};

onMounted(load);
</script>
