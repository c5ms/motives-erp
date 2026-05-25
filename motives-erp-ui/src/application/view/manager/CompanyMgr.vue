<template>
  <app-page>
    <app-grid-view :grid="companyGrid" pagination query-form-label-width="5em" show-query-form @query="queryCompany">

      <template #form>
        <app-grid-param label="公司名称">
          <el-input v-model="companyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="统一代码">
          <el-input v-model="companyGridParams.query.unifiedCode" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-param>
        <app-grid-param label="状态">
          <app-dict-select v-model="companyGridParams.query.status" :dictionary="SysDictionary.CompanyStatus" placeholder="全部"/>
        </app-grid-param>
      </template>

      <template #title>
        <el-button :icon="Plus" type="primary" @click="handleCreateCompany()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryCompany()">查询</el-button>
        <el-button :icon="RefreshLeft" type="primary" @click="queryCompany(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="companyGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" :formatter="appGridFormatter.link(handleEditCompany)"/>
          <el-table-column label="简称" prop="shortName" width="120"/>
          <el-table-column label="英文名称" prop="nameEn"/>
          <el-table-column label="统一代码" prop="unifiedCode"/>
          <el-table-column label="电话" prop="phone" width="130"/>
          <el-table-column label="签约地" prop="signingLocation"/>
          <el-table-column label="银行名称" prop="bankName"/>
          <el-table-column label="联系人" prop="contactPerson" width="100"/>
          <el-table-column label="地域" prop="region" align="center" width="80" :formatter="appGridFormatter.dict(SysDictionary.Region)"/>
          <el-table-column label="排序" prop="displayOrder" align="center" width="80"/>
          <el-table-column label="状态" prop="status" align="center" width="100" :formatter="appGridFormatter.dict(SysDictionary.CompanyStatus)"/>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="CompanyService.canSubmit(row)" :icon="CircleCheck" @click="handleSubmit(row)"></el-button>
              <el-button v-if="CompanyService.canEnable(row)" :icon="CircleCheck" @click="handleEnable(row)"></el-button>
              <el-button v-if="CompanyService.canDisable(row)" :icon="CircleClose" @click="handleDisable(row)"></el-button>
              <el-button :icon="CopyDocument" @click="handleCopyCompany(row)"></el-button>
              <el-button :disabled="!CompanyService.canDelete(row)" :icon="Delete" @click="deleteCompany(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="companyEditor" height="900px" title="往来帐户" width="1000px">
      <app-editor-view :editor="companyEditor" show-logs @save="saveCompany(companyEditor.data)">

        <template #buttons>
          <el-button-group>
            <el-button :disabled="!CompanyService.canEdit(companyEditor.data)" :icon="Check" :loading="companyEditor.isLoading" @click="saveCompany(companyEditor.data)">保存</el-button>
            <el-button :disabled="!CompanyService.canSubmit(companyEditor.data)" :icon="CircleCheck" :loading="companyEditor.isLoading" @click="handleSubmit(companyEditor.data)">提交</el-button>
            <el-button :disabled="!CompanyService.canEnable(companyEditor.data)" :icon="CircleCheck" :loading="companyEditor.isLoading" @click="handleEnable(companyEditor.data)">启用</el-button>
            <el-button :disabled="!CompanyService.canDisable(companyEditor.data)" :icon="CircleClose" :loading="companyEditor.isLoading" @click="handleDisable(companyEditor.data)">禁用</el-button>
            <el-button :disabled="!CompanyService.canDelete(companyEditor.data)" :icon="Delete" :loading="companyEditor.isLoading" @click="deleteCompany(companyEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="companyForm" :model="companyEditor.data" class="px-4" label-width="10em" @submit.prevent>
              <el-form-item :rules="[{required:true,message:'公司中文名称必填'}]" label="公司名称" prop="name">
                <el-input v-model.trim="companyEditor.data.name" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'简称必填'}]" label="简称" prop="shortName">
                <el-input v-model.trim="companyEditor.data.shortName" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item label="英文名称" prop="nameEn">
                <el-input v-model.trim="companyEditor.data.nameEn" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'统一代码必填'}]" label="统一代码" prop="unifiedCode">
                <el-input v-model.trim="companyEditor.data.unifiedCode" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'中文地址必填'}]" label="中文地址" prop="address">
                <el-input v-model.trim="companyEditor.data.address" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="英文地址" prop="addressEn">
                <el-input v-model.trim="companyEditor.data.addressEn" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="签约地" prop="signingLocation">
                <el-input v-model.trim="companyEditor.data.signingLocation" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'联系人必填'}]" label="联系人" prop="contactPerson">
                <el-input v-model.trim="companyEditor.data.contactPerson" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'电话必填'}]" label="电话" prop="phone">
                <el-input v-model.trim="companyEditor.data.phone" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="传真" prop="fax">
                <el-input v-model.trim="companyEditor.data.fax" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model.trim="companyEditor.data.email" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item label="银行名称" prop="bankName">
                <el-input v-model.trim="companyEditor.data.bankName" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item label="银行地址" prop="bankAddress">
                <el-input v-model.trim="companyEditor.data.bankAddress" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="Swift code" prop="swiftCode">
                <el-input v-model.trim="companyEditor.data.swiftCode" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="银行账号" prop="bankAccount">
                <el-input v-model.trim="companyEditor.data.bankAccount" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item :rules="[{ required: true, message: '地域必填' }]" label="地域" prop="region">
                <app-dict-select v-model="companyEditor.data.region" :dictionary="SysDictionary.Region" clearable placeholder="请选择" />
              </el-form-item>
              <el-form-item label="显示排序" prop="displayOrder">
                <el-input-number v-model="companyEditor.data.displayOrder" :min="0" :max="9999" controls-position="right"/>
              </el-form-item>
              <el-form-item label="关税承担方">
                <el-switch v-model="companyEditor.data.isTariffBearer" />
                <span class="ml-2 text-gray-500 text-sm">作为默认关税承担方，用于税金成本账归属</span>
              </el-form-item>
              <el-form-item label="佣金承担方">
                <el-switch v-model="companyEditor.data.isCommissionBearer" />
                <span class="ml-2 text-gray-500 text-sm">作为默认佣金承担方，用于佣金成本账归属</span>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script lang="ts" setup>
