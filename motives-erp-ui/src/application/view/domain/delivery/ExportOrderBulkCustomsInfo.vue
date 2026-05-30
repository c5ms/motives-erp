<template>
  <app-panel :icon="Box" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>大货申报信息</span>
      （<span>{{ bulkShipments.length }} 条</span>）
    </template>
    <template #buttons>
      <template v-if="isEditing">
        <el-button :icon="Check" :loading="saving" type="success" @click="handleSave">保存</el-button>
        <el-button :icon="Back" :disabled="saving" @click="handleCancelEdit">取消</el-button>
      </template>
      <template v-else>
        <el-button :icon="Edit" @click="handleStartEdit">编辑</el-button>
      </template>
      <el-button :icon="Refresh" :disabled="saving" @click="loadShipments()">刷新</el-button>
    </template>

    <el-table :data="bulkShipments" border empty-text="暂无大货出运明细" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出口单号" width="140">
        <template #default="{row}">{{ row.shipmentOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="走货发票号" width="140">
        <template #default="{row}">{{ row.invoiceNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="订单" width="130">
        <template #default="{row}">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{row}">{{ row.style?.styleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式名称" width="120">
        <template #default="{row}">{{ row.style?.styleName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="出货工厂" width="100">
        <template #default="{row}">{{ row.outboundFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="接单工厂" width="100">
        <template #default="{row}">{{ row.takingFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="160">
        <template #default="{ row }">
          <template v-if="isEditing">
            <sas-npts-eml-selector v-model="row.emlHeadId" clearable placeholder="请选择加贸手册"/>
          </template>
          <template v-else>
            <span>{{ row.emlHead?.emlNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="120">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input type="number" v-model="row.emlItemNo" />
          </template>
          <template v-else>
            <span>{{ row.emlItemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="报关项号" width="100">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input type="number" v-model="row.itemNo" />
          </template>
          <template v-else>
            <span>{{ row.itemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" label="走货船期" prop="shipDate" width="105"/>
      <el-table-column label="付款方式" width="90">
        <template #default="{row}">
          <app-dict-render :dictionary="BizDictionary.PaymentMethod" :value="row.paymentMethod"/>
        </template>
      </el-table-column>
      <el-table-column label="运输方式" width="90">
        <template #default="{row}">
          <app-dict-render :dictionary="SysDictionary.TransportType" :value="row.transportType"/>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="80"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价值" prop="totalAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="报关单价" prop="customsUnitPrice" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="清关单价" prop="clearanceUnitPrice" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总纸箱" prop="cartonQuantity" width="95"/>
      <el-table-column label="备注" min-width="100" show-overflow-tooltip>
        <template #default="{row}">{{ row.remark ?? '-' }}</template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from "vue";
import { Back, Box, Check, Edit, Refresh } from "@element-plus/icons-vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type { ExportOrderDto } from "@/application/model/dto/ExportOrderDto";
import type { BulkShipmentDto } from "@/application/model/dto/BulkShipmentDto.ts";
import exportOrderApi from "@/application/api/exportOrderApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import { useLoading } from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{ order: ExportOrderDto | null }>();
const emits = defineEmits<{ (e: 'saved'): void }>();

const loading = useLoading();
const bulkShipments = ref<BulkShipmentDto[]>([]);
const isEditing = ref(false);
const saving = ref(false);
const originalData = ref<BulkShipmentDto[]>([]);

const loadShipments = async () => {
  if (!props.order?.id) return;
  loading.startLoading();
  try {
    bulkShipments.value = await exportOrderApi.listBulkShipments(props.order.id);
  } finally {
    loading.finishLoading();
  }
};

const handleStartEdit = () => {
  originalData.value = JSON.parse(JSON.stringify(bulkShipments.value));
  isEditing.value = true;
};

const handleCancelEdit = async () => {
  if (await Notifier.messageConfirm('确认取消编辑？')) {
    bulkShipments.value = originalData.value;
    isEditing.value = false;
  }
};

const handleSave = async () => {
  if (!props.order?.id) return;
  saving.value = true;
  try {
    const command = {
      bulkShipments: bulkShipments.value.map(s => ({
        id: s.id!,
        itemNo: s.itemNo,
        emlHeadId: s.emlHeadId,
        emlItemNo: s.emlItemNo
      }))
    };
    await exportOrderApi.updateCustomsInfo(command);
    Notifier.messageSuccess('保存成功');
    isEditing.value = false;
    emits('saved');
  } catch (error) {
    Notifier.messageError('保存失败');
  } finally {
    saving.value = false;
  }
};

watch(() => [props.order?.id, props.order?.version], () => {
  loadShipments();
}, { immediate: true });
</script>
