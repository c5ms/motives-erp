<template>
  <app-page>
    <app-grid-view :grid="factoryGrid" pagination query-form-label-width="5em" show-query-form @query="queryFactory">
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
        <el-button :icon="Add" type="primary" @click="handleCreateFactory()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryFactory()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryFactory(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="factoryGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column :formatter="appGridFormatter.link(handleEditFactory)" label="加工厂名称" prop="name" width="200"/>
          <el-table-column label="加工厂简称" prop="shortName" width="150"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="所属国家" prop="country" width="100"/>
          <el-table-column label="所属地区" prop="region" width="100"/>
          <el-table-column label="加工厂类别" prop="type" width="120"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="邮箱" prop="email" width="160"/>
          <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="是否海外" prop="isOversea" width="90"/>
          <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="进出口权" prop="importExportRight" width="90"/>
          <el-table-column align="right" label="付款账期" prop="paymentTerm" width="100"/>
          <el-table-column :formatter="appGridFormatter.date(SystemFormats.date)" label="合作日期" prop="cooperationDate" width="120"/>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" fixed="right" label="状态" prop="status" width="90"></el-table-column>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="FactoryService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="FactoryService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="FactoryService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyFactory(row)"></el-button>
              <el-button :disabled="!FactoryService.canDelete(row)" :icon="Delete" @click="deleteFactory(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>
    <app-editor-window :editor="factoryEditor" height="900px" title="加工厂" width="1200px">
      <app-editor-view :editor="factoryEditor" show-logs @save="saveFactory">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!FactoryService.canEdit(factoryEditor.data)" :icon="Save" :loading="factoryEditor.isLoading" @click="saveFactory">保存</el-button>
            <el-button :disabled="!FactoryService.canSubmit(factoryEditor.data)" :icon="CheckOne" :loading="factoryEditor.isLoading" @click="handleSubmit(factoryEditor.data)">提交</el-button>
            <el-button :disabled="!FactoryService.canEnable(factoryEditor.data)" :icon="CheckOne" :loading="factoryEditor.isLoading" @click="handleEnable(factoryEditor.data)">启用</el-button>
            <el-button :disabled="!FactoryService.canDisable(factoryEditor.data)" :icon="CloseOne" :loading="factoryEditor.isLoading" @click="handleDisable(factoryEditor.data)">停用</el-button>
            <el-button :disabled="!FactoryService.canDelete(factoryEditor.data)" :icon="Delete" :loading="factoryEditor.isLoading" @click="deleteFactory(factoryEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="factoryForm" :model="factoryEditor.data" label-width="11em" @submit.prevent>
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{required:true,message:'加工厂名称必填'}]" label="加工厂名称" prop="name">
                      <el-input v-model.trim="factoryEditor.data.name" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="加工厂英文名称" prop="nameEn">
                      <el-input v-model.trim="factoryEditor.data.nameEn" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'加工厂简称必填'}]" label="加工厂简称" prop="shortName">
                      <el-input v-model.trim="factoryEditor.data.shortName" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="加工厂类别" prop="type">
                      <el-input v-model.trim="factoryEditor.data.type" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'所属国家必填'}]" label="所属国家" prop="country">
                      <app-dict-select v-model="factoryEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="所属地区" prop="region">
                      <el-input v-model.trim="factoryEditor.data.region" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="factoryEditor.data.unifiedCode" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="合作日期" prop="cooperationDate">
                      <el-date-picker v-model="factoryEditor.data.cooperationDate" class="w-full" clearable type="date" value-format="YYYY-MM-DD"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="factoryEditor.data.address" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="factoryEditor.data.addressEn" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="factoryEditor.data.remark" :rows="4" clearable maxlength="2000" type="textarea"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="法定代表人" prop="legalRepresentative">
                      <el-input v-model.trim="factoryEditor.data.legalRepresentative" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="factoryEditor.data.phone" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="factoryEditor.data.fax" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="factoryEditor.data.email" clearable maxlength="100"/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="银行信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="开户银行" prop="bank">
                      <el-input v-model.trim="factoryEditor.data.bank" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="银行账号" prop="bankAccount">
                      <el-input v-model.trim="factoryEditor.data.bankAccount" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="factoryEditor.data.swiftCode" clearable maxlength="20"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="factoryEditor.data.bankAddress" clearable maxlength="100"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="经营信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="付款方式" prop="paymentMethod">
                      <el-input v-model.trim="factoryEditor.data.paymentMethod" clearable maxlength="100"/>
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
                    <el-button :icon="Add" size="small" type="primary" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="factoryEditor.data.contacts" border size="small" stripe>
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
                    <el-table-column v-slot="{row}" label="备注" prop="contactRemark">
                      <el-input v-model.trim="row.contactRemark" clearable maxlength="100" size="small"/>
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
import factoryApi from '@/application/api/factoryApi.ts';
import type FactoryDto from '@/application/model/dto/FactoryDto';
import type FactoryContactDto from '@/application/model/dto/FactoryContactDto';
import type FactoryQuery from '@/application/model/query/FactoryQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import FactoryService from "@/application/service/FactoryService.ts";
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
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.disable(factory.id!);
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.addSuccess("已停用");
      factoryEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已停用");
    }
    await queryFactory();
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleSubmit = async (factory: FactoryDto) => {
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.submit(factory.id!);
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.addSuccess("已提交");
      factoryEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已提交");
    }
    await queryFactory();
  } catch (e) {
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.addError(e as Error);
    } else {
      Notifier.messageError(e as Error);
    }
  } finally {
    factoryEditor.finishWriting();
  }
};

const handleEnable = async (factory: FactoryDto) => {
  if (!factory?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该加工厂吗？')
  try {
    factoryEditor.startWriting();
    const resp = await factoryApi.enable(factory.id!);
    if (factoryEditor.isVisible && factoryEditor.data.id === factory.id) {
      factoryEditor.addSuccess("已启用");
      factoryEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryFactory();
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

