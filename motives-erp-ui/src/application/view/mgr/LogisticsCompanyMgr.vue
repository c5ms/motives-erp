<template>
  <app-page>
    <app-grid-view :grid="logisticsCompanyGrid" pagination query-form-label-width="5em" show-query-form @query="queryLogisticsCompany">
      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="logisticsCompanyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="公司简称">
          <el-input v-model="logisticsCompanyGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="logisticsCompanyGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>
      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateLogisticsCompany()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryLogisticsCompany()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryLogisticsCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="logisticsCompanyGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditLogisticsCompany)" label="公司名称" prop="name" width="200"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="国家" prop="country" width="100"/>
          <el-table-column label="地区" prop="region" width="100"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="120"/>
          <el-table-column align="right" label="注册资本" prop="registeredCapital" width="120"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="150"/>
          <el-table-column label="地址" prop="address" width="auto"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90"></el-table-column>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="LogisticsCompanyService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="LogisticsCompanyService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="LogisticsCompanyService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyLogisticsCompany(row)"></el-button>
              <el-button :disabled="!LogisticsCompanyService.canDelete(row)" :icon="Delete" @click="deleteLogisticsCompany(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="logisticsCompanyEditor" height="900px" title="物流公司" width="1200px">
      <app-editor-view :editor="logisticsCompanyEditor" show-logs @save="saveLogisticsCompany">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!LogisticsCompanyService.canEdit(logisticsCompanyEditor.data)" :icon="Save" :loading="logisticsCompanyEditor.isLoading" @click="saveLogisticsCompany">保存</el-button>
            <el-button :disabled="!LogisticsCompanyService.canSubmit(logisticsCompanyEditor.data)" :icon="CheckOne" :loading="logisticsCompanyEditor.isLoading" @click="handleSubmit(logisticsCompanyEditor.data)">提交</el-button>
            <el-button :disabled="!LogisticsCompanyService.canEnable(logisticsCompanyEditor.data)" :icon="CheckOne" :loading="logisticsCompanyEditor.isLoading" @click="handleEnable(logisticsCompanyEditor.data)">启用</el-button>
            <el-button :disabled="!LogisticsCompanyService.canDisable(logisticsCompanyEditor.data)" :icon="CloseOne" :loading="logisticsCompanyEditor.isLoading" @click="handleDisable(logisticsCompanyEditor.data)">禁用</el-button>
            <el-button :disabled="!LogisticsCompanyService.canDelete(logisticsCompanyEditor.data)" :icon="Delete" :loading="logisticsCompanyEditor.isLoading" @click="deleteLogisticsCompany(logisticsCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="logisticsCompanyForm" :model="logisticsCompanyEditor.data" label-width="11em" @submit.prevent>
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{required:true,message:'物流公司名称必填'}]" label="物流公司名称" prop="name">
                      <el-input v-model.trim="logisticsCompanyEditor.data.name" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="英文名" prop="nameEn">
                      <el-input v-model.trim="logisticsCompanyEditor.data.nameEn" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'物流公司简称必填'}]" label="简称" prop="shortName">
                      <el-input v-model.trim="logisticsCompanyEditor.data.shortName" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="国家" prop="country">
                      <app-dict-select v-model="logisticsCompanyEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="地区" prop="region">
                      <el-input v-model.trim="logisticsCompanyEditor.data.region" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="法人代表" prop="legalRepresentative">
                      <el-input v-model.trim="logisticsCompanyEditor.data.legalRepresentative" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="注册资本" prop="registeredCapital">
                      <el-input v-model.trim="logisticsCompanyEditor.data.registeredCapital" clearable maxlength="20"/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="logisticsCompanyEditor.data.unifiedCode" clearable maxlength="100"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="logisticsCompanyEditor.data.address" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="logisticsCompanyEditor.data.addressEn" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="logisticsCompanyEditor.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="logisticsCompanyEditor.data.phone" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="logisticsCompanyEditor.data.fax" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="logisticsCompanyEditor.data.email" clearable maxlength="100"/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户行" prop="bankName">
                      <el-input v-model.trim="logisticsCompanyEditor.data.bankName" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="银行账户" prop="bankAccount">
                      <el-input v-model.trim="logisticsCompanyEditor.data.bankAccount" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="logisticsCompanyEditor.data.swiftCode" clearable maxlength="50"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="logisticsCompanyEditor.data.bankAddress" clearable maxlength="500"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button :icon="Add" size="small" type="primary" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="logisticsCompanyEditor.data.contacts" border size="small" stripe>
                    <el-table-column v-slot="{row}" label="联系人姓名" prop="contactName" width="180">
                      <el-input v-model.trim="row.contactName" clearable maxlength="100" size="small"/>
                    </el-table-column>
                    <el-table-column v-slot="{row}" label="联系电话" prop="contactPhone" width="180">
                      <el-input v-model.trim="row.contactPhone" clearable maxlength="50" size="small"/>
                    </el-table-column>
                    <el-table-column v-slot="{row}" label="传真" prop="contactFax" width="180">
                      <el-input v-model.trim="row.contactFax" clearable maxlength="50" size="small"/>
                    </el-table-column>
                    <el-table-column v-slot="{row}" label="邮箱" prop="contactEmail" width="180">
                      <el-input v-model.trim="row.contactEmail" clearable maxlength="100" size="small"/>
                    </el-table-column>
                    <el-table-column v-slot="{row}" label="备注" prop="remark">
                      <el-input v-model.trim="row.remark" clearable maxlength="100" size="small"/>
                    </el-table-column>
                    <el-table-column v-slot="{row, $index}" align="center" fixed="right" label="操作" width="140">
                      <el-button :icon="Delete" size="small" type="danger" @click="removeContact($index)">删除</el-button>
                    </el-table-column>
                  </el-table>
                </app-panel>
              </div>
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
import logisticsCompanyApi from '@/application/api/logisticsCompanyApi.ts';
import type LogisticsCompanyDto from '@/application/model/dto/LogisticsCompanyDto';
import type LogisticsCompanyContactDto from '@/application/model/dto/LogisticsCompanyContactDto';
import type LogisticsCompanyQuery from '@/application/model/query/LogisticsCompanyQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import LogisticsCompanyService from "@/application/service/LogisticsCompanyService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";