import {onMounted, useTemplateRef} from "vue";
import {Check, CircleCheck, CircleClose, CopyDocument, Delete, Plus, RefreshLeft, Search} from "@element-plus/icons-vue";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/layout/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import companyApi from '@/application/api/companyApi.ts';
import type {CompanyDto} from '@/application/model/dto/CompanyDto';
import type {CompanyQuery} from '@/application/model/query/CompanyQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParam from "@/framework/component/AppGridParam.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import CompanyService from "@/application/service/CompanyService.ts";
import SysDictionary from "@/application/dictionary/SysDictionary.ts";
import CompanyStatus from "@/application/model/enums/CompanyStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const companyForm = useTemplateRef<FormInstance>('companyForm')
const companyEditor = useDataEditor<CompanyDto>();
const companyGrid = useDataGrid<CompanyDto>();
const companyGridParams = useDataGridParams<CompanyQuery>({})

const queryCompany = async (reset: boolean = false) => {
  try {
    reset && companyGridParams.reset();
    companyGrid.startLoading();
    const result = await companyApi.query(companyGridParams.query, companyGrid.pagination);
    companyGrid.updatePage(result)
  } finally {
    companyGrid.finishLoading();
  }
};


const deleteCompany = async (company: CompanyDto) => {
  await Notifier.messageConfirm('您确定要删除该往来帐户吗？')
  try {
    companyEditor.startWriting();
    await companyApi.delete(company.id!);
    await queryCompany();
    companyEditor.addWarning("往来帐户已删除");
    companyEditor.close();
  } catch (e) {
    companyEditor.addError(e as Error);
  } finally {
    companyEditor.finishWriting();
  }
};

const handleCreateCompany = async () => {
  companyEditor.edit({status: CompanyStatus.DRAFT.name});
};

const handleEditCompany = async (company: CompanyDto) => {
  try {
    companyEditor.edit(company)
  } catch (e) {
    companyEditor.addError(e as Error);
  }
};

const handleSubmit = async (company: CompanyDto) => {
  if (!company?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该往来帐户吗？')
  try {
    companyEditor.startWriting();
    const resp = await companyApi.submit(company.id!);
    companyEditor.addSuccess("已提交");
    companyEditor.merge(resp);
    Notifier.messageSuccess("已提交");
    await queryCompany();
  } catch (e) {
    companyEditor.addError(e as Error);
  } finally {
    companyEditor.finishWriting();
  }
};

const handleEnable = async (company: CompanyDto) => {
  if (!company?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该往来帐户吗？')
  try {
    companyEditor.startWriting();
    const resp = await companyApi.enable(company.id!);
    companyEditor.addSuccess("已启用");
    companyEditor.merge(resp);
    Notifier.messageSuccess("已启用");
    await queryCompany();
  } finally {
    companyEditor.finishWriting();
  }
};

const handleDisable = async (company: CompanyDto) => {
  if (!company?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该往来帐户吗？')
  try {
    companyEditor.startWriting();
    const resp = await companyApi.disable(company.id!);
    companyEditor.addSuccess("已禁用");
    companyEditor.merge(resp);
    Notifier.messageSuccess("已禁用");
    await queryCompany();
  } finally {
    companyEditor.finishWriting();
  }
};


const handleCopyCompany = async (company: CompanyDto) => {
  try {
    company = XEUtils.clone(company, true);
    delete company.id;
    delete company.status;
    delete company.name;
    delete company.shortName;
    delete company.nameEn;
    delete company.unifiedCode;
    delete company.address;
    delete company.addressEn;
    delete company.signingLocation;
    delete company.bankAccount;
    delete company.bankName;
    delete company.bankAddress;
    delete company.swiftCode;
    company.status = CompanyStatus.DRAFT.name;
    companyEditor.edit(company)
  } catch (e) {
    companyEditor.addError(e as Error);
  }
};

const saveCompany = async (company: CompanyDto) => {
  await companyForm.value?.validate();
  try {
    companyEditor.startWriting();
    const response = await companyApi.save(company);
    companyEditor.merge(response);
    companyEditor.addSuccess("往来帐户已保存");
    await queryCompany();
  } catch (e) {
    companyEditor.addError(e as Error);
  } finally {
    companyEditor.finishWriting();
  }
};

onMounted(queryCompany)
</script>

