<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <template #buttons>
      <el-button-group>
        <el-button :icon="Upload" type="primary" @click="triggerImport">导入</el-button>
        <el-button :icon="Check" :disabled="!canSubmit" type="success" @click="handleSubmit">提交</el-button>
      </el-button-group>
      <input ref="importInputRef" accept=".xls,.xlsx" type="file" style="display: none" @change="handleImportFile" />
    </template>
    <div class="space-y-4">
      <app-panel title="手册表头信息">
        <template #default>
          <el-descriptions :column="5" border>
            <el-descriptions-item label="加工厂">{{ detail.data?.factory?.shortName }}</el-descriptions-item>
            <el-descriptions-item label="预录入统一编号">{{ detail.data?.seqNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="手册编号">{{ detail.data?.emlNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="手册类型">{{ detail.data?.emlType ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <app-dict-render :dictionary="SysDictionary.SasNptsEmlHeadStatus" :value="detail.data?.status" />
            </el-descriptions-item>
            <el-descriptions-item label="企业预录入编号">{{ detail.data?.etpsPreentNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报类型">{{ detail.data?.dclType ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="主管关区">{{ detail.data?.masterCus ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="经营企业社会信用代码">{{ detail.data?.bizopEtpsSccd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="经营企业编码">{{ detail.data?.bizopEtpsno ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="经营企业名称">{{ detail.data?.bizopEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="收发货企业社会信用代码">{{ detail.data?.rvsngdEtpsSccd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货企业编码">{{ detail.data?.rcvgdEtpsno ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="收发货企业名称">{{ detail.data?.rcvgdEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="收货企业地区">{{ detail.data?.rcvgdEtpsDt ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报企业类型">{{ detail.data?.dclEtpsType ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报企业社会信用代码">{{ detail.data?.dclEtpsSccd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报企业编码">{{ detail.data?.dclEtpsno ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报企业名称" :span="2">{{ detail.data?.dclEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报时间">{{ detail.data?.dclTime ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="监管方式">{{ detail.data?.supvMode ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="业务批准证编号">{{ detail.data?.apcretNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="进口合同号">{{ detail.data?.impCtrtNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="出口合同号">{{ detail.data?.expCtrtNo ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="有效期">{{ detail.data?.validDate ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="征免性质">{{ detail.data?.reduNatr ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="加工种类">{{ detail.data?.produceType ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="进出口岸">{{ detail.data?.impexpPort ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="单耗申报环节">{{ detail.data?.ucnsDclSeg ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="手册用途">{{ detail.data?.stnderBank ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="加工生产能力">{{ detail.data?.productRatio ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="进口币制">{{ detail.data?.impCurr ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="出口币制">{{ detail.data?.expCurr ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="申报来源标志">{{ detail.data?.dclTypeMark ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="暂停进出口标记">{{ detail.data?.pauseImpexpMark ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位名称">{{ detail.data?.inputEtpsNm ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位统一社会信用代码">{{ detail.data?.inputEtpsSccd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="录入单位代码">{{ detail.data?.inputEtpsTypecd ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="录入时间">{{ detail.data?.inputTime ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ detail.data?.linkMan ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系人电话">{{ detail.data?.linkManTel ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="重点标识">{{ detail.data?.col1 ?? '-' }}</el-descriptions-item>
            <el-descriptions-item label="备注" :span="3">{{ detail.data?.rmk ?? '-' }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </app-panel>

      <app-panel title="料件表体">
        <el-table :data="detail.data?.sasNptsEmlImgs ?? []" border empty-text="暂无料件" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gdsSeqNo" width="70" align="right" />
          <el-table-column label="商品料号" prop="gdsMtno" width="120" />
          <el-table-column label="商品编码" prop="gdeCd" width="100" />
          <el-table-column label="商品名称" prop="gdsNm" min-width="140" />
          <el-table-column label="规格型号" prop="endprdGdsSpcfModelDesc" min-width="120" />
          <el-table-column label="备案数量" prop="dclQty" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="已进口数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.impQty)">{{ formatNum(row.impQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="可进口数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.theorRemainImpQty)">{{ formatNum(row.theorRemainImpQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="已消耗数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.expConsumeQty)">{{ formatNum(row.expConsumeQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="可消耗数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.theorRemainExpConsumeQty)">{{ formatNum(row.theorRemainExpConsumeQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="申报单价" prop="dclUprcAmt" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="申报总价" prop="dclTotalAmt" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="币制" prop="dclCurr" width="70" />
          <el-table-column label="原产国" prop="natcd" width="80" />
        </el-table>
      </app-panel>

      <app-panel title="成品表体">
        <el-table :data="detail.data?.sasNptsEmlExgs ?? []" border empty-text="暂无成品" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gdsSeqNo" width="70" align="right" />
          <el-table-column label="商品料号" prop="gdsMtno" width="120" />
          <el-table-column label="商品编码" prop="gdeCd" width="100" />
          <el-table-column label="商品名称" prop="gdsNm" min-width="140" />
          <el-table-column label="规格型号" prop="endprdGdsSpcfModelDesc" min-width="120" />
          <el-table-column label="备案数量" prop="dclQty" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="已出口数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.expQty)">{{ formatNum(row.expQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="可出口数量" width="100" align="right">
            <template #default="{ row }">
              <span :class="numClass(row.theorRemainExpQty)">{{ formatNum(row.theorRemainExpQty) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="申报单价" prop="dclUprcAmt" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="申报总价" prop="dclTotalAmt" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="币制" prop="dclCurr" width="70" />
        </el-table>
      </app-panel>
      <app-panel title="单耗表体">
        <el-table :data="detail.data?.sasNptsEmlConsumes ?? []" border empty-text="暂无单耗" row-key="id" show-overflow-tooltip>
          <el-table-column label="序号" prop="gseqNo" width="70" align="right" />
          <el-table-column label="成品序号" prop="endprdSeqNo" width="90" align="right" />
          <el-table-column label="成品料号" prop="endprdGdsMtno" width="120" />
          <el-table-column label="成品商品名称" prop="endprdGdsNm" min-width="120" />
          <el-table-column label="料件序号" prop="mtpckSeqNo" width="90" align="right" />
          <el-table-column label="料件料号" prop="mtpckGdsMtno" width="120" />
          <el-table-column label="料件商品名称" prop="mtpckGdsNm" min-width="120" />
          <el-table-column label="净耗数量" prop="netUseupQty" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="有形损耗率" prop="tgblLossRate" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="无形损耗率" prop="intgbLossRate" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
          <el-table-column label="单耗" prop="mtpckUcnsQty" width="100" align="right" :formatter="appGridFormatter.stripNumber()" />
        </el-table>
      </app-panel>
      <app-panel title="关联排产">
        <template #buttons>
          <el-button :icon="Plus" size="small" @click="handleOpenBindDialog">添加排产</el-button>
        </template>
        <el-table :data="scheduleList" border empty-text="暂无关联排产" row-key="id" show-overflow-tooltip>
          <el-table-column label="订单编号" width="130">
            <template #default="{ row }">
              {{ row.bulkOrder?.no || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="PO号" width="100">
            <template #default="{ row }">
              {{ row.bulkOrder?.po }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
            </template>
          </el-table-column>
          <el-table-column label="要求出厂日" width="100">
            <template #default="{ row }">
              {{ row.bulkOrder?.requiredFactoryDate ? utils.formatter.date(row.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="工厂交期" width="130">
            <template #default="{ row }">
              <span v-if="row.deliveryDate" :class="{ 'font-bold text-red-600': isDelayed(row) }">
                {{ utils.formatter.date(row.deliveryDate, SystemConsts.format_date) }}
                <span v-if="isDelayed(row)" class="text-red-600 ml-1">⚠️延迟</span>
              </span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="排产状态" width="120">
            <template #default="{ row }">
              <app-dict-render v-if="row.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="核料状态" width="140">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialCheckProgress" :value="row.materialCheckProgress" />
            </template>
          </el-table-column>
          <el-table-column label="出运状态" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isShipped" size="small" type="success">已出运</app-tag>
              <app-tag v-else size="small" type="info">未出运</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="工厂" width="120">
            <template #default="{ row }">
              <span>{{ row.factory?.shortName || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="生产地域" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.factory?.region" :dictionary="SysDictionary.Region" :value="row.factory.region" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" />
          <el-table-column label="颜色" prop="bulkOrder.color" width="80" />
          <el-table-column label="季节" prop="style.styleSeason" width="80" />
          <el-table-column label="年份" prop="style.styleYear" width="60" align="center" />
          <el-table-column label="排产数量" width="100" align="right">
            <template #default="{ row }">
              <span class="font-semibold">{{ utils.formatter.number(row.scheduleQty || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="加工单价" width="110" align="right">
            <template #default="{ row }">
              <span class="text-orange-600">{{ row.unitPrice != null ? formatScheduleMoney(row.unitPrice, row.currency) : '待定' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="加工费合计" width="110" align="right">
            <template #default="{ row }">
              <span class="font-bold text-orange-600">{{ row.productionAmount != null ? formatScheduleMoney(row.productionAmount, row.currency) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="生产进度" width="120">
            <template #default="{ row }">
              <progress-line :total="row.scheduleQty || 0" :value="row.producedQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="走货进度" width="120">
            <template #default="{ row }">
              <progress-line :total="row.scheduleQty || 0" :value="row.deliveredQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
      <app-panel title="文件记录">
        <el-table :data="fileList" border empty-text="暂无上传文件（导入 Excel 后将在此展示）" row-key="id" show-overflow-tooltip>
          <el-table-column label="上传时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)" />
          <el-table-column label="文件名" prop="originalName" min-width="200" show-overflow-tooltip />
          <el-table-column label="文件大小" prop="size" width="130" align="right">
            <template #default="{ row }">
              {{ row.size != null ? utils.formatter.fileSize(row.size) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" fixed="right" width="100">
            <template #default="{ row }">
              <el-button v-if="row.id" :icon="Download" size="small" @click="handleDownloadFile(row)">下载</el-button>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <el-dialog v-model="bindDialogVisible" title="添加排产" width="95%" append-to-body top="3vh">
      <div class="h-[68vh] overflow-auto">
        <el-table :data="availableSchedules" border height="100%" row-key="id" show-overflow-tooltip @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="50" />
          <el-table-column label="订单编号" prop="bulkOrder.no" width="130">
            <template #default="{ row }">
              {{ row.bulkOrder?.no || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="PO号" width="100">
            <template #default="{ row }">
              {{ row.bulkOrder?.po }}{{ row.bulkOrder?.poItem ? '-' + row.bulkOrder.poItem : '' }}
            </template>
          </el-table-column>
          <el-table-column label="要求出厂日" width="100">
            <template #default="{ row }">
              {{ row.bulkOrder?.requiredFactoryDate ? utils.formatter.date(row.bulkOrder.requiredFactoryDate, SystemConsts.format_date) : '-' }}
            </template>
          </el-table-column>
          <el-table-column label="工厂交期" width="130">
            <template #default="{ row }">
              <span v-if="row.deliveryDate" :class="{ 'font-bold text-red-600': isDelayed(row) }">
                {{ utils.formatter.date(row.deliveryDate, SystemConsts.format_date) }}
                <span v-if="isDelayed(row)" class="text-red-600 ml-1">⚠️延迟</span>
              </span>
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="排产状态" width="130">
            <template #default="{ row }">
              <app-dict-render v-if="row.status" :dictionary="SysDictionary.ProductionScheduleStatus" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="核料状态" width="140">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.MaterialCheckProgress" :value="row.materialCheckProgress" />
            </template>
          </el-table-column>
          <el-table-column label="出运状态" width="80" align="center">
            <template #default="{ row }">
              <app-tag v-if="row.isShipped" size="small" type="success">已出运</app-tag>
              <app-tag v-else size="small" type="info">未出运</app-tag>
            </template>
          </el-table-column>
          <el-table-column label="工厂" width="120">
            <template #default="{ row }">
              <span v-if="row.factory?.shortName">{{ row.factory.shortName }}</span>
              <span v-else class="italic text-red-600">尚未排产</span>
            </template>
          </el-table-column>
          <el-table-column label="生产地域" width="80" align="center">
            <template #default="{ row }">
              <app-dict-render v-if="row.factory?.region" :dictionary="SysDictionary.Region" :value="row.factory.region" />
              <span v-else class="text-gray-400">-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customer.shortName" width="120" />
          <el-table-column label="大货款号" prop="style.bulkStyleNo" width="120" />
          <el-table-column label="颜色" prop="bulkOrder.color" width="80" />
          <el-table-column label="季节" prop="style.styleSeason" width="80" />
          <el-table-column label="年份" prop="style.styleYear" width="60" align="center" />
          <el-table-column label="排产数量" width="100" align="right">
            <template #default="{ row }">
              <span class="font-semibold">{{ utils.formatter.number(row.scheduleQty || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="加工单价" width="110" align="right">
            <template #default="{ row }">
              <span class="text-orange-600">{{ row.unitPrice != null ? formatScheduleMoney(row.unitPrice, row.currency) : '待定' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="加工费合计" width="110" align="right">
            <template #default="{ row }">
              <span class="font-bold text-orange-600">{{ row.productionAmount != null ? formatScheduleMoney(row.productionAmount, row.currency) : '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="生产进度" width="120">
            <template #default="{ row }">
              <progress-line :total="row.scheduleQty || 0" :value="row.producedQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
          <el-table-column label="走货进度" width="120">
            <template #default="{ row }">
              <progress-line :total="row.scheduleQty || 0" :value="row.deliveredQty || 0" warning-if-overflow />
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <el-button @click="bindDialogVisible = false">取消</el-button>
        <el-button :loading="bindLoading" :disabled="selectedSchedules.length === 0" type="primary" @click="handleConfirmBind">确认关联</el-button>
      </template>
    </el-dialog>
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, watch } from 'vue';
import sasNptsEmlApi from '@/application/api/sasNptsEmlApi.ts';
import type { SasNptsEmlHeadDto } from '@/application/model/dto/SasNptsEmlHeadDto.ts';
import type { ProductionScheduleDto } from '@/application/model/dto/ProductionScheduleDto.ts';
import useDataDetail from '@/framework/util/useDataDetail.ts';
import AppPanel from '@/framework/component/AppPanel.vue';
import AppPage from '@/framework/layout/AppPage.vue';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import Notifier from '@/framework/util/Notifier.ts';
import AppDictRender from '@/framework/component/AppDictRender.vue';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import { Check, Download, Plus, Upload } from '@element-plus/icons-vue';
import factoryApi from '@/application/api/factoryApi.ts';
import sysFileApi from '@/application/api/sysFileApi.ts';
import type { SysFileDto } from '@/application/model/dto/SysFileDto.ts';
import utils from '@/framework/util/Utils.ts';
import { SystemConsts } from '@/application/common/SystemConsts';
import ProgressLine from '@/application/view/common/ProgressLine.vue';
import AppTag from '@/framework/component/AppTag.vue';

const props = defineProps<{ id: number }>();
const emit = defineEmits<{ (e: 'back'): void }>();

const detail = useDataDetail<SasNptsEmlHeadDto>();
const importInputRef = ref<HTMLInputElement | null>(null);
const hasImportedSinceLoad = ref(false);
const fileList = ref<SysFileDto[]>([]);
const scheduleList = ref<ProductionScheduleDto[]>([]);

const bindDialogVisible = ref(false);
const bindLoading = ref(false);
const availableSchedules = ref<ProductionScheduleDto[]>([]);
const selectedSchedules = ref<ProductionScheduleDto[]>([]);

const canSubmit = computed(() => {
  const status = detail.data?.status;
  if (!status || status !== 'EFFECTIVE') {
    return true;
  }
  return hasImportedSinceLoad.value;
});

function formatNum(value: any): string {
  if (value == null || value === '') return '-';
  const n = Number(value);
  if (isNaN(n)) return '-';
  return n.toLocaleString('en-US', { minimumFractionDigits: 0, maximumFractionDigits: 20 });
}

const formatScheduleMoney = (amount: number, currency?: string) => utils.formatter.money(amount, { currency: currency || 'CNY', digits: 2 });

const isDelayed = (row: ProductionScheduleDto) => {
  if (!row.deliveryDate || !row.bulkOrder?.requiredFactoryDate) return false;
  return row.deliveryDate > row.bulkOrder.requiredFactoryDate;
};

function numClass(value: any): string {
  if (value == null || value === '') return 'text-gray-300';
  const n = Number(value);
  if (isNaN(n)) return 'text-gray-300';
  if (n > 0) return 'text-green-600 font-semibold';
  if (n < 0) return 'text-red-600 font-semibold';
  return 'text-gray-400 font-semibold';
}

const loadFileList = async () => {
  if (!props.id) {
    fileList.value = [];
    return;
  }
  try {
    fileList.value = (await sasNptsEmlApi.listFilesByEmlHeadId(props.id)) ?? [];
  } catch {
    fileList.value = [];
  }
};

const loadScheduleList = async () => {
  if (!props.id) {
    scheduleList.value = [];
    return;
  }
  try {
    scheduleList.value = (await sasNptsEmlApi.listSchedulesByEmlHeadId(props.id)) ?? [];
  } catch {
    scheduleList.value = [];
  }
};

const loadDetail = async () => {
  if (!props.id) return;
  detail.startLoading();
  try {
    const data = await sasNptsEmlApi.getById(props.id);
    if (data == null) {
      Notifier.messageWarning('手册不存在');
      emit('back');
      return;
    }
    detail.load(data);
    hasImportedSinceLoad.value = false;
    await loadFileList();
    await loadScheduleList();
  } catch {
    Notifier.messageWarning('手册不存在或加载失败');
    emit('back');
  } finally {
    detail.finishLoading();
  }
};

const triggerImport = () => {
  importInputRef.value?.click();
};

const handleImportFile = async (e: Event) => {
  const target = e.target as HTMLInputElement;
  const file = target.files?.[0];
  if (!file) return;
  target.value = '';
  try {
    const result = await sasNptsEmlApi.importExcel(file, props.id);
    if (result?.success) {
      Notifier.messageSuccess(`导入成功：料件${result.imgCount ?? 0}条，成品${result.exgCount ?? 0}条，单耗${result.consumeCount ?? 0}条`);
      hasImportedSinceLoad.value = true;
      await loadDetail();
    } else {
      Notifier.messageWarning(result?.message || '导入失败');
    }
  } catch (err) {
    Notifier.messageError((err as Error).message || '导入失败');
  }
};

const handleDownloadFile = async (file: SysFileDto) => {
  if (!file?.id) return;
  try {
    await sysFileApi.download(file.id);
  } catch {
    Notifier.messageError('文件下载失败');
  }
};

const handleSubmit = async () => {
  if (!detail.data?.id) return;
  if (!detail.data.emlNo) {
    Notifier.messageWarning('手册编号为空，不能提交');
    return;
  }

  // 提示性校验：加工厂名称与收发货企业名称不一致时，先弹 confirm 再提交
  if (detail.data.factoryId && detail.data.rcvgdEtpsNm) {
    try {
      const factory = await factoryApi.getById(detail.data.factoryId);
      const factoryName = factory?.shortName?.trim();
      const rcvgdName = detail.data.rcvgdEtpsNm.trim();
      if (factoryName && rcvgdName && factoryName !== rcvgdName) {
        try {
          await Notifier.messageConfirm('加工厂名称与收发货企业名称不一致，确认无误请继续提交。');
        } catch {
          // 用户取消
          return;
        }
      }
    } catch {
      // 工厂信息获取失败时，不阻断提交，仅忽略这一步校验
    }
  }

  try {
    const dto = await sasNptsEmlApi.submit(detail.data.id, false);
    detail.load(dto);
    Notifier.messageSuccess('提交成功');
  } catch (err) {
    Notifier.messageError((err as Error).message || '提交失败');
  }
};

const handleOpenBindDialog = async () => {
  if (!detail.data?.factoryId) {
    Notifier.messageWarning('手册未关联加工厂，无法添加排产');
    return;
  }
  bindDialogVisible.value = true;
  selectedSchedules.value = [];
  try {
    availableSchedules.value = (await sasNptsEmlApi.listAvailableSchedules(detail.data.factoryId)) ?? [];
  } catch {
    availableSchedules.value = [];
    Notifier.messageError('获取可用排产列表失败');
  }
};

const handleSelectionChange = (rows: ProductionScheduleDto[]) => {
  selectedSchedules.value = rows;
};

const handleConfirmBind = async () => {
  if (selectedSchedules.value.length === 0) return;
  bindLoading.value = true;
  try {
    const ids = selectedSchedules.value.map(s => s.id!).filter(Boolean);
    await sasNptsEmlApi.bindSchedulesToEml(props.id, ids);
    Notifier.messageSuccess(`成功关联 ${ids.length} 个排产`);
    bindDialogVisible.value = false;
    await loadScheduleList();
  } catch (err) {
    Notifier.messageError((err as Error).message || '关联排产失败');
  } finally {
    bindLoading.value = false;
  }
};

watch(() => props.id, loadDetail, { immediate: true });
</script>
