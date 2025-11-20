<template>
  <app-page>
    <app-grid-view :grid="companyProfileGrid" @query="queryCompanyProfile" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="companyProfileGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="companyProfileGridParams.query.status" :dictionary="dictionary.CompanyProfileStatus" placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="是否默认">
          <el-select v-model="companyProfileGridParams.query.isDefault" clearable placeholder="全部">
            <el-option label="是" :value="true"/>
            <el-option label="否" :value="false"/>
          </el-select>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateCompanyProfile()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryCompanyProfile()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryCompanyProfile(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="companyProfileGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" :formatter="appGridFormatter.link(handleEditCompanyProfile)"/>
          <el-table-column label="英文名称" prop="nameEn" />
          <el-table-column label="统一代码" prop="unifiedCode"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="签约地" prop="signingLocation"/>
          <el-table-column label="银行名称" prop="bankName" />
          <el-table-column label="联系人" prop="contactPerson" width="100"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.CompanyProfileStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyCompanyProfile(row)"/>
              <el-button :icon="Delete" @click="deleteCompanyProfile(row)" :disabled="!companyProfileUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1000px" height="900px" :editor="companyProfileEditor" title="公司抬头">
      <app-editor-view :editor="companyProfileEditor" @save="saveCompanyProfile" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="companyProfileEditor.isLoading" @click="saveCompanyProfile" :icon="Save" :disabled="!companyProfileUtils.canEdit(companyProfileEditor.data)">保存</el-button>
            <el-button :loading="companyProfileEditor.isLoading" @click="handleSubmit(companyProfileEditor.data)" :icon="Check" :disabled="!companyProfileUtils.canSubmit(companyProfileEditor.data)">提交</el-button>
            <el-button :loading="companyProfileEditor.isLoading" @click="handleEnable(companyProfileEditor.data)" :icon="CheckOne" :disabled="!companyProfileUtils.canEnable(companyProfileEditor.data)">启用</el-button>
            <el-button :loading="companyProfileEditor.isLoading" @click="handleDisable(companyProfileEditor.data)" :icon="Close" :disabled="!companyProfileUtils.canDisable(companyProfileEditor.data)">禁用</el-button>
            <el-button :loading="companyProfileEditor.isLoading" @click="deleteCompanyProfile(companyProfileEditor.data)" :icon="Delete" :disabled="!companyProfileUtils.canDelete(companyProfileEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="companyProfileForm" :model="companyProfileEditor.data" @submit.prevent label-width="10em" class="px-4">
              <el-form-item label="公司名称" prop="name" :rules="[{required:true,message:'公司中文名称必填'}]">
                <el-input v-model.trim="companyProfileEditor.data.name" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="英文名称" prop="nameEn">
                <el-input v-model.trim="companyProfileEditor.data.nameEn" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="统一代码" prop="unifiedCode" :rules="[{required:true,message:'统一代码必填'}]">
                <el-input v-model.trim="companyProfileEditor.data.unifiedCode" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="中文地址" prop="address" :rules="[{required:true,message:'中文地址必填'}]">
                <el-input v-model.trim="companyProfileEditor.data.address" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="英文地址" prop="addressEn">
                <el-input v-model.trim="companyProfileEditor.data.addressEn" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="签约地" prop="signingLocation">
                <el-input v-model.trim="companyProfileEditor.data.signingLocation" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="电话" prop="phone" :rules="[{required:true,message:'电话必填'}]">
                <el-input v-model.trim="companyProfileEditor.data.phone" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="传真" prop="fax">
                <el-input v-model.trim="companyProfileEditor.data.fax" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="联系人" prop="contactPerson" :rules="[{required:true,message:'联系人必填'}]">
                <el-input v-model.trim="companyProfileEditor.data.contactPerson" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="电子邮箱" prop="email">
                <el-input v-model.trim="companyProfileEditor.data.email" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="银行名称" prop="bankName">
                <el-input v-model.trim="companyProfileEditor.data.bankName" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="银行地址" prop="bankAddress">
                <el-input v-model.trim="companyProfileEditor.data.bankAddress" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="Swift code" prop="swiftCode">
                <el-input v-model.trim="companyProfileEditor.data.swiftCode" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="银行账号" prop="bankAccount">
                <el-input v-model.trim="companyProfileEditor.data.bankAccount" maxlength="100" clearable/>
              </el-form-item>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, Copy, Delete, Save, Search, Undo, Right, Close, CheckOne} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import companyProfileApi, {type CompanyProfile, type CompanyProfileQuery} from '@/application/api/companyProfileApi.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import companyProfileUtils from "@/application/view/service/companyProfileUtils.ts";
import dictionary from "@/application/common/dictionary.ts";
import {CompanyProfileStatus} from "@/application/common/enums.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const companyProfileForm = useTemplateRef<FormInstance>('companyProfileForm')
const companyProfileEditor = useDataEditor<CompanyProfile>();
const companyProfileGrid = useDataGrid<CompanyProfile>();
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

const deleteCompanyProfile = async (companyProfile: CompanyProfile) => {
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
  companyProfileEditor.edit({status: CompanyProfileStatus.DRAFT});
};

const handleEditCompanyProfile = async (companyProfile: CompanyProfile) => {
  try {
    companyProfileEditor.edit(companyProfile)
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  }
};

const handleSubmit = async (companyProfile: CompanyProfile) => {
  await Notifier.messageConfirm('您确定要提交该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.submit(companyProfile.id!);
    companyProfileEditor.addSuccess("已提交");
    companyProfileEditor.merge(resp);
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleEnable = async (companyProfile: CompanyProfile) => {
  await Notifier.messageConfirm('您确定要启用该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.enable(companyProfile.id!);
    companyProfileEditor.addSuccess("已启用");
    companyProfileEditor.merge(resp);
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleDisable = async (companyProfile: CompanyProfile) => {
  await Notifier.messageConfirm('您确定要禁用该公司抬头吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.disable(companyProfile.id!);
    companyProfileEditor.addSuccess("已禁用");
    companyProfileEditor.merge(resp);
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleSetAsDefault = async (companyProfile: CompanyProfile) => {
  await Notifier.messageConfirm('您确定要将该公司抬头设为默认吗？')
  try {
    companyProfileEditor.startWriting();
    const resp = await companyProfileApi.setAsDefault(companyProfile.id!);
    companyProfileEditor.addSuccess("已设为默认");
    companyProfileEditor.merge(resp);
    await queryCompanyProfile();
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  } finally {
    companyProfileEditor.finishWriting();
  }
};

const handleCopyCompanyProfile = async (companyProfile: CompanyProfile) => {
  try {
    companyProfile = XEUtils.clone(companyProfile, true);
    delete companyProfile.id;
    delete companyProfile.isDefault;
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
    companyProfile.status = CompanyProfileStatus.DRAFT;
    companyProfileEditor.edit(companyProfile)
  } catch (e) {
    companyProfileEditor.addError(e as Error);
  }
};

const saveCompanyProfile = async () => {
  await companyProfileForm.value?.validate();
  try {
    companyProfileEditor.startWriting();
    const response = await companyProfileApi.save(companyProfileEditor.data);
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

