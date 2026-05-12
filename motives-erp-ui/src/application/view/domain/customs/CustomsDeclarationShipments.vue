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
        <template #default="{row}">{{ row.deliveryRequest?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="走货发票号" width="140">
        <template #default="{row}">{{ row.invoiceNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="订单" width="130">
        <template #default="{row}">
          <bulk-order-link v-if="row.bulkOrder?.no" :no="row.bulkOrder.no"/>
        </template>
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
      <el-table-column label="分票标注" width="140">
        <template #default="{ row }">
          <template v-if="isEditing">
            <el-input
              v-model.trim="row.splitLabel"
              size="small"
              clearable
              placeholder="请输入分票标注"
            />
          </template>
          <template v-else>
            <span>{{ row.splitLabel ?? '-' }}</span>
          </template>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="海关编码" prop="hsCode" width="110"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="采购单号" prop="purchaseOrder.no" min-width="110"/>
      <el-table-column label="物料名称" min-width="120">
        <template #default="{ row }">{{ row.material?.invoiceName ?? row.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商品号" prop="material.supplierArticle" width="110"/>
      <el-table-column :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" label="采购单位" prop="material.purchaseUnit" width="85"/>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="供应商" prop="supplier.shortName" width="100"/>
      <el-table-column align="center" label="供应商自报关" width="110">
        <template #default="{ row }">
          <app-tag v-if="row.supplierCustoms" size="small" type="success">是</app-tag>
          <app-tag v-else size="small" type="info">否</app-tag>
        </template>
      </el-table-column>
      <el-table-column label="大货订单" width="100">
        <template #default="{ row }">{{ row.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100">
        <template #default="{ row }">{{ row.style?.styleNo ?? row.style?.styleName ?? '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.onEmpty('-')" label="送仓编号" prop="warehouseNo" width="120"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="收料数量" prop="materialBatch.receiveQty" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="出运数量" prop="shipQuantity" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总毛重" prop="totalGrossWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总净重" prop="totalNetWeight" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(3)" align="right" label="总体积" prop="totalVolume" width="90"/>
      <el-table-column label="币种" width="72" align="center">
        <template #default="{ row }">
          <app-dict-render :dictionary="BizDictionary.Currency" :value="row.currency"/>
        </template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="合同单价" prop="contractUnitPrice" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="结算单价" prop="settledUnitPrice" width="95"/>
      <el-table-column align="right" label="开票单价" width="95">
        <template #default="{ row }">{{ row.materialBatch?.invoiceUnitPrice != null ? utils.formatter.number(row.materialBatch.invoiceUnitPrice, {digits: 2}) : '-' }}</template>
      </el-table-column>
      <el-table-column align="right" label="报关单价" width="95">
        <template #default="{ row }">
          <span v-if="row.customsUnitPrice != null">{{ utils.formatter.number(row.customsUnitPrice, {digits: 2}) }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="清关单价" width="95">
        <template #default="{ row }">
          <span v-if="row.clearanceUnitPrice != null">{{ utils.formatter.number(row.clearanceUnitPrice, {digits: 2}) }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column align="right" label="税率(%)" width="80">
        <template #default="{ row }">{{ row.tariffRate != null ? (row.tariffRate * 100).toFixed(2) : '-' }}</template>
      </el-table-column>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="税金" prop="tariffAmount" width="95"/>
      <el-table-column :formatter="appGridFormatter.number(4)" align="right" label="人民币汇率" prop="cnyExchangeRate" width="90"/>
      <el-table-column :formatter="appGridFormatter.number(2)" align="right" label="人民币总金额" prop="cnyAmount" width="105" fixed="right"/>
      <el-table-column align="right" label="报关总金额(USD)" width="115" fixed="right">
        <template #default="{ row }">{{ utils.formatter.money(row.totalAmount, {currency: 'USD', digits: 2}) }}</template>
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
import type {CustomsDeclarationDto} from "@/application/model/dto/CustomsDeclarationDto"
import type {BulkShipmentDto} from "@/application/model/dto/BulkShipmentDto.ts"
import type {MaterialShipmentDto} from "@/application/model/dto/MaterialShipmentDto.ts"
import customsDeclarationApi from "@/application/api/customsDeclarationApi.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import { SystemConsts } from "@/application/common/SystemConsts";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import AppTag from "@/framework/component/AppTag.vue";
import SasNptsEmlSelector from "@/application/view/support/select/SasNptsEmlSelector.vue";
import utils from "@/framework/util/Utils.ts";
import { useLoading } from "@/framework/util/UseLoading.ts";
import Notifier from "@/framework/util/Notifier.ts";

const props = defineProps<{
  declaration: CustomsDeclarationDto | null;
}>();

const emits = defineEmits<{ (e: 'saved'): void }>();

const loading = useLoading();
const isMaterial = computed(() => props.declaration?.goodType === 'MATERIAL');
const bulkShipments = ref<BulkShipmentDto[]>([]);
const materialShipments = ref<MaterialShipmentDto[]>([]);
const isEditing = ref(false);
const saving = ref(false);
const originalData = ref<{bulk: BulkShipmentDto[], material: MaterialShipmentDto[]}>({bulk: [], material: []});

const loadShipments = async () => {
  if (!props.declaration?.id) return;
  loading.startLoading();
  try {
    if (isMaterial.value) {
      materialShipments.value = await customsDeclarationApi.listMaterialShipments(props.declaration.id);
    } else {
      bulkShipments.value = await customsDeclarationApi.listBulkShipments(props.declaration.id);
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
        splitLabel: s.splitLabel
      }))
    };
    await customsDeclarationApi.updateCustomsInfo(command);
    Notifier.messageSuccess('保存成功');
    isEditing.value = false;
    emits('saved');
  } catch (error) {
    Notifier.messageError('保存失败');
  } finally {
    saving.value = false;
  }
};

watch(() => [props.declaration?.id, props.declaration?.version], () => {
  loadShipments();
}, {immediate: true});
</script>
