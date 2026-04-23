<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <hero-header :title="detail.data?.no ?? '对开登记单'">
      <template #meta>
        <div class="space-x-1">
          <template v-if="isNewRecord && canEdit">
            <company-select
              v-model="detail.data.companyId"
              class="w-[180px]"
              size="small"
              @select="onCompanySelect"
            />
            <factory-select-v2
              v-model="detail.data.paymentFactoryId"
              class="w-[180px]"
              size="small"
            />
          </template>
          <template v-else>
            <span>{{ detail.data?.company?.shortName ?? '-' }}</span>
            <span class="text-gray-400">/</span>
            <span>{{ detail.data?.paymentFactory?.shortName ?? '-' }}</span>
          </template>
        </div>
      </template>
      <template #stats>
        <hero-stat label="状态">
          <app-dict-render :dictionary="SysDictionary.MaterialInvoiceCounterpartRegisterStatus" :value="detail.data?.status" text />
        </hero-stat>
        <hero-stat label="校验状态">
          <el-tag v-if="detail.data?.validationStatus === 'BALANCED'" type="success">匹配</el-tag>
          <el-tag v-else-if="detail.data?.validationStatus === 'SURPLUS'" type="warning">差额</el-tag>
          <el-tag v-else-if="detail.data?.validationStatus === 'DEFICIT'" type="danger">不足</el-tag>
          <span v-else>-</span>
        </hero-stat>
        <hero-stat label="物料发票">{{ moneyCn(detail.data?.materialInvoiceAmount) }}</hero-stat>
        <hero-stat label="加工费发票">{{ moneyCn(detail.data?.processingInvoiceAmount) }}</hero-stat>
        <hero-stat label="成衣发票">{{ moneyCn(detail.data?.garmentInvoiceAmount) }}</hero-stat>
      </template>
    </hero-header>

    <template #buttons>
      <el-button-group>
        <el-button v-if="canEdit" :loading="detail.isWriting" type="primary" @click="handleValidate">校验</el-button>
        <el-button v-if="canSubmit" :loading="detail.isWriting" type="success" @click="handleSubmit">提交</el-button>
        <el-button v-if="canRevoke" :loading="detail.isWriting" type="warning" @click="handleRevoke">撤销</el-button>
      </el-button-group>
    </template>

    <div v-if="detail.data" class="flex gap-1 p-1">
      <app-panel class="flex-1" title="发票金额">
        <el-form label-width="7em" size="small">
          <el-form-item label="物料发票金额">
            <el-input-number
              v-model="detail.data.materialInvoiceAmount"
              :disabled="!canEdit"
              :precision="2"
              :min="0"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="加工费发票金额">
            <el-input-number
              v-model="detail.data.processingInvoiceAmount"
              :disabled="!canEdit"
              :precision="2"
              :min="0"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="成衣发票金额">
            <el-input-number
              v-model="detail.data.garmentInvoiceAmount"
              :disabled="!canEdit"
              :precision="2"
              :min="0"
              controls-position="right"
            />
          </el-form-item>
          <el-form-item label="差额金额">
            <span :class="differenceClass">{{ moneyCn(detail.data?.differenceAmount) }}</span>
          </el-form-item>
        </el-form>
      </app-panel>

      <app-panel class="flex-1 min-w-0" title="关联走货数据">
        <template #buttons>
          <el-button :disabled="!canEdit" size="small" type="primary" @click="openShipmentDialog">添加走货</el-button>
        </template>
        <el-table
          :data="availableShipments"
          border
          max-height="calc(100vh - 300px)"
          row-key="id"
          size="small"
          show-overflow-tooltip
        >
          <el-table-column label="走货单号" prop="no" width="140" />
          <el-table-column label="发票号" prop="invoiceNo" width="120" />
          <el-table-column label="出货日期" prop="shipDate" width="100" />
          <el-table-column label="出货工厂" min-width="100">
            <template #default="{ row }">{{ row.outboundFactory?.shortName || '-' }}</template>
          </el-table-column>
          <el-table-column align="right" label="走货数量" prop="shipQuantity" width="80" />
          <el-table-column align="right" label="总价" prop="totalAmount" width="100">
            <template #default="{ row }">{{ moneyCn(row.totalAmount) }}</template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <available-shipment-select-dialog
      v-model="shipmentDialogVisible"
      :company-id="detail.data?.companyId"
      @confirm="onShipmentConfirm"
    />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import AppPage from "@/framework/layout/AppPage.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import materialInvoiceCounterpartRegisterApi from "@/application/api/materialInvoiceCounterpartRegisterApi.ts";
