<template>
  <app-page>
    <app-grid-view :grid="thirdCompanyGrid" pagination query-form-label-width="5em" show-query-form @query="queryThirdCompany">
      <template #form>
        <app-grid-param label="公司名称">
          <el-input v-model="thirdCompanyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="公司简称">
          <el-input v-model="thirdCompanyGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="thirdCompanyGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部" />
        </app-grid-param>
      </template>
      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateThirdCompany()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryThirdCompany()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryThirdCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="thirdCompanyGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditThirdCompany)" />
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
              <el-button v-if="ThirdCompanyService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="ThirdCompanyService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="ThirdCompanyService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyThirdCompany(row)"></el-button>
              <el-button :disabled="!ThirdCompanyService.canDelete(row)" :icon="Delete" @click="deleteThirdCompany(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="thirdCompanyEditor" height="900px" title="三方公司" width="1400px">
      <app-editor-view :editor="thirdCompanyEditor" show-logs @save="saveThirdCompany">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!ThirdCompanyService.canEdit(thirdCompanyEditor.data)" :icon="Check" :loading="thirdCompanyEditor.isLoading" @click="saveThirdCompany">保存</el-button>
            <el-button :disabled="!ThirdCompanyService.canSubmit(thirdCompanyEditor.data)" :icon="CircleCheck" :loading="thirdCompanyEditor.isLoading" @click="handleSubmit(thirdCompanyEditor.data)">提交</el-button>
            <el-button :disabled="!ThirdCompanyService.canEnable(thirdCompanyEditor.data)" :icon="CircleCheck" :loading="thirdCompanyEditor.isLoading" @click="handleEnable(thirdCompanyEditor.data)">启用</el-button>
            <el-button :disabled="!ThirdCompanyService.canDisable(thirdCompanyEditor.data)" :icon="CircleClose" :loading="thirdCompanyEditor.isLoading" @click="handleDisable(thirdCompanyEditor.data)">停用</el-button>
            <el-button :disabled="!ThirdCompanyService.canDelete(thirdCompanyEditor.data)" :icon="Delete" :loading="thirdCompanyEditor.isLoading" @click="deleteThirdCompany(thirdCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="thirdCompanyForm" :model="thirdCompanyEditor.data" label-width="12em" @submit.prevent>
              <div class="space-y-1 pr-24">
                <el-divider content-position="left">基本信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item :rules="[{ required: true, message: '三方公司名称必填' }]" label="全称" prop="name">
                    <el-input v-model.trim="thirdCompanyEditor.data.name" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="英文全称" prop="nameEn">
                    <el-input v-model.trim="thirdCompanyEditor.data.nameEn" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item :rules="[{ required: true, message: '三方公司简称必填' }]" label="简称" prop="shortName">
                    <el-input v-model.trim="thirdCompanyEditor.data.shortName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="国家" prop="country">
                    <app-dict-select v-model="thirdCompanyEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="地区" prop="region">
                    <el-input v-model.trim="thirdCompanyEditor.data.region" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="法人代表" prop="legalRepresentative">
                    <el-input v-model.trim="thirdCompanyEditor.data.legalRepresentative" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="统一信用代码" prop="unifiedCode">
                    <el-input v-model.trim="thirdCompanyEditor.data.unifiedCode" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="电话" prop="phone">
                    <el-input v-model.trim="thirdCompanyEditor.data.phone" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="传真" prop="fax">
                    <el-input v-model.trim="thirdCompanyEditor.data.fax" clearable maxlength="50" />
                  </el-form-item>
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model.trim="thirdCompanyEditor.data.email" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-form-item label="地址" prop="address">
                  <el-input v-model.trim="thirdCompanyEditor.data.address" clearable maxlength="500" />
                </el-form-item>
                <el-form-item label="英文地址" prop="addressEn">
                  <el-input v-model.trim="thirdCompanyEditor.data.addressEn" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">联系人信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="联系人" prop="contactName">
                    <el-input v-model.trim="thirdCompanyEditor.data.contactName" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="contactPhone">
                    <el-input v-model.trim="thirdCompanyEditor.data.contactPhone" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="联系人邮箱" prop="contactEmail">
                    <el-input v-model.trim="thirdCompanyEditor.data.contactEmail" clearable maxlength="100" />
                  </el-form-item>
                </div>
                <el-divider content-position="left">付款信息</el-divider>
                <div class="grid grid-cols-2">
                  <el-form-item label="付款方式" prop="paymentMethod">
                    <app-dict-select v-model="thirdCompanyEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="付款账期" prop="paymentTerm">
                    <el-input v-model.trim="thirdCompanyEditor.data.paymentTerm" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="结算币种" prop="settlementCurrency">
                    <app-dict-select v-model="thirdCompanyEditor.data.settlementCurrency" :dictionary="bizDictionary.Currency" clearable placeholder="请选择" />
                  </el-form-item>
                  <el-form-item label="收款银行" prop="bank">
                    <el-input v-model.trim="thirdCompanyEditor.data.bank" clearable maxlength="200" />
                  </el-form-item>
                  <el-form-item label="帐号" prop="bankAccount">
                    <el-input v-model.trim="thirdCompanyEditor.data.bankAccount" clearable maxlength="100" />
                  </el-form-item>
                  <el-form-item label="Swift Code" prop="swiftCode">
                    <el-input v-model.trim="thirdCompanyEditor.data.swiftCode" clearable maxlength="50" />
                  </el-form-item>
                </div>
                <el-form-item label="银行地址" prop="bankAddress">
                  <el-input v-model.trim="thirdCompanyEditor.data.bankAddress" clearable maxlength="500" />
                </el-form-item>
                <el-divider content-position="left">其他信息</el-divider>
                <el-form-item label="备注" prop="remark">
                  <el-input v-model.trim="thirdCompanyEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea" />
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
import thirdCompanyApi from '@/application/api/thirdCompanyApi.ts';
import type { ThirdCompanyDto } from '@/application/model/dto/ThirdCompanyDto';
import type { ThirdCompanyQuery } from '@/application/model/query/ThirdCompanyQuery';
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
import ThirdCompanyService from '@/application/service/ThirdCompanyService.ts';
import bizDictionary from '@/application/dictionary/BizDictionary.ts';

