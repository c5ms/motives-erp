<template>
  <app-page>
    <app-grid-view :grid="supplierGrid" @query="querySupplier" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="供应商名称">
          <el-input v-model="supplierGridParams.query.name" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商简称">
          <el-input v-model="supplierGridParams.query.shortName" clearable>
            <template #prepend>包含</template>
          </el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="supplierGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" placeholder="全部"/>
        </app-grid-params-field>
      </template>
      <template #title>
        <el-button type="primary" :icon="Add" @click="handleCreateSupplier()">新建</el-button>
      </template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySupplier()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySupplier(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="supplierGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column label="供应商名称" prop="name" width="180" :formatter="appGridFormatter.link(handleEditSupplier)"/>
          <el-table-column label="供应商简称" prop="shortName" width="120"/>
          <el-table-column label="类型" width="100" align="center" v-slot="{row}">
            <div class="space-x-1">
              <app-tag v-if="row.isFabric">面料</app-tag>
              <app-tag v-if="row.isAccessory">辅料</app-tag>
            </div>
          </el-table-column>
          <el-table-column label="所属国家" prop="country" width="90" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
          <el-table-column label="所属地区" prop="region" width="100"/>
          <el-table-column label="类别" prop="category" width="100"/>
          <el-table-column label="来源" prop="source" width="100"/>
          <el-table-column label="性质" prop="nature" width="100"/>
          <el-table-column label="电话" prop="phone" width="120"/>
          <el-table-column label="邮箱" prop="email" width="160"/>
          <el-table-column label="GRS认证" prop="isGrsCertification" width="90" align="center" :formatter="appGridFormatter.yesOrNo('有','无')"/>
          <el-table-column label="是否海外" prop="isOversea" width="90" align="center" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="90" fixed="right" align="center" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopySupplier(row)"/>
              <el-button :icon="Delete" @click="deleteSupplier(row)" :disabled="!supplierUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1200px" height="900px" :editor="supplierEditor" title="供应商">
      <app-editor-view :editor="supplierEditor" @save="saveSupplier" show-logs>
        <template #buttons>
          <el-button-group>
            <el-button :loading="supplierEditor.isLoading" @click="saveSupplier" :icon="Save" :disabled="!supplierUtils.canEdit(supplierEditor.data)">保存</el-button>
            <el-button :loading="supplierEditor.isLoading" @click="handleSubmit(supplierEditor.data)" :icon="Check" :disabled="!supplierUtils.canSubmit(supplierEditor.data)">提交</el-button>
            <el-button :loading="supplierEditor.isLoading" @click="handleEnable(supplierEditor.data)" :icon="Check" :disabled="!supplierUtils.canEnable(supplierEditor.data)">启用</el-button>
            <el-button :loading="supplierEditor.isLoading" @click="handleDisable(supplierEditor.data)" :icon="Close" :disabled="!supplierUtils.canDisable(supplierEditor.data)">停用</el-button>
            <el-button :loading="supplierEditor.isLoading" @click="deleteSupplier(supplierEditor.data)" :icon="Delete" :disabled="!supplierUtils.canDelete(supplierEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="supplierForm" :model="supplierEditor.data" @submit.prevent label-width="11em">
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="供应商名称" prop="name" :rules="[{required:true,message:'名称必填'}]">
                      <el-input v-model.trim="supplierEditor.data.name" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="英文名称" prop="nameEn">
                      <el-input v-model.trim="supplierEditor.data.nameEn" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="供应商简称" prop="shortName" :rules="[{required:true,message:'简称必填'}]">
                      <el-input v-model.trim="supplierEditor.data.shortName" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="类型" prop="supplierType">
                      <el-checkbox v-model="supplierEditor.data.isFabric">面料</el-checkbox>
                      <el-checkbox v-model="supplierEditor.data.isAccessory">辅料</el-checkbox>
                    </el-form-item>
                    <el-form-item label="所属国家" prop="country" :rules="[{required:true,message:'所属国家必填'}]">
                      <app-dict-select v-model="supplierEditor.data.country" :dictionary="bizDictionary.Country" placeholder="请选择" clearable/>
                    </el-form-item>
                    <el-form-item label="所属地区" prop="region">
                      <el-input v-model.trim="supplierEditor.data.region" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="类别" prop="category">
                      <el-input v-model.trim="supplierEditor.data.category" maxlength="10" clearable/>
                    </el-form-item>
                    <el-form-item label="来源" prop="source">
                      <el-input v-model.trim="supplierEditor.data.source" maxlength="10" clearable/>
                    </el-form-item>
                    <el-form-item label="性质" prop="nature">
                      <el-input v-model.trim="supplierEditor.data.nature" maxlength="10" clearable/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="supplierEditor.data.unifiedCode" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="注册日期" prop="registerDate">
                      <el-date-picker v-model="supplierEditor.data.registerDate" type="date" value-format="YYYY-MM-DD" clearable class="w-full"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="supplierEditor.data.address" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="supplierEditor.data.addressEn" maxlength="500" clearable/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="supplierEditor.data.remark" type="textarea" maxlength="500" :rows="4" clearable/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2 ">
                    <el-form-item label="法定代表人" prop="legalRepresentative">
                      <el-input v-model.trim="supplierEditor.data.legalRepresentative" maxlength="100" clearable/>
                    </el-form-item>
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="supplierEditor.data.phone" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="supplierEditor.data.fax" maxlength="50" clearable/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="supplierEditor.data.email" maxlength="100" clearable/>
                    </el-form-item>
                  </div>
                </app-panel>
                <app-panel title="经营信息">
                  <div class="grid grid-cols-2 ">
                    <el-form-item label="注册资本" prop="registeredCapital">
                      <el-input-number v-model="supplierEditor.data.registeredCapital" :controls="false" align="left">
                        <template #suffix>万元</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="年销售额" prop="annualSales">
                      <el-input-number v-model="supplierEditor.data.annualSales" :controls="false" :precision="2" :min="0" align="left">
                        <template #suffix>万元</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="员工人数" prop="employeeNumber">
                      <el-input-number v-model="supplierEditor.data.employeeNumber" :controls="false" align="left"/>
                    </el-form-item>
                    <el-form-item label="公司面积" prop="companyArea">
                      <el-input-number v-model="supplierEditor.data.companyArea" :controls="false" :precision="2" :min="0" align="left">
                        <template #suffix>平方米</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="付款方式" prop="paymentMethod">
                      <el-input v-model.trim="supplierEditor.data.paymentMethod" maxlength="200" clearable/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="supplierEditor.data.swiftCode" maxlength="20" clearable/>
                    </el-form-item>
                    <el-form-item label="有无GRS认证" prop="isGrsCertification">
                      <el-checkbox v-model="supplierEditor.data.isGrsCertification"/>
                    </el-form-item>
                    <el-form-item label="是否海外" prop="isOversea">
                      <el-checkbox v-model="supplierEditor.data.isOversea"/>
                    </el-form-item>
                  </div>
                </app-panel>

                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button type="primary" size="small" :icon="Add" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="supplierEditor.data.contacts" border stripe size="small">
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
import supplierApi from '@/application/api/supplierApi.ts';
import type SupplierDto from '@/application/model/dto/SupplierDto';
import type SupplierContactDto from '@/application/model/dto/SupplierContactDto';
import type SupplierQuery from '@/application/model/query/SupplierQuery';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import supplierUtils from "@/application/service/SupplierService.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import AppTag from "@/framework/component/AppTag.vue";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";

const supplierForm = useTemplateRef<FormInstance>('supplierForm')
const supplierEditor = useDataEditor<SupplierDto>();
const supplierGrid = useDataGrid<SupplierDto>();
const supplierGridParams = useDataGridParams<SupplierQuery>({})


const querySupplier = async (reset: boolean = false) => {
  try {
    reset && supplierGridParams.reset();
    supplierGrid.startLoading();
    const result = await supplierApi.query(supplierGridParams.query, supplierGrid.pagination);
    supplierGrid.updatePage(result)
  } finally {
    supplierGrid.finishLoading();
  }
};

const deleteSupplier = async (supplier: SupplierDto) => {
  await Notifier.messageConfirm('您确定要删除该供应商吗？')
  try {
    supplierEditor.startWriting();
    await supplierApi.delete(supplier.id!);
    await querySupplier();
    supplierEditor.addWarning("供应商已删除");
    supplierEditor.close();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleCreateSupplier = async () => {
  supplierEditor.edit({status: PartnerStatus.DRAFT.name, contacts: []});
};

const handleEditSupplier = async (supplier: SupplierDto) => {
  supplierEditor.open();
  try {
    const detail = await supplierApi.getById(supplier.id!);
    detail.contacts = detail.contacts ?? [];
    supplierEditor.edit(detail);
  } catch (e) {
    supplierEditor.addError(e as Error);
    supplierEditor.close();
  }
};

const handleDisable = async (supplier: SupplierDto) => {
  await Notifier.messageConfirm('您确定要停用该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.disable(supplier.id!);
    supplierEditor.addSuccess("已停用");
    if (supplierEditor.isVisible && supplierEditor.data.id === supplier.id) {
      supplierEditor.merge(resp);
    }
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleSubmit = async (supplier: SupplierDto) => {
  await Notifier.messageConfirm('您确定要提交该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.submit(supplier.id!);
    supplierEditor.addSuccess("已提交");
    if (supplierEditor.isVisible && supplierEditor.data.id === supplier.id) {
      supplierEditor.merge(resp);
    }
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleEnable = async (supplier: SupplierDto) => {
  await Notifier.messageConfirm('您确定要启用该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.enable(supplier.id!);
    supplierEditor.addSuccess("已启用");
    if (supplierEditor.isVisible && supplierEditor.data.id === supplier.id) {
      supplierEditor.merge(resp);
    }
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleCopySupplier = async (supplier: SupplierDto) => {
  try {
    const cloned = XEUtils.clone(supplier, true) as SupplierDto;
    delete cloned.id;
    cloned.status = PartnerStatus.DRAFT.name;
    cloned.contacts = (cloned.contacts ?? []).map((contact: SupplierContactDto) => {
      const next = {...contact};
      delete next.id;
      return next;
    });
    supplierEditor.edit(cloned);
  } catch (e) {
    supplierEditor.addError(e as Error);
  }
};

const addContact = () => {
  if (!supplierEditor.data.contacts) {
    supplierEditor.data.contacts = [];
  }
  supplierEditor.data.contacts.push({});
};

const removeContact = (index: number) => {
  supplierEditor.data.contacts?.splice(index, 1);
};

const sanitizeContacts = () => {
  supplierEditor.data.contacts = (supplierEditor.data.contacts ?? []).filter(contact => contact.contactName || contact.contactPhone || contact.contactFax || contact.contactEmail || contact.contactRemark);
};

const saveSupplier = async () => {
  await supplierForm.value?.validate();
  sanitizeContacts();
  if (!supplierEditor.data.isFabric && !supplierEditor.data.isAccessory) {
    Notifier.messageWarning('请选择供应商类型')
    return
  }
  if (!supplierEditor.data.id && !supplierEditor.data.status) {
    supplierEditor.data.status = PartnerStatus.DRAFT.name;
  }
  try {
    supplierEditor.startWriting();
    const response = await supplierApi.save(supplierEditor.data);
    response.contacts = response.contacts ?? [];
    supplierEditor.merge(response);
    supplierEditor.addSuccess("供应商已保存");
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

onMounted(querySupplier)
</script>
