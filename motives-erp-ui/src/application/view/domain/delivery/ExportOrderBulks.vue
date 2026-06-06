<template>
  <app-panel :is-loading="loading.isLoading" title="走货计划">
    <template #title>
      <span>走货计划</span>
      <span v-if="bulksList.length" class="ml-2 text-gray-500">（{{ bulksList.length }} 个）</span>
    </template>
    <template #buttons>
      <template v-if="isEditing">
        <el-button :icon="Check" :loading="saving" type="success" @click="handleSaveEdit">保存</el-button>
        <el-button :icon="Back" :disabled="saving" @click="handleCancelEdit">取消</el-button>
      </template>
      <template v-else>
        <el-button v-if="canEdit" :icon="Edit" @click="handleStartEdit">编辑</el-button>
      </template>
      <el-button :icon="Operation" :loading="loading.isLoading" type="warning" @click="handleRecalculatePrices">重新计算价格</el-button>
      <el-button :icon="Refresh" :disabled="saving" @click="loadBulks">刷新</el-button>
    </template>
    <el-table :data="bulksList" border empty-text="暂无走货计划" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="走货发票号" prop="invoiceNo" width="140" />
      <el-table-column label="往来账户" prop="company.shortName" width="140" show-overflow-tooltip />
      <el-table-column label="品牌" prop="brand" width="120" />
      <el-table-column label="境内货源地" prop="inlandOrigin" width="140" show-overflow-tooltip />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="客户" prop="customer.shortName" width="100" />
      <el-table-column label="订单" width="130">
        <template #default="{ row }">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no" />
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{ row }">
          <span>{{ row.style?.bulkStyleNo ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="款式名称" width="120">
        <template #default="{ row }">
          <span>{{ row.style?.styleName ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="160">
        <template #default="{ row }">
          <template v-if="isEditing">
            <sas-npts-eml-selector v-model="row.emlHeadId" clearable placeholder="请选择加贸手册" />
          </template>
          <template v-else>
            <span>{{ row.emlHead?.emlNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="120">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input v-model="row.emlItemNo" type="number" />
          </template>
          <template v-else>
            <span>{{ row.emlItemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="报关项号" width="100">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input v-model="row.itemNo" type="number" />
          </template>
          <template v-else>
            <span>{{ row.itemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="出货工厂" prop="outboundFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="接单工厂" prop="takingFactory.shortName" width="100" />
      <el-table-column :formatter="appGridFormatter.date(SystemConsts.format_date)" align="center" label="走货船期" prop="shipDate" width="100" />
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.PaymentMethod)" label="付款方式" prop="paymentMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.TransportType)" align="center" label="运输方式" prop="transportType" width="90" />
      <el-table-column :formatter="appGridFormatter.dict(SysDictionary.Incoterms)" label="价格条款" prop="incoterms" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="走货数量" prop="shipQuantity" width="85" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件毛重" prop="grossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="单件净重" prop="netWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90" />
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="80" />
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="报关单价" prop="customsUnitPrice" width="95" />
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="清关单价" prop="clearanceUnitPrice" width="95" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="挂法" prop="hangingMethod" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="纸箱箱型" prop="cartonType" width="90" />
      <el-table-column :formatter="appGridFormatter.number(0)" align="right" label="纸箱数量" prop="cartonQuantity" width="85" />
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="总价" prop="totalAmount" width="95" />
      <el-table-column align="right" label="运输成本" width="95">
        <template #default="{ row }">
          <span v-if="row.shippingCost != null && row.shippingCost > 0">{{ utils.formatter.number(row.shippingCost, {digits: 2}) }}</span>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="80">
        <template #default="{ row }">
          <span>{{ row.tariffRate != null ? (row.tariffRate * 100).toFixed(2) : '--' }}</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="税金(USD)" width="95">
        <template #default="{ row }">{{ row.tariffAmount != null ? utils.formatter.money(row.tariffAmount, {currency: 'USD', digits: 2}) : '--' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="包装方式" prop="packing" width="90" />
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="备注" min-width="100" prop="remark" show-overflow-tooltip />
      <el-table-column v-if="canEdit && !isEditing" align="center" fixed="right" label="操作" width="100">
        <template #default="{ row }">
          <el-button :icon="Delete" link type="danger" @click="handleRemove(row)">移除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Back, Check, Delete, Edit, Operation, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import utils from '@/framework/util/Utils.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { BulkShipmentDto } from '@/application/model/dto/BulkShipmentDto.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import BulkOrderLink from '@/application/view/support/link/BulkOrderLink.vue';
import SasNptsEmlSelector from '@/application/view/support/select/SasNptsEmlSelector.vue';

const props = defineProps<{
  orderId: number;
  order?: ExportOrderDto;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: 'updated', dto: ExportOrderDto): void }>();

const loading = useLoading();
const bulksList = ref<BulkShipmentDto[]>([]);
const exportOrder = ref<ExportOrderDto | null>(null);
const isEditing = ref(false);
const saving = ref(false);
const originalData = ref<BulkShipmentDto[]>([]);

async function loadBulks() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    bulksList.value = await exportOrderApi.listBulkShipments(props.orderId);
    exportOrder.value = await exportOrderApi.getById(props.orderId);
  } finally {
    loading.finishLoading();
  }
}

function handleStartEdit() {
  originalData.value = JSON.parse(JSON.stringify(bulksList.value));
  isEditing.value = true;
}

async function handleCancelEdit() {
  if (await notifier.messageConfirm('确认取消编辑？')) {
    bulksList.value = originalData.value;
    isEditing.value = false;
  }
}

async function handleSaveEdit() {
  if (!props.orderId) return;
  saving.value = true;
  try {
    const command = {
      bulkShipments: bulksList.value.map(s => ({
        id: s.id!,
        itemNo: s.itemNo,
        emlHeadId: s.emlHeadId,
        emlItemNo: s.emlItemNo
      }))
    };
    await exportOrderApi.updateCustomsInfo(command);
    notifier.messageSuccess('保存成功');
    isEditing.value = false;
    await loadBulks();
  } catch (error) {
    notifier.messageError('保存失败');
  } finally {
    saving.value = false;
  }
}

async function handleRemove(row: BulkShipmentDto) {
  const id = row.id;
  if (id == null || !props.orderId) return;
  try {
    await notifier.messageConfirm('确认从本委托移除该走货计划？');
    loading.startLoading();
    const saved = await exportOrderApi.removeBulk(props.orderId, id);
    notifier.messageSuccess('已移除');
    await loadBulks();
    emit('updated', saved);
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '移除失败');
  } finally {
    loading.finishLoading();
  }
}

async function handleRecalculatePrices() {
  if (!props.orderId) return;
  try {
    await notifier.messageConfirm('确认重新计算所有走货计划的价格（成本单价、报关单价、清关单价、税率、税金）？');
    loading.startLoading();
    const saved = await exportOrderApi.recalculatePrices(props.orderId);
    await loadBulks();
    notifier.messageSuccess('价格已重新计算');
    emit('updated', saved);
  } catch {
  } finally {
    loading.finishLoading();
  }
}

watch(
  () => props.orderId,
  id => {
    if (id) loadBulks();
  },
  { immediate: true },
);

watch(
  () => props.order?.version,
  () => {
    if (props.orderId) loadBulks();
  },
);
</script>