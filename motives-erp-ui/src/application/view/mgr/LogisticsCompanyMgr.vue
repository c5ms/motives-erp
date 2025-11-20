<template>
  <app-page>
    <app-grid-view :grid="logisticsCompanyGrid" @query="queryLogisticsCompany" query-form-label-width="5em" pagination show-query-form>

      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="logisticsCompanyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="logisticsCompanyGridParams.query.status" :dictionary="dictionary.PartnerStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateLogisticsCompany()">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryLogisticsCompany()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryLogisticsCompany(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="logisticsCompanyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="物流公司名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditLogisticsCompany)"/>
          <el-table-column label="物流公司简称" prop="shortName" width="150"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(dictionary.PartnerStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyLogisticsCompany(row)"/>
              <el-button :icon="Delete" @click="deleteLogisticsCompany(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1000px" height="900px" :editor="logisticsCompanyEditor" title="物流公司">
      <app-editor-view :editor="logisticsCompanyEditor" @save="saveLogisticsCompany" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="saveLogisticsCompany" :icon="Save">保存</el-button>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="deleteLogisticsCompany(logisticsCompanyEditor.data)" :icon="Delete" :disabled="!logisticsCompanyEditor.data.id">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="p-2 space-y-2">
            <el-form ref="logisticsCompanyForm" :model="logisticsCompanyEditor.data" @submit.prevent label-width="10em" class="px-4">
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="物流公司名称" prop="name" :rules="[{required:true,message:'物流公司名称必填'}]">
                    <el-input v-model.trim="logisticsCompanyEditor.data.name" maxlength="200" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="英文名" prop="nameEn">
                    <el-input v-model.trim="logisticsCompanyEditor.data.nameEn" maxlength="200" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="简称" prop="shortName" :rules="[{required:true,message:'物流公司简称必填'}]">
                    <el-input v-model.trim="logisticsCompanyEditor.data.shortName" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="国家" prop="country">
                    <el-input v-model.trim="logisticsCompanyEditor.data.country" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="地区" prop="region">
                    <el-input v-model.trim="logisticsCompanyEditor.data.region" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="法人代表" prop="legalRepresentative">
                    <el-input v-model.trim="logisticsCompanyEditor.data.legalRepresentative" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="注册资本" prop="registeredCapital">
                    <el-input v-model.trim="logisticsCompanyEditor.data.registeredCapital" maxlength="20" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="统一信用代码" prop="unifiedCode">
                    <el-input v-model.trim="logisticsCompanyEditor.data.unifiedCode" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="地址" prop="address" :rules="[{required:true,message:'地址必填'}]">
                    <el-input v-model.trim="logisticsCompanyEditor.data.address" maxlength="500" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="地址（英文）" prop="addressEn">
                    <el-input v-model.trim="logisticsCompanyEditor.data.addressEn" maxlength="500" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="电话" prop="phone" :rules="[{required:true,message:'电话必填'}]">
                    <el-input v-model.trim="logisticsCompanyEditor.data.phone" maxlength="50" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="传真" prop="fax">
                    <el-input v-model.trim="logisticsCompanyEditor.data.fax" maxlength="50" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="邮箱" prop="email">
                    <el-input v-model.trim="logisticsCompanyEditor.data.email" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="开户行" prop="bankName">
                    <el-input v-model.trim="logisticsCompanyEditor.data.bankName" maxlength="200" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="logisticsCompanyEditor.data.bankAddress" maxlength="500" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="SwiftCode" prop="swiftCode">
                    <el-input v-model.trim="logisticsCompanyEditor.data.swiftCode" maxlength="50" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="银行账户" prop="bankAccount">
                    <el-input v-model.trim="logisticsCompanyEditor.data.bankAccount" maxlength="100" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="logisticsCompanyEditor.data.remark" type="textarea" :rows="3" maxlength="1000" clearable/>
                  </el-form-item>
                </el-col>
                <el-col :span="24">
                  <el-form-item label="联系人列表" prop="contacts">
                    <div class="w-full space-y-2">
                      <el-button type="primary" :icon="Add" size="small" @click="handleAddContact">添加联系人</el-button>
                      <el-table :data="logisticsCompanyEditor.data.contacts || []" border size="small" v-if="logisticsCompanyEditor.data.contacts && logisticsCompanyEditor.data.contacts.length > 0">
                        <el-table-column label="联系人姓名" prop="contactName" width="150">
                          <template #default="{row, $index}">
                            <el-input v-model.trim="row.contactName" maxlength="100" clearable/>
                          </template>
                        </el-table-column>
                        <el-table-column label="联系人电话" prop="contactPhone" width="150">
                          <template #default="{row}">
                            <el-input v-model.trim="row.contactPhone" maxlength="50" clearable/>
                          </template>
                        </el-table-column>
                        <el-table-column label="联系人传真" prop="contactFax" width="150">
                          <template #default="{row}">
                            <el-input v-model.trim="row.contactFax" maxlength="50" clearable/>
                          </template>
                        </el-table-column>
                        <el-table-column label="联系人邮箱" prop="contactEmail" width="200">
                          <template #default="{row}">
                            <el-input v-model.trim="row.contactEmail" maxlength="100" clearable/>
                          </template>
                        </el-table-column>
                        <el-table-column label="操作" width="100" align="center">
                          <template #default="{$index}">
                            <el-button :icon="Delete" size="small" @click="handleRemoveContact($index)"/>
                          </template>
                        </el-table-column>
                      </el-table>
                    </div>
                  </el-form-item>
                </el-col>
              </el-row>
            </el-form>
          </div>
        </template>
      </app-editor-view>
    </app-editor-window>
  </app-page>
</template>

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
import type {FormInstance} from "element-plus";
import AppPage from "@/framework/component/AppPage.vue";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import logisticsCompanyApi, {type LogisticsCompany, type LogisticsCompanyQuery} from '@/application/api/logisticsCompanyApi.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import dictionary from "@/application/common/dictionary.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";

const logisticsCompanyForm = useTemplateRef<FormInstance>('logisticsCompanyForm')
const logisticsCompanyEditor = useDataEditor<LogisticsCompany>();
const logisticsCompanyGrid = useDataGrid<LogisticsCompany>();
const logisticsCompanyGridParams = useDataGridParams<LogisticsCompanyQuery>({})

const queryLogisticsCompany = async (reset: boolean = false) => {
  try {
    reset && logisticsCompanyGridParams.reset();
    logisticsCompanyGrid.startLoading();
    const result = await logisticsCompanyApi.query(logisticsCompanyGridParams.query, logisticsCompanyGrid.pagination);
    logisticsCompanyGrid.updatePage(result)
  } finally {
    logisticsCompanyGrid.finishLoading();
  }
};

const deleteLogisticsCompany = async (logisticsCompany: LogisticsCompany) => {
  await Notifier.messageConfirm('您确定要删除该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    await logisticsCompanyApi.delete(logisticsCompany.id!);
    await queryLogisticsCompany();
    logisticsCompanyEditor.addWarning("物流公司已删除");
    logisticsCompanyEditor.close();
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleCreateLogisticsCompany = async () => {
  logisticsCompanyEditor.edit({status: 'DRAFT', contacts: []});
};

const handleEditLogisticsCompany = async (logisticsCompany: LogisticsCompany) => {
  try {
    if (logisticsCompany.id) {
      const data = await logisticsCompanyApi.getById(logisticsCompany.id);
      logisticsCompanyEditor.edit(data || {});
    } else {
      logisticsCompanyEditor.edit(logisticsCompany);
    }
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  }
};

const handleCopyLogisticsCompany = async (logisticsCompany: LogisticsCompany) => {
  try {
    logisticsCompany = XEUtils.clone(logisticsCompany, true);
    delete logisticsCompany.id;
    delete logisticsCompany.version;
    logisticsCompanyEditor.edit(logisticsCompany)
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  }
};

const handleAddContact = () => {
  if (!logisticsCompanyEditor.data.contacts) {
    logisticsCompanyEditor.data.contacts = [];
  }
  logisticsCompanyEditor.data.contacts.push({});
};

const handleRemoveContact = (index: number) => {
  if (logisticsCompanyEditor.data.contacts) {
    logisticsCompanyEditor.data.contacts.splice(index, 1);
  }
};

const saveLogisticsCompany = async () => {
  await logisticsCompanyForm.value?.validate();
  try {
    logisticsCompanyEditor.startWriting();
    if (!logisticsCompanyEditor.data.status) {
      logisticsCompanyEditor.data.status = 'DRAFT';
    }
    const response = await logisticsCompanyApi.save(logisticsCompanyEditor.data);
    logisticsCompanyEditor.merge(response);
    logisticsCompanyEditor.addSuccess("物流公司已保存");
    await queryLogisticsCompany();
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

onMounted(queryLogisticsCompany)
</script>

