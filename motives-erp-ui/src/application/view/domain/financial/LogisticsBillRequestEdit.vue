<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <div v-if="detail.data" class="space-y-1">
      <app-panel :icon="Document" :is-loading="detail.isLoading" title="基础信息">
        <template #title>
          <div class="space-x-1 flex">
            <span>账单</span>
            <span>{{ detail.data.no }}</span>
            <div class="flex gap-3 justify-center pl-4">
              <div class="flex items-center space-x-1">
                <app-dict-render :dictionary="SysDictionary.LogisticsBillRequestStatus" :value="detail.data.status"/>
              </div>
            </div>
          </div>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">
              保存
            </el-button>
            <el-button v-if="!detail.isEditing && LogisticsBillRequestService.canEdit(detail.data)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">
              编辑
            </el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">
              取消
            </el-button>
            <el-button :disabled="!LogisticsBillRequestService.canSubmit(detail.data)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">
              提交
            </el-button>
            <el-button :disabled="!LogisticsBillRequestService.canDelete(detail.data)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">
              删除
            </el-button>
          </el-button-group>
        </template>
        <div class="px-2 py-2">
          <el-form ref="formRef" :model="detail.data" :disabled="!detail.isEditing" label-width="8em" class="grid grid-cols-3 gap-x-4 gap-y-2 pr-24">
            <el-form-item label="费用类型" prop="feeType">
              <app-dict-select
                v-if="detail.isEditing"
                v-model="detail.data.feeType"
                :dictionary="SysDictionary.LogisticsBillRequestFeeType"
                clearable
                placeholder="请选择费用类型"
                class="w-full"
              />
              <app-dict-render
                v-else
                :dictionary="SysDictionary.LogisticsBillRequestFeeType"
                :value="detail.data.feeType"
              />
            </el-form-item>
            <el-form-item label="收款方类型" prop="payeeType">
              <app-dict-select
                v-if="detail.isEditing"
                v-model="detail.data.payeeType"
                :dictionary="SysDictionary.LogisticsBillRequestPayeeType"
                clearable
                placeholder="请选择收款方类型"
                class="w-full"
              />
              <app-dict-render
                v-else
                :dictionary="SysDictionary.LogisticsBillRequestPayeeType"
                :value="detail.data.payeeType"
              />
            </el-form-item>
            <el-form-item label="收款方" prop="forwarderId" :rules="[{required: true, message: '收款方必填'}]">
              <forwarder-select-v2 v-if="detail.isEditing" v-model="detail.data.forwarderId"/>
              <span v-else>{{ detail.data.forwarderVo?.shortName || detail.data.forwarderVo?.name || "-" }}</span>
            </el-form-item>
            <el-form-item label="币种" prop="currency" :rules="[{required: true, message: '币种必选'}]">
              <app-dict-select
                v-if="detail.isEditing"
                v-model="detail.data.currency"
                :dictionary="BizDictionary.Currency"
                clearable
                placeholder="请选择币种"
                class="w-full"
              />
              <app-dict-render
                v-else
                :dictionary="BizDictionary.Currency"
                :value="detail.data.currency"
              />
            </el-form-item>
            <el-form-item label="总金额" prop="totalAmount">
              <span>{{ utils.formatter.money(detail.data.totalAmount ?? 0, {currency: detail.data.currency || SystemConsts.default_currency}) }}</span>
            </el-form-item>
            <el-form-item label="是否垫付" prop="advancePayment">
              <el-switch v-if="detail.isEditing" v-model="detail.data.advancePayment"/>
              <span v-else>{{ detail.data.advancePayment ? "是" : "否" }}</span>
            </el-form-item>
            <el-form-item label="付款状态" prop="paymentStatus">
              <el-tag v-if="detail.data.paymentStatus === 'PAID'" type="success" size="small">已付款</el-tag>
              <el-tag v-else-if="detail.data.paymentStatus === 'PARTIAL_PAID'" type="warning" size="small">部分付款</el-tag>
              <el-tag v-else type="info" size="small">未付款</el-tag>
            </el-form-item>
            <el-form-item class="col-span-3" label="备注" prop="remark">
              <el-input
                v-if="detail.isEditing"
                v-model.trim="detail.data.remark"
                :rows="3"
                clearable
                maxlength="500"
                type="textarea"
              />
              <span v-else>{{ detail.data.remark || "-" }}</span>
            </el-form-item>
          </el-form>
        </div>
      </app-panel>

      <app-panel :icon="Cpu" title="汇总信息">
        <el-table
          :data="summaryList"
          :span-method="summarySpanMethod"
          :row-class-name="summaryRowClassName"
          :summary-method="summaryMethod"
          border
          empty-text="暂无汇总"
          show-overflow-tooltip
          show-summary
          style="max-width: 720px"
        >
          <el-table-column label="部门" prop="deptId" min-width="100">
            <template #default="{ row }">
              <span v-if="row.deptId == null || !row.customerShortName">未分配</span>
              <span v-else>{{ row.deptName || row.deptId }}</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="customerShortName" min-width="140">
            <template #default="{ row }">
              <span v-if="row.deptId == null || !row.customerShortName">未分配</span>
              <span v-else>{{ row.customerShortName }}</span>
            </template>
          </el-table-column>
          <el-table-column label="类型" prop="type" min-width="80">
            <template #default="{ row }">
              <span>{{ row.type === 'TAX' ? '税金' : '运费' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="金额" prop="amount" width="140" align="right">
            <template #default="{ row }">{{ utils.formatter.money(row.amount ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</template>
          </el-table-column>
          <el-table-column label="票数" prop="ticketCount" width="100" align="right"/>
        </el-table>
      </app-panel>

      <app-panel :icon="List" title="部门列表">
        <el-table :data="detail.data?.depts || []" border size="small" row-key="id" style="max-width: 720px">
          <el-table-column label="部门" prop="deptName" width="150"/>
          <el-table-column label="费用总额" prop="amount" width="120" align="right">
            <template #default="{ row }">
              {{ utils.formatter.money(row.amount ?? 0, { currency: detail.data?.currency || SystemConsts.default_currency }) }}
            </template>
          </el-table-column>
          <el-table-column label="付款公司" min-width="200">
            <template #default="{ row }">
              <company-select
                v-if="LogisticsBillRequestService.canEdit(detail.data)"
                v-model="row.companyId"
                @change="handleDeptCompanyChange(row)"
              />
              <span v-else>{{ row.company?.name || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column label="是否付款" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isPaid" type="success" size="small">已付款</el-tag>
              <el-tag v-else type="info" size="small">未付款</el-tag>
            </template>
          </el-table-column>
        </el-table>
        <div v-if="hasUnboundDept" class="mt-2 text-red-500">
          存在未绑定付款方的部门，无法提交
        </div>
        <div v-else-if="detail.data?.depts?.length" class="mt-2 text-gray-500">
          共 {{ detail.data?.depts?.length }} 个部门，均已绑定付款方
        </div>
        <div v-else class="mt-2 text-gray-400">
          暂无部门数据，请先确认账单明细
        </div>
      </app-panel>

      <app-panel :icon="List" title="账单明细" class="mb-8">
        <template #buttons>
          <el-button
            :disabled="!LogisticsBillRequestService.canEdit(detail.data)"
            :icon="Upload"
            type="primary"
            @click="importDialogVisible = true"
          >
            导入
          </el-button>
          <el-button
            v-if="logisticsEditing"
            :icon="Check"
            :loading="detail.isWriting"
            type="success"
            @click="handleSaveLogistics"
          >
            保存
          </el-button>
          <el-button
            v-if="logisticsEditing"
            :icon="Back"
            :loading="detail.isWriting"
            @click="cancelEditLogistics"
          >
            取消
          </el-button>
        </template>
        <el-table
          :data="detail.data.logisticsBillRequestItems || []"
          :row-class-name="logisticsRowClassName"
          :row-key="getLogisticsRowKey"
          border
          empty-text="暂无账单明细"
          show-overflow-tooltip
          @row-dblclick="handleLogisticsRowDblclick"
        >
          <el-table-column label="#" type="index" width="50" fixed="left"/>
          <el-table-column label="状态" width="100" fixed="left">
            <template #default="{ row }">
              <app-dict-render :dictionary="SysDictionary.LogisticsBillRequestItemStatus" :value="row.status || 'UNCONFIRMED'"/>
            </template>
          </el-table-column>
          <el-table-column label="部门" width="150" fixed="left">
            <template #default="{ row, $index }">
              <div @dblclick.stop="handleLogisticsRowDblclick(row)">
                <dept-select
                  v-if="canEditLogisticsRow(row) && editingLogisticsRowIndex === $index"
                  v-model="row.deptId"
                  clearable
                  @change="(_id: number | null, dept: DingDeptDto | null) => { row.deptName = dept?.name ?? null }"
                />
                <span v-else>{{ row.deptName || row.deptId || "-" }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="客户" min-width="140" fixed="left">
            <template #default="{ row, $index }">
              <div @dblclick.stop="handleLogisticsRowDblclick(row)">
                <customer-select-v2
                  v-if="canEditLogisticsRow(row) && editingLogisticsRowIndex === $index"
                  v-model="row.customerId"
                  clearable
                  placeholder="客户"
                  @select="(customer: any) => { row.customerShortName = customer?.shortName || null }"
                />
                <span v-else>{{ row.customerShortName || "-" }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="物流公司" min-width="120">
            <template #default="{ row }">
              <forwarder-select-v2 v-if="detail.isEditing" v-model="row.forwarderId" clearable placeholder="物流公司"/>
              <span v-else>{{ row.forwarderShortName || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="费用类型" width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.feeType" clearable/>
              <span v-else>{{ row.feeType || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="账号" width="120">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.accountNo" clearable/>
              <span v-else>{{ row.accountNo || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="产品名称" width="140">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.productName" clearable/>
              <span v-else>{{ row.productName || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运单号" min-width="120">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.waybillNo" clearable/>
              <span v-else>{{ row.waybillNo || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="经手人" width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.handler" clearable/>
              <span v-else>{{ row.handler || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发件日期" width="120">
            <template #default="{ row }">
              <el-date-picker
                v-if="detail.isEditing"
                v-model="row.sendDate"
                :format="SystemConsts.format_date"
                :value-format="SystemConsts.format_date"
                clearable
                placeholder="日期"
                type="date"
              />
              <span v-else>{{ row.sendDate || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发件人" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.sender" clearable/>
              <span v-else>{{ row.sender || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发货地" min-width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.origin" clearable/>
              <span v-else>{{ row.origin || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发件人参考信息" min-width="140">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.senderReference" clearable/>
              <span v-else>{{ row.senderReference || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发件公司" min-width="140">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.senderCompany" clearable/>
              <span v-else>{{ row.senderCompany || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="收件人" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.receiver" clearable/>
              <span v-else>{{ row.receiver || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="目的地" min-width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.destination" clearable/>
              <span v-else>{{ row.destination || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="收件公司" min-width="140">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.receiverCompany" clearable/>
              <span v-else>{{ row.receiverCompany || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="计费重量" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.chargeWeight" clearable/>
              <span v-else>{{ row.chargeWeight || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="实际重量" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.actualWeight" clearable/>
              <span v-else>{{ row.actualWeight || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="体积" width="80">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.volume" clearable/>
              <span v-else>{{ row.volume || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="数量" width="80" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.quantity" type="number"/>
              <span v-else>{{ row.quantity ?? "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="运费" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.freightAmount" type="number"/>
              <span v-else>{{ utils.formatter.money(row.freightAmount ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="偏远地区费" width="120" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.remoteFee" type="number"/>
              <span v-else>{{ utils.formatter.money(row.remoteFee ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="超规格附加费" width="130" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.oversizeFee" type="number"/>
              <span v-else>{{ utils.formatter.money(row.oversizeFee ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="其他费用" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.otherFee" type="number"/>
              <span v-else>{{ utils.formatter.money(row.otherFee ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="结算金额" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.settleAmount" type="number"/>
              <span v-else>{{ utils.formatter.money(row.settleAmount ?? 0, {currency: detail.data?.currency || SystemConsts.default_currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" align="center">
            <template #default="{ row, $index }">
              <el-button-group>
                <el-button
                  v-if="LogisticsBillRequestService.canSubmitLogisticsBill(detail.data, row)"
                  size="small"
                  type="success"
                  @click="handleSubmitLogisticsBill(row)"
                >
                  确认
                </el-button>
                <el-button
                  v-if="LogisticsBillRequestService.canRevokeLogisticsBill(detail.data, row)"
                  size="small"
                  type="warning"
                  @click="handleRevokeLogisticsBill(row)"
                >
                  撤销
                </el-button>
                <el-button
                  :disabled="!LogisticsBillRequestService.canEdit(detail.data) || row.status === 'CONFIRMED'"
                  size="small"
                  type="danger"
                  @click="removeLogisticsRow(row, $index)"
                >
                  删除
                </el-button>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>
      </app-panel>
    </div>

    <logistics-bill-request-import-dialog
      v-model="importDialogVisible"
      :logistics-bill-request-id="detail.data?.id"
      @success="load()"
    />
  </app-page>
</template>

<script lang="ts" setup>
import { computed, ref, useTemplateRef } from 'vue';
import XEUtils from 'xe-utils';
import {Back, Check, Cpu, Delete, Document, Edit, List, Upload} from "@element-plus/icons-vue";
import {get} from "@vueuse/core";
import type {FormInstance} from "element-plus";
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import HeroHeader from "@/application/view/common/HeroHeader.vue";
import HeroStat from "@/application/view/common/HeroStat.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import logisticsBillRequestApi from "@/application/api/logisticsBillRequestApi.ts";
import type {LogisticsBillRequestDto} from "@/application/model/dto/LogisticsBillRequestDto.ts";
import type {LogisticsBillRequestItemDto} from "@/application/model/dto/LogisticsBillRequestItemDto.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import LogisticsBillRequestService from "@/application/service/LogisticsBillRequestService.ts";
import { SystemConsts } from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import LogisticsBillRequestImportDialog from "@/application/view/domain/financial/LogisticsBillRequestImportDialog.vue";
import type { DingDeptDto } from '@/application/model/dto/DingDeptDto.ts';

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits<{
  (e: "deleted"): void;
}>();

const detail = useDataDetail<LogisticsBillRequestDto>();
const formRef = useTemplateRef<FormInstance>("formRef");
const importDialogVisible = ref(false);
const editingLogisticsRowIndex = ref<number | null>(null);
const logisticsEditing = computed(() => editingLogisticsRowIndex.value != null);

const hasUnboundDept = computed(() => {
  const depts = detail.data?.depts;
  if (!depts || depts.length === 0) return false;
  return depts.some(d => !d.companyId);
});

const summaryList = computed(() => {
  const entries = detail.data?.entries ?? [];
  const list = [...entries];
  // 先按部门排序，再按客户、类型排序，方便前端合并同部门单元格
  list.sort((a, b) => {
    if (a.deptId === b.deptId) {
      const ac = a.customerShortName ?? "";
      const bc = b.customerShortName ?? "";
      if (ac === bc) {
        const at = a.type ?? "";
        const bt = b.type ?? "";
        return at.localeCompare(bt, "zh-CN");
      }
      return ac.localeCompare(bc, "zh-CN");
    }
    if (a.deptId == null) return 1;
    if (b.deptId == null) return -1;
    return a.deptId - b.deptId;
  });
  return list;
});

const summarySpanMethod = ({row, column, rowIndex}: any) => {
  if (column.property !== "deptId") {
    return {rowspan: 1, colspan: 1};
  }
  const list = summaryList.value;
  const currentDept = row.deptId;
  // 与上一行相同部门则合并（当前行不显示）
  if (rowIndex > 0 && list[rowIndex - 1].deptId === currentDept) {
    return {rowspan: 0, colspan: 0};
  }
  // 计算从当前行开始连续相同部门的行数
  let rowspan = 1;
  for (let i = rowIndex + 1; i < list.length; i++) {
    if (list[i].deptId === currentDept) {
      rowspan++;
    } else {
      break;
    }
  }
  return {rowspan, colspan: 1};
};

const summaryRowClassName = ({row}: any) => {
  if (row.deptId == null || !row.customerShortName) {
    return "summary-row-unfilled";
  }
  return "";
};

const summaryMethod = ({columns, data}: any) => {
  const sums: Array<string | number> = [];
  columns.forEach((column: any, index: number) => {
    if (index === 0) {
      sums[index] = "合计";
      return;
    }
    if (index === 1) {
      sums[index] = "";
      return;
    }
    if (column.property === "amount") {
      const totalAmount = data.reduce(
        (sum: number, row: any) => sum + (row.amount ?? 0),
        0,
      );
      sums[index] = utils.formatter.money(totalAmount, {
        currency: detail.data?.currency || SystemConsts.default_currency,
      });
      return;
    }
    if (column.property === "ticketCount") {
      const totalTickets = data.reduce(
        (sum: number, row: any) => sum + (row.ticketCount ?? 0),
        0,
      );
      sums[index] = totalTickets;
      return;
    }
    sums[index] = "";
  });
  return sums;
};

const logisticsRowClassName = ({row}: any) => {
  if (row.deptId == null || !row.customerShortName) {
    return "logistics-row-unfilled";
  }
  return "";
};

const load = async () => {
  if (!props.id || props.id < 0) {
    detail.load({
      logisticsBillRequestItems: [],
      advancePayment: false,
    } as LogisticsBillRequestDto);
    detail.startEdit();
    return;
  }
  try {
    detail.startLoading();
    const data = await logisticsBillRequestApi.getById(props.id);
    if (data) {
      detail.load(data);
    }
  } finally {
    detail.finishLoading();
  }
};

const handleCancelEdit = () => {
  detail.cancelEdit();
  get(formRef)?.clearValidate();
};

const handleSave = async () => {
  await get(formRef)?.validate();
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.save(detail.data as LogisticsBillRequestDto);
    detail.load(saved);
    detail.endEdit();
    Notifier.messageSuccess("物流账单已保存");
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  if (!detail.data?.id || detail.isWriting) return;
  await Notifier.messageConfirm("确认删除该物流账单吗？删除后不可恢复。");
  try {
    detail.startWriting();
    await logisticsBillRequestApi.delete(detail.data.id);
    Notifier.messageSuccess("物流账单已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!detail.data?.id || !LogisticsBillRequestService.canSubmit(detail.data)) return;
  await Notifier.messageConfirm("确认提交该物流账单吗？提交后不可修改和删除。");
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.submit(detail.data.id);
    detail.load(saved);
    Notifier.messageSuccess("物流账单已提交");
  } finally {
    detail.finishWriting();
  }
};

const getLogisticsRowKey = (row: LogisticsBillRequestItemDto, index: number) => row.id ?? `new-${index}`;

/** 单行保存后全量 load 会覆盖其它未保存行，合并保留其它行的本地编辑 */
const mergeLogisticsItemsAfterItemSave = (saved: LogisticsBillRequestDto, savedItemId: number) => {
  const oldItems: LogisticsBillRequestItemDto[] = XEUtils.clone(
    detail.data?.logisticsBillRequestItems ?? [],
    true,
  );
  detail.load(saved);
  const serverItems = saved.logisticsBillRequestItems;
  if (!detail.data?.logisticsBillRequestItems?.length || !serverItems?.length) {
    return;
  }
  detail.data.logisticsBillRequestItems = serverItems.map((serverRow) => {
    if (serverRow.id === savedItemId) {
      return (
        detail.data!.logisticsBillRequestItems!.find((r) => r.id === savedItemId) ?? serverRow
      );
    }
    const local = oldItems.find((l) => l.id === serverRow.id);
    return local != null ? XEUtils.clone(local, true) : XEUtils.clone(serverRow, true);
  });
};

const removeLogisticsRow = async (row: { id?: number }, index: number) => {
  if (!detail.data?.logisticsBillRequestItems || !detail.data.id) return;
  if (row.id != null) {
    await Notifier.messageConfirm("确认删除该账单明细吗？");
    try {
      detail.startWriting();
      const saved = await logisticsBillRequestApi.removeLogisticsBill(detail.data.id, row.id);
      detail.load(saved);
      Notifier.messageSuccess("已删除");
    } finally {
      detail.finishWriting();
    }
  } else {
    detail.data.logisticsBillRequestItems.splice(index, 1);
    if (editingLogisticsRowIndex.value === index) editingLogisticsRowIndex.value = null;
    else if (editingLogisticsRowIndex.value != null && editingLogisticsRowIndex.value > index) editingLogisticsRowIndex.value--;
  }
};

const cancelEditLogistics = async () => {
  if (!logisticsEditing.value) return;
  await load();
  editingLogisticsRowIndex.value = null;
};

const handleSubmitLogisticsBill = async (row: any) => {
  if (!detail.data?.id || !row.id) return;
  await Notifier.messageConfirm("确认提交该账单明细吗？提交后部门和客户不可修改。");
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.submitLogisticsBill(detail.data.id, row.id);
    detail.load(saved);
    Notifier.messageSuccess("账单明细已提交");
  } finally {
    detail.finishWriting();
  }
};

const handleRevokeLogisticsBill = async (row: any) => {
  if (!detail.data?.id || !row.id) return;
  await Notifier.messageConfirm("确认撤回该账单明细吗？撤回后可再次修改。");
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.revokeLogisticsBill(detail.data.id, row.id);
    detail.load(saved);
    Notifier.messageSuccess("账单明细已撤回");
  } finally {
    detail.finishWriting();
  }
};

const handleSaveLogistics = async () => {
  if (!detail.data?.id || editingLogisticsRowIndex.value == null || !detail.data.logisticsBillRequestItems) return;
  const row = detail.data.logisticsBillRequestItems[editingLogisticsRowIndex.value];
  if (!row) {
    editingLogisticsRowIndex.value = null;
    return;
  }
  const savedItemId = row.id;
  if (savedItemId == null) {
    Notifier.messageError("请先导入或保存账单后再维护部门与客户");
    return;
  }
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.saveLogisticsBill(detail.data.id, row as LogisticsBillRequestItemDto);
    mergeLogisticsItemsAfterItemSave(saved, savedItemId);
    editingLogisticsRowIndex.value = null;
    Notifier.messageSuccess("账单明细已保存");
  } finally {
    detail.finishWriting();
  }
};

const canEditLogisticsRow = (row: any) => {
  if (!LogisticsBillRequestService.canEdit(detail.data)) {
    return false;
  }
  // 明细状态为已提交时不允许修改
  return !row.status || row.status === "UNCONFIRMED";
};

const handleDeptCompanyChange = async (row: any) => {
  if (!detail.data?.id || !row.deptId) return;
  try {
    detail.startWriting();
    const saved = await logisticsBillRequestApi.saveDeptCompany(
      detail.data.id,
      row.deptId,
      row.companyId
    );
    detail.merge(saved);
    Notifier.messageSuccess("付款方已绑定");
  } finally {
    detail.finishWriting();
  }
};

const handleLogisticsRowDblclick = async (row: LogisticsBillRequestItemDto) => {
  if (!canEditLogisticsRow(row) || !detail.data?.logisticsBillRequestItems || !detail.data.id) return;
  const items = detail.data.logisticsBillRequestItems;
  const idx = items.indexOf(row);
  if (idx < 0) return;

  const targetId = row.id;
  const prevIdx = editingLogisticsRowIndex.value;

  if (prevIdx != null && prevIdx !== idx) {
    const prevRow = items[prevIdx];
    if (prevRow?.id != null) {
      try {
        detail.startWriting();
        const saved = await logisticsBillRequestApi.saveLogisticsBill(detail.data.id, prevRow);
        mergeLogisticsItemsAfterItemSave(saved, prevRow.id);
      } catch {
        return;
      } finally {
        detail.finishWriting();
      }
    }
  }

  const finalItems = detail.data.logisticsBillRequestItems ?? [];
  const newIdx =
    targetId != null ? finalItems.findIndex((r) => r.id === targetId) : finalItems.indexOf(row);
  editingLogisticsRowIndex.value = newIdx >= 0 ? newIdx : null;
};

load();
</script>

<style scoped>
:deep(.summary-row-unfilled) > td {
  background-color: #fff7e6 !important; /* 浅橙色提示未填写 */
}

:deep(.logistics-row-unfilled) > td {
  background-color: #fff7e6 !important; /* 与汇总一致的浅橙色提示未填写部门或客户 */
}

/* 兼容 Element Plus 固定列（左侧锁定列使用独立 table） */
:deep(.el-table__fixed .summary-row-unfilled) > td,
:deep(.el-table__fixed .logistics-row-unfilled) > td {
  background-color: #fff7e6 !important;
}
</style>
