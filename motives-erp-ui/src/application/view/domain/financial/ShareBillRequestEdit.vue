<template>
  <app-page :is-loading="detail.isLoading" :is-ready="detail.isReady" use-scrollbar>
    <div v-if="detail.data" class="space-y-1">
      <app-panel :icon="FileText" :is-loading="detail.isLoading" title="基础信息">
        <template #title>
          <div class="space-x-1 flex">
            <span>账单</span>
            <span>{{ detail.data.no }}</span>
            <div class="flex gap-3 justify-center pl-4">
              <div class="flex items-center space-x-1">
                <app-dict-render :dictionary="SysDictionary.ShareBillRequestStatus" :value="detail.data.status"/>
              </div>
            </div>
          </div>
        </template>
        <template #buttons>
          <el-button-group>
            <el-button v-if="detail.isEditing" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSave">
              保存
            </el-button>
            <el-button v-if="!detail.isEditing && ShareBillRequestService.canEdit(detail.data)" :icon="Edit" :loading="detail.isWriting" type="primary" @click="detail.startEdit()">
              编辑
            </el-button>
            <el-button v-if="detail.isEditing" :icon="Back" :loading="detail.isWriting" type="primary" @click="handleCancelEdit">
              取消
            </el-button>
            <el-button :disabled="!ShareBillRequestService.canSubmit(detail.data)" :icon="Check" :loading="detail.isWriting" type="success" @click="handleSubmit">
              提交
            </el-button>
            <el-button :disabled="!ShareBillRequestService.canDelete(detail.data)" :icon="Delete" :loading="detail.isWriting" type="danger" @click="handleDelete">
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
                :dictionary="SysDictionary.ShareBillRequestFeeType"
                clearable
                placeholder="请选择费用类型"
                class="w-full"
              />
              <app-dict-render
                v-else
                :dictionary="SysDictionary.ShareBillRequestFeeType"
                :value="detail.data.feeType"
              />
            </el-form-item>
            <el-form-item label="付款方" prop="companyId" :rules="[{required: true, message: '付款方必填'}]">
              <company-select v-if="detail.isEditing" v-model="detail.data.companyId" placeholder="请选择公司"/>
              <span v-else>{{ detail.data.companyVo?.name || "-" }}</span>
            </el-form-item>
            <el-form-item label="收款方类型" prop="payeeType">
              <app-dict-select
                v-if="detail.isEditing"
                v-model="detail.data.payeeType"
                :dictionary="SysDictionary.ShareBillRequestPayeeType"
                clearable
                placeholder="请选择收款方类型"
                class="w-full"
              />
              <app-dict-render
                v-else
                :dictionary="SysDictionary.ShareBillRequestPayeeType"
                :value="detail.data.payeeType"
              />
            </el-form-item>
            <el-form-item label="收款方" prop="forwarderId" :rules="[{required: true, message: '收款方必填'}]">
              <forwarder-select-v2 v-if="detail.isEditing" v-model="detail.data.forwarderId"/>
              <span v-else>{{ detail.data.forwarderVo?.shortName || detail.data.forwarderVo?.name || "-" }}</span>
            </el-form-item>
            <el-form-item label="总金额" prop="totalAmount">
              <span>{{ utils.formatter.money(detail.data.totalAmount ?? 0, {currency: SystemDefaults.currency}) }}</span>
            </el-form-item>
            <el-form-item label="是否垫付" prop="advancePayment">
              <el-switch v-if="detail.isEditing" v-model="detail.data.advancePayment"/>
              <span v-else>{{ detail.data.advancePayment ? "是" : "否" }}</span>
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

      <app-panel :icon="Calculator" title="汇总信息">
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
          <el-table-column label="金额" prop="amount" width="140" align="right">
            <template #default="{ row }">{{ utils.formatter.money(row.amount ?? 0, {currency: SystemDefaults.currency}) }}</template>
          </el-table-column>
          <el-table-column label="票数" prop="ticketCount" width="100" align="right"/>
        </el-table>
      </app-panel>

      <app-panel :icon="List" title="账单明细" class="mb-8">
        <template #buttons>
          <el-button
            :disabled="!ShareBillRequestService.canEdit(detail.data)"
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
          :data="detail.data.logisticsBills || []"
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
              <app-dict-render :dictionary="SysDictionary.ShareLogisticsBillStatus" :value="row.status || 'UNCONFIRMED'"/>
            </template>
          </el-table-column>
          <el-table-column label="部门" width="150" fixed="left">
            <template #default="{ row, $index }">
              <div @dblclick.stop="handleLogisticsRowDblclick(row)">
                <dept-select
                  v-if="canEditLogisticsRow(row) && editingLogisticsRowIndex === $index"
                  v-model="row.deptId"
                  clearable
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
          <el-table-column label="运单号" min-width="120">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.waybillNo" clearable/>
              <span v-else>{{ row.waybillNo || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="业务日期" width="120">
            <template #default="{ row }">
              <el-date-picker
                v-if="detail.isEditing"
                v-model="row.businessDate"
                :format="SystemFormats.date"
                :value-format="SystemFormats.date"
                clearable
                placeholder="日期"
                type="date"
              />
              <span v-else>{{ row.businessDate || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="发货地" min-width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.origin" clearable/>
              <span v-else>{{ row.origin || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="目的地" min-width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.destination" clearable/>
              <span v-else>{{ row.destination || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="寄件人" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.sender" clearable/>
              <span v-else>{{ row.sender || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="收件人" width="90">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.receiver" clearable/>
              <span v-else>{{ row.receiver || "-" }}</span>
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
          <el-table-column label="费用类型" width="100">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model="row.feeType" clearable/>
              <span v-else>{{ row.feeType || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="原始金额" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.originalAmount" type="number"/>
              <span v-else>{{ utils.formatter.money(row.originalAmount ?? 0, {currency: SystemDefaults.currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="折扣金额" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.discountAmount" type="number"/>
              <span v-else>{{ utils.formatter.money(row.discountAmount ?? 0, {currency: SystemDefaults.currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="结算金额" width="110" align="right">
            <template #default="{ row }">
              <el-input v-if="detail.isEditing" v-model.number="row.settleAmount" type="number"/>
              <span v-else>{{ utils.formatter.money(row.settleAmount ?? 0, {currency: SystemDefaults.currency}) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right" align="center">
            <template #default="{ row, $index }">
              <el-button-group>
                <el-button
                  v-if="ShareBillRequestService.canSubmitLogisticsBill(detail.data, row)"
                  size="small"
                  type="success"
                  @click="handleSubmitLogisticsBill(row)"
                >
                  确认
                </el-button>
                <el-button
                  v-if="ShareBillRequestService.canRevokeLogisticsBill(detail.data, row)"
                  size="small"
                  type="warning"
                  @click="handleRevokeLogisticsBill(row)"
                >
                  撤销
                </el-button>
                <el-button
                  :disabled="!ShareBillRequestService.canEdit(detail.data) || row.status === 'CONFIRMED'"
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

    <share-bill-request-import-dialog
      v-model="importDialogVisible"
      :share-bill-request-id="detail.data?.id"
      @success="load()"
    />
  </app-page>
</template>

<script lang="ts" setup>
import {Back, Calculator, Check, Delete, Edit, FileText, List, Upload} from "@icon-park/vue-next";
import {get} from "@vueuse/core";
import type {FormInstance} from "element-plus";
import {computed, ref, useTemplateRef} from "vue";
import AppPage from '@/framework/layout/AppPage.vue';
import AppPanel from "@/framework/component/AppPanel.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import useDataDetail from "@/framework/util/useDataDetail.ts";
import shareBillRequestApi from "@/application/api/shareBillRequestApi.ts";
import type { ShareBillRequestDto } from "@/application/model/dto/ShareBillRequestDto.ts";
import type { ShareLogisticsBillDto } from "@/application/model/dto/ShareLogisticsBillDto.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import ShareBillRequestService from "@/application/service/ShareBillRequestService.ts";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";
import ShareBillRequestImportDialog from "@/application/view/domain/financial/ShareBillRequestImportDialog.vue";

const props = defineProps<{
  id: number;
}>();

const emits = defineEmits<{
  (e: "deleted"): void;
}>();

const detail = useDataDetail<ShareBillRequestDto>();
const formRef = useTemplateRef<FormInstance>("formRef");
const importDialogVisible = ref(false);
const editingLogisticsRowIndex = ref<number | null>(null);
const logisticsEditing = computed(() => editingLogisticsRowIndex.value != null);

const summaryList = computed(() => {
  const bills = detail.data?.logisticsBills ?? [];
  const map = new Map<
    string,
    { deptId?: number; deptName?: string; customerShortName?: string; amount: number; ticketCount: number }
  >();
  for (const b of bills) {
    const deptId = b.deptId;
    const deptName = (b as any).deptName as string | undefined;
    const customerShortName = b.customerShortName;
    // 部门或客户未填写的行，统一汇总到一个“未填写”分组
    const key =
      deptId == null || !customerShortName
        ? "__UNFILLED__"
        : `${deptId ?? ""}__${customerShortName ?? ""}`;
    const cur = map.get(key);
    const amount = (b.settleAmount ?? 0) as number;
    if (cur) {
      cur.amount += amount;
      cur.ticketCount += 1;
    } else {
      map.set(key, { deptId, deptName, customerShortName, amount, ticketCount: 1 });
    }
  }
  const list = Array.from(map.values());
  // 先按部门排序，再按客户排序
  list.sort((a, b) => {
    if (a.deptId === b.deptId) {
      const ac = a.customerShortName ?? "";
      const bc = b.customerShortName ?? "";
      return ac.localeCompare(bc, "zh-CN");
    }
    if (a.deptId == null) return 1;
    if (b.deptId == null) return -1;
    return a.deptId - b.deptId;
  });
  return list;
});

const summarySpanMethod = ({ row, column, rowIndex }: any) => {
  if (column.property !== "deptId") {
    return { rowspan: 1, colspan: 1 };
  }
  const list = summaryList.value;
  const currentDept = row.deptId;
  // 与上一行相同部门则合并（当前行不显示）
  if (rowIndex > 0 && list[rowIndex - 1].deptId === currentDept) {
    return { rowspan: 0, colspan: 0 };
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
  return { rowspan, colspan: 1 };
};

const summaryRowClassName = ({ row }: any) => {
  if (row.deptId == null || !row.customerShortName) {
    return "summary-row-unfilled";
  }
  return "";
};

const summaryMethod = ({ columns, data }: any) => {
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
        currency: SystemDefaults.currency,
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

const logisticsRowClassName = ({ row }: any) => {
  if (row.deptId == null || !row.customerShortName) {
    return "logistics-row-unfilled";
  }
  return "";
};

const load = async () => {
  if (!props.id || props.id < 0) {
    detail.load({
      logisticsBills: [],
      advancePayment: false,
    } as ShareBillRequestDto);
    detail.startEdit();
    return;
  }
  try {
    detail.startLoading();
    const data = await shareBillRequestApi.getById(props.id);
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
    const saved = await shareBillRequestApi.save(detail.data as ShareBillRequestDto);
    detail.load(saved);
    detail.endEdit();
    Notifier.messageSuccess("共享账单已保存");
  } finally {
    detail.finishWriting();
  }
};

const handleDelete = async () => {
  if (!detail.data?.id || detail.isWriting) return;
  await Notifier.messageConfirm("确认删除该共享账单吗？删除后不可恢复。");
  try {
    detail.startWriting();
    await shareBillRequestApi.delete(detail.data.id);
    Notifier.messageSuccess("共享账单已删除");
    emits("deleted");
  } finally {
    detail.finishWriting();
  }
};

const handleSubmit = async () => {
  if (!detail.data?.id || !ShareBillRequestService.canSubmit(detail.data)) return;
  await Notifier.messageConfirm("确认提交该共享账单吗？提交后不可修改和删除。");
  try {
    detail.startWriting();
    const saved = await shareBillRequestApi.submit(detail.data.id);
    detail.load(saved);
    Notifier.messageSuccess("共享账单已提交");
  } finally {
    detail.finishWriting();
  }
};

const getLogisticsRowKey = (row: ShareLogisticsBillDto, index: number) => row.id ?? `new-${index}`;

const removeLogisticsRow = async (row: { id?: number }, index: number) => {
  if (!detail.data?.logisticsBills || !detail.data.id) return;
  if (row.id != null) {
    await Notifier.messageConfirm("确认删除该账单明细吗？");
    try {
      detail.startWriting();
      const saved = await shareBillRequestApi.removeLogisticsBill(detail.data.id, row.id);
      detail.load(saved);
      Notifier.messageSuccess("已删除");
    } finally {
      detail.finishWriting();
    }
  } else {
    detail.data.logisticsBills.splice(index, 1);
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
    const saved = await shareBillRequestApi.submitLogisticsBill(detail.data.id, row.id);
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
    const saved = await shareBillRequestApi.revokeLogisticsBill(detail.data.id, row.id);
    detail.load(saved);
    Notifier.messageSuccess("账单明细已撤回");
  } finally {
    detail.finishWriting();
  }
};

const handleSaveLogistics = async () => {
  if (!detail.data?.id || editingLogisticsRowIndex.value == null || !detail.data.logisticsBills) return;
  const row = detail.data.logisticsBills[editingLogisticsRowIndex.value];
  if (!row) {
    editingLogisticsRowIndex.value = null;
    return;
  }
  try {
    detail.startWriting();
    const saved = await shareBillRequestApi.saveLogisticsBill(detail.data.id, row as ShareLogisticsBillDto);
    detail.load(saved);
    editingLogisticsRowIndex.value = null;
    Notifier.messageSuccess("账单明细已保存");
  } finally {
    detail.finishWriting();
  }
};

const canEditLogisticsRow = (row: any) => {
  if (!ShareBillRequestService.canEdit(detail.data)) {
    return false;
  }
  // 明细状态为已提交时不允许修改
  return !row.status || row.status === "UNCONFIRMED";
};

const handleLogisticsRowDblclick = (row: any) => {
  if (!canEditLogisticsRow(row)) return;
  const idx = detail.data?.logisticsBills?.indexOf(row) ?? -1;
  if (idx >= 0) editingLogisticsRowIndex.value = idx;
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