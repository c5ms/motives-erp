<template>
  <app-page>
    <app-grid-view :grid="customerGrid" pagination query-form-label-width="5em" show-query-form @query="queryCustomer">

      <template #form>
        <app-grid-params-field label="客户编码">
          <el-input v-model="customerGridParams.query.code" clearable placeholder="请输入客户编码"/>
        </app-grid-params-field>
        <app-grid-params-field label="客户名称">
          <el-input v-model="customerGridParams.query.name" clearable placeholder="请输入客户名称"/>
        </app-grid-params-field>
        <app-grid-params-field label="状态">
          <app-dict-select v-model="customerGridParams.query.status" :dictionary="SysDictionary.PartnerStatus" clearable placeholder="全部"/>
        </app-grid-params-field>
      </template>

      <template #title>
        <el-button :icon="Add" type="primary" @click="handleCreateCustomer">新建</el-button>
      </template>

      <template #buttons>
        <el-button :icon="Search" type="primary" @click="queryCustomer()">查询</el-button>
        <el-button :icon="Undo" type="primary" @click="queryCustomer(true)">重置</el-button>
      </template>

      <template #data>
        <el-table :data="customerGrid.rows" border height="100%" highlight-current-row row-key="id" show-overflow-tooltip>
          <el-table-column label="客户编码" prop="code" width="140"/>
          <el-table-column :formatter="appGridFormatter.link(handleEditCustomer)" label="客户名称" min-width="240" prop="name"/>
          <el-table-column label="简称" prop="shortName" width="140"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.Country)" label="所属国家" prop="country" width="140"/>
          <el-table-column label="联系电话" prop="phone" width="140"/>
          <el-table-column :formatter="appGridFormatter.date('YYYY-MM-DD')" label="发展日期" prop="developmentDate" width="120"/>
          <el-table-column :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)" label="支付方式" prop="paymentMethod" width="140"/>
          <el-table-column :formatter="appGridFormatter.yesOrNo('是','否')" align="center" label="是否投保" prop="isInsured" width="100"/>
          <el-table-column label="备注" min-width="200" prop="remark" show-overflow-tooltip/>
          <el-table-column :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)" align="center" label="状态" prop="status" width="100"/>
          <el-table-column v-slot="{row}" align="center" fixed="right" label="操作" width="130">
            <el-button-group>
              <el-button v-if="customerService.canSubmit(row)" :icon="CheckOne" @click="handleSubmit(row)"></el-button>
              <el-button v-if="customerService.canEnable(row)" :icon="CheckOne" @click="handleEnable(row)"></el-button>
              <el-button v-if="customerService.canDisable(row)" :icon="CloseOne" @click="handleDisable(row)"></el-button>
              <el-button :icon="Copy" @click="handleCopyCustomer(row)"></el-button>
              <el-button :disabled="!customerService.canDelete(row)" :icon="Delete" @click="deleteCustomer(row)"></el-button>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window :editor="customerEditor" height="900px" title="客户信息" width="1100px">
      <app-editor-view :editor="customerEditor" show-logs @save="saveCustomer">
        <template #buttons>
          <el-button-group>
            <el-button :disabled="!customerService.canEdit(customerEditor.data)" :icon="Save" :loading="customerEditor.isLoading" @click="saveCustomer">保存</el-button>
            <el-button :disabled="!customerService.canSubmit(customerEditor.data)" :icon="CheckOne" :loading="customerEditor.isLoading" @click="handleSubmit(customerEditor.data)">提交</el-button>
            <el-button :disabled="!customerService.canEnable(customerEditor.data)" :icon="CheckOne" :loading="customerEditor.isLoading" @click="handleEnable(customerEditor.data)">启用</el-button>
            <el-button :disabled="!customerService.canDisable(customerEditor.data)" :icon="CloseOne" :loading="customerEditor.isLoading" @click="handleDisable(customerEditor.data)">禁用</el-button>
            <el-button :disabled="!customerService.canDelete(customerEditor.data)" :icon="Delete" :loading="customerEditor.isLoading" @click="deleteCustomer(customerEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-form ref="customerForm" :model="customerEditor.data" label-width="11em" @submit.prevent>
              <div class="space-y-1">
                <app-panel title="基础信息">
                  <div class="grid grid-cols-2">
                    <el-form-item :rules="[{required: true, message: '客户编码必填'}]" label="客户编码" prop="code">
                      <el-input v-model.trim="customerEditor.data.code" :disabled="!!customerEditor.data.id" clearable maxlength="64"/>
                    </el-form-item>
                    <el-form-item :rules="[{required: true, message: '客户名称必填'}]" label="客户名称" prop="name">
                      <el-input v-model.trim="customerEditor.data.name" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="客户英文名称" prop="nameEn">
                      <el-input v-model.trim="customerEditor.data.nameEn" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item :rules="[{required: true, message: '客户简称必填'}]" label="客户简称" prop="shortName">
                      <el-input v-model.trim="customerEditor.data.shortName" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="所属国家" prop="country">
                      <app-dict-select v-model="customerEditor.data.country" :dictionary="bizDictionary.Country" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="联系电话" prop="phone">
                      <el-input v-model.trim="customerEditor.data.phone" clearable maxlength="50"/>
                    </el-form-item>
                    <el-form-item label="电子邮箱" prop="email">
                      <el-input v-model.trim="customerEditor.data.email" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="发展日期" prop="developmentDate">
                      <el-date-picker v-model="customerEditor.data.developmentDate" :format="SystemFormats.date" :value-format="SystemFormats.date" class="w-full" clearable placeholder="选择日期" type="date"/>
                    </el-form-item>
                    <el-form-item label="成立日期" prop="establishmentDate">
                      <el-date-picker v-model="customerEditor.data.establishmentDate" class="w-full" clearable format="YYYY-MM-DD" placeholder="选择日期" type="date" value-format="YYYY-MM-DD"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="中文地址" prop="address">
                    <el-input v-model.trim="customerEditor.data.address" :rows="2" maxlength="500" show-word-limit type="textarea"/>
                  </el-form-item>
                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="customerEditor.data.addressEn" :rows="2" maxlength="500" show-word-limit type="textarea"/>
                  </el-form-item>
                </app-panel>

                <app-panel title="付款信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="付款方式" prop="paymentMethod">
                      <app-dict-select v-model="customerEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" clearable placeholder="请选择"/>
                    </el-form-item>
                    <el-form-item label="账期(天)" prop="accountPeriod">
                      <el-input-number v-model="customerEditor.data.accountPeriod" :controls="false" :max="365" :min="0" class="w-full" placeholder="天数"/>
                    </el-form-item>
                    <el-form-item label="付款条款" prop="paymentTerm">
                      <el-input v-model.trim="customerEditor.data.paymentTerm" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="银行名称" prop="bankName">
                      <el-input v-model.trim="customerEditor.data.bankName" clearable maxlength="200"/>
                    </el-form-item>
                    <el-form-item label="银行账号" prop="accountNumber">
                      <el-input v-model.trim="customerEditor.data.accountNumber" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="Swift code" prop="swiftCode">
                      <el-input v-model.trim="customerEditor.data.swiftCode" clearable maxlength="50"/>
                    </el-form-item>
                  </div>
                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="customerEditor.data.bankAddress" :rows="2" maxlength="500" show-word-limit type="textarea"/>
                  </el-form-item>
                </app-panel>

                <app-panel title="保险信息">
                  <div class="grid grid-cols-2">
                    <el-form-item label="是否投保" prop="isInsured">
                      <el-switch v-model="customerEditor.data.isInsured"/>
                    </el-form-item>
                    <el-form-item label="保险买方代码" prop="insuranceBuyerCode">
                      <el-input v-model.trim="customerEditor.data.insuranceBuyerCode" clearable maxlength="100"/>
                    </el-form-item>
                    <el-form-item label="保险额度" prop="insuranceLimit">
                      <el-input-number v-model="customerEditor.data.insuranceLimit" :controls="false" :min="0" :precision="2" :step="1000" class="w-full" placeholder="金额"/>
                    </el-form-item>
                    <el-form-item label="保险比例" prop="insuranceRatio">
                      <el-input-number v-model="customerEditor.data.insuranceRatio" :controls="false" :max="100" :min="0" :precision="2" :step="0.1" class="w-full" placeholder="百分比">
                        <template #suffix>%</template>
                      </el-input-number>
                    </el-form-item>
                  </div>
                </app-panel>

                <app-panel title="其他信息">
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="customerEditor.data.remark" :rows="3" maxlength="500" show-word-limit type="textarea"/>
                  </el-form-item>
                </app-panel>

                <app-panel title="联系人管理">
                  <template #buttons>
                    <el-button :icon="Add" size="small" type="primary" @click="addContact">添加联系人</el-button>
                  </template>
                  <el-table :data="customerEditor.data.contacts" border size="small" stripe>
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
import AppGridView from "@/framework/component/AppGridView.vue";
import AppGridParamsField from "@/framework/component/AppGridParamsField.vue";
import AppEditorWindow from "@/framework/component/AppEditorWindow.vue";
import AppEditorView from "@/framework/component/AppEditorView.vue";
import AppDictSelect from "@/framework/component/AppDictSelect.vue";
import AppPanel from "@/framework/component/AppPanel.vue";
import useDataGrid from "@/framework/util/useDataGrid.ts";
import useDataEditor from "@/framework/util/useDataEditor.ts";
import useDataGridParams from "@/framework/util/useDataGridParams.ts";
import Notifier from "@/framework/util/Notifier.ts";
import XEUtils from "xe-utils/ctor";
import appGridFormatter from "@/framework/component/AppGridFormatter.tsx";
import customerApi from "@/application/api/customerApi.ts";
import type CustomerDto from "@/application/model/dto/CustomerDto";
import type CustomerContactDto from "@/application/model/dto/CustomerContactDto";
import type CustomerQuery from "@/application/model/query/CustomerQuery";
import SysDictionary from "@/application/model/dictionary/SysDictionary.ts";
import PartnerStatus from "@/application/model/enums/PartnerStatus.ts";
import customerService from "@/application/service/CustomerService.ts";
import bizDictionary from "@/application/model/dictionary/BizDictionary.ts";
import {SystemFormats} from "@/application/common/const.ts";

