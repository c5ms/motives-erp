<template>
  <app-panel :icon="Document" title="报关单据">
    <template #buttons>
      <el-button :disabled="!acceptanceId || generating" :icon="DocumentAdd" :loading="generating" type="primary" @click="handleGenerate">生成</el-button>
      <el-button :icon="Refresh" @click="load">刷新</el-button>
    </template>

    <div v-if="loading" class="flex justify-center py-8">
      <el-icon class="is-loading" :size="32"><Loading /></el-icon>
    </div>

    <div v-else-if="rows.length === 0" class="text-center py-8 text-gray-500">
      暂无报关单据，请点击"生成"按钮
    </div>

    <el-tabs v-else v-model="activeTab" type="border-card">
      <el-tab-pane v-for="(row, index) in rows" :key="row.id" :name="String(row.id)" :label="getTabLabel(row)">
        <div v-if="previewData[index]?.head" class="space-y-2">
          <div class="border border-gray-300 text-sm">
            <div class="bg-gray-100 px-3 py-1 font-bold text-center border-b border-gray-300">
              中华人民共和国海关出口货物报关单
            </div>
            <div class="grid grid-cols-4 border-b border-gray-200">
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">预录入编号：</span>{{ previewData[index].head.invNo || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">海关编号：</span>{{ previewData[index].head.decNo || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">进出口日期：</span>{{ previewData[index].head.ieDate || '-' }}</div>
              <div class="px-2 py-1"><span class="text-gray-500">申报日期：</span>{{ previewData[index].head.ieDate || '-' }}</div>
            </div>
            <div class="grid grid-cols-2">
              <div class="border-r border-gray-200">
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">境内收发货人：</span>{{ previewData[index].head.tradeName || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">编码：</span>{{ previewData[index].head.tradeCode || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">境外收货人：</span>{{ previewData[index].head.overseasConsigneeName || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">境外发货人：</span>{{ previewData[index].head.overseasConsignorName || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">申报单位：</span>{{ previewData[index].head.dclEtpsName || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">编码：</span>{{ previewData[index].head.dclEtpsCode || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">录入单位：</span>{{ previewData[index].head.inputEtpsName || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">申报人：</span>{{ previewData[index].head.declareErName || '-' }}</div>
                </div>
                <div class="grid grid-cols-2">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">贸易国别：</span>{{ previewData[index].head.tradeCountry || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">运抵国：</span>{{ previewData[index].head.tradeCountry || '-' }}</div>
                </div>
              </div>
              <div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">运输方式：</span>{{ previewData[index].head.trafMode || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">运输工具：</span>{{ previewData[index].head.trafName || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">航次号：</span>{{ previewData[index].head.voyNo || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">提单号：</span>{{ previewData[index].head.billNo || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">启运港：</span>{{ previewData[index].head.despPortCode || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">指运港：</span>{{ previewData[index].head.distinatePort || '-' }}</div>
                </div>
                <div class="grid grid-cols-2 border-b border-gray-200">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">申报地海关：</span>{{ previewData[index].head.customMaster || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">进出境海关：</span>{{ previewData[index].head.ieCustom || '-' }}</div>
                </div>
                <div class="grid grid-cols-2">
                  <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">存放地点：</span>{{ previewData[index].head.goodsPlace || '-' }}</div>
                  <div class="px-2 py-1"><span class="text-gray-500">入境口岸：</span>{{ previewData[index].head.entyPortCode || '-' }}</div>
                </div>
              </div>
            </div>
            <div class="grid grid-cols-6 border-t border-gray-200">
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">监管方式：</span>{{ previewData[index].head.supeMode || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">征免性质：</span>{{ previewData[index].head.cutMode || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">成交方式：</span>{{ previewData[index].head.transMode || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">运费：</span>{{ formatFee(previewData[index].head.feeMark, previewData[index].head.feeRate, previewData[index].head.feeCurr) }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">保险费：</span>{{ formatFee(previewData[index].head.insurMark, previewData[index].head.insurRate, previewData[index].head.insurCurr) }}</div>
              <div class="px-2 py-1"><span class="text-gray-500">杂费：</span>{{ formatFee(previewData[index].head.otherMark, previewData[index].head.otherRate, previewData[index].head.otherCurr) }}</div>
            </div>
            <div class="grid grid-cols-6 border-t border-gray-200">
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">件数：</span>{{ previewData[index].head.packNm || 0 }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">毛重：</span>{{ previewData[index].head.grossWet || 0 }} kg</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">净重：</span>{{ previewData[index].head.netWt || 0 }} kg</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">包装种类：</span>{{ previewData[index].head.wrapType || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">币制：</span>{{ previewData[index].head.feeCurr || '-' }}</div>
              <div class="px-2 py-1"><span class="text-gray-500">商品项数：</span>{{ previewData[index].head.cusDeclareGoods?.length || 0 }}</div>
            </div>
            <div class="grid grid-cols-4 border-t border-gray-200">
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">备案号：</span>{{ previewData[index].head.manualNo || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">关联备案：</span>{{ previewData[index].head.rltManualNo || '-' }}</div>
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">许可证：</span>{{ previewData[index].head.licenseNo || '-' }}</div>
              <div class="px-2 py-1"><span class="text-gray-500">合同号：</span>{{ previewData[index].head.contrNo || '-' }}</div>
            </div>
            <div class="grid grid-cols-2 border-t border-gray-200">
              <div class="px-2 py-1 border-r border-gray-200"><span class="text-gray-500">标记唛码：</span>{{ previewData[index].head.markNo || '-' }}</div>
              <div class="px-2 py-1"><span class="text-gray-500">备注：</span>{{ previewData[index].head.remark || '-' }}</div>
            </div>
          </div>

          <div class="flex justify-between items-center">
            <span class="text-sm font-medium">商品明细（共 {{ previewData[index].head.cusDeclareGoods?.length || 0 }} 项，总金额 {{ getSummaryAmount(index) }} {{ previewData[index].head.feeCurr || 'USD' }}）</span>
            <el-button size="small" type="primary" @click="handleExportRow(row)">导出Excel</el-button>
          </div>

          <el-table :data="previewData[index].head.cusDeclareGoods || []" border size="small" :max-height="350">
            <el-table-column label="项号" prop="gdsNo" width="50" align="center" fixed="left" />
            <el-table-column label="商品编码" prop="gdsHsCode" width="110" show-overflow-tooltip>
              <template #default="{ row }">
                <span :class="{ 'text-red-600 font-bold': !row.gdsHsCode }">{{ row.gdsHsCode || '缺失' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="商品名称" prop="gdsName" min-width="120" show-overflow-tooltip />
            <el-table-column label="规格型号" prop="gdsModelDesc" min-width="120" show-overflow-tooltip>
              <template #default="{ row }">
                <span :class="{ 'text-orange-600': !row.gdsModelDesc }">{{ row.gdsModelDesc || '缺失' }}</span>
              </template>
            </el-table-column>
            <el-table-column label="数量" prop="declQty" width="80" align="right" />
            <el-table-column label="单位" prop="declUnit" width="50" align="center" />
            <el-table-column label="单价" prop="declPrice" width="80" align="right">
              <template #default="{ row }">{{ row.declPrice?.toFixed(2) ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="总价" prop="declPriceTotal" width="90" align="right">
              <template #default="{ row }">{{ row.declPriceTotal?.toFixed(2) ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="币制" prop="declCurr" width="50" align="center" />
            <el-table-column label="原产国" prop="originCountry" width="60" align="center" />
            <el-table-column label="征免" prop="dutyMode" width="50" align="center" />
            <el-table-column label="款式编号" prop="styleNo" width="100" show-overflow-tooltip />
            <el-table-column label="款式名称" prop="styleName" width="120" show-overflow-tooltip />
            <el-table-column label="物料编码" prop="materialCode" width="100" show-overflow-tooltip />
            <el-table-column label="物料名称" prop="materialName" width="120" show-overflow-tooltip />
          </el-table>
        </div>

        <div v-else class="text-center py-4 text-gray-500">加载中...</div>
      </el-tab-pane>
    </el-tabs>
  </app-panel>
</template>

<script lang="ts" setup>
import { ref, watch } from 'vue';
import { Document, DocumentAdd, Refresh, Loading } from '@element-plus/icons-vue';
import AppPanel from '@/framework/component/AppPanel.vue';
import notifier from '@/framework/util/Notifier.ts';
import type { CustomsAcceptanceFileDto } from '@/application/api/customsAcceptanceApi';
import type { CustomsAcceptancePreviewDto } from '@/application/model/dto/CustomsAcceptancePreviewDto';
import customsAcceptanceApi from '@/application/api/customsAcceptanceApi.ts';

const props = defineProps<{ acceptanceId: number | undefined }>();

const rows = ref<CustomsAcceptanceFileDto[]>([]);
const previewData = ref<CustomsAcceptancePreviewDto[]>([]);
const loading = ref(false);
const generating = ref(false);
const activeTab = ref('');

const getTabLabel = (row: CustomsAcceptanceFileDto) => {
  return row.goodType === 'BULK' ? row.groupEmlNo || row.invoiceNo || `报关单${row.id}` : row.invoiceNo || `报关单${row.id}`;
};

const roundMoney = (n: number): number => Math.round(Number(n) * 100) / 100;

const getSummaryAmount = (index: number) => {
  const goods = previewData.value[index]?.head?.cusDeclareGoods || [];
  return goods.reduce((sum, g) => sum + roundMoney(Number(g.declPriceTotal) || 0), 0).toFixed(2);
};

const formatFee = (mark?: string, rate?: number, curr?: string) => {
  if (!rate) return '-';
  const unit = mark === '1' ? '率' : mark === '2' ? curr || '' : curr || '';
  return `${rate}${unit}`;
};

const load = async () => {
  if (!props.acceptanceId) {
    rows.value = [];
    previewData.value = [];
    return;
  }
  loading.value = true;
  try {
    rows.value = await customsAcceptanceApi.listDocuments(props.acceptanceId);
    if (rows.value.length > 0) {
      activeTab.value = String(rows.value[0].id);
      previewData.value = await customsAcceptanceApi.previewDocuments(props.acceptanceId);
    }
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '加载失败');
  } finally {
    loading.value = false;
  }
};

const handleGenerate = async () => {
  if (!props.acceptanceId) return;
  generating.value = true;
  try {
    await customsAcceptanceApi.generateDocuments(props.acceptanceId);
    notifier.messageSuccess('生成成功');
    await load();
  } catch (e) {
    notifier.messageError((e as Error)?.message ?? '生成失败');
  } finally {
    generating.value = false;
  }
};

const handleExportRow = (row: CustomsAcceptanceFileDto) => {
  if (!row?.id) return;
  customsAcceptanceApi.exportDocument(row.id);
};

watch(() => props.acceptanceId, load, { immediate: true });
</script>