const thirdCompanyForm = useTemplateRef<FormInstance>('thirdCompanyForm');
const thirdCompanyEditor = useDataEditor<ThirdCompanyDto>();
const thirdCompanyGrid = useDataGrid<ThirdCompanyDto>();
const thirdCompanyGridParams = useDataGridParams<ThirdCompanyQuery>({});

const queryThirdCompany = async (reset: boolean = false) => {
  try {
    reset && thirdCompanyGridParams.reset();
    thirdCompanyGrid.startLoading();
    const result = await thirdCompanyApi.query(thirdCompanyGridParams.query, thirdCompanyGrid.pagination);
    thirdCompanyGrid.updatePage(result);
  } finally {
    thirdCompanyGrid.finishLoading();
  }
};

const deleteThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  await Notifier.messageConfirm('您确定要删除该三方公司吗？');
  try {
    thirdCompanyEditor.startWriting();
    await thirdCompanyApi.delete(thirdCompany.id!);
    await queryThirdCompany();
    thirdCompanyEditor.addWarning('三方公司已删除');
    thirdCompanyEditor.close();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleCreateThirdCompany = async () => {
  thirdCompanyEditor.edit({ status: PartnerStatus.DRAFT.name });
};

const handleEditThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  thirdCompanyEditor.open();
  try {
    const detail = await thirdCompanyApi.getById(thirdCompany.id!);
    thirdCompanyEditor.edit(detail);
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
    thirdCompanyEditor.close();
  }
};

const handleDisable = async (thirdCompany: ThirdCompanyDto) => {
  if (!thirdCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该三方公司吗？');
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.disable(thirdCompany.id!);
    thirdCompanyEditor.addSuccess('已停用');
    thirdCompanyEditor.merge(resp);
    Notifier.messageSuccess('已停用');
    await queryThirdCompany();
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleEnable = async (thirdCompany: ThirdCompanyDto) => {
  if (!thirdCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该三方公司吗？');
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.enable(thirdCompany.id!);
    thirdCompanyEditor.addSuccess('已启用');
    thirdCompanyEditor.merge(resp);
    Notifier.messageSuccess('已启用');
    await queryThirdCompany();
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (thirdCompany: ThirdCompanyDto) => {
  if (!thirdCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该三方公司吗？');
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.submit(thirdCompany.id!);
    thirdCompanyEditor.addSuccess('已提交');
    thirdCompanyEditor.merge(resp);
    Notifier.messageSuccess('已提交');
    await queryThirdCompany();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleCopyThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  try {
    const cloned = XEUtils.clone(thirdCompany, true) as ThirdCompanyDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    thirdCompanyEditor.edit(cloned);
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  }
};

const saveThirdCompany = async () => {
  await thirdCompanyForm.value?.validate();
  if (!thirdCompanyEditor.data.id && !thirdCompanyEditor.data.status) {
    thirdCompanyEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    thirdCompanyEditor.startWriting();
    const response = await thirdCompanyApi.save(thirdCompanyEditor.data);
    thirdCompanyEditor.merge(response);
    thirdCompanyEditor.addSuccess('三方公司已保存');
    await queryThirdCompany();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

onMounted(queryThirdCompany);
</script>
