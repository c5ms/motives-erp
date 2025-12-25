<template>
  <app-page>
    <app-grid-view :grid="customerGrid" @query="queryCustomer" query-form-label-width="5em" pagination show-query-form>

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
        <el-button type="primary" :icon="Add" @click="handleCreateCustomer">新建</el-button>
      </template>

      <template #buttons>
        <el-button type="primary" :icon="Search" @click="queryCustomer()">查询</el-button>
        <el-button type="primary" :icon="Undo" @click="queryCustomer(true)">重置</el-button>
      </template>

      <template #data>
        <el-table height="100%" row-key="id" border :data="customerGrid.rows" highlight-current-row show-overflow-tooltip>
          <el-table-column label="客户编码" prop="code" width="140"/>
          <el-table-column label="客户名称" prop="name" min-width="240" :formatter="appGridFormatter.link(handleEditCustomer)"/>
          <el-table-column label="简称" prop="shortName" width="140"/>
          <el-table-column label="所属国家" prop="country" width="140" :formatter="appGridFormatter.dict(bizDictionary.Country)"/>
          <el-table-column label="联系电话" prop="phone" width="140"/>
          <el-table-column label="发展日期" prop="developmentDate" width="120" :formatter="appGridFormatter.date('YYYY-MM-DD')"/>
          <el-table-column label="支付方式" prop="paymentMethod" width="140" :formatter="appGridFormatter.dict(bizDictionary.PaymentMethod)"/>
          <el-table-column label="是否投保" prop="isInsured" width="100" align="center" :formatter="appGridFormatter.yesOrNo('是','否')"/>
          <el-table-column label="备注" prop="remark" min-width="200" show-overflow-tooltip/>
          <el-table-column label="状态" prop="status" width="100" align="center" :formatter="appGridFormatter.dict(SysDictionary.PartnerStatus)"/>
          <el-table-column label="操作" width="120" align="center" fixed="right" v-slot="{row}">
            <el-button-group>
              <el-button :icon="Copy" @click="handleCopyCustomer(row)"/>
              <el-button :icon="Delete" @click="deleteCustomer(row)" :disabled="!customerUtils.canDelete(row)"/>
            </el-button-group>
          </el-table-column>
        </el-table>
      </template>
    </app-grid-view>

    <app-editor-window width="1100px" height="900px" :editor="customerEditor" title="客户信息">
      <app-editor-view :editor="customerEditor" @save="saveCustomer" show-logs>

        <template #buttons>
          <el-button-group>
            <el-button :loading="customerEditor.isLoading" @click="saveCustomer" :icon="Save" :disabled="!customerUtils.canEdit(customerEditor.data)">保存</el-button>
            <el-button :loading="customerEditor.isLoading" @click="handleSubmit(customerEditor.data)" :icon="Check" :disabled="!customerUtils.canSubmit(customerEditor.data)">提交</el-button>
            <el-button :loading="customerEditor.isLoading" @click="handleEnable(customerEditor.data)" :icon="CheckOne" :disabled="!customerUtils.canEnable(customerEditor.data)">启用</el-button>
            <el-button :loading="customerEditor.isLoading" @click="handleDisable(customerEditor.data)" :icon="Close" :disabled="!customerUtils.canDisable(customerEditor.data)">禁用</el-button>
            <el-button :loading="customerEditor.isLoading" @click="deleteCustomer(customerEditor.data)" :icon="Delete" :disabled="!customerUtils.canDelete(customerEditor.data)">删除</el-button>
          </el-button-group>
        </template>

        <template #default>
          <div class="px-1">
            <el-form ref="customerForm" :model="customerEditor.data" @submit.prevent label-width="10em" class="px-4">
              <div class="space-y-1">
                <app-panel title="基础信息">
                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="客户编码" prop="code" :rules="[{required: true, message: '客户编码必填'}]">
                        <el-input v-model.trim="customerEditor.data.code" maxlength="64" :disabled="!!customerEditor.data.id" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="客户名称" prop="name" :rules="[{required: true, message: '客户名称必填'}]">
                        <el-input v-model.trim="customerEditor.data.name" maxlength="200" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="客户英文名称" prop="nameEn">
                        <el-input v-model.trim="customerEditor.data.nameEn" maxlength="200" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="客户简称" prop="shortName" :rules="[{required: true, message: '客户简称必填'}]">
                        <el-input v-model.trim="customerEditor.data.shortName" maxlength="100" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="所属国家" prop="country">
                        <app-dict-select v-model="customerEditor.data.country" :dictionary="bizDictionary.Country" placeholder="全部" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="联系电话" prop="phone">
                        <el-input v-model.trim="customerEditor.data.phone" maxlength="50" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="电子邮箱" prop="email">
                        <el-input v-model.trim="customerEditor.data.email" maxlength="100" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="发展日期" prop="developmentDate">
                        <el-date-picker v-model="customerEditor.data.developmentDate" type="date" :value-format="SystemFormats.date" :format="SystemFormats.date" placeholder="选择日期" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="成立日期" prop="establishmentDate">
                        <el-date-picker v-model="customerEditor.data.establishmentDate" type="date" value-format="YYYY-MM-DD" format="YYYY-MM-DD" placeholder="选择日期" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-form-item label="中文地址" prop="address">
                    <el-input v-model.trim="customerEditor.data.address" maxlength="500" type="textarea" :rows="2" show-word-limit/>
                  </el-form-item>

                  <el-form-item label="英文地址" prop="addressEn">
                    <el-input v-model.trim="customerEditor.data.addressEn" maxlength="500" type="textarea" :rows="2" show-word-limit/>
                  </el-form-item>
                </app-panel>

                <app-panel title="付款信息">
                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="付款方式" prop="paymentMethod">
                        <app-dict-select v-model="customerEditor.data.paymentMethod" :dictionary="bizDictionary.PaymentMethod" placeholder="全部" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="账期(天)" prop="accountPeriod">
                        <el-input-number v-model="customerEditor.data.accountPeriod" :controls="false" :min="0" :max="365" placeholder="天数"/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="付款条款" prop="paymentTerm">
                        <el-input v-model.trim="customerEditor.data.paymentTerm" maxlength="100" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="银行名称" prop="bankName">
                        <el-input v-model.trim="customerEditor.data.bankName" maxlength="200" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-row :gutter="16">
                    <el-col :span="12">
                      <el-form-item label="银行账号" prop="accountNumber">
                        <el-input v-model.trim="customerEditor.data.accountNumber" maxlength="100" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="Swift code" prop="swiftCode">
                        <el-input v-model.trim="customerEditor.data.swiftCode" maxlength="50" clearable/>
                      </el-form-item>
                    </el-col>
                  </el-row>

                  <el-form-item label="银行地址" prop="bankAddress">
                    <el-input v-model.trim="customerEditor.data.bankAddress" maxlength="500" type="textarea" :rows="2" show-word-limit/>
                  </el-form-item>
                </app-panel>

                <app-panel title="保险信息">
                  <el-row :gutter="16">
                    <el-col :span="4">
                      <el-form-item label="是否投保" prop="isInsured">
                        <el-switch v-model="customerEditor.data.isInsured"/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="保险买方代码" prop="insuranceBuyerCode">
                        <el-input v-model.trim="customerEditor.data.insuranceBuyerCode" maxlength="100" clearable/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="保险额度" prop="insuranceLimit">
                        <el-input-number v-model="customerEditor.data.insuranceLimit" :precision="2" :step="1000" :controls="false" :min="0" placeholder="金额"/>
                      </el-form-item>
                    </el-col>
                    <el-col :span="6">
                      <el-form-item label="保险比例" prop="insuranceRatio">
                        <el-input-number v-model="customerEditor.data.insuranceRatio" :precision="2" :step="0.1" :controls="false" :min="0" :max="100" placeholder="百分比">
                          <template #suffix>%</template>
                        </el-input-number>
                      </el-form-item>
                    </el-col>
                  </el-row>
                </app-panel>

                <app-panel title="其他信息">
                  <el-form-item label="备注" prop="remark">
                    <el-input v-model.trim="customerEditor.data.remark" maxlength="500" type="textarea" :rows="3" show-word-limit/>
                  </el-form-item>
                </app-panel>

                <app-panel title="联系人">
                  <template #buttons>
                    <el-button type="primary" size="small" :icon="Add" @click="addContact">新增联系人</el-button>
                  </template>
                  <el-empty description="暂无联系人" v-if="!customerEditor.data.contacts?.length"/>
                  <el-table v-else :data="customerEditor.data.contacts" border size="small">
                    <el-table-column label="姓名" min-width="150">
                      <template #default="{row}">
                        <el-input v-model="row.contactName" maxlength="100" placeholder="姓名"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="电话" min-width="150">
                      <template #default="{row}">
                        <el-input v-model="row.contactPhone" maxlength="50" placeholder="电话"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="传真" min-width="140">
                      <template #default="{row}">
                        <el-input v-model="row.contactFax" maxlength="50" placeholder="传真"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="邮箱" min-width="200">
                      <template #default="{row}">
                        <el-input v-model="row.contactEmail" maxlength="100" placeholder="邮箱"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="备注" min-width="150">
                      <template #default="{row}">
                        <el-input v-model="row.remark" maxlength="100" placeholder="备注"/>
                      </template>
                    </el-table-column>
                    <el-table-column label="操作" width="80" align="center">
                      <template #default="{ $index }">
                        <el-button text type="danger" @click="removeContact($index)">删除</el-button>
                      </template>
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
import {Add, Check, CheckOne, Close, Copy, Delete, Save, Search, Undo} from "@icon-park/vue-next";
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
import customerUtils from "@/application/service/CustomerService.ts";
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
  } catch (e) {
    customerEditor.addError(e as Error);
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
    customerEditor.addSuccess("已启用");
    customerEditor.merge(resp);
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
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
    customerEditor.addSuccess("已禁用");
    customerEditor.merge(resp);
    await queryCustomer();
  } catch (e) {
    customerEditor.addError(e as Error);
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
