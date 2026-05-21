<template>
  <app-panel :icon="Box" :is-loading="loading.isLoading" title="">
    <template #title>
      <span>{{ isMaterial ? '物料出运' : '大货出运' }}</span>
      （<span>{{ isMaterial ? materialShipments.length : bulkShipments.length }} 条</span>）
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

    <el-table v-if="!isMaterial" :data="bulkShipments" border empty-text="暂无大货出运明细" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="出运委托号" width="140">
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

    <el-table v-else :data="materialShipments" border empty-text="暂无物料出运明细" row-key="id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="物料" min-width="140" show-overflow-tooltip fixed="left">
        <template #default="{ row }">{{ row.material?.invoiceName ?? row.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="HS编码" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.material?.hsCode ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="申报要素" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ row.material?.gdsModelDesc ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="报关单位" width="80" align="center">
        <template #default="{ row }">{{ row.material?.customsUnit ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="130">
        <template #default="{ row }">
          <template v-if="isEditing">
            <sas-npts-eml-selector v-model="row.emlHeadId" clearable placeholder="请选择加贸手册"/>
          </template>
          <template v-else>
            <span>{{ row.emlHead?.emlNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="90">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input type="number" v-model="row.emlItemNo" />
          </template>
          <template v-else>
            <span>{{ row.emlItemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="报关项号" width="90">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input type="number" v-model="row.itemNo" />
          </template>
          <template v-else>
            <span>{{ row.itemNo ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="分票标注" width="100">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input v-model.trim="row.splitLabel" size="small" clearable placeholder="请输入分票标注" />
          </template>
          <template v-else>
            <span>{{ row.splitLabel ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="品牌" width="90">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input v-model.trim="row.brand" size="small" clearable placeholder="请输入品牌" />
          </template>
          <template v-else>
            <span>{{ row.brand ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" width="100">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input v-model.trim="row.inlandOrigin" size="small" clearable placeholder="请输入境内货源地" />
          </template>
          <template v-else>
            <span>{{ row.inlandOrigin ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column label="出运数量" prop="shipQuantity" width="100" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="报关单价(USD)" width="110" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="报关总金额(USD)" width="120" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="税率(%)" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.tariffRate != null ? (row.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="税金(USD)" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="清关单价(USD)" width="110" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="供应商" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.supplier?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.material?.supplierArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.purchaseOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同币种" width="80" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="成本单价" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
      <el-table-column label="成本率" width="80" align="right" :formatter="appGridFormatter.percent(2)" />
      <el-table-column label="美元汇率" width="90" align="right" :formatter="appGridFormatter.number(4)" />
      <el-table-column label="出运费用" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.purchaseOrder?.currency)" />
      <el-table-column label="总毛重" width="90" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="总净重" width="90" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="总体积" width="90" align="right" :formatter="appGridFormatter.number(3)" />
      <el-table-column label="大货订单" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.style?.styleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="客户" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.customer?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="收料工厂" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.receiveFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="往来账户" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.company?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="送仓编号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.warehouseNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="收料单号" width="120">
        <template #default="{ row }">{{ row.materialBatch?.materialReceiptNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="出运状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.ShipmentProgress" :value="row.materialBatch?.shipmentProgress" />
        </template>
      </el-table-column>
      <el-table-column label="报关状态" width="90" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="SysDictionary.CustomsProgress" :value="row.materialBatch?.customsProgress" />
        </template>
      </el-table-column>
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import {computed, ref, watch} from "vue";
import {Back, Box, Check, Edit, Refresh} from "@element-plus/icons-vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import type {CustomsAcceptanceDto} from "@/application/model/dto/CustomsAcceptanceDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto.ts"
import type {MaterialShipmentDto} from "@/application/model/dto/MaterialShipmentDto.ts";
import customsAcceptanceApi from "@/application/api/customsAcceptanceApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import AppTag from "@/framework/component/AppTag.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import utils from "@/framework/util/Utils.ts";
import { useLoading } from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{ acceptance: CustomsAcceptanceDto | null }>();
const emits = defineEmits<{ (e: 'saved'): void }>();

const loading = useLoading();
const isMaterial = computed(() => props.acceptance?.goodType === 'MATERIAL');
const bulkShipments = ref<BulkShipmentDto[]>([]);
const materialShipments = ref<MaterialShipmentDto[]>([]);
const isEditing = ref(false);
const saving = ref(false);
const originalData = ref<{bulk: BulkShipmentDto[], material: MaterialShipmentDto[]}>({bulk: [], material: []});

const loadShipments = async () => {
  if (!props.acceptance?.id) return;
  loading.startLoading();
  try {
    if (isMaterial.value) {
      materialShipments.value = await customsAcceptanceApi.listMaterialShipments(props.acceptance.id);
    } else {
      bulkShipments.value = await customsAcceptanceApi.listBulkShipments(props.acceptance.id);
    }
  } finally {
    loading.finishLoading();
  }
};

const handleStartEdit = () => {
  originalData.value = {
    bulk: JSON.parse(JSON.stringify(bulkShipments.value)),
    material: JSON.parse(JSON.stringify(materialShipments.value))
  };
  isEditing.value = true;
};

const handleCancelEdit = async () => {
  if (await Notifier.messageConfirm('确认取消编辑？')) {
    bulkShipments.value = originalData.value.bulk;
    materialShipments.value = originalData.value.material;
    isEditing.value = false;
  }
};

const handleSave = async () => {
  saving.value = true;
  try {
    const command = {
      bulkShipments: bulkShipments.value.map(s => ({
        id: s.id!,
        itemNo: s.itemNo,
        emlHeadId: s.emlHeadId,
        emlItemNo: s.emlItemNo
      })),
      materialShipments: materialShipments.value.map(s => ({
        id: s.id!,
        itemNo: s.itemNo,
        emlHeadId: s.emlHeadId,
        emlItemNo: s.emlItemNo,
        splitLabel: s.splitLabel,
        brand: s.brand,
        inlandOrigin: s.inlandOrigin
      }))
    };
    await customsAcceptanceApi.updateCustomsInfo(command);
    Notifier.messageSuccess('保存成功');
    isEditing.value = false;
    emits('saved');
  } catch (error) {
    Notifier.messageError('保存失败');
  } finally {
    saving.value = false;
  }
};

watch(() => [props.acceptance?.id, props.acceptance?.version], () => {
  loadShipments();
}, {immediate: true});
</script>
