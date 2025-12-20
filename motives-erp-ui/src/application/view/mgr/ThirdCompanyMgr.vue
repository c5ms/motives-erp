<template>
  <app-page>
    <app-grid-view :grid="thirdCompanyGrid" @query="queryThirdCompany" query-form-label-width="5em" pagination show-query-form>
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
        <el-button type="primary" :icon="Add" @click="handleCreateThirdCompany()">新建</el-button>
      </template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryThirdCompany()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryThirdCompany(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="thirdCompanyGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="公司名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditThirdCompany)"/>
          <el-table-column label="简称" prop="shortName" width="150"/>
          <el-table-column label="国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
          <el-table-column label="地区" prop="region" width="100"/>
          <el-table-column label="法人代表" prop="legalRepresentative" width="120"/>
          <el-table-column label="统一信用代码" prop="unifiedCode" width="150"/>
          <el-table-column label="地址" prop="address" width="auto"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="90" fixed="right" align="center" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyThirdCompany(row)"/>
              <el-button :icon="Delete" @click="deleteThirdCompany(row)" :disabled="!thirdCompanyUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window width="1200px" height="900px" :editor="thirdCompanyEditor" title="三方公司">
      <app-editor-view :editor="thirdCompanyEditor" @save="saveThirdCompany" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="thirdCompanyEditor.isLoading" @click="saveThirdCompany" :icon="Save" :disabled="!thirdCompanyUtils.canEdit(thirdCompanyEditor.data)">保存</el-button>
            <el-button :loading="thirdCompanyEditor.isLoading" @click="handleSubmit(thirdCompanyEditor.data)" :icon="Check" :disabled="!thirdCompanyUtils.canSubmit(thirdCompanyEditor.data)">提交</el-button>
            <el-button :loading="thirdCompanyEditor.isLoading" @click="handleEnable(thirdCompanyEditor.data)" :icon="Check" :disabled="!thirdCompanyUtils.canEnable(thirdCompanyEditor.data)">启用</el-button>
            <el-button :loading="thirdCompanyEditor.isLoading" @click="handleDisable(thirdCompanyEditor.data)" :icon="Close" :disabled="!thirdCompanyUtils.canDisable(thirdCompanyEditor.data)">禁用</el-button>
            <el-button :loading="thirdCompanyEditor.isLoading" @click="deleteThirdCompany(thirdCompanyEditor.data)" :icon="Delete" :disabled="!thirdCompanyUtils.canDelete(thirdCompanyEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="thirdCompanyForm" :model="thirdCompanyEditor.data" @submit.prevent label-width="11em">
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="三方公司名称" prop="name" :rules="[{required:true,message:'三方公司名称必填'}]">
                      <el-input v-model.trim="thirdCompanyEditor.data.name" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="英文名" prop="nameEn">
                      <el-input v-model.trim="thirdCompanyEditor.data.nameEn" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="简称" prop="shortName" :rules="[{required:true,message:'三方公司简称必填'}]">
                      <el-input v-model.trim="thirdCompanyEditor.data.shortName" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="国家" prop="country">
                      <app-dict-select v-model="thirdCompanyEditor.data.country" :dictionary="bizDictionary.Country" placeholder="请选择" clearable/>
                    </el-form-item>
                    <el-form-item label="地区" prop="region">
                      <el-input v-model.trim="thirdCompanyEditor.data.region" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="法人代表" prop="legalRepresentative">
                      <el-input v-model.trim="thirdCompanyEditor.data.legalRepresentative" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="thirdCompanyEditor.data.unifiedCode" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="thirdCompanyEditor.data.address" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="thirdCompanyEditor.data.addressEn" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="thirdCompanyEditor.data.remark" type="textarea" :rows="4" maxlength="1000" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="thirdCompanyEditor.data.phone" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="thirdCompanyEditor.data.fax" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="thirdCompanyEditor.data.email" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户行" prop="bankName">
                      <el-input v-model.trim="thirdCompanyEditor.data.bankName" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="银行账户" prop="bankAccount">
                      <el-input v-model.trim="thirdCompanyEditor.data.bankAccount" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="thirdCompanyEditor.data.swiftCode" maxlength="50" clearable/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="thirdCompanyEditor.data.bankAddress" maxlength="500" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button type="primary" size="small" :icon="Add" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="thirdCompanyEditor.data.contacts" border stripe size="small">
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
import thirdCompanyUtils from "@/application/service/ThirdCompanyService.ts";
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
  await Notifier.messageConfirm('您确定要禁用该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.disable(thirdCompany.id!);
    thirdCompanyEditor.addSuccess("已禁用");
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.merge(resp);
    }
    await queryThirdCompany();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleEnable = async (thirdCompany: ThirdCompanyDto) => {
  await Notifier.messageConfirm('您确定要启用该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.enable(thirdCompany.id!);
    thirdCompanyEditor.addSuccess("已启用");
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.merge(resp);
    }
    await queryThirdCompany();
  } catch (e) {
    thirdCompanyEditor.addError(e as Error);
  } finally {
    thirdCompanyEditor.finishWriting();
  }
};

const handleSubmit = async (thirdCompany: ThirdCompanyDto) => {
  await Notifier.messageConfirm('您确定要提交该三方公司吗？')
  try {
    thirdCompanyEditor.startWriting();
    const resp = await thirdCompanyApi.submit(thirdCompany.id!);
    thirdCompanyEditor.addSuccess("已提交");
    if (thirdCompanyEditor.isVisible && thirdCompanyEditor.data.id === thirdCompany.id) {
      thirdCompanyEditor.merge(resp);
    }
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