import AvailableShipmentSelectDialog from "@/application/view/domain/financial/AvailableShipmentSelectDialog.vue";
import type { MaterialInvoiceCounterpartRegisterDto } from "@/application/model/dto/MaterialInvoiceCounterpartRegisterDto.ts";
import type { AvailableShipmentDto } from "@/application/model/dto/AvailableShipmentDto.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import useDataDetail from "@/framework/util/useDataDetail.ts";

const props = defineProps<{ id: string }>();
const route = useRoute();
const router = useRouter();

const detail = useDataDetail<MaterialInvoiceCounterpartRegisterDto>();
const availableShipments = ref<AvailableShipmentDto[]>([]);
const shipmentDialogVisible = ref(false);

const moneyCn = (n?: number) => utils.formatter.money(n ?? 0, SystemConsts.invoice_cny_money);

const canEdit = computed(() => detail.data?.status === "DRAFT");
const canSubmit = computed(() => canEdit.value && detail.data?.companyId && detail.data?.paymentFactoryId && detail.data?.validationStatus === "BALANCED");
const canRevoke = computed(() => detail.data?.status === "EFFECTIVE");
const isNewRecord = computed(() => !detail.data?.id);

const differenceClass = computed(() => {
  const diff = detail.data?.differenceAmount ?? 0;
  if (diff > 0) return "text-orange-500";
  if (diff < 0) return "text-red-500";
  return "text-green-600";
});

const onCompanySelect = (company: any) => {
  if (!detail.data) return;
  detail.data.companyId = company?.id;
};

const openShipmentDialog = () => {
  shipmentDialogVisible.value = true;
};

const onShipmentConfirm = async (shipments: AvailableShipmentDto[]) => {
  availableShipments.value = shipments;
  if (!detail.data?.id) return;
  const ids = shipments.map(s => s.id).filter((id): id is number => id != null);
  detail.startWriting();
  try {
    const saved = await materialInvoiceCounterpartRegisterApi.saveBulkShipmentIds(detail.data.id, ids);
    detail.load(saved);
  } finally {
    detail.finishWriting();
  }
};

const handleValidate = async () => {
  if (!detail.data?.id) return;
  detail.startWriting();
  try {
    const saved = await materialInvoiceCounterpartRegisterApi.save({
      id: detail.data.id,
      materialInvoiceAmount: detail.data.materialInvoiceAmount,
      processingInvoiceAmount: detail.data.processingInvoiceAmount,
      garmentInvoiceAmount: detail.data.garmentInvoiceAmount,
    });
    const validated = await materialInvoiceCounterpartRegisterApi.validate(detail.data.id);
    detail.load(validated);
    if (validated.validationStatus === "BALANCED") {
      Notifier.messageSuccess("发票金额匹配");
    } else {
      Notifier.messageWarning(`发票金额不匹配，差额: ${moneyCn(validated.differenceAmount)}`);
    }
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!detail.data?.id) return;
  await Notifier.messageConfirm("确认提交？");
  detail.startWriting();
  try {
    await materialInvoiceCounterpartRegisterApi.submit(detail.data.id);
    Notifier.messageSuccess("提交成功");
    await load();
  } finally {
    detail.finishWriting();
  }
};

const handleRevoke = async () => {
  if (!detail.data?.id) return;
  await Notifier.messageConfirm("确认撤销？");
  detail.startWriting();
  try {
    await materialInvoiceCounterpartRegisterApi.revoke(detail.data.id);
    Notifier.messageSuccess("已撤销");
    await load();
  } finally {
    detail.finishWriting();
  }
};

const load = async () => {
  const id = parseInt(props.id, 10);
  if (Number.isNaN(id) || id <= 0) {
    await router.replace({ path: route.path, query: {} });
    return;
  }
  detail.startLoading();
  try {
    const dto = await materialInvoiceCounterpartRegisterApi.getById(id);
    detail.load(dto);
    if (dto?.bulkShipmentIds?.length) {
      const shipments = await materialInvoiceCounterpartRegisterApi.listAvailableShipments({ companyId: dto.companyId });
      availableShipments.value = shipments.filter(s => dto.bulkShipmentIds?.includes(s.id!));
    }
  } finally {
    detail.finishLoading();
  }
};

watch(
  () => props.id,
  () => load(),
  { immediate: true }
);
</script>