const customerForm = useTemplateRef<FormInstance>("customerForm");
const customerEditor = useDataEditor<CustomerDto>();
const customerGrid = useDataGrid<CustomerDto>();
const customerGridParams = useDataGridParams<CustomerQuery>({});

const ensureContacts = () => {
  if (!customerEditor.data.contacts) {
    customerEditor.data.contacts = [] as CustomerContactDto[];
  }
};

const addContact = () => {
  ensureContacts();
  customerEditor.data.contacts!.push({} as CustomerContactDto);
};

const removeContact = (index: number) => {
  ensureContacts();
  customerEditor.data.contacts!.splice(index, 1);
};

const queryCustomer = async (reset: boolean = false) => {
  try {
    reset && customerGridParams.reset();
    customerGrid.startLoading();
    const result = await customerApi.query(customerGridParams.query, customerGrid.pagination);
    customerGrid.updatePage(result);
  } finally {
    customerGrid.finishLoading();
  }
};

const deleteCustomer = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要删除该客户吗？");
  try {
    customerEditor.startWriting();
    await customerApi.delete(customer.id);
    await queryCustomer();
    customerEditor.addWarning("客户已删除");
    if (customerEditor.isVisible && customerEditor.data.id === customer.id) {
      customerEditor.close();
    }
  } finally {
    customerEditor.finishWriting();
  }
};

