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
            :dictionary="SysDictionary.ShareBillRequestFeeType"
            clearable
            placeholder="全部"
          />
        </app-grid-param>
        <app-grid-param label="付款方">
          <company-select v-model="gridParams.query.companyId" clearable placeholder="全部"/>
        </app-grid-param>
        <app-grid-param label="收款方类型">
          <app-dict-select
            v-model="gridParams.query.payeeType"
            :dictionary="SysDictionary.ShareBillRequestPayeeType"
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
            :dictionary="SysDictionary.ShareBillRequestStatus"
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
            :formatter="appGridFormatter.dict(SysDictionary.ShareBillRequestFeeType)"
          />
          <el-table-column
            label="付款方"
            prop="companyVo.name"
            width="160"
            :formatter="appGridFormatter.onEmpty('-')"
          />
          <el-table-column
            label="收款方类型"
            prop="payeeType"
            width="120"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.ShareBillRequestPayeeType)"
          />
          <el-table-column
            label="收款方"
            prop="forwarderVo.shortName"
            width="160"
            :formatter="appGridFormatter.onEmpty('-')"
          />
          <el-table-column
            label="状态"
            prop="status"
            width="100"
            align="center"
            :formatter="appGridFormatter.dict(SysDictionary.ShareBillRequestStatus)"
          />
          <el-table-column label="总金额" prop="totalAmount" width="120" align="right" v-slot="{row}">
            <span>{{ utils.formatter.money(row.totalAmount ?? 0, {currency: SystemDefaults.currency}) }}</span>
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
          <el-table-column label="创建时间" prop="createAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="更新时间" prop="updateAt" width="160" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
          <el-table-column label="操作" width="140" fixed="right" align="center" v-slot="{row}">
            <el-button-group>
              <el-button :icon="CopyDocument" @click="handleCopy(row)"/>
              <el-button :disabled="!ShareBillRequestService.canDelete(row)" :icon="Delete" type="danger" @click="handleDelete(row)">删除</el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
  </app-page>

  <share-bill-request-edit v-if="id" :id="id!" @deleted="backToList"/>

  <app-editor-window :editor="editor" height="420px" title="新建共享账单" width="800px">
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
                :dictionary="SysDictionary.ShareBillRequestFeeType"
                clearable
                placeholder="请选择费用类型"
                class="w-full"
              />
            </el-form-item>
            <el-form-item label="付款方" prop="companyId" :rules="[{required: true, message: '付款方必填'}]">
              <company-select v-model="editor.data.companyId" placeholder="请选择公司"/>
            </el-form-item>
            <el-form-item label="收款方类型" prop="payeeType" :rules="[{required: true, message: '收款方类型必选'}]">
              <app-dict-select
                v-model="editor.data.payeeType"
                :dictionary="SysDictionary.ShareBillRequestPayeeType"
                clearable
                placeholder="请选择收款方类型"
                class="w-full"
              />
            </el-form-item>
            <el-form-item label="收款方" prop="forwarderId" :rules="[{required: true, message: '收款方必填'}]">
              <forwarder-select-v2 v-model="editor.data.forwarderId"/>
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
import shareBillRequestApi from "@/application/api/shareBillRequestApi.ts";
import type {ShareBillRequestDto} from "@/application/model/dto/ShareBillRequestDto.ts";
import type {ShareBillRequestQuery} from "@/application/model/query/ShareBillRequestQuery.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import ShareBillRequestStatus from "@/application/model/enums/ShareBillRequestStatus.ts";
import ShareBillRequestService from "@/application/service/ShareBillRequestService.ts";
import {SystemDefaults, SystemFormats} from "@/application/common/const.ts";
import utils from "@/framework/util/Utils.ts";
import Notifier from "@/framework/util/Notifier.ts";
import {useOpenById} from "@/framework/util/useOpenById.ts";
import ShareBillRequestEdit from "@/application/view/domain/financial/ShareBillRequestEdit.vue";
import CompanySelect from "@/application/view/support/select/CompanySelect.vue";
import ForwarderSelectV2 from "@/application/view/support/select/ForwarderSelectV2.vue";
import XEUtils from "xe-utils/ctor";

const grid = useDataGrid<ShareBillRequestDto>();
const gridParams = useDataGridParams<ShareBillRequestQuery>({});
const editor = useDataEditor<ShareBillRequestDto>();
const createFormRef = useTemplateRef<FormInstance>("createFormRef");
const {id, backToList, openById, onBackToList} = useOpenById();

const queryBills = async (reset: boolean = false) => {
  try {
    reset && gridParams.reset();
    grid.startLoading();
    const result = await shareBillRequestApi.query(gridParams.query, grid.pagination);
    grid.updatePage(result);
  } finally {
    grid.finishLoading();
  }
};

const handleView = (row: ShareBillRequestDto) => {
  if (!row?.id) return;
  openById(row.id);
};

const handleCreate = () => {
  editor.edit({
    advancePayment: false,
    status: ShareBillRequestStatus.DRAFT.name,
  } as ShareBillRequestDto);
};

const handleCopy = (row: ShareBillRequestDto) => {
  try {
    const copy = XEUtils.clone(row, true) as ShareBillRequestDto;
    delete copy.id;
    delete copy.version;
    copy.no = undefined;
    copy.createAt = undefined;
    copy.updateAt = undefined;
    copy.status = ShareBillRequestStatus.DRAFT.name;
    copy.logisticsBills = [];
    editor.edit(copy);
  } catch (e) {
    editor.addError(e as Error);
  }
};

const handleDelete = async (row: ShareBillRequestDto) => {
  if (!row?.id) return;
  await Notifier.messageConfirm("确认删除该共享账单吗？");
  await shareBillRequestApi.delete(row.id);
  Notifier.messageSuccess("共享账单已删除");
  await queryBills();
};

onBackToList(() => queryBills());

const saveCreated = async () => {
  await get(createFormRef)?.validate();
  try {
    editor.startWriting();
    const saved = await shareBillRequestApi.save(editor.data as ShareBillRequestDto);
    Notifier.messageSuccess("共享账单已创建");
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

