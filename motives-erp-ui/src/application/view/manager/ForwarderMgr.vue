<template>
  <app-page>
    <app-grid-view :grid="forwarderGrid" pagination query-form-label-width="5em" show-query-form @query="queryForwarder">
      <template #form>
        <app-grid-param label="公司名称">
          <el-input v-model="forwarderGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="公司简称">
          <el-input v-model="forwarderGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="国家">
          <app-dict-select v-model="forwarderGridParams.query.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="forwarderGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateForwarder()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryForwarder()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryForwarder(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="forwarderGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditForwarder)" />
          <el-table-column label="简称" prop="shortName" width="150" />
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)" />
          <el-table-column label="电话" prop="phone" width="130" />
          <el-table-column label="付款方式" prop="paymentMethod" width="100" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" />
          <el-table-column label="付款账期" prop="paymentTerm" width="100" show-overflow-tooltip />
          <el-table-column label="结算币种" prop="settlementCurrency" width="100" :formatter="appGridFormatter.dict(bizDictionary.Currency)" />
          <el-table-column label="收款银行" prop="bank" width="150" show-overflow-tooltip />
          <el-table-column label="帐号" prop="bankAccount" width="130" show-overflow-tooltip />
          <el-table-column label="Swift Code" prop="swiftCode" width="100" show-overflow-tooltip />
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" v-slot="{ row }" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="ForwarderService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="ForwarderService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="ForwarderService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyForwarder(row)"></el-button>
              <el-button :disabled="!ForwarderService.canDelete(row)" :icon="Delete" @click="deleteForwarder(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="forwarderEditor" height="900px" title="货代公司" width="1400px">
      <app-editor-view :editor="forwarderEditor" show-logs @save="saveForwarder">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!ForwarderService.canEdit(forwarderEditor.data)" :icon="Check" :loading="forwarderEditor.isLoading" @click="saveForwarder">保存</el-button>
            <el-button :disabled="!ForwarderService.canSubmit(forwarderEditor.data)" :icon="CircleCheck" :loading="forwarderEditor.isLoading" @click="handleSubmit(forwarderEditor.data)">提交</el-button>
            <el-button :disabled="!ForwarderService.canEnable(forwarderEditor.data)" :icon="CircleCheck" :loading="forwarderEditor.isLoading" @click="handleEnable(forwarderEditor.data)">启用</el-button>
            <el-button :disabled="!ForwarderService.canDisable(forwarderEditor.data)" :icon="CircleClose" :loading="forwarderEditor.isLoading" @click="handleDisable(forwarderEditor.data)">停用</el-button>
            <el-button :disabled="!ForwarderService.canDelete(forwarderEditor.data)" :icon="Delete" :loading="forwarderEditor.isLoading" @click="deleteForwarder(forwarderEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="forwarderForm" :model="forwarderEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '货代公司名称必填' }]" label="全称" prop="name">
                    <el-input v-model.trim="forwarderEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="英文全称" prop="nameEn">
                    <el-input v-model.trim="forwarderEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '货代公司简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="forwarderEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="国家" prop="country">
                    <app-dict-select v-model="forwarderEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="地区" prop="region">
                    <el-input v-model.trim="forwarderEditor.data.region" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="法人代表" prop="legalRepresentative">
                    <el-input v-model.trim="forwarderEditor.data.legalRepresentative" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="注册资本" prop="registeredCapital">
                    <el-input v-model.trim="forwarderEditor.data.registeredCapital" clearable maxlength="20" />
                  </el-form-item>
                  <el-form-item label="统一信用代码" prop="unifiedCode">
                    <el-input v-model.trim="forwarderEditor.data.unifiedCode" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="电话" prop="phone">
                    <el-input v-model.trim="forwarderEditor.data.phone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="传真" prop="fax">
                    <el-input v-model.trim="forwarderEditor.data.fax" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model.trim="forwarderEditor.data.email" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="forwarderEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="forwarderEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">联系人信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="联系人" prop="contactName">
                    <el-input v-model.trim="forwarderEditor.data.contactName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model.trim="forwarderEditor.data.contactPhone" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系人邮箱" prop="contactEmail">
                    <el-input v-model.trim="forwarderEditor.data.contactEmail" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">付款信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="付款方式" prop="paymentMethod">
                    <app-dict-select v-model="forwarderEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="付款账期" prop="paymentTerm">
                    <el-input v-model.trim="forwarderEditor.data.paymentTerm" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="结算币种" prop="settlementCurrency">
                    <app-dict-select v-model="forwarderEditor.data.settlementCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="收款银行" prop="bank">
                    <el-input v-model.trim="forwarderEditor.data.bank" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="帐号" prop="bankAccount">
                    <el-input v-model.trim="forwarderEditor.data.bankAccount" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="Swift Code" prop="swiftCode">
                    <el-input v-model.trim="forwarderEditor.data.swiftCode" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="银行地址" prop="bankAddress">
                  <el-input v-model.trim="forwarderEditor.data.bankAddress" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">其他信息</el-divider>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="forwarderEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
                </el-form-item>
              </div>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import { onMounted, useTemplateRef } from 'vue';
import { Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search } from '@element-plus/icons-vue';
import type { FormInstance } from 'element-plus';
import AppPage from '@/framework/layout/AppPage.vue';
import useDataEditor from '@/framework/util/useDataEditor.ts';
import forwarderApi from '@/application/api/forwarderApi.ts';
import type { ForwarderDto } from '@/application/model/dto/ForwarderDto';
import type { ForwarderQuery } from '@/application/model/query/ForwarderQuery';
import useDataGrid from '@/framework/util/useDataGrid.ts';
import AppGridView from '@/framework/component/AppGridView.vue';
import Notifier from '@/framework/util/Notifier.ts';
import appGridFormatter from '@/framework/component/AppGridFormatter.tsx';
import AppGridParam from '@/framework/component/AppGridParam.vue';
import XEUtils from 'xe-utils/ctor';
import AppEditorWindow from '@/framework/component/AppEditorWindow.vue';
import AppEditorView from '@/framework/component/AppEditorView.vue';
import useDataGridParams from '@/framework/util/useDataGridParams.ts';
import SysDictionary from '@/application/dictionary/SysDictionary.ts';
import PartnerStatus from '@/application/model/enums/PartnerStatus.ts';
import AppDictSelect from '@/framework/component/AppDictSelect.vue';
import ForwarderService from '@/application/service/ForwarderService.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const forwarderForm = useTemplateRef<FormInstance>('forwarderForm');
const forwarderEditor = useDataEditor<ForwarderDto>();
const forwarderGrid = useDataGrid<ForwarderDto>();
const forwarderGridParams = useDataGridParams<ForwarderQuery>({});

const queryForwarder = async (reset: boolean = false) => {
  try {
    reset && forwarderGridParams.reset();
    forwarderGrid.startLoading();
    const result = await forwarderApi.query(forwarderGridParams.query, forwarderGrid.pagination);
    forwarderGrid.updatePage(result);
  } finally {
    forwarderGrid.finishLoading();
  }
};

const deleteForwarder = async (forwarder: ForwarderDto) => {
  await Notifier.messageConfirm('您确定要删除该物流公司吗？');
  try {
    forwarderEditor.startWriting();
    await forwarderApi.delete(forwarder.id!);
    await queryForwarder();
    forwarderEditor.addWarning('物流公司已删除');
    forwarderEditor.close();
  } catch (e) {
    forwarderEditor.addError(e as Error);
  } finally {
    forwarderEditor.finishWriting();
  }
};

const handleCreateForwarder = async () => {
  forwarderEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditForwarder = async (forwarder: ForwarderDto) => {
  forwarderEditor.open();
  try {
    const detail = await forwarderApi.getById(forwarder.id!);
    forwarderEditor.edit(detail);
  } catch (e) {
    forwarderEditor.addError(e as Error);
    forwarderEditor.close();
  }
};

const handleDisable = async (forwarder: ForwarderDto) => {
  if (!forwarder?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该物流公司吗？');
  try {
    forwarderEditor.startWriting();
    const resp = await forwarderApi.disable(forwarder.id!);
    forwarderEditor.addSuccess('已停用');
    forwarderEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await queryForwarder();
  } finally {
    forwarderEditor.finishWriting();
  }
};

const handleEnable = async (forwarder: ForwarderDto) => {
  if (!forwarder?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该物流公司吗？');
  try {
    forwarderEditor.startWriting();
    const resp = await forwarderApi.enable(forwarder.id!);
    forwarderEditor.addSuccess('已启用');
    forwarderEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryForwarder();
  } finally {
    forwarderEditor.finishWriting();
  }
};

const handleSubmit = async (forwarder: ForwarderDto) => {
  if (!forwarder?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该物流公司吗？');
  try {
    forwarderEditor.startWriting();
    const resp = await forwarderApi.submit(forwarder.id!);
    forwarderEditor.addSuccess('已提交');
    forwarderEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryForwarder();
  } catch (e) {
    forwarderEditor.addError(e as Error);
  } finally {
    forwarderEditor.finishWriting();
  }
};

const handleCopyForwarder = async (forwarder: ForwarderDto) => {
  try {
    const cloned = XEUtils.clone(forwarder, true) as ForwarderDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    forwarderEditor.edit(cloned);
  } catch (e) {
    forwarderEditor.addError(e as Error);
  }
};

const saveForwarder = async () => {
  await forwarderForm.value?.validate();
  if (!forwarderEditor.data.id && !forwarderEditor.data.status) {
    forwarderEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    forwarderEditor.startWriting();
    const response = await forwarderApi.save(forwarderEditor.data);
    forwarderEditor.merge(response);
    forwarderEditor.addSuccess('货代公司已保存');
    await queryForwarder();
  } catch (e) {
    forwarderEditor.addError(e as Error);
  } finally {
    forwarderEditor.finishWriting();
  }
};

onMounted(queryForwarder);
</script>
