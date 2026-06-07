<template>
  <app-panel :is-loading="loading.isLoading" :icon="List">
    <template #title>
      <span>出口物料</span>
      <span v-if="editableItems.length" class="ml-2 text-gray-500">（{{ editableItems.length }} 条）</span>
    </template>
    <template #buttons>
      <el-button-group>
        <template v-if="!isAnyEditing">
          <el-button v-if="canEdit" :icon="Edit" :loading="loading.isLoading" type="success" @click="startEditAll()">编辑</el-button>
          <el-button :icon="Operation" :loading="loading.isLoading" type="warning" @click="handleRecalculatePrices">价格计算</el-button>
          <el-button :icon="Refresh" :loading="loading.isLoading" @click="loadMaterials">刷新</el-button>
        </template>
        <template v-else>
          <el-button :icon="Check" :loading="loading.isLoading" type="primary" @click="handleSave">保存</el-button>
          <el-button :icon="Close" :loading="loading.isLoading" @click="cancelEdit()">取消</el-button>
        </template>
      </el-button-group>
    </template>
    <el-table :data="editableItems" border empty-text="暂无出口物料" row-key="item.id" show-overflow-tooltip native-scrollbar>
      <el-table-column label="开票品名" min-width="140" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.invoiceName ?? row.item.material?.code ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="开票品名英文" width="150" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.invoiceNameEn ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="规格" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.specification ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="成分" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.composition ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="成分英文" width="150" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.compositionEn ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加工方式" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.technique ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商品号" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.material?.supplierArticle ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="大货订单" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.bulkOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="款式" width="100" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.style?.bulkStyleNo ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="合同" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.purchaseOrder?.no ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="供应商" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.supplier?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="来源" width="90" align="center">
        <template #default="{ row }"><app-dict-render :dictionary="SysDictionary.MaterialExportType" :value="row.item.exportType" /></template>
      </el-table-column>
      <el-table-column label="收料工厂" width="120" show-overflow-tooltip>
        <template #default="{ row }">{{ row.item.receiveFactory?.shortName ?? '-' }}</template>
      </el-table-column>
      <el-table-column label="加贸手册号" width="200">
        <template #default="{ row }">
          <template v-if="row.item.exportType === 'RE_EXPORT'">
            <sas-npts-eml-head-select-v2 v-if="row.isEditing && canEdit" v-model="row.item.emlHeadId" size="small" style="width:100%" @change="markChanged(row)" />
            <span v-else>{{ row.item.emlHead?.emlNo ?? '-' }}</span>
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="手册项号" width="100" align="center">
        <template #default="{ row }">
          <template v-if="row.item.exportType === 'RE_EXPORT'">
            <rich-cell-editor v-model="row.item.emlItemNo" :is-editing="row.isEditing && canEdit" type="number" @change="markChanged(row)" />
          </template>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="出口数量" prop="item.exportQuantity" width="110" align="right">
        <template #default="{ row }">
          <span>{{ row.item.exportQuantity ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="项号" prop="item.itemNo" width="80" align="center">
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.itemNo" :is-editing="row.isEditing && canEdit" type="number" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="品牌" prop="item.brand" width="120" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.brand" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="境内货源地" prop="item.inlandOrigin" width="140" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.inlandOrigin" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="海关编码" prop="item.hsCode" width="110" show-overflow-tooltip>
        <template #default="{ row }">
          <rich-cell-editor v-model="row.item.hsCode" :is-editing="row.isEditing && canEdit" type="text" @change="markChanged(row)" />
        </template>
      </el-table-column>
      <el-table-column label="总毛重" prop="item.totalGrossWeight" width="90" align="right">
        <template #default="{ row }">
          <span>{{ row.item.totalGrossWeight ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总净重" prop="item.totalNetWeight" width="90" align="right">
        <template #default="{ row }">
          <span>{{ row.item.totalNetWeight ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总体积" prop="item.totalVolume" width="90" align="right">
        <template #default="{ row }">
          <span>{{ row.item.totalVolume ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="总件数" prop="item.totalPackages" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.item.totalPackages ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="包装方式" prop="item.packagingMethod" width="100" show-overflow-tooltip>
        <template #default="{ row }">
          <span>{{ row.item.packagingMethod ?? '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="供应商自报关" prop="item.isSupplierSelfDeclaration" width="110" align="center">
        <template #default="{ row }">
          <span>{{ row.item.isSupplierSelfDeclaration ? '是' : '否' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="采购单位" prop="item.material.purchaseUnit" width="85" align="center" :formatter="appGridFormatter.dict(BizDictionary.MaterialUnit)" />
      <el-table-column label="采购币种" prop="item.purchaseCurrency" width="72" align="center" :formatter="appGridFormatter.dict(BizDictionary.Currency)" />
      <el-table-column label="成本单价" prop="item.costUnitPrice" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.item.purchaseOrder?.currency)" />
      <el-table-column label="成本率" prop="item.costRate" width="80" align="right" :formatter="appGridFormatter.percent(2)" />
      <el-table-column label="美元汇率" prop="item.exchangeRate" width="80" align="right" :formatter="appGridFormatter.number(4)" />
      <el-table-column label="报关单价" prop="item.customsUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="清关单价" prop="item.clearanceUnitPrice" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="税率(%)" width="80" align="right">
        <template #default="{ row }">
          <span>{{ row.item.tariffRate != null ? (row.item.tariffRate * 100).toFixed(2) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="税金" prop="item.tariffAmount" width="95" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="报关总金额(USD)" prop="item.totalAmount" width="115" align="right" :formatter="appGridFormatter.money(SystemConsts.currency_usd)" />
      <el-table-column label="出运费用" prop="item.allocatedShippingCost" width="95" align="right" :formatter="appGridFormatter.moneyFromRow(row => row.item.purchaseOrder?.currency)" />
    </el-table>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import SasNptsEmlHeadSelectV2 from '@/application/view/domain/customs/select/SasNptsEmlHeadSelectV2.vue';

import { Check, Close, Edit, List, Operation, Refresh } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import RichCellEditor from '@/application/view/common/RichCellEditor.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import { useArrayEditor } from '@/framework/util/useArrayEditor.ts';
import exportOrderApi from '@/application/api/exportOrderApi.ts';
import type { ExportOrderDto } from '@/application/model/dto/ExportOrderDto';
import type { MaterialExportDto } from '@/application/model/dto/MaterialExportDto.ts';
import BizDictionary from '@/application/dictionary/BizDictionary.ts';
import ExportOrderStatus from '@/application/model/enums/ExportOrderStatus.ts';
import notifier from '@/framework/util/Notifier.ts';
import { useLoading } from '@/framework/util/UseLoading.ts';
import { SystemConsts } from '@/application/common/SystemConsts.ts';

const props = defineProps<{
  orderId: number;
  order?: ExportOrderDto;
  canEdit: boolean;
}>();

const emit = defineEmits<{ (e: 'updated', dto: ExportOrderDto): void }>();

const loading = useLoading();
const materialsList = ref<MaterialExportDto[]>([]);
const { editableItems, isAnyEditing, initial, startEditAll, markChanged, restore, merge } = useArrayEditor<MaterialExportDto>(materialsList);

async function loadMaterials() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    const data = await exportOrderApi.listMaterials(props.orderId);
    initial(data || []);
  } finally {
    loading.finishLoading();
  }
}

async function handleRecalculatePrices() {
  if (!props.orderId) return;
  try {
    await notifier.messageConfirm('确认重新计算所有物料的价格（成本单价、报关单价、清关单价、税率、税金）？');
    loading.startLoading();
    const saved = await exportOrderApi.recalculatePrices(props.orderId);
    await loadMaterials();
    notifier.messageSuccess('价格已重新计算');
    emit('updated', saved);
  } catch {
  } finally {
    loading.finishLoading();
  }
}

async function handleSave() {
  if (!props.orderId) return;
  try {
    loading.startLoading();
    const commands = editableItems.map((row) => ({
      id: row.item.id!,
      itemNo: row.item.itemNo,
      brand: row.item.brand,
      inlandOrigin: row.item.inlandOrigin,
      hsCode: row.item.hsCode,
      isSupplierSelfDeclaration: row.item.isSupplierSelfDeclaration,
    }));
    await exportOrderApi.updateMaterialExports(props.orderId, commands);

    const materialExportChanges = editableItems
      .filter(row => row.item.exportType === 'RE_EXPORT')
      .map(row => ({
        id: row.item.id!,
        emlHeadId: row.item.emlHeadId,
        emlItemNo: row.item.emlItemNo,
      }));
    if (materialExportChanges.length) {
      await exportOrderApi.updateCustomsInfo({ materialExports: materialExportChanges });
    }

    merge();
    notifier.messageSuccess('保存成功');
    await loadMaterials();
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '保存失败');
  } finally {
    loading.finishLoading();
  }
}

function cancelEdit() {
    restore();
  }

  watch(() => props.orderId, (id) => {
  if (id) loadMaterials();
}, { immediate: true });

watch(() => props.order?.version, () => {
  if (props.orderId) loadMaterials();
});
</script>
