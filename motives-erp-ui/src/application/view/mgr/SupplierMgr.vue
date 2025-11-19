<template>
  <app-page>
    <app-grid-view :grid="supplierGrid" @query="querySupplier" query-form-label-width="5em" pagination show-query-form>
      <template #form>
        <app-grid-params-field label="供应商编码">
          <el-input v-model="supplierGridParams.query.supplierCode" clearable><template #prepend>包含</template></el-input>
        </app-grid-params-field>
        <app-grid-params-field label="供应商名称">
          <el-input v-model="supplierGridParams.query.supplierName" clearable><template #prepend>包含</template></el-input>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="supplierGridParams.query.status" :dictionary="dictionary.SupplierStatus" placeholder="全部"/>
        </app-grid-params-field>
        <app-grid-params-field label="是否停用">
          <el-select v-model="supplierGridParams.query.isDisabled" clearable placeholder="全部"><el-option label="是" :value="true"/><el-option label="否" :value="false"/></el-select>
        </app-grid-params-field>
      </template>
      <template #title><el-button type="primary" :icon="Add" @click="handleCreateSupplier()">新建</el-button></template>
      <template #buttons>
        <el-button type="primary" :icon="Search" @click="querySupplier()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="querySupplier(true)">重置</el-button>
      </template>
      <template #data>
        <el-table height="100%" row-key="id" border :data="supplierGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="供应商编码" prop="supplierCode" width="120" :formatter="appGridFormatter.link(handleEditSupplier)"/>
          <el-table-column label="供应商名称" prop="supplierName" width="120"/>
          <el-table-column label="供应商类型" prop="supplierType" width="120"/>
          <el-table-column label="供应商分类" prop="supplierCategory" width="120"/>
          <el-table-column label="供应商来源" prop="supplierSource" width="120"/>
          <el-table-column label="供应商性质" prop="supplierNature" width="120"/>
          <el-table-column label="所属地区" prop="region" width="120"/>
          <el-table-column label="注册地址" prop="address" width="120"/>
          <el-table-column label="联系电话" prop="phone" width="120"/>
          <el-table-column label="状态" prop="status" width="120" v-slot="{row}"><app-dict-render :dictionary="dictionary.SupplierStatus" :value="row.status"/></el-table-column>
          <el-table-column label="是否停用" prop="isDisabled" width="120" align="center" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="注册日期" prop="registerDate" width="180" :formatter="appGridFormatter.date(SystemFormats.datetime)"/>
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
          <div class="px-4 pt-4">
            <el-form ref="supplierForm" :model="supplierEditor.data" @submit.prevent label-width="11em" class="px-4">
              <div class="grid grid-cols-2">
                <el-form-item label="供应商编码" prop="supplierCode" :rules="[{required:true,message:'供应商编码必填'}]"><el-input v-model.trim="supplierEditor.data.supplierCode" maxlength="20" clearable/></el-form-item>
                <el-form-item label="供应商名称" prop="supplierName" :rules="[{required:true,message:'供应商名称必填'}]"><el-input v-model.trim="supplierEditor.data.supplierName" maxlength="200" clearable/></el-form-item>
                <el-form-item label="供应商英文名称" prop="supplierNameEn"><el-input v-model.trim="supplierEditor.data.supplierNameEn" maxlength="200" clearable/></el-form-item>
                <el-form-item label="供应商简称" prop="supplierShortName" :rules="[{required:true,message:'供应商简称必填'}]"><el-input v-model.trim="supplierEditor.data.supplierShortName" maxlength="100" clearable/></el-form-item>
                <el-form-item label="供应商类型" prop="supplierType" :rules="[{required:true,message:'供应商类型必填'}]"><app-dict-select :dictionary="dictionary.SupplierType" v-model="supplierEditor.data.supplierType" clearable/></el-form-item>
                <el-form-item label="供应商分类" prop="supplierCategory" :rules="[{required:true,message:'供应商分类必填'}]"><el-input v-model.trim="supplierEditor.data.supplierCategory" maxlength="10" clearable/></el-form-item>
                <el-form-item label="供应商来源" prop="supplierSource" :rules="[{required:true,message:'供应商来源必填'}]"><el-input v-model.trim="supplierEditor.data.supplierSource" maxlength="10" clearable/></el-form-item>
                <el-form-item label="供应商性质" prop="supplierNature" :rules="[{required:true,message:'供应商性质必填'}]"><el-input v-model.trim="supplierEditor.data.supplierNature" maxlength="10" clearable/></el-form-item>
                <el-form-item label="所属地区" prop="region" :rules="[{required:true,message:'所属地区必填'}]"><el-input v-model.trim="supplierEditor.data.region" maxlength="200" clearable/></el-form-item>
                <el-form-item label="注册地址" prop="address" :rules="[{required:true,message:'地址必填'}]"><el-input v-model.trim="supplierEditor.data.address" maxlength="500" clearable/></el-form-item>
                <el-form-item label="注册地址英文" prop="addressEn"><el-input v-model.trim="supplierEditor.data.addressEn" maxlength="500" clearable/></el-form-item>
                <el-form-item label="注册日期" prop="registerDate" :rules="[{required:true,message:'注册日期必填'}]"><el-date-picker v-model="supplierEditor.data.registerDate" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" clearable/></el-form-item>
                <el-form-item label="法人代表" prop="legalRepresentative" :rules="[{required:true,message:'法人代表必填'}]"><el-input v-model.trim="supplierEditor.data.legalRepresentative" maxlength="100" clearable/></el-form-item>
                <el-form-item label="联系电话" prop="phone" :rules="[{required:true,message:'联系电话必填'}]"><el-input v-model.trim="supplierEditor.data.phone" maxlength="50" clearable/></el-form-item>
                <el-form-item label="传真" prop="fax"><el-input v-model.trim="supplierEditor.data.fax" maxlength="50" clearable/></el-form-item>
                <el-form-item label="邮箱" prop="email"><el-input v-model.trim="supplierEditor.data.email" maxlength="100" clearable/></el-form-item>
                <el-form-item label="税号" prop="taxNo" :rules="[{required:true,message:'税号必填'}]"><el-input v-model.trim="supplierEditor.data.taxNo" maxlength="100" clearable/></el-form-item>
                <el-form-item label="注册资本" prop="registeredCapital" :rules="[{required:true,message:'注册资本必填'}]"><el-input-number v-model="supplierEditor.data.registeredCapital" :precision="2" :min="0" class="w-full"/></el-form-item>
                <el-form-item label="年销售额" prop="annualSales" :rules="[{required:true,message:'年销售额必填'}]"><el-input-number v-model="supplierEditor.data.annualSales" :precision="2" :min="0" class="w-full"/></el-form-item>
                <el-form-item label="员工数量" prop="employeeNumber" :rules="[{required:true,message:'员工数量必填'}]"><el-input-number v-model="supplierEditor.data.employeeNumber" :min="0" class="w-full"/></el-form-item>
                <el-form-item label="厂房面积" prop="companyArea"><el-input-number v-model="supplierEditor.data.companyArea" :precision="2" :min="0" class="w-full"/></el-form-item>
                <el-form-item label="付款方式" prop="paymentMethod" :rules="[{required:true,message:'付款方式必填'}]"><app-dict-select :dictionary="dictionary.PaymentMethod" v-model="supplierEditor.data.paymentMethod" clearable/></el-form-item>
                <el-form-item label="Swift-Code" prop="swiftCode" :rules="[{required:true,message:'Swift-Code必填'}]"><el-input v-model.trim="supplierEditor.data.swiftCode" maxlength="20" clearable/></el-form-item>
                <el-form-item label="GRS认证" prop="grsCertification" :rules="[{required:true,message:'GRS认证必填'}]"><el-input v-model.trim="supplierEditor.data.grsCertification" maxlength="200" clearable/></el-form-item>
                <el-form-item label="公司简介" prop="companyProfile" :rules="[{required:true,message:'公司简介必填'}]"><el-input v-model.trim="supplierEditor.data.companyProfile" type="textarea" maxlength="2000" :rows="4" clearable/></el-form-item>
                <el-form-item label="主要客户" prop="cooperationMainCustomer" :rules="[{required:true,message:'主要客户必填'}]"><el-input v-model.trim="supplierEditor.data.cooperationMainCustomer" type="textarea" maxlength="2000" :rows="4" clearable/></el-form-item>
                <el-form-item label="设备情况" prop="ownedEquipment"><el-input v-model.trim="supplierEditor.data.ownedEquipment" type="textarea" maxlength="2000" :rows="4" clearable/></el-form-item>
              </div>
              <app-panel title="联系人管理">
                <template #buttons>
                  <el-button type="primary" size="small" :icon="Add" @click="addContact">添加联系人</el-button>
                </template>
                <div>
                  <el-table :data="supplierEditor.data.contacts" border stripe size="small">
                    <el-table-column label="#" prop="id" width="60" align="center"/>
                    <el-table-column label="联系人姓名" prop="contactName" width="120">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactName" maxlength="100" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="联系电话" prop="contactPhone" width="130">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactPhone" maxlength="50" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="传真" prop="contactFax" width="120">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactFax" maxlength="50" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="邮箱" prop="contactEmail" min-width="180">
                      <template v-slot="{row, $index}">
                        <el-input v-model.trim="row.contactEmail" maxlength="100" clearable size="small"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="80" align="center">
                      <template v-slot="{row, $index}">
                        <el-button type="danger" size="small" :icon="Delete" @click="removeContact($index)">删除</el-button>
                      </template>
                    </el-table-column>
                  </el-table>
                </div>
              </app-panel>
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
import supplierApi, {type Supplier, type SupplierContact, type SupplierQuery} from '@/application/api/supplierApi.ts';
import useDataGrid from "@/framework/util/useDataGrid.ts";
import AppGridView from "@/framework/component/AppGridView.vue";
import Notifier from "@/framework/util/Notifier.ts";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import XEUtils from "xe-utils/ctor";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import supplierUtils from "@/application/view/service/supplierUtils.ts";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppDictRender from "@/framework/component/AppDictRender.vue";
import dictionary from "@/application/common/dictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";
import AppPanel from "@/framework/component/AppPanel.vue";

