<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <!-- 查询表单 -->
      <template #form>
        <app-grid-param label="单据编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入单据编号" />
        </app-grid-param>
        <app-grid-param label="费用类型">
          <app-dict-select v-model="params.query.feeType" :dictionary="BizDictionary.FeeType" clearable placeholder="全部" class="w-full" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="params.query.status" :dictionary="SysDictionary.OtherFeeBillStatus" clearable placeholder="全部" class="w-full" />
        </app-grid-param>
        <app-grid-param label="付款方">
          <company-select v-model="params.query.payerCompanyId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收款方类型">
          <app-dict-select v-model="params.query.payeeType" :dictionary="SysDictionary.PayeeType" clearable placeholder="全部" class="w-full" />
        </app-grid-param>
        <app-grid-param label="收款方">
          <supplier-select-v2 v-if="params.query.payeeType === PayeeType.SUPPLIER.name" v-model="params.query.supplierId" clearable placeholder="全部" />
          <factory-select-v2 v-if="params.query.payeeType === PayeeType.FACTORY.name" v-model="params.query.factoryId" clearable placeholder="全部" />
          <customer-select-v2 v-if="params.query.payeeType === PayeeType.CUSTOMER.name" v-model="params.query.customerId" clearable placeholder="全部" />
          <forwarder-select-v2 v-if="params.query.payeeType === PayeeType.FORWARDER.name" v-model="params.query.forwarderId" clearable placeholder="全部" />
          <third-company-select v-if="params.query.payeeType === PayeeType.THIRD_COMPANY.name" v-model="params.query.thirdPartyCompanyId" clearable placeholder="全部" />
          <el-input v-if="!params.query.payeeType" disabled placeholder="请先选择收款方类型" />
        </app-grid-param>
        <app-grid-param label="业务人员">
          <el-select
            v-model="params.query.userId"
            filterable
            clearable
            placeholder="请选择业务人员"
            class="w-full"
            :loading="userLoading"
            @focus="loadUsers"
          >
            <el-option
              v-for="user in userOptions"
              :key="user.id"
              :label="user.name"
              :value="user.id"
            >
              <div class="flex items-center justify-between">
                <span>{{ user.name }}</span>
                <span v-if="user.departmentName" class="text-xs text-gray-400 ml-2">{{ user.departmentName }}</span>
              </div>
            </el-option>
          </el-select>
        </app-grid-param>
        <app-grid-param label="业务部门">
          <dept-select v-model="params.query.deptId" clearable placeholder="全部" />
        </app-grid-param>
      </template>

      <!-- 新建按钮 -->
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <!-- 查询/重置按钮 -->
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="query()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="query(true)">重置</el-button>
      </template>

      <!-- 表格数据 -->
      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column
            label="单据编号"
            prop="no"
            width="140"
            :formatter="appGridFormatter.link(handleEdit)"
          />
          <el-table-column
            label="状态"
            prop="status"
            width="90"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.OtherFeeBillStatus)"
          />
          <el-table-column
            label="单据日期"
            prop="billDate"
            width="120"
            :formatter="appGridFormatter.date(SystemConsts.format_date)"
          />
          <el-table-column
            label="费用类型"
            prop="feeType"
            width="120"
            :formatter="appGridFormatter.dict(BizDictionary.FeeType)"
          />
          <el-table-column label="金额" prop="amount" width="130" align="right" v-slot="{ row }">
            <span class="font-medium">
              {{ utils.formatter.money(row.amount ?? 0, { currency: row.currency || SystemConsts.default_currency }) }}
            </span>
          </el-table-column>
          <el-table-column label="付款方" prop="payerCompanyName" min-width="140" />
          <el-table-column label="收款方" min-width="160">
            <template #default="{ row }">
              <div class="flex items-center gap-1">
                <el-tag v-if="row.payeeType" size="small" :type="getPayeeTagType(row.payeeType)">
                  {{ SysDictionary.PayeeType.findLabel(row.payeeType) }}
                </el-tag>
                <span>{{ getPayeeName(row) || "-" }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="大货订单" prop="bulkOrderNo" min-width="140">
            <template #default="{ row }">
              <bulk-order-link v-if="row.bulkOrderNo" :no="row.bulkOrderNo" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="bulkOrderCustomerName" min-width="120">
            <template #default="{ row }">
              <span>{{ row.bulkOrderCustomerName || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="业务人员" prop="userName" width="100" />
          <el-table-column label="备注" prop="remark" min-width="160" show-overflow-tooltip />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="140">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)" />
              <el-button
                :disabled="!OtherFeeBillService.canSubmit(row)"
                :icon="CircleCheck"
                @click="handleSubmit(row)"
              />
              <el-button
                :disabled="!OtherFeeBillService.canDelete(row)"
                :icon="Delete"
                type="danger"
                @click="handleDelete(row)"
              />
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <!-- 编辑弹窗 -->
    <app-editor-window :editor="editor" height="85%" title="费用登记" width="1400px">
      <app-editor-view :editor="editor">
        <OtherFeeBillEdit :editor="editor" @save="handleSave" @submitted="handleSubmitted" />
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref } from "vue";
import { CircleCheck, CopyDocument, Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import FactorySelectV2 from "@/application/view/support/select/FactorySelectV2.vue";
import CustomerSelectV2 from "@/application/view/support/select/CustomerSelectV2.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import ThirdCompanySelect from "@/application/view/support/select/ThirdCompanySelect.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import { SystemConsts } from "@/application/common/const.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import otherFeeBillApi, { type OtherFeeBillQuery } from "@/application/api/otherFeeBillApi.ts";
import OtherFeeBillService from "@/application/service/OtherFeeBillService.ts";
import OtherFeeBillStatus from "@/application/model/enums/OtherFeeBillStatus.ts";
import PayeeType from "@/application/model/enums/PayeeType.ts";
import OtherFeeBillEdit from "@/application/view/domain/financial/OtherFeeBillEdit.vue";
import utils from "@/framework/util/Utils.ts";
import dingUserApi from "@/application/api/dingUserApi.ts";
import type { DingUserDto } from "@/application/model/dto/DingUserDto.ts";
import type { OtherFeeBillDto } from "@/application/model/dto/OtherFeeBillDto.ts";
import XEUtils from "xe-utils/ctor";

const grid = useDataGrid<OtherFeeBillDto>();
const params = useDataGridParams<OtherFeeBillQuery>({});
const editor = useDataEditor<OtherFeeBillDto>();
const userOptions = ref<DingUserDto[]>([]);
const userLoading = ref(false);

const getPayeeName = (row: OtherFeeBillDto): string | undefined => {
  const payeeType = row.payeeType;
  if (payeeType === PayeeType.SUPPLIER.name) return row.supplierName;
  if (payeeType === PayeeType.FACTORY.name) return row.factoryName;
  if (payeeType === PayeeType.CUSTOMER.name) return row.customerName;
  if (payeeType === PayeeType.FORWARDER.name) return row.forwarderName;
  if (payeeType === PayeeType.THIRD_COMPANY.name) return row.thirdPartyCompanyName;
  return undefined;
};

const getPayeeTagType = (payeeType: string): string => {
  if (payeeType === PayeeType.SUPPLIER.name) return "primary";
  if (payeeType === PayeeType.FACTORY.name) return "success";
  if (payeeType === PayeeType.CUSTOMER.name) return "warning";
  if (payeeType === PayeeType.FORWARDER.name) return "info";
  if (payeeType === PayeeType.THIRD_COMPANY.name) return "";
  return "";
};

const loadUsers = async () => {
  if (userOptions.value.length > 0 || userLoading.value) return;
  try {
    userLoading.value = true;
    userOptions.value = await dingUserApi.searchUser({} as any);
  } finally {
    userLoading.value = false;
  }
};

const query = async (reset = false) => {
  try {
    reset && params.reset();
    grid.startLoading();
    const result = await otherFeeBillApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  editor.edit({
    status: OtherFeeBillStatus.DRAFT.name,
    payeeType: PayeeType.SUPPLIER.name,
    currency: SystemConsts.default_currency,
  } as OtherFeeBillDto);
};

const handleEdit = async (row: OtherFeeBillDto) => {
  if (!row?.id) return;
  editor.open();
  try {
    const detail = await otherFeeBillApi.getById(row.id);
    editor.edit(detail);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleCopy = (row: OtherFeeBillDto) => {
  try {
    const copy = XEUtils.clone(row, true) as OtherFeeBillDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.status = OtherFeeBillStatus.DRAFT.name;
    editor.edit(copy);
  } catch (e) {
    editor.addError(e as Error);
  }
};

const handleSave = async () => {
  try {
    editor.startWriting();
    const saved = await otherFeeBillApi.save(editor.data as OtherFeeBillDto);
    editor.merge(saved);
    editor.addSuccess("费用登记已保存");
    await query();
  } finally {
    editor.finishWriting();
  }
};

const handleSubmitted = async () => {
  editor.close();
  await query();
};

const handleDelete = async (row: OtherFeeBillDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定删除该费用登记？");
  try {
    editor.startWriting();
    await otherFeeBillApi.delete(row.id);
    editor.addWarning("费用登记已删除");
    await query();
  } finally {
    editor.finishWriting();
  }
};

const handleSubmit = async (row: OtherFeeBillDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定提交该费用登记？");
  try {
    editor.startWriting();
    const res = await otherFeeBillApi.submit(row.id);
    editor.merge(res);
    editor.addSuccess("费用登记已提交");
    await query();
  } finally {
    editor.finishWriting();
  }
};

onMounted(query);
</script>