const handleSubmit = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要提交该客户吗？");
  try {
    customerEditor.startWriting();
    const resp = await customerApi.submit(customer.id);
    customerEditor.addSuccess("已提交");
    customerEditor.merge(resp);
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
  } finally {
    customerEditor.finishWriting();
  }
};

const handleEnable = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要启用该客户吗？");
  try {
    customerEditor.startWriting();
    const resp = await customerApi.enable(customer.id);
    if (customerEditor.isVisible && customerEditor.data.id === customer.id) {
      customerEditor.addSuccess("已启用");
      customerEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已启用");
    }
    await queryCustomer();
  } finally {
    customerEditor.finishWriting();
  }
};

const handleDisable = async (customer: CustomerDto) => {
  if (!customer?.id) {
    return;
  }
  await Notifier.messageConfirm("您确定要禁用该客户吗？");
  try {
    customerEditor.startWriting();
    const resp = await customerApi.disable(customer.id);
    if (customerEditor.isVisible && customerEditor.data.id === customer.id) {
      customerEditor.addSuccess("已禁用");
      customerEditor.merge(resp);
    } else {
      Notifier.messageSuccess("已禁用");
    }
    await queryCustomer();
  } finally {
    customerEditor.finishWriting();
  }
};

const handleCreateCustomer = () => {
  customerEditor.edit({
    status: PartnerStatus.DRAFT.name,
    isInsured: false,
    contacts: [],
  });
};

const handleEditCustomer = (customer: CustomerDto) => {
  try {
    customerEditor.edit(customer);
    customerEditor.data.contacts = customerEditor.data.contacts ?? [];
  } catch (e) {
    customerEditor.addError(e as Error);
  }
};

const handleCopyCustomer = (customer: CustomerDto) => {
  try {
    const copy = XEUtils.clone(customer, true) as CustomerDto;
    delete copy.id;
    delete copy.version;
    copy.code = undefined;
    copy.contacts?.forEach((contact: CustomerContactDto) => {
      delete contact.id;
    });
    customerEditor.edit(copy);
  } catch (e) {
    customerEditor.addError(e as Error);
  }
};

const saveCustomer = async () => {
  await customerForm.value?.validate();
  try {
    customerEditor.startWriting();
    const response = await customerApi.save(customerEditor.data);
    customerEditor.merge(response);
    customerEditor.addSuccess("客户已保存");
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
  } finally {
    customerEditor.finishWriting();
  }
};

onMounted(queryCustomer);
</script>
