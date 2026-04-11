<template>
  <app-page>
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="query">
      <!-- 查询表单 -->
      <template #form>
        <app-grid-param label="单据编号">
          <el-input v-model="params.query.no" clearable placeholder="请输入单据编号" />
        </app-grid-param>
        <app-grid-param label="付款方">
          <company-select v-model="params.query.companyId" clearable placeholder="全部" />
        </app-grid-param>
        <app-grid-param label="收款方">
          <supplier-select-v2 v-model="params.query.supplierId" clearable placeholder="全部" />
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
            :formatter="appGridFormatter.dict(SysDictionary.BillFeeStatus)"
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
          <el-table-column
            label="币种"
            prop="currency"
            width="80"
            align="center"
            :formatter="appGridFormatter.dict(BizDictionary.Currency)"
          />
          <el-table-column label="金额" prop="amount" width="120" align="right" v-slot="{ row }">
            <span>
              {{ utils.formatter.money(row.amount ?? 0, { currency: row.currency || SystemConsts.default_currency }) }}
            </span>
          </el-table-column>
          <el-table-column
            label="付款方类型"
            prop="payerType"
            width="120"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.BillFeePayerType)"
          />
          <el-table-column label="大货订单" prop="bulkOrderNo" min-width="140">
            <template #default="{ row }">
              <bulk-order-link v-if="row.bulkOrderNo" :no="row.bulkOrderNo" />
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="客户" prop="bulkOrderCustomerName" min-width="140">
            <template #default="{ row }">
              <span>{{ row.bulkOrderCustomerName || "-" }}</span>
            </template>
          </el-table-column>
          <el-table-column label="付款方" prop="companyName" min-width="140" />
          <el-table-column
            label="收款方类型"
            prop="payeeType"
            width="120"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.BillFeePayeeType)"
          />
          <el-table-column label="收款方" prop="supplierName" min-width="140" />
          <el-table-column label="业务人员" prop="userName" width="120" />
          <el-table-column label="业务部门" prop="deptName" width="140" />

          <el-table-column
            label="创建时间"
            prop="createAt"
            width="160"
            :formatter="appGridFormatter.date(SystemConsts.format_datetime)"
          />
          <el-table-column
            label="更新时间"
            prop="updateAt"
            width="160"
            :formatter="appGridFormatter.date(SystemConsts.format_datetime)"
          />
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="200">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)" />
              <el-button
                :disabled="!BillFeeService.canSubmit(row)"
                :icon="CircleCheck"
                @click="handleSubmit(row)"
              />
              <el-button
                :disabled="!BillFeeService.canDelete(row)"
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
        <BillFeeEdit :editor="editor" @save="handleSave" />
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, ref, useTemplateRef } from "vue";
import { get } from "@vueuse/core";
import type { FormInstance } from "element-plus";
import { Check, CircleCheck, CopyDocument, Delete, Plus, RefreshLeft, Search } from "@element-plus/icons-vue";
import AppPage from "@/framework/layout/AppPage.vue";
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import BulkOrderLink from "@/application/view/support/link/BulkOrderLink.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import SupplierSelectV2 from "@/application/view/support/select/SupplierSelectV2.vue";
import DeptSelect from "@/application/view/support/select/DeptSelect.vue";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import Notifier from "@/framework/util/Notifier.ts";
import { SystemConsts } from "@/application/common/const.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import billFeeApi from "@/application/api/billFeeApi.ts";
import BillFeeService from "@/application/service/BillFeeService.ts";
import type { BillFeeDto } from "@/application/model/dto/BillFeeDto.ts";
import type { BillFeeQuery } from "@/application/api/billFeeApi.ts";
import BillFeeStatus from "@/application/model/enums/BillFeeStatus.ts";
import BillFeeEdit from "@/application/view/domain/financial/BillFeeEdit.vue";
import utils from "@/framework/util/Utils.ts";
import XEUtils from "xe-utils/ctor";
import dingUserApi from "@/application/api/dingUserApi.ts";
import type { DingUserDto } from "@/application/model/dto/DingUserDto.ts";

const formRef = useTemplateRef<FormInstance>("formRef");
const editor = useDataEditor<BillFeeDto>();
const grid = useDataGrid<BillFeeDto>();
const params = useDataGridParams<BillFeeQuery>({});
const userOptions = ref<DingUserDto[]>([]);
const userLoading = ref(false);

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
    const result = await billFeeApi.query(params.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleCreate = () => {
  editor.edit({
    status: BillFeeStatus.DRAFT.name,
  } as BillFeeDto);
};

const handleEdit = async (row: BillFeeDto) => {
  if (!row?.id) return;
  editor.open();
  try {
    const detail = await billFeeApi.getById(row.id);
    editor.edit(detail);
  } catch (e) {
    editor.addError(e as Error);
    editor.close();
  }
};

const handleCopy = (row: BillFeeDto) => {
  try {
    const copy = XEUtils.clone(row, true) as BillFeeDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.status = BillFeeStatus.DRAFT.name;
    editor.edit(copy);
  } catch (e) {
    editor.addError(e as Error);
  }
};

const handleSave = async () => {
  await get(formRef)?.validate();
  try {
    editor.startWriting();
    const saved = await billFeeApi.save(editor.data as BillFeeDto);
    editor.merge(saved);
    editor.addSuccess("费用登记已保存");
    editor.close();
    await query();
  } finally {
    editor.finishWriting();
  }
};

const handleDelete = async (row: BillFeeDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定删除该费用登记？");
  try {
    editor.startWriting();
    await billFeeApi.delete(row.id);
    editor.addWarning("费用登记已删除");
    await query();
  } finally {
    editor.finishWriting();
  }
};

const handleSubmit = async (row: BillFeeDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确定提交该费用登记？");
  try {
    editor.startWriting();
    const res = await billFeeApi.submit(row.id);
    editor.merge(res);
    editor.addSuccess("费用登记已提交");
    await query();
  } finally {
    editor.finishWriting();
  }
};

onMounted(query);
</script>