const logisticsCompanyForm = useTemplateRef<FormInstance>('logisticsCompanyForm')
const logisticsCompanyEditor = useDataEditor<LogisticsCompanyDto>();
const logisticsCompanyGrid = useDataGrid<LogisticsCompanyDto>();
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

const deleteLogisticsCompany = async (logisticsCompany: LogisticsCompanyDto) => {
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
  logisticsCompanyEditor.edit({status: PartnerStatus.DRAFT.name, contacts: []});
};

const handleEditLogisticsCompany = async (logisticsCompany: LogisticsCompanyDto) => {
  logisticsCompanyEditor.open();
  try {
    const detail = await logisticsCompanyApi.getById(logisticsCompany.id!);
    detail.contacts = detail.contacts ?? [];
    logisticsCompanyEditor.edit(detail);
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
    logisticsCompanyEditor.close();
  }
};

const handleDisable = async (logisticsCompany: LogisticsCompanyDto) => {
  if (!logisticsCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要禁用该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.disable(logisticsCompany.id!);
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.addSuccess("已禁用");
      logisticsCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已禁用");
    }
    await queryLogisticsCompany();
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleEnable = async (logisticsCompany: LogisticsCompanyDto) => {
  if (!logisticsCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.enable(logisticsCompany.id!);
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.addSuccess("已启用");
      logisticsCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryLogisticsCompany();
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (logisticsCompany: LogisticsCompanyDto) => {
  if (!logisticsCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.submit(logisticsCompany.id!);
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.addSuccess("已提交");
      logisticsCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已提交");
    }
    await queryLogisticsCompany();
  } catch (e) {
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.addError(e as Error);
    } else {
      Notifier.messageError(e as Error);
    }
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleCopyLogisticsCompany = async (logisticsCompany: LogisticsCompanyDto) => {
  try {
    const cloned = XEUtils.clone(logisticsCompany, true) as LogisticsCompanyDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    cloned.contacts = (cloned.contacts ?? []).map((contact: LogisticsCompanyContactDto) => {
      const next = {...contact};
      delete next.id;
      return next;
    });
    logisticsCompanyEditor.edit(cloned);
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  }
};

const addContact = () => {
  if (!logisticsCompanyEditor.data.contacts) {
    logisticsCompanyEditor.data.contacts = [];
  }
  logisticsCompanyEditor.data.contacts.push({});
};

const removeContact = (index: number) => {
  logisticsCompanyEditor.data.contacts?.splice(index, 1);
};

const sanitizeContacts = () => {
  logisticsCompanyEditor.data.contacts = (logisticsCompanyEditor.data.contacts ?? []).filter(contact => contact.contactName || contact.contactPhone || contact.contactFax || contact.contactEmail || contact.remark);
};

const saveLogisticsCompany = async () => {
  await logisticsCompanyForm.value?.validate();
  sanitizeContacts();
  if (!logisticsCompanyEditor.data.id && !logisticsCompanyEditor.data.status) {
    logisticsCompanyEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    logisticsCompanyEditor.startWriting();
    const response = await logisticsCompanyApi.save(logisticsCompanyEditor.data);
    response.contacts = response.contacts ?? [];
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
