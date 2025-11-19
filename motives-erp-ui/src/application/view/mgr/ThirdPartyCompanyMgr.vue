<template>
  <app-page>
    <app-grid-view :grid="thirdPartyCompanyGrid" @query="queryThirdPartyCompany" query-form-label-width="6em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="thirdPartyCompanyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="thirdPartyCompanyGridParams.query.status" :dictionary="dictionary.ThirdPartyCompanyStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateThirdPartyCompany()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryThirdPartyCompany()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryThirdPartyCompany(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="thirdPartyCompanyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" width="220" :formatter="appGridFormatter.link(handleEditThirdPartyCompany)"/>
          <el-table-column label="简称" prop="shortName" width="120"/>
          <el-table-column label="国家" prop="country" width="120"/>
          <el-table-column label="地区" prop="region" width="120"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="140"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="160"/>
          <el-table-column label="电话" prop="phone" width="140"/>
          <el-table-column label="联系人" prop="contactPerson" width="140"/>
          <el-table-column label="状态" prop="status" width="100" align="center">
            <template #default="{row}">
              <app-dict-render :dictionary="dictionary.ThirdPartyCompanyStatus" :value="row.status"/>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyThirdPartyCompany(row)"/>
              <el-button :icon="Delete" @click="deleteThirdPartyCompany(row)" :disabled="!thirdPartyCompanyUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1000px" height="900px" :editor="thirdPartyCompanyEditor" title="三方公司">
      <app-editor-view :editor="thirdPartyCompanyEditor" @save="saveThirdPartyCompany" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="saveThirdPartyCompany" :icon="Save" :disabled="!thirdPartyCompanyUtils.canEdit(thirdPartyCompanyEditor.data)">保存</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleSubmit(thirdPartyCompanyEditor.data)" :icon="Check" :disabled="!thirdPartyCompanyUtils.canSubmit(thirdPartyCompanyEditor.data)">提交</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleEnable(thirdPartyCompanyEditor.data)" :icon="CheckOne" :disabled="!thirdPartyCompanyUtils.canEnable(thirdPartyCompanyEditor.data)">启用</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="handleDisable(thirdPartyCompanyEditor.data)" :icon="Close" :disabled="!thirdPartyCompanyUtils.canDisable(thirdPartyCompanyEditor.data)">禁用</el-button>
            <el-button :loading="thirdPartyCompanyEditor.isLoading" @click="deleteThirdPartyCompany(thirdPartyCompanyEditor.data)" :icon="Delete" :disabled="!thirdPartyCompanyUtils.canDelete(thirdPartyCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="thirdPartyCompanyForm" :model="thirdPartyCompanyEditor.data" @submit.prevent label-width="10em" class="px-4">
              <el-form-item label="公司名称" prop="name" :rules="[{required:true,message:'公司名称必填'}]">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.name" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="公司英文名称" prop="nameEn">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.nameEn" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="公司简称" prop="shortName" :rules="[{required:true,message:'公司简称必填'}]">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.shortName" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="国家" prop="country">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.country" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="地区" prop="region">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.region" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="法人代表" prop="legalRepresentative">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.legalRepresentative" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="统一信用代码" prop="unifiedCode">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.unifiedCode" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="地址" prop="address" :rules="[{required:true,message:'地址必填'}]">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.address" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="地址（英文）" prop="addressEn">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.addressEn" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="电话" prop="phone" :rules="[{required:true,message:'电话必填'}]">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.phone" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="传真" prop="fax">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.fax" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="联系人" prop="contactPerson" :rules="[{required:true,message:'联系人必填'}]">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.contactPerson" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.email" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="开户行" prop="bankName">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.bankName" maxlength="200" clearable/>
              </el-form-item>
              <el-form-item label="银行地址" prop="bankAddress">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.bankAddress" maxlength="500" clearable/>
              </el-form-item>
              <el-form-item label="SwiftCode" prop="swiftCode">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.swiftCode" maxlength="50" clearable/>
              </el-form-item>
              <el-form-item label="银行账户" prop="bankAccount">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.bankAccount" maxlength="100" clearable/>
              </el-form-item>
              <el-form-item label="备注" prop="remarks">
                <el-input v-model.trim="thirdPartyCompanyEditor.data.remarks" maxlength="1000" clearable type="textarea" :rows="3"/>
              </el-form-item>
              <el-form-item label="状态" prop="status" v-show="false">
                <app-dict-select v-model="thirdPartyCompanyEditor.data.status" :dictionary="dictionary.ThirdPartyCompanyStatus"/>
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
import {Add, Copy, Delete, Save, Search, Undo, Check, CheckOne, Close} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import thirdPartyCompanyApi, {type ThirdPartyCompany, type ThirdPartyCompanyQuery} from "@/application/api/thirdPartyCompanyApi.ts";
import dictionary from "@/application/common/dictionary.ts";
import {ThirdPartyCompanyStatus} from "@/application/common/enums.ts";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import thirdPartyCompanyUtils from "@/application/view/service/thirdPartyCompanyUtils.ts";

