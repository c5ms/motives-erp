<template>
  <app-page>
    <app-grid-view :grid="supplierGrid" pagination query-form-label-width="5em" show-query-form @query="querySupplier">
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
        <el-button :icon="Add" type="primary" @click="handleCreateSupplier()">新建</el-button>
      </template>
      <template #buttons>
        <el-button :icon="Search" type="primary" @click="querySupplier()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="querySupplier(true)">重置</el-button>
      </template>
      <template #data>
        <el-table :data="supplierGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="#" prop="id" width="60"/>
          <el-table-column label="供应商名称" prop="name" :formatter="appGridFormatter.link(handleEditSupplier)"/>
          <el-table-column label="供应商简称" prop="shortName"/>
          <el-table-column label="类型" v-slot="{row}" align="center" width="100">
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
          <el-table-column label="GRS认证" prop="isGrsCertification" align="center" width="90" :formatter="appGridFormatter.yesOrNo('有','无')"/>
          <el-table-column label="是否海外" prop="isOversea" align="center" width="90" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" align="center" fixed="right" width="90" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"></el-table-column>
          <el-table-column label="操作" v-slot="{row}" align="center" fixed="right" width="130">
            <el-button-group>
              <el-button v-if="SupplierService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="SupplierService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="SupplierService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopySupplier(row)"></el-button>
              <el-button :disabled="!SupplierService.canDelete(row)" :icon="Delete" @click="deleteSupplier(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="supplierEditor" height="900px" title="供应商" width="1200px">
      <app-editor-view :editor="supplierEditor" show-logs @save="saveSupplier">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!SupplierService.canEdit(supplierEditor.data)" :icon="Save" :loading="supplierEditor.isLoading" @click="saveSupplier(supplierEditor.data)">保存</el-button>
            <el-button :disabled="!SupplierService.canSubmit(supplierEditor.data)" :icon="CheckOne" :loading="supplierEditor.isLoading" @click="handleSubmit(supplierEditor.data)">提交</el-button>
            <el-button :disabled="!SupplierService.canEnable(supplierEditor.data)" :icon="CheckOne" :loading="supplierEditor.isLoading" @click="handleEnable(supplierEditor.data)">启用</el-button>
            <el-button :disabled="!SupplierService.canDisable(supplierEditor.data)" :icon="CloseOne" :loading="supplierEditor.isLoading" @click="handleDisable(supplierEditor.data)">停用</el-button>
            <el-button :disabled="!SupplierService.canDelete(supplierEditor.data)" :icon="Delete" :loading="supplierEditor.isLoading" @click="deleteSupplier(supplierEditor.data)">删除</el-button>
          </el-button-group>
        </template>
        <template #default>
          <div class="px-1">
            <el-form ref="supplierForm" :model="supplierEditor.data" label-width="11em" @submit.prevent>
              <div class="space-y-1">
                <app-panel title="基本信息">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{required:true,message:'名称必填'}]" label="供应商名称" prop="name">
                      <el-input v-model.trim="supplierEditor.data.name" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="英文名称" prop="nameEn">
                      <el-input v-model.trim="supplierEditor.data.nameEn" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'简称必填'}]" label="供应商简称" prop="shortName">
                      <el-input v-model.trim="supplierEditor.data.shortName" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="类型" prop="supplierType">
                      <el-checkbox v-model="supplierEditor.data.isFabric">面料</el-checkbox>
                      <el-checkbox v-model="supplierEditor.data.isAccessory">辅料</el-checkbox>
                    </el-form-item>
                    <el-form-item :rules="[{required:true,message:'所属国家必填'}]" label="所属国家" prop="country">
                      <app-dict-select v-model="supplierEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="所属地区" prop="region">
                      <el-input v-model.trim="supplierEditor.data.region" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="类别" prop="category">
                      <el-input v-model.trim="supplierEditor.data.category" clearable maxlength="10"/>
                    </el-form-item>
                    <el-form-item label="来源" prop="source">
                      <el-input v-model.trim="supplierEditor.data.source" clearable maxlength="10"/>
                    </el-form-item>
                    <el-form-item label="性质" prop="nature">
                      <el-input v-model.trim="supplierEditor.data.nature" clearable maxlength="10"/>
                    </el-form-item>
                    <el-form-item label="统一信用代码" prop="unifiedCode">
                      <el-input v-model.trim="supplierEditor.data.unifiedCode" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="注册日期" prop="registerDate">
                      <el-date-picker v-model="supplierEditor.data.registerDate" class="w-full" clearable type="date" value-format="YYYY-MM-DD"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="地址" prop="address">
                    <el-input v-model.trim="supplierEditor.data.address" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="supplierEditor.data.addressEn" clearable maxlength="500"/>
                  </el-form-item>
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="supplierEditor.data.remark" :rows="4" clearable maxlength="500" type="textarea"/>
                  </el-form-item>
                </app-panel>
                <app-panel title="联系信息">
                  <div class="grid grid-cols-2 ">
                    <el-form-item label="法定代表人" prop="legalRepresentative">
                      <el-input v-model.trim="supplierEditor.data.legalRepresentative" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="电话" prop="phone">
                      <el-input v-model.trim="supplierEditor.data.phone" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="传真" prop="fax">
                      <el-input v-model.trim="supplierEditor.data.fax" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model.trim="supplierEditor.data.email" clearable maxlength="100"/>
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
                      <el-input-number v-model="supplierEditor.data.annualSales" :controls="false" :min="0" :precision="2" align="left">
                        <template #suffix>万元</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="员工人数" prop="employeeNumber">
                      <el-input-number v-model="supplierEditor.data.employeeNumber" :controls="false" align="left"/>
                    </el-form-item>
                    <el-form-item label="公司面积" prop="companyArea">
                      <el-input-number v-model="supplierEditor.data.companyArea" :controls="false" :min="0" :precision="2" align="left">
                        <template #suffix>平方米</template>
                      </el-input-number>
                    </el-form-item>
                    <el-form-item label="付款方式" prop="paymentMethod">
                      <el-input v-model.trim="supplierEditor.data.paymentMethod" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="supplierEditor.data.swiftCode" clearable maxlength="20"/>
                    </el-form-item>
                    <el-form-item label="开户行" prop="bankName">
                      <el-input v-model.trim="supplierEditor.data.bankName" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="银行账户" prop="bankAccount">
                      <el-input v-model.trim="supplierEditor.data.bankAccount" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item class="col-span-2" label="银行地址" prop="bankAddress">
                      <el-input v-model.trim="supplierEditor.data.bankAddress" clearable maxlength="500"/>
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
                    <el-button :icon="Add" type="primary" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="supplierEditor.data.contacts" border stripe>
                    <el-table-column label="联系人姓名" prop="contactName" v-slot="{row}" width="180">
                      <el-input v-model.trim="row.contactName" clearable maxlength="100"/>
                    </el-table-column>
                    <el-table-column label="联系电话" prop="contactPhone" v-slot="{row}" width="180">
                      <el-input v-model.trim="row.contactPhone" clearable maxlength="50"/>
                    </el-table-column>
                    <el-table-column label="传真" prop="contactFax" v-slot="{row}" width="180">
                      <el-input v-model.trim="row.contactFax" clearable maxlength="50"/>
                    </el-table-column>
                    <el-table-column label="邮箱" prop="contactEmail" v-slot="{row}" width="180">
                      <el-input v-model.trim="row.contactEmail" clearable maxlength="100"/>
                    </el-table-column>
                    <el-table-column label="备注" prop="contactRemark" v-slot="{row}">
                      <el-input v-model.trim="row.contactRemark" clearable maxlength="100"/>
                    </el-table-column>
                    <el-table-column label="操作" v-slot="{row, $index}" align="center" fixed="right" width="140">
                      <el-button :icon="Delete" type="danger" @click="removeContact($index)">删除</el-button>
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
import SupplierService from "@/application/service/SupplierService.ts";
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
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要停用该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.disable(supplier.id!);
    supplierEditor.addSuccess("已停用");
    supplierEditor.merge(resp);
    Notifier.messageSuccess("已停用");
    await querySupplier();
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleSubmit = async (supplier: SupplierDto) => {
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要提交该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.submit(supplier.id!);
    supplierEditor.addSuccess("已提交");
    supplierEditor.merge(resp);
    Notifier.messageSuccess("已提交");
    await querySupplier();
  } catch (e) {
    supplierEditor.addError(e as Error);
  } finally {
    supplierEditor.finishWriting();
  }
};

const handleEnable = async (supplier: SupplierDto) => {
  if (!supplier?.id) {
    return;
  }
  await Notifier.messageConfirm('您确定要启用该供应商吗？')
  try {
    supplierEditor.startWriting();
    const resp = await supplierApi.enable(supplier.id!);
    supplierEditor.addSuccess("已启用");
    supplierEditor.merge(resp);
    Notifier.messageSuccess("已启用");
    await querySupplier();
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

const saveSupplier = async (supplier: SupplierDto) => {
  await supplierForm.value?.validate();
  sanitizeContacts();
  if (!supplier.isFabric && !supplier.isAccessory) {
    Notifier.messageWarning('请选择供应商类型')
    return
  }
  try {
    supplierEditor.startWriting();
    const response = await supplierApi.save(supplier);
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
