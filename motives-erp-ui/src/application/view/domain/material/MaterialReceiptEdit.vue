<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '采购收料单'">
      <template #meta>
        <div class="space-x-1">
          <span>{{ contract?.supplier?.shortName ?? '-' }}</span>
          <span>·</span>
          <span>{{ SysDictionary.MaterialCategory.findLabel(contract?.materialCategory) }}</span>
          <span>·</span>
          <span>{{ BizDictionary.Currency.findLabel(contract?.currency ?? '') }}</span>
        </div>
      </template>
      <template #stats>
        <hero-stat label="单据状态">
          <app-dict-render :dictionary="SysDictionary.MaterialReceiptStatus" :value="detail.data?.status" text/>
        </hero-stat>
        <hero-stat label="入库状态">
          <app-dict-render :dictionary="SysDictionary.MaterialReceiptReceiveStatus" :value="detail.data?.receiveStatus" text/>
        </hero-stat>
        <hero-stat label="开票状态">
          <app-dict-render :dictionary="SysDictionary.MaterialReceiptInvoiceStatus" :value="detail.data?.invoiceStatus" text/>
        </hero-stat>
        <hero-stat label="结算状态">
          <app-tag text v-if="detail.data?.isSettled" type="success">已结算</app-tag>
          <app-tag text v-else type="warning">未结算</app-tag>
        </hero-stat>
        <hero-stat label="运输责任">
          <app-tag type="primary" text>{{ detail.data?.isOwnTransport ? '我司' : '供应商' }}</app-tag>
        </hero-stat>
        <hero-stat label="出运状态" v-if="detail.data?.isOwnTransport">
          <app-dict-render :dictionary="SysDictionary.CompleteStatus" :value="detail.data?.shipmentStatus" text/>
        </hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button :disabled="!detail.data?.$action?.submit" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button :disabled="!canReceive" :icon="CircleCheck" :loading="detail.isWriting" type="success" @click="handleReceive">入库</el-button>
        <el-button :disabled="!detail.data?.$action?.revoke" :icon="Close" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
        <el-button :disabled="!detail.data?.$action?.delete" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">删除</el-button>
      </el-button-group>
    </template>

    <div class="space-y-1">
      <app-panel :icon="Document" title="收料信息">
        <template #buttons>
          <el-button v-if="canEdit && !isEditingReceipt" :icon="Edit" type="primary" @click="handleStartEditReceipt">编辑</el-button>
          <el-button v-if="isEditingReceipt" :icon="Close" @click="handleCancelEditReceipt">取消</el-button>
          <el-button v-if="isEditingReceipt" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSaveReceipt">保存</el-button>
        </template>
        <el-form :model="detail.data" class="pt-3 pr-6 grid grid-cols-3" label-width="7em">
          <el-form-item label="收料人" prop="receiver">
            <el-input v-model.trim="detail.data.receiver" :disabled="!isEditingReceipt" clearable maxlength="30" placeholder="请输入收料人"/>
          </el-form-item>
          <el-form-item label="批次" prop="batchDate">
            <el-date-picker v-model="detail.data.batchDate" :disabled="!isEditingReceipt" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="请选择批次日期"/>
          </el-form-item>
          <el-form-item label="运输责任" prop="isOwnTransport">
            <el-checkbox v-model="detail.data.isOwnTransport" :disabled="!isEditingReceipt">我司运输</el-checkbox>
          </el-form-item>
          <el-form-item label="备注" prop="remark" class="col-span-3">
            <el-input v-model.trim="detail.data.remark" :disabled="!isEditingReceipt" clearable maxlength="500" placeholder="请输入备注"/>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel :icon="Document" title="合同信息" :is-loading="contractLoading">
        <el-descriptions v-if="contract" :column="4" border label-width="8em">
          <el-descriptions-item label="合同编号">{{ contract.no }}</el-descriptions-item>
          <el-descriptions-item label="合同状态">
            <app-dict-render :dictionary="SysDictionary.PurchaseOrderStatus" :value="contract.status" text/>
          </el-descriptions-item>
          <el-descriptions-item label="供应商">{{ contract.supplier?.shortName }}</el-descriptions-item>
          <el-descriptions-item label="客户">{{ contract.customer?.shortName }}</el-descriptions-item>
          <el-descriptions-item label="物料类型">
            <app-dict-render :dictionary="SysDictionary.MaterialCategory" :value="contract.materialCategory" text/>
          </el-descriptions-item>
          <el-descriptions-item label="币种">{{ BizDictionary.Currency.findLabel(contract.currency ?? '') }}</el-descriptions-item>
          <el-descriptions-item label="含税总额">
            <span class="text-lg font-bold text-orange-600">{{ utils.formatter.money(contract.totalAmountWithTax, {currency: contract.currency}) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="税率">
            <app-tag v-if="contract.taxRate" type="danger" text>{{ contract.taxRate }}%</app-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item label="签订日期">{{ contract.signingDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="合同账期">{{ contract.paymentTerm }}</el-descriptions-item>
          <el-descriptions-item label="价格条款">{{ SysDictionary.Incoterms.findLabel(contract.incoterms) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="付款方式">{{ BizDictionary.PaymentMethod.findLabel(contract.paymentMethod) }}</el-descriptions-item>
          <el-descriptions-item label="合同结算">{{ SysDictionary.SettlementStatus.findLabel(contract.settlementStatus ?? '') || '-' }}</el-descriptions-item>
        </el-descriptions>
      </app-panel>

      <app-panel :icon="Document" title="采购项目" :is-loading="entriesGrid.isLoading">
        <el-table :data="entriesGrid.rows" border show-overflow-tooltip>
          <el-table-column label="合同行号" prop="id" width="80" align="center"/>
          <el-table-column label="供应商品号" prop="material.supplierArticle" width="140"/>
          <el-table-column label="客户品号" prop="material.customerArticle" width="140"/>
          <el-table-column label="品名" prop="material.invoiceName" min-width="150"/>
          <el-table-column label="颜色" prop="material.color" width="100"/>
          <el-table-column label="规格" prop="material.specification" width="120"/>
          <el-table-column label="成分" prop="material.composition" width="120"/>
          <el-table-column label="采购数量" width="120" align="right">
          <template #default="{row}">
            {{ fmtNum((row.purchaseQty ?? 0) * (row.material?.conversionRate ?? 1)) }} {{ getBaseUnit(row.material) }}
          </template>
        </el-table-column>
        <el-table-column label="结算数量" width="120" align="right">
          <template #default="{row}">
            {{ fmtNum(row.settledQty ?? 0) }} {{ getBaseUnit(row.material) }}
          </template>
        </el-table-column>
          <el-table-column label="收料情况" width="350" fixed="right">
            <template #default="{row}">
              <div class="flex items-center gap-2">
                <app-tag v-if="row.isCompleted" type="success" size="small">已完结</app-tag>
                <app-tag v-else type="warning" size="small">未完成</app-tag>
                <progress-line class="flex-1" :total="toNum(row.effectivePurchaseQty)" :value="toNum(row.settledQty)" warning-if-overflow/>
                <el-button-group size="small">
                  <el-button :disabled="row.isCompleted || !canEdit" :icon="Plus" type="primary" @click="handleOpenAddDialog(row)">收料</el-button>
                  <el-button v-if="row.isCompleted" :disabled="!canEdit" :icon="Close" @click="handleMarkEntryCompleted(row, false)">继续</el-button>
                  <el-button v-else :disabled="!canEdit" :icon="Check" type="success" @click="handleMarkEntryCompleted(row, true)">完结</el-button>
                </el-button-group>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>

      <material-receipt-items v-if="detail.data" :receipt="detail.data" @saved="handleItemsSaved"/>

      <app-panel v-if="detail.data?.deliveryInfos?.length" :icon="Document" title="发货信息">
        <template #buttons>
          <el-button :icon="Edit" type="primary" @click="handleOpenDeliveryDialog">编辑</el-button>
        </template>
        <el-table :data="detail.data.deliveryInfos" border size="small">
          <el-table-column label="收货工厂" prop="factoryName" width="150"/>
          <el-table-column label="发货地址" prop="deliveryAddress" min-width="200"/>
          <el-table-column label="联系人" prop="deliveryContact" width="120"/>
          <el-table-column label="联系电话" prop="deliveryPhone" width="130"/>
        </el-table>
      </app-panel>

      <material-receipt-notice v-if="detail.data" :receipt="detail.data"/>
    </div>

    <material-receipt-add-dialog
      ref="addDialogRef"
      :receipt-id="detail.data?.id"
      :entry="addDialog.currentEntry ?? undefined"
      @success="handleAddSuccess"/>

    <material-prepare-receipt-dialog
      ref="prepareDialogRef"
      :receipt-id="detail.data?.id"
      :entry="addDialog.currentEntry ?? undefined"
      @success="handleAddSuccess"/>

    <material-receipt-delivery-dialog
      ref="deliveryDialogRef"
      :receipt-id="detail.data?.id"
      :delivery-infos="detail.data?.deliveryInfos"
      @saved="handleDeliverySaved"/>
  </app-page>
</template>

<script lang="ts" setup>
import {computed, reactive, ref, watch} from "vue";
import {Check, CircleCheck, Close, Delete, Document, Edit, Plus} from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppTag from "@/framework/component/AppTag.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import ProgressLine from "@/application/view/common/ProgressLine.vue";
import MaterialReceiptItems from "./MaterialReceiptItems.vue";
import MaterialReceiptAddDialog from "./MaterialReceiptAddDialog.vue";
import MaterialPrepareReceiptDialog from "./MaterialPrepareReceiptDialog.vue";
import MaterialReceiptNotice from "./MaterialReceiptNotice.vue";
import MaterialReceiptDeliveryDialog from "./MaterialReceiptDeliveryDialog.vue";
import useDataDetail from "@/framework/util/useDataDetail";
import useDataGrid from "@/framework/util/useDataGrid";
import materialReceiptApi from "@/application/api/materialReceiptApi";
import purchaseOrderApi from "@/application/api/purchaseOrderApi";
import Notifier from "@/framework/util/Notifier";
import utils from "@/framework/util/Utils";
import appGridFormatter from "@/framework/component/AppGridFormatter";
import SysDictionary from "@/application/dictionary/SysDictionary";
import BizDictionary from "@/application/dictionary/BizDictionary";
import type {MaterialReceiptDto} from "@/application/model/dto/MaterialReceiptDto";
import type {PurchaseOrderDto} from "@/application/model/dto/PurchaseOrderDto";
import type {PurchaseOrderEntryDto} from "@/application/model/dto/PurchaseOrderEntryDto";
import MaterialReceiptStatus from "@/application/model/enums/MaterialReceiptStatus";
import MaterialReceiptReceiveStatus from "@/application/model/enums/MaterialReceiptReceiveStatus";

const props = defineProps<{id: number}>();
const emits = defineEmits(['saved', 'deleted']);

const detail = useDataDetail<MaterialReceiptDto>();
const entriesGrid = useDataGrid<PurchaseOrderEntryDto>();

const fmtNum = (v: number) => utils.formatter.number(v, {digits: 2});

const getBaseUnit = (material?: any) => {
  return BizDictionary.MaterialUnit.findLabel(material?.baseUnit) || material?.baseUnit || '-';
};

const contract = ref<PurchaseOrderDto | null>(null);
const contractLoading = ref(false);

const loadContract = async (contractId: number | undefined) => {
  if (contractId == null) {
    contract.value = null;
    return;
  }
  try {
    contractLoading.value = true;
    contract.value = await purchaseOrderApi.getById(contractId);
  } catch {
    contract.value = null;
  } finally {
    contractLoading.value = false;
  }
};

const canEdit = computed(() => detail.data?.$action?.edit);

const canReceive = computed(() => detail.data?.$action?.receive);

const isEditingReceipt = ref(false);
const receiptEditBackup = ref<{receiver?: string; batchDate?: string; isOwnTransport?: boolean; remark?: string} | null>(null);

const handleStartEditReceipt = () => {
  receiptEditBackup.value = {
    receiver: detail.data?.receiver,
    batchDate: detail.data?.batchDate,
    isOwnTransport: detail.data?.isOwnTransport,
    remark: detail.data?.remark
  };
  isEditingReceipt.value = true;
};

const handleCancelEditReceipt = () => {
  if (receiptEditBackup.value && detail.data) {
    detail.data.receiver = receiptEditBackup.value.receiver;
    detail.data.batchDate = receiptEditBackup.value.batchDate;
    detail.data.isOwnTransport = receiptEditBackup.value.isOwnTransport;
    detail.data.remark = receiptEditBackup.value.remark;
  }
  receiptEditBackup.value = null;
  isEditingReceipt.value = false;
};

const addDialogRef = ref<InstanceType<typeof MaterialReceiptAddDialog>>();
const prepareDialogRef = ref<InstanceType<typeof MaterialPrepareReceiptDialog>>();
const deliveryDialogRef = ref<InstanceType<typeof MaterialReceiptDeliveryDialog>>();

const addDialog = reactive({
  currentEntry: null as PurchaseOrderEntryDto | null
});

const toNum = (v: unknown): number => {
  if (v == null || v === '') return 0;
  const n = Number(v);
  return Number.isFinite(n) ? n : 0;
};

const load = async () => {
  try {
    detail.startLoading();
    const data = await materialReceiptApi.getById(props.id);
    detail.load(data);
  } finally {
    detail.finishLoading();
  }
};

const loadEntries = async () => {
  if (!detail.data?.purchaseOrderId) {
    entriesGrid.updateRows([]);
    return;
  }
  try {
    entriesGrid.startLoading();
    const entries = await purchaseOrderApi.listEntries(detail.data.purchaseOrderId);
    entriesGrid.updateRows(entries || []);
  } finally {
    entriesGrid.finishLoading();
  }
};

const handleItemsSaved = async () => {
  await load();
};

watch(
  () => [detail.data?.purchaseOrderId, detail.data?.version] as const,
  async ([purchaseOrderId]) => {
    if (!purchaseOrderId) {
      contract.value = null;
      entriesGrid.updateRows([]);
      return;
    }
    await Promise.all([loadContract(purchaseOrderId), loadEntries()]);
  },
  {immediate: true}
);

const handleSaveReceipt = async () => {
  if (!detail.data?.id) return;
  try {
    detail.startWriting();
    const saved = await materialReceiptApi.save({
      id: detail.data.id,
      orderNo: detail.data.orderNo,
      receiver: detail.data.receiver,
      batchDate: detail.data.batchDate,
      isOwnTransport: detail.data.isOwnTransport,
      remark: detail.data.remark
    });
    detail.merge(saved);
    receiptEditBackup.value = null;
    isEditingReceipt.value = false;
    Notifier.messageSuccess('收料信息已保存');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  await Notifier.messageConfirm('确认删除该收料单吗？');
  try {
    detail.startWriting();
    await materialReceiptApi.delete(detail.data!.id!);
    Notifier.messageSuccess('收料单删除成功');
    emits('deleted');
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  await Notifier.messageConfirm('确认提交该收料单吗？');
  try {
    detail.startWriting();
    const saved = await materialReceiptApi.submit(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('收料单已提交');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  await Notifier.messageConfirm('确认撤销该收料单吗？');
  try {
    detail.startWriting();
    const saved = await materialReceiptApi.revoke(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('收料单已撤销');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleReceive = async () => {
  await Notifier.messageConfirm('确认入库该收料单吗？');
  try {
    detail.startWriting();
    const saved = await materialReceiptApi.receive(detail.data!.id!);
    detail.merge(saved);
    Notifier.messageSuccess('收料单已入库');
    emits('saved');
  } finally {
    detail.finishWriting();
  }
};

const handleMarkEntryCompleted = async (entry: PurchaseOrderEntryDto, completed: boolean) => {
  if (!entry.id) return;
  await Notifier.messageConfirm(completed ? '确认标记该合同条目为收料完成吗？标记后将无法继续收料。' : '确认取消收料完成标记吗？');
  try {
    detail.startWriting();
    await purchaseOrderApi.markEntryCompleted(entry.id, completed);
    await loadEntries();
    Notifier.messageSuccess('操作成功');
  } finally {
    detail.finishWriting();
  }
};

const handleOpenAddDialog = (entry: PurchaseOrderEntryDto) => {
  addDialog.currentEntry = entry;
  const purpose = contract.value?.purpose;
  if (purpose === 'PREPARE') {
    prepareDialogRef.value?.open(entry);
  } else {
    addDialogRef.value?.open(entry);
  }
};

const handleAddSuccess = async () => {
  await load();
  emits('saved');
};

const handleOpenDeliveryDialog = () => {
  deliveryDialogRef.value?.open();
};

const handleDeliverySaved = async () => {
  await load();
  emits('saved');
};

load();
</script>
