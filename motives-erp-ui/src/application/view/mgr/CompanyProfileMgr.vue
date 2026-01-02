<template>
  <app-page>
    <app-grid-view :grid="companyProfileGrid" pagination query-form-label-width="5em" show-query-form @query="queryCompanyProfile">

      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="companyProfileGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="companyProfileGridParams.query.status" :dictionary="SysDictionary.CompanyProfileStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateCompanyProfile()">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryCompanyProfile()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryCompanyProfile(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="companyProfileGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditCompanyProfile)" label="公司名称" prop="name"/>
          <el-table-column label="英文名称" prop="nameEn"/>
          <el-table-column label="统一代码" prop="unifiedCode"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="签约地" prop="signingLocation"/>
          <el-table-column label="银行名称" prop="bankName"/>
          <el-table-column label="联系人" prop="contactPerson" width="100"/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.CompanyProfileStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="CompanyProfileService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="CompanyProfileService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="CompanyProfileService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyCompanyProfile(row)"></el-button>
              <el-button :disabled="!CompanyProfileService.canDelete(row)" :icon="Delete" @click="deleteCompanyProfile(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="companyProfileEditor" height="900px" title="公司抬头" width="1000px">
      <app-editor-view :editor="companyProfileEditor" show-logs @save="saveCompanyProfile">

        <template #buttons>
          <el-button-group>
            <el-button :disabled="!CompanyProfileService.canEdit(companyProfileEditor.data)" :icon="Save" :loading="companyProfileEditor.isLoading" @click="saveCompanyProfile(companyProfileEditor.data)">保存</el-button>
            <el-button :disabled="!CompanyProfileService.canSubmit(companyProfileEditor.data)" :icon="CheckOne" :loading="companyProfileEditor.isLoading" @click="handleSubmit(companyProfileEditor.data)">提交</el-button>
            <el-button :disabled="!CompanyProfileService.canEnable(companyProfileEditor.data)" :icon="CheckOne" :loading="companyProfileEditor.isLoading" @click="handleEnable(companyProfileEditor.data)">启用</el-button>
            <el-button :disabled="!CompanyProfileService.canDisable(companyProfileEditor.data)" :icon="CloseOne" :loading="companyProfileEditor.isLoading" @click="handleDisable(companyProfileEditor.data)">禁用</el-button>
            <el-button :disabled="!CompanyProfileService.canDelete(companyProfileEditor.data)" :icon="Delete" :loading="companyProfileEditor.isLoading" @click="deleteCompanyProfile(companyProfileEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="companyProfileForm" :model="companyProfileEditor.data" class="px-4" label-width="10em" @submit.prevent>
              <el-form-item :rules="[{required:true,message:'公司中文名称必填'}]" label="公司名称" prop="name">
                <el-input v-model.trim="companyProfileEditor.data.name" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item label="英文名称" prop="nameEn">
                <el-input v-model.trim="companyProfileEditor.data.nameEn" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'统一代码必填'}]" label="统一代码" prop="unifiedCode">
                <el-input v-model.trim="companyProfileEditor.data.unifiedCode" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'中文地址必填'}]" label="中文地址" prop="address">
                <el-input v-model.trim="companyProfileEditor.data.address" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="英文地址" prop="addressEn">
                <el-input v-model.trim="companyProfileEditor.data.addressEn" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="签约地" prop="signingLocation">
                <el-input v-model.trim="companyProfileEditor.data.signingLocation" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'联系人必填'}]" label="联系人" prop="contactPerson">
                <el-input v-model.trim="companyProfileEditor.data.contactPerson" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item :rules="[{required:true,message:'电话必填'}]" label="电话" prop="phone">
                <el-input v-model.trim="companyProfileEditor.data.phone" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="传真" prop="fax">
                <el-input v-model.trim="companyProfileEditor.data.fax" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model.trim="companyProfileEditor.data.email" clearable maxlength="100"/>
              </el-form-item>
              <el-form-item label="银行名称" prop="bankName">
                <el-input v-model.trim="companyProfileEditor.data.bankName" clearable maxlength="200"/>
              </el-form-item>
              <el-form-item label="银行地址" prop="bankAddress">
                <el-input v-model.trim="companyProfileEditor.data.bankAddress" clearable maxlength="500"/>
              </el-form-item>
              <el-form-item label="Swift code" prop="swiftCode">
                <el-input v-model.trim="companyProfileEditor.data.swiftCode" clearable maxlength="50"/>
              </el-form-item>
              <el-form-item label="银行账号" prop="bankAccount">
                <el-input v-model.trim="companyProfileEditor.data.bankAccount" clearable maxlength="100"/>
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
import {Add, CheckOne, CloseOne, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import companyProfileApi from '@/application/api/companyProfileApi.ts';
import type CompanyProfileDto from '@/application/model/dto/CompanyProfileDto';
import type CompanyProfileQuery from '@/application/model/query/CompanyProfileQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import CompanyProfileService from "@/application/service/CompanyProfileService.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import CompanyProfileStatus from "@/application/model/enums/CompanyProfileStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const companyProfileForm = useTemplateRef<FormInstance>('companyProfileForm')
const companyProfileEditor = useDataEditor<CompanyProfileDto>();
const companyProfileGrid = useDataGrid<CompanyProfileDto>();
const companyProfileGridParams = useDataGridParams<CompanyProfileQuery>({})

const queryCompanyProfile = async (reset: boolean = false) => {
  try {
    reset && companyProfileGridParams.reset();
    companyProfileGrid.startLoading();
    const result = await companyProfileApi.query(companyProfileGridParams.query, companyProfileGrid.pagination);
    companyProfileGrid.updatePage(result)
  } finally {
    companyProfileGrid.finishLoading();
  }
};

const deleteCompanyProfile = async (companyProfile: CompanyProfileDto) => {
  await Notifier.messageConfirm('您确定要删除该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    await companyProfileApi.delete(companyProfile.id!);
    await queryCompanyProfile();
    companyProfileEditor.addWarning("公司抬头已删除");
    companyProfileEditor.close();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleCreateCompanyProfile = async () => {
  companyProfileEditor.edit({status: CompanyProfileStatus.DRAFT.name});
};

const handleEditCompanyProfile = async (companyProfile: CompanyProfileDto) => {
  try {
    companyProfileEditor.edit(companyProfile)
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  }
};

const handleSubmit = async (companyProfile: CompanyProfileDto) => {
  if (!companyProfile?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.submit(companyProfile.id!);
    if (companyProfileEditor.isVisible && companyProfileEditor.data.id === companyProfile.id) {
      companyProfileEditor.addSuccess("已提交");
      companyProfileEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已提交");
    }
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleEnable = async (companyProfile: CompanyProfileDto) => {
  if (!companyProfile?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.enable(companyProfile.id!);
    if (companyProfileEditor.isVisible && companyProfileEditor.data.id === companyProfile.id) {
      companyProfileEditor.addSuccess("已启用");
      companyProfileEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryCompanyProfile();
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleDisable = async (companyProfile: CompanyProfileDto) => {
  if (!companyProfile?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.disable(companyProfile.id!);
    if (companyProfileEditor.isVisible && companyProfileEditor.data.id === companyProfile.id) {
      companyProfileEditor.addSuccess("已禁用");
      companyProfileEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已禁用");
    }
    await queryCompanyProfile();
  } finally {
    companyProfileEditor.finishWriting();
  }
};


const handleCopyCompanyProfile = async (companyProfile: CompanyProfileDto) => {
  try {
    companyProfile = XEUtils.clone(companyProfile, true);
    delete companyProfile.id;
    delete companyProfile.status;
    delete companyProfile.name;
    delete companyProfile.nameEn;
    delete companyProfile.unifiedCode;
    delete companyProfile.address;
    delete companyProfile.addressEn;
    delete companyProfile.signingLocation;
    delete companyProfile.bankAccount;
    delete companyProfile.bankName;
    delete companyProfile.bankAddress;
    delete companyProfile.swiftCode;
    companyProfile.status = CompanyProfileStatus.DRAFT.name;
    companyProfileEditor.edit(companyProfile)
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  }
};

const saveCompanyProfile = async (companyProfile: CompanyProfileDto) => {
  await companyProfileForm.value?.validate();
  try {
    companyProfileEditor.startWriting();
    const response = await companyProfileApi.save(companyProfile);
    companyProfileEditor.merge(response);
    companyProfileEditor.addSuccess("公司抬头已保存");
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

onMounted(queryCompanyProfile)
</script>

