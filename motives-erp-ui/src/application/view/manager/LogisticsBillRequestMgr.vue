<template>
  <app-page v-show="!id">
    <app-grid-view :grid="grid" pagination query-form-label-width="6em" show-query-form @query="queryBills">
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreate">新建</el-button>
      </template>

      <template #form>
        <app-grid-param label="账单编号">
          <el-input v-model="gridParams.query.no" clearable placeholder="请输入账单编号"/>
        </app-grid-param>
        <app-grid-param label="费用类型">
          <app-dict-select
            v-model="gridParams.query.feeType"
            :dictionary="SysDictionary.LogisticsBillRequestFeeType"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
        <app-grid-param label="收款方类型">
          <app-dict-select
            v-model="gridParams.query.payeeType"
            :dictionary="SysDictionary.LogisticsBillRequestPayeeType"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
        <app-grid-param label="收款方">
          <forwarder-select-v2 v-model="gridParams.query.forwarderId"/>
        </app-grid-param>
        <app-grid-param label="是否垫付">
          <el-select v-model="gridParams.query.advancePayment" clearable placeholder="全部">
            <el-option :value="true" label="是"/>
            <el-option :value="false" label="否"/>
          </el-select>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select
            v-model="gridParams.query.status"
            :dictionary="SysDictionary.LogisticsBillRequestStatus"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
        <app-grid-param label="币种">
          <app-dict-select
            v-model="gridParams.query.currency"
            :dictionary="BizDictionary.Currency"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
        <app-grid-param label="付款状态">
          <app-dict-select
            v-model="gridParams.query.paymentStatus"
            :dictionary="SysDictionary.LogisticsBillPaymentStatus"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryBills()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryBills(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="grid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column
            label="账单编号"
            prop="no"
            width="140"
            :formatter="appGridFormatter.link(handleView)"
          />
          <el-table-column
            label="费用类型"
            prop="feeType"
            width="120"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.LogisticsBillRequestFeeType)"
          />
          <el-table-column
            label="收款方类型"
            prop="payeeType"
            width="120"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.LogisticsBillRequestPayeeType)"
          />
          <el-table-column
            label="收款方"
            prop="forwarderVo.shortName"
            width="160"
            :formatter="appGridFormatter.onEmpty('-')"
          />
          <el-table-column
            label="币种"
            prop="currency"
            width="80"
            align="center"
            :formatter="appGridFormatter.dict(BizDictionary.Currency)"
          />
          <el-table-column
            label="状态"
            prop="status"
            width="100"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.LogisticsBillRequestStatus)"
          />
          <el-table-column label="付款状态" prop="paymentStatus" width="100" align="center" v-slot="{row}">
            <el-tag v-if="row.paymentStatus === 'PAID'" type="success" size="small">已付款</el-tag>
            <el-tag v-else-if="row.paymentStatus === 'PARTIAL_PAID'" type="warning" size="small">部分付款</el-tag>
            <el-tag v-else type="info" size="small">未付款</el-tag>
          </el-table-column>
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.totalAmount ?? 0, {currency: row.currency || SystemConsts.default_currency}) }}</span>
          </el-table-column>
          <el-table-column label="是否垫付" prop="advancePayment" width="90" align="center" v-slot="{row}">
            <span>{{ row.advancePayment ? '是' : '否' }}</span>
          </el-table-column>
          <el-table-column
            label="备注"
            prop="remark"
            min-width="160"
            :formatter="appGridFormatter.onEmpty('-')"
          />
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemConsts.format_datetime)"/>
          <el-table-column label="操作" width="140" fixed="right" align="center" v-slot="{row}">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)"/>
              <el-button :disabled="!LogisticsBillRequestService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)">删除</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <logistics-bill-request-edit v-if="id" :id="id!" @deleted="backToList"/>

  <app-editor-window :editor="editor" height="420px" title="新建物流账单" width="800px">
    <app-editor-view :editor="editor" @save="saveCreated">
      <template #default>
        <div class="px-2 py-2">
          <el-form
            ref="createFormRef"
            :model="editor.data"
            label-width="8em"
            @submit.prevent
            class="grid grid-cols-2 gap-x-4 gap-y-2 pr-16"
          >
            <el-form-item label="费用类型" prop="feeType" :rules="[{required: true, message: '费用类型必选'}]">
              <app-dict-select
                v-model="editor.data.feeType"
                :dictionary="SysDictionary.LogisticsBillRequestFeeType"
                clearable
                placeholder="请选择费用类型"
                class="w-full"
              />
            </el-form-item>
            <el-form-item label="收款方类型" prop="payeeType" :rules="[{required: true, message: '收款方类型必选'}]">
              <app-dict-select
                v-model="editor.data.payeeType"
                :dictionary="SysDictionary.LogisticsBillRequestPayeeType"
                clearable
                placeholder="请选择收款方类型"
                class="w-full"
              />
            </el-form-item>
            <el-form-item label="收款方" prop="forwarderId" :rules="[{required: true, message: '收款方必填'}]">
              <forwarder-select-v2 v-model="editor.data.forwarderId"/>
            </el-form-item>
            <el-form-item label="币种" prop="currency" :rules="[{required: true, message: '币种必选'}]">
              <app-dict-select
                v-model="editor.data.currency"
                :dictionary="BizDictionary.Currency"
                clearable
                placeholder="请选择币种"
                class="w-full"
              />
            </el-form-item>
            <el-form-item label="是否垫付" prop="advancePayment">
              <el-switch v-model="editor.data.advancePayment"/>
            </el-form-item>
            <el-form-item class="col-span-2" label="备注" prop="remark">
              <el-input
                v-model.trim="editor.data.remark"
                :rows="3"
                clearable
                maxlength="500"
                type="textarea"
              />
            </el-form-item>
          </el-form>
          <div class="mt-4 text-center">
            <el-button :icon="Check" :loading="editor.isWriting" type="primary" @click="saveCreated">
              保存
            </el-button>
          </div>
        </div>
      </template>
    </app-editor-view>
  </app-editor-window>
