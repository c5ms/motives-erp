<template>
  <app-page>
    <app-grid-view :grid="thirdCompanyGrid" pagination query-form-label-width="5em" show-query-form @query="queryThirdCompany">
      <template #form>
        <app-grid-params-field label="公司名称">
          <el-input v-model="thirdCompanyGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="公司简称">
          <el-input v-model="thirdCompanyGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="thirdCompanyGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>
      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateThirdCompany()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryThirdCompany()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryThirdCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="thirdCompanyGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditThirdCompany)" label="公司名称" prop="name" width="200"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="国家" prop="country" width="100"/>
          <el-table-column label="地区" prop="region" width="100"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="120"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="150"/>
          <el-table-column label="地址" prop="address" width="auto"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90"></el-table-column>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="ThirdCompanyService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="ThirdCompanyService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="ThirdCompanyService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyThirdCompany(row)"></el-button>
              <el-button :disabled="!ThirdCompanyService.canDelete(row)" :icon="Delete" @click="deleteThirdCompany(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="thirdCompanyEditor" height="900px" title="三方公司" width="1200px">
      <app-editor-view :editor="thirdCompanyEditor" show-logs @save="saveThirdCompany">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!ThirdCompanyService.canEdit(thirdCompanyEditor.data)" :icon="Save" :loading="thirdCompanyEditor.isLoading" @click="saveThirdCompany">保存</el-button>
            <el-button :disabled="!ThirdCompanyService.canSubmit(thirdCompanyEditor.data)" :icon="CloseOne" :loading="thirdCompanyEditor.isLoading" @click="handleSubmit(thirdCompanyEditor.data)">提交</el-button>
            <el-button :disabled="!ThirdCompanyService.canEnable(thirdCompanyEditor.data)" :icon="CloseOne" :loading="thirdCompanyEditor.isLoading" @click="handleEnable(thirdCompanyEditor.data)">启用</el-button>
            <el-button :disabled="!ThirdCompanyService.canDisable(thirdCompanyEditor.data)" :icon="CloseOne" :loading="thirdCompanyEditor.isLoading" @click="handleDisable(thirdCompanyEditor.data)">禁用</el-button>
            <el-button :disabled="!ThirdCompanyService.canDelete(thirdCompanyEditor.data)" :icon="Delete" :loading="thirdCompanyEditor.isLoading" @click="deleteThirdCompany(thirdCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="thirdCompanyForm" :model="thirdCompanyEditor.data" label-width="11em" @submit.prevent>
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{required:true,message:'三方公司名称必填'}]" label="三方公司名称" prop="name">
                      <el-input v-model.trim="thirdCompanyEditor.data.name" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="英文名" prop="nameEn">
                      <el-input v-model.trim="thirdCompanyEditor.data.nameEn" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'三方公司简称必填'}]" label="简称" prop="shortName">
                      <el-input v-model.trim="thirdCompanyEditor.data.shortName" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="国家" prop="country">
                      <app-dict-select v-model="thirdCompanyEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="地区" prop="region">
                      <el-input v-model.trim="thirdCompanyEditor.data.region" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="法人代表" prop="legalRepresentative">
                      <el-input v-model.trim="thirdCompanyEditor.data.legalRepresentative" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="thirdCompanyEditor.data.unifiedCode" clearable maxlength="100"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="thirdCompanyEditor.data.address" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="thirdCompanyEditor.data.addressEn" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="thirdCompanyEditor.data.remark" :rows="4" clearable maxlength="1000" type="textarea"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="thirdCompanyEditor.data.phone" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="thirdCompanyEditor.data.fax" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="thirdCompanyEditor.data.email" clearable maxlength="100"/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户行" prop="bankName">
                      <el-input v-model.trim="thirdCompanyEditor.data.bankName" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="银行账户" prop="bankAccount">
                      <el-input v-model.trim="thirdCompanyEditor.data.bankAccount" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="thirdCompanyEditor.data.swiftCode" clearable maxlength="50"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="thirdCompanyEditor.data.bankAddress" clearable maxlength="500"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button :icon="Add" size="small" type="primary" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="thirdCompanyEditor.data.contacts" border size="small" stripe>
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
import thirdCompanyApi from '@/application/api/thirdCompanyApi.ts';
import type ThirdCompanyDto from '@/application/model/dto/ThirdCompanyDto';
import type ThirdCompanyContactDto from '@/application/model/dto/ThirdCompanyContactDto';
import type ThirdCompanyQuery from '@/application/model/query/ThirdCompanyQuery';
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
import ThirdCompanyService from "@/application/service/ThirdCompanyService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const thirdCompanyForm = useTemplateRef<FormInstance>('thirdCompanyForm')
const thirdCompanyEditor = useDataEditor<ThirdCompanyDto>();
const thirdCompanyGrid = useDataGrid<ThirdCompanyDto>();
const thirdCompanyGridParams = useDataGridParams<ThirdCompanyQuery>({})

