<template>
  <app-page>
    <app-grid-view :grid="factoryGrid" @query="queryFactory" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="加工厂名称">
          <el-input v-model="factoryGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="加工厂简称">
          <el-input v-model="factoryGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="factoryGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>
      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateFactory()">新建</el-button>
      </template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryFactory()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryFactory(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="factoryGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="加工厂名称" prop="name" width="200" :formatter="appGridFormatter.link(handleEditFactory)"/>
          <el-table-column label="加工厂简称" prop="shortName" width="150"/>
          <el-table-column label="所属国家" prop="country" width="100" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
          <el-table-column label="所属地区" prop="region" width="100"/>
          <el-table-column label="加工厂类别" prop="type" width="120"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="邮箱" prop="email" width="160"/>
          <el-table-column label="是否海外" prop="isOversea" width="90" align="center" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="进出口权" prop="importExportRight" width="90" align="center" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="付款账期" prop="paymentTerm" width="100" align="right"/>
          <el-table-column label="合作日期" prop="cooperationDate" width="120" :formatter="appGridFormatter.date(SystemFormats.date)"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="90" fixed="right" align="center" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyFactory(row)"/>
              <el-button :icon="Delete" @click="deleteFactory(row)" :disabled="!factoryUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window width="1200px" height="900px" :editor="factoryEditor" title="加工厂">
      <app-editor-view :editor="factoryEditor" @save="saveFactory" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="factoryEditor.isLoading" @click="saveFactory" :icon="Save" :disabled="!factoryUtils.canEdit(factoryEditor.data)">保存</el-button>
            <el-button :loading="factoryEditor.isLoading" @click="handleSubmit(factoryEditor.data)" :icon="Check" :disabled="!factoryUtils.canSubmit(factoryEditor.data)">提交</el-button>
            <el-button :loading="factoryEditor.isLoading" @click="handleEnable(factoryEditor.data)" :icon="Check" :disabled="!factoryUtils.canEnable(factoryEditor.data)">启用</el-button>
            <el-button :loading="factoryEditor.isLoading" @click="handleDisable(factoryEditor.data)" :icon="Close" :disabled="!factoryUtils.canDisable(factoryEditor.data)">停用</el-button>
            <el-button :loading="factoryEditor.isLoading" @click="deleteFactory(factoryEditor.data)" :icon="Delete" :disabled="!factoryUtils.canDelete(factoryEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="factoryForm" :model="factoryEditor.data" @submit.prevent label-width="11em">
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="加工厂名称" prop="name" :rules="[{required:true,message:'加工厂名称必填'}]">
                      <el-input v-model.trim="factoryEditor.data.name" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="加工厂英文名称" prop="nameEn">
                      <el-input v-model.trim="factoryEditor.data.nameEn" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="加工厂简称" prop="shortName" :rules="[{required:true,message:'加工厂简称必填'}]">
                      <el-input v-model.trim="factoryEditor.data.shortName" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="加工厂类别" prop="type">
                      <el-input v-model.trim="factoryEditor.data.type" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="所属国家" prop="country" :rules="[{required:true,message:'所属国家必填'}]">
                      <app-dict-select v-model="factoryEditor.data.country" :dictionary="bizDictionary.Country" placeholder="请选择" clearable/>
                    </el-form-item>
                    <el-form-item label="所属地区" prop="region">
                      <el-input v-model.trim="factoryEditor.data.region" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="factoryEditor.data.unifiedCode" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="合作日期" prop="cooperationDate">
                      <el-date-picker v-model="factoryEditor.data.cooperationDate" type="date" value-format="YYYY-MM-DD" clearable class="w-full"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="factoryEditor.data.address" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="factoryEditor.data.addressEn" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="factoryEditor.data.remark" type="textarea" maxlength="2000" :rows="4" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="法定代表人" prop="legalRepresentative">
                      <el-input v-model.trim="factoryEditor.data.legalRepresentative" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="factoryEditor.data.phone" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="factoryEditor.data.fax" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="factoryEditor.data.email" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户银行" prop="bank">
                      <el-input v-model.trim="factoryEditor.data.bank" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="银行账号" prop="bankAccount">
                      <el-input v-model.trim="factoryEditor.data.bankAccount" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="factoryEditor.data.swiftCode" maxlength="20" clearable/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="factoryEditor.data.bankAddress" maxlength="100" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="经营信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="付款方式" prop="paymentMethod">
                      <el-input v-model.trim="factoryEditor.data.paymentMethod" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="付款账期" prop="paymentTerm">
                      <el-input-number v-model="factoryEditor.data.paymentTerm" :controls="false" :min="0" align="left">
                        <template #suffix>天</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="是否海外" prop="isOversea">
                      <el-checkbox v-model="factoryEditor.data.isOversea"/>
                    </el-form-item>
                    <el-form-item label="进出口权" prop="importExportRight">
                      <el-checkbox v-model="factoryEditor.data.importExportRight"/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button type="primary" size="small" :icon="Add" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="factoryEditor.data.contacts" border stripe size="small">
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
                    <el-table-column label="备注" prop="contactRemark" v-slot="{row}">
                      <el-input v-model.trim="row.contactRemark" maxlength="100" clearable size="small"/>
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
import factoryApi from '@/application/api/factoryApi.ts';
import type {FactoryDto} from '@/application/model/dto/FactoryDto';
import type {FactoryContactDto} from '@/application/model/dto/FactoryContactDto';
import type {FactoryQuery} from '@/application/model/query/FactoryQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import factoryUtils from "@/application/service/FactoryService.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import {SystemFormats} from "@/application/common/const.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const factoryForm = useTemplateRef<FormInstance>('factoryForm')
const factoryEditor = useDataEditor<FactoryDto>();
const factoryGrid = useDataGrid<FactoryDto>();
const factoryGridParams = useDataGridParams<FactoryQuery>({})

const queryFactory = async (reset: boolean = false) => {
  try {
    reset && factoryGridParams.reset();
    factoryGrid.startLoading();
    const result = await factoryApi.query(factoryGridParams.query, factoryGrid.pagination);
    factoryGrid.updatePage(result)
  } finally {
    factoryGrid.finishLoading();
  }
};

const deleteFactory = async (factory: FactoryDto) => {
  await Notifier.messageConfirm('您确定要删除该加工厂吗？')
  try {
    factoryEditor.startWriting();
    await factoryApi.delete(factory.id!);
    await queryFactory();
    factoryEditor.addWarning("加工厂已删除");
    factoryEditor.close();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleCreateFactory = async () => {
  factoryEditor.edit({status: PartnerStatus.DRAFT.name, contacts: []});
};

const handleEditFactory = async (factory: FactoryDto) => {
  factoryEditor.open();
  try {
    const detail = await factoryApi.getById(factory.id!);
    detail.contacts = detail.contacts ?? [];
    factoryEditor.edit(detail);
  } catch (e) {
    factoryEditor.addError(e as Error);
    factoryEditor.close();
  }
};

const handleDisable = async (factory: FactoryDto) => {
  await Notifier.messageConfirm('您确定要停用该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.disable(factory.id!);
    factoryEditor.addSuccess("已停用");
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.merge(resp);
    }
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleSubmit = async (factory: FactoryDto) => {
  await Notifier.messageConfirm('您确定要提交该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.submit(factory.id!);
    factoryEditor.addSuccess("已提交");
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.merge(resp);
    }
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleEnable = async (factory: FactoryDto) => {
  await Notifier.messageConfirm('您确定要启用该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.enable(factory.id!);
    factoryEditor.addSuccess("已启用");
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.merge(resp);
    }
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleCopyFactory = async (factory: FactoryDto) => {
  try {
    const cloned = XEUtils.clone(factory, true) as FactoryDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    cloned.contacts = (cloned.contacts ?? []).map((contact: FactoryContactDto) => {
      const next = {...contact};
      delete next.id;
      return next;
    });
    factoryEditor.edit(cloned);
  } catch (e) {
    factoryEditor.addError(e as Error);
  }
};

const addContact = () => {
  if (!factoryEditor.data.contacts) {
    factoryEditor.data.contacts = [];
  }
  factoryEditor.data.contacts.push({});
};

const removeContact = (index: number) => {
  factoryEditor.data.contacts?.splice(index, 1);
};

const sanitizeContacts = () => {
  factoryEditor.data.contacts = (factoryEditor.data.contacts ?? []).filter(contact => contact.contactName || contact.contactPhone || contact.contactFax || contact.contactEmail || contact.contactRemark);
};

const saveFactory = async () => {
  await factoryForm.value?.validate();
  sanitizeContacts();
  if (!factoryEditor.data.id && !factoryEditor.data.status) {
    factoryEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    factoryEditor.startWriting();
    const response = await factoryApi.save(factoryEditor.data);
    response.contacts = response.contacts ?? [];
    factoryEditor.merge(response);
    factoryEditor.addSuccess("加工厂已保存");
    await queryFactory();
  } catch (e) {
    factoryEditor.addError(e as Error);
  } finally {
    factoryEditor.finishWriting();
  }
};

onMounted(queryFactory)
</script>