const supplierForm = useTemplateRef<FormInstance>('supplierForm')
const supplierEditor = useDataEditor<Supplier>();
const supplierGrid = useDataGrid<Supplier>();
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

const deleteSupplier = async (supplier: Supplier) => {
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
  supplierEditor.edit({contacts: []});
};

const handleEditSupplier = async (supplier: Supplier) => {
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

const handleDisable = async (supplier: Supplier) => {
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

const handleEnable = async (supplier: Supplier) => {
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

const handleSubmit = async (supplier: Supplier) => {
  await Notifier.messageConfirm('您确定要提交该供应商吗？提交后状态将变为已启用')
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

const handleCopySupplier = async (supplier: Supplier) => {
  try {
    const cloned = XEUtils.clone(supplier, true) as Supplier;
    delete cloned.id;
    delete cloned.isDisabled;
    delete cloned.disabledDate;
    cloned.contacts = (cloned.contacts ?? []).map((contact: SupplierContact) => {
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
  const newContact: SupplierContact = {
    contactName: ""
  };
  supplierEditor.data.contacts.push(newContact);
};

const removeContact = (index: number) => {
  supplierEditor.data.contacts?.splice(index, 1);
};

const saveSupplier = async () => {
  await supplierForm.value?.validate();
  try {
    supplierEditor.startWriting();
    const response = await supplierApi.save(supplierEditor.data);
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