const queryThirdCompany = async (reset: boolean = false) => {
  try {
    reset && thirdCompanyGridParams.reset();
    thirdCompanyGrid.startLoading();
    const result = await thirdCompanyApi.query(thirdCompanyGridParams.query, thirdCompanyGrid.pagination);
    thirdCompanyGrid.updatePage(result)
  } finally {
    thirdCompanyGrid.finishLoading();
  }
};

const deleteThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  await Notifier.messageConfirm('您确定要删除该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    await thirdCompanyApi.delete(thirdCompany.id!);
    await queryThirdCompany();
    thirdCompanyEditor.addWarning("三方公司已删除");
    thirdCompanyEditor.close();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleCreateThirdCompany = async () => {
  thirdCompanyEditor.edit({status: PartnerStatus.DRAFT.name, contacts: []});
};

const handleEditThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  thirdCompanyEditor.open();
  try {
    const detail = await thirdCompanyApi.getById(thirdCompany.id!);
    detail.contacts = detail.contacts ?? [];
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
  await Notifier.messageConfirm('您确定要禁用该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.disable(thirdCompany.id!);
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.addSuccess("已禁用");
      thirdCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已禁用");
    }
    await queryThirdCompany();
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleEnable = async (thirdCompany: ThirdCompanyDto) => {
  if (!thirdCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.enable(thirdCompany.id!);
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.addSuccess("已启用");
      thirdCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryThirdCompany();
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (thirdCompany: ThirdCompanyDto) => {
  if (!thirdCompany?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.submit(thirdCompany.id!);
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.addSuccess("已提交");
      thirdCompanyEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已提交");
    }
    await queryThirdCompany();
  } catch (e) {
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.addError(e as Error);
    } else {
      Notifier.messageError(e as Error);
    }
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleCopyThirdCompany = async (thirdCompany: ThirdCompanyDto) => {
  try {
    const cloned = XEUtils.clone(thirdCompany, true) as ThirdCompanyDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    cloned.contacts = (cloned.contacts ?? []).map((contact: ThirdCompanyContactDto) => {
      const next = {...contact};
      delete next.id;
      return next;
    });
    thirdCompanyEditor.edit(cloned);
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  }
};

const addContact = () => {
  if (!thirdCompanyEditor.data.contacts) {
    thirdCompanyEditor.data.contacts = [];
  }
  thirdCompanyEditor.data.contacts.push({});
};

const removeContact = (index: number) => {
  thirdCompanyEditor.data.contacts?.splice(index, 1);
};

const sanitizeContacts = () => {
  thirdCompanyEditor.data.contacts = (thirdCompanyEditor.data.contacts ?? []).filter(contact => contact.contactName || contact.contactPhone || contact.contactFax || contact.contactEmail || contact.remark);
};

const saveThirdCompany = async () => {
  await thirdCompanyForm.value?.validate();
  sanitizeContacts();
  if (!thirdCompanyEditor.data.id && !thirdCompanyEditor.data.status) {
    thirdCompanyEditor.data.status = PartnerStatus.DRAFT.name
  }
  try {
    thirdCompanyEditor.startWriting();
    const response = await thirdCompanyApi.save(thirdCompanyEditor.data);
    response.contacts = response.contacts ?? [];
    thirdCompanyEditor.merge(response);
    thirdCompanyEditor.addSuccess("三方公司已保存");
    await queryThirdCompany();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

onMounted(queryThirdCompany)
</script>