const thirdPartyCompanyForm = useTemplateRef<FormInstance>('thirdPartyCompanyForm')
const thirdPartyCompanyEditor = useDataEditor<ThirdPartyCompany>();
const thirdPartyCompanyGrid = useDataGrid<ThirdPartyCompany>();
const thirdPartyCompanyGridParams = useDataGridParams<ThirdPartyCompanyQuery>({})

const queryThirdPartyCompany = async (reset: boolean = false) => {
  try {
    reset && thirdPartyCompanyGridParams.reset();
    thirdPartyCompanyGrid.startLoading();
    const result = await thirdPartyCompanyApi.query(thirdPartyCompanyGridParams.query, thirdPartyCompanyGrid.pagination);
    thirdPartyCompanyGrid.updatePage(result)
  } finally {
    thirdPartyCompanyGrid.finishLoading();
  }
};

const handleSubmit = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要提交该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.submit(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已提交");
    thirdPartyCompanyEditor.merge(resp);
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleEnable = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要启用该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.enable(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已启用");
    thirdPartyCompanyEditor.merge(resp);
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleDisable = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要禁用该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    const resp = await thirdPartyCompanyApi.disable(thirdPartyCompany.id!);
    thirdPartyCompanyEditor.addSuccess("已禁用");
    thirdPartyCompanyEditor.merge(resp);
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const deleteThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  await Notifier.messageConfirm('您确定要删除该三方公司吗？')
  try {
    thirdPartyCompanyEditor.startWriting();
    await thirdPartyCompanyApi.delete(thirdPartyCompany.id!);
    await queryThirdPartyCompany();
    thirdPartyCompanyEditor.addWarning("三方公司已删除");
    thirdPartyCompanyEditor.close();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

const handleCreateThirdPartyCompany = async () => {
  thirdPartyCompanyEditor.edit({status: ThirdPartyCompanyStatus.DRAFT});
};

const handleEditThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  try {
    thirdPartyCompanyEditor.edit(thirdPartyCompany)
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  }
};

const handleCopyThirdPartyCompany = async (thirdPartyCompany: ThirdPartyCompany) => {
  try {
    thirdPartyCompany = XEUtils.clone(thirdPartyCompany, true);
    delete thirdPartyCompany.id;
    thirdPartyCompanyEditor.edit(thirdPartyCompany)
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  }
};

const saveThirdPartyCompany = async () => {
  await thirdPartyCompanyForm.value?.validate();
  try {
    thirdPartyCompanyEditor.startWriting();
    const existsName = await thirdPartyCompanyApi.existsName(thirdPartyCompanyEditor.data.name!, thirdPartyCompanyEditor.data.id);
    if (existsName) {
      Notifier.messageError("公司名称已存在，请修改后再保存");
      return;
    }
    const existsShortName = await thirdPartyCompanyApi.existsShortName(thirdPartyCompanyEditor.data.shortName!, thirdPartyCompanyEditor.data.id);
    if (existsShortName) {
      Notifier.messageError("公司简称已存在，请修改后再保存");
      return;
    }
    const response = await thirdPartyCompanyApi.save(thirdPartyCompanyEditor.data);
    thirdPartyCompanyEditor.merge(response);
    thirdPartyCompanyEditor.addSuccess("三方公司已保存");
    await queryThirdPartyCompany();
  } catch (e) {
    thirdPartyCompanyEditor.addError(e as Error);
  } finally {
    thirdPartyCompanyEditor.finishWriting();
  }
};

onMounted(queryThirdPartyCompany)
</script>