</template>

<script lang="ts" setup>
import {Check, CopyDocument, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import {get} from "@vueuse/core";
import {useTemplateRef} from "vue";
import type {FormInstance} from "element-plus";
import AppPage from '@/framework/layout/AppPage.vue';
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import logisticsBillRequestApi from "@/application/api/logisticsBillRequestApi.ts";
import type {LogisticsBillRequestDto} from "@/application/model/dto/LogisticsBillRequestDto.ts";
import type {LogisticsBillRequestQuery} from "@/application/model/query/LogisticsBillRequestQuery.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import BizDictionary from "@/application/dictionary/BizDictionary.ts";
import LogisticsBillRequestStatus from "@/application/model/enums/LogisticsBillRequestStatus.ts";
import LogisticsBillRequestService from "@/application/service/LogisticsBillRequestService.ts";
import { SystemConsts } from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import LogisticsBillRequestEdit from "@/application/view/domain/financial/LogisticsBillRequestEdit.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import XEUtils from "xe-utils/ctor";

const grid = useDataGrid<LogisticsBillRequestDto>();
const gridParams = useDataGridParams<LogisticsBillRequestQuery>({});
const editor = useDataEditor<LogisticsBillRequestDto>();
const createFormRef = useTemplateRef<FormInstance>("createFormRef");
const {id, backToList, openById, onBackToList} = useOpenById();

const queryBills = async (reset: boolean = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await logisticsBillRequestApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleView = (row: LogisticsBillRequestDto) => {
  if (!row?.id) return;
  openById(row.id);
};

const handleCreate = () => {
  editor.edit({
    advancePayment: false,
    status: LogisticsBillRequestStatus.DRAFT.name,
    currency: undefined,
  } as LogisticsBillRequestDto);
};

const handleCopy = (row: LogisticsBillRequestDto) => {
  try {
    const copy = XEUtils.clone(row, true) as LogisticsBillRequestDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.status = LogisticsBillRequestStatus.DRAFT.name;
    copy.logisticsBillRequestItems = [];
    editor.edit(copy);
  } catch (e) {
    editor.addError(e as Error);
  }
};

const handleDelete = async (row: LogisticsBillRequestDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认删除该物流账单吗？");
  await logisticsBillRequestApi.delete(row.id);
  Notifier.messageSuccess("物流账单已删除");
  await queryBills();
};

onBackToList(() => queryBills());

const saveCreated = async () => {
  await get(createFormRef)?.validate();
  try {
    editor.startWriting();
    const saved = await logisticsBillRequestApi.save(editor.data as LogisticsBillRequestDto);
    Notifier.messageSuccess("物流账单已创建");
    editor.close();
    await queryBills();
    if (saved?.id) {
      openById(saved.id);
    }
  } finally {
    editor.finishWriting();
  }
};
</script>

