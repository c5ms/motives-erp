<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady">
    <hero-header :title="detail.data?.no">
      <template #meta>
        <div class="space-x-1"><span>{{ detail.data?.companyVo?.shortName ?? '-' }}</span><span>·</span><span>{{ SysDictionary.BusinessMode.findLabel(detail.data?.businessMode) }}</span></div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.MaterialExportOrderStatus" :value="detail.data?.status" />
        </hero-stat>
        <hero-stat label="订舱进展">
          <app-dict-render :dictionary="SysDictionary.BookingProgress" :value="detail.data?.bookingProgress" />
        </hero-stat>
        <hero-stat label="报关进展">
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
        <el-button :disabled="!canApplyForCustoms" :icon="DocumentAdd" :loading="isApplyingForCustoms" type="primary" @click="handleApplyForCustoms">申请报关</el-button>
        <el-button :disabled="!canApplyForBooking" :icon="DocumentAdd" type="primary" @click="handleApplyForBooking">申请订舱</el-button>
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
        <el-form ref="formRef" :model="detail.data" label-width="8em">
          <div class="grid grid-cols-4">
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
          <div class="grid grid-cols-4">
            <el-form-item label="发票号" prop="invoiceNo" class="col-span-3">
              <el-input v-model="detail.data!.invoiceNo" :disabled="!detail.isEditing || !canEdit" />
            </el-form-item>
            <el-form-item label="装柜号" prop="loadingNo">
              <el-input v-model="detail.data!.loadingNo" :disabled="!detail.isEditing || !canEdit" />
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
          <el-descriptions-item label="订舱委托号">{{ detail.data.bookingVo.no ?? '-' }}</el-descriptions-item>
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
          <el-descriptions-item label="委托编号">{{ detail.data.exportOrderVo.no ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="出口状态">
            <app-dict-render :dictionary="SysDictionary.ExportOrderStatus" :value="detail.data.exportOrderVo.status" />
          </el-descriptions-item>
          <el-descriptions-item label="船期">{{ detail.data.exportOrderVo.shipDate ?? '-' }}</el-descriptions-item>
          <el-descriptions-item label="总毛重">{{ detail.data.exportOrderVo.totalGrossWeight ? utils.formatter.number(detail.data.exportOrderVo.totalGrossWeight, {digits: 3}) + ' KG' : '-' }}</el-descriptions-item>
          <el-descriptions-item label="总体积">{{ detail.data.exportOrderVo.totalVolume ? utils.formatter.number(detail.data.exportOrderVo.totalVolume, {digits: 3}) + ' M³' : '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>
      <material-export-order-materials v-if="detail.data?.id" :order-id="detail.data.id" :order="detail.data" @updated="load" />
      <material-export-order-packing v-if="detail.data?.id" :order-id="detail.data.id" :order="detail.data" />
    </div>
  </app-page>

  <el-dialog v-model="bookingDialogVisible" title="创建订舱委托" width="600px" @close="handleBookingClose">
    <el-form ref="bookingFormRef" :model="bookingForm" :rules="bookingRules" label-width="6em">
      <el-divider content-position="left">港口信息</el-divider>
      <div class="grid grid-cols-2 gap-x-4">
        <el-form-item label="启运港" prop="portOfLoading">
          <app-dict-select v-model="bookingForm.portOfLoading" :dictionary="BizDictionary.Port" clearable placeholder="请选择启运港" />
        </el-form-item>
        <el-form-item label="目的港" prop="portOfDestination">
          <app-dict-select v-model="bookingForm.portOfDestination" :dictionary="BizDictionary.Port" clearable placeholder="请选择目的港" />
        </el-form-item>
      </div>
      <el-divider content-position="left">收货方信息</el-divider>
      <el-form-item label="收货方" prop="consignee">
        <el-input v-model="bookingForm.consignee" clearable placeholder="请输入收货方名称" />
      </el-form-item>
      <el-form-item label="收货方英文" prop="consigneeEn">
        <el-input v-model="bookingForm.consigneeEn" clearable placeholder="请输入收货方英文名称" />
      </el-form-item>
      <el-form-item label="收货方地址" prop="consigneeAddress">
        <el-input v-model="bookingForm.consigneeAddress" clearable placeholder="请输入收货方地址" />
      </el-form-item>
      <el-form-item label="通知方" prop="notifier">
        <el-input v-model="bookingForm.notifier" type="textarea" :rows="2" placeholder="请输入通知方信息" />
      </el-form-item>
      <el-divider content-position="left">装箱信息</el-divider>
      <div class="grid grid-cols-3">
        <el-form-item label="箱型" prop="containerType">
          <el-input v-model="bookingForm.containerType" clearable placeholder="如 40HQ、20GP" />
        </el-form-item>
        <el-form-item label="箱量" prop="containerQuantity">
          <el-input v-model="bookingForm.containerQuantity" type="number" :min="1" placeholder="请输入箱量" />
        </el-form-item>
        <el-form-item label="箱装" prop="containerMode">
          <app-dict-select v-model="bookingForm.containerMode" :dictionary="SysDictionary.ContainerMode" clearable placeholder="整箱/拼箱" />
        </el-form-item>
      </div>
      <el-divider content-position="left">备注</el-divider>
      <el-form-item label="订舱说明" prop="bookingInstruction">
        <el-input v-model.trim="bookingForm.bookingInstruction" clearable maxlength="500" placeholder="请输入订舱说明" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="bookingDialogVisible = false">取消</el-button>
      <el-button :loading="isBookingCreating" type="primary" @click="handleBookingSubmit">确认创建订舱委托</el-button>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed, onMounted, ref, useTemplateRef } from 'vue';
import { Check, Close, Delete, DocumentAdd, Edit, RefreshLeft } from '@element-plus/icons-vue';
import type { FormInstance, FormRules } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import HeroHeader from '@/application/view/common/HeroHeader.vue';
import HeroStat from '@/application/view/common/HeroStat.vue';
import CompanySelect from '@/application/view/support/select/CompanySelect.vue';
import CustomerSelectV2 from '@/application/view/support/select/CustomerSelectV2.vue';
import FactorySelectV2 from '@/application/view/support/select/FactorySelectV2.vue';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import notifier from '@/framework/util/Notifier.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import utils from '@/framework/util/Utils.ts';
import materialExportOrderApi from '@/application/api/materialExportOrderApi.ts';
import shipmentBookingApi from '@/application/api/shipmentBookingApi.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import MaterialExportOrderMaterials from '@/application/view/domain/delivery/MaterialExportOrderMaterials.vue';
import MaterialExportOrderPacking from '@/application/view/domain/delivery/MaterialExportOrderPacking.vue';
import type { MaterialExportOrderDto } from '@/application/model/dto/MaterialExportOrderDto';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ deleted: [] }>();

const formRef = ref<FormInstance>();
const detail = useDataDetail<MaterialExportOrderDto>();
const isDeleting = ref(false);
const isCompleting = ref(false);
const isRevoking = ref(false);
const isGeneratingReceipts = ref(false);
const isApplyingForCustoms = ref(false);
const isBookingCreating = ref(false);
const bookingDialogVisible = ref(false);
const bookingFormRef = useTemplateRef<FormInstance>('bookingFormRef');

const canEdit = computed(() => !!detail.data?.$action?.edit);
const canDelete = computed(() => !!detail.data?.$action?.delete);
const canApplyForCustoms = computed(() => !!detail.data?.$action?.applyForCustoms);
const canComplete = computed(() => !!detail.data?.$action?.complete);
const canRevoke = computed(() => !!detail.data?.$action?.revoke);
const canApplyForBooking = computed(() => !!detail.data?.$action?.applyForBooking);
const canCreateReceipt = computed(() => !!detail.data?.$action?.createReceipt);
const canActivateBooking = computed(() => !!detail.data?.$action?.activateBooking);
const canActivateExport = computed(() => !!detail.data?.$action?.activateExport);
const isActivatingBooking = ref(false);
const isActivatingExport = ref(false);

const bookingForm = ref({
  portOfLoading: undefined as string | undefined,
  portOfDestination: undefined as string | undefined,
  consignee: undefined as string | undefined,
  consigneeEn: undefined as string | undefined,
  consigneeAddress: undefined as string | undefined,
  notifier: undefined as string | undefined,
  containerType: undefined as string | undefined,
  containerQuantity: undefined as number | undefined,
  containerMode: undefined as string | undefined,
  bookingInstruction: ''
});

const bookingRules: FormRules = {
  bookingInstruction: [{ required: true, message: '请输入订舱说明', trigger: 'blur' }]
};

const load = async () => {
  try {
    detail.startLoading();
    detail.load(await materialExportOrderApi.getById(props.id));
  } finally {
    detail.finishLoading();
  }
};
const handleSave = async () => {
  try {
    detail.startWriting();
    detail.merge(await materialExportOrderApi.save(detail.data!));
    detail.endEdit();
    notifier.messageSuccess('保存成功');
  } catch (e) {
    notifier.messageError((e as Error).message || '保存失败');
  } finally {
    detail.finishWriting();
  }
};
const handleCancelEdit = () => detail.cancelEdit();
const handleDelete = async () => {
  await notifier.messageConfirm('确定删除？');
  try {
    isDeleting.value = true;
    await materialExportOrderApi.delete(props.id);
    notifier.messageSuccess('删除成功');
    emit('deleted');
  } finally {
    isDeleting.value = false;
  }
};
const handleApplyForCustoms = async () => {
  await notifier.messageConfirm('确定申请报关？将创建出口委托移交关务处理。');
  try {
    isApplyingForCustoms.value = true;
    await materialExportOrderApi.applyForCustoms(props.id);
    notifier.messageSuccess('已申请报关，出口委托已创建');
    load();
  } catch (e) {
    notifier.messageError((e as Error).message || '申请失败');
  } finally {
    isApplyingForCustoms.value = false;
  }
};
const handleComplete = async () => {
  await notifier.messageConfirm('确定完成？审核复出口物料是否已分配手册项号');
  try {
    isCompleting.value = true;
    detail.merge(await materialExportOrderApi.complete(props.id));
    notifier.messageSuccess('已完成');
  } finally {
    isCompleting.value = false;
  }
};
const handleRevoke = async () => {
  await notifier.messageConfirm('确定撤销？');
  try {
    isRevoking.value = true;
    detail.merge(await materialExportOrderApi.revoke(props.id));
    notifier.messageSuccess('已撤销');
  } finally {
    isRevoking.value = false;
  }
};
const handleApplyForBooking = () => {
  bookingForm.value = {
    portOfLoading: undefined,
    portOfDestination: undefined,
    consignee: undefined,
    consigneeEn: undefined,
    consigneeAddress: undefined,
    notifier: undefined,
    containerType: undefined,
    containerQuantity: undefined,
    containerMode: undefined,
    bookingInstruction: ''
  };
  fillConsigneeDefaults();
  bookingDialogVisible.value = true;
};

const fillConsigneeDefaults = () => {
  const order = detail.data;
  if (!order) return;
  if (order.consigneeType === 'CUSTOMER' && order.consigneeCustomerVo) {
    bookingForm.value.consignee = order.consigneeCustomerVo.shortName || '';
    bookingForm.value.consigneeEn = order.consigneeCustomerVo.nameEn || '';
    bookingForm.value.consigneeAddress = order.consigneeCustomerVo.addressEn || '';
  } else if (order.consigneeType === 'FACTORY' && order.consigneeFactoryVo) {
    bookingForm.value.consignee = order.consigneeFactoryVo.shortName || '';
    bookingForm.value.consigneeEn = (order.consigneeFactoryVo as any).nameEn || '';
    bookingForm.value.consigneeAddress = (order.consigneeFactoryVo as any).addressEn || '';
  }
};

const handleBookingClose = () => {
  bookingDialogVisible.value = false;
};

const handleBookingSubmit = async () => {
  await bookingFormRef.value?.validate();
  try {
    isBookingCreating.value = true;
    const result = await materialExportOrderApi.createBooking({
      bulkShipmentOrderId: props.id,
      bookingInstruction: bookingForm.value.bookingInstruction,
      containerType: bookingForm.value.containerType,
      containerQuantity: bookingForm.value.containerQuantity,
      containerMode: bookingForm.value.containerMode,
      portOfLoading: bookingForm.value.portOfLoading,
      portOfDestination: bookingForm.value.portOfDestination,
      consignee: bookingForm.value.consignee,
      consigneeEn: bookingForm.value.consigneeEn,
      consigneeAddress: bookingForm.value.consigneeAddress,
      notifier: bookingForm.value.notifier
    });
    detail.merge({ bookingVo: { id: result.id, no: result.no, status: result.status } as any });
    bookingDialogVisible.value = false;
    notifier.messageSuccess('创建订舱委托成功');
    load();
  } catch (e) {
    notifier.messageError((e as Error).message || '创建失败');
  } finally {
    isBookingCreating.value = false;
  }
};

const handleCreateReceipt = async () => {
  await notifier.messageConfirm('确定从当前物料出口单生成物料收料单？');
  try {
    isGeneratingReceipts.value = true;
    const result = await materialExportOrderApi.generateReceipts(props.id);
    notifier.messageSuccess(`已生成 ${result.length} 张收料单`);
  } catch (e) {
    notifier.messageError((e as Error).message || '生成失败');
  } finally {
    isGeneratingReceipts.value = false;
  }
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
