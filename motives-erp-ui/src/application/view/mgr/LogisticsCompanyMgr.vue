<template>
  <app-page>
    <app-grid-view :grid="logisticsCompanyGrid" @query="queryLogisticsCompany" query-form-label-width="5em" pagination show-query-form>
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
        <el-button type="primary" :icon="Add" @click="handleCreateLogisticsCompany()">新建</el-button>
      </template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryLogisticsCompany()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryLogisticsCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="logisticsCompanyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditLogisticsCompany)"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
          <el-table-column label="地区" prop="region" width="100"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="120"/>
          <el-table-column label="注册资本" prop="registeredCapital" width="120" align="right"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="150"/>
          <el-table-column label="地址" prop="address" width="auto"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="90" fixed="right" align="center" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyLogisticsCompany(row)"/>
              <el-button :icon="Delete" @click="deleteLogisticsCompany(row)" :disabled="!logisticsCompanyUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window width="1200px" height="900px" :editor="logisticsCompanyEditor" title="物流公司">
      <app-editor-view :editor="logisticsCompanyEditor" @save="saveLogisticsCompany" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="saveLogisticsCompany" :icon="Save" :disabled="!logisticsCompanyUtils.canEdit(logisticsCompanyEditor.data)">保存</el-button>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="handleSubmit(logisticsCompanyEditor.data)" :icon="Check" :disabled="!logisticsCompanyUtils.canSubmit(logisticsCompanyEditor.data)">提交</el-button>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="handleEnable(logisticsCompanyEditor.data)" :icon="Check" :disabled="!logisticsCompanyUtils.canEnable(logisticsCompanyEditor.data)">启用</el-button>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="handleDisable(logisticsCompanyEditor.data)" :icon="Close" :disabled="!logisticsCompanyUtils.canDisable(logisticsCompanyEditor.data)">禁用</el-button>
            <el-button :loading="logisticsCompanyEditor.isLoading" @click="deleteLogisticsCompany(logisticsCompanyEditor.data)" :icon="Delete" :disabled="!logisticsCompanyUtils.canDelete(logisticsCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="logisticsCompanyForm" :model="logisticsCompanyEditor.data" @submit.prevent label-width="11em">
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="物流公司名称" prop="name" :rules="[{required:true,message:'物流公司名称必填'}]">
                      <el-input v-model.trim="logisticsCompanyEditor.data.name" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="英文名" prop="nameEn">
                      <el-input v-model.trim="logisticsCompanyEditor.data.nameEn" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="简称" prop="shortName" :rules="[{required:true,message:'物流公司简称必填'}]">
                      <el-input v-model.trim="logisticsCompanyEditor.data.shortName" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="国家" prop="country">
                      <app-dict-select v-model="logisticsCompanyEditor.data.country" :dictionary="bizDictionary.Country" placeholder="请选择" clearable/>
                    </el-form-item>
                    <el-form-item label="地区" prop="region">
                      <el-input v-model.trim="logisticsCompanyEditor.data.region" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="法人代表" prop="legalRepresentative">
                      <el-input v-model.trim="logisticsCompanyEditor.data.legalRepresentative" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="注册资本" prop="registeredCapital">
                      <el-input v-model.trim="logisticsCompanyEditor.data.registeredCapital" maxlength="20" clearable/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="logisticsCompanyEditor.data.unifiedCode" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="logisticsCompanyEditor.data.address" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="logisticsCompanyEditor.data.addressEn" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="logisticsCompanyEditor.data.remark" type="textarea" :rows="4" maxlength="1000" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="logisticsCompanyEditor.data.phone" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="logisticsCompanyEditor.data.fax" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="logisticsCompanyEditor.data.email" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户行" prop="bankName">
                      <el-input v-model.trim="logisticsCompanyEditor.data.bankName" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="银行账户" prop="bankAccount">
                      <el-input v-model.trim="logisticsCompanyEditor.data.bankAccount" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="logisticsCompanyEditor.data.swiftCode" maxlength="50" clearable/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="logisticsCompanyEditor.data.bankAddress" maxlength="500" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button type="primary" size="small" :icon="Add" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="logisticsCompanyEditor.data.contacts" border stripe size="small">
                    <el-table-column label="联系人姓名" prop="contactName" width="180" v-slot="{row}">
                      <el-input v-model.trim="row.contactName" maxlength="100" clearable size="small"/>
                    </el-table-column>
                    <el-table-column label="联系电话" prop="contactPhone" width="180" v-slot="{row}">
                      <el-input v-model.trim="row.contactPhone" maxlength="50" clearable size="small"/>
                    </el-table-column>
                    <el-table-column label="传真" prop="contactFax" width="180" v-slot="{row}">
                      <el-input v-model.trim="row.contactFax" maxlength="50" clearable size="small"/>
                    </el-table-column>
                    <el-table-column label="邮箱" prop="contactEmail" width="180" v-slot="{row}">
                      <el-input v-model.trim="row.contactEmail" maxlength="100" clearable size="small"/>
                    </el-table-column>
                    <el-table-column label="备注" prop="remark" v-slot="{row}">
                      <el-input v-model.trim="row.remark" maxlength="100" clearable size="small"/>
                    </el-table-column>
                    <el-table-column label="操作" width="140" align="center" fixed="right" v-slot="{row, $index}">
                      <el-button type="danger" size="small" :icon="Delete" @click="removeContact($index)">删除</el-button>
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

<script setup lang="ts">
import {onMounted, useTemplateRef} from "vue";
import {Add, Check, Close, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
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
import logisticsCompanyUtils from "@/application/service/LogisticsCompanyService.ts";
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
  await Notifier.messageConfirm('您确定要禁用该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.disable(logisticsCompany.id!);
    logisticsCompanyEditor.addSuccess("已禁用");
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.merge(resp);
    }
    await queryLogisticsCompany();
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleEnable = async (logisticsCompany: LogisticsCompanyDto) => {
  await Notifier.messageConfirm('您确定要启用该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.enable(logisticsCompany.id!);
    logisticsCompanyEditor.addSuccess("已启用");
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.merge(resp);
    }
    await queryLogisticsCompany();
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
  } finally {
    logisticsCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (logisticsCompany: LogisticsCompanyDto) => {
  await Notifier.messageConfirm('您确定要提交该物流公司吗？')
  try {
    logisticsCompanyEditor.startWriting();
    const resp = await logisticsCompanyApi.submit(logisticsCompany.id!);
    logisticsCompanyEditor.addSuccess("已提交");
    if (logisticsCompanyEditor.isVisible && logisticsCompanyEditor.data.id === logisticsCompany.id) {
      logisticsCompanyEditor.merge(resp);
    }
    await queryLogisticsCompany();
  } catch (e) {
    logisticsCompanyEditor.addError(e as Error);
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
